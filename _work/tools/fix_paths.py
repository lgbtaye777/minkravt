import os
import zipfile
import shutil
import tempfile

# Названия архивов
TARGET_ZIP = "Fresh End Crystal X Punchy.zip" # Введите имя вашего архива
OUTPUT_ZIP = "Fresh End Crystal X Punchy_fixed" # Без .zip, shutil.make_archive добавит сам

def clean_name(name):
    # Приводим к стандарту ResourceLocation: нижний регистр, пробелы в подчеркивания
    return name.lower().replace(" ", "_")

def fix_resource_pack(zip_path, out_path):
    if not os.path.exists(zip_path):
        print(f"[!] Файл {zip_path} не найден.")
        return

    print("[*] Распаковка архива...")
    temp_dir = tempfile.mkdtemp()
    
    with zipfile.ZipFile(zip_path, 'r') as zin:
        zin.extractall(temp_dir)
        
    renames = {}
    
    # 1. Переименовываем файлы и директории (идем снизу вверх, чтобы не сломать пути)
    print("[*] Санитаризация путей...")
    for root, dirs, files in os.walk(temp_dir, topdown=False):
        for name in dirs + files:
            if any(c.isupper() for c in name) or " " in name:
                new_name = clean_name(name)
                old_path = os.path.join(root, name)
                new_path = os.path.join(root, new_name)
                os.rename(old_path, new_path)
                
                # Сохраняем маппинг для автозамены в конфигах
                renames[name] = new_name
                
                # Для OptiFine: иногда в конфигах пишут путь без расширения
                old_base = os.path.splitext(name)[0]
                new_base = os.path.splitext(new_name)[0]
                if old_base != new_base and len(old_base) > 3: # Игнорируем слишком короткие имена
                    renames[old_base] = new_base

    # Сортируем ключи по длине убывания, чтобы 'New folder' заменилось раньше чем 'folder'
    sorted_renames = dict(sorted(renames.items(), key=lambda item: len(item[0]), reverse=True))

    # 2. Исправляем внутренние ссылки в файлах
    print("[*] Патчинг конфигурационных файлов...")
    valid_exts = {'.properties', '.json', '.jem', '.jpm', '.mcmeta'}
    patched_files = 0
    
    for root, dirs, files in os.walk(temp_dir):
        for name in files:
            if os.path.splitext(name)[1] in valid_exts:
                file_path = os.path.join(root, name)
                try:
                    with open(file_path, 'r', encoding='utf-8') as f:
                        content = f.read()
                    
                    modified = False
                    for old_str, new_str in sorted_renames.items():
                        if old_str in content:
                            content = content.replace(old_str, new_str)
                            modified = True
                            
                    if modified:
                        with open(file_path, 'w', encoding='utf-8') as f:
                            f.write(content)
                        patched_files += 1
                except Exception as e:
                    pass # Игнорируем файлы с битой кодировкой

    # 3. Собираем обратно
    print("[*] Сборка исправленного архива...")
    shutil.make_archive(out_path, 'zip', temp_dir)
    shutil.rmtree(temp_dir)
    
    print(f"[+] Готово! Пропатчено файлов: {patched_files}")
    print(f"[+] Результат сохранен как {out_path}.zip")

if __name__ == "__main__":
    fix_resource_pack(TARGET_ZIP, OUTPUT_ZIP)