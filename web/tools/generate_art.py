"""Generate the local, royalty-free visual assets used by the GALAXY MAP site.

The artwork is procedural (numpy + Pillow) so the website does not depend on
third-party stock photography. Run from the repository root:

    python web/tools/generate_art.py
"""

from __future__ import annotations

import math
import random
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageOps

ROOT = Path(__file__).resolve().parents[1]
IMG = ROOT / "assets" / "img"
SCREENS = IMG / "screens"
SRC_SCREENS = ROOT.parent / "docs" / "screenshots"

IMG.mkdir(parents=True, exist_ok=True)
SCREENS.mkdir(parents=True, exist_ok=True)


def smooth_noise(width: int, height: int, seed: int, octaves: tuple[int, ...] = (8, 20, 56, 140)) -> np.ndarray:
    rng = np.random.default_rng(seed)
    acc = np.zeros((height, width), dtype=np.float32)
    weight_sum = 0.0
    for i, cells in enumerate(octaves):
        small_w = max(2, cells)
        small_h = max(2, int(cells * height / width))
        base = rng.random((small_h, small_w)).astype(np.float32)
        layer = Image.fromarray((base * 255).astype(np.uint8), "L").resize(
            (width, height), Image.Resampling.BICUBIC
        )
        layer = ImageOps.autocontrast(layer)
        weight = 1.0 / (i + 1.35)
        acc += np.asarray(layer, dtype=np.float32) / 255.0 * weight
        weight_sum += weight
    acc /= max(weight_sum, 1e-6)
    return np.clip(acc, 0, 1)


def stars_layer(width: int, height: int, seed: int, count: int, bright_count: int = 6) -> np.ndarray:
    rng = random.Random(seed)
    canvas = Image.new("RGB", (width, height), (0, 0, 0))
    draw = ImageDraw.Draw(canvas)
    for _ in range(count):
        x = rng.uniform(0, width)
        y = rng.uniform(0, height)
        v = int(30 + rng.random() ** 2.2 * 110)
        draw.point((x, y), fill=(v, v + 2, v + 3))
    glow = Image.new("RGB", (width, height), (0, 0, 0))
    gdraw = ImageDraw.Draw(glow)
    for _ in range(bright_count):
        x = rng.uniform(0, width)
        y = rng.uniform(0, height)
        radius = rng.uniform(2.4, 7.0)
        gdraw.ellipse((x - radius, y - radius, x + radius, y + radius), fill=(105, 122, 129))
        gdraw.line((x - radius * 6, y, x + radius * 6, y), fill=(45, 54, 58), width=1)
        gdraw.line((x, y - radius * 6, x, y + radius * 6), fill=(45, 54, 58), width=1)
    glow = glow.filter(ImageFilter.GaussianBlur(radius=3.5))
    canvas = Image.fromarray(np.maximum(np.asarray(canvas), np.asarray(glow)))
    return np.asarray(canvas, dtype=np.float32) / 255.0


def starfield(width: int, height: int, seed: int, density: int = 820) -> Image.Image:
    rng = np.random.default_rng(seed)
    base = np.zeros((height, width, 3), dtype=np.float32)
    base += np.array([5, 7, 8], dtype=np.float32) / 255.0
    noise = smooth_noise(width, height, seed + 2, (6, 16, 48, 120))
    vignette = np.clip(
        1.2
        - 0.55
        * (
            ((np.linspace(0, 1, width)[None, :] - 0.54) ** 2)
            + ((np.linspace(0, 1, height)[:, None] - 0.45) ** 2)
        ),
        0,
        1,
    )
    dust = np.clip((noise - 0.48) * 2.2, 0, 1) * vignette
    base += dust[..., None] * np.array([21, 27, 31], dtype=np.float32) / 255.0
    stars = stars_layer(width, height, seed + 11, density, bright_count=5)
    base += stars * np.array([0.9, 0.96, 1.0], dtype=np.float32)
    grain = rng.normal(0, 0.004, (height, width, 1)).astype(np.float32)
    base = np.clip(base + grain, 0, 1)
    return Image.fromarray((base * 255).astype(np.uint8), "RGB")


def planet() -> Image.Image:
    size = 1500
    radius = size * 0.47
    cy = size * 0.50
    cx = size * 0.50
    yy, xx = np.mgrid[0:size, 0:size].astype(np.float32)
    dx = (xx - cx) / radius
    dy = (yy - cy) / radius
    rr = np.sqrt(dx * dx + dy * dy)
    inside = np.clip((1.0 - rr) * radius / 1.8, 0, 1)
    z = np.sqrt(np.clip(1.0 - rr * rr, 0, 1))
    normal = np.stack([dx, dy, z], axis=-1)
    light = np.array([-0.58, -0.66, 0.48], dtype=np.float32)
    light /= np.linalg.norm(light)
    diff = np.clip((normal * light).sum(axis=-1), 0, 1)

    n1 = smooth_noise(size, size, 19, (10, 24, 70, 180))
    n2 = smooth_noise(size, size, 42, (18, 42, 110, 260))
    broad = np.sin(yy * 0.012 + n1 * 7.0) * 0.5 + 0.5
    fine = (n2 - 0.5) * 0.34
    surface = np.clip(0.19 + diff * 0.72 + broad * 0.12 + fine, 0, 1)

    base_dark = np.array([7, 9, 11], dtype=np.float32) / 255.0
    base_mid = np.array([31, 37, 40], dtype=np.float32) / 255.0
    base_light = np.array([105, 120, 127], dtype=np.float32) / 255.0
    colour = base_dark[None, None, :] + (base_mid - base_dark)[None, None, :] * surface[..., None]
    colour += (base_light - base_mid)[None, None, :] * (surface**4)[..., None] * 0.9

    rim = np.clip((rr - 0.905) / 0.105, 0, 1) * (1 - np.clip((rr - 1.0) / 0.025, 0, 1))
    rim = np.clip(rim, 0, 1) ** 1.5
    colour += rim[..., None] * np.array([86, 121, 136], dtype=np.float32) / 255.0 * 0.5
    colour += (np.clip(1 - z, 0, 1) ** 9)[..., None] * np.array([95, 130, 143], dtype=np.float32) / 255.0 * 0.25

    alpha = np.clip(inside + rim * 0.55, 0, 1)
    # A thin atmospheric halo just outside the disc.
    halo = np.exp(-((rr - 1.0) / 0.018) ** 2) * 0.34
    halo_rgb = np.array([74, 106, 120], dtype=np.float32) / 255.0
    colour = colour * alpha[..., None] + halo_rgb[None, None, :] * halo[..., None] * (1 - alpha[..., None])
    alpha = np.clip(alpha + halo, 0, 1)

    rgba = np.dstack([np.clip(colour, 0, 1) * alpha[..., None], alpha])
    rgba = (rgba * 255).astype(np.uint8)
    image = Image.fromarray(rgba, "RGBA")
    # Very small amount of diffusion, but no artificial glow.
    image = image.filter(ImageFilter.GaussianBlur(0.35))
    return image


def danger_field(width: int = 2200, height: int = 1250) -> Image.Image:
    rng = np.random.default_rng(77)
    base = starfield(width, height, 77, density=640)
    base_np = np.asarray(base, dtype=np.float32) / 255.0
    yy, xx = np.mgrid[0:height, 0:width].astype(np.float32)
    cx, cy = width * 0.66, height * 0.51

    # Rotated disk coordinates.
    angle = math.radians(-14)
    xr = (xx - cx) * math.cos(angle) - (yy - cy) * math.sin(angle)
    yr = (xx - cx) * math.sin(angle) + (yy - cy) * math.cos(angle)
    ex = xr / 1.85
    ey = yr / 0.42
    e = np.sqrt(ex * ex + ey * ey)

    noise = smooth_noise(width, height, 303, (9, 24, 60, 150))
    noise2 = smooth_noise(width, height, 907, (14, 38, 90, 220))
    inner = np.clip((e - 148) / 140, 0, 1)
    outer = 1 - np.clip((e - 430) / 420, 0, 1)
    band = np.clip(inner * outer, 0, 1) ** 1.3
    filaments = np.clip((noise * 0.7 + noise2 * 0.3 - 0.28) * 1.75, 0, 1)
    intensity = band * (0.13 + filaments * 0.86)

    warm = np.array([147, 94, 76], dtype=np.float32) / 255.0
    pale = np.array([210, 190, 171], dtype=np.float32) / 255.0
    cool = np.array([94, 118, 126], dtype=np.float32) / 255.0
    tint = warm[None, None, :] * (0.55 + 0.45 * filaments[..., None])
    tint += pale[None, None, :] * np.clip((e - 185) / 190, 0, 1)[..., None] * 0.34
    base_np += tint * intensity[..., None] * 0.82

    # Bright photon ring around the shadow.
    photon = np.exp(-((e - 186) / 11) ** 2)
    base_np += photon[..., None] * np.array([0.62, 0.56, 0.49], dtype=np.float32) * 0.52

    # Shadow.
    shadow = np.clip((180 - e) / 74, 0, 1)
    base_np *= (1 - shadow[..., None] * 0.985)

    # Lensed upper arc.
    arc = np.exp(-((e - 327) / 20) ** 2) * np.clip((cy - yy) / (height * 0.3), 0, 1)
    base_np += arc[..., None] * cool[None, None, :] * 0.22

    # Graphite storm veils, low contrast.
    veil = np.clip(smooth_noise(width, height, 1009, (7, 18, 42, 110)) - 0.53, 0, 1)
    base_np += veil[..., None] * np.array([30, 39, 44], dtype=np.float32) / 255.0 * 0.5

    grain = rng.normal(0, 0.006, (height, width, 1)).astype(np.float32)
    base_np = np.clip(base_np + grain, 0, 1)
    return Image.fromarray((base_np * 255).astype(np.uint8), "RGB")


def resize_screenshot(src: Path, dst: Path, width: int = 900) -> None:
    image = Image.open(src).convert("RGB")
    # Remove the host Android status bar and gesture strip while retaining the app UI.
    w, h = image.size
    top = int(h * 0.033)
    bottom = int(h * 0.013)
    image = image.crop((0, top, w, h - bottom))
    ratio = width / image.width
    image = image.resize((width, int(image.height * ratio)), Image.Resampling.LANCZOS)
    image.save(dst, "WEBP", quality=82, method=6)


if __name__ == "__main__":
    print("Building starfield and planet…")
    starfield(2200, 1200, 511, density=1100).save(
        IMG / "starfield.webp", "WEBP", quality=82, method=6
    )
    starfield(2400, 1050, 912, density=1300).save(
        IMG / "deep-field.webp", "WEBP", quality=82, method=6
    )
    planet().save(IMG / "planet.webp", "WEBP", quality=90, method=6)
    print("Building danger field…")
    danger_field().save(IMG / "danger-field.webp", "WEBP", quality=86, method=6)

    mapping = {
        "map.png": "map.webp",
        "search.png": "search.webp",
        "detail.png": "detail.webp",
        "route.png": "route.webp",
        "navigation.png": "navigation.webp",
        "navigation_event.png": "event.webp",
    }
    print("Optimising app screenshots…")
    for src_name, dst_name in mapping.items():
        source = SRC_SCREENS / src_name
        if source.exists():
            resize_screenshot(source, SCREENS / dst_name)
            print("  ", dst_name)
    print("Done.")
