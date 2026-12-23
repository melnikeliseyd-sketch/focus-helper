package focus;
import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.world.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import static focus.Focus.*;
final class Rings {
 static final int[] quality={32,64,96,144,192};
 static final float[][] trig=new float[quality.length][];
 static {
  for(int q=0;q<quality.length;q++){
   int n=quality[q];float[] a=trig[q]=new float[(n+1)*2];
   for(int i=0;i<n;i++){double t=2*Math.PI*i/n;a[i*2]=(float)Math.cos(t);a[i*2+1]=(float)Math.sin(t);}
   a[n*2]=1;a[n*2+1]=0;
  }
 }
 static int read(String k,int d,int lo,int hi){return Math.clamp(opt("ground."+k,d),lo,hi);}
 static void register(){WorldRenderEvents.BEFORE_TRANSLUCENT.register(Rings::render);}
 static boolean reaches(PlayerEntity a,PlayerEntity b){
  return a.getAttackRange().isWithinRange(a,b.getBoundingBox(),0)

    &&a.shouldDamagePlayer(b)&&a.canSee(b);
 }
 static void render(WorldRenderContext ctx){
  var c=MinecraftClient.getInstance();var me=c.player;
  if(me==null||c.world==null||v[0]==0||read("enabled",1,0,1)==0||c.options.hudHidden||me.isSpectator()||!me.isAlive()||c.getCameraEntity()!=me)return;
  boolean self=read("self",1,0,1)>0,others=read("others",1,0,1)>0;
  if(!self&&!others)return;
  int distance=read("distance",16,3,64),cap=read("limit",12,1,48);
  boolean pairs=read("pairs",0,0,1)>0;
  List<PlayerEntity> players=new ArrayList<>();players.add(me);
  c.world.getPlayers().stream().filter(p->p!=me&&p.isAlive()&&!p.isSpectator()&&!p.isInvisible()&&p.canHit()&&p.isAttackable()&&me.squaredDistanceTo(p)<=distance*distance)
   .sorted(Comparator.comparingDouble(p->me.squaredDistanceTo(p))).filter(p->me.canSee(p)).limit(cap).forEach(players::add);
  int n=players.size();boolean[] near=RingMath.flags(n,pairs,(i,j)->reaches(players.get(i),players.get(j)));
  var camera=ctx.worldState().cameraRenderState.pos;
  var matrix=ctx.matrices().peek();
  var out=ctx.consumers().getBuffer(RenderLayers.lines());
  float tick=c.getRenderTickCounter().getTickProgress(false);
  int q=read("quality",2,0,4),style=read("style",0,0,2);
  int alpha=Math.round(read("opacity",86,5,100)*2.55f);
  float thick=read("width",20,5,80)/10f,lift=read("lift",4,1,60)/100f;
  double factor=read("size",100,10,150)/100d;
  boolean grounded=read("grounded",0,0,1)>0;
  int good=colors[read("good",0,0,7)],bad=colors[read("bad",1,0,7)];
  for(int i=0;i<n;i++){
   var player=players.get(i);
   if((i==0?!self:!others)||grounded&&!player.isOnGround()||i==0&&me.isInvisible())continue;
   var pos=player.getLerpedPos(tick).subtract(camera).add(0,lift,0);
   float radius=RingMath.radius(player.getAttackRange().getEffectiveMaxRange(player),factor);
   if(!Float.isFinite(radius)||radius<.01f)continue;
   int color=(alpha<<24)|((near[i]?good:bad)&0xffffff);
   emit(out,matrix,pos,radius,color,thick,q,style==1);
   if(style==2)emit(out,matrix,pos,radius*.965f,color,thick,q,false);
  }
 }
 static void emit(VertexConsumer out,MatrixStack.Entry mat,Vec3d pos,float radius,int color,float width,int q,boolean dash){
  float[] a=trig[q];
  int n=quality[q];float y=(float)pos.y;
  for(int i=0;i<n;i++){
   if(dash&&i%4>=2)continue;
   int k=i*2;
   float x=(float)pos.x+radius*a[k],z=(float)pos.z+radius*a[k+1];
   float x2=(float)pos.x+radius*a[k+2],z2=(float)pos.z+radius*a[k+3];
   float dx=x2-x,dz=z2-z;
   float length=(float)Math.sqrt(dx*dx+dz*dz);if(length<1e-6f)continue;
   dx/=length;dz/=length;
   out.vertex(mat,x,y,z).color(color).normal(mat,dx,0,dz).lineWidth(width);
   out.vertex(mat,x2,y,z2).color(color).normal(mat,dx,0,dz).lineWidth(width);
  }
 }
}

