"""Upload godwand-progression JARs (set VERSION) (all 10 targets) to CurseForge project 1888334, reusing God Wand's release.py helpers (token from its .env)."""
import hashlib, json, re, sys
from pathlib import Path
sys.path.insert(0, 'D:/fileluu/Tools/GodWand/repo/tools')
import release as R
PROJECT = '1888334'
VERSION = '1.0.1'
REL = Path(f'D:/fileluu/Tools/GodWand/releases/progression-{VERSION}')
_, token = R.settings()
text = (REL / 'CHANGELOG.md').read_text(encoding='utf-8')
body = re.split(r'(?m)^## ', text.split(f'## {VERSION}', 1)[1], maxsplit=1)[0].strip()
changes = R.changelog_html(body)
sums = dict(reversed(l.split(' *' if ' *' in l else '  ', 1)) for l in (REL / 'SHA256SUMS.txt').read_text().splitlines())
journal = REL / 'curseforge-uploads.json'; saved = json.loads(journal.read_text()) if journal.exists() else {}
TARGETS = [('forge', '1.20.1'), ('neoforge', '1.21.1'), ('neoforge', '1.21.11'), ('neoforge', '26.1.2'), ('neoforge', '26.3'),
           ('fabric', '1.20.1'), ('fabric', '1.21.1'), ('fabric', '1.21.11'), ('fabric', '26.1.2'), ('fabric', '26.3')]
LOADER = {'forge': 'Forge', 'neoforge': 'NeoForge', 'fabric': 'Fabric'}
for kind, mc in TARGETS:
    name, loader = f'godwand-progression-{kind}-{mc}-{VERSION}.jar', LOADER[kind]
    path = REL / name
    digest = hashlib.sha256(path.read_bytes()).hexdigest()
    assert sums[name] == digest, name
    key = f'{PROJECT}/{name}/{digest}'
    if key in saved: print('Already uploaded', name, saved[key]); continue
    meta = {'displayName': f'God Wand: Progression {VERSION} - {loader} {mc}', 'gameVersionNames': [mc, loader, 'Client', 'Server'],
            'releaseType': 'release', 'changelogType': 'html', 'changelog': changes,
            'relations': {'projects': [{'slug': 'god-wand', 'type': 'requiredDependency'}]
                          + ([{'slug': 'fabric-api', 'type': 'requiredDependency'}] if kind == 'fabric' else [])}}
    data, ctype = R.multipart(path, meta)
    res = R.request(f'/projects/{PROJECT}/upload-file', token, data, ctype)
    saved[key] = res['id']; journal.write_text(json.dumps(saved, indent=2) + '\n')
    print('Uploaded', name, res['id'])
