"""Packs the character and effect sprites of the Ninja Adventure pack into one LibGDX atlas.

Usage (from the project root, Pillow required: pip install pillow):
    python3 tools/pack_characters.py "<path to the unzipped Ninja Adventure - Asset Pack>"

Writes assets/sprites/characters.png and assets/sprites/characters.atlas.

Region names: <character>-<animation>-<direction>, one region per frame with its index, so
the game gets an animation with atlas.findRegions("warrior-walk-down").
Directions follow the pack's column order: down, up, left, right.
To add a character, add a line to CHARACTERS and run the script again.
"""
import os
import sys

from PIL import Image

FRAME = 16
PADDING = 2
DIRECTIONS = ["down", "up", "left", "right"]

# name in the game -> (folder in the pack, kind[, sheet file])
# "character": Actor/Character/<folder>/SeparateAnim/{Idle,Walk,Attack,Dead}.png
# "monster":   Actor/Monster/<folder>/SpriteSheet.png (4 directions x 4 walk frames)
# "boss":      Actor/Boss/<folder>/Idle.png (one row of square frames, no direction)
CHARACTERS = {
    "warrior": ("Knight", "character"),
    "assassin": ("NinjaDark", "character"),
    "skeleton": ("Skeleton", "character"),
    "ghost": ("Spirit", "monster"),
    "wolf": ("Beast2", "monster", "Beast2.png"),
    "pumpkin": ("Flam", "monster"),
    "giantspider": ("SpiderRed", "monster"),
    "smallspider": ("SpiderYellow", "monster"),
    "pumpkinboss": ("GiantFlam", "boss"),
}

# region name -> (sheet in the pack's FX folder, frame width). Frames are on one row.
EFFECTS = {
    "shuriken-fly": ("Projectile/Shuriken.png", 16),
    "circleshuriken-fly": ("Projectile/ShurikenMagic.png", 16),
    "ghostbolt-fly": ("Projectile/EnergyBall.png", 16),
    "whirlwind-spin": ("Slash/SpriteSheetCircular.png", 54),
    "charge-aura": ("Magic/Aura/SpriteSheet.png", 25),
    "slash-hit": ("Slash/SpriteSheetSlash01.png", 26),
}


def effect_frames(pack, path, frame_width):
    """Returns the frames of an effect, from left to right."""
    sheet = Image.open(os.path.join(pack, "FX", path)).convert("RGBA")
    count = sheet.width // frame_width
    return [sheet.crop((i * frame_width, 0, (i + 1) * frame_width, sheet.height)) for i in range(count)]


def frames_of(pack, folder, kind, sheet_name="SpriteSheet.png"):
    """Returns a list of (animation, direction or None, index, image)."""
    result = []
    if kind == "boss":
        sheet = Image.open(os.path.join(pack, "Actor", "Boss", folder, "Idle.png")).convert("RGBA")
        size = sheet.height
        for index in range(sheet.width // size):
            result.append(("idle", None, index, sheet.crop((index * size, 0, (index + 1) * size, size))))
        return result
    if kind == "character":
        base = os.path.join(pack, "Actor", "Character", folder, "SeparateAnim")
        walk = Image.open(os.path.join(base, "Walk.png")).convert("RGBA")
        for col, direction in enumerate(DIRECTIONS):
            for row in range(walk.height // FRAME):
                result.append(("walk", direction, row, crop(walk, col, row)))
        for anim in ("idle", "attack"):
            sheet = Image.open(os.path.join(base, anim.capitalize() + ".png")).convert("RGBA")
            for col, direction in enumerate(DIRECTIONS):
                result.append((anim, direction, 0, crop(sheet, col, 0)))
        dead = Image.open(os.path.join(base, "Dead.png")).convert("RGBA")
        result.append(("dead", None, 0, crop(dead, 0, 0)))
    else:
        sheet = Image.open(os.path.join(pack, "Actor", "Monster", folder, sheet_name)).convert("RGBA")
        for col, direction in enumerate(DIRECTIONS):
            for row in range(sheet.height // FRAME):
                result.append(("walk", direction, row, crop(sheet, col, row)))
            result.append(("idle", direction, 0, crop(sheet, col, 0)))
    return result


def crop(sheet, col, row):
    return sheet.crop((col * FRAME, row * FRAME, (col + 1) * FRAME, (row + 1) * FRAME))


def main():
    pack = sys.argv[1]
    root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    out_dir = os.path.join(root, "assets", "sprites")
    os.makedirs(out_dir, exist_ok=True)

    regions = []
    for name, entry in CHARACTERS.items():
        for anim, direction, index, image in frames_of(pack, *entry):
            region = f"{name}-{anim}" + (f"-{direction}" if direction else "")
            regions.append((region, index, image))
    for region, (path, frame_width) in EFFECTS.items():
        for index, image in enumerate(effect_frames(pack, path, frame_width)):
            regions.append((region, index, image))

    # Shelf packing: frames are placed left to right, a new row starts when the line is full.
    width = 512
    placed = []
    x, y, row_height = 0, 0, 0
    for region, index, image in regions:
        w, h = image.width + PADDING, image.height + PADDING
        if x + w > width:
            x, y, row_height = 0, y + row_height, 0
        placed.append((region, index, image, x + PADDING // 2, y + PADDING // 2))
        x += w
        row_height = max(row_height, h)
    height = next_power_of_two(y + row_height)
    page = Image.new("RGBA", (width, height), (0, 0, 0, 0))

    lines = ["", "characters.png", f"size:{width},{height}", "filter:Nearest,Nearest", "repeat:none"]
    for region, index, image, px, py in placed:
        page.paste(image, (px, py))
        lines += [region, f"bounds:{px},{py},{image.width},{image.height}", f"index:{index}"]

    page.save(os.path.join(out_dir, "characters.png"))
    with open(os.path.join(out_dir, "characters.atlas"), "w", encoding="utf-8") as atlas:
        atlas.write("\n".join(lines) + "\n")
    print(f"{len(regions)} frames packed into {width}x{height}")


def next_power_of_two(value):
    size = 1
    while size < value:
        size *= 2
    return size


if __name__ == "__main__":
    main()
