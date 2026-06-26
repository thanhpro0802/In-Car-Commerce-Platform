from PIL import Image

path3 = r'C:\Users\Nguyen Thanh\.gemini\antigravity\brain\1d61f935-2fda-463b-b6ce-3ba26d01b3f5\media__1781743681758.png'
img3 = Image.open(path3).convert("RGBA")

# Center coordinate for the car in img3: (264, 579)
# Let's crop a window of 60x60 around it: x in [234, 294], y in [549, 609]
crop_box = (234, 549, 294, 609)
cropped = img3.crop(crop_box)
cropped.save("scratch/img3_car_raw.png")
print("Saved raw crop to scratch/img3_car_raw.png")
