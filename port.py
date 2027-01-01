from pathlib import Path
import subprocess as sp,sys,os,json,shutil,hashlib,zipfile,concurrent.futures
def adapt(s,v):
    if v in ['1.21.9','1.21.10']:return s
    def sub(a,b):
        nonlocal s
        s=s.replace(a,b)
    sub('class_11909 click,boolean twice','double mx,double my,int button')
    sub('class_11909 click','double mx,double my,int button')
    sub('moving=false;double mx=click.comp_4798(),my=click.comp_4799();','moving=false;')
    sub('click.comp_4798()','mx');sub('click.comp_4799()','my')
    sub('click.method_74245()','button');sub('||twice','')
    sub('(click,twice)','(mx,my,button)');sub('(click,dx,dy)','(mx,my,button,dx,dy)')
    sub('class_11905 ch','char ch,int mods');sub('ch.comp_4793()','ch');sub('focus.method_25400(ch)','focus.method_25400(ch,mods)')
    sub('class_11908 key','int key,int scan,int mods');sub('key.comp_4795()','key');sub('focus.method_25404(key)','focus.method_25404(key,scan,mods)')
    sub('client.method_22683(),','client.method_22683().method_4490(),')
    if v=='1.20.1':
        sub('class_2960.method_60655(', 'new class_2960(')
        sub('t.method_60637(false)','t')
        sub('method_25401(double mx,double my,double dx,double dy)','method_25401(double mx,double my,double dy)')
        sub('method_25420(class_332 g,int mx,int my,float delta)','method_25420(class_332 g)')
    sub('new class_1043("SeedLens",w,h,false)','new class_1043(w,h,false)')
    sub('pixels.method_61941(x,y,data[y*w+x]);','{int c=data[y*w+x];pixels.method_4305(x,y,(c&0xff00ff00)|((c&255)<<16)|((c>>16)&255));}')
    sub('if(tex!=null)g.method_25291(class_10799.field_56883,id,x,y,0f,0f,w,h,w,h,(alpha<<24)|0xffffff);','''if(tex!=null){
    com.mojang.blaze3d.systems.RenderSystem.enableBlend();
    com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
    g.method_51422(1,1,1,alpha/255f);
    g.method_25290(id,x,y,0f,0f,w,h,w,h);
    g.method_51422(1,1,1,1);
    com.mojang.blaze3d.systems.RenderSystem.disableBlend();
   }''')
    return s
def build(v):
    bindir,client,api,libs,api_jar,zig=map(Path,sys.argv[2:8])
    mc_version={'1.20.1':'MC_1_20_6','1.21.1':'MC_1_21_1','1.21.9':'MC_1_21_9','1.21.10':'MC_1_21_10'}[v]
    release='17' if v=='1.20.1' else '21'
    p=Path('build/ports')/v
    cp=[client,*api.glob('fabric*.jar'),*sorted(libs.rglob('*.jar'),key=lambda f:(f.name not in ['gson-2.13.2.jar','jna-5.17.0.jar','fabric-loader-0.20.1.jar','guava-33.5.0-jre.jar','brigadier-1.3.10.jar','datafixerupper-9.0.19.jar'], -f.stat().st_mtime)),api_jar]
    target=p/'out'
    if target.exists(): raise RuntimeError('Use a clean output directory: '+str(target))
    shutil.copytree("resources",target)
    src=p/'java'
    src.mkdir(exist_ok=True,parents=True)
    for f in Path("src").glob("*.java"):
        s=f.read_text(encoding="utf-8")
        if f.name=='SeedLens.java': s=adapt(s,v)
        (src/f.name).write_text(s,encoding="utf-8")
    args=p/'javac.args'
    args.write_text('-encoding UTF-8 -proc:none --release '+release+' -cp "'+';'.join(f.as_posix() for f in cp)+'"',encoding='utf-8')
    sp.run([bindir/'javac.exe','@'+str(args),'-d',target,*src.glob('*.java')],check=True)
    meta=target/'fabric.mod.json'
    conf=json.loads(meta.read_text())
    conf['depends'].update(minecraft=v,java='>='+release)
    meta.write_text(json.dumps(conf,indent=2))
    shutil.copyfile('native/SeedForge-LICENSE',target/'seedlens/SeedForge-LICENSE')
    wrapper=p/'atlas.c'
    wrapper.write_text(Path('native/atlas.c').read_text().replace('MC_1_21_11',mc_version))
    vendor=Path('build/seedforge/vendor/cubiomes')
    sp.run([zig.resolve(),'cc','-shared','-O2','-fwrapv','-o',(target/'seedlens/atlas.dll').resolve(),wrapper.resolve(),'-I.','biomenoise.c','biomes.c','finders.c','generator.c','layers.c','noise.c','util.c','quadbase.c'],cwd=vendor,check=True)
    jar=Path('dist')/('SeedLens-1.4.1+'+v+'.jar')
    sp.run([bindir/'jar.exe','cf',jar,'-C',target,'.'],check=True)
    with zipfile.ZipFile(jar) as z:
        assert not z.testzip() and sum(n.endswith('.png') for n in z.namelist())==25
    tests=p/'checks'
    tests.mkdir(exist_ok=True)
    testargs=p/'tests.args'
    testargs.write_text('-cp "'+';'.join(f.resolve().as_posix() for f in [tests,jar,*cp])+'"',encoding='utf-8')
    sp.run([bindir/'javac.exe','-proc:none','-encoding','UTF-8','--release',release,'@'+str(testargs),'-d',tests,'tests/TerrainTest.java','tests/LinkTest.java'],check=True)
    for t in ('TerrainTest','LinkTest'):
        sp.run([bindir/'java.exe','@'+str(testargs),'seedlens.'+t],check=True)
    print(v,hashlib.sha256(jar.read_bytes()).hexdigest(),flush=True)
if __name__=='__main__':build(sys.argv[1])


