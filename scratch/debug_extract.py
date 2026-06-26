import os
from PIL import Image

image_path = r"C:\Drive_D\20252\Android automative\most-common-auto-accidents-car-types-angle-collisions-isometric-set-with-sedan-saloon-hatchback-van-\2108.i201.035.F.m004.c9.car accidents isometric.jpg"

if not os.path.exists(image_path):
    print("Image not found.")
    exit(1)

orig_img = Image.open(image_path).convert("RGB")
orig_w, orig_h = orig_img.size

scale_factor = max(orig_w, orig_h) / 1000.0
down_w = int(orig_w / scale_factor)
down_h = int(orig_h / scale_factor)

down_img = orig_img.resize((down_w, down_h), Image.Resampling.BILINEAR)
pixels = down_img.load()

mask = [[False] * down_h for _ in range(down_w)]
for x in range(down_w):
    for y in range(down_h):
        r, g, b = pixels[x, y]
        if r < 245 or g < 245 or b < 245:
            mask[x][y] = True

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
                for dx, dy in [(-1,0), (1,0), (0,-1), (0,1), (-1,-1), (-1,1), (1,-1), (1,1)]:
                    nx, ny = cx + dx, cy + dy
                    if 0 <= nx < down_w and 0 <= ny < down_h:
                        if mask[nx][ny] and not visited[nx][ny]:
                            visited[nx][ny] = True
                            queue.append((nx, ny))
            if len(comp) > 20:
                components.append(comp)

for idx, comp in enumerate(components):
    xs = [p[0] for p in comp]
    ys = [p[1] for p in comp]
    min_x, max_x = min(xs), max(xs)
    min_y, max_y = min(ys), max(ys)
    
    orig_min_x = int(min_x * scale_factor)
    orig_max_x = int(max_x * scale_factor)
    orig_min_y = int(min_y * scale_factor)
    orig_max_y = int(max_y * scale_factor)
    
    w = orig_max_x - orig_min_x + 1
    h = orig_max_y - orig_min_y + 1
    print(f"Component {idx}: size={len(comp)}, w={w}, h={h}, downscaled_w={max_x - min_x + 1}, downscaled_h={max_y - min_y + 1}")
