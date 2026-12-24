package focus;
import static focus.Focus.*;
import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;

final class Social {
 static final int count=8;
 static final Set<Integer> held=new HashSet<>();
 static List<String> friends(){return new ArrayList<>(Arrays.stream(prefs.getProperty("menu.friends","").split(",")).filter(s->!s.isBlank()).toList());}
 static boolean friend(String n){return friends().stream().anyMatch(n::equalsIgnoreCase);}
 static void friends(List<String> list){prefs.setProperty("menu.friends",String.join(",",list));}
 static int code(int i){return opt("menu.bind.key"+i,-1);}
 static String message(int i){return prefs.getProperty("menu.bind.text"+i,"");}
 static boolean valid(int k){return k>=32&&k<=348&&k!=79&&k!=344&&k!=256&&k!=257&&k!=84&&k!=47&&k!=290&&k!=292;}
 static final long[] next=new long[count];
 static Object connection,world;static int owner;
 static void stop(){Arrays.fill(next,0);}
 static boolean due(int i,boolean press,long now,int seconds){
  if(press&&next[i]!=0){next[i]=0;return false;}
  if(!press&&(next[i]==0||now<next[i]))return false;
  next[i]=seconds==0?0:now+1000L*Math.clamp(seconds,1,3600);return true;
 }
 static void tick(MinecraftClient c){
  if(world!=c.world||connection!=c.getNetworkHandler()||owner!=profile||c.player==null){stop();world=c.world;connection=c.getNetworkHandler();owner=profile;}
  boolean play=c.player!=null&&c.currentScreen==null&&c.isWindowFocused()&&c.getNetworkHandler()!=null;
  Set<Integer> now=new HashSet<>();
  for(int i=0;i<count;i++){
   int k=code(i);if(!valid(k))continue;
   boolean press=InputUtil.isKeyPressed(c.getWindow(),k)&&now.add(k)&&!held.contains(k);
   if(!play)continue;
   int interval=opt("menu.bind.period"+i,0);
   if(!due(i,press,Market.now(),interval)){
    if(press)c.player.sendMessage(net.minecraft.text.Text.literal("Повтор выключен"),true);continue;
   }
   String s=message(i).strip();
   if(s.isEmpty()||s.length()>256||s.chars().anyMatch(Character::isISOControl))continue;
   if(press&&interval>0)c.player.sendMessage(net.minecraft.text.Text.literal("Повтор каждые "+interval+" с"),true);
   if(s.startsWith("/")){if(s.length()>1)c.getNetworkHandler().sendChatCommand(s.substring(1));}
   else c.getNetworkHandler().sendChatMessage(s);
  }
  held.clear();held.addAll(now);
 }
}


