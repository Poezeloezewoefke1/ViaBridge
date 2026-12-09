#!/usr/bin/env python3
"""Generates every JSON file of Salt & Shallows (assets + data). Run from the project root:
    python3 tools/gen_data.py
The generated files are committed, so the mod builds without running this."""
import json, os

NS = "shallows"
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
A = os.path.join(ROOT, "assets", NS)
D = os.path.join(ROOT, "data", NS)
DM = os.path.join(ROOT, "data", "minecraft")


def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


def ns(x):
    return x if ":" in x else f"{NS}:{x}"


lang = {}

# ----------------------------------------------------------------------------- blocks
FAMILIES = [  # (base, stairs, slab, wall, texture)
    ("rose_salt", "rose_salt_stairs", "rose_salt_slab", "rose_salt_wall", "rose_salt"),
    ("polished_rose_salt", "polished_rose_salt_stairs", "polished_rose_salt_slab", "polished_rose_salt_wall", "polished_rose_salt"),
    ("rose_salt_bricks", "rose_salt_brick_stairs", "rose_salt_brick_slab", "rose_salt_brick_wall", "rose_salt_bricks"),
]
SIMPLE_CUBES = ["rose_salt", "polished_rose_salt", "rose_salt_bricks", "cracked_rose_salt_bricks", "chiseled_rose_salt_bricks"]
NAMES = {
    "rose_salt": "Rose Salt", "rose_salt_stairs": "Rose Salt Stairs", "rose_salt_slab": "Rose Salt Slab", "rose_salt_wall": "Rose Salt Wall",
    "polished_rose_salt": "Polished Rose Salt", "polished_rose_salt_stairs": "Polished Rose Salt Stairs",
    "polished_rose_salt_slab": "Polished Rose Salt Slab", "polished_rose_salt_wall": "Polished Rose Salt Wall",
    "rose_salt_bricks": "Rose Salt Bricks", "rose_salt_brick_stairs": "Rose Salt Brick Stairs", "rose_salt_brick_slab": "Rose Salt Brick Slab",
    "rose_salt_brick_wall": "Rose Salt Brick Wall", "cracked_rose_salt_bricks": "Cracked Rose Salt Bricks",
    "chiseled_rose_salt_bricks": "Chiseled Rose Salt Bricks", "salt_crust": "Salt Crust", "salt_crystal": "Salt Crystal",
    "glasswort": "Glasswort", "salt_lamp": "Salt Lamp", "salt_pan": "Salt Pan",
}
for k, v in NAMES.items():
    lang[f"block.{NS}.{k}"] = v

def model(name, obj):
    w(f"{A}/models/block/{name}.json", obj)

def state(name, obj):
    w(f"{A}/blockstates/{name}.json", obj)

def item_def(name, model_ref):
    w(f"{A}/items/{name}.json", {"model": {"type": "minecraft:model", "model": model_ref}})

for c in SIMPLE_CUBES:
    model(c, {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{c}"}})
    state(c, {"variants": {"": {"model": f"{NS}:block/{c}"}}})
    item_def(c, f"{NS}:block/{c}")

for base, stairs, slab, wall, tex in FAMILIES:
    t = f"{NS}:block/{tex}"
    for suffix, parent in [("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")]:
        model(stairs + suffix, {"parent": f"minecraft:block/{parent}", "textures": {"bottom": t, "side": t, "top": t}})
    variants = {}
    for facing, y0 in [("east", 0), ("north", 270), ("south", 90), ("west", 180)]:
        for half in ["bottom", "top"]:
            for shape in ["inner_left", "inner_right", "outer_left", "outer_right", "straight"]:
                m = stairs + ("_inner" if shape.startswith("inner") else "_outer" if shape.startswith("outer") else "")
                y = y0
                if half == "bottom":
                    if shape in ("inner_left", "outer_left"):
                        y -= 90
                    x = 0
                else:
                    if shape in ("inner_right", "outer_right"):
                        y += 90
                    x = 180
                y %= 360
                v = {"model": f"{NS}:block/{m}"}
                if x:
                    v["x"] = x
                if y:
                    v["y"] = y
                if x or y:
                    v["uvlock"] = True
                variants[f"facing={facing},half={half},shape={shape}"] = v
    state(stairs, {"variants": variants})
    item_def(stairs, f"{NS}:block/{stairs}")

    model(slab, {"parent": "minecraft:block/slab", "textures": {"bottom": t, "side": t, "top": t}})
    model(slab + "_top", {"parent": "minecraft:block/slab_top", "textures": {"bottom": t, "side": t, "top": t}})
    state(slab, {"variants": {
        "type=bottom": {"model": f"{NS}:block/{slab}"},
        "type=double": {"model": f"{NS}:block/{base}"},
        "type=top": {"model": f"{NS}:block/{slab}_top"}}})
    item_def(slab, f"{NS}:block/{slab}")

    model(wall + "_post", {"parent": "minecraft:block/template_wall_post", "textures": {"wall": t}})
    model(wall + "_side", {"parent": "minecraft:block/template_wall_side", "textures": {"wall": t}})
    model(wall + "_side_tall", {"parent": "minecraft:block/template_wall_side_tall", "textures": {"wall": t}})
    model(wall + "_inventory", {"parent": "minecraft:block/wall_inventory", "textures": {"wall": t}})
    parts = [{"apply": {"model": f"{NS}:block/{wall}_post"}, "when": {"up": "true"}}]
    for height, suffix in [("low", "_side"), ("tall", "_side_tall")]:
        for d, y in [("north", 0), ("east", 90), ("south", 180), ("west", 270)]:
            ap = {"model": f"{NS}:block/{wall}{suffix}", "uvlock": True}
            if y:
                ap["y"] = y
            parts.append({"apply": ap, "when": {d: height}})
    state(wall, {"multipart": parts})
    item_def(wall, f"{NS}:block/{wall}_inventory")

# salt crust: white top, crust-over-salt sides, rose salt bottom
model("salt_crust", {"parent": "minecraft:block/cube_bottom_top", "textures": {
    "top": f"{NS}:block/salt_crust_top", "side": f"{NS}:block/salt_crust_side", "bottom": f"{NS}:block/rose_salt"}})
state("salt_crust", {"variants": {"": [
    {"model": f"{NS}:block/salt_crust"}, {"model": f"{NS}:block/salt_crust", "y": 90},
    {"model": f"{NS}:block/salt_crust", "y": 180}, {"model": f"{NS}:block/salt_crust", "y": 270}]}})
item_def("salt_crust", f"{NS}:block/salt_crust")

# plants and crystals (cross models, flat item icons)
for p in ["salt_crystal", "glasswort"]:
    model(p, {"parent": "minecraft:block/cross", "textures": {"cross": f"{NS}:block/{p}"}})
    state(p, {"variants": {"": {"model": f"{NS}:block/{p}"}}})
    w(f"{A}/models/item/{p}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:block/{p}"}})
    item_def(p, f"{NS}:item/{p}")

# salt lamp
model("salt_lamp", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/salt_lamp"}})
model("salt_lamp_off", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/salt_lamp_off"}})
state("salt_lamp", {"variants": {"lit=true": {"model": f"{NS}:block/salt_lamp"}, "lit=false": {"model": f"{NS}:block/salt_lamp_off"}}})
item_def("salt_lamp", f"{NS}:block/salt_lamp")

# salt pan: a polished rose salt tray; contents change per stage
def pan(name, content_tex=None, content_top=2.5):
    rim = f"{NS}:block/polished_rose_salt"
    elems = [
        {"from": [0, 0, 0], "to": [16, 2, 16], "faces": {
            "down": {"texture": "#rim", "cullface": "down"}, "up": {"texture": "#inside"},
            "north": {"texture": "#rim", "uv": [0, 14, 16, 16]}, "south": {"texture": "#rim", "uv": [0, 14, 16, 16]},
            "west": {"texture": "#rim", "uv": [0, 14, 16, 16]}, "east": {"texture": "#rim", "uv": [0, 14, 16, 16]}}},
    ]
    for frm, to in [([0, 2, 0], [16, 5, 1]), ([0, 2, 15], [16, 5, 16]), ([0, 2, 1], [1, 5, 15]), ([15, 2, 1], [16, 5, 15])]:
        elems.append({"from": frm, "to": to, "faces": {f: {"texture": "#rim"} for f in ["north", "south", "east", "west", "up"]}})
    tex = {"rim": rim, "inside": f"{NS}:block/salt_pan_inside", "particle": rim}
    if content_tex:
        tex["content"] = content_tex
        elems.append({"from": [1, 2, 1], "to": [15, content_top, 15], "faces": {"up": {"texture": "#content"}}})
    model(name, {"parent": "minecraft:block/block", "textures": tex, "elements": elems})

pan("salt_pan")
pan("salt_pan_brine", f"{NS}:block/salt_pan_brine", 4)
pan("salt_pan_drying", f"{NS}:block/salt_pan_drying", 3)
pan("salt_pan_salt", f"{NS}:block/salt_pan_salt", 4.5)
state("salt_pan", {"variants": {"stage=0": {"model": f"{NS}:block/salt_pan"}, "stage=1": {"model": f"{NS}:block/salt_pan_brine"},
                                "stage=2": {"model": f"{NS}:block/salt_pan_drying"}, "stage=3": {"model": f"{NS}:block/salt_pan_salt"}}})
item_def("salt_pan", f"{NS}:block/salt_pan_salt")

# ----------------------------------------------------------------------------- items
ITEMS = {
    "salt": "Salt", "brine_shrimp_bucket": "Bucket of Brine Shrimp", "flamingo_banner_pattern": "Banner Pattern",
    "brine_armor_trim_smithing_template": "Smithing Template", "flamingo_spawn_egg": "Flamingo Spawn Egg",
    "brine_shrimp_spawn_egg": "Brine Shrimp Spawn Egg", "brined_spawn_egg": "Brined Spawn Egg",
}
for k, v in ITEMS.items():
    lang[f"item.{NS}.{k}"] = v
    w(f"{A}/models/item/{k}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{k}"}})
    item_def(k, f"{NS}:item/{k}")
lang[f"item.{NS}.flamingo_banner_pattern.desc"] = "Flamingo"
lang[f"item.{NS}.brine_armor_trim_smithing_template.new"] = "Brine Armor Trim"
lang[f"trim_pattern.{NS}.brine"] = "Brine Armor Trim"
COLORS = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue",
          "brown", "green", "red", "black"]
for c in COLORS:
    lang[f"block.{NS}.banner.flamingo.{c}"] = c.replace("_", " ").title() + " Flamingo"

lang.update({
    f"entity.{NS}.flamingo": "Flamingo", f"entity.{NS}.brine_shrimp": "Brine Shrimp", f"entity.{NS}.brined": "Brined",
    f"biome.{NS}.salt_flats": "Salt Flats",
    f"subtitles.{NS}.block.salt_pan.fill": "Salt Pan fills", f"subtitles.{NS}.block.salt_pan.harvest": "Salt scraped",
    f"subtitles.{NS}.block.salt_pan.dry": "Brine dries", f"subtitles.{NS}.block.salt_lamp.on": "Salt Lamp glows",
    f"subtitles.{NS}.block.salt_lamp.off": "Salt Lamp dims",
    f"subtitles.{NS}.entity.flamingo.ambient": "Flamingo honks", f"subtitles.{NS}.entity.flamingo.hurt": "Flamingo hurts",
    f"subtitles.{NS}.entity.flamingo.death": "Flamingo dies", f"subtitles.{NS}.entity.flamingo.eat": "Flamingo gulps",
    f"subtitles.{NS}.entity.flamingo.shed": "Flamingo sheds a feather",
    f"subtitles.{NS}.entity.brine_shrimp.hurt": "Brine Shrimp hurts", f"subtitles.{NS}.entity.brine_shrimp.death": "Brine Shrimp dies",
    f"subtitles.{NS}.entity.brine_shrimp.flop": "Brine Shrimp flops",
    f"subtitles.{NS}.item.bucket.empty_brine_shrimp": "Brine Shrimp released", f"subtitles.{NS}.item.bucket.fill_brine_shrimp": "Brine Shrimp captured",
    f"subtitles.{NS}.entity.brined.ambient": "Brined groans", f"subtitles.{NS}.entity.brined.hurt": "Brined hurts",
    f"subtitles.{NS}.entity.brined.death": "Brined dies", f"subtitles.{NS}.entity.brined.wake": "Salt crust cracks",
    f"subtitles.{NS}.entity.brined.dissolve": "Brined dissolves",
})
w(f"{A}/lang/en_us.json", dict(sorted(lang.items())))

# ----------------------------------------------------------------------------- sounds
def snd(files, pitch=None, volume=None):
    out = []
    for f in files:
        e = {"name": f"minecraft:{f}"}
        if pitch:
            e["pitch"] = pitch
        if volume:
            e["volume"] = volume
        out.append(e)
    return out

def rng(prefix, n):
    return [f"{prefix}{i}" for i in range(1, n + 1)]

SOUNDS = {
    "block.rose_salt.break": (snd(rng("block/calcite/break", 4), 1.15), None),
    "block.rose_salt.step": (snd(rng("block/calcite/step", 6), 1.15), None),
    "block.rose_salt.place": (snd(rng("block/calcite/place", 4), 1.15), None),
    "block.rose_salt.hit": (snd(rng("block/calcite/step", 6), 1.15, 0.6), None),
    "block.rose_salt.fall": (snd(rng("block/calcite/step", 6), 1.0), None),
    "block.salt_crust.break": (snd(rng("dig/sand", 4), 1.3) + snd(rng("block/calcite/break", 2), 1.4, 0.5), None),
    "block.salt_crust.step": (snd(rng("step/snow", 4), 0.85), None),
    "block.salt_crust.place": (snd(rng("dig/sand", 4), 1.3), None),
    "block.salt_crust.hit": (snd(rng("step/snow", 4), 0.85, 0.5), None),
    "block.salt_crust.fall": (snd(rng("step/snow", 4), 0.8), None),
    "block.salt_pan.fill": (snd(["item/bucket/empty1"]) + snd(["liquid/splash"], 1.4, 0.3), "block.salt_pan.fill"),
    "block.salt_pan.harvest": (snd(rng("item/brush/brushing_sand", 4), 1.2), "block.salt_pan.harvest"),
    "block.salt_pan.dry": (snd(["random/fizz"], 1.6, 0.3), "block.salt_pan.dry"),
    "block.salt_lamp.on": (snd(["block/copper_bulb/toggle"], 1.3), "block.salt_lamp.on"),
    "block.salt_lamp.off": (snd(["block/copper_bulb/toggle"], 0.8), "block.salt_lamp.off"),
    "entity.flamingo.ambient": (snd(rng("mob/parrot/idle", 6), 0.6), "entity.flamingo.ambient"),
    "entity.flamingo.hurt": (snd(rng("mob/parrot/hurt", 2), 0.7), "entity.flamingo.hurt"),
    "entity.flamingo.death": (snd(rng("mob/parrot/death", 4), 0.7), "entity.flamingo.death"),
    "entity.flamingo.step": (snd(rng("mob/parrot/step", 5), 0.8), None),
    "entity.flamingo.eat": (snd(rng("mob/frog/eat", 4), 1.2), "entity.flamingo.eat"),
    "entity.flamingo.shed": (snd(["mob/chicken/plop"], 1.4, 0.6), "entity.flamingo.shed"),
    "entity.brine_shrimp.ambient": (snd(rng("entity/fish/swim", 4), 1.8, 0.3), None),
    "entity.brine_shrimp.hurt": (snd(rng("entity/fish/hurt", 4), 1.8), "entity.brine_shrimp.hurt"),
    "entity.brine_shrimp.death": (snd(rng("mob/tadpole/death", 2), 1.5), "entity.brine_shrimp.death"),
    "entity.brine_shrimp.flop": (snd(rng("entity/fish/flop", 4), 1.8, 0.5), "entity.brine_shrimp.flop"),
    "item.bucket.empty_brine_shrimp": (snd(rng("item/bucket/empty_fish", 3), 1.2), "item.bucket.empty_brine_shrimp"),
    "item.bucket.fill_brine_shrimp": (snd(rng("item/bucket/fill_fish", 3), 1.2), "item.bucket.fill_brine_shrimp"),
    "entity.brined.ambient": (snd(rng("mob/husk/idle", 3), 0.75), "entity.brined.ambient"),
    "entity.brined.hurt": (snd(rng("mob/husk/hurt", 2), 0.8) + snd(rng("block/calcite/break", 2), 1.3, 0.6), "entity.brined.hurt"),
    "entity.brined.death": (snd(rng("mob/husk/death", 2), 0.75), "entity.brined.death"),
    "entity.brined.step": (snd(rng("mob/husk/step", 5), 0.9), None),
    "entity.brined.wake": (snd(rng("block/amethyst_cluster/break", 4), 0.6), "entity.brined.wake"),
    "entity.brined.dissolve": (snd(["random/fizz"], 1.2, 0.5), "entity.brined.dissolve"),
    "ambient.salt_flats.additions": (snd(rng("block/dry_grass/wind", 6), 1.1, 0.4), None),
}
sj = {}
for k, (sounds, sub) in SOUNDS.items():
    e = {"sounds": sounds}
    if sub:
        e["subtitle"] = f"subtitles.{NS}.{sub}"
    sj[k] = e
w(f"{A}/sounds.json", sj)

# ----------------------------------------------------------------------------- loot tables
def self_drop(b):
    return {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/{b}", "pools": [{
        "rolls": 1, "bonus_rolls": 0, "conditions": [{"condition": "minecraft:survives_explosion"}],
        "entries": [{"type": "minecraft:item", "name": f"{NS}:{b}"}]}]}

ALL_BLOCKS = SIMPLE_CUBES + [f[i] for f in FAMILIES for i in (1, 3)] + ["salt_crust", "glasswort", "salt_lamp", "salt_pan"]
for b in ALL_BLOCKS:
    w(f"{D}/loot_table/blocks/{b}.json", self_drop(b))
for f in FAMILIES:
    s = f[2]
    w(f"{D}/loot_table/blocks/{s}.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/{s}", "pools": [{
        "rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": f"{NS}:{s}", "functions": [
            {"function": "minecraft:set_count", "add": False, "count": 2,
             "conditions": [{"condition": "minecraft:block_state_property", "block": f"{NS}:{s}", "properties": {"type": "double"}}]},
            {"function": "minecraft:explosion_decay"}]}]}]})
silk = {"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [
    {"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}
w(f"{D}/loot_table/blocks/salt_crystal.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/salt_crystal", "pools": [{
    "rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:alternatives", "children": [
        {"type": "minecraft:item", "name": f"{NS}:salt_crystal", "conditions": [silk]},
        {"type": "minecraft:item", "name": f"{NS}:salt", "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}},
            {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
            {"function": "minecraft:explosion_decay"}]}]}]}]})

def looting(n=1):
    return {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0, "max": n}}

def uni(a, b):
    return {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": a, "max": b}}

w(f"{D}/loot_table/entities/flamingo.json", {"type": "minecraft:entity", "random_sequence": f"{NS}:entities/flamingo", "pools": [
    {"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": "minecraft:feather", "functions": [uni(0, 2), looting()]}]}]})
w(f"{D}/loot_table/entities/brine_shrimp.json", {"type": "minecraft:entity", "random_sequence": f"{NS}:entities/brine_shrimp", "pools": []})
w(f"{D}/loot_table/entities/brined.json", {"type": "minecraft:entity", "random_sequence": f"{NS}:entities/brined", "pools": [
    {"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": "minecraft:rotten_flesh", "functions": [uni(0, 2), looting()]}]},
    {"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": f"{NS}:salt", "functions": [uni(0, 2), looting()]}]},
    {"rolls": 1, "bonus_rolls": 0, "conditions": [{"condition": "minecraft:killed_by_player"},
        {"condition": "minecraft:random_chance_with_enchanted_bonus", "enchantment": "minecraft:looting",
         "unenchanted_chance": 0.025, "enchanted_chance": {"type": "minecraft:linear", "base": 0.035, "per_level_above_first": 0.01}}],
     "entries": [{"type": "minecraft:item", "name": f"{NS}:salt_crystal"}]}]})

def entry(name, weight, *functions):
    e = {"type": "minecraft:item", "name": ns(name), "weight": weight}
    if functions:
        e["functions"] = list(functions)
    return e

EMPTY = lambda wgt: {"type": "minecraft:empty", "weight": wgt}
w(f"{D}/loot_table/chests/saltworks.json", {"type": "minecraft:chest", "random_sequence": f"{NS}:chests/saltworks", "pools": [
    {"rolls": {"type": "minecraft:uniform", "min": 3, "max": 6}, "bonus_rolls": 0, "entries": [
        entry("salt", 20, uni(4, 12)), entry("minecraft:bread", 10, uni(1, 3)), entry("minecraft:paper", 8, uni(2, 6)),
        entry("minecraft:bucket", 6), entry("minecraft:string", 6, uni(1, 4)), entry("minecraft:iron_nugget", 8, uni(3, 9)),
        entry("minecraft:leather", 5, uni(1, 3)), entry("minecraft:emerald", 4, uni(1, 3)), entry("glasswort", 6, uni(1, 4)),
        entry("minecraft:cod", 5, uni(1, 4)), entry("salt_pan", 2), entry("brine_shrimp_bucket", 2)]},
    {"rolls": 1, "bonus_rolls": 0, "entries": [entry("flamingo_banner_pattern", 1), EMPTY(4)]}]})
w(f"{D}/loot_table/archaeology/saltworks.json", {"type": "minecraft:archaeology", "random_sequence": f"{NS}:archaeology/saltworks", "pools": [
    {"rolls": 1, "bonus_rolls": 0, "entries": [
        entry("salt", 6, uni(2, 5)), entry("minecraft:emerald", 3), entry("minecraft:gold_nugget", 3, uni(1, 4)),
        entry("minecraft:brick", 2), entry("minecraft:shelter_pottery_sherd", 2), entry("minecraft:angler_pottery_sherd", 2),
        entry("flamingo_banner_pattern", 2), entry("salt_crystal", 2)]}]})
w(f"{D}/loot_table/chests/salt_mine.json", {"type": "minecraft:chest", "random_sequence": f"{NS}:chests/salt_mine", "pools": [
    {"rolls": {"type": "minecraft:uniform", "min": 4, "max": 7}, "bonus_rolls": 0, "entries": [
        entry("salt", 20, uni(6, 16)), entry("minecraft:iron_ingot", 12, uni(2, 6)), entry("minecraft:gold_ingot", 6, uni(1, 4)),
        entry("minecraft:coal", 10, uni(3, 8)), entry("minecraft:torch", 8, uni(4, 12)), entry("minecraft:rail", 8, uni(4, 10)),
        entry("minecraft:redstone", 8, uni(4, 9)), entry("salt_crystal", 6, uni(1, 3)), entry("salt_lamp", 4, uni(1, 2)),
        entry("minecraft:name_tag", 2), entry("minecraft:golden_apple", 2), entry("minecraft:diamond", 2, uni(1, 2)),
        entry("minecraft:iron_pickaxe", 3, {"function": "minecraft:set_damage", "damage": {"type": "minecraft:uniform", "min": 0.3, "max": 0.8}}),
        entry("minecraft:book", 3, {"function": "minecraft:enchant_randomly"})]}]})
w(f"{D}/loot_table/chests/salt_mine_treasure.json", {"type": "minecraft:chest", "random_sequence": f"{NS}:chests/salt_mine_treasure", "pools": [
    {"rolls": 1, "bonus_rolls": 0, "entries": [entry("brine_armor_trim_smithing_template", 3), EMPTY(1)]},
    {"rolls": {"type": "minecraft:uniform", "min": 2, "max": 4}, "bonus_rolls": 0, "entries": [
        entry("minecraft:diamond", 5, uni(1, 3)), entry("minecraft:emerald", 8, uni(2, 6)), entry("minecraft:golden_carrot", 6, uni(2, 5)),
        entry("minecraft:experience_bottle", 5, uni(2, 5)), entry("salt_lamp", 4, uni(1, 2)),
        entry("minecraft:book", 4, {"function": "minecraft:enchant_with_levels", "levels": {"type": "minecraft:uniform", "min": 20, "max": 30}})]}]})

# ----------------------------------------------------------------------------- recipes
def shaped(name, pattern, key, result, count=1, cat="building"):
    w(f"{D}/recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": cat, "key": {k: ns(v) for k, v in key.items()},
                                  "pattern": pattern, "result": {"count": count, "id": ns(result)}})

def shapeless(name, ingredients, result, count=1, cat="misc"):
    w(f"{D}/recipe/{name}.json", {"type": "minecraft:crafting_shapeless", "category": cat, "ingredients": [ns(i) for i in ingredients],
                                  "result": {"count": count, "id": ns(result)}})

def cut(src, result, count=1):
    w(f"{D}/recipe/{result}_from_{src}_stonecutting.json", {"type": "minecraft:stonecutting", "ingredient": ns(src),
                                                            "result": {"count": count, "id": ns(result)}})

for base, stairs, slab, wall, _ in FAMILIES:
    shaped(stairs, ["#  ", "## ", "###"], {"#": base}, stairs, 4)
    shaped(slab, ["###"], {"#": base}, slab, 6)
    shaped(wall, ["###", "###"], {"#": base}, wall, 6, "misc")
shaped("polished_rose_salt", ["##", "##"], {"#": "rose_salt"}, "polished_rose_salt", 4)
shaped("rose_salt_bricks", ["##", "##"], {"#": "polished_rose_salt"}, "rose_salt_bricks", 4)
shaped("chiseled_rose_salt_bricks", ["#", "#"], {"#": "rose_salt_brick_slab"}, "chiseled_rose_salt_bricks", 1)
w(f"{D}/recipe/cracked_rose_salt_bricks.json", {"type": "minecraft:smelting", "category": "blocks", "cookingtime": 200, "experience": 0.1,
                                               "ingredient": f"{NS}:rose_salt_bricks", "result": {"id": f"{NS}:cracked_rose_salt_bricks"}})
# stonecutter: every block from every "earlier" block in its chain
chain = ["rose_salt", "polished_rose_salt", "rose_salt_bricks"]
for i, src in enumerate(chain):
    for j in range(i, len(chain)):
        fam = FAMILIES[j]
        if j > i:
            cut(src, fam[0])
        cut(src, fam[1])
        cut(src, fam[2], 2)
        cut(src, fam[3])
    if i <= 2:
        cut(src, "chiseled_rose_salt_bricks")
shaped("salt_lamp", [" S ", "STS", " P "], {"S": "salt", "T": "minecraft:torch", "P": "polished_rose_salt"}, "salt_lamp", 1, "redstone")
shaped("salt_pan", ["S S", "SSS"], {"S": "polished_rose_salt_slab"}, "salt_pan", 1, "misc")
shaped("rose_salt_from_salt", ["SS", "SS"], {"S": "salt"}, "rose_salt", 1)
shapeless("leather_from_rotten_flesh", ["minecraft:rotten_flesh"] * 4 + ["salt"], "minecraft:leather")
shapeless("pink_dye_from_glasswort", ["glasswort"], "minecraft:pink_dye")
shaped("brine_armor_trim_smithing_template", ["#S#", "#C#", "###"],
       {"#": "minecraft:diamond", "S": "brine_armor_trim_smithing_template", "C": "rose_salt"}, "brine_armor_trim_smithing_template", 2, "misc")
w(f"{D}/recipe/brine_armor_trim_smithing_template_smithing_trim.json", {
    "type": "minecraft:smithing_trim", "addition": "#minecraft:trim_materials", "base": "#minecraft:trimmable_armor",
    "pattern": f"{NS}:brine", "template": f"{NS}:brine_armor_trim_smithing_template"})

# ----------------------------------------------------------------------------- trims and banner patterns
w(f"{D}/trim_pattern/brine.json", {"asset_id": f"{NS}:brine", "decal": False, "description": {"translate": f"trim_pattern.{NS}.brine"}})
w(f"{D}/banner_pattern/flamingo.json", {"asset_id": f"{NS}:flamingo", "translation_key": f"block.{NS}.banner.flamingo"})
w(f"{D}/tags/banner_pattern/pattern_item/flamingo.json", {"values": [f"{NS}:flamingo"]})
PALETTES = ["amethyst", "copper", "copper_darker", "diamond", "diamond_darker", "emerald", "gold", "gold_darker", "iron", "iron_darker",
            "lapis", "netherite", "netherite_darker", "quartz", "redstone", "resin"]
w(os.path.join(ROOT, "assets", "minecraft", "atlases", "armor_trims.json"), {"sources": [{
    "type": "minecraft:paletted_permutations", "palette_key": "minecraft:trims/color_palettes/trim_palette",
    "permutations": {p: f"minecraft:trims/color_palettes/{p}" for p in PALETTES},
    "textures": [f"{NS}:trims/entity/humanoid/brine", f"{NS}:trims/entity/humanoid_leggings/brine"]}]})

# ----------------------------------------------------------------------------- tags
def tag(path, values, replace=False):
    w(path, {"replace": replace, "values": values}) if replace else w(path, {"values": values})

rose_set = [f"{NS}:{b}" for b in SIMPLE_CUBES] + [f"{NS}:{f[i]}" for f in FAMILIES for i in (1, 2, 3)]
tag(f"{DM}/tags/block/mineable/pickaxe.json", rose_set + [f"{NS}:salt_lamp", f"{NS}:salt_pan", f"{NS}:salt_crystal"])
tag(f"{DM}/tags/block/mineable/shovel.json", [f"{NS}:salt_crust"])
for t, i in [("stairs", 1), ("slabs", 2), ("walls", 3)]:
    vals = [f"{NS}:{f[i]}" for f in FAMILIES]
    tag(f"{DM}/tags/block/{t}.json", vals)
    tag(f"{DM}/tags/item/{t}.json", vals)
tag(f"{DM}/tags/block/dry_vegetation_may_place_on.json", [f"{NS}:salt_crust"])
tag(f"{DM}/tags/block/triggers_ambient_desert_sand_block_sounds.json", [f"{NS}:salt_crust"])
tag(f"{DM}/tags/block/rabbits_spawnable_on.json", [f"{NS}:salt_crust"])
tag(f"{DM}/tags/block/camels_spawnable_on.json", [f"{NS}:salt_crust"])
tag(f"{D}/tags/block/flamingos_spawnable_on.json", [f"{NS}:salt_crust", f"{NS}:rose_salt", "minecraft:sand", "minecraft:grass_block", "minecraft:mud"])
tag(f"{D}/tags/block/salt_flats_replaceable.json", ["#minecraft:sand", "#minecraft:dirt", "#minecraft:base_stone_overworld", "#minecraft:terracotta",
    "minecraft:sandstone", "minecraft:red_sandstone", "minecraft:gravel", "minecraft:calcite", "minecraft:clay"])
tag(f"{DM}/tags/entity_type/axolotl_hunt_targets.json", [f"{NS}:brine_shrimp"])
tag(f"{DM}/tags/entity_type/frog_food.json", [f"{NS}:brine_shrimp"])
tag(f"{DM}/tags/entity_type/aquatic.json", [f"{NS}:brine_shrimp"])
tag(f"{DM}/tags/entity_type/zombies.json", [f"{NS}:brined"])
tag(f"{DM}/tags/worldgen/biome/is_overworld.json", [f"{NS}:salt_flats"])
tag(f"{DM}/tags/worldgen/biome/has_structure/ruined_portal_desert.json", [f"{NS}:salt_flats"])
tag(f"{DM}/tags/worldgen/biome/has_structure/mineshaft.json", [f"{NS}:salt_flats"])
tag(f"{DM}/tags/worldgen/biome/has_structure/stronghold.json", [f"{NS}:salt_flats"])
tag(f"{D}/tags/worldgen/biome/has_structure/saltworks.json", [f"{NS}:salt_flats"])
tag(f"{D}/tags/worldgen/biome/has_structure/salt_mine.json", [f"{NS}:salt_flats"])

# ----------------------------------------------------------------------------- worldgen: features
WG = f"{D}/worldgen"
def cf(name, obj):
    w(f"{WG}/configured_feature/{name}.json", obj)

def pf(name, feature, placement):
    w(f"{WG}/placed_feature/{name}.json", {"feature": feature, "placement": placement})

def state_of(name, props=None):
    s = {"Name": ns(name)}
    if props:
        s["Properties"] = props
    return s

cf("salt_flats_surface", {"type": f"{NS}:salt_flats_surface", "config": {}})
pf("salt_flats_surface", f"{NS}:salt_flats_surface", [])
cf("salt_spire", {"type": f"{NS}:salt_spire", "config": {}})
pf("salt_spire", f"{NS}:salt_spire", [{"type": "minecraft:rarity_filter", "chance": 4}, {"type": "minecraft:in_square"},
                                      {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"}, {"type": "minecraft:biome"}])
cf("brine_pool", {"type": "minecraft:lake", "config": {
    "fluid": {"type": "minecraft:simple_state_provider", "state": {"Name": "minecraft:water", "Properties": {"level": "0"}}},
    "barrier": {"type": "minecraft:simple_state_provider", "state": state_of("salt_crust")}}})
pf("brine_pool", f"{NS}:brine_pool", [{"type": "minecraft:rarity_filter", "chance": 3}, {"type": "minecraft:in_square"},
                                      {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"}, {"type": "minecraft:biome"}])

def patch(name, block, tries, below=None, survive=False):
    pred = [{"type": "minecraft:matching_blocks", "blocks": "minecraft:air"}]
    if below:
        pred.append({"type": "minecraft:matching_blocks", "offset": [0, -1, 0], "blocks": [ns(b) for b in below]})
    if survive:
        pred.append({"type": "minecraft:would_survive", "state": state_of(block)})
    cf(name, {"type": "minecraft:random_patch", "config": {"tries": tries, "xz_spread": 7, "y_spread": 3, "feature": {
        "feature": {"type": "minecraft:simple_block", "config": {"to_place": {"type": "minecraft:simple_state_provider", "state": state_of(block)}}},
        "placement": [{"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:all_of", "predicates": pred}}]}}})

patch("patch_salt_crystal", "salt_crystal", 12, below=["salt_crust", "rose_salt"])
pf("patch_salt_crystal", f"{NS}:patch_salt_crystal", [{"type": "minecraft:rarity_filter", "chance": 2}, {"type": "minecraft:in_square"},
                                                      {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING"}, {"type": "minecraft:biome"}])
patch("patch_glasswort", "glasswort", 32, survive=True)
pf("patch_glasswort", f"{NS}:patch_glasswort", [{"type": "minecraft:count", "count": 2}, {"type": "minecraft:in_square"},
                                                {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING"}, {"type": "minecraft:biome"}])

# ----------------------------------------------------------------------------- worldgen: biome
monster = lambda t, wt, mn, mx: {"type": t, "weight": wt, "minCount": mn, "maxCount": mx}
w(f"{WG}/biome/salt_flats.json", {
    "attributes": {
        "minecraft:audio/background_music": {"default": {"max_delay": 24000, "min_delay": 12000, "sound": "minecraft:music.overworld.desert"}},
        "minecraft:audio/ambient_sounds": {"additions": {"sound": f"{NS}:ambient.salt_flats.additions", "tick_chance": 0.006}},
        "minecraft:gameplay/snow_golem_melts": True,
        "minecraft:visual/sky_color": "#9cc4ee",
        "minecraft:visual/fog_color": "#f3ddd6",
        "minecraft:visual/water_fog_color": "#d77f99",
        "minecraft:visual/ambient_particles": [{"particle": {"type": "minecraft:white_ash"}, "probability": 0.004}],
    },
    "carvers": ["minecraft:cave", "minecraft:cave_extra_underground", "minecraft:canyon"],
    "downfall": 0.0,
    "has_precipitation": False,
    "temperature": 2.0,
    "effects": {"water_color": "#e8869f", "grass_color": "#b5b27c", "foliage_color": "#a9a877", "dry_foliage_color": "#c9b38e"},
    "features": [
        [f"{NS}:salt_flats_surface"],
        ["minecraft:lake_lava_underground", f"{NS}:brine_pool"],
        ["minecraft:amethyst_geode", f"{NS}:salt_spire"],
        ["minecraft:fossil_upper", "minecraft:fossil_lower", "minecraft:monster_room", "minecraft:monster_room_deep"],
        [],
        [],
        ["minecraft:ore_dirt", "minecraft:ore_gravel", "minecraft:ore_granite_upper", "minecraft:ore_granite_lower",
         "minecraft:ore_diorite_upper", "minecraft:ore_diorite_lower", "minecraft:ore_andesite_upper", "minecraft:ore_andesite_lower",
         "minecraft:ore_tuff", "minecraft:ore_coal_upper", "minecraft:ore_coal_lower", "minecraft:ore_iron_upper", "minecraft:ore_iron_middle",
         "minecraft:ore_iron_small", "minecraft:ore_gold", "minecraft:ore_gold_lower", "minecraft:ore_redstone", "minecraft:ore_redstone_lower",
         "minecraft:ore_diamond", "minecraft:ore_diamond_medium", "minecraft:ore_diamond_large", "minecraft:ore_diamond_buried",
         "minecraft:ore_lapis", "minecraft:ore_lapis_buried", "minecraft:ore_copper", "minecraft:underwater_magma",
         "minecraft:disk_sand", "minecraft:disk_clay", "minecraft:disk_gravel"],
        [],
        ["minecraft:spring_water", "minecraft:spring_lava"],
        ["minecraft:glow_lichen", "minecraft:patch_dry_grass_desert", "minecraft:patch_dead_bush_2",
         f"{NS}:patch_salt_crystal", f"{NS}:patch_glasswort"],
        ["minecraft:freeze_top_layer"],
    ],
    "spawn_costs": {},
    "spawners": {
        "ambient": [monster("minecraft:bat", 10, 8, 8)],
        "axolotls": [],
        "creature": [monster(f"{NS}:flamingo", 12, 3, 6), monster("minecraft:rabbit", 4, 2, 3), monster("minecraft:camel", 1, 1, 1)],
        "misc": [],
        "monster": [monster("minecraft:spider", 100, 4, 4), monster("minecraft:zombie", 15, 4, 4), monster("minecraft:zombie_villager", 1, 1, 1),
                    monster("minecraft:skeleton", 80, 4, 4), monster("minecraft:creeper", 100, 4, 4), monster("minecraft:enderman", 10, 1, 4),
                    monster("minecraft:witch", 5, 1, 1), monster(f"{NS}:brined", 80, 2, 4), monster("minecraft:husk", 20, 2, 4)],
        "underground_water_creature": [monster("minecraft:glow_squid", 10, 4, 6)],
        "water_ambient": [monster(f"{NS}:brine_shrimp", 25, 4, 8)],
        "water_creature": [],
    },
})

# ----------------------------------------------------------------------------- worldgen: structures
def single_pool(name, location, processors="minecraft:empty"):
    w(f"{WG}/template_pool/{name}.json", {"fallback": "minecraft:empty", "elements": [{"weight": 1, "element": {
        "element_type": "minecraft:single_pool_element", "location": f"{NS}:{location}", "processors": processors, "projection": "rigid"}}]})

single_pool("saltworks/start", "saltworks", f"{NS}:saltworks")
single_pool("salt_mine/start", "salt_mine", f"{NS}:salt_mine")
w(f"{WG}/processor_list/saltworks.json", {"processors": [
    {"processor_type": "minecraft:rule", "rules": [
        {"input_predicate": {"predicate_type": "minecraft:random_block_match", "block": f"{NS}:rose_salt_bricks", "probability": 0.25},
         "location_predicate": {"predicate_type": "minecraft:always_true"}, "output_state": state_of("cracked_rose_salt_bricks")},
        {"input_predicate": {"predicate_type": "minecraft:random_block_match", "block": f"{NS}:salt_crust", "probability": 0.15},
         "location_predicate": {"predicate_type": "minecraft:always_true"}, "output_state": state_of("rose_salt")}]},
    {"processor_type": "minecraft:rule", "rules": [
        {"input_predicate": {"predicate_type": "minecraft:block_match", "block": "minecraft:suspicious_sand"},
         "location_predicate": {"predicate_type": "minecraft:always_true"}, "output_state": {"Name": "minecraft:suspicious_sand", "Properties": {"dusted": "0"}},
         "block_entity_modifier": {"type": "minecraft:append_loot", "loot_table": f"{NS}:archaeology/saltworks"}}]}]})
w(f"{WG}/processor_list/salt_mine.json", {"processors": [
    {"processor_type": "minecraft:rule", "rules": [
        {"input_predicate": {"predicate_type": "minecraft:random_block_match", "block": f"{NS}:rose_salt_bricks", "probability": 0.3},
         "location_predicate": {"predicate_type": "minecraft:always_true"}, "output_state": state_of("cracked_rose_salt_bricks")},
        {"input_predicate": {"predicate_type": "minecraft:random_block_match", "block": "minecraft:oak_planks", "probability": 0.15},
         "location_predicate": {"predicate_type": "minecraft:always_true"}, "output_state": {"Name": "minecraft:cobweb"}}]}]})
w(f"{WG}/structure/saltworks.json", {
    "type": "minecraft:jigsaw", "biomes": f"#{NS}:has_structure/saltworks", "step": "surface_structures", "spawn_overrides": {},
    "terrain_adaptation": "beard_thin", "start_pool": f"{NS}:saltworks/start", "size": 1,
    "start_height": {"absolute": -1}, "project_start_to_heightmap": "WORLD_SURFACE_WG", "max_distance_from_center": 80,
    "use_expansion_hack": False})
w(f"{WG}/structure/salt_mine.json", {
    "type": "minecraft:jigsaw", "biomes": f"#{NS}:has_structure/salt_mine", "step": "underground_structures",
    "spawn_overrides": {},
    "terrain_adaptation": "none", "start_pool": f"{NS}:salt_mine/start", "size": 1,
    "start_height": {"absolute": -13}, "project_start_to_heightmap": "WORLD_SURFACE_WG", "max_distance_from_center": 80,
    "use_expansion_hack": False})
w(f"{WG}/structure_set/saltworks.json", {"placement": {"type": "minecraft:random_spread", "salt": 72611348, "spacing": 22, "separation": 7},
                                         "structures": [{"structure": f"{NS}:saltworks", "weight": 1}]})
w(f"{WG}/structure_set/salt_mine.json", {"placement": {"type": "minecraft:random_spread", "salt": 81944007, "spacing": 34, "separation": 12},
                                         "structures": [{"structure": f"{NS}:salt_mine", "weight": 1}]})
print("data written")
