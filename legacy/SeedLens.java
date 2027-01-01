package seedlens;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.*;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;

public final class SeedLens implements ClientModInitializer {
 static Atlas a;
 static boolean pressed;
 static class_1600 mc(){return class_1600.method_2965();}
 static int dim(){return mc().field_10310.field_5323==-1?1:mc().field_10310.field_5323==1?2:0;}
 static double px(){return mc().field_10310.field_3252;}
 static double pz(){return mc().field_10310.field_3254;}
 static float yaw(){return mc().field_10310.field_3258;}
 static int width(String s){return mc().field_3814.method_954(s);}
 static void text(String s,int x,int y,int c){mc().field_3814.method_956(s,x,y,c);}
 static void center(String s,int x,int y,int c){text(s,x-width(s)/2,y,c);}
 static void rect(int x,int y,int w,int h,int c){class_372.method_988(x,y,x+w,y+h,c);}
 static final int gold=Theme.ORANGE,white=Theme.PAPER,dark=0xed371a3f;
 static final Surface hud=new Surface("hud"),world=new Surface("world");
 static class Surface {
  String name,state="";
  class_1653 id;
  class_1636 tex;
  int w,h;
  long time;
  Surface(String name){this.name=name;}
  void put(BufferedImage image){
   if(tex==null||w!=image.getWidth()||h!=image.getHeight()){
    if(tex!=null)mc().method_5570().method_7015(id);
    w=image.getWidth();h=image.getHeight();
    tex=new class_1636(w,h);
    id=mc().method_5570().method_5851("seedlens_"+name,tex);
   }
   image.getRGB(0,0,w,h,tex.method_5818(),0,w);tex.method_5817();
  }
  void show(int x,int y,int alpha){
   if(tex==null)return;
   mc().method_5570().method_5847(id);
   GL11.glPushAttrib(GL11.GL_COLOR_BUFFER_BIT|GL11.GL_CURRENT_BIT|GL11.GL_ENABLE_BIT);
   try{
    GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
    GL11.glColor4f(1,1,1,alpha/255f);
    class_372.method_6674(x,y,0f,0f,w,h,w,h);
   }finally{GL11.glPopAttrib();}
  }
 }
 public void onInitializeClient(){
  try{a=new Atlas(FabricLoader.getInstance().getConfigDir().resolve("seedlens"));}
  catch(Exception e){e.printStackTrace();}
 }
 public static void tick(){
  if(a==null||mc().field_10310==null||mc().field_3803==null)return;
  boolean down=Keyboard.isKeyDown(Keyboard.KEY_M)||Keyboard.isKeyDown(Keyboard.KEY_J);
  if(down&&!pressed&&mc().field_3816==null)mc().method_2928(new MapView());
  pressed=down;
 }
 public static void drawHud(){
  if(a==null||mc().field_10310==null||mc().field_3803==null||mc().field_3816!=null||mc().field_3823.field_948||!a.cfg.mini)return;
  if(a.cfg.seed==null){text("SeedLens · M / J — enter seed",8,8,gold);return;}
  a.collect();
  int d=dim(),size=Math.max(80,Math.min(144,new class_389(mc()).method_1045()/3+16)),cx=8+size/2;
  double k=Math.min(8,a.cfg.zoom),x=px(),z=pz();
  float dir=yaw();
  long now=System.nanoTime();
  if(now-hud.time>33000000L||hud.w!=size){
   String key=a.cfg.seed+":"+d+":"+Math.round(x/k)+":"+Math.round(z/k)+":"+Math.round(dir)+":"+k+":"+size+":"+a.revision;
   if(!hud.state.equals(key)){
    hud.put(a.render(size,size,x,z,k,d,true,-1,x,z,dir,true));hud.state=key;
   }
   hud.time=now;
  }
  hud.show(8,8,(int)(255*a.cfg.opacity));
  center("N",cx,6,0xffff7863);center("S",cx,size+2,white);
  center("W",10,cx-4,white);center("E",size+5,cx-4,white);
  int id=a.biome(d,(int)Math.floor(x),(int)Math.floor(z),k);
  String biome=id<0||a.biomes[id]==null?Atlas.dims[d]:a.biomes[id];
  rect(8,size+12,size,23,dark);rect(8,size+12,2,23,gold);
  center((int)Math.floor(x)+"  "+(int)Math.floor(mc().field_10310.field_3253)+"  "+(int)Math.floor(z),cx,size+14,white);
  center(biome,cx,size+25,gold);
 }
 static final class MapView extends class_388 {
  double x=px(),z=pz();
  int d=dim(),selected=-1,page=0,pinX,pinZ;
  String mode=a.cfg.seed==null?"Seed":"",input=a.cfg.seed==null?"":a.cfg.seed.toString(),msg="";
  record Control(String title,int x,int y,int w,Runnable fn){}
  final ArrayList<Control> buttons=new ArrayList<>();
  void btn(String title,int x,int y,int w,boolean active,Runnable fn){
   int color=active?gold:white;
   buttons.add(new Control(title,x,y,w,fn));
   rect(x+2,y,w-4,16,color);rect(x,y+2,w,12,color);
   while(width(title)>w-4&&title.length()>1)title=title.substring(0,title.length()-1);
   mc().field_3814.method_4247(title,x+(w-width(title))/2,y+4,Theme.INK);
  }
  void change(String m){mode=m;page=0;msg="";input=m.equals("Seed")&&a.cfg.seed!=null?a.cfg.seed.toString():"";}
  void submit(){
   try{
    if(mode.equals("Seed"))a.saveSeed(input,"");
    if(mode.equals("Waypoint"))a.pin(d,pinX,pinZ,input.isBlank()?"Waypoint":input);
    selected=-1;change("");a.save();
   }catch(Exception e){msg="Check your seed and file permissions";}
  }
  void zoom(double factor){a.cfg.zoom=Math.max(.25,Math.min(16,a.cfg.zoom*factor));}
  void close(){mc().method_2928(null);}
  public boolean method_1037(){return false;}
  public void method_1030(){a.save();}
  public void method_1025(int mx,int my,float dt){
   int w=field_1230,h=field_1231;
   if(mc().field_10310==null){close();return;}
   a.collect();buttons.clear();
   double k=a.cfg.zoom;
   String key=a.cfg.seed+":"+d+":"+x+":"+z+":"+k+":"+selected+":"+a.revision+":"+w+":"+h+":"+Math.floor(px()/k)+":"+Math.floor(pz()/k)+":"+Math.round(yaw());
   if(!world.state.equals(key)){
    world.put(a.render(w,h,x,z,k,d,false,selected,px(),pz(),yaw(),d==dim()));world.state=key;
   }
   world.show(0,0,255);
   int bx=(int)Math.floor(x+(mx-w*.5)*k),bz=(int)Math.floor(z+(my-h*.5)*k);
   int id=a.biome(d,bx,bz,k);
   String hover=id<0||a.biomes[id]==null?"":a.biomes[id];
   if(a.cfg.seed!=null)for(var el:a.points(d)){
    var m=el.getAsJsonArray();int p=m.get(0).getAsInt(),q=m.get(1).getAsInt();
    int sx=(int)(w*.5+(p-x)/k),sy=(int)(h*.5+(q-z)/k);
    if(sx>=0&&sx<w&&sy>=0&&sy<h)center(m.get(2).getAsString(),sx,sy-21,gold);
   }
   rect(0,0,w,22,dark);rect(0,h-22,w,22,dark);
   center("X "+bx+"   Z "+bz+"   /   "+hover,w/2,h-15,white);
   if(!mode.isEmpty()){panel(w,h);return;}
   btn("Seed",4,3,33,false,()->change("Seed"));
   btn(Atlas.dims[d],40,3,80,true,()->{d=(d+1)%3;selected=-1;});
   btn("Grid",123,3,37,a.cfg.grid,()->{a.cfg.grid=!a.cfg.grid;a.revision++;});
   btn("Mini",163,3,37,a.cfg.mini,()->a.cfg.mini=!a.cfg.mini);
   btn((int)Math.round(a.cfg.opacity*100)+"%",203,3,37,false,()->a.cfg.opacity=a.cfg.opacity<=.46?1:a.cfg.opacity-.1);
   btn("x",w-22,3,18,false,this::close);
   btn("+",w-23,27,19,false,()->zoom(.5));btn("-",w-23,46,19,false,()->zoom(2));
   btn("Me",w-23,65,19,true,()->{x=px();z=pz();d=dim();});
   btn("Pins",4,27,68,false,()->change("Pins"));
   btn("Biomes",4,46,68,false,()->change("Biomes"));
   btn("Structures",4,65,68,false,()->change("Structures"));
   btn("Worlds",4,84,68,false,()->change("Worlds"));
  }

  void panel(int w,int h){
   int l=w/2-114;
   rect(l,26,228,h-51,dark);
   center(mode,w/2,33,gold);
   btn("x",l+206,29,18,false,()->change(""));
   if(mode.equals("Seed")||mode.equals("Waypoint")){
    rect(l+8,56,212,18,0xff25122d);center(input+"_",w/2,61,white);
    btn("Save",l+8,80,68,true,this::submit);
    btn("Clear",l+80,80,68,false,()->input="");
    btn("Paste",l+152,80,68,false,()->{String value=class_388.method_1038().trim();input=value.substring(0,Math.min(28,value.length()));});
    if(mode.equals("Seed"))btn("Saved worlds",l+8,102,212,false,()->change("Worlds"));
    center(msg,w/2,125,gold);return;
   }
   ArrayList<Integer> ids=new ArrayList<>();
   ArrayList<String> seeds=new ArrayList<>(a.cfg.seeds.keySet());
   Collections.reverse(seeds);
   if(mode.equals("Biomes")){ids.add(-1);for(int i=0;i<256;i++)if(a.biomes[i]!=null)ids.add(i);}
   if(mode.equals("Structures")){ids.add(-1);for(int i:Atlas.groups[d])ids.add(i);}
   if(mode.equals("Pins")&&a.cfg.seed!=null)for(int i=0;i<a.points(d).size();i++)ids.add(i);
   if(mode.equals("Worlds"))for(int i=0;i<seeds.size();i++)ids.add(i);
   int rows=Math.max(1,(h-100)/18),pages=Math.max(1,(ids.size()+rows-1)/rows);
   page=Math.min(page,pages-1);
   if(ids.isEmpty())center("No entries",w/2,60,white);
   for(int r=0;r<rows&&page*rows+r<ids.size();r++){
    int i=ids.get(page*rows+r),y=50+r*18;
    switch(mode){
     case "Biomes" -> btn(i<0?"All biomes":a.biomes[i],l+6,y,216,selected==i,()->{selected=i;change("");});
     case "Structures" -> btn(i<0?"Show structures":Atlas.names[i],l+6,y,216,i<0?a.cfg.structures:!a.cfg.off.contains(i),()->{
      if(i<0)a.cfg.structures=!a.cfg.structures;else if(!a.cfg.off.remove(Integer.valueOf(i)))a.cfg.off.add(i);
      a.revision++;
     });
     case "Worlds" -> btn(seeds.get(i),l+6,y,216,seeds.get(i).equals(String.valueOf(a.cfg.seed)),()->{change("Seed");input=seeds.get(i);submit();});
     case "Pins" -> {
      var m=a.points(d).get(i).getAsJsonArray();
      int p=m.get(0).getAsInt(),q=m.get(1).getAsInt();
      btn(m.get(2).getAsString()+" "+p+", "+q,l+5,y,193,false,()->{x=p;z=q;change("");});
      btn("-",l+201,y,21,false,()->{a.points(d).remove(i);a.revision++;a.save();});
     }
    }
   }
   btn("<",l+6,h-45,24,false,()->page=Math.max(0,page-1));
   center((page+1)+" / "+pages,w/2,h-41,white);
   btn(">",l+198,h-45,24,false,()->page=Math.min(pages-1,page+1));
  }
  int lastX,lastY;
  boolean drag,moved;
  protected void method_1026(int mx,int my,int b){
   drag=false;
   for(Control c:buttons)if(mx>=c.x&&mx<c.x+c.w&&my>=c.y&&my<c.y+16){c.fn.run();return;}
   if(!mode.isEmpty()||a.cfg.seed==null)return;
   if(b==1){
    pinX=(int)Math.floor(x+(mx-field_1230*.5)*a.cfg.zoom);pinZ=(int)Math.floor(z+(my-field_1231*.5)*a.cfg.zoom);change("Waypoint");
   }else if(b==0){drag=true;lastX=mx;lastY=my;moved=false;}
  }
  protected void method_4259(int mx,int my,int b,long dt){
   if(!drag)return;
   if(mx!=lastX||my!=lastY)moved=true;
   x-=(mx-lastX)*a.cfg.zoom;z-=(my-lastY)*a.cfg.zoom;lastX=mx;lastY=my;
  }
  protected void method_1032(int mx,int my,int b){
   if(drag&&!moved){
    int id=a.biome(d,(int)Math.floor(x+(mx-field_1230*.5)*a.cfg.zoom),(int)Math.floor(z+(my-field_1231*.5)*a.cfg.zoom),a.cfg.zoom);
    selected=selected==id?-1:id;
   }
   drag=false;
  }
  public void method_1035(){
   super.method_1035();
   int wheel=Mouse.getEventDWheel();
   if(wheel!=0){if(mode.isEmpty())zoom(wheel>0?.5:2);else page=Math.max(0,page+(wheel>0?-1:1));}
  }
  protected void method_1024(char ch,int key){
   if(key==Keyboard.KEY_ESCAPE){if(mode.isEmpty())close();else change("");return;}
   if(mode.equals("Seed")||mode.equals("Waypoint")){
    if(key==Keyboard.KEY_RETURN||key==Keyboard.KEY_NUMPADENTER)submit();
    else if(key==Keyboard.KEY_BACK&&!input.isEmpty())input=input.substring(0,input.length()-1);
    else if(ch>=32&&ch!=127&&input.length()<28)input+=ch;
    return;
   }
   if(key==Keyboard.KEY_M||key==Keyboard.KEY_J){pressed=true;close();}
  }
 }
}

