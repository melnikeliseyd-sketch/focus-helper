package focus;
import net.minecraft.client.gui.DrawContext;
final class Skin {
 static int accent=0xfff32a71,radius=6;
 static final int[] themes={0xffbea4ff,0xff75d8ff,0xff6ce9bc,0xffffa4bc,0xffffce7b,0xffeeeeff,0xfff32a71,0xff829dff,0xffff916b,0xffbcf27c,0xff63e0e9,0xffdf8af7};
 static final String[] themeNames={"Сирень","Лёд","Мята","Роза","Янтарь","Графит","Малина","Индиго","Закат","Лайм","Лагуна","Орхидея"};
 static int theme(){return Math.clamp(Focus.opt("theme",6),0,themes.length-1);}
 static int channel(int i){return Math.clamp(Focus.opt("ui.rgb"+i,(themes[theme()]>>i)&255),0,255);}
 static void refresh(){
  accent=Focus.opt("ui.custom",0)==1?0xff000000|channel(16)<<16|channel(8)<<8|channel(0):themes[theme()];
  radius=Math.clamp(Focus.opt("ui.radius",6),0,10);
 }
 static int ink(){return 299*((accent>>16)&255)+587*((accent>>8)&255)+114*(accent&255)>145000?0xff14141c:0xffffffff;}
 static int tint(int rgb,int weight){
  int result=0xff000000;
  for(int shift=0;shift<24;shift+=8)result|=((((rgb>>shift)&255)*(100-weight)+((accent>>shift)&255)*weight)/100)<<shift;
  return result;
 }
 static void card(DrawContext g,int x,int y,int w,int h,int color){round(g,x,y,w,h,radius,color);}
 static void round(DrawContext g,int x,int y,int w,int h,int radius,int color){
  int r=Math.min(radius,Math.min(w,h)/2);
  if(w<=0||h<=0)return;
  if(h>2*r)g.fill(x,y+r,x+w,y+h-r,color);
  for(int i=0;i<r;i++){
   double d=r-i-.5;
   int edge=(int)Math.round(r-Math.sqrt(r*r-d*d));
   g.fill(x+edge,y+i,x+w-edge,y+i+1,color);
   g.fill(x+edge,y+h-i-1,x+w-edge,y+h-i,color);
  }
 }
}



