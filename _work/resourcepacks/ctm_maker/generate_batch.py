import os
import sys
import re
import shutil
try:
    from PIL import Image
except ImportError:
    print("❌ ОШИБКА: Не установлена библиотека Pillow. Введи 'pip install Pillow' в консоль.")
    sys.exit(1)

MASKS_DIR = "masks"
BASE_DIR = "base_textures"
OUTPUT_DIR = "output_ctm"


# ============================================================
# Парсинг .properties файлов OptiFine
# ============================================================

def parse_properties(path):
    """Читает .properties в словарь key->value."""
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
    """
    Разбирает строку tiles= в список номеров.
    Поддерживает: '0-16', '20-36', '0 1 2', '0-16 20-36'.
    Пропускает специальные токены типа '<skip>'.
    """
    if not tiles_str:
        return None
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
    return result if result else None


# ============================================================
# Поиск базовой текстуры
# ============================================================

def build_base_candidates(prop_data, mask_folder_rel):
    """
    Строит упорядоченный список кандидатов на базовую текстуру.
    Порядок важен: чем выше — тем точнее сигнал.

    1. connectTiles из .properties (самое точное: басальт сам говорит, какая база ему нужна)
    2. имя самой папки (для случая когда .properties без connectTiles, например andesite/)
    3. полный относительный путь (для вложенных подпапок)
    """
    candidates = []
    if prop_data:
        ct = prop_data.get("connectTiles", "").strip()
        if ct:
            for name in re.split(r"\s+", ct):
                if not name:
                    continue
                candidates.append(name)
                # на случай если юзер положил базу во вложенную папку (concrete_powder/black_concrete_powder.png)
                candidates.append(os.path.join(mask_folder_rel, name).replace("\\", "/"))
                parent = os.path.dirname(mask_folder_rel)
                if parent:
                    candidates.append(os.path.join(parent, name).replace("\\", "/"))

    candidates.append(os.path.basename(mask_folder_rel))
    candidates.append(mask_folder_rel.replace("\\", "/"))

    # уникализация с сохранением порядка
    seen = set()
    unique = []
    for c in candidates:
        if c and c not in seen:
            seen.add(c)
            unique.append(c)
    return unique


def find_base_texture(base_dir, candidates):
    """Возвращает (полный_путь, имя_кандидата) или (None, None)."""
    for cand in candidates:
        full = os.path.join(base_dir, f"{cand}.png")
        if os.path.exists(full):
            return full, cand
    return None, None


# ============================================================
# Главная логика обработки одной папки
# ============================================================

def process_mask_folder(mask_folder_abs, mask_folder_rel, out_folder_abs):
    """
    Обрабатывает одну листовую папку с масками.
    Возвращает количество успешно сгенерированных PNG.
    Кидает FileNotFoundError если для какого-то .properties нет базы.
    """
    # 1. Все .properties в этой папке (отсортированы для предсказуемости)
    properties_files = sorted(
        f for f in os.listdir(mask_folder_abs)
        if f.endswith(".properties")
    )

    # 2. Все PNG-маски с числовыми именами (0.png, 16.png, 20.png и т.д.)
    png_tiles = {}
    for f in os.listdir(mask_folder_abs):
        if f.endswith(".png"):
            stem = f[:-4]
            if stem.isdigit():
                png_tiles[int(stem)] = os.path.join(mask_folder_abs, f)

    if not png_tiles:
        return 0

    # 3. Сопоставляем тайлы с .properties файлами
    tile_to_props = {}

    if not properties_files:
        for tnum in png_tiles:
            tile_to_props[tnum] = None
    elif len(properties_files) == 1:
        only = os.path.join(mask_folder_abs, properties_files[0])
        for tnum in png_tiles:
            tile_to_props[tnum] = only
    else:
        # Несколько .properties — например basalt с 0/20/40/60.properties.
        # Парсим их tiles= чтобы понять какой тайл какому файлу принадлежит.
        ranges = []
        for pf in properties_files:
            stem = pf[:-len(".properties")]
            m = re.match(r"^(\d+)", stem)
            if not m:
                continue
            start_num = int(m.group(1))
            full = os.path.join(mask_folder_abs, pf)
            data = parse_properties(full)
            tiles_list = expand_tiles(data.get("tiles", ""))
            ranges.append((start_num, full, set(tiles_list) if tiles_list else None))
        ranges.sort(key=lambda x: x[0])

        for tnum in png_tiles:
            chosen = None
            # сначала по явному списку tiles=
            for _, full, tile_set in ranges:
                if tile_set and tnum in tile_set:
                    chosen = full
                    break
            # иначе берем properties с наибольшим start_num <= tnum
            if chosen is None:
                best = None
                for start_num, full, _ in ranges:
                    if start_num <= tnum and (best is None or start_num > best[0]):
                        best = (start_num, full)
                if best:
                    chosen = best[1]
            if chosen is None and ranges:
                chosen = ranges[0][1]
            tile_to_props[tnum] = chosen

    # 4. Для каждого .properties находим базовую текстуру.
    # Если нет — падаем с подробным сообщением (юзер выбрал ручной контроль).
    props_to_base = {}
    for pp in set(tile_to_props.values()):
        data = parse_properties(pp) if pp else {}
        candidates = build_base_candidates(data, mask_folder_rel)
        full_base, _ = find_base_texture(BASE_DIR, candidates)
        if full_base is None:
            ct = data.get("connectTiles", "(нет connectTiles)") if data else "(.properties отсутствует)"
            tried = "\n      - ".join(candidates)
            raise FileNotFoundError(
                f"Нет базовой текстуры для '{mask_folder_rel}'.\n"
                f"    .properties:    {os.path.basename(pp) if pp else '(нет)'}\n"
                f"    connectTiles:   {ct}\n"
                f"    Искал в {BASE_DIR}/:\n      - {tried}"
            )
        props_to_base[pp] = full_base

    # 5. Создаем выходную папку (с сохранением вложенности)
    os.makedirs(out_folder_abs, exist_ok=True)

    # 6. Кеш баз — чтобы не открывать одну и ту же текстуру по 17 раз
    base_cache = {}

    def get_base(path):
        if path not in base_cache:
            base_cache[path] = Image.open(path).convert("RGBA")
        return base_cache[path]

    # 7. Склеиваем
    success = 0
    for tnum, mask_path in sorted(png_tiles.items()):
        pp = tile_to_props.get(tnum)
        base_full = props_to_base.get(pp)
        if base_full is None:
            continue
        base_img = get_base(base_full)

        try:
            mask_img = Image.open(mask_path).convert("RGBA")
        except Exception as e:
            print(f"  [!] Не открылся {mask_path}: {e}")
            continue

        alpha = mask_img.split()[3]
        if alpha.size != base_img.size:
            alpha = alpha.resize(base_img.size, Image.NEAREST)

        out_img = base_img.copy()
        out_img.putalpha(alpha)
        out_img.save(os.path.join(out_folder_abs, f"{tnum}.png"))
        success += 1

    # 8. Копируем .properties, .mcmeta (включая .png.mcmeta), .txt
    for f in os.listdir(mask_folder_abs):
        if f.endswith((".properties", ".txt", ".mcmeta")):
            shutil.copy2(
                os.path.join(mask_folder_abs, f),
                os.path.join(out_folder_abs, f),
            )

    return success


# ============================================================
# Обход дерева
# ============================================================

def is_leaf_mask_folder(folder_abs):
    """Папка с масками одного блока: содержит хоть один <число>.png или .properties."""
    for f in os.listdir(folder_abs):
        if not os.path.isfile(os.path.join(folder_abs, f)):
            continue
        if f.endswith(".properties"):
            return True
        if f.endswith(".png") and f[:-4].isdigit():
            return True
    return False


def walk_mask_folders(root_abs):
    """Yield-ит относительные пути ко всем листовым папкам с масками."""
    for dirpath, dirnames, filenames in os.walk(root_abs):
        if dirpath == root_abs:
            continue
        if is_leaf_mask_folder(dirpath):
            yield os.path.relpath(dirpath, root_abs).replace("\\", "/")
            dirnames[:] = []  # внутрь листовой не углубляемся


def main():
    print("🚀 Запуск Массового CTM-Конвейера (v2, deep-origins ready)...\n")

    if not os.path.isdir(MASKS_DIR) or not os.path.isdir(BASE_DIR):
        print(f"❌ ОШИБКА: папки '{MASKS_DIR}' или '{BASE_DIR}' не найдены рядом со скриптом!")
        sys.exit(1)

    os.makedirs(OUTPUT_DIR, exist_ok=True)

    leaf_folders = sorted(walk_mask_folders(MASKS_DIR))
    print(f"📋 Найдено блоков для обработки: {len(leaf_folders)}\n")

    processed = 0
    for rel in leaf_folders:
        mask_abs = os.path.join(MASKS_DIR, rel)
        out_abs = os.path.join(OUTPUT_DIR, rel)
        print(f"⚙️  Склеиваю: {rel}")
        try:
            n = process_mask_folder(mask_abs, rel, out_abs)
            if n > 0:
                processed += 1
            else:
                print(f"  [!] В папке '{rel}' нечего было обрабатывать (нет PNG-тайлов).")
        except FileNotFoundError as e:
            print(f"  [STOP] {e}")
            print(f"\n❌ Скрипт остановлен на блоке '{rel}'.")
            print(f"   Докинь нужную текстуру в '{BASE_DIR}/' (или поправь '{MASKS_DIR}/{rel}/') и запусти снова.")
            print(f"   Уже обработано до остановки: {processed} блоков (они остались в '{OUTPUT_DIR}/').")
            sys.exit(2)
        except Exception as e:
            print(f"  [!] Неожиданная ошибка: {e}")

    print(f"\n🎉 ГОТОВО! Успешно собрано блоков: {processed}.")


if __name__ == "__main__":
    main()