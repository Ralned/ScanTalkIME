"""Draw a small, original icon for the modified IME (no third-party artwork)."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont


ROOT = Path(__file__).resolve().parents[1]
FONT = Path(r"C:\Windows\Fonts\msyhbd.ttc")
SIZE = 384


def lerp(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def make_master():
    img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    bg = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    px = bg.load()
    c1, c2 = (17, 60, 109), (10, 137, 132)
    for y in range(SIZE):
        for x in range(SIZE):
            t = min(1.0, (x * 0.55 + y * 0.45) / SIZE)
            px[x, y] = lerp(c1, c2, t) + (255,)

    mask = Image.new("L", (SIZE, SIZE), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, SIZE - 1, SIZE - 1), radius=92, fill=255)
    img.paste(bg, mask=mask)
    d = ImageDraw.Draw(img, "RGBA")

    font = ImageFont.truetype(str(FONT), 158)
    text = "扫语"
    box = d.textbbox((0, 0), text, font=font)
    tw, th = box[2] - box[0], box[3] - box[1]
    x = (SIZE - tw) // 2 - box[0]
    y = 119 - box[1]
    shadow = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    ImageDraw.Draw(shadow).text((x + 5, y + 8), text, font=font, fill=(3, 24, 50, 100))
    img = Image.alpha_composite(img, shadow)
    d = ImageDraw.Draw(img, "RGBA")
    d.text((x, y), text, font=font, fill=(255, 255, 255, 255))

    # An orange scanning beam and three short voice bars make the icon's role clear.
    d.rounded_rectangle((92, 302, 292, 322), radius=10, fill=(255, 180, 58, 255))
    d.rounded_rectangle((72, 309, 118, 315), radius=3, fill=(255, 210, 130, 210))
    for i, h in enumerate((14, 24, 14)):
        cx = 174 + i * 18
        d.rounded_rectangle((cx - 4, 349 - h // 2, cx + 4, 349 + h // 2), radius=4,
                            fill=(232, 250, 248, 220))
    return img


def main():
    master = make_master()
    targets = {
        "res/drawable-hdpi/app_high_icon.png": 72,
        "res/drawable-xhdpi/app_high_icon.png": 96,
        "res/drawable-xxhdpi/app_high_icon.png": 144,
    }
    work = ROOT / "work-ime"
    for rel, px in targets.items():
        out = work / rel
        out.parent.mkdir(parents=True, exist_ok=True)
        master.resize((px, px), Image.Resampling.LANCZOS).save(out, "PNG", optimize=True)
        print(f"wrote {out} ({px}px)")
    menu_icon = make_scan_menu_icon()
    menu_out = work / "res/drawable/ic_setting_scan.png"
    menu_out.parent.mkdir(parents=True, exist_ok=True)
    menu_icon.save(menu_out, "PNG", optimize=True)
    print(f"wrote {menu_out}")
    preview = ROOT / "build" / "icon-preview.png"
    preview.parent.mkdir(parents=True, exist_ok=True)
    master.save(preview)
    print(f"wrote {preview}")


def make_scan_menu_icon():
    """White scan-corners glyph used in the dark keyboard options list."""
    size = 200
    img = Image.new("RGBA", (size, size), (255, 255, 255, 0))
    d = ImageDraw.Draw(img)
    white = (255, 255, 255, 255)
    w = 12
    length = 38
    # Four scan-window corners.
    for x0, x1, y in ((40, 40 + length, 44), (160 - length, 160, 44),
                      (40, 40 + length, 156), (160 - length, 160, 156)):
        d.line((x0, y, x1, y), fill=white, width=w)
    d.line((40, 44, 40, 44 + length), fill=white, width=w)
    d.line((160, 44, 160, 44 + length), fill=white, width=w)
    d.line((40, 156 - length, 40, 156), fill=white, width=w)
    d.line((160, 156 - length, 160, 156), fill=white, width=w)
    # Scan beam and short text strokes inside the window.
    d.rounded_rectangle((32, 95, 168, 107), radius=6, fill=(255, 255, 255, 255))
    d.rounded_rectangle((70, 64, 130, 72), radius=4, fill=(255, 255, 255, 210))
    d.rounded_rectangle((70, 129, 130, 137), radius=4, fill=(255, 255, 255, 210))
    return img.resize((50, 50), Image.Resampling.LANCZOS)


if __name__ == "__main__":
    main()
