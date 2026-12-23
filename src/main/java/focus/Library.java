package focus;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import static focus.Focus.*;
final class Library {
 static final Path dir=folder.resolve("focus-helper/configs");
 static Path file(String name)throws IOException{
  String n=name.strip();
  if(!n.matches("[а-яА-ЯёЁa-zA-Z0-9 _-]{1,32}")||n.toUpperCase(Locale.ROOT).matches("CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9]"))throw new IOException();
  Files.createDirectories(dir);Path p=dir.resolve(n+".properties");
  if(Files.isSymbolicLink(p))throw new IOException();return p;
 }
 static List<String> list(){
  if(!Files.isDirectory(dir))return List.of();
  try(var files=Files.list(dir)){return files.filter(p->Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)).map(p->p.getFileName().toString()).filter(n->n.endsWith(".properties")).map(n->n.substring(0,n.length()-11)).sorted().toList();}catch(Exception e){return List.of();}
 }
 static void save(String name)throws IOException{
  Properties data=new Properties();data.putAll(prefs);data.keySet().removeIf(k->k.toString().startsWith("menu."));
  for(int j=0;j<v.length;j++)data.setProperty(key[j],""+v[j]);
  Path p=file(name);Path tmp=Files.createTempFile(dir,"save",".tmp");
  try{try(var out=Files.newOutputStream(tmp)){data.store(out,"focus-helper");}Files.move(tmp,p,StandardCopyOption.REPLACE_EXISTING);}finally{Files.deleteIfExists(tmp);}
 }
 static void load(String name)throws IOException{
  Properties data=new Properties();Path p=file(name);if(Files.size(p)>1048576)throw new IOException();
  try(var in=Files.newInputStream(p)){data.load(in);}
  if(!data.containsKey("enabled"))throw new IOException();
  data.keySet().removeIf(k->k.toString().startsWith("menu."));
  prefs.forEach((k,value)->{if(k.toString().startsWith("menu."))data.put(k,value);});
  prefs=data;for(int j=0;j<v.length;j++)v[j]=Math.clamp(opt(key[j],defaults[j]),min(j),max[j]);
  config(true);
 }
}

