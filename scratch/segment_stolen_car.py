from PIL import Image

path3 = r'C:\Users\Nguyen Thanh\.gemini\antigravity\brain\1d61f935-2fda-463b-b6ce-3ba26d01b3f5\media__1781743681758.png'
img = Image.open(path3).convert("RGBA")

# Bounding box of the car in screenshot 3 based on pixel analysis:
# x: 257 to 277 (width 20)
# y: 570 to 586 (height 16)
crop_box = (257, 570, 277, 586)
car_crop = img.crop(crop_box)

width, height = car_crop.size
final_img = Image.new("RGBA", (width, height), (0, 0, 0, 0))

# Smart segmentation: keep red body and dark elements, make others transparent
for y in range(height):
    for x in range(width):
        r, g, b, a = car_crop.getpixel((x, y))
        
        is_red = (r > 120 and g < 115 and b < 115) or (r > 100 and g < 75 and b < 75)
        is_dark = (r < 90 and g < 90 and b < 90)
        
        # Keep if it is part of the car (red or dark windows/shadows/tires)
        if is_red or is_dark:
            # Smooth transparency slightly for edges
            final_img.putpixel((x, y), (r, g, b, 255))
        else:
            # Background pixels (roads, map, etc.) -> transparent
            final_img.putpixel((x, y), (0, 0, 0, 0))

# Save the extracted icon
final_img.save("scratch/stolen_car.png")
print("Successfully extracted and saved stolen_car.png")
