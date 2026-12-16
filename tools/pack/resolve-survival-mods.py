"""Resolve exact Fabric artifacts for the pack version; download only to the disposable staging directory."""
MC='26.3';LOADER='0.20.1'
import hashlib,json,shutil,urllib.request,urllib.parse,zipfile,time
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2];DEST=ROOT/'runs/survival-pack/game/mods';DEST.mkdir(parents=True,exist_ok=True)
HEAD={'User-Agent':'MC-Codex-SurvivalPlaytest/0.1 (local modpack authoring)'}
lock=[];seen=set()
cache=ROOT/'runs/survival-pack/download-metadata';cache.mkdir(exist_ok=True)
def get(url):
 cached=cache/(hashlib.sha256(url.encode()).hexdigest()+'.json')
 if ('api.github.com/' in url or 'api.modrinth.com/' in url) and cached.exists():return cached.read_bytes()
 for attempt in range(3):
  try:
   with urllib.request.urlopen(urllib.request.Request(url,headers=HEAD),timeout=45) as r:data=r.read()
   if 'api.github.com/' in url or 'api.modrinth.com/' in url:cached.write_bytes(data)
   return data
  except OSError:
   if attempt==2:raise
   time.sleep(1)
def api(path):return json.loads(get('https://api.modrinth.com/v2/'+path))
def fetch(url,filename,hashes,source,version):
 p=DEST/filename
 algorithm='sha512' if 'sha512' in hashes else 'sha256'
 expected=hashes.get(algorithm)
 if not p.exists() or (expected and hashlib.new(algorithm,p.read_bytes()).hexdigest()!=expected):
  data=get(url)
  if expected:assert hashlib.new(algorithm,data).hexdigest()==expected,filename
  p.write_bytes(data)
 with zipfile.ZipFile(p) as z:
  meta=json.loads(z.read('fabric.mod.json')) if 'fabric.mod.json' in z.namelist() else None
 if meta:
  requirement=meta.get('depends',{}).get('minecraft','*')
  print(meta['id'],meta['version'],'minecraft',requirement,flush=True)
 lock.append({'file':filename,'sha512':hashlib.sha512(p.read_bytes()).hexdigest(),'source':source,'url':url,'version':version,'metadata':meta})
def resolve(project=None,version_id=None):
 if version_id:v=api('version/'+version_id)
 else:
  versions=api('project/'+project+'/version?'+urllib.parse.urlencode({'loaders':json.dumps(['fabric']),'game_versions':json.dumps([MC])}))
  if not versions:raise RuntimeError('No Fabric '+MC+' artifact for '+project)
  versions.sort(key=lambda v:(v['version_type']=='release',v['date_published']),reverse=True);v=versions[0]
 if v['project_id'] in seen:return
 assert MC in v['game_versions'] and 'fabric' in v['loaders'],v['name']
 seen.add(v['project_id'])
 f=next((f for f in v['files'] if f.get('primary')),v['files'][0]);fetch(f['url'],f['filename'],f['hashes'],'modrinth:'+v['project_id'],v['version_number'])
 for d in v['dependencies']:
  if d['dependency_type']=='required':resolve(d.get('project_id'),d.get('version_id'))
# Released suite mods come from Modrinth, like any other player would get them.
for project in ['endrem','farmers-delight-refabricated','dungeons-and-taverns','travelersbackpack','jei','jade','sodium','lithium','ferrite-core','modmenu','appleskin','cloth-config','spelunker-update','fishingfrenzy','sagittary']:
 resolve(project)
resolve('architectury-api')
# Existing local distribution artifacts; never select raw/source/dev or another game version.
# Unreleased suite mods: local distribution builds for this exact version.
for mod,pattern in [('codex',f'build/libs/{MC}-fabric/codex-fabric-{MC}-0.1.0.jar'),('combo',f'../combo/build/libs/{MC}-fabric/combo-fabric-{MC}-0.1.2.jar')]:
 p=(ROOT/pattern).resolve();assert p.is_file(),p
 with zipfile.ZipFile(p) as z:meta=json.loads(z.read('fabric.mod.json'));assert meta['id']==mod
 shutil.copy2(p,DEST/p.name);lock.append({'file':p.name,'sha512':hashlib.sha512(p.read_bytes()).hexdigest(),'source':'local:'+mod,'version':meta['version'],'metadata':meta})
(ROOT/'modpacks/codex-survival/mods.lock.json').write_text(json.dumps({'minecraft':MC,'loader':'fabric','loader_version':LOADER,'mods':lock},indent=2)+'\n')
print('LOCKED',len(lock),'artifacts',flush=True)
