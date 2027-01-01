package seedlens;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;

final class Terrain {
 record Key(int dim,int x,int z){}
 static final class Chunk {
  final int[] color; final short[] height;
  final BufferedImage img=new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB);
  Chunk(int[] c,short[] h){color=c;height=h;}
 }
 final LinkedHashMap<Key,Chunk> chunks=new LinkedHashMap<>(2048,.75f,true);
 boolean changed;
 void clear(){chunks.clear();}
 void put(int dim,int x,int z,int[] color,short[] height){
  Key k=new Key(dim,x,z);
  Chunk old=chunks.get(k);
  if(old!=null&&Arrays.equals(color,old.color)&&Arrays.equals(height,old.height))return;
  changed=true;chunks.put(k,new Chunk(color,height));
  shade(k);shade(new Key(dim,x+1,z));shade(new Key(dim,x,z+1));
  if(chunks.size()>8192)chunks.remove(chunks.keySet().iterator().next());
 }
 static int channel(int v,int mul){return Math.min(255,((v&255)*mul)>>8);}
 static int shadeRGB(int c,int m){return 0xff000000|channel(c>>16,m)<<16|channel(c>>8,m)<<8|channel(c,m);}
 void shade(Key k){
  Chunk c=chunks.get(k);if(c==null)return;
  Chunk n=chunks.get(new Key(k.dim,k.x,k.z-1)),w=chunks.get(new Key(k.dim,k.x-1,k.z));
  for(int z=0;z<16;z++)for(int x=0;x<16;x++){
   int i=z*16+x,y=c.height[i],rgb=c.color[i];
   if(rgb==0)continue;
   int yn=z>0?c.height[i-16]:n!=null?n.height[240+x]:y;
   int yw=x>0?c.height[i-1]:w!=null?w.height[i+15]:y;
   int slope=2*Integer.signum(y-yn)+Integer.signum(y-yw);
   int light=242+slope*19-Math.min(32,Math.abs(y-yn)*3+Math.abs(y-yw)*2);
   c.img.setRGB(x,z,shadeRGB(rgb,light));
  }
 }
 void paint(Graphics2D g,int dim,int width,int height,double x,double z,double scale){
  if(chunks.isEmpty()||dim==1)return;
  int minX=(int)Math.floor((x-width*scale/2)/16),maxX=(int)Math.floor((x+width*scale/2)/16);
  int minZ=(int)Math.floor((z-height*scale/2)/16),maxZ=(int)Math.floor((z+height*scale/2)/16);
  int side=(int)Math.round(16/scale);
  if(scale>1)g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  if((maxX-minX+1L)*(maxZ-minZ+1)>chunks.size()){
   for(var e:chunks.entrySet()){
    Key k=e.getKey();
    if(k.dim==dim&&k.x>=minX&&k.x<=maxX&&k.z>=minZ&&k.z<=maxZ)blit(g,e.getValue(),k.x,k.z,width,height,x,z,scale,side);
   }
  }else for(int a=minX;a<=maxX;a++)for(int b=minZ;b<=maxZ;b++){
   Chunk c=chunks.get(new Key(dim,a,b));if(c!=null)blit(g,c,a,b,width,height,x,z,scale,side);
  }
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
 }
 void blit(Graphics2D g,Chunk c,int a,int b,int w,int h,double x,double z,double scale,int side){
  int sx=(int)Math.round(w*.5+(16*a-x)/scale),sz=(int)Math.round(h*.5+(16*b-z)/scale);
  g.drawImage(c.img,sx,sz,side,side,null);
 }
}
