package seedlens;
import java.nio.file.*;
import javax.imageio.ImageIO;
class Check {
 public static void main(String[] args)throws Exception{
  var a=new Atlas(Files.createTempDirectory("seedlens-test"));
  a.cfg.seed=12345L;
  for(int d=0;d<3;d++){
   int c=d==2?4:0,n=0;
   for(int x=c-2;x<=c+1;x++)for(int z=c-2;z<=c+1;z++){
    var key=new Atlas.Key(12345,d,x,z,4);
    var tile=a.load(key);a.cache.put(key,tile);n+=tile.marks().size();
   }
   a.pin(d,c*512+720,c*512+100,"Home");
   var small=a.render(144,144,c*512,c*512,4,d,true,-1,0,0,0,true);
   var big=a.render(400,270,c*512,c*512,4,d,false,-1,0,0,90,true);
   if(big.getRGB(0,0)==0xff17222a)throw new AssertionError();System.out.println(d+" structures "+n+" biome "+a.biome(d,c*512,c*512,4));
   if(n==0||small.getRGB(0,0)!=0)throw new AssertionError();
   ImageIO.write(small,"png",Path.of("mini"+d+".png").toFile());
   ImageIO.write(big,"png",Path.of("map"+d+".png").toFile());
  }
 }
}
