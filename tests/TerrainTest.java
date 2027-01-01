package seedlens;
import java.nio.file.*;
import java.util.Arrays;
import javax.imageio.ImageIO;
public class TerrainTest {
 static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);}
 public static void main(String[] args)throws Exception{
  Atlas a=new Atlas(Files.createTempDirectory("seedlens-relief"));
  a.cfg.seed=12345L;a.cfg.structures=false;a.cfg.grid=false;
  check(a.cfg.surface,"on by default");
  for(int x=-1;x<=0;x++)for(int z=-1;z<=0;z++){
   var key=new Atlas.Key(12345,0,x,z,4);
   a.cache.put(key,a.load(key));
  }
  var plain=a.render(320,200,0,0,.5,0,false,-1,0,0,0,false);
  for(int x=2;x>=-3;x--)for(int z=2;z>=-3;z--){
   int[] colors=new int[256];short[] heights=new short[256];
   for(int i=0;i<256;i++){
    int u=x*16+(i&15),v=z*16+(i>>4);
    int h=65+Math.max(0,12-(int)(Math.hypot(u+30,v+24)*.46));
    int col=0x80a84a;
    if(u>20+Math.sin(v*.12)*6){col=0x3866b4;h=63;}
    if(Math.abs(u)<9&&Math.abs(v)<7){col=0x965c27;h=75-Math.abs(v);}
    colors[i]=col;heights[i]=(short)h;
   }
   a.terrain.put(0,x,z,colors,heights);
  }
  var img=a.render(320,200,0,0,.5,0,false,-1,0,0,0,false);
  check(img.getRGB(160,100)!=plain.getRGB(160,100),"roof");
  check(img.getRGB(158,100)==img.getRGB(160,100),"seam");
  check(img.getRGB(160,100)!=img.getRGB(160,102),"slope");
  check(img.getRGB(5,5)==plain.getRGB(5,5),"unloaded");
  check(img.getRGB(230,110)!=img.getRGB(186,110),"water");
  var mini=a.render(144,144,0,0,.5,0,true,-1,0,0,0,false);
  check(mini.getRGB(72,72)==img.getRGB(160,100),"mini");
  a.cfg.surface=false;
  check(Arrays.equals(plain.getRGB(0,0,320,200,null,0,320),a.render(320,200,0,0,.5,0,false,-1,0,0,0,false).getRGB(0,0,320,200,null,0,320)),"toggle");
  System.out.println("Surface checks passed");
 }
}
