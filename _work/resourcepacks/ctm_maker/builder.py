import os
import sys
try:
    from PIL import Image
except ImportError:
    print("❌ ОШИБКА: Библиотека Pillow не установлена. Напиши в консоли: pip install Pillow")
    sys.exit(1)

# ==========================================
# КОНФИГУРАЦИЯ СВЯЗЕЙ (МЕНЯЙ ПОД СЕБЯ)
# Ключ - имя текстуры (без .png). 
# Значение - список блоков через пробел, поверх которых эта текстура будет "наползать".
# ==========================================
MATCH_BLOCKS = {
    "dirt": "dirt_path mud packed_mud mud_bricks bamboo_block cherry_planks oak_planks spruce_planks",
    "stone": "dirt dirt_path coarse_dirt rooted_dirt mud packed_mud",
    "sand": "dirt dirt_path grass_block stone",
    "gravel": "dirt grass_block stone sand",
    "grass_block": "stone stone_bricks dirt dirt_path coarse_dirt rooted_dirt mud clay sand gravel",
    "cobblestone": "dirt coarse_dirt rooted_dirt stone stone_bricks",
    "deepslate": "stone granite diorite andesite dirt coarse_dirt"
}

# Если у блока есть полупрозрачность (например, трава), слой должен быть translucent
# Для обычных (земля, камень) скрипт сам поставит cutout
TRANSLUCENT_BLOCKS = ["grass_block", "grass_block_side", "leaves"]

MASKS_DIR = "masks"
BASE_DIR = "base_textures"
OUTPUT_DIR = "output_ctm"

PROP_TEMPLATE = """matchBlocks= {blocks}
method=overlay
layer={layer}
tiles=0-16
connectTiles={target}
"""

def main():
    print("🚀 Запуск CTM-Генератора...\n")
    
    # Проверки
    if not os.path.exists(MASKS_DIR) or not os.path.exists(BASE_DIR):
        print("❌ ОШИБКА: Папки 'masks' или 'base_textures' не найдены рядом со скриптом!")
        sys.exit(1)
        
    os.makedirs(OUTPUT_DIR, exist_ok=True)

    # 1. Загрузка масок
    masks = {}
    for i in range(17):
        mask_path = os.path.join(MASKS_DIR, f"{i}.png")
        if not os.path.exists(mask_path):
            print(f"❌ ОШИБКА: В папке masks не хватает файла {i}.png!")
            sys.exit(1)
        
        # Вытаскиваем только альфа-канал
        img = Image.open(mask_path).convert("RGBA")
        masks[i] = img.split()[3] 
        
    print(f"✅ Загружено 17 масок-трафаретов.")

    # 2. Обработка базовых текстур
    processed_count = 0
    for filename in os.listdir(BASE_DIR):
        if not filename.endswith(".png"): 
            continue
            
        block_name = filename.replace(".png", "")
        print(f"⚙️  Обработка: {block_name}...")
        
        base_img = Image.open(os.path.join(BASE_DIR, filename)).convert("RGBA")
        
        # Создаем папку под блок
        block_out_dir = os.path.join(OUTPUT_DIR, block_name)
        os.makedirs(block_out_dir, exist_ok=True)
        
        # Генерируем 17 картинок
        for i, alpha_mask in masks.items():
            current_mask = alpha_mask
            # Ресайз маски под размер исходника (NEAREST сохраняет четкие пиксели)
            if current_mask.size != base_img.size:
                current_mask = current_mask.resize(base_img.size, Image.NEAREST)
                
            out_img = base_img.copy()
            out_img.putalpha(current_mask)
            out_img.save(os.path.join(block_out_dir, f"{i}.png"))
            
        # Определяем слой и блоки для .properties
        layer_type = "translucent" if block_name in TRANSLUCENT_BLOCKS else "cutout"
        blocks_to_match = MATCH_BLOCKS.get(block_name, "stone dirt") # default fallback
        
        prop_path = os.path.join(block_out_dir, f"{block_name}.properties")
        with open(prop_path, "w", encoding="utf-8") as f:
            f.write(PROP_TEMPLATE.format(
                blocks=blocks_to_match, 
                layer=layer_type, 
                target=block_name
            ))
            
        processed_count += 1

    print(f"\n🎉 ГОТОВО! Успешно обработано текстур: {processed_count}.")
    print(f"📂 Забирай готовые папки из: {OUTPUT_DIR}")

if __name__ == "__main__":
    main()