package focus;
import net.minecraft.client.gui.DrawContext;
final class Skin {
 static int accent=0xffbea4ff;
 static final int[] themes={0xffbea4ff,0xff75d8ff,0xff6ce9bc,0xffffa4bc,0xffffce7b,0xffeeeeff};
 static final String[] themeNames={"Сирень","Лёд","Мята","Роза","Янтарь","Графит"};
 static void refresh(){accent=themes[Math.clamp(Focus.opt("theme",0),0,themes.length-1)];}
 static int tint(int rgb,int weight){
  int result=0xff000000;
  for(int shift=0;shift<24;shift+=8)result|=((((rgb>>shift)&255)*(100-weight)+((accent>>shift)&255)*weight)/100)<<shift;
  return result;
 }
 static void card(DrawContext g,int x,int y,int w,int h,int color){round(g,x,y,w,h,5,color);}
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

