package seedlens;
import com.sun.jna.*;
import com.google.gson.*;
import java.util.*;
import java.util.concurrent.*;
import java.nio.file.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
import java.nio.charset.StandardCharsets;

class Atlas {
 public interface Engine extends Library {
  int draw(long seed,int dim,int x,int z,int step,int w,int h,byte[] rgb,int[] out,int cap,byte[] ids);
 }
 record Key(long seed,int dim,int x,int z,int step){}
 record Mark(int type,int x,int z,String name){}
 record Tile(BufferedImage img,byte[] ids,ArrayList<Mark> marks){}
 final int[] colors=new int[256];
 final String[] biomes=new String[256];
 final BufferedImage[] icons=new BufferedImage[26];
 static final String[] names="—|Desert Pyramid|Jungle Temple|Swamp Hut|Igloo|Village|Ocean Ruins|Shipwreck|Ocean Monument|Woodland Mansion|Pillager Outpost|Ruined Portal|Ruined Portal (Nether)|Ancient City|Buried Treasure|Mineshaft|Desert Well|Amethyst Geode|Nether Fortress|Bastion Remnant|End City|End Gateway|End Island|Trail Ruins|Trial Chambers|Stronghold".split("[|]");
 static final int[][] groups={{5,25,13,24,1,2,3,4,6,7,8,9,10,11,14,15,16,17,23},{18,19,12},{20,21}};
 static final String[] dims={"Overworld","Nether","End"};
 final Terrain terrain=new Terrain();
 static class Settings {
  boolean surface=true;
  Long seed;
  LinkedHashMap<String,String> seeds=new LinkedHashMap<>();
  void migrate(){
   if(seeds==null)seeds=new LinkedHashMap<>();
   if(seed!=null)seeds.putIfAbsent(seed.toString(),"");
  }
  void activate(String input,String label){
   long value=Long.parseLong(input.trim().replace('−','-'));
   migrate();
   String k=Long.toString(value);
   String name=label.strip();
   if(name.isEmpty())name=seeds.getOrDefault(k,"");
   seeds.remove(k);seeds.put(k,name);seed=value;
  }
  ArrayList<Integer> off=new ArrayList<>(Arrays.asList(14,15,16,17,21));
  boolean grid=false, mini=true, structures=true;
  double opacity=.92,zoom=4;
 }
 final Path dir;
 Settings cfg;
 JsonObject pins;
 Engine engine;
 volatile String error="";
 final ExecutorService pool=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"SeedLens terrain");t.setDaemon(true);t.setPriority(3);return t;});
 final LinkedHashMap<Key,Tile> cache=new LinkedHashMap<>(128,.75f,true);
 final Set<Key> pending=ConcurrentHashMap.newKeySet();
 final ConcurrentLinkedQueue<Map.Entry<Key,Tile>> ready=new ConcurrentLinkedQueue<>();
 int revision=0;
 Atlas(Path d) throws Exception {
  dir=Files.createDirectories(d);
  Gson gson=new Gson();
  cfg=Files.exists(d.resolve("settings.json"))?gson.fromJson(Files.readString(d.resolve("settings.json")),Settings.class):new Settings();
  cfg.migrate();
  pins=Files.exists(d.resolve("waypoints.json"))?JsonParser.parseString(Files.readString(d.resolve("waypoints.json"))).getAsJsonObject():new JsonObject();
  try(var stream=Atlas.class.getResourceAsStream("/seedlens/palette.txt")){
   for(String line:new String(stream.readAllBytes(),StandardCharsets.UTF_8).split("\\R")){
    var parts=line.split(" ",3);int id=Integer.parseInt(parts[0]);
    colors[id]=0xff000000|Integer.parseInt(parts[1],16);biomes[id]=parts[2];
   }
  }
  for(int i=1;i<26;i++)try(var in=Atlas.class.getResourceAsStream("/seedlens/"+i+".png")){if(in!=null)icons[i]=ImageIO.read(in);else icons[i]=Theme.symbol(i);}
  try(var in=Atlas.class.getResourceAsStream("/seedlens/atlas.dll")){
   Path path=Files.createTempFile("seedlens-", ".dll");
   Files.copy(in,path,StandardCopyOption.REPLACE_EXISTING);path.toFile().deleteOnExit();
   engine=Native.load(path.toAbsolutePath().toString(),Engine.class);
  }
 }
 boolean saveSeed(String input,String name) throws IOException {
  Settings before=cfg;
  Gson gson=new Gson();
  Settings updated=gson.fromJson(gson.toJson(before),Settings.class);
  updated.activate(input,name);
  try{write("settings.json",gson.toJson(updated));}
  catch(Exception e){throw new IOException(e);}
  cfg=updated;
  if(!Objects.equals(before.seed,cfg.seed))terrain.clear();
  revision++;return true;
 }
 void save(){
  try{
   write("settings.json",new Gson().toJson(cfg));write("waypoints.json",pins.toString());
  }catch(Exception e){error="Couldn't write settings";e.printStackTrace();}
 }
 void write(String name,String value)throws Exception{
  Path temp=dir.resolve(name+".tmp");
  Files.writeString(temp,value);Files.move(temp,dir.resolve(name),StandardCopyOption.REPLACE_EXISTING);
 }
 JsonArray points(int dim){
  String key=cfg.seed+"/"+dim;
  if(!pins.has(key))pins.add(key,new JsonArray());
  return pins.getAsJsonArray(key);
 }
 void pin(int dim,int x,int z,String title){
  JsonArray a=new JsonArray();a.add(x);a.add(z);a.add(title);points(dim).add(a);save();revision++;
 }
 Tile load(Key k){
  int step=k.step,span=128*step,x=k.x*span,z=k.z*span;
  byte[] rgb=new byte[128*128*3],ids=new byte[128*128];int[] out=new int[3*10000];
  int n=engine.draw(k.seed,new int[]{0,-1,1}[k.dim],x,z,step,128,128,rgb,out,10000,ids);
  var image=new BufferedImage(128,128,BufferedImage.TYPE_INT_RGB);
  for(int i=0;i<ids.length;i++){
   int c=colors[ids[i]&255];
   if(c==0)c=((rgb[i*3]&255)<<16)|((rgb[i*3+1]&255)<<8)|(rgb[i*3+2]&255);
   image.setRGB(i%128,i/128,c);
  }
  var marks=new ArrayList<Mark>();
  for(int i=0;i<n;i++){int t=out[i*3];if(t>0&&t<names.length)marks.add(new Mark(t,out[i*3+1],out[i*3+2],names[t]));}
  return new Tile(image,ids,marks);
 }
 void request(Key k){
  if(cache.containsKey(k)||pending.size()>=6||!pending.add(k)||!error.isEmpty())return;
  pool.execute(()->{try{ready.add(Map.entry(k,load(k)));}catch(Throwable e){error="Generator error";e.printStackTrace();pending.remove(k);}});
 }
 void collect(){
  for(var item=ready.poll();item!=null;item=ready.poll()){
   pending.remove(item.getKey());cache.put(item.getKey(),item.getValue());revision++;
   if(cache.size()>180)cache.remove(cache.keySet().iterator().next());
  }
 }
 static int step(double k){return Math.max(4,(int)k);}
 int biome(int dim,int x,int z,double k){
  if(cfg.seed==null)return -1;
  int s=step(k),span=s*128;
  Tile t=cache.get(new Key(cfg.seed,dim,Math.floorDiv(x,span),Math.floorDiv(z,span),s));
  return t==null?-1:t.ids[(Math.floorMod(z,span)/s)*128+Math.floorMod(x,span)/s]&255;
 }
 BufferedImage render(int w,int h,double cx,double cz,double k,int dim,boolean small,int highlight,double px,double pz,float yaw,boolean player){
  BufferedImage result=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
  Graphics2D g=result.createGraphics();
  if(small)g.setClip(new java.awt.geom.Ellipse2D.Double(1,1,w-2,h-2));
  g.setColor(new Color(0x17222a));g.fillRect(0,0,w,h);
  int s=step(k),span=s*128,tx=(int)Math.floor(cx/span),tz=(int)Math.floor(cz/span);
  int rx=(int)Math.ceil(w*k/(2*span)),rz=(int)Math.ceil(h*k/(2*span));
  var markers=new ArrayList<Mark>();
  if(cfg.seed!=null){
   for(int ring=0;ring<=Math.max(rx,rz)+1;ring++)
    for(int a=-ring;a<=ring;a++)for(int b=-ring;b<=ring;b++){
     if(Math.max(Math.abs(a),Math.abs(b))!=ring||Math.abs(a)>rx+1||Math.abs(b)>rz+1)continue;
     Key key=new Key(cfg.seed,dim,tx+a,tz+b,s);
     int x=(int)Math.round(w*.5+((tx+a)*span-cx)/k),z=(int)Math.round(h*.5+((tz+b)*span-cz)/k),size=(int)(span/k);
     var tile=cache.get(key);
     if(tile==null){request(key);continue;}
     if(x>=w||z>=h||x+size<=0||z+size<=0)continue;
     g.drawImage(tile.img,x,z,size,size,null);
     if(cfg.structures)for(Mark m:tile.marks)if(!cfg.off.contains(m.type))markers.add(m);
    }
   if(cfg.surface&&highlight<0)terrain.paint(g,dim,w,h,cx,cz,k);
   if(highlight>=0&&!small){
    boolean[] mask=new boolean[w*h];
    for(int y=0;y<h;y++)for(int x=0;x<w;x++){
     int id=biome(dim,(int)Math.floor(cx+(x-w*.5)*k),(int)Math.floor(cz+(y-h*.5)*k),k);
     mask[y*w+x]=id==highlight;
    }
    for(int y=0;y<h;y++)for(int x=0;x<w;x++){
     int i=y*w+x;
     if(!mask[i])result.setRGB(x,y,0xff000000|((result.getRGB(x,y)&0xfcfcfc)>>2));
     else result.setRGB(x,y,(x>0&&!mask[i-1]||y>0&&!mask[i-w]||x<w-1&&!mask[i+1]||y<h-1&&!mask[i+w])?0xffffbd48:0xfff4f9ff);
    }
   }
   if(cfg.grid&&!small){
    g.setColor(new Color(0,0,0,76));
    for(int p=Math.floorMod((int)Math.round(w*.5-cx/k),64);p<w;p+=64)g.drawLine(p,0,p,h);
    for(int p=Math.floorMod((int)Math.round(h*.5-cz/k),64);p<h;p+=64)g.drawLine(0,p,w,p);
   }
   for(Mark m:markers){
    int x=(int)Math.round(w*.5+(m.x-cx)/k),z=(int)Math.round(h*.5+(m.z-cz)/k);
    int d=small?10:14;
    if(icons[m.type]!=null)g.drawImage(icons[m.type],x-d/2,z-d/2,d,d,null);
    else {g.setColor(Color.MAGENTA);g.fillRect(x-2,z-2,5,5);}
   }
   for(var el:points(dim)){
    var m=el.getAsJsonArray();double dx=(m.get(0).getAsDouble()-cx)/k,dz=(m.get(1).getAsDouble()-cz)/k;
    double dist=Math.hypot(dx,dz);
    if(small&&dist>w*.5-10){
     arrow(g,w*.5+dx/dist*(w*.5-10),h*.5+dz/dist*(h*.5-10),Math.atan2(dz,dx),Color.ORANGE);continue;
    }
    int x=(int)(w*.5+dx),z=(int)(h*.5+dz);
    g.setColor(Color.BLACK);g.fillRect(x-1,z-10,2,11);g.setColor(Color.ORANGE);g.fillRect(x,z-10,7,5);
   }
   if(player)arrow(g,w*.5+(px-cx)/k,h*.5+(pz-cz)/k,Math.toRadians(yaw+90),Color.WHITE);
  }
  g.dispose();
  if(small){
   g=result.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
   g.setStroke(new BasicStroke(4));g.setColor(new Color(0x412044));g.drawOval(2,2,w-5,h-5);
   g.setStroke(new BasicStroke(1));g.setColor(new Color(0xff892e));g.drawOval(4,4,w-9,h-9);g.dispose();
  }
  return result;
 }
 void arrow(Graphics2D g,double x,double z,double dir,Color c){
  var tr=g.getTransform();g.translate(x,z);g.rotate(dir);
  var p=new Polygon(new int[]{7,-5,-2,-5},new int[]{0,-5,0,5},4);
  g.setColor(Color.BLACK);g.setStroke(new BasicStroke(2));g.draw(p);g.setColor(c);g.fill(p);g.setTransform(tr);
 }
}

