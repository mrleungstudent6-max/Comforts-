#!/usr/bin/env python3
"""Makes Cozy Home 9-in-1: adds Ultimate Doors to the built jars of this branch.

  python3 tools/merge_doors.py [output folder]          (after "gradlew build")

The jars of Ultimate Doors are named in tools/doors.json. They are downloaded from a fixed commit of
https://github.com/mrleungstudent6-max/Door and checked against their SHA-256.
Only descriptions, tags and lists exist in both jars; these are combined. Any other duplicate file is an error.
Then everything gets an id that starts with "cozyhome:".
"""
import hashlib, io, json, os, re, sys, urllib.request, zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DOCS = ('CHANGELOG.md', 'README.md', 'THIRD-PARTY-NOTICES.md')
TOMLS = ('META-INF/mods.toml', 'META-INF/neoforge.mods.toml')
NAME = 'Cozy Home 9-in-1'
FILE = 'cozy-home-9in1'
ABOUT = 'Comforts, Decorative Blocks, Simply Light, Red Sandstone Upper and five door mods in one file. Unofficial, not made by the original authors.'
SUMMARY = 'Includes the blocks of the Decorative Blocks and Simply Light mods.'
SUMMARY_9 = ('Includes the blocks of the Decorative Blocks and Simply Light mods, the lift pillars of Red Sandstone Upper, and the doors of Ultimate Doors: '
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
    ours = re.sub(r'(modId\s*=\s*"(?:comforts|cozyhome)"\s*version\s*=\s*")[^"]*', lambda m: m[1] + version, ours)
    ours, names = re.subn(r'(displayName\s*=\s*)"Comforts"', lambda m: f'{m[1]}"Comforts (bundled with {NAME})"', ours)
    ours, texts = re.subn(r"(description\s*=\s*'''\n?)(?=Adds sleeping bags)", lambda m: m[1], ours)
    if SUMMARY not in ours or names != 1 or texts != 1:
        raise SystemExit('The name or description of Comforts was not found')
    ours = ours.replace(SUMMARY, SUMMARY_9).replace('(bundled with Comforts)', f'(bundled with {NAME})')
    ours = ours.replace('displayName = "Cozy Home"', f'displayName = "{NAME}"').replace('The mod which the others are bundled with.', ABOUT)
    if NAME + '"' not in ours or ABOUT not in ours:
        raise SystemExit('Cozy Home was not found')
    if '[[mixins]]' in ours:
        ours = ours.replace('[[mixins]]', '[[mixins]]\n    config = "cozyhome.mixins.json"\n[[mixins]]', 1)
    doors = doors[re.search(r'^\[\[', doors, re.M).start():]
    doors = doors.replace('displayName = "Ultimate Doors"', f'displayName = "Ultimate Doors (bundled with {NAME})"')
    return ours.rstrip() + '\n\n' + doors


def merge_fabric(ours, doors, version):
    a, b = json.loads(ours), json.loads(doors)
    a['version'] = version
    a['name'] = NAME
    a['provides'] = [a['id']] + a['provides'] + [b['id']] + b['provides']
    a['id'] = ID
    a['icon'] = 'cozyhome_icon.png'
    if SUMMARY not in a['description']:
        raise SystemExit('The description of Comforts was not found')
    a['description'] = ABOUT + '\n' + a['description'].replace(SUMMARY, SUMMARY_9)
    a['authors'] += [f'{x} (Ultimate Doors)' for x in b['authors'] + b.get('contributors', [])]
    for key, value in b['entrypoints'].items():
        a['entrypoints'].setdefault(key, []).extend(value)
    a['mixins'] = ['cozyhome.mixins.json'] + a['mixins'] + b['mixins']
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
        a['MixinConfigs'] = ','.join(['cozyhome.mixins.json'] + configs)
    out = ''
    for key, value in a.items():
        line = f'{key}: {value}'
        out += line[:70] + '\r\n'
        for i in range(70, len(line), 69):
            out += ' ' + line[i:i + 69] + '\r\n'
    return out + '\r\n'


# ---- one id for everything: cozyhome:... ----
# The same rules as in cozyhome/CozyIds.java, which rewrites the ids while the game runs. Here the files are moved.

ID = 'cozyhome'


def java_set(source, name):
    return set(re.findall(r'"([^"]*)"', re.search(r'\b%s = Set\.of\((.*?)\);' % name, source, re.S)[1]))


RULES = open(os.path.join(ROOT, 'common', 'src', 'main', 'java', 'cozyhome', 'CozyIds.java'), encoding='utf-8').read()
OLD_IDS, KEEP, FOLDERS = (java_set(RULES, name) for name in ('OLD', 'KEEP', 'FOLDERS'))
# code of the doors that compares the namespace of a block with the id of a mod
NAMESPACE_USERS = ('ultimatedoors/client/RenderLayers.class', 'ultimatedoors/client/InPlaceDoorAnimator.class', 'ultimatedoors/UltimateDoors.class',
                   'ultimatedoors/fabric/mixin/SectionCompilerMixin.class')


def rename(namespace, name):
    base = name.split('.')[0]
    if namespace == 'extradoors' and base.endswith('_glass_door'):
        return 'extra_' + name
    if namespace == 'malisisdoors' and base == 'jail_door':
        return 'malisis_' + name
    return name


class ClassFile:
    """Just enough of a class file to change method calls of the same length."""
    LENGTHS = {**dict.fromkeys([16, 18, *range(21, 26), *range(54, 59), 169, 188], 2),
               **dict.fromkeys([17, 19, 20, 132, *range(153, 169), *range(178, 185), 187, 189, 192, 193, 198, 199], 3),
               **dict.fromkeys([197], 4), **dict.fromkeys([185, 186, 200, 201], 5)}

    def __init__(self, data):
        self.data, self.pool, at, i = bytearray(data), {}, 10, 1
        self.count = self.u2(8)
        while i < self.count:
            tag = data[at]
            size = 3 + self.u2(at + 1) if tag == 1 else {3: 5, 4: 5, 5: 9, 6: 9, 7: 3, 8: 3, 9: 5, 10: 5, 11: 5, 12: 5, 15: 4, 16: 3, 17: 5, 18: 5, 19: 3, 20: 3}[tag]
            self.pool[i] = (tag, bytes(data[at + 1:at + size]))
            i += 2 if tag in (5, 6) else 1
            at += size
        self.end = at  # of the constants

    def u2(self, at):
        return int.from_bytes(self.data[at:at + 2], 'big')

    def u4(self, at):
        return int.from_bytes(self.data[at:at + 4], 'big')

    def text(self, i):
        return self.pool[i][1][2:].decode('utf-8', 'surrogatepass')

    def method(self, i):
        """(class, name, descriptor) of a method constant"""
        owner, sign = (int.from_bytes(self.pool[i][1][k:k + 2], 'big') for k in (0, 2))
        name, desc = (int.from_bytes(self.pool[sign][1][k:k + 2], 'big') for k in (0, 2))
        return self.text(int.from_bytes(self.pool[owner][1], 'big')), self.text(name), self.text(desc)

    def calls(self):
        """The position of every invokevirtual, by method name"""
        at = self.end + 6
        at += 2 + 2 * self.u2(at)
        for kind in 'fields', 'methods':
            total, at = self.u2(at), at + 2
            for _ in range(total):
                name, attributes, at = self.text(self.u2(at + 2)), self.u2(at + 6), at + 8
                for _ in range(attributes):
                    if kind == 'methods' and self.text(self.u2(at)) == 'Code':
                        yield from ((name, p) for p in self.code(at + 14, self.u4(at + 10)))
                    at += 6 + self.u4(at + 2)

    def code(self, start, length):
        at = start
        while at < start + length:
            op = self.data[at]
            if op == 182:
                yield at
            if op in (170, 171):  # the switches are padded
                p = at + 1 + (3 - (at - start)) % 4
                at = p + 12 + 4 * (self.u4(p + 8) - self.u4(p + 4) + 1) if op == 170 else p + 8 + 8 * self.u4(p + 4)
            elif op == 196:
                at += 6 if self.data[at + 1] == 132 else 4
            else:
                at += self.LENGTHS.get(op, 1)

    def redirect(self, old, new):
        """Calls the static method new(object) in place of object.old(); returns how often"""
        places = [p for _, p in self.calls() if self.method(self.u2(p + 1)) == old]
        n, b2 = self.count, lambda x: x.to_bytes(2, 'big')
        utf = lambda t: b'\x01' + b2(len(t.encode())) + t.encode()
        extra = utf(new[0]) + b'\x07' + b2(n) + utf(new[1]) + utf(new[2]) + b'\x0c' + b2(n + 2) + b2(n + 3) + b'\x0a' + b2(n + 1) + b2(n + 4)
        for p in places:
            self.data[p:p + 3] = b'\xb8' + b2(n + 5)
        self.data[self.end:self.end] = extra
        self.data[8:10] = b2(n + 6)
        return len(places)


def unify(files):
    out, lang, sounds, origins = {}, {}, {}, {}
    for name, data in files.items():
        target = name
        part = re.fullmatch(r'(assets|data)/([^/]+)/(?:(.+)/)?([^/]+)', name)
        if part and part[2] in OLD_IDS:
            side, mod, folder, file = part.groups()
            if folder in FOLDERS and file.split('.')[0] not in KEEP:
                target = f'{side}/{ID}/{folder}/{rename(mod, file)}'
                path = rename(mod, file).split('.')[0]
                if origins.setdefault(path, mod) != mod and folder not in ('sounds', 'models'):
                    raise SystemExit(f'{path} is in {mod} and {origins[path]}')
            elif folder == 'lang':  # the old keys stay too, for texts in the code
                for key, value in json.loads(data.decode('utf-8-sig')).items():
                    k = re.fullmatch(r'(block|item|entity|fluid|fluid_type|gamerule|tag\.item|tag\.block|tag\.fluid)\.%s\.([^.]+)(\..*)?' % mod, key)
                    if k and lang.setdefault(file, {}).setdefault(f'{k[1]}.{ID}.{rename(mod, k[2])}{k[3] or ""}', value) != value:
                        raise SystemExit(f'Two texts: {file} {key}')
            elif folder is None and file == 'sounds.json':
                for key, value in json.loads(data.decode('utf-8-sig')).items():
                    if rename(mod, key) in sounds:
                        raise SystemExit('Two sounds: ' + key)
                    sounds[rename(mod, key)] = value
                continue
        if target in out:
            raise SystemExit(f'{name}: {target} is there already')
        out[target] = data
    for file, texts in lang.items():
        out[f'assets/{ID}/lang/{file}'] = json.dumps(texts, indent=1, ensure_ascii=False)
    out[f'assets/{ID}/sounds.json'] = json.dumps(sounds, indent=1)
    out[f'META-INF/{ID}-origins.txt'] = ''.join(f'{mod} {path}\n' for path, mod in sorted(origins.items()))
    helper = ClassFile(out['cozyhome/CozyNamespaces.class'])
    old = next(helper.method(helper.u2(p + 1)) for name, p in helper.calls() if name == 'of')  # getNamespace, as it is called in this jar
    for name in NAMESPACE_USERS:
        if name in out:
            file = ClassFile(out[name])
            if not file.redirect(old, ('cozyhome/CozyNamespaces', 'of', f'(L{old[0]};)Ljava/lang/String;')):
                raise SystemExit(f'{name} does not call {old}')
            out[name] = bytes(file.data)
    return out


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
    out = unify(out)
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
