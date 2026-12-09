#!/usr/bin/env python3
"""Draws every texture of Salt & Shallows as pixel art (needs Pillow). Run from the project root:
    python3 tools/gen_textures.py
Block and item textures are 16x16. Mob skins, banner, shield and trim textures use the UV
sizes their vanilla models need (64x32, 32x16, 64x64)."""
import os, random
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "shallows", "textures")
R = random.Random(20251209)

# ------------------------------------------------------------------ palettes
ROSE = [(247, 231, 229), (238, 213, 212), (226, 194, 196), (211, 172, 178), (189, 146, 156), (163, 119, 133), (139, 98, 115)]
CRUST = [(250, 248, 244), (240, 237, 231), (228, 223, 217), (213, 206, 200), (196, 188, 183)]
CRACK = (216, 172, 178)
TRANSPARENT = (0, 0, 0, 0)


def new(w=16, h=16, fill=TRANSPARENT):
    return Image.new("RGBA", (w, h), fill)


def save(img, path):
    full = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    img.save(full)


def px(img, x, y, c):
    if 0 <= x < img.width and 0 <= y < img.height:
        img.putpixel((x, y), c if len(c) == 4 else c + (255,))


def pick(pal, weights):
    return R.choices(pal, weights=weights)[0]


def shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c[:3])


# ------------------------------------------------------------------ rose salt (natural)
def rose_salt():
    img = new()
    for y in range(16):
        for x in range(16):
            px(img, x, y, pick(ROSE[1:5], [3, 6, 5, 2]))
    # halite breaks into little cubes: light top-left edge, dark bottom-right edge
    for _ in range(7):
        w, h = R.randint(2, 4), R.randint(2, 3)
        x0, y0 = R.randint(0, 15), R.randint(0, 15)
        for i in range(w):
            px(img, (x0 + i) % 16, y0 % 16, ROSE[0])
            px(img, (x0 + i) % 16, (y0 + h) % 16, ROSE[4])
        for j in range(h + 1):
            px(img, (x0 + w) % 16, (y0 + j) % 16, ROSE[4] if j else ROSE[3])
    for _ in range(6):
        px(img, R.randint(0, 15), R.randint(0, 15), ROSE[5])
    return img


def polished():
    img = new()
    for y in range(16):
        for x in range(16):
            px(img, x, y, pick(ROSE[1:4], [4, 8, 2]))
    for i in range(16):
        px(img, i, 0, ROSE[0]); px(img, 0, i, ROSE[0])
        px(img, i, 15, ROSE[4]); px(img, 15, i, ROSE[4])
    px(img, 15, 0, ROSE[2]); px(img, 0, 15, ROSE[2])
    for _ in range(5):
        px(img, R.randint(2, 13), R.randint(2, 13), ROSE[0])
    for _ in range(4):
        px(img, R.randint(2, 13), R.randint(2, 13), ROSE[3])
    return img


def bricks(cracked=False):
    img = new()
    mortar = ROSE[5]
    for y in range(16):
        row = y // 4
        for x in range(16):
            if y % 4 == 3:
                px(img, x, y, mortar)
                continue
            off = 0 if row % 2 == 0 else 4
            lx = (x + off) % 8
            if lx == 7:
                px(img, x, y, mortar)
            elif y % 4 == 0 or lx == 0:
                px(img, x, y, ROSE[0] if R.random() < 0.7 else ROSE[1])
            elif y % 4 == 2 or lx == 6:
                px(img, x, y, ROSE[3] if R.random() < 0.6 else ROSE[2])
            else:
                px(img, x, y, pick(ROSE[1:4], [3, 6, 2]))
    if cracked:
        for path in ([(3, 0), (3, 1), (4, 2), (4, 3), (5, 4), (5, 5), (6, 6)], [(12, 8), (11, 9), (11, 10), (10, 11), (10, 12), (9, 13), (9, 14), (8, 15)],
                     [(13, 2), (14, 3), (14, 4)]):
            for x, y in path:
                px(img, x, y, ROSE[6])
                px(img, x + 1, y, ROSE[4])
    return img


def chiseled():
    img = polished()
    # inner frame
    for i in range(2, 14):
        px(img, i, 2, ROSE[4]); px(img, 2, i, ROSE[4])
        px(img, i, 13, ROSE[0]); px(img, 13, i, ROSE[0])
    for y in range(3, 13):
        for x in range(3, 13):
            px(img, x, y, ROSE[2])
    # a cubic salt crystal carved in the middle (isometric cube)
    top = [(7, 4), (8, 4), (6, 5), (7, 5), (8, 5), (9, 5), (5, 6), (6, 6), (7, 6), (8, 6), (9, 6), (10, 6)]
    for x, y in top:
        px(img, x, y, ROSE[0])
    for y in range(7, 11):
        for x in range(5, 8):
            px(img, x, y, ROSE[1])
        for x in range(8, 11):
            px(img, x, y, ROSE[4])
    for x, y in [(6, 11), (7, 11), (8, 11), (9, 11)]:
        px(img, x, y, ROSE[5])
    for y in range(7, 11):
        px(img, 7, y, ROSE[3]); px(img, 8, y, ROSE[5])
    return img


# ------------------------------------------------------------------ salt crust
def crust_top():
    img = new()
    for y in range(16):
        for x in range(16):
            px(img, x, y, pick(CRUST[:4], [5, 6, 3, 1]))
    for x, y in [(0, 5), (1, 5), (2, 6), (3, 6), (4, 6), (5, 7), (5, 8), (6, 9), (7, 9), (8, 9), (9, 10), (10, 10),
                 (11, 9), (12, 8), (13, 8), (14, 8), (15, 8), (6, 10), (6, 11), (5, 12), (5, 13), (4, 14), (4, 15),
                 (11, 1), (11, 2), (12, 3), (12, 4), (12, 5), (12, 6), (12, 7)]:
        px(img, x, y, CRACK)
    for _ in range(10):
        px(img, R.randint(0, 15), R.randint(0, 15), CRUST[0])
    return img


def crust_side():
    img = rose_salt()
    depth = [4, 4, 5, 4, 3, 4, 5, 5, 4, 4, 3, 4, 5, 4, 4, 3]
    for x in range(16):
        for y in range(depth[x]):
            px(img, x, y, pick(CRUST[:4], [4, 6, 3, 1]))
        px(img, x, depth[x], CRUST[4])
    return img


# ------------------------------------------------------------------ plants and crystals
def salt_crystal():
    img = new()
    spikes = [(3, 9, 2), (6, 4, 3), (10, 7, 2), (12, 11, 2)]  # x, top y, width
    for x0, top, wdt in spikes:
        for y in range(top, 16):
            for i in range(wdt):
                c = ROSE[0] if i == 0 else ROSE[2]
                if y == top:
                    c = (255, 246, 246)
                elif y > 13:
                    c = ROSE[3] if i == 0 else ROSE[4]
                px(img, x0 + i, y, c)
            px(img, x0 + wdt, y, ROSE[4] if y > top else ROSE[2])
    # sparkles
    for x, y in [(7, 6), (4, 11), (11, 9)]:
        px(img, x, y, (255, 255, 255))
    return img


def glasswort():
    img = new()
    stem_dark, stem, tip, tip_light = (86, 112, 60), (119, 146, 72), (204, 76, 96), (232, 120, 136)
    stems = [(4, 6, -1), (7, 2, 0), (10, 4, 1), (12, 8, 0), (2, 9, 0)]
    for x0, top, lean in stems:
        x = x0
        for y in range(15, top - 1, -1):
            t = (15 - y) / (15 - top + 0.01)
            c = stem if t < 0.4 else (tip if t < 0.85 else tip_light)
            if (y - top) % 3 == 0 and t >= 0.3:
                c = shade(c, 0.78)  # joints of the segmented stem
            px(img, x, y, c)
            if t > 0.3 and (y - top) % 3 == 1:
                px(img, x + 1, y, shade(c, 0.9))
            if lean and y == (top + 15) // 2:
                x += lean
        px(img, x0, 15, stem_dark)
    return img


# ------------------------------------------------------------------ salt lamp
def salt_lamp(lit=True):
    img = new()
    glow = [(255, 214, 190), (255, 190, 170), (247, 160, 150), (226, 128, 128), (198, 98, 108)] if lit else \
           [(226, 196, 196), (211, 176, 180), (194, 156, 164), (176, 138, 148), (154, 116, 130)]
    for y in range(16):
        for x in range(16):
            d = abs(x - 7.5) + abs(y - 7.5)
            idx = 0 if d < 3 else 1 if d < 6 else 2 if d < 9 else 3
            c = glow[min(4, idx + (1 if R.random() < 0.25 else 0))]
            px(img, x, y, c)
    # polished rose salt frame
    for i in range(16):
        for (x, y) in [(i, 0), (0, i), (i, 15), (15, i)]:
            px(img, x, y, ROSE[1] if (x == 0 or y == 0) else ROSE[4])
    for x, y in [(1, 1), (14, 1), (1, 14), (14, 14), (2, 1), (1, 2), (13, 1), (14, 2), (1, 13), (2, 14), (13, 14), (14, 13)]:
        px(img, x, y, ROSE[2])
    # crystal facets
    for x, y in [(5, 4), (6, 5), (9, 10), (10, 9), (4, 9), (11, 5)]:
        px(img, x, y, glow[0] if lit else ROSE[0])
    return img


# ------------------------------------------------------------------ salt pan contents
def pan_inside():
    img = new()
    for y in range(16):
        for x in range(16):
            px(img, x, y, pick(ROSE[2:5], [5, 6, 2]))
    return img


BRINE = [(244, 170, 186), (232, 142, 164), (218, 120, 146), (204, 104, 132)]


def pan_brine():
    img = new()
    for y in range(16):
        for x in range(16):
            px(img, x, y, pick(BRINE[1:4], [4, 5, 2]))
    for y in (3, 8, 12):
        for x in range(R.randint(0, 4), R.randint(9, 15)):
            px(img, x, y, BRINE[0])
    return img


def pan_drying():
    img = pan_brine()
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            if edge < 3 or R.random() < 0.18:
                px(img, x, y, pick(CRUST[:3], [3, 4, 2]))
    return img


def pan_salt():
    img = new()
    for y in range(16):
        for x in range(16):
            px(img, x, y, pick(CRUST[:4], [6, 5, 3, 1]))
    for _ in range(14):
        px(img, R.randint(0, 15), R.randint(0, 15), (236, 212, 214))
    return img


# ------------------------------------------------------------------ items
def salt_item():
    img = new()
    heap = [(7, 7, 8), (8, 7, 8), (6, 8, 9), (7, 8, 9), (8, 8, 9), (9, 8, 9)]
    rows = {7: (7, 8), 8: (6, 9), 9: (5, 10), 10: (4, 11), 11: (3, 12), 12: (3, 12), 13: (4, 11)}
    for y, (a, b) in rows.items():
        for x in range(a, b + 1):
            c = CRUST[1] if x < (a + b) / 2 else CRUST[3]
            if y == 13:
                c = CRUST[4]
            if R.random() < 0.2:
                c = (238, 206, 210)
            px(img, x, y, c)
    for x, y in [(7, 7), (6, 9), (5, 10), (9, 9)]:
        px(img, x, y, (255, 255, 255))
    for x, y in [(2, 13), (13, 12), (12, 14), (3, 11)]:
        px(img, x, y, CRUST[2])
    for x in range(3, 13):
        px(img, x, 14, (0, 0, 0, 0))
    return img


METAL = [(214, 214, 214), (176, 176, 176), (134, 134, 134), (96, 96, 96), (64, 64, 64)]


def bucket_base():
    img = new()
    # handle
    for x, y in [(4, 2), (5, 1), (6, 1), (9, 1), (10, 1), (11, 2), (7, 1), (8, 1)]:
        px(img, x, y, METAL[3])
    for x in range(2, 14):
        px(img, x, 3, METAL[1] if x not in (2, 13) else METAL[3])
    for y in range(4, 15):
        inset = (y - 4) // 5
        a, b = 2 + inset, 13 - inset
        for x in range(a, b + 1):
            c = METAL[0] if x < a + 2 else METAL[1] if x < b - 2 else METAL[2]
            if x in (a, b):
                c = METAL[3]
            px(img, x, y, c)
    for x in range(4, 12):
        px(img, x, 14, METAL[3])
    return img


def shrimp_bucket():
    img = bucket_base()
    for x in range(3, 13):
        px(img, x, 4, BRINE[1])
        px(img, x, 5, BRINE[2])
    # a little shrimp peeking out
    for x, y, c in [(6, 3, (240, 128, 112)), (7, 3, (240, 128, 112)), (8, 2, (250, 150, 128)), (9, 2, (240, 128, 112)),
                    (10, 3, (220, 104, 96)), (5, 3, (220, 104, 96)), (8, 3, (200, 90, 90)), (9, 1, (40, 30, 30))]:
        px(img, x, y, c)
    return img


def banner_pattern_item():
    img = new()
    paper = [(240, 230, 204), (222, 208, 176), (196, 180, 146)]
    for y in range(2, 15):
        for x in range(3, 13):
            px(img, x, y, paper[0] if x < 11 else paper[1])
    for x in range(3, 13):
        px(img, x, 14, paper[2])
    for y in range(2, 15):
        px(img, 12, y, paper[2])
    pink = (224, 108, 136)
    for x, y in [(8, 4), (9, 4), (9, 5), (8, 5), (8, 6), (8, 7), (7, 8), (6, 9), (7, 9), (8, 9), (9, 9), (6, 10), (7, 10), (8, 10),
                 (8, 11), (8, 12), (10, 5), (11, 6)]:
        px(img, x, y, pink)
    px(img, 11, 6, (40, 40, 40))
    return img


def trim_template_item():
    img = new()
    slate = [(170, 190, 196), (132, 154, 162), (98, 118, 128), (66, 82, 92)]
    for y in range(1, 15):
        for x in range(3, 13):
            c = slate[1]
            if x == 3 or y == 1:
                c = slate[0]
            if x == 12 or y == 14:
                c = slate[3]
            px(img, x, y, c)
    for x, y in [(4, 2), (11, 2), (4, 13), (11, 13)]:
        px(img, x, y, slate[2])
    pink, light = (226, 132, 150), (246, 196, 202)
    zig = [(5, 6), (6, 5), (7, 6), (8, 5), (9, 6), (10, 5), (5, 10), (6, 9), (7, 10), (8, 9), (9, 10), (10, 9)]
    for x, y in zig:
        px(img, x, y, pink)
    for x, y in [(7, 7), (8, 7), (7, 8), (8, 8)]:
        px(img, x, y, light)
    return img


def spawn_egg(base, spot, seed):
    rr = random.Random(seed)
    img = new()
    rows = {2: (6, 9), 3: (5, 10), 4: (4, 11), 5: (4, 11), 6: (3, 12), 7: (3, 12), 8: (3, 12), 9: (3, 12), 10: (3, 12),
            11: (4, 11), 12: (4, 11), 13: (5, 10), 14: (6, 9)}
    for y, (a, b) in rows.items():
        for x in range(a, b + 1):
            c = base
            if x == a or y == 2:
                c = shade(base, 1.12)
            if x == b or y == 14:
                c = shade(base, 0.72)
            px(img, x, y, c)
    for _ in range(7):
        y = rr.randint(3, 13)
        a, b = rows[y]
        x = rr.randint(a + 1, b - 1)
        for dx, dy in [(0, 0), (1, 0), (0, 1)]:
            if y + dy in rows and rows[y + dy][0] < x + dx < rows[y + dy][1]:
                px(img, x + dx, y + dy, spot)
    px(img, 5, 5, shade(base, 1.25))
    return img


# ------------------------------------------------------------------ entity skins
def paint_box(img, u, v, w, h, d, faces):
    """faces: dict of face -> function(x, y, fw, fh) -> color. Faces: top, bottom, right, front, left, back."""
    regions = {
        "top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d),
        "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
        "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h),
    }
    for name, (x0, y0, fw, fh) in regions.items():
        f = faces.get(name) or faces.get("all")
        if not f:
            continue
        for yy in range(fh):
            for xx in range(fw):
                c = f(xx, yy, fw, fh)
                if c:
                    px(img, x0 + xx, y0 + yy, c)


def noisy(pal, weights=None):
    return lambda x, y, w, h: R.choices(pal, weights=weights or [1] * len(pal))[0]


def flamingo(pink=True):
    img = new(64, 32)
    if pink:
        body = [(242, 140, 160), (232, 122, 146), (222, 108, 134)]
        deep = [(214, 86, 116), (198, 72, 104)]
        leg = [(214, 112, 128), (194, 96, 114)]
    else:
        body = [(244, 232, 230), (234, 220, 220), (224, 208, 210)]
        deep = [(214, 196, 200), (200, 182, 188)]
        leg = [(210, 176, 178), (190, 158, 162)]
    black = (34, 30, 34)
    # body + tail
    paint_box(img, 0, 0, 6, 5, 10, {"all": noisy(body, [7, 3, 1])})
    paint_box(img, 32, 0, 4, 2, 2, {"all": noisy(deep)})
    # wings: black flight feathers along the lower edge
    paint_box(img, 32, 4, 1, 4, 8, {"all": lambda x, y, w, h: black if y == h - 1 else (deep[0] if y == h - 2 else R.choice(body[1:]))})
    # neck and head
    paint_box(img, 0, 15, 2, 8, 2, {"all": noisy(body[:2])})

    def head_side(x, y, w, h):
        if y == 1 and x == w // 2:
            return (20, 16, 18)
        if y == 1 and x == w // 2 - 1:
            return (250, 240, 200)
        return R.choice(body[:2])
    paint_box(img, 8, 15, 3, 3, 4, {"all": noisy(body[:2]), "right": head_side, "left": head_side})
    # beak: pale base, black hooked tip
    paint_box(img, 22, 15, 2, 2, 3, {"all": lambda x, y, w, h: black if (y == h - 1 or w <= 2) else (236, 214, 200),
                                     "top": lambda x, y, w, h: (236, 214, 200), "front": lambda x, y, w, h: black})
    # legs and feet
    paint_box(img, 50, 0, 1, 6, 1, {"all": noisy(leg)})
    paint_box(img, 54, 0, 1, 4, 1, {"all": noisy(leg)})
    for x in range(54, 58):
        px(img, x, 2, shade(leg[1], 0.8))  # knee joint
    paint_box(img, 50, 7, 2, 1, 3, {"all": noisy(leg)})
    return img


def shrimp():
    img = new(32, 16)
    shell = [(246, 150, 128), (236, 128, 112), (222, 110, 100)]
    seg = (200, 90, 90)
    paint_box(img, 0, 0, 2, 2, 5, {"all": lambda x, y, w, h: seg if (w >= 5 and x % 2 == 1) else R.choice(shell),
                                   "front": lambda x, y, w, h: (20, 16, 20) if y == 0 else shell[0]})
    paint_box(img, 0, 7, 2, 1, 3, {"all": lambda x, y, w, h: seg if x % 2 == 0 else R.choice(shell)})
    paint_box(img, 10, 7, 2, 0, 2, {"all": lambda x, y, w, h: (250, 190, 170) if (x + y) % 2 == 0 else None})
    paint_box(img, 14, 0, 3, 0, 2, {"all": lambda x, y, w, h: (250, 176, 150)})
    paint_box(img, 14, 2, 3, 0, 4, {"all": lambda x, y, w, h: (238, 150, 130) if x % 2 == 0 else None})
    return img


def brined(dormant=False):
    img = new(64, 64)
    skin = [(150, 166, 156), (140, 156, 146), (128, 144, 136)]
    shirt = [(176, 158, 126), (166, 148, 116), (150, 132, 104)]
    pants = [(84, 92, 108), (78, 86, 102), (68, 76, 92)]
    boots = [(92, 70, 52), (80, 60, 44)]
    salt = [(248, 245, 240), (236, 231, 225), (238, 210, 213)]
    calm = [6, 3, 1]

    def tone(pal):
        return lambda x, y, w, h: R.choices(pal, weights=calm[:len(pal)])[0]

    def face(x, y, w, h):
        if y in (3, 4) and x in (1, 2, 5, 6):
            return (36, 40, 40) if y == 4 else (206, 222, 216)
        if y == 6 and 2 <= x <= 5:
            return (70, 82, 76)
        return tone(skin)(x, y, w, h)
    paint_box(img, 0, 0, 8, 8, 8, {"all": tone(skin), "front": face})

    def body(x, y, w, h):
        if y >= 10:
            return tone(pants)(x, y, w, h)
        if y == 9:
            return (70, 54, 40)  # belt
        if y < 9 and x in (2, 5) and w == 8:
            return (120, 100, 76)  # apron straps
        return tone(shirt)(x, y, w, h)
    paint_box(img, 16, 16, 8, 12, 4, {"all": body})

    def arm(x, y, w, h):
        return tone(shirt if y < 5 else skin)(x, y, w, h)
    paint_box(img, 40, 16, 4, 12, 4, {"all": arm})
    paint_box(img, 32, 48, 4, 12, 4, {"all": arm})

    def leg(x, y, w, h):
        return tone(boots if y >= 9 else pants)(x, y, w, h)
    paint_box(img, 0, 16, 4, 12, 4, {"all": leg})
    paint_box(img, 16, 48, 4, 12, 4, {"all": leg})

    # salt crust grows in clumps; a dormant Brined is almost entirely encased
    rr = random.Random(77)
    blobs = 26 if not dormant else 120
    for _ in range(blobs):
        cx, cy = rr.randint(0, 63), rr.randint(0, 63)
        rad = rr.choice([1, 1, 2]) if not dormant else rr.choice([1, 2, 2, 3])
        for y in range(cy - rad, cy + rad + 1):
            for x in range(cx - rad, cx + rad + 1):
                if 0 <= x < 64 and 0 <= y < 64 and (x - cx) ** 2 + (y - cy) ** 2 <= rad * rad + 1:
                    if img.getpixel((x, y))[3] > 0:
                        img.putpixel((x, y), rr.choice(salt) + (255,))
    if dormant:
        # keep the eye sockets visible through the crust
        for x, y in [(9, 12), (10, 12), (13, 12), (14, 12)]:
            img.putpixel((x, y), (40, 36, 38, 255))
    return img


# ------------------------------------------------------------------ banner, shield, trims
FLAMINGO_SHAPE = [  # (x, y) on a 20x40 banner face, drawn once and mirrored on the back
    *[(10, y) for y in range(4, 9)], (11, 4), (12, 4), (12, 5), (13, 5), (13, 6),  # head and beak
    *[(9, y) for y in range(9, 15)], *[(8, y) for y in range(13, 17)],  # neck
    *[(x, y) for y in range(17, 22) for x in range(5, 15) if abs(x - 9.5) + abs(y - 19) * 1.4 < 6],  # body
    *[(x, 22) for x in range(13, 16)], *[(x, 21) for x in range(14, 17)],  # tail
    *[(9, y) for y in range(22, 36)], *[(11, y) for y in range(22, 27)], *[(12, y) for y in range(27, 31)], (11, 30), (10, 31),  # legs
    (8, 36), (9, 36), (10, 36),
]


def banner_texture():
    img = Image.new("LA", (64, 64), (0, 0))
    for x, y in FLAMINGO_SHAPE:
        img.putpixel((1 + x, 1 + y), (255, 255))
        img.putpixel((22 + (19 - x), 1 + y), (255, 255))
    return img


def shield_texture():
    img = Image.new("LA", (64, 64), (0, 0))
    for x, y in FLAMINGO_SHAPE:
        sx, sy = 1 + int(x * 12 / 20), 1 + int(y * 22 / 40)
        img.putpixel((sx, sy), (255, 255))
    return img


TRIM = [224, 192, 160, 128, 96, 64, 32, 0]


def trim(leggings=False):
    img = Image.new("LA", (64, 32), (0, 0))

    def p(x, y, i):
        img.putpixel((x, y), (TRIM[i], 255))
    if not leggings:
        # helmet: zigzag crystal brow around the head
        for x in range(0, 32):
            y = 9 if x % 4 in (0, 1) else 10
            p(x, y, 2 if x % 4 == 0 else 3)
        for x in (11, 12):
            p(x, 8, 1)
        # chestplate: a salt crystal on the chest, crystal shoulders
        for y, (a, b) in {20: (23, 24), 21: (22, 25), 22: (21, 26), 23: (21, 26), 24: (22, 25), 25: (23, 24)}.items():
            for x in range(a, b + 1):
                p(x, y, 1 if x <= 23 else 4)
        for x in range(40, 56):
            p(x, 20, 2 if x % 2 else 3)
        for x in range(16, 40):
            if x % 3 == 0:
                p(x, 31, 3)
        # boots: zigzag around the ankles
        for x in range(0, 16):
            p(x, 29 if x % 2 else 30, 3 if x % 2 else 4)
    else:
        for x in range(16, 40):
            p(x, 20, 3 if x % 2 else 4)
        for x in range(0, 16):
            p(x, 25 if x % 2 else 26, 2 if x % 2 else 3)
        for x in (5, 6):
            p(x, 22, 1)
    return img


# ------------------------------------------------------------------ write everything
BLOCKS = {
    "rose_salt": rose_salt, "polished_rose_salt": polished, "rose_salt_bricks": bricks,
    "cracked_rose_salt_bricks": lambda: bricks(True), "chiseled_rose_salt_bricks": chiseled,
    "salt_crust_top": crust_top, "salt_crust_side": crust_side, "salt_crystal": salt_crystal, "glasswort": glasswort,
    "salt_lamp": salt_lamp, "salt_lamp_off": lambda: salt_lamp(False), "salt_pan_inside": pan_inside,
    "salt_pan_brine": pan_brine, "salt_pan_drying": pan_drying, "salt_pan_salt": pan_salt,
}
for name, fn in BLOCKS.items():
    save(fn(), f"block/{name}.png")

ITEMS = {
    "salt": salt_item, "brine_shrimp_bucket": shrimp_bucket, "flamingo_banner_pattern": banner_pattern_item,
    "brine_armor_trim_smithing_template": trim_template_item,
    "flamingo_spawn_egg": lambda: spawn_egg((236, 128, 150), (40, 34, 40), 1),
    "brine_shrimp_spawn_egg": lambda: spawn_egg((246, 168, 150), (214, 92, 92), 2),
    "brined_spawn_egg": lambda: spawn_egg((150, 166, 156), (244, 240, 234), 3),
}
for name, fn in ITEMS.items():
    save(fn(), f"item/{name}.png")

save(flamingo(True), "entity/flamingo/flamingo.png")
save(flamingo(False), "entity/flamingo/flamingo_pale.png")
save(shrimp(), "entity/brine_shrimp.png")
save(brined(False), "entity/brined/brined.png")
save(brined(True), "entity/brined/brined_dormant.png")
save(banner_texture(), "entity/banner/flamingo.png")
save(shield_texture(), "entity/shield/flamingo.png")
save(trim(False), "trims/entity/humanoid/brine.png")
save(trim(True), "trims/entity/humanoid_leggings/brine.png")

icon = salt_lamp(True).resize((128, 128), Image.NEAREST)
icon.save(os.path.join(ROOT, "..", "icon.png"))
print("textures written")
