from pathlib import Path
import subprocess as sp,sys,os,json,shutil,hashlib,zipfile,concurrent.futures
def modern(s):
    import re
    def sub(a,b):
        nonlocal s
        s=s.replace(a,b)
    sub('import net.minecraft.*;','''import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.*;
import com.mojang.blaze3d.systems.RenderSystem;''')
    sub('import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;', 'import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;')
    s=s[:s.index('  class_1043 tex;')]+'''  TextureResources tex;
  int w,h;
  long time;
  String state="";
  Surface(String name){id=Identifier.fromNamespaceAndPath("seedlens",name);}
  void put(BufferedImage image){
   int iw=image.getWidth(),ih=image.getHeight();
   try(NativeImage nativeImage=new NativeImage(iw,ih,false)){
    int[] data=((java.awt.image.DataBufferInt)image.getRaster().getDataBuffer()).getData();
    for(int y=0;y<ih;y++)for(int x=0;x<iw;x++)nativeImage.setPixel(x,y,data[y*iw+x]);
    if(tex==null||w!=iw||h!=ih){
     if(tex!=null)mc().getTextureManager().release(id);
     w=iw;h=ih;
     tex=TextureResources.from2dImage(()->"SeedLens",nativeImage);
     mc().getTextureManager().registerProvider(id,new ExternalTextureProvider(tex));
    }else{
     var encoder=RenderSystem.getDevice().createCommandEncoder();
     nativeImage.writeToGpuTexture(encoder,tex.texture());
     encoder.submit();
    }
   }
  }
  void show(GuiGraphicsExtractor g,int x,int y,int alpha){
   if(tex!=null)g.blit(GuiPipeline.TEXTURED,id,x,y,0f,0f,w,h,w,h,(alpha<<24)|0xffffff);
  }
 }
'''+s[s.index(' public void onInitializeClient()'):]
    sub('HudRenderCallback.EVENT.register((g,t)->{','HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("seedlens","map"),g->{')
    sub('||mc().field_1690.field_1842','')
    sub('t.method_60637(false)','g.partialTicks()')
    sub('client.method_22683(),','')
    sub('public void method_25420(class_332 g,int mx,int my,float delta){}','public void extractBackground(GuiGraphicsExtractor g){}')
    sub('public void method_25394(class_332 g,int mx,int my,float dt){','@Override public void extractRenderState(GuiGraphicsExtractor g){int mx=g.mouseX(),my=g.mouseY();float dt=g.partialTicks();')
    sub('method_25394(g,mx,my,dt)','extractRenderState(g)')
    sub('client.field_1724.method_7353(', 'client.gui.hud.setOverlayMessage(')
    sub('field_1755','gui.screen()')
    sub('method_1507','gui.setScreen')
    sub('String status="X "','String status="26.3 prediction · X "')
    table="""class_310 Minecraft
class_332 GuiGraphicsExtractor
class_11909 MouseButtonEvent
class_11908 KeyEvent
class_11905 CharacterEvent
class_2561 Component
class_342 EditBox
class_2960 Identifier
class_3675 InputConstants
class_4185 net.minecraft.client.gui.components.Button
class_437 Screen
comp_4793 codepoint
comp_4795 key
comp_4798 x
comp_4799 y
field_1687 level
field_1724 player
field_1772 font
field_1774 keyboardHandler
field_22789 width
field_22790 height
method_12832 getPath
method_1460 getClipboard
method_1551 getInstance
method_1562 getConnection
method_1569 isWindowActive
method_15987 isKeyDown
method_1727 width
method_1852 setValue
method_1880 setMaxLength
method_1882 getValue
method_1884 setHighlightPos
method_23317 getX
method_23318 getY
method_23321 getZ
method_25294 fill
method_25303 text
method_25365 setFocused
method_25400 charTyped
method_25401 mouseScrolled
method_25402 mouseClicked
method_25403 mouseDragged
method_25404 keyPressed
method_25406 mouseReleased
method_25419 onClose
method_25421 isPauseScreen
method_27983 dimension
method_29177 identifier
method_36454 getYRot
method_37063 addRenderableWidget
method_37067 clearWidgets
method_43470 literal
method_46430 builder
method_46431 build
method_46434 bounds
method_51433 text
method_51443 guiWidth
method_5705 getViewYRot
method_74245 button"""
    for line in table.splitlines():
        a,b=line.split()
        s=re.sub(r'\b'+a+r'\b',b,s)
    return s

def modern_survey(s):
    s=s.replace("import net.minecraft.*;",'''import net.minecraft.client.*;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.material.MapColor;''')
    for a,b in [('class_638','ClientLevel'),('class_310','Minecraft'),('field_1687','level'),('field_1724','player'),('method_12004','getPos'),('field_9180','x()'),('field_9181','z()'),('method_2935','getChunkSource'),('method_2857','getChunk'),('class_2806.field_12803','ChunkStatus.FULL'),('class_2818','LevelChunk'),('class_2338.class_2339','BlockPos.MutableBlockPos'),('method_31607','getMinY'),('method_12005','getHeight'),('class_2902.class_2903.field_13202','Heightmap.Types.WORLD_SURFACE'),('method_10103','set'),('method_8320','getBlockState'),('method_26215','isAir'),('method_26205','getMapColor'),('class_3620.field_16008','MapColor.NONE'),('field_16011','col'),('method_26204','getBlock'),('class_2397','LeavesBlock'),('class_3620.field_16019','MapColor.WATER'),('class_3620.field_15999','MapColor.GRASS')]:
        s=s.replace(a,b)
    return s

def adapt(s,v):
    if v=="26.4.1":return modern(s)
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
    n=tuple(map(int,(v+'.0').split('.')[:3]))
    if n>=(1,21,6):return s
    if n>=(1,21,2):
        sub('class_10799.field_56883','class_1921::method_62277')
        if n<(1,21,5):sub('new class_1043("SeedLens",w,h,false)','new class_1043(w,h,false)')
        return s
    if n<(1,21,0):
        sub('t.method_60637(false)','t')
    if n<(1,21,0):
        sub('class_2960.method_60655(', 'new class_2960(')
    if n<(1,20,2):
        sub('class_2960.method_60655(', 'new class_2960(')
        sub('t.method_60637(false)','t')
        sub('method_25401(double mx,double my,double dx,double dy)','method_25401(double mx,double my,double dy)')
    if n<(1,20,2):sub('method_25420(class_332 g,int mx,int my,float delta)','method_25420(class_332 g)')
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
    n=tuple(map(int,(v+'.0').split('.')[:3]))
    if n[0:2]==(1,21) and n[2]<=10:
        mc_version='MC_1_21_'+str({0:1,2:3}.get(n[2],n[2]))
    elif n[0:2]==(1,20):
        mc_version='MC_1_20_6'
    elif v=='1.19.4':
        mc_version='MC_1_19_4'
    elif v=='26.4.1':mc_version='MC_26_3'
    else: raise ValueError('Unsupported target '+v)
    release='17' if n<(1,20,5) else ('25' if n[0]==26 else '21')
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
        if f.name=='Survey.java' and v=='26.4.1':s=modern_survey(s)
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

