package focus;
import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;

import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.VideoMode;
import net.minecraft.text.Text;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import static focus.Focus.v;

public class Holy {
 static final float[] aspects={0,4f/3,1.25f,1.6f,16f/9,21f/9,1.5f}; static final String[] ratios={"Авто","4:3","5:4","16:10","16:9","21:9","3:2"};
 public static float aspect(){return aspects[v[28]];}
 static boolean held;
 static boolean auction(MinecraftClient c){
  if(!(c.currentScreen instanceof HandledScreen<?> s))return false;
  String title=s.getTitle().getString().replaceAll("§.","").toLowerCase(Locale.ROOT);
  return title.contains("аукцион")||title.contains("поиск")||title.contains("лоты")||title.contains("auction");
 }
 static void register(){
  ItemTooltipCallback.EVENT.register((stack,context,type,lines)->{
   if(!Modules.active(6)||(v[21]==0&&!Tools.on("deals"))||!onServer()||!auction(MinecraftClient.getInstance()))return;
   for(int i=1;i<lines.size();i++){
    double amount=Market.price(lines.get(i).getString());
    if(amount<=0||!Double.isFinite(amount))continue;
    if(Tools.on("deals")&&Tools.limit(stack)>0){
     boolean ok=Tools.bargain(stack,amount);
     lines.add(Text.literal((ok?"§aВыгодно • ":"§7")+Market.fmt(amount/Math.max(1,stack.getCount()))+" $/шт. • порог "+Tools.limit(stack)));
    }
    if(v[21]==0)break;
    double rate=Market.rate;
    if(rate<=0||!Market.valid())lines.add(Text.literal("§7Курс коина недоступен"));
    else{
     lines.add(Text.literal("§7Курс  §f1 коин = "+Market.fmt(rate)+" $"));
     lines.add(Text.literal("§6Цена лота  §e≈ "+Market.fmt(amount/rate)+" коин."));
    }break;
   }
  });
 }
 static void tick(MinecraftClient c){
  boolean o=InputUtil.isKeyPressed(c.getWindow(),79);
  if(o&&!held&&c.player!=null&&c.currentScreen==null)c.setScreen(new Panel(8));
  held=o;
  if(c.player==null)return;
  boolean events=c.currentScreen instanceof Panel h&&h.tab==8;
  var info=c.getCurrentServerEntry();
  String host=info==null?"":info.address.toLowerCase(Locale.ROOT).split(":")[0];
  boolean hw=host.equals("holyworld.me")||host.equals("holyworld.ru")||host.endsWith(".holyworld.me")||host.endsWith(".holyworld.ru");
  boolean hud=hw&&v[22]>0&&v[0]>0;
  Market.refresh(events||(hud&&v[26]>0),(hud&&v[27]>0)||(v[21]>0&&auction(c)&&hw));
 }
 static void hud(DrawContext g,boolean preview){
  if(!preview&&(v[22]==0||v[0]==0))return;
  if(!preview&&!onServer()&&!Panel.sample(6))return;
  var font=MinecraftClient.getInstance().textRenderer;
  var lines=new ArrayList<String>();
  if(preview||v[27]>0)lines.add("§6Коин  §f"+(Market.valid()?Market.fmt(Market.rate)+" $":"—"));
  if(preview||v[26]>0)lines.add("§b"+Market.status);
  if(lines.isEmpty())return;
  float scale=v[25]/10f;
  int w=Math.max(96,lines.stream().mapToInt(font::getWidth).max().orElse(0)+12),h=lines.size()*12+5+Clouds.HEAD;
  float x=4+Math.max(0,g.getScaledWindowWidth()-w*scale-8)*v[23]/100f;
  float y=4+Math.max(0,g.getScaledWindowHeight()-h*scale-8)*v[24]/100f;
  if(Move.chat())y=Math.min(y,Math.max(0,g.getScaledWindowHeight()-18-h*scale));
  if(preview||Move.chat())Tools.boxes.add(new Tools.Box(6,(int)x,(int)y,(int)(w*scale),(int)(h*scale)));
  var m=g.getMatrices();m.pushMatrix();m.translate(x,y);m.scale(scale,scale);
  Clouds.header(g,6,0,0,w,h,v[15]>0||Move.chat()||preview);
  for(int i=0;i<lines.size();i++)g.drawText(font,lines.get(i),6,Clouds.HEAD+4+12*i,0xffffffff,false);
  m.popMatrix();
 }
 static boolean onServer(){
  var info=MinecraftClient.getInstance().getCurrentServerEntry();
  if(info==null)return false;
  String host=info.address.toLowerCase(Locale.ROOT).split(":")[0];
  return host.matches("([a-z0-9-]+[.])*holyworld[.](ru|me)");
 }
}




