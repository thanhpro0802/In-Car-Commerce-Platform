from PIL import Image

img = Image.open("scratch/img3_car_raw.png")
width, height = img.size

# Let's print an ASCII representation of the image
# We will map pixels to characters based on color
for y in range(height):
    line = ""
    for x in range(width):
        r, g, b, a = img.getpixel((x, y))
        # Determine character representation
        # Red car body
        if r > 130 and g < 100 and b < 100:
            line += "R"
        # Blue route line
        elif b > 180 and r < 120 and g < 120:
            line += "B"
        # White arrow or white text
        elif r > 200 and g > 200 and b > 200:
            line += "W"
        # Dark pixels (windows, tires, shadows)
        elif r < 80 and g < 80 and b < 80:
            line += "D"
        # Others
        else:
            line += "."
    print(line)
