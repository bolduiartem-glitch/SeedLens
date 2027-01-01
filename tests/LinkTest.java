package seedlens;
import java.nio.file.*;
import kaptainwutax.seedcrackerX.api.SeedCrackerAPI;
class LinkTest {
 public static void main(String[] args)throws Exception{
  Path tmp=Files.createTempDirectory("link-test");
  Atlas a=new Atlas(tmp);
  SeedCrackerAPI api=(SeedCrackerAPI)Class.forName("seedlens.SeedLink").getConstructor().newInstance();
  Object one=new Object(),two=new Object();
  a.saveSeed("42","Первый");
  Incoming.apply(a,one);
  Thread sender=new Thread(()->api.pushWorldSeed(-1234567L));
  sender.start();sender.join();
  if(Incoming.apply(a,one)!=-1234567L||a.cfg.seed!=-1234567L)throw new AssertionError();
  if(!a.cfg.seeds.get("42").equals("Первый"))throw new AssertionError();
  api.pushWorldSeed(77L);
  if(Incoming.apply(a,two)!=null)throw new AssertionError();
  Atlas b=new Atlas(tmp);
  if(b.cfg.seed!=-1234567L||b.cfg.seeds.size()!=2)throw new AssertionError();
  api.pushWorldSeed(0L);
  if(Incoming.apply(b,two)!=0L||b.cfg.seed!=0)throw new AssertionError();
  System.out.println("SeedCrackerX interface, persistence, history, session switch and zero seed OK");
 }
}

