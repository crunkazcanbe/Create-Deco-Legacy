"""Copy the createdeco: block/item ids of the play-test world into showcase level.dat files (same numbers, no clashes).
usage: fixreg.py SRC_level.dat TARGET_level.dat...  (each target backed up as level.dat.bak-1202-deco)"""
import nbtlib, os, sys, shutil
from nbtlib import Compound, String, Int

src = nbtlib.load(sys.argv[1])['FML']['Registries']
ok = True
for tgt in sys.argv[2:]:
    f = nbtlib.load(tgt)
    r = f['FML']['Registries']
    plan = {}; ok = True
    for key in ('minecraft:blocks', 'minecraft:items'):
        have = {str(e['K']): int(e['V']) for e in r[key]['ids']}
        byid = {v: k for k, v in have.items()}
        add, clash = [], []
        for e in src[key]['ids']:
            n, v = str(e['K']), int(e['V'])
            if not n.startswith('createdeco:'): continue
            if n in have:
                if have[n] != v: clash.append(f'{n} has {have[n]} wants {v}')
                continue
            if v in byid: clash.append(f'{n}={v} taken by {byid[v]}'); continue
            add.append((n, v))
        plan[key] = add
        print(os.path.basename(os.path.dirname(tgt)), key, 'add', len(add), 'clashes', len(clash), clash[:5])
        if clash: ok = False
    if not ok:
        print('NOT written (clashes)'); continue
    shutil.copy(tgt, tgt + '.bak-1202-deco')
    for key, add in plan.items():
        for n, v in add: r[key]['ids'].append(Compound({'K': String(n), 'V': Int(v)}))
    f.save()
    print('written', tgt)
