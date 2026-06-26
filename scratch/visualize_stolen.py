from PIL import Image

img = Image.open("scratch/stolen_car.png")
width, height = img.size

for y in range(height):
    line = ""
    for x in range(width):
        r, g, b, a = img.getpixel((x, y))
        if a == 0:
            line += "."
        elif r > 100 and g < 115 and b < 115:
            line += "R"
        else:
            line += "D"
    print(line)
