"""Create Deco showcase ("Deco Works") in region r.1.2 of the Pride Showcase (x 512..1023, z 1024..1535).
Writes one server command per line (run with run.py). Flat world: grass top at y=3, build from y=4."""
import sys

D = 'createdeco:'
out = []


def c(s): out.append(s)
def setb(x, y, z, b, m=0, nbt=None): c(f'/setblock {x} {y} {z} {b} {m} replace' + (' ' + nbt if nbt else ''))
def fill(x1, y1, z1, x2, y2, z2, b, m=0, mode=''): c(f'/fill {x1} {y1} {z1} {x2} {y2} {z2} {b} {m} {mode}'.rstrip())
def sign_nbt(lines):
    lines = (lines + ['', '', '', ''])[:4]
    return '{' + ','.join('Text%d:"{\\"text\\":\\"%s\\"}"' % (i + 1, l) for i, l in enumerate(lines)) + '}'


def post(x0, y, z, face, l0, l1, texts):
    """casing post + display board title + wall signs (the showcase label style); face = 'S' (readable from south) / 'N'"""
    w = max(2, min(len(texts), 4)); xs = list(range(x0, x0 + w)); dz = 1 if face == 'S' else -1
    for x in xs:
        setb(x, y, z, 'create:casing', 0)
        setb(x, y + 1, z, 'create:display_board', 0 if face == 'S' else 2)
    order = xs if face == 'S' else list(reversed(xs))
    a, b = l0.center(8 * w), l1.center(8 * w)
    for i, x in enumerate(order):
        c('/blockdata %d %d %d {L0:"%s",L1:"%s"}' % (x, y + 1, z, a[i*8:i*8+8].replace(' ', '_'), b[i*8:i*8+8].replace(' ', '_')))
    for x, txt in zip(order, texts):
        setb(x, y, z + dz, 'minecraft:wall_sign', 3 if face == 'S' else 2, sign_nbt(txt))


METALS = ['andesite', 'brass', 'copper', 'iron', 'zinc', 'industrial_iron']
DYES = ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black']
BRICKS = ['blue', 'dean', 'dusk', 'pearl', 'red', 'scarlet', 'umber', 'verdant']
VARIANTS = ['', 'corner_', 'cracked_', 'long_', 'mossy_', 'short_', 'tiled_']
DECALS = ['warning', 'radioactive', 'electrical', 'fire', 'fire_diamond', 'skull', 'creeper', 'no_entry', 'ice', 'flow', 'fluid',
          'cross', 'up', 'down', 'left', 'right', 'top_left', 'top_right', 'down_left', 'down_right']
# meta helpers
H = {'S': 0, 'W': 1, 'N': 2, 'E': 3}           # EnumFacing horizontal index
F6 = {'D': 0, 'U': 1, 'N': 2, 'S': 3, 'W': 4, 'E': 5}
STAIR = {'E': 0, 'W': 1, 'S': 2, 'N': 3}        # BlockStairs meta (5 - facing index)

# ---------------------------------------------------------------- clear + ground
for y in range(4, 22, 3):
    fill(590, y, 1096, 650, min(y + 2, 21), 1126, 'minecraft:air')
    fill(590, y, 1127, 650, min(y + 2, 21), 1156, 'minecraft:air')
fill(592, 3, 1100, 646, 3, 1126, D + 'short_dusk_bricks')            # plaza
fill(604, 3, 1104, 624, 3, 1118, D + 'tiled_pearl_bricks')           # hall floor

# ---------------------------------------------------------------- hall shell
fill(604, 4, 1104, 624, 12, 1118, D + 'scarlet_bricks', 0, 'hollow')
fill(604, 4, 1104, 624, 5, 1118, D + 'long_dusk_bricks', 0, 'outline')
fill(604, 12, 1104, 624, 12, 1118, D + 'tiled_dusk_bricks', 0, 'outline')
fill(605, 4, 1105, 623, 11, 1117, 'minecraft:air')
for x in (604, 609, 619, 624):                                      # sheet metal pillars (vertical CT)
    for z in (1104, 1118):
        fill(x, 4, z, x, 12, z, D + 'andesite_sheet_metal', 0)
for z in (1111,):
    for x in (604, 624):
        fill(x, 4, z, x, 12, z, D + 'andesite_sheet_metal', 0)
for x0 in (606, 611, 616, 621):                                      # north windows, 2 wide x 4 high
    fill(x0, 7, 1104, x0 + 1, 10, 1104, D + 'industrial_iron_window')
for x0 in (606, 621):
    fill(x0, 7, 1118, x0 + 1, 10, 1118, D + 'industrial_iron_window')
fill(612, 7, 1118, 615, 8, 1118, D + 'brass_window_pane')            # transom over the door
for x in (604, 624):                                                 # side wall panes
    for z0 in (1107, 1114):
        fill(x, 7, z0, x, 9, z0 + 1, D + 'copper_window_pane')
fill(604, 5, 1109, 604, 5, 1113, D + 'andesite_bars')                # floor vent grille (west)
fill(604, 5, 1111, 604, 5, 1111, D + 'andesite_bars')
# roof (sheet metal along x = horizontal CT) + parapet wall + hull vents
fill(603, 13, 1103, 625, 13, 1119, D + 'zinc_sheet_metal', 4)
fill(603, 14, 1103, 625, 14, 1103, D + 'dusk_brick_wall')            # parapet: the 4 edges only
fill(603, 14, 1119, 625, 14, 1119, D + 'dusk_brick_wall')
fill(603, 14, 1104, 603, 14, 1118, D + 'dusk_brick_wall')
fill(625, 14, 1104, 625, 14, 1118, D + 'dusk_brick_wall')
for x in (607, 608, 609):
    setb(x, 14, 1111, D + 'copper_hull', F6['U'])
for x in (607, 608, 609):
    setb(x, 15, 1111, D + 'copper_bars_overlay')

# ---------------------------------------------------------------- doors
setb(613, 4, 1118, D + 'brass_door', 3); setb(613, 5, 1118, D + 'brass_door', 8)      # facing N, hinge left
setb(614, 4, 1118, D + 'brass_door', 3); setb(614, 5, 1118, D + 'brass_door', 9)      # hinge right
setb(624, 4, 1112, D + 'locked_andesite_door', 2); setb(624, 5, 1112, D + 'locked_andesite_door', 8)  # facing W
setb(625, 5, 1111, 'minecraft:stone_button', 1)                      # outside (east face)
setb(623, 5, 1111, 'minecraft:stone_button', 2)                      # inside (west face)
setb(625, 6, 1113, D + 'decal_no_entry', 4 + H['E'])                 # wall decal facing east

# canopy over the entrance: iron sheet metal on support wedges
fill(611, 8, 1119, 616, 8, 1120, D + 'iron_sheet_metal', 4)          # axis x: the long side faces the street
for x in (611, 616):
    setb(x, 7, 1119, D + 'iron_support_wedge', H['S'] * 4 + 0)
setb(611, 6, 1119, D + 'yellow_brass_lamp', F6['S'] * 2 + 1)         # inverted = lit, on the wall
setb(616, 6, 1119, D + 'yellow_brass_lamp', F6['S'] * 2 + 1)
setb(612, 6, 1119, D + 'decal_up', 4 + H['S'])

# ---------------------------------------------------------------- inside: mezzanine catwalk, supports, stairs
for x in (606, 610, 614, 618, 622):
    fill(x, 4, 1106, x, 7, 1106, D + 'andesite_support', F6['U'])
fill(605, 8, 1105, 623, 8, 1106, D + 'andesite_catwalk')
fill(605, 9, 1106, 623, 9, 1106, D + 'andesite_catwalk_railing', 4)  # south side
setb(617, 9, 1106, 'minecraft:air')                                  # opening to the landing
for i, x in enumerate(range(612, 617)):                              # brass catwalk stairs, up to the east
    setb(x, 4 + i, 1108, D + 'brass_catwalk_stairs', H['W'] | 8)     # facing west, right (south) railing
fill(617, 8, 1107, 617, 8, 1108, D + 'brass_catwalk')
setb(617, 9, 1108, D + 'brass_catwalk_railing', 2 | 4)
setb(617, 9, 1107, D + 'brass_catwalk_railing', 2)
setb(611, 4, 1108, D + 'decal_warning', 0 * 4 + H['E'])              # floor decal at the stair foot
for x in (608, 612, 620):                                            # wedges under the catwalk, on the north wall
    setb(x, 7, 1105, D + 'andesite_support_wedge', H['S'] * 4 + 2)
# ladder to the roof hatch
fill(623, 4, 1109, 623, 12, 1109, D + 'industrial_iron_ladder', F6['W'])
setb(623, 13, 1109, D + 'industrial_iron_trapdoor', 8)
# outside ladder (west wall)
fill(603, 4, 1116, 603, 12, 1116, D + 'iron_ladder', F6['W'])
# hanging lamps (inverted = lit without redstone)
for x in (607, 612, 617, 622):
    setb(x, 11, 1112, D + 'yellow_zinc_lamp', F6['D'] * 2 + 1)
# redstone lamp demo: red copper lamp + lever
setb(623, 6, 1115, D + 'red_copper_lamp', F6['W'] * 2)
setb(623, 5, 1115, 'minecraft:lever', 2)                             # on the east wall, facing west
setb(623, 7, 1115, D + 'decal_electrical', 4 + H['W'])
# blue / green lamps on the catwalk posts
setb(610, 8, 1107, D + 'blue_andesite_lamp', F6['U'] * 2 + 1) if False else None
# brass hull "tank" with a radioactive sign
fill(619, 4, 1113, 621, 6, 1115, D + 'brass_hull', F6['U'])
setb(618, 5, 1114, D + 'decal_radioactive', 4 + H['W'])
# counter with coin stacks + placard
fill(606, 4, 1114, 609, 4, 1115, 'create:casing', 0)
setb(606, 5, 1114, D + 'gold_coinstack', 7)
setb(607, 5, 1114, D + 'brass_coinstack', 4)
setb(608, 5, 1114, D + 'copper_coinstack', 2)
setb(609, 5, 1114, D + 'zinc_coinstack', 0)
setb(605, 6, 1115, D + 'blue_placard', 4 + H['E'])
setb(605, 6, 1113, D + 'red_placard', 4 + H['E'])
setb(605, 8, 1114, D + 'decal_fire_diamond', 4 + H['E'])
PL = []   # placards holding items (TileEntityPlacard NBT "Item")
PL.append((605, 6, 1115, 'create:ingredient', 18)); PL.append((605, 6, 1113, 'createdeco:andesite_sheet', 0))
# floor arrows from the door
setb(613, 4, 1116, D + 'decal_up', 0 * 4 + H['N'])
setb(614, 4, 1116, D + 'decal_up', 0 * 4 + H['N'])
# trapdoor shutters on the side windows (open, outside)
for z in (1107, 1108):
    setb(603, 9, z, D + 'zinc_trapdoor', 4 + 2 + 8)                   # west wall, open
for z in (1107, 1108):
    setb(625, 9, z, D + 'zinc_trapdoor', 4 + 3 + 8)

# ---------------------------------------------------------------- container yard (west) with mesh fence
fill(593, 4, 1104, 601, 4, 1116, D + 'zinc_mesh_fence', 0, 'outline')
fill(593, 4, 1105, 601, 4, 1115, 'minecraft:air')
fill(593, 4, 1104, 601, 4, 1104, D + 'zinc_mesh_fence', 1)           # north run with the top rail
setb(601, 4, 1110, D + 'industrial_iron_bars')                       # gate bars
setb(601, 4, 1111, 'minecraft:air')
fill(594, 4, 1106, 596, 5, 1107, D + 'blue_shipping_container', 1)   # 3x2x2 box, axis x
fill(594, 4, 1110, 596, 4, 1110, D + 'red_shipping_container', 1)
fill(594, 5, 1110, 596, 5, 1110, D + 'yellow_shipping_container', 1)
fill(594, 4, 1113, 594, 4, 1115, D + 'green_shipping_container', 0)
setb(597, 6, 1106, 'minecraft:hopper', 0)                           # hopper feeding the box from a chest
setb(597, 7, 1106, 'minecraft:chest', 2)

# ---------------------------------------------------------------- brick sampler (south-east, faces south)
for i, col in enumerate(BRICKS):
    x = 628 + 2 * i
    for j, v in enumerate(VARIANTS):
        name = D + v + col + '_bricks' if not (col == 'red' and v == '') else 'minecraft:brick_block'
        setb(x, 4 + j, 1124, name)
    setb(x, 11, 1124, D + 'tiled_' + col + '_bricks')
    base = D + col + '_brick' if col != 'red' else D + 'long_red_brick'
    setb(x, 4, 1123, base + '_stairs', STAIR['S'])
    setb(x, 4, 1122, base + '_slab', 0)
    setb(x, 4, 1121, base + '_wall', 0)
    setb(x, 5, 1121, base + '_wall', 0)
    setb(x, 11, 1123, 'minecraft:wall_sign', 2, sign_nbt([col.upper(), 'bricks:', 'plain..tiled', 'bottom->top']))

# ---------------------------------------------------------------- metal catalogue (north of the hall: every metal block)
ROWS = ['bars', 'bars_overlay', 'mesh_fence', 'catwalk', 'catwalk_railing', 'catwalk_stairs', 'hull', 'support', 'support_wedge',
        'sheet_metal', 'window', 'window_pane', 'trapdoor', 'ladder']
for i, m in enumerate(METALS):
    x = 604 + 4 * i
    for j, r in enumerate(ROWS):
        z = 1098 - j
        name = D + m + '_' + r
        if r == 'bars' and m == 'iron': name = 'minecraft:iron_bars'
        if r == 'trapdoor' and m == 'iron': name = 'minecraft:iron_trapdoor'
        if r == 'ladder' and m in ('andesite', 'brass', 'copper'): name = 'create:%s_ladder' % m
        meta = {'catwalk_railing': 1, 'catwalk_stairs': H['S'] | 4 | 8, 'hull': F6['U'], 'support': F6['U'], 'support_wedge': H['S'] * 4,
                'ladder': F6['S'], 'trapdoor': 0}.get(r, 0)
        if r == 'ladder': setb(x, 4, z - 1, D + m + '_sheet_metal')   # wall for the ladder
        setb(x, 4, z, name, meta)
    for k, col in enumerate(['yellow', 'red', 'green', 'blue']):
        setb(x + 1, 4, 1098 - 2 * k, 'create:casing', 0)
        setb(x + 1, 5, 1098 - 2 * k, D + col + '_' + m + '_lamp', F6['U'] * 2 + 1)
    if m not in ('iron',):
        setb(x + 2, 4, 1096, D + m + '_door', 1); setb(x + 2, 5, 1096, D + m + '_door', 8)        # facing S
        setb(x + 2, 4, 1092, D + 'locked_' + m + '_door', 1); setb(x + 2, 5, 1092, D + 'locked_' + m + '_door', 8)
    setb(x, 4, 1099, 'minecraft:standing_sign', 8, sign_nbt([m.replace('_', ' ').upper(), '', 'front to back:', 'bars..ladder']))

# ---------------------------------------------------------------- placard + decal wall, coloured containers (east)
fill(628, 4, 1104, 647, 8, 1104, D + 'tiled_pearl_bricks')
for i, col in enumerate(d for d in DYES if d != 'white'):
    setb(628 + i, 5, 1105, D + col + '_placard', 4 + H['S'])
setb(643, 5, 1105, 'create:placard', 4 + H['S'])
DYE_META = {'orange': 14, 'magenta': 13, 'light_blue': 12, 'yellow': 11, 'lime': 10, 'pink': 9, 'gray': 8, 'light_gray': 7, 'cyan': 6,
            'purple': 5, 'blue': 4, 'brown': 3, 'green': 2, 'red': 1, 'black': 0}
for i, col in enumerate(d for d in DYES if d != 'white'):
    PL.append((628 + i, 5, 1105, 'minecraft:dye', DYE_META[col]))
for (x, y, z, item, dmg) in PL:
    c('/blockdata %d %d %d {Item:{id:"%s",Count:1b,Damage:%ds}}' % (x, y, z, item, dmg))
for i, dname in enumerate(DECALS):
    setb(628 + i, 7, 1105, D + 'decal_' + dname, 4 + H['S'])
for i, col in enumerate(DYES):
    setb(628 + i, 4, 1110, D + col + '_shipping_container', 0)
for i, m in enumerate(['gold', 'brass', 'copper', 'iron', 'zinc', 'industrial_iron']):
    setb(630 + 2 * i, 4, 1114, D + m + '_coinstack', 7 - i)

# ---------------------------------------------------------------- labels
post(612, 4, 1123, 'S', 'CREATE DECO', 'LEGACY', [
    ['Create Deco', 'add-on: metal', 'props + bricks', 'for Create'],
    ['Hall: catwalks', 'stairs, lamps,', 'doors, windows', 'sheet metal'],
    ['Brass doors =', 'by hand. Side', 'door is LOCKED:', 'button only'],
    ['Lamps: power', 'the block they', 'hang on. Click', 'a lamp = invert']])
post(598, 4, 1118, 'S', 'CONTAINER', 'YARD', [
    ['Shipping', 'containers =', 'item vaults.', 'Same colour'],
    ['side by side', 'share slots', '(2x2 / 3x3 box', 'or a row)']])
post(633, 4, 1119, 'N', 'BRICKS', '8 COLOURS', [
    ['8 bricks around', 'a Create stone', '= 4 coloured', 'bricks'],
    ['Mechanical saw', '+ filter turns', 'them into the', 'other styles'],
    ['Furnace =', 'cracked.', 'Brick + vine', '= mossy']])
post(597, 4, 1100, 'N', 'EVERY', 'METAL', [
    ['6 metals: and.', 'brass copper', 'iron zinc', 'industrial'],
    ['Catwalk item on', 'a catwalk side', '= next one.', 'Railing adds'],
    ['a side; sneak+', 'wrench takes', 'it back.']])
post(636, 4, 1107, 'S', 'PLACARDS', 'DECALS', [
    ['Placard: click', 'an item in.', 'Same item =', 'redstone ding'],
    ['Decals: iron', 'sheet in a saw', 'or crafting.', 'Floor/wall/top']])

open(sys.argv[1], 'w').write('\n'.join(x for x in out if x) + '\n')
print(len(out), 'commands')
