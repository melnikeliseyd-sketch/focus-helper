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
 static final int white=0xfff4f2ff,muted=0xffadadb9; int surface,base=0xff201f2e,hover=0xff302d43;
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
  group=Math.clamp(opt("menu.group",0),0,4);tab=Math.clamp(opt("menu.tab",22),-1,39);if(tab==27)tab=22;
  ringStyle=opt("menu.style",0)==1;page=Math.max(0,opt("menu.page",0));from=Math.max(0,opt("menu.rows",0));
  if((tab>=0&&tab<20||tab>=28&&tab<=38))group=Modules.group(tab);
 }
 void remember(){if(!shortcut&&tab!=27){put("menu.group",group);put("menu.tab",tab);put("menu.style",ringStyle?1:0);put("menu.page",page);put("menu.rows",from);}}
 static boolean live(net.minecraft.client.MinecraftClient c){return c.currentScreen==null||c.currentScreen instanceof Panel p&&!p.editing;}
 static boolean sample(int i){return Tools.mc().currentScreen instanceof Panel p&&!p.editing&&p.tab==(i==6?7:14+i);}
 void place(float x,float y){
  float w=Math.max(0,width-450*scale),h=Math.max(0,height-294*scale);
  ox=Math.clamp(x,0f,w);oy=Math.clamp(y,0f,h);
  if(w>0)put("menu.x",Math.round(10000*ox/w));if(h>0)put("menu.y",Math.round(10000*oy/h));
  if(item!=null){item.setPosition(Math.round(ox+134*scale),Math.round(oy+117*scale)-4);amount.setPosition(Math.round(ox+323*scale),Math.round(oy+117*scale)-4);}
  if(friendBox!=null){friendBox.setPosition(Math.round(ox+73*scale),Math.round(oy+95*scale)-4);configBox.setPosition(Math.round(ox+269*scale),Math.round(oy+95*scale)-4);}
  if(tab==37&&field!=null)field.setPosition(Math.round(ox+134*scale),Math.round(oy+108*scale)-4);else if(tab>=25&&tab<=27&&field!=null)field.setPosition(Math.round(ox+63*scale),Math.round(oy+83*scale)-4);else if(tab==23&&field!=null)field.setPosition(Math.round(ox+63*scale),Math.round(oy+60*scale)-4);else if(field!=null)field.setPosition(Math.round(ox+134*scale),Math.round(oy+57*scale)-4);
 }
 void library(){
  card(g,126,45,196,24,field.isFocused()?hover:base);
  if(configName.isBlank()&&!field.isFocused())txt("Название конфига",134,53,muted);
  button(326,47,111,confirm.isEmpty()?"Сохранить":"Заменить?",true,()->{
   try{String n=configName.strip();
    if(java.nio.file.Files.exists(Library.file(n))&&!n.equals(confirm)){confirm=n;info="Повтори нажатие для замены";return;}
    Library.save(n);prefs.setProperty("menu.lastConfig",n);confirm="";files=Library.list();filePage=Math.max(0,files.indexOf(n)/5);info="Сохранено: "+n;
   }catch(Exception e){info="Имя: 1–32 буквы, цифры, пробел, _ или -";}
  });
  int pages=Math.max(1,(files.size()+4)/5);filePage=Math.min(filePage,pages-1);
  txt(info.isBlank()?"Снимок настроек, темы и цен текущего профиля":info,128,76,muted);
  for(int i=0;i<5&&filePage*5+i<files.size();i++){
   int y=93+i*26;String n=files.get(filePage*5+i);
   button(126,y,213,textRenderer.trimToWidth(n,198),false,()->field.setText(n));
   button(343,y,94,"Загрузить",false,()->{
    try{Library.load(n);prefs.setProperty("menu.lastConfig",n);Skin.refresh();field.setText(n);lastItem=lastAmount="";info="Загружено: "+n;}
    catch(Exception e){info="Не удалось загрузить конфиг";}
   });
  }
  if(files.isEmpty())center("Сохранённых конфигов пока нет",282,139,muted);
  button(126,235,74,"Назад",false,()->filePage=Math.max(0,filePage-1));center((filePage+1)+" / "+pages,282,241,muted);
  button(363,235,74,"Далее",false,()->filePage=Math.min(pages-1,filePage+1));
 }
 String query="",tip="";
 int resultPage,tipY;
 static final String[] nav={"Главная","Бой","Панели HUD","HolyWorld","Камера","Конфиги","Оформление","Двигать HUD","Поиск","Бинды","Дополнения"};
 static final int[][] icons={
 {16,40,68,130,257,130,130,186,170,170,238},
 {16,124,146,273,341,273,146,124,16},
 {511,257,257,511,273,273,273,273,511},
 {16,56,40,198,257,198,40,56,16},
 {0,252,132,135,133,135,132,252,0},
 {224,288,511,257,257,257,257,257,511},
 {16,84,56,455,455,56,84,16,0},
 {16,56,16,146,511,146,16,56,16},
 {120,132,258,258,258,132,122,4,2},
 {0,511,257,341,257,381,257,511,0},{56,68,130,273,313,273,130,68,56}
 };
 void icon(int i,int x,int y,int c){
  if(i==0){Extra.logo(g,x-5,y-5,1,c);return;}
  if(i==1){
   for(int a=-6;a<=6;a++){int h=(int)Math.round(4*Math.sqrt(1-a*a/36.));g.fill(x+a,y-h,x+a+1,y-h+1,c);g.fill(x+a,y+h,x+a+1,y+h+1,c);}
   round(g,x-2,y-2,5,5,2,c);round(g,x-1,y-1,3,3,1,0xff1a1b24);return;
  }
  if(i==4){g.fill(x-6,y-5,x+7,y-4,c);g.fill(x-6,y+3,x+7,y+4,c);g.fill(x-6,y-4,x-5,y+3,c);g.fill(x+6,y-4,x+7,y+3,c);g.fill(x,y+4,x+1,y+6,c);g.fill(x-3,y+6,x+4,y+7,c);return;}
  int[] rows=icons[i];
  for(int r=0;r<rows.length;r++)for(int k=0;k<9;k++)if((rows[r]&(256>>k))!=0)g.fill(x+k-4,y+r-4,x+k-3,y+r-3,c);
 }
 void navButton(int i,int x,int y,boolean active,Runnable action){
  boolean hot=over(x-13,y-13,26,26);
  if(active||hot||i==0||i==8)frame(x-11,y-11,23,23,hot?hover:base,active?accent:0x33ffffff);
  icon(i,x,y,active||hot?accent:muted);hit(x-13,y-13,26,26,action);
  if(hot&&opt("ui.tips",1)>0){tip=nav[i];tipY=y;}
 }
 void side(){
  tip="";
  navButton(0,21,19,tab==22,()->show(22));
  navButton(8,62,19,tab==23,()->show(23));
  for(int j=0;j<4;j++){int n=j;navButton(j+1,21,54+27*j,(tab<20||tab>=28&&tab<=38)&&group==j,()->{group=n;show(-1);});}
  navButton(10,21,162,group==4&&(tab==-1||tab>=29&&tab<=38),()->{group=4;show(-1);});
  navButton(9,21,189,tab==26,()->show(26));
  navButton(5,21,216,tab==20,()->show(20));
  navButton(6,21,243,tab==21||tab==24,()->show(21));
  navButton(7,21,270,false,()->{editing=true;clearAndInit();});
  String title=switch(tab){case -1->Modules.groups[group];case 22->"Главная";case 23->"Поиск функций";case 24->"Свой стиль";case 25->"Друзья";case 26->"Бинды";case 27->"Точка Xaero";case 39->"Детали стиля";default->Modules.name(tab);};
  frame(82,8,Math.min(128,textRenderer.getWidth("§l"+title)+14),22,base,0x25ffffff);txt("§l"+textRenderer.trimToWidth(title,104),89,15,white);
  if((tab>=0&&tab<20||tab>=28&&tab<=38)||tab==24)button(53,47,63,"‹ Назад",false,()->show(tab==24?21:-1));
  if((tab>=0&&tab<20||tab>=28&&tab<=38)){
   int j=0;
   for(int id:Modules.members[group])button(53,74+25*j++,63,textRenderer.trimToWidth(Modules.name(id),55),id==tab,()->show(id));
  }
  if(tab==20||tab==21||tab==24||tab==39){
   button(53,81,63,"Темы",tab==21,()->show(21));
   button(53,107,63,"Стиль",tab==24,()->show(24));
   button(53,159,63,"Детали",tab==39,()->show(39));
   button(53,133,63,"Конфиги",tab==20,()->show(20));
  }
 }
 void module(int id,int x,int y,int h){
  boolean on=Modules.active(id);
  card(g,x,y,187,h,over(x,y,187,h)?hover:base);
  int cy=y+h/2;
  round(g,x+9,cy-7,14,14,4,on?accent:0xff484854);
  if(on){
   for(int k=0;k<3;k++)g.fill(x+12+k,cy+k,x+14+k,cy+k+2,ink());
   for(int k=0;k<6;k++)g.fill(x+15+k,cy+2-k,x+17+k,cy+4-k,ink());
  }
  txt(textRenderer.trimToWidth(Modules.name(id),127),x+31,cy-4,on?white:muted);
  int c=over(x+155,y,32,h)?accent:muted;
  for(int k=0;k<8;k++){double a=Math.PI*k/4;int u=x+170+(int)Math.round(6*Math.cos(a)),w=cy+(int)Math.round(6*Math.sin(a));g.fill(u-1,w-1,u+2,w+2,c);}
  round(g,x+165,cy-5,11,11,5,c);round(g,x+168,cy-2,5,5,2,base);
  hit(x,y,29,h,()->Modules.flip(id));hit(x+29,y,158,h,()->show(id));
 }
 TextFieldWidget friendBox,configBox;
 int[] homePage={0,0};
 void frame(int x,int y,int w,int h,int fill,int edge){
  edge=(edge&0xffffff)|(Math.min(255,(edge>>>24)*Extra.value("ui.border",100,20,180)/100)<<24);
  int r=Math.min(radius,Math.min(w,h)/2);
  round(g,x,y,w,h,r,fill);
  if(r==0){g.fill(x,y,x+w,y+1,edge);g.fill(x,y+h-1,x+w,y+h,edge);}
  g.fill(x,y+r,x+1,y+h-r,edge);g.fill(x+w-1,y+r,x+w,y+h-r,edge);
  int last=(w+1)/2;
  for(int i=0;i<r;i++){
   double d=r-i-.5;int a=(int)Math.round(r-Math.sqrt(r*r-d*d)),b=Math.max(a+1,last);
   for(int line:new int[]{y+i,y+h-i-1}){g.fill(x+a,line,x+b,line+1,edge);g.fill(x+w-b+(i==0?w%2:0),line,x+w-a,line+1,edge);}
   last=a;
  }
 }
 void groupList(){
  int[] top={53,53};int j=0;
  for(int id:Modules.members[group]){
   int col=j++%2,x=57+196*col,y=top[col],w=181;
   String key="menu.fold."+id;boolean fold=opt(key,0)>0,on=Modules.active(id);
   top[col]+=fold?34:59;
   frame(x,y,w,fold?22:49,base,over(x,y,w,fold?22:49)?0x66ffffff:0x21ffffff);
   round(g,x+1,y+1,w-2,20,Math.min(radius,5),0xb416161f);
   for(int k=-4;k<=4;k++){int u=y+(fold?9+Math.abs(k):13-Math.abs(k));g.fill(x+12+k,u,x+13+k,u+1,muted);}
   txt("§l"+textRenderer.trimToWidth(Modules.name(id),125),x+23,y+7,white);
   hit(x,y,21,22,()->put(key,fold?0:1));
   hit(x+21,y,w-21,22,()->show(id));
   frame(x+153,y+4,23,14,0x55282833,0x33ffffff);
   center("•••",x+164,y+7,over(x+21,y,w-21,22)?accent:muted);
   if(!fold){
    txt("Включить",x+12,y+31,white);
    round(g,x+159,y+29,11,11,2,on?accent:0x55ffffff);
    round(g,x+160,y+30,9,9,2,on?accent:0xff22222c);
    if(on)for(int k=0;k<7;k++){int u=y+36-Math.abs(k-2);g.fill(x+161+k,u,x+162+k,u+2,ink());}
    hit(x,y+22,w,27,()->Modules.flip(id));
   }
  }
 }
 void homeSubmit(){
  if(friendBox.isFocused()){
   String n=friendBox.getText().strip();
   if(!n.matches("[a-zA-Z0-9_]{1,16}")){info="Проверь ник игрока";return;}
   if(Social.friend(n)){info="Друг уже в списке";return;}
   var l=Social.friends();l.add(n);Social.friends(l);config(true);friendBox.setText("");homePage[0]=(l.size()-1)/4;info="Друг добавлен";
  }else if(configBox.isFocused()){
   String n=configBox.getText().strip();
   try{
    if(java.nio.file.Files.exists(Library.file(n))&&!n.equals(confirm)){confirm=n;info="Ещё раз Enter для замены конфига";return;}
    Library.save(n);prefs.setProperty("menu.lastConfig",n);config(true);files=Library.list();configBox.setText("");homePage[1]=Math.max(0,files.indexOf(n)/4);info="Конфиг сохранён";
   }catch(Exception e){info="Проверь имя конфига и доступ к файлу";}
  }
 }
 void home(){
  for(int i=0;i<2;i++){
   int c=i,x=57+i*196;boolean friends=i==0;
   var box=friends?friendBox:configBox;
   frame(x,51,181,183,base,0x25ffffff);
   round(g,x+1,52,179,22,Math.min(5,radius),0xd0191923);
   center(friends?"§lСписок друзей":"§lМои конфиги",x+90,59,white);
   frame(x+11,84,159,21,0x66101018,box.isFocused()?accent:0x2fffffff);
   if(box.getText().isEmpty()&&!box.isFocused())txt(friends?"Поиск или ник…":"Поиск или название…",x+16,91,muted);
   center(friends?"Enter — добавить":"Enter — сохранить",x+90,111,muted);
   String part=box.getText().strip().toLowerCase(Locale.ROOT);
   var items=(friends?Social.friends():files).stream().filter(n->n.toLowerCase(Locale.ROOT).contains(part)).toList();
   int end=Math.max(0,(items.size()-1)/4);homePage[i]=Math.min(homePage[i],end);
   if(items.isEmpty())center(!part.isEmpty()?"Нет совпадений":friends?"Пока нет друзей":"Пока нет конфигов",x+90,162,muted);
   for(int j=0;j<4&&homePage[i]*4+j<items.size();j++){
    String n=items.get(homePage[i]*4+j);int y=126+j*20;
    boolean active=!friends&&n.equals(prefs.getProperty("menu.lastConfig"));
    frame(x+11,y,159,18,over(x+11,y,159,18)?hover:0x66101018,0x15ffffff);
    txt(textRenderer.trimToWidth(n,124),x+17,y+5,active?accent:white);
    if(friends){
     txt("×",x+156,y+5,muted);hit(x+145,y,25,18,()->{var l=Social.friends();l.remove(n);Social.friends(l);config(true);info="Друг удалён";});
    }else{
     txt("›",x+156,y+5,active?accent:muted);
     hit(x+11,y,159,18,()->{try{Library.load(n);Skin.refresh();prefs.setProperty("menu.lastConfig",n);config(true);lastItem=lastAmount="";info="Загружен конфиг "+n;}catch(Exception e){info="Ошибка загрузки конфига";}});
    }
   }
   if(end>0){
    button(x+10,209,28,"‹",false,()->homePage[c]=Math.max(0,homePage[c]-1));
    center((homePage[i]+1)+" / "+(end+1),x+90,215,muted);
    button(x+143,209,28,"›",false,()->homePage[c]=Math.min(end,homePage[c]+1));
   }
  }
  button(57,244,181,"Управление друзьями",false,()->show(25));
  button(253,244,181,"Управление конфигами",false,()->show(20));
  txt(textRenderer.trimToWidth(info,375),58,272,muted);
 }
 void search(){
  card(g,54,48,383,24,field.isFocused()?hover:base);
  if(query.isBlank()&&!field.isFocused())txt("Название функции или группы",63,56,muted);
  List<Integer> ids=new ArrayList<>();
  for(int[] members:Modules.members)for(int i:members)if((Modules.name(i)+" "+Modules.groups[Modules.group(i)]).toLowerCase(Locale.ROOT).contains(query.strip().toLowerCase(Locale.ROOT)))ids.add(i);
  if(ids.isEmpty())center("Ничего не найдено",245,149,muted);
  for(int i=0;i<10&&i+10*resultPage<ids.size();i++)module(ids.get(i+10*resultPage),54+196*(i%2),80+35*(i/2),30);
  if(ids.size()>10)button(155,260,180,"Страница "+(resultPage+1)+" / "+((ids.size()+9)/10)+"  ›",false,()->resultPage=(resultPage+1)%((ids.size()+9)/10));
 }
  int period=0,rememberSeconds=30,dropPage;
 void extraSettings(){
  int id=tab;
  toggleAt(126,y(0),311,"Включить",Modules.active(id),()->Modules.flip(id));
  switch(id){
   case 29->{option(1,"Гамма","gamma",12,1,30,null);txt("Исходная яркость игры сохраняется.",130,y(3),muted);}
   case 30->{
    option(1,"Размер, %","drop.scale",175,100,400,null);toggle(2,"Все предметы","drop.all",0);
    var stack=client.player.getMainHandStack();
    if(!stack.isEmpty())toggle(3,"В руке: "+textRenderer.trimToWidth(stack.getName().getString(),184),"drop."+Tools.id(stack),0);
    else txt("Возьми нужный предмет в руку.",130,y(3)+6,muted);
    var list=prefs.stringPropertyNames().stream().filter(k->k.startsWith("drop.")&&!k.equals("drop.all")&&!k.equals("drop.scale")&&opt(k,0)>0).sorted().toList();
    int pages=Math.max(1,(list.size()+3)/4);dropPage=Math.min(dropPage,pages-1);
    for(int j=0;j<4&&dropPage*4+j<list.size();j++){String k=list.get(dropPage*4+j);button(126,y(4+j),311,"×  "+textRenderer.trimToWidth(k.substring(5),270),false,()->prefs.remove(k));}
    if(pages>1)button(126,y(8),311,"Далее  "+(dropPage+1)+" / "+pages,false,()->dropPage=(dropPage+1)%pages);
   }
   case 31->{option(1,"После PvP, сек.","pvp.seconds",30,5,120,null);
    txt("Подтверждать выход после боя, при 2+ шалкерах",130,y(3),white);
    txt("или более 64 призмариновых кристаллах.",130,y(4),white);
    txt("Выход из меню и команды /hub, /lobby, /spawn.",130,y(6),muted);}
   case 32->{option(1,"Скорость","scroll.ease",22,6,50,null);txt("Хотбар, чат, списки и творческий инвентарь",130,y(3),muted);}
   case 33->{option(1,"Приближение","zoom",4,2,12,null);option(2,"Скорость","ease",14,4,36,null);txt("Удерживай C для зума.",130,y(4),muted);}
   case 34->txt("Таймер рядом с именем зажжённого TNT.",130,y(2),muted);
   case 35->txt("Удерживай V для обзора от третьего лица.",130,y(2),muted);
   case 36->{option(1,"Высота огня, %","fire.size",45,5,100,null);option(2,"Оттенок огня","fire.color",2,0,7,names);}
   case 37->{txt("Локальный псевдоним",130,y(1)+5,muted);
    card(g,126,97,311,23,base);
    button(126,y(4),311,"Применить",true,()->{String n=field.getText().strip();if(n.matches("[a-zA-Zа-яА-ЯёЁ0-9_]{1,16}")){prefs.setProperty("mask",n);info="Псевдоним сохранён";}else info="Введи 1–16 букв, цифр или _";});
    txt(info,130,y(5),accent);txt("Меняется только отображение на твоём экране.",130,y(7),muted);}
   case 38->{option(1,"Громкость, %","music.volume",65,0,100,null);toggle(2,"Пульсация под музыку","music.beat",1);
    button(126,y(3),153,"Папка с WAV",false,()->net.minecraft.util.Util.getOperatingSystem().open(PlayerBox.folder.toFile()));
    button(284,y(3),153,"Обновить список",false,PlayerBox::scan);
    txt(textRenderer.trimToWidth(PlayerBox.status,295),130,y(4)+6,white);
    for(int i=-1;i<=1;i++){int j=i;button(126+105*(i+1),y(5),101,i<0?"Назад":i>0?"Далее":PlayerBox.playing&&!PlayerBox.paused?"Пауза":"Старт",false,()->{put("extra.38",1);PlayerBox.control(j);});}
    button(126,y(6),311,"Остановить",false,PlayerBox::stop);
    txt("Добавь свои WAV и обнови список.",130,y(7),muted);txt("В чате кнопки плеера доступны на панели.",130,y(8),muted);}
  }
 }
 void decor(){
  option(0,"Оттенок облачков, %","hud.tint",8,0,35,null);
  option(1,"Фон облачков, %","cloud.opacity",73,20,100,null);
  option(2,"Логотипы в главном меню, %","pattern",12,0,60,null);
  option(3,"Масштаб меню, %","menu.scale",100,75,110,null);
  toggle(4,"Подсказки у иконок","ui.tips",1);
  option(5,"Яркость рамок, %","ui.border",100,20,180,null);
  button(126,y(7),311,"Применить масштаб",true,this::clearAndInit);
  button(126,y(8),311,"К палитре",false,()->show(21));
 }
 void statusSettings(){
  toggle(0,"Показывать панель","widget8",1);
  toggle(1,"Ник игрока","status.nick",1);
  toggle(2,"Кадры в секунду (FPS)","status.fps",1);
  toggle(3,"Название сервера","status.server",1);
  toggle(4,"Пинг в сети","status.ping",1);
  toggle(5,"Местное время","status.time",0);
  toggle(6,"Координаты XYZ","status.xyz",0);
  toggle(7,"Фон верхней панели","bg8",1);
  option(8,"Фон всех облачков, %","cloud.opacity",73,20,100,null);
  button(126,y(9),311,"Переместить панели",false,()->{editing=true;clearAndInit();});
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
  for(int i=0;i<themes.length;i++){
   int n=i,x=126+i%3*105,y=46+i/3*38;
   boolean chosen=theme()==i&&opt("ui.custom",0)==0;
   card(g,x,y,101,33,chosen?accent:over(x,y,101,33)?hover:base);
   card(g,x+1,y+1,99,31,chosen?tint(surface,13):over(x,y,101,33)?hover:base);
   round(g,x+9,y+10,13,13,6,themes[i]);txt(themeNames[i],x+29,y+12,white);
   hit(x,y,101,33,()->{put("theme",n);put("ui.custom",0);Skin.refresh();});
  }
  button(126,201,311,"Свой цвет и параметры интерфейса",true,()->show(24));
  button(126,226,311,"Вернуть окно в центр",false,()->place((width-450*scale)/2,(height-294*scale)/2));
  txt("Перетаскивай окно за верхнюю полосу.",130,254,muted);
 }
 void style(){
  toggle(0,"Свой цвет","ui.custom",0);
  for(int i=0;i<3;i++){
   int shift=16-i*8;
   pick(i+1,new String[]{"Красный","Зелёный","Синий"}[i],channel(shift),0,255,null,z->{put("ui.rgb"+shift,z);put("ui.custom",1);});
  }
  option(4,"Скругление","ui.radius",6,0,10,null);
  option(5,"Оттенок фона, %","ui.tint",2,0,18,null);
  option(6,"Затемнение игры, %","dim",12,0,85,null);
  toggle(7,"Анимации","animation",1);
  option(8,"Анимация, мс","ui.speed",170,60,500,null);
  option(9,"Непрозрачность окна, %","ui.opacity",69,35,100,null);
 }
 protected void init(){
  scale=Math.min(1.25f,Math.min((width-8)/500f,(height-8)/330f))*Extra.value("menu.scale",100,75,110)/100f;
  moving=false;field=null;item=amount=null;
  place((width-450*scale)*Math.clamp(opt("menu.x",5000),0,10000)/10000f,(height-294*scale)*Math.clamp(opt("menu.y",5000),0,10000)/10000f);
  friendBox=configBox=null;
  if(tab==22&&!editing){
   files=Library.list();friendBox=input(73,95,148,"","Ник друга");configBox=input(269,95,148,"","Имя конфига");
   friendBox.setMaxLength(16);configBox.setMaxLength(32);confirm="";
   friendBox.setChangedListener(s->{homePage[0]=0;info="";});
   configBox.setChangedListener(s->{homePage[1]=0;confirm="";info="";});
  }
  if(tab==37&&!editing){field=input(134,108,288,Extra.alias(),"Псевдоним");field.setMaxLength(16);}
  if(tab==23&&!editing){resultPage=0;field=input(63,60,364,query,"Поиск");field.setChangedListener(s->{query=s;resultPage=0;});setFocused(field);}
  if(tab==20&&!editing){files=Library.list();field=input(134,57,180,configName,"Конфиг");field.setMaxLength(32);field.setChangedListener(s->{configName=s;confirm="";});}
  item=amount=null;hits.clear();slider=null;
  if(editing)return;capture=false;if(tab>=25&&tab<=27)socialInput();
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
 void show(int i){shortcut=false;tab=i;if(i>=0&&i<20||i>=28&&i<=38)group=Modules.group(i);remember();info="";opened=Market.now();resetTime=-5000;clearAndInit();}
 boolean over(int x,int y,int w,int h){return xx>=x&&xx<x+w&&yy>=y&&yy<y+h;}
 void hit(int x,int y,int w,int h,Runnable fn){hits.add(new Hit(x,y,w,h,fn));}
 void txt(String s,int x,int y,int col){g.drawText(textRenderer,s,x,y,col,false);}
 void center(String s,int x,int y,int col){txt(s,x-textRenderer.getWidth(s)/2,y,col);}
 void button(int x,int y,int w,String s,boolean active,Runnable fn){
  boolean hot=over(x,y,w,20);
  frame(x,y,w,20,hot?hover:base,active?accent:0x25ffffff);
  center(s,x+w/2,y+6,active?accent:white);
  hit(x,y,w,20,fn);
 }
 void toggleAt(int x,int y,int w,String title,boolean b,Runnable fn){
  card(g,x,y,w,21,over(x,y,w,21)?hover:base);
  txt(title,x+8,y+6,white);
  round(g,x+w-31,y+5,23,11,5,b?accent:0xff48465b);
  round(g,x+w-(b?17:29),y+7,7,7,3,b?ink():white);
  hit(x,y,w,21,fn);
 }
 int y(int n){return 45+24*n;}
 void toggle(int n,String name,String key,int def){
  boolean b=opt(key,def)>0;toggleAt(126,y(n),311,name,b,()->put(key,b?0:1));
 }
 void pick(int n,String title,int value,int low,int high,String[] choices,IntConsumer change){
  int y=y(n);
  card(g,126,y,311,21,over(126,y,311,21)?hover:base);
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
  Skin.refresh();
  int tintLevel=Math.clamp(opt("ui.tint",2),0,18)+Clouds.beat();
  surface=(tint(0x171820,tintLevel)&0xffffff)|(Math.clamp(opt("ui.opacity",69),35,100)*255/100<<24);
  base=(tint(0x1b1b25,tintLevel)&0xffffff)|0x99000000;hover=(tint(0x343542,tintLevel+2)&0xffffff)|0xdd000000;
  frame(0,0,450,291,surface,0x26ffffff);
  g.fill(42,38,43,290,0x38ffffff);g.fill(1,37,449,38,0x38ffffff);
  side();
  button(216,9,58,"Ивенты",tab==8||tab==27,()->{if(tab!=8&&tab!=27)openEvents();});
  for(int j=1;j<=3;j++){int n=j;button(259+21*j,9,19,""+j,profile==j,()->{remember();changeProfile(n);Skin.refresh();lastItem=lastAmount=configName=confirm="";shortcut=false;restore();show(tab);});}
  frame(347,6,91,26,base,0x25ffffff);
  if(client.player!=null){
   net.minecraft.client.gui.PlayerSkinDrawer.draw(g,client.player.getSkin(),352,11,16);
   txt(textRenderer.trimToWidth(client.player.getName().getString(),61),372,9,white);
  }
  txt("Профиль "+profile,372,20,accent);txt("×",440,15,muted);
  if(tab>=25&&tab<=27){social();return;}if(tab==22){home();return;}if(tab==23){search();return;}if(tab==24){style();return;}if(tab==28){statusSettings();return;}if(tab==39){decor();return;}if(tab>=29){extraSettings();return;}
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
   case 4->{list(18,19,20);toggle(3,"Индикаторы невидимости","module.4",1);toggle(4,"Ник и нимб в индикаторе ХП","invis.label",1);txt("Только при наведении в прямой видимости.",130,y(6),muted);}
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
 Panel parent;
 int slot,friendPage,pending=-1;
 boolean capture;
 String eventTitle="",keyTitle="";
 void openEvents(){remember();Panel p=new Panel(8);p.parent=this;client.setScreen(p);}
 void socialInput(){
  field=input(63,83,363,"",tab==25?"Ник":tab==26?"Сообщение":"Координаты");
  field.setMaxLength(tab==25?16:tab==26?256:80);
  if(tab==26)selectBind(slot);
  if(tab==27)setFocused(field);
 }
 void selectBind(int i){
  slot=i;period=Math.clamp(opt("menu.bind.period"+i,0),0,3600);rememberSeconds=period>0?period:30;pending=Social.code(i);keyTitle=prefs.getProperty("menu.bind.label"+i,"Клавиша");
  field.setText(Social.message(i));capture=false;info="";
 }
 public boolean keyPressed(net.minecraft.client.input.KeyInput k){
  if(!editing&&tab==22&&(k.key()==257||k.key()==335)){homeSubmit();return true;}
  if(!editing&&tab==26&&capture){
   if(k.key()==256){capture=false;return true;}
   if(!Social.valid(k.key())){info="Клавиша занята. Выбери другую";return true;}
   pending=k.key();keyTitle=net.minecraft.client.util.InputUtil.fromKeyCode(k).getLocalizedText().getString();
   capture=false;info="";return true;
  }
  if(!editing&&tab>=25&&tab<=27&&(k.key()==257||k.key()==335)){submit();return true;}
  return super.keyPressed(k);
 }
 void submit(){
  String value=field.getText().strip();
  if(tab==27){info=Waypoints.add(eventTitle,value);return;}
  if(tab==25){
   if(!value.matches("[a-zA-Z0-9_]{1,16}")){info="Проверь ник игрока";return;}
   if(Social.friend(value)){info="Друг уже в списке";return;}
   var list=Social.friends();list.add(value);Social.friends(list);friendPage=(list.size()-1)/5;field.setText("");info="Друг добавлен";
  }else{
   if(capture||!Social.valid(pending)||value.isBlank()||value.equals("/")||value.chars().anyMatch(Character::isISOControl)){info="Выбери клавишу и введи сообщение";return;}
   for(int i=0;i<Social.count;i++)if(i!=slot&&Social.code(i)==pending){info="Эта клавиша уже в слоте "+(i+1);return;}
   Social.next[slot]=0;put("menu.bind.period"+slot,period);put("menu.bind.key"+slot,pending);prefs.setProperty("menu.bind.text"+slot,value);prefs.setProperty("menu.bind.label"+slot,keyTitle);info="Бинд сохранён";
  }
  config(true);
 }
 void social(){
  String label=tab==25?"Ник друга":tab==26?"Сообщение или команда с /":eventTitle.replaceAll("§.","");
  txt(textRenderer.trimToWidth(label,375),56,51,white);
  card(g,54,70,383,26,field.isFocused()?hover:base);
  if(field.getText().isEmpty()&&!field.isFocused())txt(tab==27?"X Z или X Y Z":"Нажми для ввода",63,79,muted);
  if(tab==25){
   button(54,103,187,"Добавить друга",true,this::submit);
   button(250,103,187,"Настройки невидимости",false,()->show(4));
   var list=Social.friends();int end=Math.max(0,(list.size()-1)/5);friendPage=Math.min(friendPage,end);
   for(int i=0;i<5&&friendPage*5+i<list.size();i++){
    String n=list.get(friendPage*5+i);int y=130+i*22;
    round(g,61,y+6,7,7,3,0xff53f5a1);txt(n,77,y+6,white);
    button(350,y,87,"Удалить",false,()->{list.remove(n);Social.friends(list);config(true);info="";});
   }
   button(54,243,74,"‹",false,()->friendPage=Math.max(0,friendPage-1));center((friendPage+1)+" / "+(end+1),245,249,muted);
   button(363,243,74,"›",false,()->friendPage=Math.min(end,friendPage+1));
   if(list.isEmpty())center("Список друзей пуст",245,175,muted);
  }else if(tab==26){
   button(54,106,144,capture?"Нажми клавишу":textRenderer.trimToWidth(keyTitle,135),true,()->{capture=true;setFocused(null);});
   button(205,106,113,"Сохранить",false,this::submit);
   button(325,106,112,"Очистить",false,()->{for(String k:new String[]{"key","label","text","period"})prefs.remove("menu.bind."+k+slot);Social.next[slot]=0;selectBind(slot);config(true);});
   for(int i=0;i<Social.count;i++){
    int j=i;String s=(Social.next[i]>0?"● ":"")+prefs.getProperty("menu.bind.label"+i,"—");
    button(54+i%2*196,157+i/2*23,187,textRenderer.trimToWidth((i+1)+"   "+s+"   "+Social.message(i),174),slot==i,()->selectBind(j));
   }
   button(54,131,110,period==0?"Один раз":"Повтор",period>0,()->{if(period>0){rememberSeconds=period;period=0;}else period=rememberSeconds;});
   if(period>0){int[] d={-60,-10,-1,1,10,60};for(int m=0;m<6;m++){int delta=d[m];button(168+m*35+(m>=3?59:0),131,33,(delta>0?"+":"")+delta,false,()->period=Math.clamp(period+delta,1,3600));}center(period+" с",302,137,accent);}
   button(54,250,150,"Остановить повторы",false,Social::stop);txt("Повторный клик по клавише — стоп",211,256,muted);
  }else{
   txt("Вставь X Z или X Y Z из объявления ивента.",56,111,white);
   txt("Без высоты используется Y = 64.",56,129,muted);
   txt("Временная точка появится в текущем мире Xaero.",56,153,muted);
   txt("Сначала зайди на нужную анархию.",56,170,muted);
   button(54,199,187,"‹ К ивентам",false,this::backEvents);
   button(250,199,187,"Поставить точку",true,this::submit);
  }
  txt(textRenderer.trimToWidth(info,380),55,272,accent);
 }
 void backEvents(){tab=8;info="";clearAndInit();}
 void events(){
  var rows=Market.rows;int pages=Math.max(1,(rows.size()+6)/7);page=Math.min(page,pages-1);
  txt(Market.status,130,49,accent);toggleAt(282,45,155,"Счётчик HUD",v[26]>0,()->Modules.flip(8));
  for(int i=0;i<7&&page*7+i<rows.size();i++){
   int top=y(i+1);card(g,126,top,311,21,base);
   String row=rows.get(page*7+i);
   txt(textRenderer.trimToWidth(row,226),133,top+6,accent);
   button(367,top,70,"+ Точка",false,()->{eventTitle=row;tab=27;info="";clearAndInit();});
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
  float t=Tools.on("animation")?Math.clamp((Market.now()-opened)/(float)Math.clamp(opt("ui.speed",170),60,500),0f,1f):1;
  float lift=tab==37||tab==6||tab==20||tab==22||tab==23||tab>=25&&tab<=27||moving?0:8*(1-t)*(1-t);
  shift=lift;xx=(int)((mx-ox)/scale);yy=(int)((my-oy)/scale-lift);
  var m=g.getMatrices();m.pushMatrix();m.translate(ox,oy);m.scale(scale,scale);m.translate(0f,lift);
  layout();if(!tip.isEmpty()){int x=tipY==19&&xx>42?78:39;card(g,x,tipY-10,textRenderer.getWidth(tip)+16,20,hover);txt(tip,x+8,tipY-4,white);}m.popMatrix();
  if(friendBox!=null){friendBox.render(ctx,mx,my,dt);configBox.render(ctx,mx,my,dt);}if(field!=null)field.render(ctx,mx,my,dt);if(tab==6){item.render(ctx,mx,my,dt);amount.render(ctx,mx,my,dt);}
 }
 public boolean mouseClicked(Click click,boolean twice){
  if(editing)return Move.start(click);
  if(click.button()!=0||net.minecraft.client.util.InputUtil.isKeyPressed(client.getWindow(),342))return false;
  int x=(int)((click.x()-ox)/scale),y=(int)((click.y()-oy)/scale-shift);
  for(var h:hits)if(x>=h.x&&x<h.x+h.w&&y>=h.y&&y<h.y+h.h){h.fn.run();return true;}
  if(x>=439&&x<450&&y>=0&&y<37){close();return true;}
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
 public void close(){if(tab==27&&!editing){backEvents();return;}Move.leave();remember();config(true);if(editing){editing=false;show(tab);}else client.setScreen(parent);}
 public void removed(){Move.leave();remember();config(true);}
 public boolean shouldPause(){return false;}
}













