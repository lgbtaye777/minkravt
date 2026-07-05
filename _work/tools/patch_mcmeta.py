import os
import json
import zipfile
import tempfile
import shutil

# Путь к папке с ресурспаками (по умолчанию - текущая директория)
PACKS_DIR = "." 

def patch_zip_mcmeta(zip_path):
    temp_path = zip_path + ".tmp"
    patched = False
    
    try:
        # Читаем исходный zip и пишем во временный
        with zipfile.ZipFile(zip_path, 'r') as zin, zipfile.ZipFile(temp_path, 'w', zipfile.ZIP_DEFLATED) as zout:
            for item in zin.infolist():
                if item.filename == 'pack.mcmeta':
                    data = zin.read(item.filename)
                    try:
                        # Парсим JSON
                        meta = json.loads(data.decode('utf-8'))
                        
                        if 'pack' in meta:
                            # Устанавливаем базовый формат для 1.21.1
                            meta['pack']['pack_format'] = 34
                            
                            # Добавляем range поддержки от 1.21.1 до условной 1.21.4+ (форматы 34-99)
                            meta['pack']['supported_formats'] = {
                                "min_inclusive": 34,
                                "max_inclusive": 99
                            }
                            
                            # Собираем JSON обратно
                            new_data = json.dumps(meta, indent=2).encode('utf-8')
                            zout.writestr(item, new_data)
                            patched = True
                            continue
                            
                    except json.JSONDecodeError:
                        print(f"[!] Ошибка JSON синтаксиса в {zip_path}")
                
                # Копируем остальные файлы как есть
                zout.writestr(item, zin.read(item.filename))
                
        if patched:
            shutil.move(temp_path, zip_path)
            print(f"[+] Пропатчен: {os.path.basename(zip_path)}")
        else:
            os.remove(temp_path)
            print(f"[-] Пропущен (нет pack.mcmeta): {os.path.basename(zip_path)}")
            
    except Exception as e:
        if os.path.exists(temp_path):
            os.remove(temp_path)
        print(f"[!] Ошибка обработки {zip_path}: {e}")

# Запуск
if __name__ == "__main__":
    for filename in os.listdir(PACKS_DIR):
        if filename.endswith(".zip"):
            patch_zip_mcmeta(os.path.join(PACKS_DIR, filename))
    print("Готово!")