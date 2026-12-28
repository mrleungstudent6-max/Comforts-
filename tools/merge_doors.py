#!/usr/bin/env python3
"""Makes Cozy Home 8-in-1: adds Ultimate Doors to the built jars of this branch.

  python3 tools/merge_doors.py [output folder]          (after "gradlew build")

The jars of Ultimate Doors are named in tools/doors.json. They are downloaded from a fixed commit of
https://github.com/mrleungstudent6-max/Door and checked against their SHA-256.
Only descriptions, tags and lists exist in both jars; these are combined. Any other duplicate file is an error.
"""
import hashlib, io, json, os, re, sys, urllib.request, zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DOCS = ('CHANGELOG.md', 'README.md', 'THIRD-PARTY-NOTICES.md')
TOMLS = ('META-INF/mods.toml', 'META-INF/neoforge.mods.toml')
NAME = 'Cozy Home 8-in-1'  # only what people see; the mod id stays comforts, so worlds and add-ons keep working
FILE = 'cozy-home-8in1'
ABOUT = 'Comforts, Decorative Blocks, Simply Light and five door mods in one file. Unofficial, not made by the original authors.'
SUMMARY = 'Includes the blocks of the Decorative Blocks and Simply Light mods.'
SUMMARY_8 = ('Includes the blocks of the Decorative Blocks and Simply Light mods, and the doors of Ultimate Doors: '
             "Macaw's Doors, Malisis Doors, Dramatic Doors, Extra Doors and Door Knocking.")


def doors_jar(entry):
    cache = os.path.join(ROOT, 'build', 'doors', entry['file'])
    data = open(cache, 'rb').read() if os.path.exists(cache) else None
    if data is None or hashlib.sha256(data).hexdigest() != entry['sha256']:
        url = f"https://raw.githubusercontent.com/mrleungstudent6-max/Door/{CONFIG['commit']}/release/{entry['file']}"
        data = urllib.request.urlopen(url).read()
        if hashlib.sha256(data).hexdigest() != entry['sha256']:
            raise SystemExit('Wrong SHA-256: ' + url)
        os.makedirs(os.path.dirname(cache), exist_ok=True)
        open(cache, 'wb').write(data)
    return zipfile.ZipFile(io.BytesIO(data))


def text(data):
    return data.decode('utf-8').replace('\r\n', '\n')


def merge_tag(ours, doors):
    a, b = json.loads(ours), json.loads(doors)
    if any(str(x.get('replace', False)).lower() != 'false' for x in (a, b)):  # one file of 1.20.1 has the text "false"
        raise SystemExit('A tag is replaced')
    a['replace'] = False
    a['values'] += [v for v in b['values'] if v not in a['values']]
    return json.dumps(a, indent=2)


def merge_jarjar(ours, doors):
    a, b = json.loads(ours), json.loads(doors)
    a['jars'] += b['jars']
    return json.dumps(a, indent=2)


def merge_toml(ours, doors, version):
    """The doors keep their own mods and dependencies; the lines before the first table are ours."""
    ours, doors = text(ours), text(doors)
    ours = re.sub(r'(modId\s*=\s*"comforts"\s*version\s*=\s*")[^"]*', lambda m: m[1] + version, ours, count=1)
    ours, names = re.subn(r'(displayName\s*=\s*)"Comforts"', lambda m: f'{m[1]}"{NAME}"', ours)
    ours, texts = re.subn(r"(description\s*=\s*'''\n?)(?=Adds sleeping bags)", lambda m: f'{m[1]}{ABOUT}\n', ours)
    if SUMMARY not in ours or names != 1 or texts != 1:
        raise SystemExit('The name or description of Comforts was not found')
    ours = ours.replace(SUMMARY, SUMMARY_8).replace('(bundled with Comforts)', f'(bundled with {NAME})')
    doors = doors[re.search(r'^\[\[', doors, re.M).start():]
    doors = doors.replace('displayName = "Ultimate Doors"', f'displayName = "Ultimate Doors (bundled with {NAME})"')
    return ours.rstrip() + '\n\n' + doors


def merge_fabric(ours, doors, version):
    a, b = json.loads(ours), json.loads(doors)
    a['version'] = version
    a['name'] = NAME
    a['provides'] += [b['id']] + b['provides']
    if SUMMARY not in a['description']:
        raise SystemExit('The description of Comforts was not found')
    a['description'] = ABOUT + '\n' + a['description'].replace(SUMMARY, SUMMARY_8)
    a['authors'] += [f'{x} (Ultimate Doors)' for x in b['authors'] + b.get('contributors', [])]
    for key, value in b['entrypoints'].items():
        a['entrypoints'].setdefault(key, []).extend(value)
    a['mixins'] += b['mixins']
    a.setdefault('jars', []).extend(b.get('jars', []))
    if 'accessWidener' in a and 'accessWidener' in b:
        raise SystemExit('Two access wideners')
    if 'accessWidener' in b:
        a['accessWidener'] = b['accessWidener']
    a['depends'] = {**a['depends'], **b['depends'], **CONFIG.get('fabric_depends', {})}  # the doors need newer versions
    unknown = set(b) - {'schemaVersion', 'id', 'version', 'provides', 'name', 'description', 'authors', 'contributors', 'license', 'icon',
                        'environment', 'entrypoints', 'mixins', 'accessWidener', 'depends', 'jars', 'contact'}
    if unknown:
        raise SystemExit(f'Not merged: {unknown}')
    return json.dumps(a, indent=2, ensure_ascii=False)


def manifest(data):
    lines = re.sub(r'\n ', '', text(data)).split('\n\n')[0].strip().split('\n')
    return dict(line.split(': ', 1) for line in lines)


def merge_manifest(ours, doors, version):
    a, b = manifest(ours), manifest(doors)
    a['Specification-Title'] = NAME
    for key in ('Specification-Version', 'Implementation-Version'):
        a[key] = version
    configs = [m['MixinConfigs'] for m in (a, b) if 'MixinConfigs' in m]
    if configs:
        a['MixinConfigs'] = ','.join(configs)
    out = ''
    for key, value in a.items():
        line = f'{key}: {value}'
        out += line[:70] + '\r\n'
        for i in range(70, len(line), 69):
            out += ' ' + line[i:i + 69] + '\r\n'
    return out + '\r\n'


def merge(loader, version, source, target):
    a, b = zipfile.ZipFile(source), doors_jar(CONFIG['jars'][loader])
    ours = {n: a.read(n) for n in a.namelist() if not n.endswith('/')}
    doors = {n: b.read(n) for n in b.namelist() if not n.endswith('/')}
    if any(n.startswith('com/mcwdoors/') for n in ours):
        raise SystemExit(source + ' already has the doors')
    out = dict(ours)
    for name, data in doors.items():
        if name not in ours:
            out[name] = data
        elif name == 'META-INF/MANIFEST.MF':
            out[name] = merge_manifest(ours[name], data, version)
        elif name in TOMLS:
            out[name] = merge_toml(ours[name], data, version)
        elif name == 'fabric.mod.json':
            out[name] = merge_fabric(ours[name], data, version)
        elif name == 'META-INF/jarjar/metadata.json':
            out[name] = merge_jarjar(ours[name], data)
        elif name == 'META-INF/accesstransformer.cfg':
            out[name] = text(ours[name]).rstrip() + '\n' + text(data)
        elif re.fullmatch(r'data/[^/]+/tags/.*\.json', name):
            out[name] = merge_tag(ours[name], data)
        elif name == 'pack.mcmeta':
            pass
        else:
            raise SystemExit(f'{name} is in both jars')
    for name in DOCS:
        if name in out:
            out[name] = open(os.path.join(ROOT, name), 'rb').read()
    order = ['META-INF/MANIFEST.MF'] + sorted(n for n in out if n != 'META-INF/MANIFEST.MF')
    os.makedirs(os.path.dirname(target), exist_ok=True)
    with zipfile.ZipFile(target, 'w', zipfile.ZIP_DEFLATED, compresslevel=9) as z:
        for name in order:
            info = zipfile.ZipInfo(name, (2026, 1, 1, 0, 0, 0))
            info.external_attr = 0o644 << 16
            # nested jars are read in place by some loaders
            info.compress_type = zipfile.ZIP_STORED if name.endswith('.jar') else zipfile.ZIP_DEFLATED
            z.writestr(info, out[name])
    print(f'{target}  {os.path.getsize(target) / 1e6:.1f} MB')


CONFIG = json.load(open(os.path.join(ROOT, 'tools', 'doors.json')))
if __name__ == '__main__':
    version = re.search(r'^version=(.+)$', open(os.path.join(ROOT, 'gradle.properties')).read(), re.M)[1].strip()
    output = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, 'build', 'merged')
    for loader in CONFIG['jars']:
        # COMFORTS_JARS: where the jars without the doors are, if not in the build folders
        source = os.environ.get('COMFORTS_JARS', '').replace('{loader}', loader) \
            or os.path.join(ROOT, loader, 'build', 'libs', f'comforts-{loader}-{version}.jar')
        merge(loader, version, source, os.path.join(output, f'{FILE}-{loader}-{version}.jar'))
