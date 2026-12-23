package focus;
public final class Shake {
 static final String[] keys={"hurt","side","up","roll","pitch"};
 static final String[] labels={"При получении урона","Смещение в стороны","Подъём и опускание","Крен при ходьбе","Наклон при ходьбе"};
 static String key(int i){return "shake."+keys[i];}
 public static float apply(int i,float value){
  if(!Modules.active(13))return value;return scale(value,Focus.opt(key(i),100));
 }
 static float scale(float value,int percent){return value*(Math.clamp(percent,0,100)*.01f);}
 static void preset(int hurt,int walk){
  for(int i=0;i<keys.length;i++)Focus.put(key(i),i==0?hurt:walk);
 }
}

