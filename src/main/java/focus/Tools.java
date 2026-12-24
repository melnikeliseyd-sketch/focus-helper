package focus;
import static focus.Focus.*;
import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.network.packet.s2c.play.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.registry.Registries;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

public class Tools {
 static MinecraftClient mc(){return MinecraftClient.getInstance();}
 static boolean on(String key){return opt(key,1)>0;}
 static double money;
 static int sales;
 static void reset(){money=0;sales=0;}
 static Object connection;

 static Map<Identifier,Long> ends=new LinkedHashMap<>();
 static Map<Identifier,ItemStack> icons=new HashMap<>();
 static long ticks;
 static void register(){
  ClientReceiveMessageEvents.GAME.register((msg,overlay)->{
   session();if(overlay||!Holy.onServer()||mc().player==null)return;
   String s=msg.getString();
   if(s.contains(" ➥ ")||s.contains(" -> "))return;
   double a=Sales.amount(s);
   if(a>0){money+=a;sales++;}
  });
 }
 static void session(){
  var handler=mc().getNetworkHandler();
  if(connection!=handler){connection=handler;reset();ends.clear();icons.clear();ticks=0;}
 }
 static void tick(MinecraftClient c){
  session();
  if(c.player==null||c.isPaused())return;
  ticks++;ends.values().removeIf(t->t<=ticks);
  var inv=c.player.getInventory();var manager=c.player.getItemCooldownManager();
  if(icons.size()>512)icons.keySet().retainAll(ends.keySet());
  for(int i=0;i<inv.size();i++){
   var stack=inv.getStack(i);if(stack.isEmpty())continue;
   var id=manager.getGroup(stack);
   if(!icons.containsKey(id)||!ends.containsKey(id)&&!ItemStack.areItemsAndComponentsEqual(icons.get(id),stack))icons.put(id,stack.copyWithCount(1));
  }
  for(var id:ends.keySet()){
   var item=icons.get(id);
   if(item!=null&&item.isEmpty())icons.remove(id);
  }
 }
 public static void cooldown(CooldownUpdateS2CPacket p){
  session();var id=p.cooldownGroup();
  if(p.cooldown()<=0)ends.remove(id);else{
   ends.put(id,ticks+p.cooldown());
   var stack=icons.get(id);if(stack!=null&&!stack.isEmpty())icons.put(id,stack.copy());
  }
 }
 public static void hit(EntityDamageS2CPacket p){
  var self=mc().player;
  if(self!=null&&mc().world!=null&&p.sourceCauseId()!=p.entityId()&&((p.entityId()==self.getId()&&mc().world.getEntityById(p.sourceCauseId()) instanceof PlayerEntity)||(p.sourceCauseId()==self.getId()&&mc().world.getEntityById(p.entityId()) instanceof PlayerEntity)))Extra.combat=Market.now()+1000L*Extra.value("pvp.seconds",30,5,120);
  var me=mc().player;
  if(me!=null&&p.sourceCauseId()==me.getId()&&p.entityId()!=me.getId()&&mc().world.getEntityById(p.entityId()) instanceof PlayerEntity)play();
 }
 static void play(){
  var sound=switch(opt("sound",1)){
   case 1->SoundEvents.ENTITY_ARROW_HIT_PLAYER;case 2->SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME;
   case 3->SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;case 4->SoundEvents.BLOCK_ANVIL_LAND;case 5->SoundEvents.ENTITY_PLAYER_LEVELUP;default->null;};
  if(sound!=null)mc().getSoundManager().play(PositionedSoundInstance.ui(sound,opt("pitch",10)/10f,opt("volume",5)/10f));
 }
 static String id(ItemStack stack){return Registries.ITEM.getId(stack.getItem()).toString();}
 static long limit(ItemStack stack){
  try{return Long.parseLong(prefs.getProperty("price."+id(stack),"0"));}catch(Exception e){return 0;}
 }
 static boolean bargain(ItemStack stack,double total){return total>0&&total/Math.max(1,stack.getCount())<=limit(stack);}
 public static void lot(DrawContext g,Slot slot){
  if(!Modules.active(6)||!on("deals")||!slot.hasStack()||mc().player==null||slot.inventory==mc().player.getInventory()||!Holy.auction(mc())||!Holy.onServer())return;
  var stack=slot.getStack();if(limit(stack)<=0)return;
  var lore=stack.get(DataComponentTypes.LORE);if(lore==null)return;
  for(var line:lore.lines()){
   double amount=Market.price(line.getString());
   if(amount<=0)continue;
   if(bargain(stack,amount)){
    g.fill(slot.x,slot.y,slot.x+16,slot.y+16,0x443bff83);
    g.fill(slot.x,slot.y+14,slot.x+16,slot.y+16,0xff55ff91);
   }break;
  }
 }
 public static boolean custom(){
  var c=mc();return v[0]>0&&opt("shape",0)>0&&c.player!=null&&!c.player.isSpectator()&&Panel.live(c)&&c.getCameraEntity()==c.player&&c.options.getPerspective().isFirstPerson();
 }
 static void aim(DrawContext g){if(custom())cross(g,g.getScaledWindowWidth()/2,g.getScaledWindowHeight()/2);}
 static void cross(DrawContext g,int x,int y){
  int mode=opt("shape",0),len=opt("length",5),gap=opt("gap",2),w=opt("weight",1),a=w/2,b=w-a,col=colors[Math.floorMod(opt("ink",4),8)];
  if(mode==0)return;
  if(mode==2){g.fill(x-a-1,y-a-1,x+b+1,y+b+1,col);return;}
  g.fill(x-gap-len,y-a,x-gap,y+b,col);g.fill(x+gap+1,y-a,x+gap+1+len,y+b,col);
  g.fill(x-a,y+gap+1,x+b,y+gap+len+1,col);
  if(mode!=3)g.fill(x-a,y-gap-len,x+b,y-gap,col);
  if(mode==4)g.fill(x,y,x+1,y+1,col);
 }
 static final String[] titles={"Запасы","Перезарядки","Моя броня","Броня цели","Эффекты","Продажи","HolyWorld","Борд","Верхняя панель","Музыка"};
 static final int[] xs={2,2,2,42,46,2,0,0,2,70},ys={82,44,65,58,27,30,15,0,2,17};
 record Box(int index,int x,int y,int w,int h){}
 static List<Box> boxes=new ArrayList<>();
 static Box position(DrawContext g,int i,int w,int h,boolean edit){
  w=Math.min(w,g.getScaledWindowWidth());h=Math.min(h,g.getScaledWindowHeight());
  int x=(g.getScaledWindowWidth()-w)*opt("x"+i,xs[i])/100;
  int y=(g.getScaledWindowHeight()-h)*opt("y"+i,ys[i])/100;
  if(Move.chat())y=Math.min(y,Math.max(0,g.getScaledWindowHeight()-18-h));
  var box=new Box(i,x,y,w,h);
  if(edit||Move.chat())boxes.add(box);

  return box;
 }
 static Box box(DrawContext g,int i,int w,int h,boolean edit){
  var b=position(g,i,Math.max(w,Math.max(96,mc().textRenderer.getWidth(titles[i])+27)),h+Clouds.HEAD,edit);
  Clouds.header(g,i,b.x,b.y,b.w,b.h,edit||on("bg"+i));
  return new Box(i,b.x,b.y+Clouds.HEAD,b.w,b.h-Clouds.HEAD);
 }
 static void text(DrawContext g,String s,int x,int y){g.drawText(mc().textRenderer,s,x,y,0xfff6f5ff,false);}
 static void lines(DrawContext g,int i,List<String> lines,boolean edit){
  if(lines.isEmpty()||!edit&&!on("widget"+i))return;
  int w=lines.stream().mapToInt(mc().textRenderer::getWidth).max().orElse(0)+12;
  var b=box(g,i,w,lines.size()*11+6,edit);int y=b.y+4;
  for(var s:lines){if(y+8>b.y+b.h)break;text(g,mc().textRenderer.trimToWidth(s,b.w-11),b.x+6,y);y+=11;}
 }
 static final EquipmentSlot[] armor={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
 static final String[] parts={"Шлем","Нагрудник","Поножи","Ботинки"};
 static void warn(DrawContext g,PlayerEntity p,int i,boolean edit){
  List<String> rows=new ArrayList<>();
  if(p!=null)for(int j=0;j<4;j++){
   var stack=p.getEquippedStack(armor[j]);if(!stack.isDamageable()||stack.getDamage()<=0)continue;
   int remaining=(int)Math.ceil(100d*(stack.getMaxDamage()-stack.getDamage())/stack.getMaxDamage());
   if(remaining<=opt("threshold"+i,opt("threshold",20)))rows.add((i==2?"Вы":"Цель")+" · "+parts[j]+" §c"+remaining+"%");
  }
  if((edit||Panel.sample(i))&&rows.isEmpty())rows.add("Шлем §c15%");
  lines(g,i,rows,edit);
 }
 static final Item[] stock={Items.TOTEM_OF_UNDYING,Items.ENDER_PEARL,Items.GOLDEN_APPLE,Items.ENCHANTED_GOLDEN_APPLE};
 static void hud(DrawContext g,boolean edit){
  var c=mc();var p=c.player;if(p==null)return;

  Clouds.status(g,edit);PlayerBox.hud(g,edit);
  if(on("widget0")||edit){
   var b=box(g,0,172,22,edit);int x=b.x+4;
   for(var item:stock){
    int n=0;var inv=p.getInventory();
    for(int j=0;j<inv.size();j++){var s=inv.getStack(j);if(s.isOf(item))n+=s.getCount();}
    g.drawItem(item.getDefaultStack(),x,b.y+3);text(g,""+n,x+17,b.y+7);x+=42;
   }
  }
  if((on("widget1")||edit)&&(!ends.isEmpty()||edit||Panel.sample(1))){
   int count=Math.max(1,ends.size()),cols=Math.max(1,Math.min(4,g.getScaledWindowWidth()/64));
   var b=box(g,1,Math.min(count,cols)*62+6,((count+cols-1)/cols)*19+4,edit);
   int j=0;
   for(var e:ends.entrySet()){
    int x=b.x+4+(j%cols)*62,y=b.y+2+j/cols*19;j++;
    var stack=icons.get(e.getKey());
    if(stack==null||stack.isEmpty()){var item=Registries.ITEM.get(e.getKey());stack=item==null?ItemStack.EMPTY:item.getDefaultStack();}
    if(stack.isEmpty())stack=Items.CLOCK.getDefaultStack();
    g.drawItem(stack,x,y);text(g,String.format(Locale.ROOT,"%.1fс",Math.max(0,e.getValue()-ticks)/20d),x+18,y+4);
   }
   if((edit||Panel.sample(1))&&ends.isEmpty()){g.drawItem(Items.ENDER_PEARL.getDefaultStack(),b.x+4,b.y+3);text(g,"КД —",b.x+23,b.y+7);}
  }
  warn(g,p,2,edit);
  PlayerEntity enemy=c.crosshairTarget instanceof EntityHitResult h&&h.getEntity() instanceof PlayerEntity t&&!t.isInvisible()&&!t.isSpectator()&&p.canSee(t)?t:null;
  warn(g,enemy,3,edit);
  var effects=new ArrayList<String>();
  for(var effect:p.getStatusEffects()){
   int s=(effect.getDuration()+19)/20;
   effects.add(effect.getEffectType().value().getName().getString()+" "+(effect.getAmplifier()+1)+" §b"+(effect.isInfinite()?"∞":String.format(Locale.ROOT,"%d:%02d",s/60,s%60)));
  }
  if((edit||Panel.sample(4))&&effects.isEmpty())effects.add("Сила II §b1:30");
  lines(g,4,effects,edit);
  if(edit||Panel.sample(5)||Holy.onServer())lines(g,5,List.of("Сделок: "+sales+"  §a"+Market.fmt(money)+" $"),edit);
  if(edit)Holy.hud(g,true);
 }
}








