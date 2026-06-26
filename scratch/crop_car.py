import os
from PIL import Image

paths = {
    "img1": r'C:\Users\Nguyen Thanh\.gemini\antigravity\brain\1d61f935-2fda-463b-b6ce-3ba26d01b3f5\media__1781743673244.png',
    "img2": r'C:\Users\Nguyen Thanh\.gemini\antigravity\brain\1d61f935-2fda-463b-b6ce-3ba26d01b3f5\media__1781743678079.jpg',
    "img3": r'C:\Users\Nguyen Thanh\.gemini\antigravity\brain\1d61f935-2fda-463b-b6ce-3ba26d01b3f5\media__1781743681758.png'
}

for name, path in paths.items():
    if not os.path.exists(path):
        print(f"Path not found: {path}")
        continue
        
    img = Image.open(path).convert("RGBA")
    width, height = img.size
    
    # Create a binary grid of red pixels
    # Let's make the red condition a bit stricter
    red_mask = [[False] * height for _ in range(width)]
    for x in range(width):
        for y in range(height):
            r, g, b, a = img.getpixel((x, y))
            # Red color: R high, G and B low
            if r > 160 and g < 100 and b < 100:
                red_mask[x][y] = True
                
    # Find connected components
    visited = [[False] * height for _ in range(width)]
    components = []
    
    for x in range(width):
        for y in range(height):
            if red_mask[x][y] and not visited[x][y]:
                # Start BFS/DFS
                queue = [(x, y)]
                visited[x][y] = True
                component = []
                
                head = 0
                while head < len(queue):
                    cx, cy = queue[head]
                    head += 1
                    component.append((cx, cy))
                    
                    # 4-connectivity
                    for dx, dy in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
                        nx, ny = cx + dx, cy + dy
                        if 0 <= nx < width and 0 <= ny < height:
                            if red_mask[nx][ny] and not visited[nx][ny]:
                                visited[nx][ny] = True
                                queue.append((nx, ny))
                components.append(component)
                
    print(f"\n--- {name} components found: {len(components)} ---")
    for idx, comp in enumerate(components):
        c_xs = [p[0] for p in comp]
        c_ys = [p[1] for p in comp]
        min_x, max_x = min(c_xs), max(c_xs)
        min_y, max_y = min(c_ys), max(c_ys)
        w = max_x - min_x + 1
        h = max_y - min_y + 1
        size = len(comp)
        
        # We only print components of a reasonable size to identify the car
        if size > 10:
            print(f"Component {idx}: bbox=({min_x}, {min_y}, {max_x}, {max_y}), size={size}, w={w}, h={h}, center=({(min_x+max_x)//2}, {(min_y+max_y)//2})")
