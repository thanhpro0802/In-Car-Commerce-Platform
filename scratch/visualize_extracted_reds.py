from PIL import Image

def visualize(path, label):
    print(f"\n--- Visualizing {label} ({path}) ---")
    img = Image.open(path).convert("RGBA")
    # Resize to 30x30 to fit in the log
    small_img = img.resize((30, 30))
    for y in range(30):
        line = ""
        for x in range(30):
            r, g, b, a = small_img.getpixel((x, y))
            if a < 50:
                line += "."
            elif r > 100 and g < 115 and b < 115:
                line += "R"
            else:
                line += "D"
        print(line)

visualize("scratch/isometric_cars/red_car_0.png", "Red Car 0")
visualize("scratch/isometric_cars/red_car_1.png", "Red Car 1")
