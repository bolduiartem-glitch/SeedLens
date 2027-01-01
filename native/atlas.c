#include "finders.h"
#include "util.h"
#define API __declspec(dllexport)
#define V MC_1_21_11
API int config(int t,int *a){
 StructureConfig c;
 if(!getStructureConfig(t,V,&c))return 0;
 a[0]=c.salt;a[1]=c.regionSize;a[2]=c.regionSize-c.chunkRange;return 1;
}
API int draw(uint64_t seed,int dim,int x,int z,int step,int w,int h,unsigned char *rgb,int *out,int cap,unsigned char *ids){
 Generator g; setupGenerator(&g,V,0); applySeed(&g,dim,seed);
 SurfaceNoise sn;if(dim==1)initSurfaceNoise(&sn,dim,seed);
 unsigned char colors[256][3];initBiomeColors(colors);
 for(int j=0;j<h;j++)for(int i=0;i<w;i++){
 int id=getBiomeAt(&g,4,(x+i*step)>>2,dim==1?0:16,(z+j*step)>>2)&255;
 *ids++=id;for(int k=0;k<3;k++)*rgb++=colors[id][k];
 }
 int n=0,X=x+w*step,Z=z+h*step;
 #define ADD(t,p) if(n<cap && p.x>=x && p.x<X && p.z>=z && p.z<Z){*out++=t;*out++=p.x;*out++=p.z;n++;}
 if(dim==0){
 StrongholdIter s;initFirstStronghold(&s,V,seed);
 for(int i=0;i<128;i++){if(s.ringnum*3072>hypot(fmax(abs(x),abs(X)),fmax(abs(z),abs(Z)))+2000)break;nextStronghold(&s,&g);ADD(25,s.pos)}
 }
 for(int t=1;t<=24;t++){
 StructureConfig c;if(!getStructureConfig(t,V,&c)||c.dim!=dim||c.regionSize<=0)continue;
 int r=c.regionSize*16;
 for(int a=floor((double)x/r);a<=floor((double)X/r);a++)
 for(int b=floor((double)z/r);b<=floor((double)Z/r);b++){
 Pos p;if(!getStructurePos(t,V,seed,a,b,&p))continue;
 if(t!=Mineshaft && !isViableStructurePos(t,&g,p.x,p.z,0))continue;
 if(t==End_City&&!isViableEndCityTerrain(&g,&sn,p.x,p.z))continue;
 if((t==Mansion||t==Desert_Pyramid||t==Jungle_Temple)&&!isViableStructureTerrain(t,&g,p.x,p.z))continue;
 ADD(t,p)
 }}
 return n;
}
 API const char *biomename(int id){return biome2str(V,id);}
