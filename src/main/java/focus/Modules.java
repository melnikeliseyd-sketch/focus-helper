package focus;
import static focus.Focus.*;
final class Modules {
 static final String[] groups={"Бой","Панели HUD","HolyWorld","Камера","Дополнения"};
 static final int[][] members={{1,2,12,3,4,5},{28,0,14,15,16,17,18,19},{7,8,6,10,11},{9,13,29,32,33,35,36},{30,31,34,37,38}};
 static final String[] names={"Интерфейс","Прицел","Круг прицела","Данные цели","Невидимость","Звук попадания","Аукцион","Панель HolyWorld","Ивенты и счётчик","Растяг и экран","Серверный борд","Фильтр строк","Радиус удара","Тряска камеры","Расходники","Перезарядки","Моя броня","Броня цели","Эффекты","Продажи","Конфиги","Оформление"};
 static final String[] more={"Верхняя панель","Фулбрайт","Размер дропа","Защита выхода","Плавный скролл","Плавный зум","Таймер TNT","Свободный обзор","Огонь","Защита ника","Музыка"};
 static String name(int id){return id>=28?more[id-28]:names[id];}
 static int group(int id){for(int i=0;i<members.length;i++)for(int j:members[i])if(j==id)return i;return -1;}
 static String flag(int id){if(id>=29)return "extra."+id;return switch(id){case 28->"widget8";case 12->"ground.enabled";case 14,15,16,17,18,19->"widget"+(id-14);default->"module."+id;};}
 static boolean active(int i){
  return switch(i){
   case 0->v[0]>0;case 1->opt("shape",0)>0;case 2->v[1]>0;case 5->opt("sound",1)>0;
   case 7->v[22]>0;case 8->v[26]>0;case 9->v[28]!=0;case 10->opt("board",1)!=2;
   default->opt(flag(i),i>=29?0:1)>0;
  };
 }
 static void flip(int i){
  boolean old=active(i);int next=old?0:1;
  switch(i){
   case 0->v[0]=next;case 2->v[1]=next;case 7->v[22]=next;case 8->v[26]=next;
   case 1,5->{String k=i==1?"shape":"sound";if(old)put(k+".last",opt(k,1));put(k,old?0:Math.clamp(opt(k+".last",1),1,i==1?4:5));}
   case 9->{if(old)put("aspect.last",v[28]);v[28]=old?0:Math.clamp(opt("aspect.last",1),1,6);}
   case 10->{if(old)put("board.last",opt("board",1));put("board",old?2:Math.clamp(opt("board.last",1),0,1));}
   default->put(flag(i),next);
  }
 }
}



