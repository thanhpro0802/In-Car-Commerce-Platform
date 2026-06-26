from PIL import Image

path3 = r'C:\Users\Nguyen Thanh\.gemini\antigravity\brain\1d61f935-2fda-463b-b6ce-3ba26d01b3f5\media__1781743681758.png'
img = Image.open(path3).convert("RGBA")

# Center: x=264, y=579
# Dump a 32x32 window: x from 248 to 280, y from 563 to 595
for y in range(563, 595):
    line_parts = []
    for x in range(248, 280):
        r, g, b, a = img.getpixel((x, y))
        # Format as RGB hex
        line_parts.append(f"{r:02X}{g:02X}{b:02X}")
    print(" ".join(line_parts))
