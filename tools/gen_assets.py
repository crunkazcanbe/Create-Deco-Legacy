#!/usr/bin/env python3
"""Convert Create Deco 2.1.3 (1.21) assets + recipes into 1.12.2 resources for Create Deco Legacy.

Input : ~/mc-mods/_create-reference/createdeco-jar/x  (unzipped createdeco-2.1.3.jar)
Output: src/main/resources/assets/createdeco/...   (blockstates, models, textures, lang, recipes, machine_recipes.json)
Prints every recipe it had to skip and why.
"""
import json, os, re, shutil, sys
from pathlib import Path

SRC = Path(os.path.expanduser('~/mc-mods/_create-reference/createdeco-jar/x'))
ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / 'src/main/resources/assets/createdeco'
A = SRC / 'assets/createdeco'
D = SRC / 'data/createdeco/recipe'
D2 = SRC / 'data/minecraft/recipe'   # Create Deco's datagen saved ~150 of its recipes (catwalks, bars, placards...) here

# ---------------------------------------------------------------- models
SAME_MC = {'cube_all', 'cube_column', 'cube', 'block', 'stairs', 'inner_stairs', 'outer_stairs', 'fence_post',
           'iron_bars_post_ends', 'iron_bars_post', 'iron_bars_cap', 'iron_bars_cap_alt', 'iron_bars_side', 'iron_bars_side_alt',
           'ladder', 'thin_block', 'wall_inventory', 'fence_inventory'}
MC_PARENT = {
    'slab': 'block/half_slab', 'slab_top': 'block/upper_slab',
    'template_wall_post': 'block/wall_post', 'template_wall_side': 'block/wall_side',
    'template_wall_side_tall': 'createdeco:block/_mc/wall_side_tall',
    # 1.20 door models -> the 1.12 ones (same geometry; the 1.20 blockstates rotate them exactly like 1.12's iron door)
    'door_bottom_left': 'block/door_bottom', 'door_bottom_left_open': 'block/door_bottom_rh',
    'door_bottom_right': 'block/door_bottom_rh', 'door_bottom_right_open': 'block/door_bottom',
    'door_top_left': 'block/door_top', 'door_top_left_open': 'block/door_top_rh',
    'door_top_right': 'block/door_top_rh', 'door_top_right_open': 'block/door_top',
    'template_orientable_trapdoor_bottom': 'block/trapdoor_bottom', 'template_orientable_trapdoor_top': 'block/trapdoor_top',
    'template_orientable_trapdoor_open': 'block/trapdoor_open', 'template_trapdoor_bottom': 'block/trapdoor_bottom',
    'cube_column_horizontal': 'createdeco:block/_mc/cube_column_horizontal',
}
MC_TEX = {'iron_bars': 'iron_bars'}   # 1.20 minecraft:block/<x> -> 1.12 minecraft:blocks/<y>
DROP_KEYS = {'render_type', 'credit', 'groups', 'texture_size', 'gui_light', 'loader'}


def parent(p):
    if p.startswith('minecraft:'): p = p[10:]
    if p.startswith('item/'): return p
    if p.startswith('block/'):
        n = p[6:]
        if n in SAME_MC: return p
        if n in MC_PARENT: return MC_PARENT[n]
        raise SystemExit('unmapped vanilla parent ' + p)
    return p


def texture(t):
    if t.startswith('#'): return t
    if t.startswith('minecraft:block/'): return 'minecraft:blocks/' + MC_TEX.get(t[16:], t[16:])
    if t.startswith('minecraft:item/'): return 'minecraft:items/' + t[15:]
    if t.startswith('create:block/vault/'):   # plain Create vault art: use the blue container's (same layout)
        return 'createdeco:block/palettes/shipping_containers/blue/' + t[len('create:block/vault/'):]
    return t


def model(d):
    out = {}
    for k, v in d.items():
        if k in DROP_KEYS: continue
        if k == 'parent': v = parent(v)
        if k == 'textures': v = {a: texture(b) for a, b in v.items()}
        out[k] = v
    return out


def write(p, obj):
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(obj, indent=1) + '\n')


# ---------------------------------------------------------------- blockstates
# 1.21 properties our 1.12 blocks do not have: keep only the variants with this value, then drop the property
DROP_PROPS = {'waterlogged': 'false', 'powered': 'false', 'large': 'false'}
KEEP_POWERED = ('_door',)  # door keys never carry 'powered'; trapdoors drop it


def mref(m):
    # 1.12 blockstate models are looked up under models/block/
    if m.startswith('createdeco:block/'): return 'createdeco:' + m[len('createdeco:block/'):]
    if m.startswith('minecraft:block/'): return 'minecraft:' + m[len('minecraft:block/'):]
    raise SystemExit('unmapped model ref ' + m)


def fix_apply(a):
    if isinstance(a, list): return [fix_apply(x) for x in a]
    a = dict(a); a['model'] = mref(a['model']); return a


def blockstate(d):
    if 'variants' in d:
        out = {}
        for key, val in d['variants'].items():
            kv = [x for x in key.split(',') if x]
            ok = True; keep = []
            for x in kv:
                n, v = x.split('=')
                if n in DROP_PROPS:
                    if v != DROP_PROPS[n]: ok = False
                    continue
                keep.append(x)
            if not ok: continue
            out[','.join(keep) or 'normal'] = fix_apply(val)
        return {'variants': out}
    parts = []
    for c in d['multipart']:
        w = c.get('when')
        if w is not None:
            def clean(w):
                w = dict(w)
                if 'OR' in w: return {'OR': [x for x in (clean(y) for y in w['OR']) if x is not None]}
                for n in list(w):
                    if n in DROP_PROPS:
                        vals = str(w.pop(n)).split('|')
                        if DROP_PROPS[n] not in vals: return None
                return w
            w = clean(w)
            if w is None: continue
        part = {'apply': fix_apply(c['apply'])}
        if w: part['when'] = w
        parts.append(part)
    return {'multipart': parts}


# ---------------------------------------------------------------- recipes
SKIP = []
ORESTONE = {'asurine': 0, 'crimsite': 1, 'limestone': 2, 'ochrum': 3, 'scorchia': 4, 'scoria': 5, 'veridium': 6}
METAL_ORE = {'andesite_alloy': 'AndesiteAlloy', 'brass': 'Brass', 'copper': 'Copper', 'industrial_iron': 'IndustrialIron',
             'iron': 'Iron', 'zinc': 'Zinc', 'gold': 'Gold'}
ITEM = {
    'create:andesite_alloy': {'item': 'create:ingredient', 'data': 15},
    'create:brass_ingot': {'ore': 'ingotBrass'}, 'create:zinc_ingot': {'ore': 'ingotZinc'},
    'create:brass_nugget': {'ore': 'nuggetBrass'}, 'create:zinc_nugget': {'ore': 'nuggetZinc'}, 'create:copper_nugget': {'ore': 'nuggetCopper'},
    'create:iron_sheet': {'ore': 'plateIron'}, 'create:industrial_iron_block': {'item': 'create:industrial_iron_block'},
    'minecraft:copper_ingot': {'ore': 'ingotCopper'}, 'minecraft:iron_ingot': {'ore': 'ingotIron'},
    'minecraft:iron_nugget': {'ore': 'nuggetIron'}, 'minecraft:gold_nugget': {'ore': 'nuggetGold'},
    'minecraft:brick': {'item': 'minecraft:brick'}, 'minecraft:bricks': {'item': 'minecraft:brick_block'},
    'minecraft:iron_bars': {'item': 'minecraft:iron_bars'}, 'minecraft:redstone_torch': {'item': 'minecraft:redstone_torch'},
    'minecraft:torch': {'item': 'minecraft:torch'}, 'minecraft:string': {'ore': 'string'},
    'minecraft:white_dye': {'ore': 'dyeWhite'},
    'minecraft:copper_door': {'item': 'createdeco:copper_door'},
    'minecraft:item_frame': {'item': 'minecraft:item_frame'}, 'minecraft:vine': {'item': 'minecraft:vine'},
    'minecraft:barrel': {'ore': 'chestWood'},
    'minecraft:netherite_ingot': {'ore': 'ingotNetherite'},   # no barrel in 1.12
    'create:item_vault': {'item': 'create:item_vault'},
    'create:brass_sheet': {'ore': 'plateBrass'}, 'create:copper_sheet': {'ore': 'plateCopper'}, 'create:golden_sheet': {'ore': 'plateGold'},
    # 1.12 has neither: closest light sources of the right colour
    'minecraft:glow_berries': {'ore': 'dustGlowstone'}, 'minecraft:soul_torch': {'item': 'minecraft:prismarine_crystals'},
}
ITEM_OUT = {'create:placard': {'item': 'create:placard'}, 'minecraft:netherite_ingot': {'item': 'futuremc:netherite_ingot'}}
NO_112 = ()   # netherite: Future MC (futuremc:netherite_ingot / ingotNetherite) stands in for 1.16+ netherite


def ing(x):
    if isinstance(x, list):
        alts = [ing(y) for y in x]
        return None if None in alts else alts
    if 'tag' in x:
        t = x['tag']
        m = re.match(r'c:(ingots|nuggets|plates|storage_blocks)/(\w+)$', t)
        if m:
            kind = {'ingots': 'ingot', 'nuggets': 'nugget', 'plates': 'plate', 'storage_blocks': 'block'}[m.group(1)]
            if m.group(2) == 'andesite_alloy' and kind == 'ingot': return {'item': 'create:ingredient', 'data': 15}
            if m.group(2) == 'andesite_alloy' and kind == 'block': return {'item': 'create:metal', 'data': 0}
            return {'ore': kind + METAL_ORE[m.group(2)]}
        if t == 'c:glass_blocks/colorless': return {'ore': 'blockGlassColorless'}
        if t == 'createdeco:placards': return {'ore': 'createdecoPlacard'}
        return None
    i = x.get('item') or x.get('id')
    if any(n in i for n in NO_112): return None
    if i in ITEM: return dict(ITEM[i])
    m = re.match(r'minecraft:(\w+)_dye$', i)
    if m: return {'ore': 'dye' + ''.join(w.capitalize() for w in m.group(1).split('_'))}
    if i.startswith('createdeco:'): return {'item': i}
    if i.startswith('create:') and i[7:] in ORESTONE: return {'item': 'create:natural_orestone', 'data': ORESTONE[i[7:]]}
    return None


def pad(rows):
    """Create Deco 2.1.3 ships a few shaped recipes with ragged rows (catwalk "p"/"pBp"/"p", railing "ppp"/"BB"/"BB");
    1.21 and 1.12 both reject those. Centre short rows; a 2-wide pair of the same key becomes "X X"."""
    w = max(len(r) for r in rows)
    out = []
    for r in rows:
        if len(r) == w: out.append(r)
        elif w == 3 and len(r) == 2 and r[0] == r[1]: out.append(r[0] + ' ' + r[1])
        else:
            left = (w - len(r)) // 2
            out.append(' ' * left + r + ' ' * (w - len(r) - left))
    return out


def to112(spec):
    if spec is None: return None
    if isinstance(spec, list): return [to112(s) for s in spec]
    if 'ore' in spec: return {'type': 'forge:ore_dict', 'ore': spec['ore']}
    return dict(spec)


def result(r):
    i = r.get('id') or r.get('item')
    if any(n in i for n in NO_112): return None
    o = dict(ITEM_OUT.get(i, {'item': i}))
    if r.get('count', 1) != 1: o['count'] = r['count']
    return o


def convert_recipes():
    rdir = OUT / 'recipes'
    if rdir.exists(): shutil.rmtree(rdir)
    machine = {'cutting': [], 'pressing': [], 'smelting': []}
    n = 0
    seen = set()
    for f in sorted(D.rglob('*.json')) + sorted(D2.rglob('*.json')):
        base = D if D in f.parents else D2
        name = f.relative_to(base).as_posix()[:-5].replace('/', '_')
        if name in seen: name += '_2'
        seen.add(name)
        d = json.loads(f.read_text())
        t = d['type']
        try:
            if t in ('minecraft:crafting_shaped', 'minecraft:crafting_shapeless'):
                out = result(d['result'])
                if out is None: raise ValueError('result not in 1.12')
                r = {'type': t}
                if t.endswith('shaped'):
                    keys = {}
                    for k, v in d['key'].items():
                        s = ing(v)
                        if s is None: raise ValueError('ingredient ' + json.dumps(v))
                        keys[k] = to112(s)
                    r['pattern'] = pad(d['pattern']); r['key'] = keys
                else:
                    ings = []
                    for v in d['ingredients']:
                        s = ing(v)
                        if s is None: raise ValueError('ingredient ' + json.dumps(v))
                        ings.append(to112(s))
                    r['ingredients'] = ings
                r['result'] = out
                if 'netherite_ingot' in json.dumps(r): r['conditions'] = [{'type': 'forge:mod_loaded', 'modid': 'futuremc'}]
                write(rdir / (name + '.json'), r); n += 1
            elif t == 'minecraft:stonecutting':
                s = ing(d['ingredient']); out = result(d['result'])
                if s is None or out is None: raise ValueError('not in 1.12')
                machine['cutting'].append({'id': 'createdeco:' + name, 'in': s, 'out': out})
            elif t == 'create:pressing':
                s = ing(d['ingredients'][0]); out = result(d['results'][0])
                if s is None or out is None: raise ValueError('not in 1.12')
                if out['item'] == 'createdeco:industrial_iron_sheet': out = {'item': 'create:industrial_iron_sheet'}
                machine['pressing'].append({'id': 'createdeco:' + name, 'in': s, 'out': out})
            elif t == 'minecraft:smelting':
                s = ing(d['ingredient']); out = result(d['result'])
                if s is None or out is None: raise ValueError('not in 1.12')
                machine['smelting'].append({'id': 'createdeco:' + name, 'in': s, 'out': out, 'xp': d.get('experience', 0.1)})
            elif t == 'minecraft:blasting':
                continue   # same as the smelting recipe; 1.12 has no blast furnace
            else:
                raise ValueError('type ' + t)
        except ValueError as e:
            SKIP.append((name, str(e)))
    # ---- 1.12 additions: the copper door/trapdoor 1.21 vanilla has and Deco only references
    write(rdir / 'copper_door.json', {'type': 'minecraft:crafting_shaped', 'pattern': ['mm', 'mm', 'mm'],
                                      'key': {'m': to112({'ore': 'ingotCopper'})}, 'result': {'item': 'createdeco:copper_door', 'count': 3}})
    write(rdir / 'copper_trapdoor.json', {'type': 'minecraft:crafting_shaped', 'pattern': ['mm', 'mm'],
                                          'key': {'m': to112({'ore': 'ingotCopper'})}, 'result': {'item': 'createdeco:copper_trapdoor'}})
    # industrial iron sheet = Create Legacy+'s; Deco's own sheet item is not registered
    write(OUT / 'machine_recipes.json', machine)
    return n, machine


# ---------------------------------------------------------------- main
def main():
    for sub in ('blockstates', 'models', 'textures', 'lang'):
        p = OUT / sub
        if p.exists(): shutil.rmtree(p)
    # textures (the 64x32 catwalk "template" sheets are unused and 1.12 rejects them)
    nt = 0
    for f in (A / 'textures').rglob('*.png'):
        if f.name.endswith('_template.png'): continue
        dst = OUT / 'textures' / f.relative_to(A / 'textures')
        dst.parent.mkdir(parents=True, exist_ok=True); shutil.copy2(f, dst); nt += 1
    # models
    nm = 0
    for f in (A / 'models').rglob('*.json'):
        write(OUT / 'models' / f.relative_to(A / 'models'), model(json.loads(f.read_text()))); nm += 1
    # alias templates for 1.20 vanilla parents 1.12 lacks
    # 1.20's cube_column_horizontal = a cube_column whose blockstate turns it on its side (x=90 / y=90); plain
    # cube_column keeps the side texture's "up" along the pillar axis, which is what the vertical CT needs
    write(OUT / 'models/block/_mc/cube_column_horizontal.json', {'parent': 'block/cube_column'})
    # Create's metal ladder parent (not in Create Legacy+): rails + rungs from the ladder texture, at the wall like vanilla
    rail = lambda x: {'from': [x, 0, 13], 'to': [x + 2, 16, 16], 'faces': {
        'north': {'uv': [x, 0, x + 2, 16], 'texture': '#1'}, 'south': {'uv': [x, 0, x + 2, 16], 'texture': '#1', 'cullface': 'south'},
        'east': {'uv': [13, 0, 16, 16], 'texture': '#1'}, 'west': {'uv': [13, 0, 16, 16], 'texture': '#1'},
        'up': {'uv': [x, 0, x + 2, 3], 'texture': '#1'}, 'down': {'uv': [x, 0, x + 2, 3], 'texture': '#1'}}}
    rung = lambda y: {'from': [4, y, 14], 'to': [12, y + 2, 15], 'faces': {
        'north': {'uv': [4, 15 - y, 12, 17 - y], 'texture': '#1'}, 'south': {'uv': [4, 15 - y, 12, 17 - y], 'texture': '#1'},
        'up': {'uv': [4, 15 - y, 12, 16 - y], 'texture': '#1'}, 'down': {'uv': [4, 15 - y, 12, 16 - y], 'texture': '#1'}}}
    write(OUT / 'models/block/ladder.json', {'parent': 'block/block', 'ambientocclusion': False, 'textures': {'particle': '#1'},
                                            'elements': [rail(2), rail(12)] + [rung(y) for y in (1, 5, 9, 13)]})
    write(OUT / 'models/block/_mc/wall_side_tall.json', {
        'textures': {'particle': '#wall'},
        'elements': [{'from': [5, 0, 0], 'to': [11, 16, 8], 'faces': {
            'down': {'texture': '#wall', 'cullface': 'down'}, 'up': {'texture': '#wall', 'cullface': 'up'},
            'north': {'texture': '#wall', 'cullface': 'north'}, 'west': {'texture': '#wall'}, 'east': {'texture': '#wall'}}}]})
    # template models of the 2.1.3 jar point at a few textures that are not in it (children override them): any missing
    # createdeco texture -> the model's first texture that exists (keeps the 1.12 texture-error log clean)
    for f in (OUT / 'models').rglob('*.json'):
        d = json.loads(f.read_text()); t = d.get('textures', {}); ch = False
        def exists(x): return not x.startswith('createdeco:') or (OUT / 'textures' / (x[11:] + '.png')).exists()
        good = [v for v in t.values() if not v.startswith('#') and exists(v)]
        for k, v in list(t.items()):
            if not v.startswith('#') and not exists(v):
                t[k] = good[0] if good else 'createdeco:block/palettes/decals/decal_back'; ch = True
        if ch: write(f, d)
    # blockstates
    nb = 0
    for f in (A / 'blockstates').glob('*.json'):
        write(OUT / 'blockstates' / f.name, blockstate(json.loads(f.read_text()))); nb += 1
    # copper door + trapdoor: Deco ships their textures, clone the andesite ones
    for kind in ('door', 'trapdoor'):
        bs = (OUT / 'blockstates' / f'andesite_{kind}.json').read_text().replace('andesite_', 'copper_')
        (OUT / 'blockstates' / f'copper_{kind}.json').write_text(bs)
        for m in (OUT / 'models/block').glob(f'andesite_{kind}*.json'):
            (m.parent / m.name.replace('andesite_', 'copper_')).write_text(m.read_text().replace('andesite_', 'copper_'))
        im = OUT / 'models/item' / f'andesite_{kind}.json'
        (im.parent / f'copper_{kind}.json').write_text(im.read_text().replace('andesite_', 'copper_'))
    # lang
    lang = json.loads((A / 'lang/en_us.json').read_text())
    # coin stacks: 1.12 has one ItemBlock per block, so the block takes the item's name ("Brass Coin Stack", not
    # Create Deco's block-only "BrassCoin Stack Block")
    for k in list(lang):
        if k.startswith('item.createdeco.') and ('block.createdeco.' + k[16:]) in lang: lang['block.createdeco.' + k[16:]] = lang[k]
    lines = []
    for k, v in sorted(lang.items()):
        p = k.split('.')
        if p[0] == 'block':
            lines.append(f'tile.createdeco.{".".join(p[2:])}.name={v}')
            if p[2].endswith('_lamp'): lines.append(f'tile.createdeco.{p[2]}_lit.name={v}')   # lit twin block (TOP / Waila name)
            if p[2].endswith('_door'): lines.append(f'item.createdeco.{p[2]}.name={v}')   # ItemDoor uses item.*
        elif p[0] == 'item': lines.append(f'item.createdeco.{".".join(p[2:])}.name={v}')
        elif p[0] == 'itemGroup': lines.append(f'{k}={v}')
        else: lines.append(f'{k}={v}')
    lines += ['tile.createdeco.copper_door.name=Copper Door', 'item.createdeco.copper_door.name=Copper Door',
              'tile.createdeco.copper_trapdoor.name=Copper Trapdoor']
    (OUT / 'lang').mkdir(parents=True, exist_ok=True)
    (OUT / 'lang/en_us.lang').write_text('\n'.join(lines) + '\n')
    n, machine = convert_recipes()
    print(f'textures {nt}, models {nm}, blockstates {nb + 2}, crafting recipes {n + 2}, cutting {len(machine["cutting"])}, '
          f'pressing {len(machine["pressing"])}, smelting {len(machine["smelting"])}, skipped {len(SKIP)}')
    for s in SKIP: print('  SKIP', *s)


if __name__ == '__main__':
    main()
