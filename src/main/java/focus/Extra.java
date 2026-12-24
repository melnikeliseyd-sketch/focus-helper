package focus;
import static focus.Focus.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.*;
import net.minecraft.client.gui.widget.*;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.*;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.text.*;
import java.util.*;

public final class Extra {
 static MinecraftClient mc(){return MinecraftClient.getInstance();}
 public static boolean on(int id){return opt("extra."+id,0)>0;}
 public static int value(String k,int d,int l,int h){return Math.clamp(opt(k,d),l,h);}
 public static void logo(DrawContext g,int x,int y,int s,int color){
  for(int i=0;i<3;i++)g.fill(x+(i==2?-s:0),y+4*s*i,x+(10-i*2)*s,y+(4*i+2)*s,color);
  g.fill(x,y+s,x+2*s,y+9*s,color);
 }
 public static void wall(DrawContext g){
  int w=g.getScaledWindowWidth(),h=g.getScaledWindowHeight();
  g.fill(0,0,w,h,Skin.tint(0x10111b,value("ui.tint",2,0,18)));
  int color=(Skin.accent&0xffffff)|(value("pattern",12,0,60)*255/100<<24);
  for(int y=-16;y<h;y+=58)for(int x=(y/58%2)*36-5;x<w;x+=72)logo(g,x,y,2,color);
  logo(g,12,12,1,Skin.accent);g.drawText(mc().textRenderer,"focus-helper",28,13,Skin.accent,false);
 }
 public static boolean button(PressableWidget w,DrawContext g){
  var s=mc().currentScreen;
  if(!(s instanceof Accounts||s instanceof TitleScreen)||!(w instanceof ButtonWidget)||w.getWidth()<40)return false;
  int x=w.getX(),y=w.getY(),a=w.getWidth(),b=w.getHeight();
  Skin.card(g,x,y,a,b,w.isSelected()?Skin.accent:0x50ffffff);
  Skin.card(g,x+1,y+1,a-2,b-2,Skin.tint(0x191925,w.isSelected()?22:4));return true;
 }
 static boolean free;static float yaw,pitch;static Perspective old;
 static Runnable pendingConfirm;
 static long combat;static Object handler;static boolean bypass;
 static boolean held(int key){return mc().player!=null&&mc().currentScreen==null&&mc().isWindowFocused()&&InputUtil.isKeyPressed(mc().getWindow(),key);}
 static void tick(){
  if(pendingConfirm!=null){var action=pendingConfirm;pendingConfirm=null;action.run();}
  var c=mc();
  if(handler!=c.getNetworkHandler()){handler=c.getNetworkHandler();combat=0;Social.stop();}
  boolean active=on(35)&&held(86);
  if(active&&!free){old=c.options.getPerspective();yaw=c.player.getYaw();pitch=c.player.getPitch();c.options.setPerspective(Perspective.THIRD_PERSON_BACK);}
  if(!active&&free)c.options.setPerspective(old);
  free=active;
 }
 public static boolean look(double x,double y){
  if(!free)return false;yaw+=x*.15f;pitch=Math.clamp(pitch+(float)y*.15f,-90f,90f);return true;
 }
 public static float angle(float v,boolean vertical){return free?(vertical?pitch:yaw):v;}
 static long last;static float zoom=1;
 public static float fov(float f){
  long t=System.nanoTime();double dt=Math.clamp((t-last)/1e9,0,.1);last=t;
  float goal=on(33)&&held(67)?value("zoom",4,2,12):1;
  zoom+=(goal-zoom)*(1-Math.exp(-dt*value("ease",14,4,36)));
  return f/zoom;
 }
 public static float gamma(float v){return on(29)?value("gamma",12,1,30):v;}
 public static boolean drop(ItemStack s){
  return on(30)&&(opt("drop.all",0)>0||opt("drop."+Tools.id(s),0)>0);
 }
 public static float fire(int i,float original){return on(36)?((colors[value("fire.color",2,0,7)]>>(16-8*i))&255)/255f:original;}
 static long slideTime;static double pos;static int prev;
 public static int slide(int x){
  long t=System.nanoTime();double dt=(t-slideTime)/1e9;slideTime=t;
  if(!on(32)||dt>.3||Math.abs(x-prev)>160)pos=x;
  else pos+=(x-pos)*(1-Math.exp(-dt*value("scroll.ease",22,6,50)));
  prev=x;return (int)Math.round(pos);
 }
 static int chatLines;static long chatTime;static Screen chatOwner;
 public static void chat(net.minecraft.client.gui.hud.ChatHud hud,int amount){
  if(!on(32)){hud.scroll(amount);return;}
  if(chatOwner!=mc().currentScreen||amount*chatLines<0)chatLines=0;
  chatOwner=mc().currentScreen;chatLines=Math.clamp(chatLines+amount,-120,120);
 }
 static Screen scrollScreen;static double remainder,sx,sy;static long scrollTime;
 public static boolean scroll(Screen s,double x,double y,double horizontal,double vertical){
  if(!on(32)||horizontal!=0||vertical==0||s instanceof Panel||s instanceof ChatScreen)return s.mouseScrolled(x,y,horizontal,vertical);
  if(scrollScreen!=s||vertical*remainder<0)remainder=0;
  scrollScreen=s;sx=x;sy=y;remainder=Math.clamp(remainder+vertical,-32,32);return true;
 }
 public static void frame(){
  if(chatOwner!=mc().currentScreen||!on(32)){chatOwner=null;chatLines=0;}
  if(chatLines!=0&&System.nanoTime()>=chatTime){
   int lines=Integer.signum(chatLines)*Math.max(1,Math.abs(chatLines)/4);chatLines-=lines;
   mc().inGameHud.getChatHud().scroll(lines);chatTime=System.nanoTime()+600000000L/value("scroll.ease",22,6,50);
  }
  if(scrollScreen==null)return;
  if(mc().currentScreen!=scrollScreen||!on(32)){remainder=0;scrollScreen=null;return;}
  long t=System.nanoTime();if(t-scrollTime<12000000)return;scrollTime=t;
  double step=remainder*Math.min(.85,value("scroll.ease",22,6,50)/80.);
  if(Math.abs(remainder)<.06)step=remainder;

  remainder-=step;Screen s=scrollScreen;if(remainder==0)scrollScreen=null;
  s.mouseScrolled(sx,sy,0,step);
 }
 static String risk(){
  var c=mc();if(!on(31)||c.player==null||c.isInSingleplayer()||bypass)return "";
  int boxes=0,crystals=0;var inv=c.player.getInventory();
  for(int j=0;j<inv.size();j++){var s=inv.getStack(j);
   if(s.getItem() instanceof BlockItem b&&b.getBlock() instanceof ShulkerBoxBlock)boxes+=s.getCount();
   if(s.isOf(Items.PRISMARINE_CRYSTALS))crystals+=s.getCount();
  }
  return danger(Market.now()<combat,boxes,crystals);
 }
 static String danger(boolean pvp,int boxes,int crystals){
  List<String> reasons=new ArrayList<>();if(pvp)reasons.add("PvP");if(boxes>=2)reasons.add("Шалкеры: "+boxes);if(crystals>64)reasons.add("Фрагменты: "+crystals);return String.join(" • ",reasons);
 }
 public static boolean confirm(String cmd){
  if(cmd!=null&&!cmd.strip().matches("(?i)(?:hub|lobby|spawn|leave|лобби|хаб)(?:\\s.*)?"))return false;
  String reason=risk();if(reason.isEmpty())return false;
  var c=mc();var net=c.getNetworkHandler();Screen back=c.currentScreen;Social.stop();
  pendingConfirm=()->{if(c.getNetworkHandler()!=net)return;
   c.setScreen(new ExitPrompt(ok->{
    if(c.getNetworkHandler()!=net)return;
    c.setScreen(ok?null:back);if(!ok)return;
    bypass=true;try{if(cmd==null)c.disconnect(Text.translatable("menu.disconnect"));else net.sendChatCommand(cmd);}finally{bypass=false;}
   },Text.literal(cmd==null?"Выйти с сервера?":"Выполнить /"+cmd+"?"),Text.literal(reason)));
  };return true;
 }
 static String real(){return mc().getSession().getUsername();}
 static String alias(){return prefs.getProperty("mask","Игрок");}
 public static String mask(String s){if(!on(37)||s==null)return s;String n=real();return n.isEmpty()?s:s.replace(n,alias());}
 public static OrderedText mask(OrderedText source){
  if(!on(37)||source==null)return source;
  String n=real();if(n.isEmpty())return source;
  StringBuilder b=new StringBuilder();List<Style> styles=new ArrayList<>();
  source.accept((index,style,cp)->{b.appendCodePoint(cp);for(int i=0;i<Character.charCount(cp);i++)styles.add(style);return true;});
  String s=b.toString();if(!s.contains(n))return source;
  String replace=alias();
  return visitor->{for(int i=0;i<s.length();){
   if(s.startsWith(n,i)){for(int k=0;k<replace.length();k++)if(!visitor.accept(i+k,styles.get(i+Math.min(k,n.length()-1)),replace.charAt(k)))return false;i+=n.length();}
   else{int cp=s.codePointAt(i);if(!visitor.accept(i,styles.get(i),cp))return false;i+=Character.charCount(cp);}
  }return true;};
 }
}


