package seedlens;
import net.minecraft.*;
import java.util.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
final class Survey {
 static class_638 current;
 static int cursor;
 static final LinkedHashSet<Long> queue=new LinkedHashSet<>();
 static long key(int x,int z){return ((long)x<<32)|(z&0xffffffffL);}
 static void attach(){
  ClientChunkEvents.CHUNK_LOAD.register((world,c)->{
   if(world==current&&queue.size()<2048){
    var p=c.method_12004();queue.add(key(p.field_9180,p.field_9181));
   }
  });
 }
 static void tick(class_310 client,Atlas a){
  var world=client.field_1687;
  if(current!=world){
   current=world;queue.clear();cursor=0;a.terrain.clear();a.revision++;
   if(world!=null&&client.field_1724!=null){
    int cx=((int)Math.floor(SeedLens.px()))>>4,cz=((int)Math.floor(SeedLens.pz()))>>4;
    for(int r=0;r<=12;r++)for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++)
     if(Math.max(Math.abs(x),Math.abs(z))==r)queue.add(key(cx+x,cz+z));
   }
  }
  if(world==null||client.field_1724==null||a.cfg.seed==null||!a.cfg.surface)return;
  int dim=SeedLens.dim();if(dim==1)return;
  int cx=((int)Math.floor(SeedLens.px()))>>4,cz=((int)Math.floor(SeedLens.pz()))>>4;
  long now=System.nanoTime();int count=0;
  for(int j=0;j<20&&count<4&&System.nanoTime()-now<1400000;j++){
   int x,z;
   if(!queue.isEmpty()){
    var it=queue.iterator();long k=it.next();it.remove();x=(int)(k>>32);z=(int)k;
   }else{
    int idx=cursor++%441;x=cx+idx%21-10;z=cz+idx/21-10;
   }
   var c=world.method_2935().method_2857(x,z,class_2806.field_12803,false);
   if(c==null)continue;
   scan(a.terrain,c,dim,x,z);count++;
  }
  if(count>0&&a.terrain.changed){a.revision++;a.terrain.changed=false;}
 }
 static void scan(Terrain terrain,class_2818 c,int dim,int cx,int cz){
  int[] colors=new int[256];short[] heights=new short[256];
  var pos=new class_2338.class_2339();
  int base=c.method_31607();
  for(int i=0;i<256;i++){
   int x=cx*16+(i&15),z=cz*16+(i>>4);
   int top=c.method_12005(class_2902.class_2903.field_13202,x,z);
   for(int y=top;y>=base&&y>top-12;y--){
    pos.method_10103(x,y,z);
    var state=c.method_8320(pos);
    if(state.method_26215())continue;
    var map=state.method_26205(c,pos);
    if(map==class_3620.field_16008)continue;
    int rgb=map.field_16011;
    if(state.method_26204() instanceof class_2397)rgb=0x416928;
    else if(map==class_3620.field_16019)rgb=0x3866b4;
    else if(map==class_3620.field_15999)rgb=0x80a84a;
    colors[i]=0xff000000|rgb;heights[i]=(short)y;break;
   }
  }
  terrain.put(dim,cx,cz,colors,heights);
 }
}
