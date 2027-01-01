package seedlens;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

final class Incoming {
 record Result(Object session,long seed){}
 static volatile Object session;
 static final AtomicReference<Result> ready=new AtomicReference<>();
 static void offer(long value){
  Object active=session;
  if(active!=null)ready.set(new Result(active,value));
 }
 static Long apply(Atlas atlas,Object active)throws IOException {
  session=active;
  Result r=ready.getAndSet(null);
  if(active==null||r==null||r.session()!=active)return null;
  if(atlas.cfg.seed==null||atlas.cfg.seed.longValue()!=r.seed()){
   atlas.saveSeed(Long.toString(r.seed()),"");
  }
  return r.seed();
 }
}
