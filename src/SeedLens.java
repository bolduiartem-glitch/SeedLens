package seedlens;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.*;
import java.awt.image.BufferedImage;
import java.util.*;

public final class SeedLens implements ClientModInitializer {
 static Atlas a;
 static boolean pressed;
 static class_310 mc(){return class_310.method_1551();}
 static int dim(){
  String id=mc().field_1687.method_27983().method_29177().method_12832();
  return id.equals("the_nether")?1:id.equals("the_end")?2:0;
 }
 static double px(){return mc().field_1724.method_23317();}
 static double pz(){return mc().field_1724.method_23321();}
 static float yaw(){return mc().field_1724.method_36454();}
 static int width(String s){return mc().field_1772.method_1727(s);}
 static void text(class_332 g,String s,int x,int y,int c){g.method_25303(mc().field_1772,s,x,y,c);}
 static void center(class_332 g,String s,int x,int y,int c){text(g,s,x-width(s)/2,y,c);}
 static void rect(class_332 g,int x,int y,int w,int h,int c){g.method_25294(x,y,x+w,y+h,c);}
 static final int gold=Theme.ORANGE,white=Theme.PAPER,dark=0xed371a3f;
 static final Surface hud=new Surface("hud"),world=new Surface("world");
 static class Surface {
  final class_2960 id;
  class_1043 tex;
  int w,h;
  long time;
  String state="";
  Surface(String name){id=class_2960.method_60655("seedlens",name);}
  void put(BufferedImage image){
   if(tex==null||w!=image.getWidth()||h!=image.getHeight()){
    if(tex!=null)mc().method_1531().method_4615(id);
    w=image.getWidth();h=image.getHeight();
    tex=new class_1043("SeedLens",w,h,false);
    mc().method_1531().method_4616(id,tex);
   }
   var pixels=tex.method_4525();
   int[] data=((java.awt.image.DataBufferInt)image.getRaster().getDataBuffer()).getData();
   for(int y=0;y<h;y++)for(int x=0;x<w;x++)pixels.method_61941(x,y,data[y*w+x]);
   tex.method_4524();
  }
  void show(class_332 g,int x,int y,int alpha){
   if(tex!=null)g.method_25291(class_10799.field_56883,id,x,y,0f,0f,w,h,w,h,(alpha<<24)|0xffffff);
  }
 }
 public void onInitializeClient(){
  try{a=new Atlas(FabricLoader.getInstance().getConfigDir().resolve("seedlens"));}
  catch(Throwable failure){failure.printStackTrace();return;}
  Survey.attach();
  ClientTickEvents.END_CLIENT_TICK.register(client->{
   try{
    Long found=Incoming.apply(a,client.field_1687==null||client.field_1724==null?null:client.method_1562());
    if(found!=null){
     hud.state="";world.state="";
     if(client.field_1755 instanceof MapView view){
      view.selected=-1;
      if(view.mode.equals("Seed")){
       view.editor();
       view.number.method_1852(found.toString());
       view.label.method_1852(a.cfg.seeds.getOrDefault(found.toString(),""));
       view.msg="Seed received and saved";
      }
     }
     client.field_1724.method_7353(class_2561.method_43470("SeedLens · Seed received, map updated"),true);
    }
   }catch(java.io.IOException e){
    if(client.field_1724!=null)client.field_1724.method_7353(class_2561.method_43470("SeedLens · Could not save seed"),true);
   }
   Survey.tick(client,a);
   boolean down=class_3675.method_15987(client.method_22683(),77)||class_3675.method_15987(client.method_22683(),74);
   if(down&&!pressed&&client.field_1755==null&&client.field_1724!=null&&client.field_1687!=null&&client.method_1569())client.method_1507(new MapView());
   pressed=down;
  });
  HudRenderCallback.EVENT.register((g,t)->{
   if(mc().field_1724==null||mc().field_1687==null||mc().field_1755!=null||mc().field_1690.field_1842||!a.cfg.mini)return;
   if(a.cfg.seed==null){text(g,"SeedLens · M / J — enter seed",8,8,gold);return;}
   a.collect();
   int d=dim(),size=Math.max(80,Math.min(144,g.method_51443()/3+16)),cx=8+size/2;
   double k=Math.min(a.cfg.surface?1:8,a.cfg.zoom),x=px(),z=pz();
   float dir=mc().field_1724.method_5705(t.method_60637(false));
   long now=System.nanoTime();
   if(now-hud.time>33000000L||hud.w!=size){
    String key=a.cfg.seed+":"+d+":"+Math.round(x/k)+":"+Math.round(z/k)+":"+Math.round(dir)+":"+k+":"+size+":"+a.revision;
    if(!hud.state.equals(key)){
     hud.put(a.render(size,size,x,z,k,d,true,-1,x,z,dir,true));hud.state=key;
    }
    hud.time=now;
   }
   hud.show(g,8,8,(int)(255*a.cfg.opacity));
   center(g,"N",cx,6,0xffff7863);center(g,"S",cx,size+2,white);
   center(g,"W",10,cx-4,white);center(g,"E",size+5,cx-4,white);
   String pos=(int)Math.floor(x)+"  "+(int)Math.floor(mc().field_1724.method_23318())+"  "+(int)Math.floor(z);
   int id=a.biome(d,(int)Math.floor(x),(int)Math.floor(z),k);
   String biome=id<0||a.biomes[id]==null?Atlas.dims[d]:a.biomes[id];
   rect(g,8,size+12,size,23,dark);rect(g,8,size+12,2,23,gold);center(g,pos,cx,size+14,white);center(g,biome,cx,size+25,gold);
   double best=Double.MAX_VALUE;String nearest="";
   for(var el:a.points(d)){
    var m=el.getAsJsonArray();
    double dist=Math.hypot(m.get(0).getAsDouble()-x,m.get(1).getAsDouble()-z);
    if(dist<best){best=dist;nearest=m.get(2).getAsString();}
   }
   if(best<Double.MAX_VALUE){
    String distance=" "+Math.round(best)+" m";
    while(!nearest.isEmpty()&&width(nearest+distance)>size-4)nearest=nearest.substring(0,nearest.length()-1);
    rect(g,8,size+35,size,12,dark);center(g,nearest+distance,cx,size+36,gold);
   }
  });
 }
 static class MapView extends class_437 {
  double x=px(),z=pz();int d=dim(),selected=-1,page=0;
  String mode="",input="",msg="";
  int pinX,pinZ;
  class_342 number,label,focus;
  int editWidth;
  void focus(class_342 f){
   focus=f;number.method_25365(f==number);label.method_25365(f==label);
  }
  void editor(){
   if(number!=null&&editWidth==field_22789)return;
   String n=number==null?(a.cfg.seed==null?"":a.cfg.seed.toString()):number.method_1882();
   String title=label==null?"":label.method_1882();
   editWidth=field_22789;
   number=new class_342(mc().field_1772,editWidth/2-104,58,208,18,class_2561.method_43470("World seed"));
   number.method_1880(32);number.method_1852(n);
   label=new class_342(mc().field_1772,editWidth/2-104,89,208,18,class_2561.method_43470("Name"));
   label.method_1880(26);label.method_1852(title);
   focus(number);number.method_1884(0);
  }
  void activate(String n,String title){
   try{a.saveSeed(n,title);selected=-1;change("");}
   catch(NumberFormatException e){msg="Enter a signed 64-bit integer";}
   catch(java.io.IOException e){msg="Unable to save settings";}
  }
  void seedPanel(class_332 g,int w,int h,int mx,int my,float dt){
   int l=w/2-114;
   if(mode.equals("Seed")){
    editor();
    text(g,"World seed",l+10,47,gold);
    text(g,"Name (optional)",l+10,78,white);
    number.method_25394(g,mx,my,dt);label.method_25394(g,mx,my,dt);
    btn(g,"Save",l+8,112,83,true,this::submit);
    btn(g,"Paste",l+94,112,65,false,()->{
     String clip=mc().field_1774.method_1460().trim().replace('−','-');
     try{Long.parseLong(clip);number.method_1852(clip);focus(number);msg="";}
     catch(NumberFormatException ex){msg="Clipboard has no numeric seed";}
    });
    btn(g,"Clear",l+162,112,59,false,()->{number.method_1852("");label.method_1852("");focus(number);});
    btn(g,"Saved worlds ("+a.cfg.seeds.size()+")",l+8,132,212,false,()->change("Worlds"));
    if(!msg.isEmpty())center(g,msg,w/2,151,0xffff8c7c);
    return;
   }
   ArrayList<String> ids=new ArrayList<>(a.cfg.seeds.keySet());
   Collections.reverse(ids);
   int rows=Math.max(1,(h-112)/27),pages=Math.max(1,(ids.size()+rows-1)/rows);
   page=Math.min(page,pages-1);
   if(ids.isEmpty())center(g,"No saved worlds yet",w/2,58,white);
   for(int r=0;r<rows&&page*rows+r<ids.size();r++){
    String n=ids.get(page*rows+r),name=a.cfg.seeds.get(n);
    int y=50+r*27;
    btn(g,name.isEmpty()?n:name,l+7,y,166,n.equals(String.valueOf(a.cfg.seed)),()->activate(n,name));
    if(!name.isEmpty())text(g,n,l+10,y+17,white);
    btn(g,"Edit",l+175,y,45,false,()->{change("Seed");editor();number.method_1852(n);label.method_1852(name);focus(label);});
   }
   btn(g,"<",l+7,h-47,25,false,()->page=Math.max(0,page-1));
   btn(g,"Enter seed",l+36,h-47,92,false,()->change("Seed"));
   center(g,(page+1)+"/"+pages,l+160,h-43,white);
   btn(g,">",l+195,h-47,25,false,()->page=Math.min(pages-1,page+1));
   if(!msg.isEmpty())center(g,msg,w/2,h-61,0xffff8c7c);
  }
  record Button(int x,int y,int w,String title,boolean active,Runnable fn){}
  final ArrayList<class_4185> widgets=new ArrayList<>();
  String layout="";
  void pill(class_332 g,int x,int y,int w,int h,int color){
   rect(g,x+3,y,w-6,1,color);
   rect(g,x+1,y+1,w-2,2,color);
   rect(g,x,y+3,w,h-6,color);
   rect(g,x+1,y+h-3,w-2,2,color);
   rect(g,x+3,y+h-1,w-6,1,color);
  }
  void drawControls(class_332 g,int mx,int my,float dt){
   StringBuilder b=new StringBuilder(mode);
   for(Button bt:buttons)b.append('|').append(bt.x).append(',').append(bt.y).append(',').append(bt.w).append(':').append(bt.title);
   String key=b.toString();
   if(!key.equals(layout)||widgets.size()!=buttons.size()){
    method_37067();widgets.clear();layout=key;
    for(int i=0;i<buttons.size();i++){
     int index=i;
     Button bt=buttons.get(i);
     var widget=class_4185.method_46430(class_2561.method_43470(bt.title),ignored->{
      if(index<buttons.size())buttons.get(index).fn.run();
     }).method_46434(bt.x,bt.y,bt.w,16).method_46431();
     widgets.add(widget);method_37063(widget);
    }
   }
   for(int i=0;i<widgets.size();i++){
    Button bt=buttons.get(i);
    boolean hover=mx>=bt.x&&mx<bt.x+bt.w&&my>=bt.y&&my<bt.y+16;
    boolean cta=bt.title.equals("Save")||bt.title.equals("+ Pin");
    boolean toggle=bt.title.equals("Mini")||bt.title.equals("Grid")||bt.title.equals("Terrain");
    int color=hover?0xffffa254:(bt.active||cta)?Theme.ORANGE:Theme.PAPER;
    int ink=Theme.INK;
    pill(g,bt.x,bt.y+1,bt.w,16,0x55271330);
    pill(g,bt.x,bt.y,bt.w,16,color);
    int sx=bt.x+bt.w/2;
    if(toggle&&bt.w>width(bt.title)+12){
     pill(g,bt.x+4,bt.y+5,7,6,bt.active?Theme.PLUM:0xff9aafbf);sx+=4;
    }
    String title=bt.title;
    if(width(title)>bt.w-4){
     while(title.length()>1&&width(title+"…")>bt.w-4)title=title.substring(0,title.length()-1);
     title+="…";
    }
    g.method_51433(mc().field_1772,title,sx-width(title)/2,bt.y+4,ink,false);

    if(mode.equals("Biomes")&&bt.w==216){
     for(int id=0;id<256;id++)if(bt.title.equals(a.biomes[id])){rect(g,bt.x+4,bt.y+3,10,10,a.colors[id]);break;}
    }
   }
  }
  ArrayList<Button> buttons=new ArrayList<>();
  MapView(){super(class_2561.method_43470("SeedLens"));if(a.cfg.seed==null)mode="Seed";}
  public boolean method_25421(){return false;}
  public void method_25420(class_332 g,int mx,int my,float delta){}
  void btn(class_332 g,String title,int x,int y,int w,boolean active,Runnable fn){
   buttons.add(new Button(x,y,w,title,active,fn));
  }
  void change(String m){mode=mode.equals(m)?"":m;page=0;input="";msg="";number=label=focus=null;world.state="";}
  void zoom(double factor){a.cfg.zoom=Math.max(.25,Math.min(16,a.cfg.zoom*factor));}
  void locate(){d=dim();x=px();z=pz();selected=-1;change("");}
  void submit(){
   if(mode.equals("Seed")){
    editor();activate(number.method_1882(),label.method_1882());return;
   }else if(mode.equals("Waypoint"))a.pin(d,pinX,pinZ,input.isBlank()?"Waypoint":input);
   a.save();a.revision++;change("");
  }
  public void method_25394(class_332 g,int mx,int my,float dt){
   int w=field_22789,h=field_22790;
   if(mc().field_1724==null||mc().field_1687==null)return;
   a.collect();buttons.clear();
   double k=a.cfg.zoom;
   String key=a.cfg.seed+":"+d+":"+x+":"+z+":"+k+":"+selected+":"+a.revision+":"+w+":"+h+":"+Math.floor(px()/k)+":"+Math.floor(pz()/k)+":"+Math.round(yaw());
   if(!world.state.equals(key)){
    world.put(a.render(w,h,x,z,k,d,false,selected,px(),pz(),yaw(),d==dim()));world.state=key;
   }
   world.show(g,0,0,255);
   int bx=(int)Math.floor(x+(mx-w*.5)*k),bz=(int)Math.floor(z+(my-h*.5)*k);
   int id=a.biome(d,bx,bz,k);
   String hover=id<0||a.biomes[id]==null?"":a.biomes[id];
   if(a.cfg.seed!=null){
    for(var el:a.points(d)){
     var m=el.getAsJsonArray();int p=m.get(0).getAsInt(),q=m.get(1).getAsInt();
     int sx=(int)(w*.5+(p-x)/k),sy=(int)(h*.5+(q-z)/k);
     if(sx>=0&&sx<w&&sy>=0&&sy<h)center(g,m.get(2).getAsString(),sx,sy-21,gold);
    }
    if(a.cfg.structures)for(var e:a.cache.entrySet()){
     var loc=e.getKey();if(loc.dim()!=d||loc.seed()!=a.cfg.seed||loc.step()!=Atlas.step(k))continue;
     int span=loc.step()*128;
     if(bx<loc.x()*span-8*k||bx>(loc.x()+1)*span+8*k||bz<loc.z()*span-8*k||bz>(loc.z()+1)*span+8*k)continue;
     for(var m:e.getValue().marks())if(!a.cfg.off.contains(m.type())&&Math.hypot(m.x()-bx,m.z()-bz)<=8*k){
      hover=m.name()+(dim()==d?" · "+Math.round(Math.hypot(px()-m.x(),pz()-m.z()))+" m":"");bx=m.x();bz=m.z();break;
     }
    }
   }
   rect(g,0,0,w,22,0xf037193f);rect(g,0,h-22,w,22,0xf037193f);
   if(mode.isEmpty())pill(g,1,24,60,98,0xe637193f);
   btn(g,"Seed",4,3,33,false,()->change("Seed"));
   btn(g,Atlas.dims[d],40,3,86,true,()->{d=(d+1)%3;selected=-1;change("");});
   btn(g,"Grid",129,3,43,a.cfg.grid,()->{a.cfg.grid=!a.cfg.grid;a.revision++;});
   btn(g,"Mini",175,3,37,a.cfg.mini,()->a.cfg.mini=!a.cfg.mini);
   btn(g,(int)Math.round(a.cfg.opacity*100)+"%",215,3,37,false,()->a.cfg.opacity=a.cfg.opacity<=.46?1:a.cfg.opacity-.1);
   btn(g,"×",w-22,3,18,false,this::method_25419);
   btn(g,"+",w-23,27,19,false,()->zoom(.5));btn(g,"−",w-23,46,19,false,()->zoom(2));
   btn(g,"Me",w-23,65,19,true,this::locate);
   btn(g,"Pins",4,27,54,mode.equals("Pins"),()->change("Pins"));
   btn(g,"Biomes",4,46,54,mode.equals("Biomes"),()->change("Biomes"));
   btn(g,"Structures",4,65,54,mode.equals("Structures"),()->change("Structures"));
   btn(g,"+ Pin",4,84,54,false,()->{pinX=(int)x;pinZ=(int)z;change("Waypoint");});
   btn(g,"Terrain",4,103,54,a.cfg.surface,()->{a.cfg.surface=!a.cfg.surface;selected=-1;a.revision++;});
   String status="X "+bx+"   Z "+bz+"   /   "+hover;
   center(g,a.error.isEmpty()?status:a.error,w/2,h-15,white);
   if(mode.isEmpty()&&w>440){
    boolean real=a.cfg.surface&&selected<0&&a.terrain.chunks.containsKey(new Terrain.Key(d,bx>>4,bz>>4));
    center(g,real?"Surface  ·  "+k+" blocks/px":"Seed biomes  ·  "+k+" blocks/px",w/2,28,white);
   }
   if(!mode.isEmpty())panel(g,w,h,mx,my,dt);
   drawControls(g,mx,my,dt);
  }

  void panel(class_332 g,int w,int h,int mx,int my,float dt){
   buttons.clear();
   int l=w/2-114,top=26;
   pill(g,l-1,top-1,230,h-49,Theme.ORANGE);pill(g,l,top,228,h-51,0xfc381e41);
   center(g,mode,w/2,top+7,gold);
   btn(g,"×",l+206,top+3,18,false,()->change(""));
   if(mode.equals("Seed")||mode.equals("Worlds")){seedPanel(g,w,h,mx,my,dt);return;}
   if(mode.equals("Waypoint")){
    center(g,"X "+pinX+"   Z "+pinZ+" · Name",w/2,top+28,white);
    rect(g,l+8,top+43,212,18,0xff25122d);center(g,input+"_",w/2,top+48,white);
    btn(g,"Save",w/2-48,top+67,96,true,this::submit);center(g,msg,w/2,top+92,gold);return;
   }
   ArrayList<Integer> ids=new ArrayList<>();
   if(mode.equals("Biomes")){
    ids.add(-1);
    for(int i=0;i<256;i++)if(a.biomes[i]!=null&&((i==8||i>=170&&i<=173)?1:(i==9||i>=40&&i<=43)?2:0)==d)ids.add(i);
   }else if(mode.equals("Structures")){
    ids.add(-1);for(int i:Atlas.groups[d])ids.add(i);
   }else if(a.cfg.seed!=null)for(int i=0;i<a.points(d).size();i++)ids.add(i);
   int rows=Math.max(1,(h-100)/18),pages=Math.max(1,(ids.size()+rows-1)/rows);
   page=Math.min(page,pages-1);
   if(ids.isEmpty())center(g,"Right-click to place a pin",w/2,top+34,white);
   for(int r=0;r<rows&&page*rows+r<ids.size();r++){
    int i=ids.get(page*rows+r),y=top+23+r*18;
    if(mode.equals("Biomes")){
     btn(g,i<0?"All biomes":a.biomes[i],l+6,y,216,selected==i,()->{selected=i;change("");});
     
    }else if(mode.equals("Structures")){
     btn(g,i<0?"Show structures":Atlas.names[i],l+6,y,216,i<0?a.cfg.structures:!a.cfg.off.contains(i),()->{
      if(i<0)a.cfg.structures=!a.cfg.structures;
      else if(!a.cfg.off.remove(Integer.valueOf(i)))a.cfg.off.add(i);
      a.revision++;
     });
    }else{
     var m=a.points(d).get(i).getAsJsonArray();
     int p=m.get(0).getAsInt(),q=m.get(1).getAsInt();
     String title=m.get(2).getAsString();
     if(title.length()>13)title=title.substring(0,13)+"…";
     btn(g,title+"  "+p+", "+q,l+5,y,193,false,()->{x=p;z=q;change("");});
     btn(g,"−",l+201,y,21,false,()->{a.points(d).remove(i);a.revision++;a.save();});
    }
   }
   btn(g,"<",l+6,h-45,24,false,()->page=Math.max(0,page-1));
   center(g,(page+1)+" / "+pages,w/2,h-41,white);
   btn(g,">",l+198,h-45,24,false,()->page=Math.min(pages-1,page+1));
  }
  boolean moving=false;
  double startX,startY;
  @Override public boolean method_25402(class_11909 click,boolean twice){
   moving=false;double mx=click.comp_4798(),my=click.comp_4799();
   for(var widget:widgets)if(widget.method_25402(click,twice))return true;
   if(mode.equals("Seed")){
    editor();
    if(my>=58&&my<76){focus(number);number.method_25402(click,twice);}
    if(my>=89&&my<107){focus(label);label.method_25402(click,twice);}
    return true;
   }
   if(!mode.isEmpty()||a.cfg.seed==null)return true;
   if(click.method_74245()==1||twice){
    pinX=(int)Math.floor(x+(mx-field_22789*.5)*a.cfg.zoom);pinZ=(int)Math.floor(z+(my-field_22790*.5)*a.cfg.zoom);change("Waypoint");
   }else if(click.method_74245()==0){moving=true;startX=mx;startY=my;}
   return true;
  }
  public boolean method_25403(class_11909 click,double dx,double dy){
   if(mode.equals("Seed")&&focus!=null)return focus.method_25403(click,dx,dy);
   if(moving&&mode.isEmpty()){x-=dx*a.cfg.zoom;z-=dy*a.cfg.zoom;}return true;
  }
  @Override public boolean method_25406(class_11909 click){
   if(moving&&mode.isEmpty()&&Math.hypot(click.comp_4798()-startX,click.comp_4799()-startY)<2){
    int id=a.biome(d,(int)Math.floor(x+(startX-field_22789*.5)*a.cfg.zoom),(int)Math.floor(z+(startY-field_22790*.5)*a.cfg.zoom),a.cfg.zoom);
    selected=selected==id?-1:id;
   }
   moving=false;return true;
  }
  public boolean method_25401(double mx,double my,double dx,double dy){
   if(!mode.isEmpty()){page=Math.max(0,page+(dy>0?-1:1));return true;}
   double k=a.cfg.zoom;zoom(dy>0?.5:2);x+=(mx-field_22789*.5)*(k-a.cfg.zoom);z+=(my-field_22790*.5)*(k-a.cfg.zoom);return true;
  }
  public boolean method_25400(class_11905 ch){
   if(mode.equals("Seed")){editor();focus.method_25400(ch);msg="";return true;}
   int v=ch.comp_4793();
   if(mode.equals("Waypoint")&&input.length()<28&&v>=32)input+=Character.toString(v);
   return true;
  }
  public boolean method_25404(class_11908 key){
   int v=key.comp_4795();
   if(v==256){if(mode.isEmpty())method_25419();else change("");return true;}
   if(mode.equals("Seed")){
    editor();
    if(v==257||v==335)submit();
    else if(v==258)focus(focus==number?label:number);
    else focus.method_25404(key);
    return true;
   }
   if(mode.equals("Waypoint")){
    if(v==259&&!input.isEmpty())input=input.substring(0,input.offsetByCodePoints(input.length(),-1));
    if(v==257||v==335)submit();
    return true;
   }
   if(v==77||v==74){pressed=true;method_25419();}return true;
  }
  public void method_25419(){a.save();super.method_25419();}
 }
}
