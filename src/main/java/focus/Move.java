package focus;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screen.ChatScreen;
import static focus.Focus.*;
import net.fabricmc.fabric.api.client.screen.v1.*;
public final class Move {
 static void register(){
  ScreenEvents.AFTER_INIT.register((client,screen,width,height)->{
   if(!(screen instanceof ChatScreen))return;
   ScreenMouseEvents.allowMouseDrag(screen).register((s,click,x,y)->!motion(click,false));
   ScreenMouseEvents.allowMouseRelease(screen).register((s,click)->!motion(click,true));
  });
 }
 static boolean motion(Click click,boolean released){
  if(click.button()!=0||drag==null)return false;
  var window=Tools.mc().getWindow();
  update(click.x(),click.y(),window.getScaledWidth(),window.getScaledHeight());
  if(released)stop();
  return true;
 }
 static Tools.Box drag;
 static double dx,dy;static boolean moved;
 static boolean chat(){return Tools.mc().currentScreen instanceof ChatScreen;}
 static Tools.Box target(double x,double y){
  for(var b:Tools.boxes.reversed())if(x>=b.x()&&x<b.x()+b.w()&&y>=b.y()&&y<b.y()+b.h())return b;
  return null;
 }
 public static boolean start(Click click){
  if(click.button()!=0)return false;
  if(chat()&&click.y()>=Tools.mc().getWindow().getScaledHeight()-16)return false;
  var b=target(click.x(),click.y());if(b==null)return false;if(PlayerBox.click(b,click.x(),click.y()))return true;
  moved=false;drag=b;dx=click.x()-b.x();dy=click.y()-b.y();return true;
 }
 public static void stop(){
  if(drag!=null){drag=null;if(moved)config(true);moved=false;}
 }
 public static void leave(){stop();Tools.boxes.clear();}
 static void update(double mx,double my,int width,int height){
  if(drag==null)return;
  if(Math.abs(mx-dx-drag.x())<0.5&&Math.abs(my-dy-drag.y())<0.5&&!moved)return;
  moved=true;
  int pad=drag.index()==6?4:0;
  int w=Math.max(1,width-drag.w()-2*pad),h=Math.max(1,height-drag.h()-2*pad);
  int x=Math.clamp(Math.round(100*(mx-dx-pad)/w),0,100);
  int y=Math.clamp(Math.round(100*(my-dy-pad)/h),0,100);
  if(chat())y=Math.min(y,Math.max(0,(height-drag.h()-18-pad)*100/h));
  if(drag.index()==7&&opt("board",1)==0)put("board",1);if(drag.index()==6){v[23]=x;v[24]=y;}else{put("x"+drag.index(),x);put("y"+drag.index(),y);}
 }
 public static void paint(DrawContext g,int mx,int my,boolean editor){
  var c=Tools.mc();
  if(c.player==null||(!editor&&(c.options.hudHidden))){leave();return;}
  Tools.boxes.clear();
  if(drag!=null){
   var window=c.getWindow();
   if(org.lwjgl.glfw.GLFW.glfwGetMouseButton(window.getHandle(),0)==org.lwjgl.glfw.GLFW.GLFW_PRESS)
    update(c.mouse.getScaledX(window),c.mouse.getScaledY(window),g.getScaledWindowWidth(),g.getScaledWindowHeight());
   else stop();
  }
  Board.draw(g,Board.current(),true);Tools.hud(g,true);
  var b=drag==null?target(mx,my):Tools.boxes.stream().filter(z->z.index()==drag.index()).findFirst().orElse(null);
  if(b!=null){
   int x=b.x(),y=b.y(),w=b.w(),h=b.h();
   g.fill(x+4,y+h-1,x+w-4,y+h,Skin.accent);
   if(y>14){String s=Tools.titles[b.index()];int tx=Math.min(x,g.getScaledWindowWidth()-c.textRenderer.getWidth(s)-10);
    Skin.card(g,tx,y-14,c.textRenderer.getWidth(s)+10,13,0xed282334);
    g.drawText(c.textRenderer,s,tx+5,y-12,Skin.accent,false);}
  }
 }
}





