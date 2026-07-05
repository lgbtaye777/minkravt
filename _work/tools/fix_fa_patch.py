"""
FA Patch Overlay Fixer для NeoForge 1.21.1 + Vanilla Backport
--------------------------------------------------------------
Положи этот скрипт рядом с ZIP-паком и просто запусти.
Если ZIP один — возьмёт его автоматически.
Если несколько — покажет список на выбор.

Результат: рядом появится <имя>_fixed.zip

Зачем: NeoForge + Connector не поддерживает overlay-систему ресурспаков.
Скрипт переносит ВСЕ overlay-папки (overlay_*) в базовый слой.
"""

import zipfile
import sys
import os
import json


def find_zips_nearby() -> list[str]:
    folder = os.path.dirname(os.path.abspath(__file__))
    return [
        os.path.join(folder, f)
        for f in os.listdir(folder)
        if f.lower().endswith(".zip") and not f.lower().endswith("_fixed.zip")
    ]


def pick_zip(zips: list[str]) -> str:
    if len(zips) == 1:
        print(f"Найден пак: {os.path.basename(zips[0])}")
        return zips[0]

    print("Найдено несколько ZIP-файлов, выбери нужный:")
    for i, z in enumerate(zips, 1):
        print(f"  {i}. {os.path.basename(z)}")
    while True:
        choice = input("Номер: ").strip()
        if choice.isdigit() and 1 <= int(choice) <= len(zips):
            return zips[int(choice) - 1]
        print("Введи число из списка.")


def is_overlay(folder_name: str) -> bool:
    """Любая папка верхнего уровня с именем overlay_* считается overlay."""
    return folder_name.startswith("overlay_")


def fix_pack(input_path: str) -> str:
    base, ext = os.path.splitext(input_path)
    output_path = base + "_fixed" + ext

    print(f"\nОбрабатываю: {os.path.basename(input_path)}")

    with zipfile.ZipFile(input_path, "r") as zin:
        all_names = zin.namelist()

        # Авто-детект всех overlay-папок в зипе
        found_overlays = sorted({
            name.split("/")[0]
            for name in all_names
            if "/" in name and is_overlay(name.split("/")[0])
        })

        if not found_overlays:
            print("[!] Overlay-папок не найдено — пак уже плоский.")
            input("\nНажми Enter для выхода...")
            sys.exit(0)

        print(f"Найдены overlays: {', '.join(found_overlays)}")
        print("Переношу все в базовый слой...\n")

        entries: dict[str, bytes] = {}

        # 1. Базовый слой (всё что не overlay_*)
        for name in all_names:
            if name.endswith("/"):
                continue
            if is_overlay(name.split("/")[0]):
                continue
            entries[name] = zin.read(name)

        # 2. Overlay слои поверх базового
        moved_count = 0
        for overlay in found_overlays:
            prefix = overlay + "/"
            overlay_moved = 0
            for name in all_names:
                if not name.startswith(prefix) or name.endswith("/"):
                    continue
                new_name = name[len(prefix):]
                if not new_name:
                    continue
                entries[new_name] = zin.read(name)
                overlay_moved += 1
                moved_count += 1
            print(f"  {overlay}: {overlay_moved} файлов")

        print(f"\nИтого перенесено: {moved_count} файлов")

        # 3. Убираем секцию overlays из pack.mcmeta
        if "pack.mcmeta" in entries:
            try:
                meta = json.loads(entries["pack.mcmeta"].decode("utf-8"))
                if "overlays" in meta:
                    del meta["overlays"]
                    entries["pack.mcmeta"] = json.dumps(meta, indent=2, ensure_ascii=False).encode("utf-8")
                    print("pack.mcmeta обновлён (секция overlays удалена)")
            except Exception as e:
                print(f"[!] Не удалось обновить pack.mcmeta: {e}")

    with zipfile.ZipFile(output_path, "w", zipfile.ZIP_DEFLATED) as zout:
        for new_name, data in entries.items():
            zout.writestr(new_name, data)

    size_mb = os.path.getsize(output_path) / 1024 / 1024
    print(f"\nГотово! -> {os.path.basename(output_path)} ({size_mb:.1f} MB)")
    print("Положи этот файл в папку resourcepacks вместо оригинала.")
    print("Старый coldpatch.zip и предыдущий _fixed.zip можно удалить.")
    return output_path


if __name__ == "__main__":
    if len(sys.argv) > 1:
        fix_pack(sys.argv[1])
    else:
        zips = find_zips_nearby()
        if not zips:
            print("[ОШИБКА] ZIP-файлы рядом со скриптом не найдены.")
            input("\nНажми Enter для выхода...")
            sys.exit(1)
        chosen = pick_zip(zips)
        fix_pack(chosen)

    input("\nНажми Enter для выхода...")
