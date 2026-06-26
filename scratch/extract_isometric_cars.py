import os
from PIL import Image

image_path = r"C:\Drive_D\20252\Android automative\most-common-auto-accidents-car-types-angle-collisions-isometric-set-with-sedan-saloon-hatchback-van-\2108.i201.035.F.m004.c9.car accidents isometric.jpg"
output_dir = "scratch/isometric_cars"
os.makedirs(output_dir, exist_ok=True)

if not os.path.exists(image_path):
    print("Image not found.")
    exit(1)

# Open high-res image
orig_img = Image.open(image_path).convert("RGB")
orig_w, orig_h = orig_img.size
print(f"Original image size: {orig_w}x{orig_h}")

# Downscale to speed up BFS component labeling (max dimension 1000px)
scale_factor = max(orig_w, orig_h) / 1000.0
down_w = int(orig_w / scale_factor)
down_h = int(orig_h / scale_factor)

down_img = orig_img.resize((down_w, down_h), Image.Resampling.BILINEAR)
print(f"Downscaled image size: {down_w}x{down_h}")

# Create mask on downscaled image (using load() for maximum speed)
pixels = down_img.load()
mask = [[False] * down_h for _ in range(down_w)]
for x in range(down_w):
    for y in range(down_h):
        r, g, b = pixels[x, y]
        # Background is white (255, 255, 255)
        if r < 245 or g < 245 or b < 245:
            mask[x][y] = True

# BFS component labeling on downscaled image
visited = [[False] * down_h for _ in range(down_w)]
components = []

for x in range(down_w):
    for y in range(down_h):
        if mask[x][y] and not visited[x][y]:
            queue = [(x, y)]
            visited[x][y] = True
            comp = []
            head = 0
            while head < len(queue):
                cx, cy = queue[head]
                head += 1
                comp.append((cx, cy))
                
                # Check 8 neighbors
                for dx, dy in [(-1,0), (1,0), (0,-1), (0,1), (-1,-1), (-1,1), (1,-1), (1,1)]:
                    nx, ny = cx + dx, cy + dy
                    if 0 <= nx < down_w and 0 <= ny < down_h:
                        if mask[nx][ny] and not visited[nx][ny]:
                            visited[nx][ny] = True
                            queue.append((nx, ny))
            # Keep components of reasonable size
            if len(comp) > 20:
                components.append(comp)

print(f"Found {len(components)} objects in downscaled image.")

# Crop and save each component from high-res image
count = 0
for idx, comp in enumerate(components):
    xs = [p[0] for p in comp]
    ys = [p[1] for p in comp]
    min_x, max_x = min(xs), max(xs)
    min_y, max_y = min(ys), max(ys)
    
    # Map back to original coordinate system
    orig_min_x = int(min_x * scale_factor)
    orig_max_x = int(max_x * scale_factor)
    orig_min_y = int(min_y * scale_factor)
    orig_max_y = int(max_y * scale_factor)
    
    w = orig_max_x - orig_min_x + 1
    h = orig_max_y - orig_min_y + 1
    
    # Crop with padding
    padding = 20
    crop_box = (
        max(0, orig_min_x - padding),
        max(0, orig_min_y - padding),
        min(orig_w, orig_max_x + padding),
        min(orig_h, orig_max_y + padding)
    )
    
    cropped = orig_img.crop(crop_box)
    
    # Create RGBA copy to make white background transparent
    cropped_rgba = cropped.convert("RGBA")
    c_pixels = cropped.load()
    rgba_pixels = cropped_rgba.load()
    
    for cx in range(cropped.width):
        for cy in range(cropped.height):
            r, g, b = c_pixels[cx, cy]
            # Convert background to transparent
            if r > 248 and g > 248 and b > 248:
                rgba_pixels[cx, cy] = (0, 0, 0, 0)
                    
    filename = f"scene_{count}.png"
    cropped_rgba.save(os.path.join(output_dir, filename))
    print(f"Saved: {filename} (size: {w}x{h})")
    count += 1
