import os
import math
from PIL import Image

# --- НАСТРОЙКИ ПУТЕЙ ---
INPUT_DIR = "input"
# Указываем точный абсолютный путь до папки с текстурами. 
# Буква 'r' перед кавычками обязательна, чтобы пути Windows читались правильно.
TARGET_TEX_DIR = r"C:\Users\godbless\Desktop\dsds\grassgen\Izmaost's Animated Flowers 1.21.4\assets\minecraft\textures\block"

def create_waving_animation(input_path, output_paths, plant_type, frames=15, max_shift=2):
    try:
        img = Image.open(input_path).convert("RGBA")
    except Exception as e:
        print(f"Ошибка с файлом {input_path}: {e}")
        return

    width, height = img.size
    spritesheet = Image.new("RGBA", (width, height * frames))

    for f in range(frames):
        sway_multiplier = math.sin((f / frames) * 2 * math.pi)
        frame_img = Image.new("RGBA", (width, height))

        for y in range(height):
            # --- УМНАЯ ЛОГИКА КОЛЫХАНИЯ ---
            if plant_type == "short":
                # Обычные: нижние 30% стоят, верх шатается
                if y < height * 0.7:
                    intensity = 1.0 - (y / (height * 0.7))
                    shift = max_shift * intensity * sway_multiplier
                else:
                    shift = 0

            elif plant_type == "bottom":
                # Низ двойных: нижние 50% стоят, верх шатается на 30% от максимума (для стыка)
                if y < height * 0.5:
                    intensity = 1.0 - (y / (height * 0.5))
                    shift = (max_shift * 0.3) * intensity * sway_multiplier
                else:
                    shift = 0

            elif plant_type == "top":
                # Верх двойных: низ шатается на 30% (идеальный стык), макушка на 100%
                intensity = 0.3 + 0.7 * (1.0 - (y / height))
                shift = max_shift * intensity * sway_multiplier

            shift = int(round(shift))

            # Сдвиг пикселей
            for x in range(width):
                pixel = img.getpixel((x, y))
                if pixel[3] == 0: # Пропускаем прозрачные
                    continue
                
                new_x = x + shift
                if 0 <= new_x < width:
                    frame_img.putpixel((new_x, y), pixel)

        # Вклеиваем кадр
        spritesheet.paste(frame_img, (0, f * height))

    # Раскидываем готовую анимацию во все найденные вариации в ресурспаке
    for out_path in output_paths:
        spritesheet.save(out_path)
        print(f"[{plant_type.upper()}] Обновлено: {os.path.basename(out_path)}")

# Проверки папок
if not os.path.exists(INPUT_DIR):
    os.makedirs(INPUT_DIR)
    print(f"Папка {INPUT_DIR} пуста. Закинь текстуры.")
    exit()

if not os.path.exists(TARGET_TEX_DIR):
    print(f"ОШИБКА: Не найдена папка текстур ресурспака:\n{TARGET_TEX_DIR}")
    exit()

print("Запуск умной генерации и интеграции...\n")

rp_files = os.listdir(TARGET_TEX_DIR)

for filename in os.listdir(INPUT_DIR):
    if not filename.endswith(".png"):
        continue

    base_name = filename.replace(".png", "")
    input_path = os.path.join(INPUT_DIR, filename)

    # Определяем тип для умной анимации
    if "_bottom" in base_name:
        plant_type = "bottom"
    elif "_top" in base_name or "sunflower_front" in base_name or "sunflower_back" in base_name:
        plant_type = "top"
    else:
        plant_type = "short"

    # Ищем оригиналы и вариации в ресурспаке
    output_paths = []
    for rp_file in rp_files:
        if rp_file.startswith(base_name) and rp_file.endswith(".png"):
            # Проверяем суффикс, чтобы tall_grass не перезаписал tall_grass_top
            suffix = rp_file[len(base_name):-4]
            if suffix == "" or suffix.isdigit():
                output_paths.append(os.path.join(TARGET_TEX_DIR, rp_file))

    if output_paths:
        create_waving_animation(input_path, output_paths, plant_type, frames=15, max_shift=2)
    else:
        print(f"Пропущен: {filename} (не используется в ресурспаке)")

print("\nВсё готово! Ресурспак обновлен.")