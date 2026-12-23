package focus;
import static focus.Focus.*;
import static focus.Skin.*;
import java.util.*;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.VideoMode;
import net.minecraft.text.Text;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
class Panel extends Screen{
 static final String[] shapes={"Обычный","Крест","Точка","Т-образный","Крест с точкой"};
 static final String[] sounds={"Выкл","Стрела","Аметист","Опыт","Наковальня","Уровень"};
 static final int white=0xfff4f2ff,muted=0xffaaa6c1,base=0xff201f2e,hover=0xff302d43;
 int tab,page,selected=-1,from,xx,yy;float shift;
 long opened=Market.now(),resetTime=-5000;
 float scale,ox,oy;DrawContext g;
 boolean editing,ringStyle;
 String info="",lastItem="",lastAmount="";
 TextFieldWidget item,amount;
 List<VideoMode> modes=new ArrayList<>();
 record Hit(int x,int y,int w,int h,Runnable fn){}
 List<Hit> hits=new ArrayList<>();
 IntConsumer slider;
 int group,filePage;boolean moving,shortcut;float gx,gy;
 String configName="",confirm="";List<String> files=List.of();TextFieldWidget field;
 Panel(int direct){super(Text.literal("focus-helper"));shortcut=direct==8;if(shortcut){group=2;tab=8;}else restore();}
 void restore(){
  group=Math.clamp(opt("menu.group",0),0,3);tab=Math.clamp(opt("menu.tab",-1),-1,21);
  ringStyle=opt("menu.style",0)==1;page=Math.max(0,opt("menu.page",0));from=Math.max(0,opt("menu.rows",0));
  if(tab>=0&&tab<20)group=Modules.group(tab);
 }
 void remember(){if(!shortcut){put("menu.group",group);put("menu.tab",tab);put("menu.style",ringStyle?1:0);put("menu.page",page);put("menu.rows",from);}}
 static boolean live(net.minecraft.client.MinecraftClient c){return c.currentScreen==null||c.currentScreen instanceof Panel p&&!p.editing;}
 static boolean sample(int i){return Tools.mc().currentScreen instanceof Panel p&&!p.editing&&p.tab==(i==6?7:14+i);}
 void place(float x,float y){
  float w=Math.max(0,width-450*scale),h=Math.max(0,height-294*scale);
  ox=Math.clamp(x,0f,w);oy=Math.clamp(y,0f,h);
  if(w>0)put("menu.x",Math.round(10000*ox/w));if(h>0)put("menu.y",Math.round(10000*oy/h));
  if(item!=null){item.setPosition(Math.round(ox+134*scale),Math.round(oy+117*scale)-4);amount.setPosition(Math.round(ox+323*scale),Math.round(oy+117*scale)-4);}
  if(field!=null)field.setPosition(Math.round(ox+134*scale),Math.round(oy+57*scale)-4);
 }
 void library(){
  card(g,126,45,196,24,field.isFocused()?hover:base);
  if(configName.isBlank()&&!field.isFocused())txt("Название конфига",134,53,muted);
  button(326,47,111,confirm.isEmpty()?"Сохранить":"Заменить?",true,()->{
   try{String n=configName.strip();
    if(java.nio.file.Files.exists(Library.file(n))&&!n.equals(confirm)){confirm=n;info="Повтори нажатие для замены";return;}
    Library.save(n);confirm="";files=Library.list();filePage=Math.max(0,files.indexOf(n)/5);info="Сохранено: "+n;
   }catch(Exception e){info="Имя: 1–32 буквы, цифры, пробел, _ или -";}
  });
  int pages=Math.max(1,(files.size()+4)/5);filePage=Math.min(filePage,pages-1);
  txt(info.isBlank()?"Снимок настроек, темы и цен текущего профиля":info,128,76,muted);
  for(int i=0;i<5&&filePage*5+i<files.size();i++){
   int y=93+i*26;String n=files.get(filePage*5+i);
   button(126,y,213,textRenderer.trimToWidth(n,198),false,()->field.setText(n));
   button(343,y,94,"Загрузить",false,()->{
    try{Library.load(n);Skin.refresh();field.setText(n);lastItem=lastAmount="";info="Загружено: "+n;}
    catch(Exception e){info="Не удалось загрузить конфиг";}
   });
  }
  if(files.isEmpty())center("Сохранённых конфигов пока нет",282,139,muted);
  button(126,235,74,"Назад",false,()->filePage=Math.max(0,filePage-1));center((filePage+1)+" / "+pages,282,241,muted);
  button(363,235,74,"Далее",false,()->filePage=Math.min(pages-1,filePage+1));
 }
 void groupList(){
  int j=0;
  for(int id:Modules.members[group]){
   int y=46+j++*31;boolean b=Modules.active(id);
   card(g,126,y,311,27,over(126,y,311,27)?hover:base);
   round(g,136,y+6,15,15,4,b?accent:0xff484459);
   if(b){
    for(int k=0;k<4;k++)g.fill(139+k,y+13+k,141+k,y+15+k,0xff181523);
    for(int k=0;k<7;k++)g.fill(142+k,y+16-k,144+k,y+18-k,0xff181523);
   }
   txt(Modules.names[id],161,y+9,b?white:muted);
   hit(126,y,32,27,()->Modules.flip(id));hit(158,y,279,27,()->show(id));
   int c=over(401,y,36,27)?accent:muted;
   for(int k=0;k<8;k++){double a=Math.PI*k/4;int u=419+(int)Math.round(6*Math.cos(a)),w=y+13+(int)Math.round(6*Math.sin(a));g.fill(u-1,w-1,u+2,w+2,c);}
   round(g,414,y+8,11,11,5,c);round(g,417,y+11,5,5,2,base);
  }
  txt("Галочка — вкл/выкл    •    Зажми Alt для обзора",130,267,muted);
 }
 void side(){
  for(int j=0;j<4;j++){
   int i=j,y=49+j*29;boolean sel=group==j&&tab<20;
   if(sel||over(7,y,99,25))card(g,7,y,99,25,sel?Skin.tint(0x16161f,19):hover);
   if(sel)round(g,9,y+6,3,13,1,accent);
   txt(Modules.groups[j],17,y+8,sel?accent:muted);txt(""+Modules.members[j].length,92,y+8,muted);
   hit(7,y,99,25,()->{group=i;show(-1);});
  }
  g.fill(12,172,101,173,0xff393644);
  button(9,184,95,"Конфиги",tab==20,()->show(20));
  button(9,209,95,"Оформление",tab==21,()->show(21));
  button(9,234,95,"Двигать HUD",false,()->{editing=true;clearAndInit();});
  txt("Профиль "+profile,16,268,accent);
  if(tab>=0){button(125,11,22,"‹",false,()->show(-1));txt("§l"+Modules.names[tab],154,17,white);}
  else txt("§l"+Modules.groups[group],127,17,white);
 }
 void widget(int i){
  toggle(0,"Показывать панель","widget"+i,1);
  option(1,"По горизонтали, %","x"+i,Tools.xs[i],0,100,null);
  option(2,"По вертикали, %","y"+i,Tools.ys[i],0,100,null);
  toggle(3,"Фон панели","bg"+i,1);
  if(i==2||i==3)option(4,"Порог брони, %","threshold"+i,opt("threshold",20),1,100,null);
  if(i==5)button(126,y(4),311,"Сбросить сумму продаж",false,Tools::reset);
  button(126,y(6),311,"Расставить мышкой",true,()->{editing=true;clearAndInit();});
 }
 void appearance(){
  for(int i=0;i<6;i++){
   int n=i,x=126+i%2*157,y=48+i/2*38;
   card(g,x,y,154,33,over(x,y,154,33)?hover:base);
   round(g,x+9,y+9,15,15,7,Skin.themes[i]);txt(Skin.themeNames[i],x+34,y+12,white);
   if(opt("theme",0)==i)g.fill(x+7,y+30,x+147,y+32,accent);
   hit(x,y,154,33,()->{put("theme",n);Skin.refresh();});
  }
  toggle(5,"Анимации","animation",1);option(6,"Затемнение игры, %","dim",12,0,85,null);
  button(126,y(7),311,"Вернуть окно в центр",false,()->place((width-450*scale)/2,(height-294*scale)/2));
  txt("Перетаскивай окно за верхнюю полосу.",130,y(8)+6,muted);
 }

 protected void init(){
  scale=Math.min(1.25f,Math.min((width-8)/500f,(height-8)/330f));
  moving=false;field=null;item=amount=null;
  place((width-450*scale)*Math.clamp(opt("menu.x",5000),0,10000)/10000f,(height-294*scale)*Math.clamp(opt("menu.y",5000),0,10000)/10000f);
  if(tab==20&&!editing){files=Library.list();field=input(134,57,180,configName,"Конфиг");field.setMaxLength(32);field.setChangedListener(s->{configName=s;confirm="";});}
  item=amount=null;hits.clear();slider=null;
  if(editing)return;
  if(tab==6){
   var hand=client.player.getMainHandStack();
   if(lastItem.isEmpty()&&!hand.isEmpty()){lastItem=Tools.id(hand);lastAmount=""+Tools.limit(hand);}
   item=input(134,117,178,lastItem,"ID предмета");amount=input(323,117,104,lastAmount,"Цена");
   item.setChangedListener(s->lastItem=s);amount.setChangedListener(s->lastAmount=s);
  }
  if(tab==8)Market.refresh(true,false);
  if(tab==9){
   var window=client.getWindow();var monitor=window.getMonitor();modes.clear();
   if(monitor!=null)for(int j=0;j<monitor.getVideoModeCount();j++){
    var m=monitor.getVideoMode(j);
    if(m.getWidth()>=800&&m.getHeight()>=600&&(window.isFullscreen()||modes.stream().noneMatch(n->n.getWidth()==m.getWidth()&&n.getHeight()==m.getHeight())))modes.add(m);
   }
   selected=0;
   for(int j=0;j<modes.size();j++)if(modes.get(j).getWidth()==window.getWidth()&&modes.get(j).getHeight()==window.getHeight())selected=j;
  }
 }
 TextFieldWidget input(int x,int y,int w,String value,String title){
  var field=addDrawableChild(new TextFieldWidget(textRenderer,Math.round(ox+x*scale),Math.round(oy+y*scale)-4,Math.round(w*scale),11,Text.literal(title)));
  field.setDrawsBackground(false);field.setTextShadow(false);field.setEditableColor(white);field.setMaxLength(120);field.setText(value);return field;
 }
 void show(int i){shortcut=false;tab=i;if(i>=0&&i<20)group=Modules.group(i);remember();info="";opened=Market.now();resetTime=-5000;clearAndInit();}
 boolean over(int x,int y,int w,int h){return xx>=x&&xx<x+w&&yy>=y&&yy<y+h;}
 void hit(int x,int y,int w,int h,Runnable fn){hits.add(new Hit(x,y,w,h,fn));}
 void txt(String s,int x,int y,int col){g.drawText(textRenderer,s,x,y,col,false);}
 void center(String s,int x,int y,int col){txt(s,x-textRenderer.getWidth(s)/2,y,col);}
 void button(int x,int y,int w,String s,boolean active,Runnable fn){
  boolean hot=over(x,y,w,20);
  card(g,x,y,w,20,active?(hot?0xffd5c4ff:accent):hot?hover:base);
  center(s,x+w/2,y+6,active?0xff1a1529:white);
  hit(x,y,w,20,fn);
 }
 void toggleAt(int x,int y,int w,String title,boolean b,Runnable fn){
  card(g,x,y,w,21,over(x,y,w,21)?hover:base);
  txt(title,x+8,y+6,white);
  round(g,x+w-31,y+5,23,11,5,b?accent:0xff48465b);
  round(g,x+w-(b?17:29),y+7,7,7,3,b?0xff211631:white);
  hit(x,y,w,21,fn);
 }
 int y(int n){return 45+24*n;}
 void toggle(int n,String name,String key,int def){
  boolean b=opt(key,def)>0;toggleAt(126,y(n),311,name,b,()->put(key,b?0:1));
 }
 void pick(int n,String title,int value,int low,int high,String[] choices,IntConsumer change){
  int y=y(n);
  card(g,126,y,311,21,over(126,y,311,21)?0xff262438:base);
  txt(title,134,y+6,white);
  if(choices!=null){
   String s=choices[value];
   if(choices==names)round(g,289,y+7,7,7,3,colors[value]);
   center(s,363,y+6,accent);
   center("‹",303,y+6,white);center("›",425,y+6,white);
   hit(283,y,34,21,()->change.accept(value==low?high:value-1));
   hit(317,y,120,21,()->change.accept(value==high?low:value+1));
  }else{
   int knob=310+(int)(78f*(value-low)/(high-low));
   center("−",298,y+6,muted);center("+",426,y+6,muted);
   round(g,310,y+9,78,3,1,0xff484459);round(g,310,y+9,knob-310,3,1,accent);
   round(g,knob-3,y+7,7,7,3,white);center(""+value,407,y+6,accent);
   hit(285,y,21,21,()->change.accept(Math.max(low,value-1)));
   hit(417,y,20,21,()->change.accept(Math.min(high,value+1)));
   hit(306,y,89,21,()->{slider=mouse->change.accept(Math.clamp(low+Math.round((mouse-310)*(high-low)/78f),low,high));slider.accept(xx);});
  }
 }
 void option(int n,String name,String key,int def,int low,int high,String[] choices){
  pick(n,name,Math.clamp(opt(key,def),low,high),low,high,choices,z->put(key,z));
 }
 void setting(int n,int i,String title){
  if(max[i]==1)toggleAt(126,y(n),311,title,v[i]>0,()->v[i]=1-v[i]);
  else pick(n,title,v[i],min(i),max[i],i==28?Holy.ratios:max[i]==7?names:null,z->v[i]=z);
 }
 void list(int... indices){for(int j=0;j<indices.length;j++)setting(j,indices[j],label[indices[j]]);}
 void layout(){
  round(g,0,3,450,291,12,0x9907050d);
  round(g,0,0,450,291,12,Skin.tint(0x101018,4));
  round(g,0,0,113,291,12,Skin.tint(0x11111a,9));g.fill(99,0,113,291,Skin.tint(0x11111a,9));
  round(g,12,13,16,16,5,accent);txt("§lf",18,17,0xff20172c);txt("§lfocus-helper",34,17,white);
  side();
  txt("Профиль",282,17,muted);
  for(int j=1;j<=3;j++){int n=j;button(307+23*j,11,20,""+j,profile==j,()->{remember();changeProfile(n);Skin.refresh();lastItem=lastAmount="";shortcut=false;restore();show(tab);});}
  button(417,11,20,"×",false,this::close);
  g.fill(126,37,437,38,0xff302e41);
  if(tab==-1){groupList();return;}switch(tab){case 20->library();case 21->appearance();case 14,15,16,17,18,19->widget(tab-14);
   case 0->{
    setting(0,0,"Показывать HUD");
    for(int j=0;j<6;j++){int i=j;String k="widget"+i;toggleAt(126+(i%2)*157,y(1+i/2),154,Tools.titles[i],Tools.on(k),()->put(k,Tools.on(k)?0:1));}
    option(4,"Порог брони, %","threshold",20,1,100,null);
    toggle(5,"Анимации меню","animation",1);
    button(126,y(6),311,"Переместить панели",true,()->{editing=true;clearAndInit();});
    txt("В чате можно двигать даже скрытые панели.",130,y(7)+6,muted);
    button(126,y(8),311,Market.now()-resetTime<3000?"Подтвердить сброс":"Сбросить настройки профиля",false,()->{
     if(Market.now()-resetTime<3000){v=defaults.clone();prefs.keySet().removeIf(k->!k.toString().startsWith("price."));resetTime=-5000;Skin.refresh();}else resetTime=Market.now();
    });
   }
   case 1->{
    option(0,"Форма","shape",0,0,4,shapes);option(1,"Цвет","ink",4,0,7,names);
    option(2,"Длина","length",5,1,20,null);option(3,"Толщина","weight",1,1,6,null);option(4,"Зазор","gap",2,0,12,null);
    card(g,126,169,311,92,base);txt("Предпросмотр",136,178,muted);
    if(opt("shape",0)==0){g.fill(275,217,290,218,white);g.fill(282,210,283,225,white);}else Tools.cross(g,282,217);
   }
   case 2->{list(1,2,3,4,5,6,7);setting(7,16,"Поиск цели, м");setting(8,12,"Заряд удара");}
   case 3->{list(8,9,10,11,13,14,15,17);toggle(8,"Показывать данные цели","module.3",1);}
   case 4->{list(18,19,20);toggle(3,"Индикаторы невидимости","module.4",1);txt("Частицы отмечают блок под игроком.",130,y(4),muted);}
   case 5->{
    option(0,"Звук попадания","sound",1,0,5,sounds);option(1,"Громкость / 10","volume",5,0,10,null);option(2,"Высота / 10","pitch",10,5,20,null);
    button(126,y(4),311,"Прослушать",true,Tools::play);
   }
   case 6->trade();
   case 7->{setting(0,22,"Панель HolyWorld");setting(1,26,"Количество ивентов");setting(2,27,"Курс коина");setting(3,23,"По горизонтали, %");setting(4,24,"По вертикали, %");setting(5,25,"Масштаб / 10");button(126,y(7),311,"Открыть ивенты",true,()->show(8));}
   case 8->events();
   case 9->display();
   case 10->{
    option(0,"Вид борда","board",1,0,2,new String[]{"Стандартный","focus-helper","Скрыть"});
    option(1,"Масштаб / 10","boardScale",10,5,20,null);
    option(2,"Непрозрачность, %","opacity",75,0,100,null);
    option(3,"Скругление","corners",6,0,12,null);
    option(4,"Отступ внутри","padding",6,2,15,null);
    option(5,"Межстрочный отступ","spacing",2,0,8,null);
    option(6,"Цвет линии","stripe",5,0,7,names);
    dual(7,"Заголовок","header",1,"Разделитель","divider",1);
    dual(8,"Цифры справа","numbers",1,"Тень текста","shadow",0);
   }
   case 11->rows();case 12->ground();case 13->shaking();
  }
  txt(tab==12?"Размер меняет только рисунок, не дальность удара":tab==10||tab==11?"Перетащи борд в чате • изменения только у тебя":"Зажми левый Alt для обзора   •   Esc — закрыть",128,273,muted);
 }
 void dual(int n,String a,String k,int d,String b,String l,int e){
  toggleAt(126,y(n),154,a,opt(k,d)>0,()->put(k,1-opt(k,d)));
  toggleAt(283,y(n),154,b,opt(l,e)>0,()->put(l,1-opt(l,e)));
 }
 void shaking(){
  for(int i=0;i<Shake.keys.length;i++)option(i,Shake.labels[i]+", %",Shake.key(i),100,0,100,null);
  button(126,y(5),153,"Без тряски",true,()->Shake.preset(0,0));
  button(283,y(5),154,"Мягко",false,()->Shake.preset(20,35));
  button(126,y(6),311,"Вернуть настройки Minecraft",false,()->Shake.preset(100,100));
  toggle(7,"Применять регулировку","module.13",1);

  if(!client.options.getBobView().getValue())txt("Покачивание при ходьбе выключено в игре.",131,y(8)+11,accent);
 }
 void ground(){
  button(126,y(0),151,"Игроки",!ringStyle,()->ringStyle=false);
  button(281,y(0),156,"Отрисовка",ringStyle,()->ringStyle=true);
  if(!ringStyle){
   toggle(1,"Круги под игроками","ground.enabled",1);
   dual(2,"Свой круг","ground.self",1,"Другие игроки","ground.others",1);
   option(3,"Сравнивать","ground.pairs",0,0,1,new String[]{"Со мной","Все пары"});
   option(4,"Дальность показа, м","ground.distance",16,3,64,null);
   option(5,"Лимит игроков","ground.limit",12,1,48,null);
   toggle(6,"Только на земле","ground.grounded",0);
   txt("Свой круг меняет цвет, если есть хотя бы",133,y(7)+3,muted);
   txt("один соперник в зоне взаимного удара.",133,y(7)+16,muted);
  }else{
   option(1,"В зоне удара","ground.good",0,0,7,names);
   option(2,"Вне зоны","ground.bad",1,0,7,names);
   option(3,"Линия","ground.style",0,0,2,new String[]{"Сплошная","Пунктир","Двойная"});
   option(4,"Радиус, % от дальности","ground.size",100,10,150,null);
   option(5,"Толщина, 0,1 пикс.","ground.width",20,5,80,null);
   option(6,"Непрозрачность, %","ground.opacity",86,5,100,null);
   option(7,"Высота, см","ground.lift",4,1,60,null);
   option(8,"Сегменты","ground.quality",2,0,4,new String[]{"32","64","96","144","192"});
  }
 }
 void rows(){
  dual(0,"Без пустых строк","compact",0,"Фильтр строк","module.11",1);
  var list=Board.rows(Board.current());
  int pages=Math.max(1,(list.size()+5)/6);from=Math.min(from,pages-1);
  if(list.isEmpty())txt("На этом сервере сейчас нет борда.",134,y(2),muted);
  for(int j=0;j<6&&from*6+j<list.size();j++){
   int i=from*6+j;String s=list.get(i).name().getString().replaceAll("§.","").strip();
   String k="line"+i;toggleAt(126,y(j+1),311,(i+1)+"   "+textRenderer.trimToWidth(s.isBlank()?"Пустая строка":s,235),Tools.on(k),()->put(k,Tools.on(k)?0:1));
  }
  button(126,y(7),70,"Назад",false,()->from=Math.max(0,from-1));center((from+1)+" / "+pages,282,y(7)+6,muted);
  button(367,y(7),70,"Далее",false,()->from=Math.min(pages-1,from+1));
  txt("Скрытие по номеру строки • настройка для профиля",128,y(8)+5,muted);
 }
 void trade(){
  toggle(0,"Выгодные лоты","deals",1);setting(1,21,"Коины в подсказках");
  txt("ID предмета",130,95,muted);txt("Цена за штуку, $",320,95,muted);
  card(g,126,107,190,21,item.isFocused()?hover:base);card(g,319,107,118,21,amount.isFocused()?hover:base);
  button(126,135,152,"Взять из руки",false,()->{var hand=client.player.getMainHandStack();if(!hand.isEmpty()){item.setText(Tools.id(hand));amount.setText(""+Tools.limit(hand));}});
  button(282,135,155,"Сохранить цену",true,()->{
   try{var id=Identifier.of(item.getText().trim());long n=Long.parseLong(amount.getText().replace(" ",""));
    if(n<0||!Registries.ITEM.containsId(id)||id.toString().equals("minecraft:air"))throw new IllegalArgumentException();
    if(n==0)prefs.remove("price."+id);else prefs.setProperty("price."+id,""+n);
    config(true);info=n==0?"Порог удалён":"Сохранено: "+Market.fmt(n)+" $ / шт.";
   }catch(Exception e){info="Проверь ID и целую цену в $";}
  });
  txt(info.isEmpty()?"0 — удалить порог для этого типа предмета":info,130,165,muted);
  toggle(6,"Применять правила аукциона","module.6",1);
  txt("Продажи: "+Tools.sales+"   "+Market.fmt(Tools.money)+" $",130,213,white);
  button(126,231,311,"Обнулить продажи за сессию",false,Tools::reset);
 }
 void events(){
  var rows=Market.rows;int pages=Math.max(1,(rows.size()+6)/7);page=Math.min(page,pages-1);
  txt(Market.status,130,49,accent);toggleAt(282,45,155,"Счётчик HUD",v[26]>0,()->Modules.flip(8));
  for(int i=0;i<7&&page*7+i<rows.size();i++){
   int top=y(i+1);card(g,126,top,311,21,base);
   txt(textRenderer.trimToWidth(rows.get(page*7+i),295),133,top+6,accent);
  }
  button(126,y(8),70,"Назад",false,()->page=Math.max(0,page-1));center((page+1)+" / "+pages,282,y(8)+6,muted);
  button(367,y(8),70,"Далее",false,()->page=Math.min(pages-1,page+1));
 }
 void display(){
  setting(0,28,"Пропорции мира");
  var window=client.getWindow();
  int[] widths={1024,1280,1280,1600,1920},heights={768,720,960,900,1080};
  var mode=modes.isEmpty()?null:modes.get(selected);
  if(mode!=null||!window.isFullscreen()){
   int count=modes.isEmpty()?widths.length:modes.size();
   int w=mode==null?widths[selected]:mode.getWidth(),h=mode==null?heights[selected]:mode.getHeight();
   button(126,y(2),28,"‹",false,()->selected=Math.floorMod(selected-1,count));
   button(158,y(2),247,w+" × "+h+(window.isFullscreen()?" • "+mode.getRefreshRate()+" Гц":""),false,()->selected=(selected+1)%count);
   button(409,y(2),28,"›",false,()->selected=(selected+1)%count);
   button(126,y(3),311,window.isFullscreen()?"Применить на весь экран":"Применить размер окна",true,()->{
    if(window.isFullscreen()&&mode!=null){window.setFullscreenVideoMode(Optional.of(mode));window.applyFullscreenVideoMode();}
    else window.setWindowedSize(w,h);
   });
  }
  button(126,y(5),311,"Вернуть обычные пропорции",false,()->v[28]=0);
  txt("F11 — переключить полноэкранный режим",130,y(7),muted);
 }
 public void renderBackground(DrawContext g,int x,int y,float dt){}
 public void render(DrawContext ctx,int mx,int my,float dt){
  g=ctx;
  if(editing){
   ctx.fill(0,0,width,height,0x55203240);Move.paint(ctx,mx,my,true);
   ctx.drawCenteredTextWithShadow(textRenderer,"Перетащи панели • Esc — сохранить",width/2,height-14,white);return;
  }
  if(net.minecraft.client.util.InputUtil.isKeyPressed(client.getWindow(),342)){hits.clear();moving=false;slider=null;return;}
  if(moving||slider!=null){if(org.lwjgl.glfw.GLFW.glfwGetMouseButton(client.getWindow().getHandle(),0)==0){moving=false;slider=null;}else if(moving)place(mx-gx,my-gy);else slider.accept((int)((mx-ox)/scale));}
  hits.clear();g.fill(0,0,width,height,(Math.clamp(opt("dim",12),0,85)*255/100<<24)|0x080711);
  float t=Tools.on("animation")?Math.clamp((Market.now()-opened)/170f,0f,1f):1;
  float lift=tab==6||tab==20||moving?0:8*(1-t)*(1-t);
  shift=lift;xx=(int)((mx-ox)/scale);yy=(int)((my-oy)/scale-lift);
  var m=g.getMatrices();m.pushMatrix();m.translate(ox,oy);m.scale(scale,scale);m.translate(0f,lift);
  layout();m.popMatrix();
  if(tab==20)field.render(ctx,mx,my,dt);if(tab==6){item.render(ctx,mx,my,dt);amount.render(ctx,mx,my,dt);}
 }
 public boolean mouseClicked(Click click,boolean twice){
  if(editing)return Move.start(click);
  if(click.button()!=0||net.minecraft.client.util.InputUtil.isKeyPressed(client.getWindow(),342))return false;
  int x=(int)((click.x()-ox)/scale),y=(int)((click.y()-oy)/scale-shift);
  for(var h:hits)if(x>=h.x&&x<h.x+h.w&&y>=h.y&&y<h.y+h.h){h.fn.run();return true;}
  if(x>=0&&x<450&&y>=0&&y<37){moving=true;gx=(float)click.x()-ox;gy=(float)click.y()-oy;return true;}return super.mouseClicked(click,twice);
 }
 public boolean mouseDragged(Click click,double dx,double dy){
  if(editing)return Move.motion(click,false);
  if(moving){place((float)click.x()-gx,(float)click.y()-gy);return true;}if(slider!=null){slider.accept((int)((click.x()-ox)/scale));return true;}
  return super.mouseDragged(click,dx,dy);
 }
 public boolean mouseReleased(Click click){
  if(moving){moving=false;return true;}slider=null;if(editing)return Move.motion(click,true);return super.mouseReleased(click);
 }
 public void close(){Move.leave();remember();config(true);if(editing){editing=false;show(tab);}else client.setScreen(null);}
 public void removed(){Move.leave();remember();config(true);}
 public boolean shouldPause(){return false;}
}






