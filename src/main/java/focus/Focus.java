package focus;
import java.util.*;
import java.nio.file.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.text.Text;

public class Focus implements ClientModInitializer {
 static final String[] key={"enabled","ring","radius","width","near","far","idle","dot","health","distance","name","bar","cooldown","offset","precision","background","range","absorption","invisHp","invisBlock","invisColor","auction","hwHud","hudX","hudY","hudScale","eventCount","rate","aspect"};
 static final String[] label={"Интерфейс","Круг","Радиус","Толщина","В зоне удара","Далеко","Без цели","Точка","Здоровье","Дистанция","Имя","Полоса ХП","Заряд удара","Отступ","Знаков после запятой","Фон текста","Поиск цели, м","Поглощение","ХП невидимки","Блок под ним","Цвет частиц"};
 static final int[] defaults={1,1,13,2,0,1,2,0,1,1,0,1,1,7,1,1,12,1,1,1,3,1,1,0,15,10,1,1,0};
 static int[] v=defaults.clone();
 static final int[] max={1,1,40,5,7,7,7,1,1,1,1,1,1,35,2,1,32,1,1,1,7,1,1,100,100,20,1,1,6};
 static final int[] colors={0xff53f5a1,0xffff606a,0xffeeeeee,0xffffcf55,0xff56dcff,0xffc094ff,0xffff89cb,0xff929baa};
 static final String[] names={"Зелёный","Красный","Белый","Жёлтый","Голубой","Фиолетовый","Розовый","Серый"};
 static int min(int i){return i==25?6:i==2||i==16?4:i==3?1:0;}
 static final Path folder=FabricLoader.getInstance().getConfigDir();
 static final Path selector=folder.resolve("focus-helper.active");
 static int profile=1;
 static Properties prefs=new Properties();
 static int opt(String key,int fallback){
  String raw=prefs.getProperty(key);if(raw==null)return fallback;
  try{return Integer.parseInt(raw);}catch(Exception e){return fallback;}
 }
 static void put(String key,int n){prefs.setProperty(key,Integer.toString(n));}
 static void start(){
  try{profile=Math.clamp(Integer.parseInt(Files.readString(selector).trim()),1,3);}catch(Exception ignored){}
  config(false);
 }
 static void changeProfile(int n){config(true);profile=n;config(false);config(true);}
 static void config(boolean save){
  Path path=folder.resolve("focus-helper-"+profile+".properties");
  try{
   if(save){
    for(int i=0;i<v.length;i++)put(key[i],v[i]);
    try(var out=Files.newOutputStream(path)){prefs.store(out,"focus-helper");}
    Files.writeString(selector,""+profile);
   }else{
    prefs=new Properties();v=defaults.clone();
    if(profile==1&&!Files.exists(path))path=folder.resolve("focus-pvp.properties");
    if(Files.exists(path))try(var in=Files.newInputStream(path)){prefs.load(in);}
    for(int i=0;i<v.length;i++)v[i]=Math.clamp(opt(key[i],v[i]),min(i),max[i]);
   }
  }catch(Exception e){e.printStackTrace();}
 }
 static boolean eligible(MinecraftClient c,PlayerEntity p){
  return p!=c.player&&p.isAlive()&&!p.isSpectator()&&p.isInvisible()
    &&c.getNetworkHandler()!=null&&c.getNetworkHandler().getPlayerListEntry(p.getUuid())!=null
    &&c.player.canSee(p);
 }
 static void markBlocks(MinecraftClient c){
  var me=c.player;
  if(!Modules.active(4)||v[0]==0||v[19]==0||me==null||c.world==null||!Panel.live(c)||c.options.hudHidden
     ||me.isSpectator()||c.getCameraEntity()!=me||me.age%4!=0)return;
  var eye=me.getEyePos();
  for(var p:c.world.getPlayers()){
   if(!p.isInvisible()||!p.isOnGround()||me.squaredDistanceTo(p)>v[16]*v[16]||!eligible(c,p))continue;
   var pos=p.getSteppingPos();
   var shape=c.world.getBlockState(pos).getCollisionShape(c.world,pos);
   if(shape.isEmpty())continue;
   double top=pos.getY()+shape.getMax(net.minecraft.util.math.Direction.Axis.Y);
   if(Math.abs(top-p.getY())>.03||eye.y<=top)continue;
   var center=new net.minecraft.util.math.Vec3d(pos.getX()+.5,top+.035,pos.getZ()+.5);
   if(c.world.raycast(new net.minecraft.world.RaycastContext(eye,center,net.minecraft.world.RaycastContext.ShapeType.COLLIDER,net.minecraft.world.RaycastContext.FluidHandling.NONE,me)).getType()!=net.minecraft.util.hit.HitResult.Type.MISS)continue;
   var dust=new net.minecraft.particle.DustParticleEffect(Social.friend(p.getName().getString())?0x53f5a1:colors[v[20]]&0xffffff,.75f);
   for(int a=-1;a<=1;a++)for(int b=-1;b<=1;b++)if(a!=0||b!=0)
    c.world.addParticleClient(dust,center.x+.41*a,center.y,center.z+.41*b,0,0,0);
  }
 }
 boolean down;
 public void onInitializeClient(){
  start();Skin.refresh();PlayerBox.scan();Accounts.register();Holy.register();Tools.register();Move.register();Rings.register();
  ClientTickEvents.END_CLIENT_TICK.register(c->{
   boolean press=InputUtil.isKeyPressed(c.getWindow(),344);
   if(press&&!down&&c.currentScreen==null&&c.player!=null)c.setScreen(new Panel(-1));else if(press&&!down&&c.currentScreen instanceof Panel panel)panel.close();
   down=press;Extra.tick();PlayerBox.tick();Holy.tick(c);Social.tick(c);Tools.tick(c);markBlocks(c);
  });
  HudRenderCallback.EVENT.register((g,t)->{
   MinecraftClient c=MinecraftClient.getInstance();
   var me=c.player;
   if(v[0]==0||me==null||c.world==null||c.options.hudHidden||!Panel.live(c)||me.isSpectator()||c.getCameraEntity()!=me)return;
   Holy.hud(g,false);Tools.hud(g,false);Tools.aim(g);float tick=t.getTickProgress(false);
   PlayerEntity target=null;
   var eye=me.getCameraPosVec(tick);
   double distance=0;
   int state=6;
   if(c.crosshairTarget instanceof EntityHitResult hit){
    if(hit.getEntity() instanceof PlayerEntity p&&p.isAlive()&&!p.isSpectator()&&!p.isInvisible()){
     target=p;distance=eye.distanceTo(hit.getPos());state=4;
    }
   }else{
    var end=me.raycast(v[16],tick,false).getPos();
    double best=Double.MAX_VALUE;
    for(var p:c.world.getPlayers()){
     if(p==me||!p.isAlive()||p.isSpectator()||p.isInvisible()||!p.canHit())continue;
     var point=p.getBoundingBox().raycast(eye,end);
     if(point.isPresent()){
      double d=eye.distanceTo(point.get());
      if(d<best){best=d;target=p;distance=d;state=5;}
     }
    }
   }
   if(Modules.active(4)&&v[18]>0&&c.crosshairTarget instanceof EntityHitResult h&&h.getEntity() instanceof PlayerEntity hidden&&eligible(c,hidden)){
    int y=g.getScaledWindowHeight()/2+Math.max(8,v[1]>0?v[2]:0)+v[13]+6*v[12]*v[1];
    boolean ally=Social.friend(hidden.getName().getString());
    if(opt("invis.label",1)>0){int x=g.getScaledWindowWidth()/2,col=ally?0xff53f5a1:Skin.accent;g.fill(x-4,y,x+5,y+1,col);g.fill(x-4,y+3,x+5,y+4,col);g.fill(x-5,y+1,x-4,y+3,col);g.fill(x+5,y+1,x+6,y+3,col);y=line(g,x,y+6,hidden.getName().getString(),col);}
    line(g,g.getScaledWindowWidth()/2,y,String.format(Locale.ROOT,"%.1f / %.0f ХП",hidden.getHealth(),hidden.getMaxHealth()),ally?0xff53f5a1:0xffffcf55);
   }
   draw(g,g.getScaledWindowWidth()/2,g.getScaledWindowHeight()/2,state,target==null?null:target.getName().getString(),target==null?0:target.getHealth(),target==null?20:target.getMaxHealth(),target==null?0:target.getAbsorptionAmount(),distance,me.getAttackCooldownProgress(0));
  });
 }
 static void draw(DrawContext g,int x,int y,int state,String name,float hp,float total,float shield,double dist,float charge){
  int col=colors[v[state]],r=v[1]>0?v[2]:0;
  if(r>0)for(int j=-r;j<=r;j++){
   int a=(int)Math.sqrt(r*r-j*j),b=(int)Math.ceil(Math.sqrt(Math.max(0,Math.pow(Math.max(0,r-v[3]),2)-j*j)));
   if(b==0)g.fill(x-a,y+j,x+a+1,y+j+1,col);
   else{g.fill(x-a,y+j,x-b+1,y+j+1,col);g.fill(x+b,y+j,x+a+1,y+j+1,col);}
  }
  if(v[1]>0&&v[7]>0)g.fill(x-1,y-1,x+2,y+2,col);
  y+=Math.max(r,8)+v[13];
  if(v[1]>0&&v[12]>0){bar(g,x,y,32,charge,col);y+=6;}
  if(name==null||!Modules.active(3))return;
  if(v[10]>0)y=line(g,x,y,name,0xffffffff);
  if(v[8]>0)y=line(g,x,y,String.format(Locale.ROOT,"%.1f / %.0f ХП",hp,total)+(v[17]>0&&shield>0?" §6+"+Math.round(shield):""),0xffff858e);
  if(v[11]>0){bar(g,x,y,60,hp/Math.max(1,total),0xffff606a);y+=6;}
  if(v[9]>0)line(g,x,y,String.format(Locale.ROOT,"%."+v[14]+"f м",dist),0xffbdeaff);
 }
 static void bar(DrawContext g,int x,int y,int w,float f,int color){
  x-=w/2;g.fill(x,y,x+w,y+3,0xbb151820);
  int n=Math.round(w*Math.clamp(f,0f,1f));if(n>0)g.fill(x,y,x+n,y+3,color);
 }
 static int line(DrawContext g,int x,int y,String s,int color){
  var font=MinecraftClient.getInstance().textRenderer;
  int w=font.getWidth(s)/2+4;
  if(v[15]>0)g.fill(x-w,y-1,x+w,y+10,0x9909121e);
  g.drawCenteredTextWithShadow(font,s,x,y,color);return y+12;
 }
}










