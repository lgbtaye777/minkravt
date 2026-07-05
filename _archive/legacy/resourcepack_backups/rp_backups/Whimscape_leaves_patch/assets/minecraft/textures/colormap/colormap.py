from pathlib import Path
from PIL import Image


# Пути к исходным colormap'ам
INPUTS = {
    "grass": Path("grass.png"),
    "foliage": Path("foliage.png"),
}

# Куда сохранить версии для Polytone-патча
OUTPUT_DIR = Path("assets/snowy_vegetation/polytone/colormaps")

# Насколько широкую снежную область делать справа.
# 1 = только последняя колонка.
# 8-16 = безопаснее, если Polytone sampling чуть интерполирует цвет.
SNOW_BAND_WIDTH = 16

# Базовые снежные цвета.
# Лучше не чистый #FFFFFF, иначе трава/листва может выглядеть плоско.
SNOW_TOP = (244, 247, 244)      # светлый снег
SNOW_MID = (230, 236, 230)      # мягкий серо-белый
SNOW_BOTTOM = (210, 220, 210)   # слегка холодная тень


def lerp(a: int, b: int, t: float) -> int:
    return round(a + (b - a) * t)


def lerp_rgb(c1: tuple[int, int, int], c2: tuple[int, int, int], t: float) -> tuple[int, int, int]:
    return tuple(lerp(a, b, t) for a, b in zip(c1, c2))


def snow_color_for_y(y: int, height: int) -> tuple[int, int, int, int]:
    """
    Делает лёгкий вертикальный снежный градиент.
    Верх colormap светлее, низ чуть темнее.
    """
    t = y / max(1, height - 1)

    if t < 0.5:
        color = lerp_rgb(SNOW_TOP, SNOW_MID, t / 0.5)
    else:
        color = lerp_rgb(SNOW_MID, SNOW_BOTTOM, (t - 0.5) / 0.5)

    return (*color, 255)


def make_snowy_colormap(input_path: Path, output_path: Path) -> None:
    if not input_path.exists():
        raise FileNotFoundError(f"Не найден файл: {input_path}")

    img = Image.open(input_path).convert("RGBA")
    pixels = img.load()
    width, height = img.size

    band_width = min(SNOW_BAND_WIDTH, width)

    for x in range(width - band_width, width):
        # Чем правее, тем сильнее снег. Это помогает избежать резкого шва,
        # если colormap будет семплиться не идеально в самую последнюю колонку.
        x_t = (x - (width - band_width)) / max(1, band_width - 1)

        for y in range(height):
            original = pixels[x, y]
            snow = snow_color_for_y(y, height)

            # Плавно смешиваем старый цвет со снежным внутри правой полосы.
            mixed = tuple(
                lerp(original[i], snow[i], x_t)
                for i in range(4)
            )

            pixels[x, y] = mixed

    output_path.parent.mkdir(parents=True, exist_ok=True)
    img.save(output_path)
    print(f"Saved: {output_path}")


def main() -> None:
    make_snowy_colormap(INPUTS["grass"], OUTPUT_DIR / "snowy_grass.png")
    make_snowy_colormap(INPUTS["foliage"], OUTPUT_DIR / "snowy_foliage.png")


if __name__ == "__main__":
    main()