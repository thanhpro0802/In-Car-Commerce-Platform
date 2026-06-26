from PIL import Image
import os

# Load the sedan-sports preview image (already has transparent background)
car_path = r"C:\Drive_D\20252\Android automative\car\kenney_car-kit\Previews\sedan-sports.png"
dest_path = r"app\src\main\res\drawable\ic_car_red_3d.png"

img = Image.open(car_path).convert("RGBA")
print(f"Original size: {img.size}")

# The Kenney preview images are isometric (viewed from the side-front).
# For a map marker we need the car to point roughly "up" on screen.
# The car faces right in the preview, so we rotate CCW by 90 degrees.
rotated = img.rotate(90, resample=Image.Resampling.BICUBIC, expand=True)

# Trim transparent edges
bbox = rotated.getbbox()
if bbox:
    rotated = rotated.crop(bbox)

print(f"After rotate + trim: {rotated.size}")

# Create a clean square 256x256 canvas and center the car
canvas_size = 256
final_canvas = Image.new("RGBA", (canvas_size, canvas_size), (0, 0, 0, 0))

# Scale the car so it fits nicely inside 220x220 (leaving ~18px margin on each side)
max_dim = 220
rw, rh = rotated.size
scale = min(max_dim / rw, max_dim / rh)
new_w = int(rw * scale)
new_h = int(rh * scale)
scaled = rotated.resize((new_w, new_h), Image.Resampling.LANCZOS)

# Paste centered
ox = (canvas_size - new_w) // 2
oy = (canvas_size - new_h) // 2
final_canvas.paste(scaled, (ox, oy), scaled)

# Save
final_canvas.save(dest_path)
print(f"Saved to {dest_path}")
print(f"Final size: {final_canvas.size}")
