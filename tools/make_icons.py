"""v3: Crimson Shrine wheel icon on the standard frame, and skill items = wheel art + rarity frame (32x32)."""
import sys
from PIL import Image, ImageDraw
WHEEL, OUT = sys.argv[1], sys.argv[2]
H = lambda s: tuple(int(s[i:i+2], 16) for i in (0, 2, 4)) + (255,)
atlas = Image.open(WHEEL).convert('RGBA')

# Shrine art, 13x12 texels at 2px: horned roof, gold eave, red pillars around a fanged mouth, lanterns.
# The original 1.10.0 CrimsonIcon art (16x16 texels at 2px), unchanged.
ART = [".r............r.", ".dr..........rd.", ".dk...rrrr...kd.", "..krrrddddrrrk..", "..rkkkkkkkkkkr.w", "rrrddddddddrrww.",
       ".kkkkrrrrkkwwkk.", "...dkdrrdwwkd...", "...dkdrrwwdkd...", "...dkdwwrdkkd...", "...dwwrrrdkkd...", "..wwkrrrrrrkd...",
       ".wwrrrrrrrrrrr..", "wwkkkkkkkkkkkkk.", ".dddddddddddddd.", "................"]
PAL = {'r': 'ff1737', 'd': '84102c', 'k': '09060c', 'w': 'fff8ef'}
assert all(len(r) == 16 for r in ART)

def standard_frame(row, frame, light):
    """Take the Ice Domain icon's frame for this wheel row and recolour it; clear its interior."""
    ice = atlas.crop((440, row*40, 480, row*40+40)); fr = ice.getpixel((2, 3)); bg = (0x22, 0x09, 0x14, 255)
    im = ice.copy(); px = im.load()
    for y in range(40):
        for x in range(40):
            p = px[x, y]
            ring = x < 4 or y < 4 or x > 35 or y > 35
            corner = (4 <= x <= 6 or 33 <= x <= 35) and (4 <= y <= 6 or 33 <= y <= 35)
            if ring or corner:
                if p == fr: px[x, y] = H(frame)
                elif corner and p[3] and sum(p[:3]) > 450: px[x, y] = H(light)
            elif 5 <= x <= 34 and 7 <= y <= 34 and not (y == 4): px[x, y] = bg   # wipe the snowflake
    return im

shrine = Image.new('RGBA', (40, 120))
for row, (frame, light) in enumerate([('af243d', 'ffd2c4'), ('ff4252', 'ffe6dc'), ('ffb0a0', 'ffffff')]):
    icon = standard_frame(row, frame, light); d = ImageDraw.Draw(icon)
    art = Image.new('RGBA', (16, 15))                                  # 1px per texel, then scaled down to fit inside the frame
    for j, line in enumerate(ART[:15]):
        for i, ch in enumerate(line):
            if ch in PAL: art.putpixel((i, j), H(PAL[ch]))
    art = art.resize((26, 24), Image.NEAREST)
    icon.alpha_composite(art, (7, 9))
    base = standard_frame(row, frame, light); bp = base.load(); ip = icon.load()
    for y in range(40):                                               # frame, studs and inner edge stay on top of the art
        for x in range(40):
            if x < 5 or y < 5 or x > 34 or y > 35 or ((4 <= x <= 6 or 33 <= x <= 35) and (4 <= y <= 6 or 33 <= y <= 35)):
                ip[x, y] = bp[x, y]
    shrine.alpha_composite(icon, (0, row*40))
shrine.save(f'{OUT}/crimson_shrine_wheel.png')

# Items: the wheel art itself (interior 4..36 = 32px, untouched) inside a rarity frame.
SKILLS = [('spatial_path',0,'start'),('stone_cannon',4,'start'),('singularity',1,'rare'),('earth_drill',2,'rare'),
          ('fuga',6,'epic'),('supernova',3,'epic'),('silent_gate',7,'epic'),('block_dominion',9,'epic'),('sword_rain',10,'epic'),
          ('atomic',5,'legendary'),('purple',8,'legendary'),('ice_domain',11,'legendary'),('crimson_shrine',-1,'legendary')]
RAR = {'start': ('8a8f9c', 'e6e9ef'), 'rare': ('3d8fd8', 'c8f0ff'), 'epic': ('9b4fe0', 'f0d4ff'), 'legendary': ('e8a21c', 'fff3a8')}
def item(idx, rarity):
    frame, light = (H(c) for c in RAR[rarity])
    src = shrine if idx < 0 else atlas
    im = src.crop(((max(idx, 0))*40 + 4, 4, (max(idx, 0))*40 + 36, 36)).copy(); d = ImageDraw.Draw(im)
    bg = im.getpixel((16, 30)) if False else src.getpixel((max(idx, 0)*40 + 20, 36))
    d.rectangle((0, 0, 31, 31), outline=H('0c0b0f'))                        # dark rim
    d.rectangle((1, 1, 30, 30), outline=frame); d.rectangle((2, 2, 29, 29), outline=frame)
    for x, y in ((0, 0), (31, 0), (0, 31), (31, 31)): d.point((x, y), fill=(0, 0, 0, 0))
    for x, y in ((3, 3), (27, 3), (3, 27), (27, 27)): d.rectangle((x, y, x+1, y+1), fill=light)  # corner studs
    return im
sheet = Image.new('RGBA', (len(SKILLS)*72, 92), (44, 44, 48, 255)); d = ImageDraw.Draw(sheet)
for i, (name, idx, rarity) in enumerate(SKILLS):
    it = item(idx, rarity); it.save(f'{OUT}/{name}.png')
    sheet.alpha_composite(it.resize((64, 64), Image.NEAREST), (i*72+4, 4))
    d.text((i*72+4, 72), name[:11], fill='white'); d.text((i*72+4, 82), rarity, fill=(220, 210, 140))
sheet.save(f'{OUT}/../items_v3_preview.png')
row = Image.new('RGBA', (5*96, 96), (44, 44, 48, 255))                       # shrine next to neighbours on the wheel
for i, idx in enumerate([8, 9, 10, 11, -1]):
    ic = shrine.crop((0, 0, 40, 40)) if idx < 0 else atlas.crop((idx*40, 0, idx*40+40, 40))
    row.alpha_composite(ic.resize((80, 80), Image.NEAREST), (i*96+8, 8))
row.save(f'{OUT}/../shrine_v3_row.png'); print('ok')
