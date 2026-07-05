import os
import sys
import re
import shutil
try:
    from PIL import Image
except ImportError:
    print("❌ ОШИБКА: Не установлена библиотека Pillow. Введи 'pip install Pillow' в консоль.")
    sys.exit(1)

MASKS_DIR   = "masks_ctm"      # папка optifine/ctm/ из CTM Overhaul
BASE_DIR    = "base_textures_ctm"
OUTPUT_DIR  = "output_ctm_connect"

# ============================================================
# Алгоритм генерации тайлов
# ============================================================
#
# ctm_compact — 5 тайлов (0–4):
#   Тайл 3 — блок одиноко стоит          → оригинальная текстура
#   Тайл 0 — все соседи есть             → центр сетки 2×2 (смещение N/2, N/2)
#   Тайл 1 — соседи слева/справа          → смещение N/2 по X, 0 по Y
#   Тайл 2 — соседи сверху/снизу          → смещение 0 по X, N/2 по Y
#   Тайл 4 — угол                         → как тайл 0
#
# Идея: кладём текстуру в сетку 2×2 (32×32 для 16×16 текстуры).
# Для каждого тайла вырезаем нужный квадрант этой сетки.
# Это убирает видимые границы между одинаковыми блоками для
# текстур, которые тайлятся (металлы, камень, стекло и т.д.).
#
# horizontal — 4 тайла (0–3):
#   0 — одиноко | 1 — сосед справа | 2 — сосед слева | 3 — оба соседа
#   Делаем из горизонтальной сетки 2×1
#
# vertical — 4 тайла (0–3):
#   Аналогично, но вертикально
#
# overlay / overlay_horizontal — берём альфу из донора (как в прошлом скрипте)
#
# ctm (47 тайлов) — ПРОПУСКАЕМ, слишком сложно для авто-генерации
# ============================================================

SKIP_METHODS   = {"ctm"}
ALPHA_METHODS  = {"overlay", "overlay_horizontal"}


def make_grid(img, gw, gh):
    """Создаёт сетку gw×gh копий изображения."""
    W, H = img.size
    canvas = Image.new("RGBA", (W * gw, H * gh))
    for gy in range(gh):
        for gx in range(gw):
            canvas.paste(img, (gx * W, gy * H))
    return canvas


def gen_ctm_compact(base, idx):
    """
    Генерирует один из 5 тайлов ctm_compact.
    base — базовая текстура PIL RGBA.
    idx  — номер тайла 0..4.
    """
    W, H = base.size
    grid = make_grid(base, 2, 2)  # 2×2 сетка

    ox, oy = W // 2, H // 2  # смещение на половину

    if idx == 3:
        # Одиноко — оригинал
        return base.copy()
    elif idx == 1:
        # Соседи слева/справа — смещение только по X
        return grid.crop((ox, 0, ox + W, H))
    elif idx == 2:
        # Соседи сверху/снизу — смещение только по Y
        return grid.crop((0, oy, W, oy + H))
    else:
        # idx 0 и 4 — все соседи / угол — смещение по обоим осям
        return grid.crop((ox, oy, ox + W, oy + H))


def gen_horizontal(base, idx):
    """
    Генерирует один из 4 тайлов horizontal.
    0 — одиноко, 1 — сосед справа, 2 — сосед слева, 3 — оба.
    """
    W, H = base.size
    ox = W // 2
    grid = make_grid(base, 2, 1)  # горизонтальная лента 2×1

    if idx == 0:
        return base.copy()
    elif idx == 1:
        # Есть сосед справа — правый край уходит в следующий блок
        return grid.crop((ox, 0, ox + W, H))
    elif idx == 2:
        # Есть сосед слева — левый край пришёл из предыдущего
        return grid.crop((ox, 0, ox + W, H))
    else:
        # Оба — смотрим в центр
        return grid.crop((ox, 0, ox + W, H))


def gen_vertical(base, idx):
    """Генерирует один из 4 тайлов vertical."""
    W, H = base.size
    oy = H // 2
    grid = make_grid(base, 1, 2)

    if idx == 0:
        return base.copy()
    else:
        return grid.crop((0, oy, W, oy + H))


# ============================================================
# Парсинг .properties
# ============================================================

def parse_properties(path):
    data = {}
    try:
        with open(path, "r", encoding="utf-8", errors="replace") as f:
            for raw in f:
                line = raw.strip()
                if not line or line.startswith("#") or "=" not in line:
                    continue
                key, _, value = line.partition("=")
                data[key.strip()] = value.strip()
    except Exception as e:
        print(f"  [!] Не смог прочитать {path}: {e}")
    return data


def expand_tiles(tiles_str):
    if not tiles_str:
        return []
    result = []
    for tok in re.split(r"[\s,]+", tiles_str.strip()):
        if not tok or tok.startswith("<"):
            continue
        tok = tok.replace(".png", "")
        m = re.match(r"^(\d+)-(\d+)$", tok)
        if m:
            result.extend(range(int(m.group(1)), int(m.group(2)) + 1))
        elif tok.isdigit():
            result.append(int(tok))
    return result


# ============================================================
# Поиск базовой текстуры
# ============================================================

def find_base(base_dir, candidates):
    for c in candidates:
        full = os.path.join(base_dir, f"{c}.png")
        if os.path.exists(full):
            return full, c
    return None, None


def base_candidates(prop_data, folder_rel):
    """
    Строит список кандидатов на имя базовой текстуры.
    Приоритет: matchTiles > matchBlocks > имя папки.
    """
    cands = []
    for key in ("matchTiles", "matchBlocks"):
        val = prop_data.get(key, "").strip()
        if val and not val.startswith("_"):  # пропускаем wildcards типа _stained_glass
            for name in val.split():
                name = name.replace("optifine/ctm/", "").replace("/", "_")
                if name and not name.startswith("<"):
                    cands.append(name)

    cands.append(os.path.basename(folder_rel))

    seen, unique = set(), []
    for c in cands:
        if c and c not in seen:
            seen.add(c)
            unique.append(c)
    return unique


# ============================================================
# Обработка одной папки
# ============================================================

def is_leaf(folder_abs):
    for f in os.listdir(folder_abs):
        if os.path.isfile(os.path.join(folder_abs, f)):
            if f.endswith(".properties"):
                return True
            if f.endswith(".png") and f[:-4].isdigit():
                return True
    return False


def process_folder(mask_abs, mask_rel, out_abs):
    props_files = sorted(f for f in os.listdir(mask_abs) if f.endswith(".properties"))
    if not props_files:
        return "skip", "нет .properties"

    # Берём первый properties за главный (метод, тайлы, матч)
    main_props_path = os.path.join(mask_abs, props_files[0])
    prop = parse_properties(main_props_path)
    method = prop.get("method", "?").strip().lower()

    # ---- ПРОПУСКАЕМ ----
    if method in SKIP_METHODS:
        return "skip", f"method={method} (47 тайлов, требует ручной работы)"

    # ---- НАХОДИМ БАЗОВУЮ ТЕКСТУРУ ----
    cands = base_candidates(prop, mask_rel)
    base_full, base_name = find_base(BASE_DIR, cands)

    if base_full is None:
        tried = ", ".join(cands)
        raise FileNotFoundError(
            f"Нет базовой текстуры для '{mask_rel}'.\n"
            f"    matchTiles/matchBlocks: {prop.get('matchTiles', prop.get('matchBlocks', '?'))}\n"
            f"    Искал в {BASE_DIR}/: {tried}"
        )

    base_img = Image.open(base_full).convert("RGBA")
    os.makedirs(out_abs, exist_ok=True)

    # ---- OVERLAY: берём альфу из донора ----
    if method in ALPHA_METHODS:
        donor_pngs = sorted(
            f for f in os.listdir(mask_abs)
            if f.endswith(".png") and f[:-4].isdigit()
        )
        for f in donor_pngs:
            mask_img = Image.open(os.path.join(mask_abs, f)).convert("RGBA")
            alpha = mask_img.split()[3]
            if alpha.size != base_img.size:
                alpha = alpha.resize(base_img.size, Image.NEAREST)
            out_img = base_img.copy()
            out_img.putalpha(alpha)
            out_img.save(os.path.join(out_abs, f))
        _copy_configs(mask_abs, out_abs)
        return "ok", f"overlay, {len(donor_pngs)} тайлов"

    # ---- CTM_COMPACT: генерируем 5 тайлов ----
    if method == "ctm_compact":
        tiles_str = prop.get("tiles", "0-4")
        tile_nums = expand_tiles(tiles_str)
        if not tile_nums:
            tile_nums = list(range(5))

        for i, tnum in enumerate(tile_nums):
            # i — позиция внутри набора (0..4), tnum — реальный номер файла
            tile_img = gen_ctm_compact(base_img, i % 5)
            tile_img.save(os.path.join(out_abs, f"{tnum}.png"))

        # Если у папки несколько .properties — копируем все
        _copy_configs(mask_abs, out_abs)
        return "ok", f"ctm_compact, {len(tile_nums)} тайлов"

    # ---- HORIZONTAL ----
    if method == "horizontal":
        tiles_str = prop.get("tiles", "0-3")
        tile_nums = expand_tiles(tiles_str)
        if not tile_nums:
            tile_nums = list(range(4))
        for i, tnum in enumerate(tile_nums):
            tile_img = gen_horizontal(base_img, i % 4)
            tile_img.save(os.path.join(out_abs, f"{tnum}.png"))
        _copy_configs(mask_abs, out_abs)
        return "ok", f"horizontal, {len(tile_nums)} тайлов"

    # ---- VERTICAL ----
    if method == "vertical":
        tiles_str = prop.get("tiles", "0-3")
        tile_nums = expand_tiles(tiles_str)
        if not tile_nums:
            tile_nums = list(range(4))
        for i, tnum in enumerate(tile_nums):
            tile_img = gen_vertical(base_img, i % 4)
            tile_img.save(os.path.join(out_abs, f"{tnum}.png"))
        _copy_configs(mask_abs, out_abs)
        return "ok", f"vertical, {len(tile_nums)} тайлов"

    # ---- RANDOM/REPEAT и прочее ----
    # Для random/repeat просто дублируем базу в нужное количество тайлов
    tiles_str = prop.get("tiles", "")
    tile_nums = expand_tiles(tiles_str)
    if not tile_nums:
        tile_nums = [0]
    for tnum in tile_nums:
        base_img.save(os.path.join(out_abs, f"{tnum}.png"))
    _copy_configs(mask_abs, out_abs)
    return "ok", f"{method}, {len(tile_nums)} тайлов (base copy)"


def _copy_configs(src_dir, dst_dir):
    """Копирует .properties, .txt, .mcmeta."""
    for f in os.listdir(src_dir):
        if f.endswith((".properties", ".txt", ".mcmeta")):
            shutil.copy2(os.path.join(src_dir, f), os.path.join(dst_dir, f))


def walk_leaves(root):
    for dirpath, dirnames, _ in os.walk(root):
        if dirpath == root:
            continue
        if is_leaf(dirpath):
            yield os.path.relpath(dirpath, root).replace("\\", "/")
            dirnames[:] = []


# ============================================================
# Main
# ============================================================

def main():
    print("🚀 Запуск CTM Connect Конвейера...\n")

    if not os.path.isdir(MASKS_DIR) or not os.path.isdir(BASE_DIR):
        print(f"❌ ОШИБКА: папки '{MASKS_DIR}' или '{BASE_DIR}' не найдены!")
        sys.exit(1)

    os.makedirs(OUTPUT_DIR, exist_ok=True)

    leaves = sorted(walk_leaves(MASKS_DIR))
    print(f"📋 Найдено папок для обработки: {len(leaves)}\n")

    count_ok   = 0
    count_skip = 0
    skipped    = []

    for rel in leaves:
        mask_abs = os.path.join(MASKS_DIR, rel)
        out_abs  = os.path.join(OUTPUT_DIR, rel)
        try:
            status, info = process_folder(mask_abs, rel, out_abs)
            if status == "ok":
                count_ok += 1
                print(f"  ✅ {rel}  ({info})")
            else:
                count_skip += 1
                skipped.append((rel, info))
                print(f"  ⏭️  {rel}  [пропущено: {info}]")

        except FileNotFoundError as e:
            print(f"\n  [STOP] {e}")
            print(f"\n❌ Скрипт остановлен на '{rel}'.")
            print(f"   Добавь нужную текстуру в '{BASE_DIR}/' и запусти снова.")
            print(f"   Уже готово: {count_ok} блоков (в '{OUTPUT_DIR}/').")
            sys.exit(2)

        except Exception as e:
            print(f"  [!] Неожиданная ошибка в '{rel}': {e}")
            count_skip += 1
            skipped.append((rel, str(e)))

    print(f"\n🎉 ГОТОВО!")
    print(f"   Сгенерировано: {count_ok} блоков  |  Пропущено: {count_skip}")

    if skipped:
        print(f"\n⏭️  Пропущенные блоки:")
        for folder, reason in skipped:
            print(f"   - {folder}: {reason}")


if __name__ == "__main__":
    main()