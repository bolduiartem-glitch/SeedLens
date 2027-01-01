from pathlib import Path
import subprocess as sp,sys,shutil,json,hashlib,zipfile,uuid
j,libs,zig=map(Path,sys.argv[1:4])
base=Path('build/ports/1.12.2')
out=base/uuid.uuid4().hex
src=out/'src'
src.mkdir(parents=True)
target=out/'classes'
shutil.copytree('resources',target)
shutil.copyfile('native/SeedForge-LICENSE',target/'seedlens/SeedForge-LICENSE')
conf=json.loads((target/'fabric.mod.json').read_text())
conf['depends']={'fabricloader':'>=0.16.0','minecraft':'1.12.2','java':'>=17'}
conf['entrypoints']={'client':['seedlens.SeedLens']}
conf['mixins']=['seedlens.legacy.json']
(target/'fabric.mod.json').write_text(json.dumps(conf,indent=2))
(target/'seedlens.legacy.json').write_text(json.dumps(dict(required=True,package='seedlens.mixins',compatibilityLevel='JAVA_17',client=['Ticks','Hud'],injectors={'defaultRequire':1})))
palette=target/'seedlens/palette.txt'
names={3:"Extreme Hills",8:"Hell",9:"The End",12:"Ice Plains",13:"Ice Mountains",14:"Mushroom Island",15:"Mushroom Island Shore",17:"Desert Hills",18:"Forest Hills",19:"Taiga Hills",20:"Extreme Hills Edge",22:"Jungle Hills",23:"Jungle Edge",28:"Birch Forest Hills",29:"Roofed Forest",31:"Cold Taiga Hills",32:"Mega Taiga",33:"Mega Taiga Hills",34:"Extreme Hills+",37:"Mesa",38:"Mesa Plateau F",39:"Mesa Plateau",130:"Desert M",131:"Extreme Hills M",133:"Taiga M",134:"Swampland M",149:"Jungle M",151:"Jungle Edge M",155:"Birch Forest M",156:"Birch Forest Hills M",157:"Roofed Forest M",158:"Cold Taiga M",160:"Mega Spruce Taiga",161:"Mega Spruce Taiga Hills",162:"Extreme Hills+ M",163:"Savanna M",164:"Savanna Plateau M",165:"Mesa Bryce",166:"Mesa Plateau F M",167:"Mesa Plateau M"}
colors={int(l.split()[0]):l.split(' ',2)[1:] for l in palette.read_text().splitlines() if int(l.split()[0])<40 or 129<=int(l.split()[0])<168}
for n,t in names.items():colors[n]=[colors.get(n,colors.get(n%128,['6c9464']))[0],t]
palette.write_text(''.join(f'{n} {c} {t}\n' for n,(c,t) in sorted(colors.items())))
for name in ['Atlas','Terrain','Theme']:
    text=Path('src',name+'.java').read_text(encoding='utf-8')
    text=text.replace('JsonParser.parseString(', 'new JsonParser().parse(').replace('Native.load(','(Engine)Native.loadLibrary(')
    text=text.replace('{{5,25,13,24,1,2,3,4,6,7,8,9,10,11,14,15,16,17,23},{18,19,12},{20,21}}','{{5,25,1,2,3,4,8,9,15,16},{18},{20,21}}')
    (src/(name+'.java')).write_text(text,encoding='utf-8')
libslist=[base/'intermediary.jar',*libs.rglob('lwjgl-2*.jar'),*libs.rglob('gson-2.8.0.jar'),*libs.rglob('jna-4*.jar'),*libs.rglob('fabric-loader-0.20.1.jar'),*libs.rglob('sponge-mixin-*.jar'),*libs.rglob('*.jar')]
args=out/'compile.args'
args.write_text('-encoding UTF-8 -proc:none --release 17 -cp "'+';'.join(f.as_posix() for f in libslist)+'"',encoding='utf-8')
sp.run([j/'javac.exe','@'+str(args),'-d',target,*src.glob('*.java'),*Path('legacy').glob('*.java')],check=True)
wrapper=out/'atlas.c'
wrapper.write_text(Path('native/atlas.c').read_text().replace('MC_1_21_11','MC_1_12_2'))
vendor=Path('build/seedforge/vendor/cubiomes')
sp.run([zig.resolve(),'cc','-shared','-O2','-fwrapv','-o',(target/'seedlens/atlas.dll').resolve(),wrapper.resolve(),'-I.','biomenoise.c','biomes.c','finders.c','generator.c','layers.c','noise.c','util.c','quadbase.c'],cwd=vendor,check=True)
jar=Path('dist/SeedLens-1.4.1+1.12.2.jar')
sp.run([j/'jar.exe','cf',jar,'-C',target,'.'],check=True)
tests=out/'checks'
tests.mkdir()
args=out/'checks.args'
args.write_text('-cp "'+';'.join(f.resolve().as_posix() for f in [tests,jar,*libslist])+'"',encoding='utf-8')
sp.run([j/'javac.exe','-proc:none','-encoding','UTF-8','--release','17','@'+str(args),'-d',tests,'tests/TerrainTest.java'],check=True)
sp.run([j/'java.exe','@'+str(args),'seedlens.TerrainTest'],check=True)
print(hashlib.sha256(jar.read_bytes()).hexdigest())

