"""Generate raster app icons and favicon.ico from the GALAXY MAP mark."""

from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
IMG = ROOT / "assets" / "img"
SIZE = 512
SCALE = SIZE / 32
STROKE = max(2, round(1.9 * SCALE))
BACKGROUND = (7, 9, 10, 255)
INK = (212, 231, 239, 255)

image = Image.new("RGBA", (SIZE, SIZE), BACKGROUND)
draw = ImageDraw.Draw(image)


def line(start, end):
    draw.line(
        (
            round(start[0] * SCALE),
            round(start[1] * SCALE),
            round(end[0] * SCALE),
            round(end[1] * SCALE),
        ),
        fill=INK,
        width=STROKE,
    )


# Coordinate aperture.
line((5, 12), (5, 5))
line((5, 5), (12, 5))
line((20, 5), (27, 5))
line((27, 5), (27, 12))
line((27, 20), (27, 27))
line((27, 27), (20, 27))
line((12, 27), (5, 27))
line((5, 27), (5, 20))
# Bearing vector.
line((11, 21), (20, 11))
draw.ellipse(
    (
        round(14.2 * SCALE),
        round(14.2 * SCALE),
        round(17.2 * SCALE),
        round(17.2 * SCALE),
    ),
    fill=INK,
)

IMG.mkdir(parents=True, exist_ok=True)
image.save(IMG / "app-icon-512.png", "PNG")
image.resize((192, 192), Image.Resampling.LANCZOS).save(IMG / "app-icon-192.png", "PNG")
image.resize((180, 180), Image.Resampling.LANCZOS).save(IMG / "apple-touch-icon.png", "PNG")
image.save(ROOT / "favicon.ico", format="ICO", sizes=[(16, 16), (32, 32), (48, 48)])
print("Icons generated in", IMG, "and", ROOT / "favicon.ico")
