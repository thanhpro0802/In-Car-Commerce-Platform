import os
from PIL import Image

input_dir = "scratch/isometric_cars"
output_dir = "scratch/isometric_cars"

scenes = [f"scene_{i}.png" for i in range(6)]
red_car_count = 0

for scene_name in scenes:
    scene_path = os.path.join(input_dir, scene_name)
    if not os.path.exists(scene_path):
        continue
        
    # Open scene
    img = Image.open(scene_path).convert("RGBA")
    width, height = img.size
    print(f"Scanning {scene_name} ({width}x{height}) for red cars...")
    
    # Create mask of red pixels
    # Stricter red check
    red_mask = [[False] * height for _ in range(width)]
    pixels = img.load()
    for x in range(width):
        for y in range(height):
            r, g, b, a = pixels[x, y]
            # Ignore transparent background pixels
            if a > 0:
                if r > 140 and g < 100 and b < 100:
                    red_mask[x][y] = True
                    
    # Connected components on red pixels
    visited = [[False] * height for _ in range(width)]
    for x in range(width):
        for y in range(height):
            if red_mask[x][y] and not visited[x][y]:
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
                        if 0 <= nx < width and 0 <= ny < height:
                            if red_mask[nx][ny] and not visited[nx][ny]:
                                visited[nx][ny] = True
                                queue.append((nx, ny))
                
                # Check component size
                xs = [p[0] for p in comp]
                ys = [p[1] for p in comp]
                min_x, max_x = min(xs), max(xs)
                min_y, max_y = min(ys), max(ys)
                w = max_x - min_x + 1
                h = max_y - min_y + 1
                
                # A high-res isometric car is typically 150-450 pixels wide/tall
                if 80 <= w <= 500 and 80 <= h <= 500 and len(comp) > 100:
                    # Crop the red car with padding of 30px to capture tires, windshield, and shadow
                    padding = 35
                    crop_box = (
                        max(0, min_x - padding),
                        max(0, min_y - padding),
                        min(width, max_x + padding),
                        min(height, max_y + padding)
                    )
                    cropped = img.crop(crop_box)
                    
                    # Make non-car background transparent
                    # Since the scene already has a transparent background, we only need to filter out
                    # pixels belonging to OTHER colliding cars or elements.
                    # We can use a flood fill or simple distance check, or since the background is transparent,
                    # we keep pixels that are red, dark, or transparent, and clear any other colored pixels (e.g. blue/green colliding car)
                    cropped_rgba = cropped.convert("RGBA")
                    c_pixels = cropped_rgba.load()
                    for cx in range(cropped.width):
                        for cy in range(cropped.height):
                            r, g, b, a = c_pixels[cx, cy]
                            if a > 0:
                                # Keep if red-ish, dark/grey/shadow (r,g,b similar), or light highlights
                                is_red = (r > 100 and g < 110 and b < 110)
                                is_dark_or_shadow = (r < 100 and g < 100 and b < 100) or (abs(r - g) < 20 and abs(g - b) < 20 and abs(r - b) < 20 and r < 180)
                                is_highlight = (r > 200 and g > 200 and b > 200)
                                
                                if not (is_red or is_dark_or_shadow or is_highlight):
                                    # Clear other colors (like a blue colliding car)
                                    c_pixels[cx, cy] = (0, 0, 0, 0)
                                    
                    # Save cropped red car
                    filename = f"red_car_{red_car_count}.png"
                    cropped_rgba.save(os.path.join(output_dir, filename))
                    print(f"Saved: {filename} from {scene_name} (size: {cropped.width}x{cropped.height}, red_pixels: {len(comp)})")
                    red_car_count += 1
