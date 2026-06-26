from PIL import Image

path3 = r'C:\Users\Nguyen Thanh\.gemini\antigravity\brain\1d61f935-2fda-463b-b6ce-3ba26d01b3f5\media__1781743681758.png'
img = Image.open(path3).convert("RGBA")

# Crop box containing the car
crop_box = (257, 570, 277, 586)
car_crop = img.crop(crop_box)

width, height = car_crop.size
segmented = Image.new("RGBA", (width, height), (0, 0, 0, 0))

# Segment based on colors
for y in range(height):
    for x in range(width):
        r, g, b, a = car_crop.getpixel((x, y))
        is_red = (r > 100 and g < 115 and b < 115) or (r > 90 and g < 75 and b < 75)
        is_dark = (r < 90 and g < 90 and b < 90)
        
        if is_red or is_dark:
            segmented.putpixel((x, y), (r, g, b, 255))

# Keep only the largest connected component of non-transparent pixels
visited = [[False] * height for _ in range(width)]
components = []

for x in range(width):
    for y in range(height):
        r, g, b, a = segmented.getpixel((x, y))
        if a > 0 and not visited[x][y]:
            # BFS to find component
            queue = [(x, y)]
            visited[x][y] = True
            comp = []
            head = 0
            while head < len(queue):
                cx, cy = queue[head]
                head += 1
                comp.append((cx, cy))
                for dx, dy in [(-1, 0), (1, 0), (0, -1), (0, 1), (-1, -1), (-1, 1), (1, -1), (1, 1)]:
                    nx, ny = cx + dx, cy + dy
                    if 0 <= nx < width and 0 <= ny < height:
                        nr, ng, nb, na = segmented.getpixel((nx, ny))
                        if na > 0 and not visited[nx][ny]:
                            visited[nx][ny] = True
                            queue.append((nx, ny))
            components.append(comp)

if components:
    # Find the largest component (the car body + tires/windows)
    largest_comp = max(components, key=len)
    
    # Create a new image with ONLY the largest component
    final_segmented = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    for x, y in largest_comp:
        r, g, b, a = segmented.getpixel((x, y))
        final_segmented.putpixel((x, y), (r, g, b, a))
    segmented = final_segmented

# Trim transparent borders
bbox = segmented.getbbox()
if bbox:
    segmented = segmented.crop(bbox)

# Upscale (256x256 size)
target_size = 256
upscaled = segmented.resize((target_size, target_size), Image.Resampling.LANCZOS)

# Rotate clockwise by 25 degrees
rotated = upscaled.rotate(25, resample=Image.Resampling.BICUBIC, expand=True)

# Center rotated image on transparent canvas
final_canvas = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
rot_w, rot_h = rotated.size
offset_x = (256 - rot_w) // 2
offset_y = (256 - rot_h) // 2
final_canvas.paste(rotated, (offset_x, offset_y), rotated)

# Save directly to drawable
final_canvas.save("app/src/main/res/drawable/ic_car_red_3d.png")
print("Successfully generated clean 3D car icon with connected component analysis.")
