package seedlens;
import java.nio.file.*;
import net.minecraft.*;
class SeedTest {
 public static void main(String[] args)throws Exception{
  class_11909 click=new class_11909(17,9,new class_11910(0,0));
  if(click.comp_4798()!=17||click.comp_4799()!=9||click.method_74245()!=0)throw new AssertionError();
  Path tmp=Files.createTempDirectory("seedlens-saves");
  Files.writeString(tmp.resolve("settings.json"),"{\"seed\":12345}");
  Atlas a=new Atlas(tmp);
  if(!a.cfg.seeds.containsKey("12345"))throw new AssertionError();
  a.saveSeed("-9223372036854775808","Home");
  a.saveSeed("9223372036854775807","Server");
  a.saveSeed("-9223372036854775808","");
  try{a.saveSeed("9223372036854775808","");throw new AssertionError();}catch(NumberFormatException ok){}
  Atlas b=new Atlas(tmp);
  if(b.cfg.seed!=Long.MIN_VALUE||b.cfg.seeds.size()!=3||!"Home".equals(b.cfg.seeds.get(""+Long.MIN_VALUE)))throw new AssertionError();
  System.out.println("click coordinates and seed persistence OK");
 }
}
