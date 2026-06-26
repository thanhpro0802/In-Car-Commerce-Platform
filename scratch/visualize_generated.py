from PIL import Image

path = r'C:\Users\Nguyen Thanh\.gemini\antigravity\brain\1d61f935-2fda-463b-b6ce-3ba26d01b3f5\car_red_3d_1781743734602.png'
img = Image.open(path).convert("RGBA")

# Resize to 40x40 to print a clear ASCII preview
small_img = img.resize((40, 40))

for y in range(40):
    line = ""
    for x in range(40):
        r, g, b, a = small_img.getpixel((x, y))
        # Check if pixel is white background (from generator)
        if r > 230 and g > 230 and b > 230:
            line += "."
        # Check if it is a red color (car body)
        elif r > 120 and g < 100 and b < 100:
            line += "R"
        else:
            line += "D"
    print(line)
