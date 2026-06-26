from PIL import Image

img = Image.open("app/src/main/res/drawable/ic_car_red_3d.png")
small_img = img.resize((40, 40))

for y in range(40):
    line = ""
    for x in range(40):
        r, g, b, a = small_img.getpixel((x, y))
        if a < 50:
            line += "."
        elif r > 100 and g < 115 and b < 115:
            line += "R"
        else:
            line += "D"
    print(line)
