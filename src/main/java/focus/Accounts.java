package focus;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.gui.screen.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.widget.*;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.fabricmc.fabric.api.client.screen.v1.*;
class Accounts extends Screen {
 static final Path path=Focus.folder.resolve("focus-helper-accounts.properties");
 static final List<Identity> list=new ArrayList<>();

 static int locals;
 final Screen parent;int page;String info="";TextFieldWidget nick;

 static void register(){
  ScreenEvents.AFTER_INIT.register((c,s,w,h)->{
   if(s instanceof TitleScreen&&c.world==null&&!c.isDemo())Screens.getButtons(s).add(ButtonWidget.builder(Text.literal("Аккаунты"),b->c.setScreen(new Accounts(s))).dimensions(w-100,7,93,20).build());
  });
 }
 Accounts(Screen p){super(Text.literal("focus-helper • Аккаунты"));parent=p;}
 static void read(){
  var data=new Properties();
  if(Files.isRegularFile(path))try(var in=Files.newInputStream(path)){
   data.load(in);
   for(String n:data.getProperty("local","").split(","))if(n.matches("[a-zA-Z0-9_]{3,16}")){list.add(Identity.local(n));locals++;}
  }catch(Exception ignored){}
 }
 void save(){
  var data=new Properties();
  data.setProperty("local",String.join(",",list.subList(1,locals+1).stream().map(a->a.session.getUsername()).toList()));
  try(var out=Files.newOutputStream(path)){data.store(out,"focus-helper • local names");}catch(Exception e){info="Не удалось сохранить список";}
 }
 void button(int x,int y,int w,String label,Runnable run){addDrawableChild(ButtonWidget.builder(Text.literal(label),b->run.run()).dimensions(x,y,w,17).build());}
 protected void init(){
  if(list.isEmpty()){list.add(Identity.original(client));read();}
  int x=width/2-148,y=height/2-73;
  page=Math.clamp(page,0,(list.size()-1)/3);
  for(int j=0;j<3&&page*3+j<list.size();j++){
   int i=page*3+j;var a=list.get(i);boolean active=a.session==client.getSession();
   String label=(active?"§a✓ ":"")+(i==0?"Лаунчер":"Локальный")+" · "+a.session.getUsername();
   button(x,y+21+j*19,active||i==0?296:268,label,()->{
    if(active)return;
    if(a.expires<System.currentTimeMillis()){info="Сессия истекла. Войди снова.";return;}
    try{a.activate(client);client.setScreen(new TitleScreen());}catch(Exception e){info="Не удалось переключить профиль";}
   });
   if(!active&&i>0)button(x+271,y+21+j*19,25,"×",()->{list.remove(i);if(i<=locals)locals--;save();clearAndInit();});
  }
  button(x+203,y,20,"‹",()->{page--;clearAndInit();});button(x+276,y,20,"›",()->{page++;clearAndInit();});
  nick=addDrawableChild(new TextFieldWidget(textRenderer,x,y+81,164,17,Text.literal("Ник")));
  nick.setDrawsBackground(false);nick.setPosition(x+6,y+85);nick.setWidth(150);nick.setPlaceholder(Text.literal("Локальный ник"));nick.setMaxLength(16);
  button(x+168,y+81,128,"Добавить ник",()->{
   String n=nick.getText().strip();if(!n.matches("[a-zA-Z0-9_]{3,16}")){info="Ник: 3–16 символов A–Z, 0–9 или _";return;}
   if(list.stream().anyMatch(a->a.session.getUsername().equalsIgnoreCase(n))){info="Такой ник уже есть";return;}
   list.add(++locals,Identity.local(n));page=locals/3;save();clearAndInit();
  });

  button(x,y+128,296,"Назад",this::close);
 }
 public void renderBackground(DrawContext g,int mx,int my,float dt){
  Extra.wall(g);int x=width/2-148,y=height/2-73;
  Skin.card(g,x-10,y-10,316,166,Skin.tint(0x15151e,5));Skin.card(g,x,y+81,164,17,0xff292932);
 }
 public void render(DrawContext g,int x,int y,float dt){
  super.render(g,x,y,dt);int l=width/2-148,t=height/2-73;
  Extra.logo(g,l,t+3,1,Skin.accent);g.drawText(textRenderer,"§lМои аккаунты",l+17,t+5,Skin.accent,false);
  g.drawCenteredTextWithShadow(textRenderer,(page+1)+" / "+((list.size()+2)/3),l+249,t+5,-1);
  g.drawCenteredTextWithShadow(textRenderer,textRenderer.trimToWidth(info.isEmpty()?"Локальные ники для серверов без авторизации":info,294),width/2,t+108,0xffc7c7d4);
 }
 public void close(){client.setScreen(parent);}
}
