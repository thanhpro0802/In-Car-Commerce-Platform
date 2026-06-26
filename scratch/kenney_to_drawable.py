from PIL import Image, ImageFilter

src = r"C:\Drive_D\20252\Android automative\car\kenney_car-kit\Previews\sedan-sports.png"
dst = r"app\src\main\res\drawable\ic_car_3d.png"

img = Image.open(src).convert("RGBA")

# Thay doi goc xoay: 135 => -45 (nguoc 180 do) de sua huong xe
rotated = img.rotate(-45, resample=Image.Resampling.BICUBIC, expand=True)

bbox = rotated.getbbox()
if bbox:
    rotated = rotated.crop(bbox)

# Upscale 4x giu nen pixel-art 3D
big = rotated.resize((rotated.width * 4, rotated.height * 4), Image.Resampling.NEAREST)
big = big.filter(ImageFilter.SMOOTH)

S = max(big.size[0], big.size[1]) + 24
canvas = Image.new("RGBA", (S, S), (0, 0, 0, 0))
ox = (S - big.width)  // 2
oy = (S - big.height) // 2
canvas.paste(big, (ox, oy), big)

canvas.save(dst)
print(f"Done: {canvas.size}")
