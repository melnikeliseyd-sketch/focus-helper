package focus;
import static focus.Focus.*;
import static focus.Skin.*;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;

final class Clouds {
 static final int HEAD=17;
 static final int[][] icons={
  {62,34,127,65,93,65,127}, {62,73,73,77,65,65,62},
  {99,93,65,99,34,34,62}, {62,65,85,65,42,34,62},
  {28,8,8,20,62,65,62}, {62,65,93,85,93,65,62},
  {62,73,85,127,85,73,62},{127,65,93,65,93,65,127},
  {28,34,34,28,0,62,65},{127,73,127,73,127,73,127},
  {127,65,125,0,127,65,125},{1,1,5,5,21,21,85},
  {62,73,73,77,65,65,62},{8,28,42,8,42,28,8}
 };
 static void icon(DrawContext g,int id,int x,int y){
  int[] rows=icons[id];
  for(int j=0;j<7;j++)for(int k=0;k<7;k++)if((rows[j]&(64>>k))!=0)g.fill(x+k,y+j,x+k+1,y+j+1,accent);
 }
 static int body(){return Math.clamp(opt("cloud.opacity",73),20,100)*255/100<<24|(Skin.tint(0x1a1b24,Extra.value("hud.tint",8,0,35)+beat())&0xffffff);}
 static int beat(){return opt("music.beat",1)>0?(int)(PlayerBox.pulse*22):0;}
 static void header(DrawContext g,int i,int x,int y,int w,int h,boolean bg){
  if(bg){
   card(g,x,y,w,h,body());
   round(g,x,y,w,HEAD,Math.min(5,radius),0xd0000000|(Skin.tint(0x12131a,Extra.value("hud.tint",8,0,35)/2+beat())&0xffffff));
   g.fill(x,y+HEAD-5,x+w,y+HEAD,0x3314141e);
   g.fill(x+4,y+h-1,x+w-4,y+h,0x22ffffff);
  }
  Tools.text(g,Tools.titles[i],x+6,y+5);
  if(i==9)Extra.logo(g,x+w-16,y+3,1,accent);else icon(g,i,x+w-14,y+5);
 }
 record Part(int icon,String text){}
 static void status(DrawContext g,boolean edit){
  if(!edit&&!Tools.on("widget8"))return;
  var c=Tools.mc();var p=c.player;var server=c.getCurrentServerEntry();
  List<Part> parts=new ArrayList<>();
  parts.add(new Part(-1,"focus-helper"));
  if(Tools.on("status.nick"))parts.add(new Part(8,p.getName().getString()));
  if(Tools.on("status.fps"))parts.add(new Part(9,c.getCurrentFps()+" FPS"));
  if(Tools.on("status.server"))parts.add(new Part(10,server==null?(c.isInSingleplayer()?"Одиночная игра":"Сервер"):Holy.onServer()?"HolyWorld":server.name));
  if(Tools.on("status.ping")&&!c.isInSingleplayer()){
   var entry=c.getNetworkHandler()==null?null:c.getNetworkHandler().getPlayerListEntry(p.getUuid());
   parts.add(new Part(11,entry==null||entry.getLatency()<0?"— мс":entry.getLatency()+" мс"));
  }
  if(opt("status.time",0)>0){var t=java.time.LocalTime.now();parts.add(new Part(12,String.format(java.util.Locale.ROOT,"%02d:%02d",t.getHour(),t.getMinute())));}
  if(opt("status.xyz",0)>0)parts.add(new Part(13,p.getBlockX()+" "+p.getBlockY()+" "+p.getBlockZ()));
  strip(g,parts,edit);
 }
 static void strip(DrawContext g,List<Part> parts,boolean edit){
  var font=Tools.mc().textRenderer;
  int limit=Math.max(1,g.getScaledWindowWidth()-24),rows=1,width=0,len=0;
  List<Part> visible=new ArrayList<>();
  for(var part:parts){
   String s=font.trimToWidth(part.text,Math.min(110,Math.max(1,limit-25)));
   int w=font.getWidth(s)+(part.icon<0?12:24);
   if(len>0&&len+w>limit){rows++;len=0;}
   len+=w;width=Math.max(width,len);visible.add(new Part(part.icon,s));
  }
  var b=Tools.position(g,8,width+24,rows*20-2,edit);
  int x=b.x(),y=b.y();boolean bg=edit||Tools.on("bg8");
  if(bg)card(g,x,y,19,18,body());
  Extra.logo(g,x+5,y+4,1,accent);
  int start=x+23;len=0;
  for(var part:visible){
   int w=font.getWidth(part.text)+(part.icon<0?12:24);
   if(len>0&&len+w>limit){y+=20;len=0;}
   int left=start+len;
   if(bg){
    round(g,left,y,w,18,Math.min(4,radius),body());
    if(len>0)g.fill(left,y+4,left+1,y+14,0x44ffffff);
   }
   if(part.icon>=0)icon(g,part.icon,left+6,y+5);
   g.drawText(font,part.text,left+(part.icon<0?6:17),y+5,part.icon<0?accent:0xfff1eff6,false);
   len+=w;
  }
 }
}

