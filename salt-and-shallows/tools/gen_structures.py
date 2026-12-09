#!/usr/bin/env python3
"""Builds the two structure templates (.nbt) of Salt & Shallows. Run from the project root:
    python3 tools/gen_structures.py"""
import gzip, io, os, random, struct

NS = "shallows"
DATA_VERSION = 4671  # Minecraft 1.21.11
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "data", NS, "structure")

# ------------------------------------------------------------------ minimal NBT writer
TAG_BYTE, TAG_INT, TAG_FLOAT, TAG_DOUBLE, TAG_STRING, TAG_LIST, TAG_COMPOUND = 1, 3, 5, 6, 8, 9, 10


class Byte(int): pass
class Float(float): pass
class Double(float): pass


def tag_type(v):
    if isinstance(v, Byte): return TAG_BYTE
    if isinstance(v, bool): return TAG_BYTE
    if isinstance(v, int): return TAG_INT
    if isinstance(v, Float): return TAG_FLOAT
    if isinstance(v, (Double, float)): return TAG_DOUBLE
    if isinstance(v, str): return TAG_STRING
    if isinstance(v, list): return TAG_LIST
    if isinstance(v, dict): return TAG_COMPOUND
    raise TypeError(v)


def write_payload(out, v):
    t = tag_type(v)
    if t == TAG_BYTE: out.write(struct.pack(">b", int(v)))
    elif t == TAG_INT: out.write(struct.pack(">i", v))
    elif t == TAG_FLOAT: out.write(struct.pack(">f", v))
    elif t == TAG_DOUBLE: out.write(struct.pack(">d", v))
    elif t == TAG_STRING:
        b = v.encode("utf-8"); out.write(struct.pack(">H", len(b))); out.write(b)
    elif t == TAG_LIST:
        et = tag_type(v[0]) if v else TAG_COMPOUND
        out.write(struct.pack(">bi", et, len(v)))
        for e in v: write_payload(out, e)
    elif t == TAG_COMPOUND:
        for k, e in v.items():
            out.write(struct.pack(">b", tag_type(e)))
            kb = k.encode("utf-8"); out.write(struct.pack(">H", len(kb))); out.write(kb)
            write_payload(out, e)
        out.write(b"\x00")


def save_nbt(path, root):
    buf = io.BytesIO()
    buf.write(struct.pack(">bH", TAG_COMPOUND, 0))
    write_payload(buf, root)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with gzip.open(path, "wb") as f:
        f.write(buf.getvalue())


# ------------------------------------------------------------------ template builder
class Template:
    def __init__(self, sx, sy, sz, fill="minecraft:structure_void"):
        self.size = (sx, sy, sz)
        self.blocks = {}
        self.nbt = {}
        self.entities = []
        for x in range(sx):
            for y in range(sy):
                for z in range(sz):
                    self.blocks[(x, y, z)] = (fill, ())

    def set(self, x, y, z, name, nbt=None, **props):
        if not name.startswith("minecraft:") and ":" not in name:
            name = "minecraft:" + name
        self.blocks[(x, y, z)] = (name, tuple(sorted((k, str(v).lower()) for k, v in props.items())))
        if nbt:
            self.nbt[(x, y, z)] = nbt
        else:
            self.nbt.pop((x, y, z), None)

    def box(self, x0, y0, z0, x1, y1, z1, name, **props):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1):
                    self.set(x, y, z, name, **props)

    def entity(self, x, y, z, nbt):
        self.entities.append({"pos": [Double(x), Double(y), Double(z)], "blockPos": [int(x), int(y), int(z)], "nbt": nbt})

    def save(self, name):
        palette, index, blocks = [], {}, []
        for pos in sorted(self.blocks, key=lambda p: (p[1], p[2], p[0])):
            state = self.blocks[pos]
            if state[0] == "minecraft:structure_void":
                continue
            if state not in index:
                index[state] = len(palette)
                entry = {"Name": state[0]}
                if state[1]:
                    entry["Properties"] = dict(state[1])
                palette.append(entry)
            b = {"pos": list(pos), "state": index[state]}
            if pos in self.nbt:
                b["nbt"] = self.nbt[pos]
            blocks.append(b)
        root = {"DataVersion": DATA_VERSION, "size": list(self.size), "palette": palette, "blocks": blocks, "entities": self.entities}
        save_nbt(os.path.join(OUT, name + ".nbt"), root)
        print(f"{name}: {len(blocks)} blocks, {len(palette)} states, {len(self.entities)} entities")


def loot(kind, table):
    return {"id": f"minecraft:{kind}", "LootTable": f"{NS}:{table}"}


R = random.Random(42)

# ------------------------------------------------------------------ Saltworks (surface, low danger)
t = Template(17, 7, 15, fill="minecraft:air")
# y=0 floor
t.box(0, 0, 0, 16, 0, 14, f"{NS}:salt_crust")
t.box(0, 0, 0, 6, 0, 6, f"{NS}:polished_rose_salt")
t.box(7, 0, 0, 7, 0, 14, f"{NS}:rose_salt_bricks")
t.box(8, 0, 4, 16, 0, 5, f"{NS}:rose_salt_bricks")
t.box(8, 0, 9, 16, 0, 9, f"{NS}:rose_salt_bricks")
t.box(12, 0, 0, 12, 0, 14, f"{NS}:rose_salt_bricks")
# a brine channel for wading flamingos
t.box(9, 0, 13, 15, 0, 13, "minecraft:water")
# buried finds for brushes, camouflaged among a little sand
for x, z in [(1, 9), (2, 10), (3, 12), (4, 9), (5, 13), (1, 13)]:
    t.set(x, 0, z, "sand")
for x, z in [(2, 9), (4, 12), (1, 12)]:
    t.set(x, 0, z, "suspicious_sand", dusted=0)
# salt pans in three blocks of 3x2, some ready to harvest
stages = [3, 3, 1, 0, 2, 3, 0, 1, 3, 2, 0, 3]
i = 0
for xs in [(9, 10, 11), (13, 14, 15)]:
    for zs in [(2, 3), (6, 7), (10, 11)]:
        for x in xs:
            for z in zs:
                t.set(x, 1, z, f"{NS}:salt_pan", stage=stages[i % len(stages)])
                i += 1
# low, half-ruined rose salt walls around the yard
for x in range(8, 17):
    if x not in (10, 14):
        t.set(x, 1, 0, f"{NS}:rose_salt_wall", up="true")
for z in range(0, 15):
    if z not in (5, 6, 12):
        t.set(16, 1, z, f"{NS}:rose_salt_wall", up="true")
for x in range(8, 17, 3):
    t.set(x, 1, 14, f"{NS}:rose_salt_wall", up="true")
# the hut
for y in range(1, 5):
    for x in range(0, 7):
        t.set(x, y, 0, f"{NS}:rose_salt_bricks"); t.set(x, y, 6, f"{NS}:rose_salt_bricks")
    for z in range(0, 7):
        t.set(0, y, z, f"{NS}:rose_salt_bricks"); t.set(6, y, z, f"{NS}:rose_salt_bricks")
    for x, z in [(0, 0), (6, 0), (0, 6), (6, 6)]:
        t.set(x, y, z, "stripped_birch_log", axis="y")
t.set(6, 1, 3, "air"); t.set(6, 2, 3, "air")                      # doorway
t.set(3, 2, 0, "air"); t.set(3, 2, 6, "air"); t.set(0, 2, 3, "air")  # windows
t.set(3, 1, 0, f"{NS}:rose_salt_brick_slab", type="top"); t.set(3, 1, 6, f"{NS}:rose_salt_brick_slab", type="top")
t.box(0, 5, 0, 6, 5, 6, "birch_slab", type="bottom")
for x in range(0, 7):
    t.set(x, 5, 0, f"{NS}:rose_salt_brick_slab", type="bottom"); t.set(x, 5, 6, f"{NS}:rose_salt_brick_slab", type="bottom")
t.box(1, 1, 1, 5, 4, 5, "air")
t.set(1, 1, 1, "barrel", nbt=loot("barrel", "chests/saltworks"), facing="up", open="false")
t.set(1, 1, 5, "chest", nbt=loot("chest", "chests/saltworks"), facing="east", type="single", waterlogged="false")
t.set(5, 1, 1, "crafting_table")
t.set(2, 1, 1, "water_cauldron", level=3)
t.set(3, 1, 1, f"{NS}:salt_pan", stage=3)
t.set(5, 1, 5, f"{NS}:salt_lamp", lit="true")
t.set(1, 1, 3, f"{NS}:rose_salt_brick_stairs", facing="west", half="bottom", shape="straight", waterlogged="false")
# open-air crates of salt
t.set(8, 1, 13, "barrel", nbt=loot("barrel", "chests/saltworks"), facing="up", open="false")
t.set(8, 1, 12, "hay_block", axis="y")
t.set(4, 1, 8, f"{NS}:salt_crystal"); t.set(2, 1, 14, f"{NS}:glasswort"); t.set(5, 1, 11, f"{NS}:glasswort")
t.entity(12.5, 1.0, 7.5, {"id": f"{NS}:flamingo", "PersistenceRequired": Byte(1)})
t.entity(14.5, 1.0, 12.5, {"id": f"{NS}:flamingo", "PersistenceRequired": Byte(1)})
t.save("saltworks")

# ------------------------------------------------------------------ Salt Mine (buried, medium danger)
# template y=12 is the ground layer; the hall (y 0..8) is under the surface
m = Template(19, 18, 19)
m.box(0, 0, 0, 18, 8, 18, f"{NS}:rose_salt")        # shell carved out of a rose salt deposit
m.box(1, 1, 1, 17, 7, 17, "air")                    # the hall
for x in range(1, 18):
    for z in range(1, 18):
        m.set(x, 0, z, f"{NS}:polished_rose_salt" if (x + z) % 5 else f"{NS}:rose_salt_bricks")
# pillars; the two southern ones carry salt lamps that keep the hall's Brined asleep
for x in (5, 13):
    for z in (5, 12):
        for y in range(1, 8):
            m.set(x, y, z, f"{NS}:chiseled_rose_salt_bricks" if y in (1, 7) else f"{NS}:rose_salt_bricks")
        if z == 12:
            m.set(x, 4, z, f"{NS}:salt_lamp", lit="true")
m.set(9, 8, 11, f"{NS}:salt_lamp", lit="true")
# old mine timbering
for x in range(1, 18):
    m.set(x, 7, 8, "oak_log", axis="x")
for y in range(1, 7):
    m.set(1, y, 8, "oak_fence"); m.set(17, y, 8, "oak_fence")
for x, z in [(1, 1), (17, 1), (1, 17), (17, 17), (2, 1), (16, 17)]:
    m.set(x, 7, z, "oak_planks")
# rails left behind
for z in range(6, 17):
    if z != 8:
        m.set(2, 1, z, "rail", shape="north_south", waterlogged="false")
# salt crystals growing on the floor
for x, z in [(4, 9), (11, 7), (15, 14), (7, 15), (3, 5), (14, 10), (10, 3)]:
    m.set(x, 1, z, f"{NS}:salt_crystal")
# side chest
m.set(16, 1, 10, "chest", nbt=loot("chest", "chests/salt_mine"), facing="west", type="single", waterlogged="false")
# treasure alcove: a trapped chest wired straight into two salt lamps.
# Opening it powers the lamps OFF, and the Brined they were guarding wake up.
m.box(7, 1, 1, 11, 3, 1, f"{NS}:chiseled_rose_salt_bricks")
m.set(9, 1, 1, "trapped_chest", nbt=loot("trapped_chest", "chests/salt_mine_treasure"), facing="south", type="single", waterlogged="false")
m.set(8, 1, 1, f"{NS}:salt_lamp", lit="true")
m.set(10, 1, 1, f"{NS}:salt_lamp", lit="true")
m.set(9, 2, 1, f"{NS}:rose_salt_brick_slab", type="bottom")
m.set(9, 3, 1, f"{NS}:salt_crystal")
# shaft: ladder from the hut down to the hall
for y in range(1, 13):
    for x in (8, 9, 10):
        for z in (15, 16, 17):
            if y >= 8 and (x, z) != (9, 16):
                m.set(x, y, z, f"{NS}:rose_salt_bricks")
    m.set(9, y, 17, f"{NS}:rose_salt_bricks")
    m.set(9, y, 16, "ladder", facing="north", waterlogged="false")
m.set(8, 1, 16, "air"); m.set(10, 1, 16, "air")
for y in range(1, 8):
    m.set(8, y, 15, "air"); m.set(10, y, 15, "air"); m.set(8, y, 17, "air"); m.set(10, y, 17, "air")
# entrance hut on the surface (y=12 = ground)
m.box(7, 12, 14, 11, 12, 18, f"{NS}:polished_rose_salt")
m.set(9, 12, 16, "ladder", facing="north", waterlogged="false")
for y in range(13, 16):
    for x in range(7, 12):
        m.set(x, y, 14, f"{NS}:rose_salt_bricks"); m.set(x, y, 18, f"{NS}:rose_salt_bricks")
    for z in range(14, 19):
        m.set(7, y, z, f"{NS}:rose_salt_bricks"); m.set(11, y, z, f"{NS}:rose_salt_bricks")
m.box(8, 13, 15, 10, 15, 17, "air")
m.set(9, 13, 17, f"{NS}:rose_salt_bricks"); m.set(9, 14, 17, f"{NS}:rose_salt_bricks")
m.set(9, 13, 16, "ladder", facing="north", waterlogged="false")
m.set(9, 13, 14, "air"); m.set(9, 14, 14, "air")  # door
m.box(7, 16, 14, 11, 16, 18, f"{NS}:rose_salt_brick_slab", type="bottom")
m.set(9, 16, 16, f"{NS}:salt_lamp", lit="true")    # a pink beacon that marks the mine at night
m.set(9, 17, 16, f"{NS}:salt_crystal")
# the Brined: preserved miners, asleep while a lit salt lamp is near
def brined(x, z, yaw):
    m.entity(x + 0.5, 1.0, z + 0.5, {"id": f"{NS}:brined", "Dormant": Byte(1), "PersistenceRequired": Byte(1),
                                     "Rotation": [Float(yaw), Float(0.0)]})
for x, z in [(3, 2), (6, 3), (12, 3), (15, 2)]:   # guard the treasure; wake when its lamps go out
    brined(x, z, 0.0)
for x, z in [(3, 14), (15, 14), (9, 9)]:          # hall statues; wake if the hall lamps are broken
    brined(x, z, 180.0)
m.save("salt_mine")
