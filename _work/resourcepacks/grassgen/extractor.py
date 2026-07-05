import os
import shutil

# Путь до ресурспака-донора
SOURCE_DIR = r"C:\Users\godbless\Desktop\dsds\grassgen\Whimscape_leaves_patch"
# Папка, куда складываем найденное
OUTPUT_DIR = "input"

# Тот самый список нужных файлов
TARGET_FILES = {
    "allium.png", "azure_bluet.png", "blue_orchid.png", "brown_mushroom.png", 
    "cornflower.png", "dandelion.png", "fern.png", "large_fern_bottom.png", 
    "large_fern_top.png", "lilac_bottom.png", "lilac_top.png", "lily_of_the_valley.png", 
    "orange_tulip.png", "oxeye_daisy.png", "peony_bottom.png", "peony_top.png", 
    "pink_tulip.png", "poppy.png", "red_mushroom.png", "red_tulip.png", 
    "rose_bush_bottom.png", "rose_bush_top.png", "short_grass.png", "sunflower_back.png", 
    "sunflower_bottom.png", "sunflower_front.png", "sunflower_top.png", 
    "tall_grass_bottom.png", "tall_grass_top.png", "white_tulip.png"
}

def extract_textures():
    if not os.path.exists(OUTPUT_DIR):
        os.makedirs(OUTPUT_DIR)
        
    if not os.path.exists(SOURCE_DIR):
        print(f"ОШИБКА: Не могу найти исходную папку:\n{SOURCE_DIR}")
        return

    found_count = 0
    missing_files = set(TARGET_FILES) # Копия списка для отслеживания того, что не нашлось

    print("Ищу текстуры...")

    # os.walk автоматически залезает во все вложенные папки
    for root, dirs, files in os.walk(SOURCE_DIR):
        for file in files:
            if file in TARGET_FILES:
                src_path = os.path.join(root, file)
                dest_path = os.path.join(OUTPUT_DIR, file)
                
                # Копируем файл с заменой, если он уже есть в input
                shutil.copy2(src_path, dest_path)
                found_count += 1
                missing_files.discard(file)
                print(f"Скопирован: {file}")

    print("\n--- Итоги ---")
    print(f"Успешно собрано файлов: {found_count} из {len(TARGET_FILES)}")
    
    if missing_files:
        print("\nВНИМАНИЕ! Эти текстуры в ресурспаке не найдены:")
        for missing in sorted(missing_files):
            print(f" - {missing}")

if __name__ == "__main__":
    extract_textures()