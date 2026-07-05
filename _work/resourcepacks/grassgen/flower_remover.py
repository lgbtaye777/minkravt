import os

# Путь к твоему целевому ресурспаку
RP_DIR = r"C:\Users\godbless\Desktop\dsds\grassgen\Izmaost's Animated Flowers 1.21.4\assets\minecraft"

# Что мы ВЫРЕЗАЕМ (чтобы вернуть им ванильный статичный вид)
# Мелкие цветы, грибы и одиночный папоротник.
TO_REMOVE = [
    "allium", "azure_bluet", "blue_orchid", "cornflower", "dandelion", 
    "lily_of_the_valley", "orange_tulip", "oxeye_daisy", "pink_tulip", 
    "poppy", "red_tulip", "white_tulip", 
    "brown_mushroom", "red_mushroom", "fern"
]

def remove_unwanted_plants():
    deleted_count = 0
    
    # Папки, где нужно проводить зачистку
    target_folders = [
        os.path.join(RP_DIR, "blockstates"),
        os.path.join(RP_DIR, "models", "block"),
        os.path.join(RP_DIR, "textures", "block")
    ]
    
    print("Начинаю зачистку лишних растений...")

    for folder in target_folders:
        if not os.path.exists(folder):
            continue
            
        for file in os.listdir(folder):
            for plant in TO_REMOVE:
                # Умная проверка: берем только те файлы, которые НАЧИНАЮТСЯ с имени растения,
                # или начинаются с potted_ (версия в горшке).
                # Так "fern" точно не удалит "large_fern"!
                if file.startswith(plant) or file.startswith("potted_" + plant):
                    file_path = os.path.join(folder, file)
                    try:
                        os.remove(file_path)
                        print(f"Удалено: {file}")
                        deleted_count += 1
                    except Exception as e:
                        print(f"Ошибка при удалении {file}: {e}")
                    break # Файл удален, переходим к следующему

    print(f"\nГотово! Вырезано {deleted_count} файлов.")
    print("Грибы, одиночный папоротник и мелкие цветы снова стали ванильными.")
    print("short_grass, tall_grass, large_fern и двойные цветы остались нетронутыми!")

if __name__ == "__main__":
    remove_unwanted_plants()