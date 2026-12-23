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
 static String app="";
 static int locals;
 final Screen parent;int page;String info="";TextFieldWidget nick,appField;
 MicrosoftLogin login;
 static void register(){
  ScreenEvents.AFTER_INIT.register((c,s,w,h)->{
   if(s instanceof TitleScreen&&c.world==null&&!c.isDemo())Screens.getButtons(s).add(ButtonWidget.builder(Text.literal("Аккаунты"),b->c.setScreen(new Accounts(s))).dimensions(w-100,7,93,20).build());
  });
 }
 Accounts(Screen p){super(Text.literal("focus-helper • Аккаунты"));parent=p;}
 static void read(){
  var data=new Properties();
  if(Files.isRegularFile(path))try(var in=Files.newInputStream(path)){
   data.load(in);app=data.getProperty("app","");
   for(String n:data.getProperty("local","").split(","))if(n.matches("[a-zA-Z0-9_]{3,16}")){list.add(Identity.local(n));locals++;}
  }catch(Exception ignored){}
 }
 void save(){
  var data=new Properties();data.setProperty("app",app);
  data.setProperty("local",String.join(",",list.subList(1,locals+1).stream().map(a->a.session.getUsername()).toList()));
  try(var out=Files.newOutputStream(path)){data.store(out,"focus-helper • local names and public app id");}catch(Exception e){info="Не удалось сохранить список";}
 }
 void button(int x,int y,int w,String label,Runnable run){addDrawableChild(ButtonWidget.builder(Text.literal(label),b->run.run()).dimensions(x,y,w,17).build());}
 protected void init(){
  if(list.isEmpty()){list.add(Identity.original(client));read();}
  int x=width/2-148,y=height/2-112;
  page=Math.clamp(page,0,(list.size()-1)/3);
  for(int j=0;j<3&&page*3+j<list.size();j++){
   int i=page*3+j;var a=list.get(i);boolean active=a.session==client.getSession();
   String label=(active?"§a✓ ":"")+(i==0?"Лаунчер":i<=locals?"Локальный":"Microsoft")+" · "+a.session.getUsername();
   button(x,y+21+j*19,active||i==0?296:268,label,()->{
    if(active)return;
    if(a.expires<System.currentTimeMillis()){info="Сессия истекла. Войди снова.";return;}
    try{a.activate(client);client.setScreen(new TitleScreen());}catch(Exception e){info="Не удалось переключить профиль";}
   });
   if(!active&&i>0)button(x+271,y+21+j*19,25,"×",()->{list.remove(i);if(i<=locals)locals--;save();clearAndInit();});
  }
  button(x+203,y,20,"‹",()->{page--;clearAndInit();});button(x+276,y,20,"›",()->{page++;clearAndInit();});
  nick=addDrawableChild(new TextFieldWidget(textRenderer,x,y+81,164,17,Text.literal("Ник")));
  nick.setPlaceholder(Text.literal("Локальный ник"));nick.setMaxLength(16);
  button(x+168,y+81,128,"Добавить ник",()->{
   String n=nick.getText().strip();if(!n.matches("[a-zA-Z0-9_]{3,16}")){info="Ник: 3–16 символов A–Z, 0–9 или _";return;}
   if(list.stream().anyMatch(a->a.session.getUsername().equalsIgnoreCase(n))){info="Такой ник уже есть";return;}
   list.add(++locals,Identity.local(n));page=locals/3;save();clearAndInit();
  });
  appField=addDrawableChild(new TextFieldWidget(textRenderer,x,y+115,296,17,Text.literal("Client ID")));
  appField.setMaxLength(36);appField.setText(app);appField.setPlaceholder(Text.literal("Client ID приложения Microsoft"));
  button(x,y+136,146,login==null?"Войти в Microsoft":"Отменить вход",()->{
   if(login!=null){login.cancelled=true;login=null;info="Вход отменён";clearAndInit();return;}
   try{app=UUID.fromString(appField.getText().strip()).toString();}catch(Exception e){info="Укажи Client ID своего приложения";return;}
   save();login=new MicrosoftLogin();login.begin(client,app);clearAndInit();
  });
  button(x+150,y+136,146,"Открыть Microsoft",()->Util.getOperatingSystem().open("https://www.microsoft.com/devicelogin"));
  button(x,y+205,296,"Назад",this::close);
 }
 public void tick(){
  if(login==null||!login.done)return;
  var a=login.result;info=login.status;login=null;
  if(a!=null){
   int i=locals+1;
   while(i<list.size()&&!Objects.equals(list.get(i).session.getUuidOrNull(),a.session.getUuidOrNull()))i++;
   if(i==list.size())list.add(a);else list.set(i,a);page=i/3;
  }clearAndInit();
 }
 public void render(DrawContext g,int x,int y,float dt){
  int l=width/2-148,t=height/2-112;
  Skin.round(g,l-7,t-5,310,232,8,0xf5151424);
  super.render(g,x,y,dt);
  g.drawText(textRenderer,"§lfocus-helper  /  Аккаунты",l,t+5,Skin.accent,false);
  g.drawCenteredTextWithShadow(textRenderer,(page+1)+" / "+((list.size()+2)/3),l+249,t+5,-1);
  g.drawText(textRenderer,"Microsoft • публичный Client ID",l,t+103,Skin.accent,false);
  g.drawCenteredTextWithShadow(textRenderer,textRenderer.trimToWidth(login==null?info:login.status,295),width/2,t+159,-1);
  g.drawCenteredTextWithShadow(textRenderer,login==null?"Вход Microsoft действует до выхода из игры":login.code,width/2,t+174,Skin.accent);
  g.drawCenteredTextWithShadow(textRenderer,"Локальный ник не даёт лицензии Minecraft.",width/2,t+189,0xffb5adc9);
 }
 public void removed(){if(login!=null)login.cancelled=true;}
 public void close(){client.setScreen(parent);}
}

