"""Packs the character sprites of the Ninja Adventure pack into one LibGDX atlas.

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

# name in the game -> (folder in the pack, kind)
# "character": Actor/Character/<folder>/SeparateAnim/{Idle,Walk,Attack,Dead}.png
# "monster":   Actor/Monster/<folder>/SpriteSheet.png (4 directions x 4 walk frames)
CHARACTERS = {
    "warrior": ("Knight", "character"),
    "assassin": ("NinjaDark", "character"),
    "skeleton": ("Skeleton", "character"),
    "ghost": ("Spirit", "monster"),
}


def frames_of(pack, folder, kind):
    """Returns a list of (animation, direction or None, index, image)."""
    result = []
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
        sheet = Image.open(os.path.join(pack, "Actor", "Monster", folder, "SpriteSheet.png")).convert("RGBA")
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
    for name, (folder, kind) in CHARACTERS.items():
        for anim, direction, index, image in frames_of(pack, folder, kind):
            region = f"{name}-{anim}" + (f"-{direction}" if direction else "")
            regions.append((region, index, image))

    cell = FRAME + PADDING
    columns = 16
    rows = (len(regions) + columns - 1) // columns
    width = next_power_of_two(columns * cell)
    height = next_power_of_two(rows * cell)
    page = Image.new("RGBA", (width, height), (0, 0, 0, 0))

    lines = ["", "characters.png", f"size:{width},{height}", "filter:Nearest,Nearest", "repeat:none"]
    for i, (region, index, image) in enumerate(regions):
        x = (i % columns) * cell + PADDING // 2
        y = (i // columns) * cell + PADDING // 2
        page.paste(image, (x, y))
        lines += [region, f"bounds:{x},{y},{FRAME},{FRAME}", f"index:{index}"]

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
