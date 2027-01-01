from pathlib import Path
src=Path('src/SeedLens.java').read_text(encoding="utf-8")
def part(a,b):
    start=src.index(a)
    return src[start:src.index(b,start)]
pill=part('  void pill(', '  void drawControls(')
controls=part('   for(int i=0;i<widgets.size();i++){','  ArrayList<Button> buttons=').replace('widgets.size()','buttons.size()').replace('g.method_51433(mc().field_1772,title,sx-width(title)/2,bt.y+4,ink,false);','text(g,title,sx-width(title)/2,bt.y+4,ink);')
maplines=part('   int bx=(int)Math.floor(x+(mx-w*.5)*k)','   if(!mode.isEmpty())panel(')
mini=part('   center(g,"N",cx','  });\n }\n static class MapView').replace('mc().field_1724.method_23318()','72')
java="""package seedlens;
import java.awt.*;
import java.util.ArrayList;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
class Preview {
 static final int gold=Theme.ORANGE,white=Theme.PAPER,dark=0xed371a3f;
 Atlas a;
 double x=0,z=0;
 int d=0,pinX,pinZ,selected=-1;
 String mode="";
 Graphics2D g;
 BufferedImage out;
 void start(int w,int h){
   out=new BufferedImage(w*2,h*2,BufferedImage.TYPE_INT_ARGB);
   g=out.createGraphics();
   g.scale(2,2);
   g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
   g.setFont(new Font("Dialog",Font.BOLD,9));
 }
 int dim(){return d;}
 double px(){return x;}
 double pz(){return z;}
 int width(String s){return g.getFontMetrics().stringWidth(s);}
 void text(Graphics2D g,String s,int x,int y,int c){g.setColor(new Color(c,true));g.drawString(s,x,y+8);}
 void center(Graphics2D g,String s,int x,int y,int c){text(g,s,x-width(s)/2,y,c);}
 void rect(Graphics2D g,int x,int y,int w,int h,int c){g.setColor(new Color(c,true));g.fillRect(x,y,w,h);}
 void change(String s){}
 void locate(){}
 void zoom(double n){}
 void method_25419(){}
 record Button(int x,int y,int w,String title,boolean active,Runnable fn){}
 ArrayList<Button> buttons=new ArrayList<>();
"""+part('  void btn(', '  void change(')+pill+"""
 void map(int w,int h,int mx,int my){
   start(w,h);
   double k=a.cfg.zoom;
   g.drawImage(a.render(w,h,x,z,k,d,false,-1,x,z,135,true),0,0,null);
"""+maplines+"drawControls(mx,my);}\nvoid drawControls(int mx,int my){\n"+controls+"""
 void mini(int size){
   int cx=8+size/2;
   double k=a.cfg.zoom;
   start(size+16,size+54);
   g.drawImage(a.render(size,size,x,z,k,d,true,-1,x,z,135,true),8,8,null);
"""+mini+"""
 }
 void run() throws Exception{
  Files.createDirectories(Path.of("docs"));
  a=new Atlas(Files.createTempDirectory("preview"));
  a.cfg.seed=12345L;
  a.cfg.surface=false;a.cfg.zoom=4;
  a.cfg.off.addAll(java.util.List.of(6,7,11,4));
  for(int tx=-3;tx<=2;tx++)for(int tz=-2;tz<=1;tz++){
    var key=new Atlas.Key(a.cfg.seed,0,tx,tz,4);
    a.cache.put(key,a.load(key));
  }
  a.pin(0,156,-104,"Base");
  a.pin(0,-540,380,"Trail");
  map(672,378,460,203);
  g.dispose();ImageIO.write(out,"png",Path.of("docs/world-map.png").toFile());
  mini(144);
  g.dispose();ImageIO.write(out,"png",Path.of("docs/minimap.png").toFile());
 }
 public static void main(String[] args)throws Exception{new Preview().run();}
}
"""
Path("build/Preview.java").write_text(java.replace('class_332','Graphics2D'),encoding="utf-8")

