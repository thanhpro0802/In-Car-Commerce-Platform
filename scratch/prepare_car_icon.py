import os
from PIL import Image

car_path = "scratch/isometric_cars/red_car_0.png"
dest_path = "app/src/main/res/drawable/ic_car_red_3d.png"

if not os.path.exists(car_path):
    print(f"Error: {car_path} does not exist.")
    exit(1)

img = Image.open(car_path).convert("RGBA")

# In isometric view, the car is usually angled at 45 degrees.
# To make it face straight up, we rotate it by 45 degrees.
# Let's rotate it 45 degrees counter-clockwise (or clockwise depending on its original orientation).
# We expand the canvas during rotation to prevent clipping.
rotated = img.rotate(-45, resample=Image.Resampling.BICUBIC, expand=True)

# Trim transparent edges
bbox = rotated.getbbox()
if bbox:
    rotated = rotated.crop(bbox)

# Create a square canvas of 256x256 and center the car
final_canvas = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
w, h = rotated.size
offset_x = (256 - w) // 2
offset_y = (256 - h) // 2
final_canvas.paste(rotated, (offset_x, offset_y), rotated)

# Save directly to drawable
final_canvas.save(dest_path)
print("Successfully processed, rotated, and copied the isometric car icon to drawable/ic_car_red_3d.png")
