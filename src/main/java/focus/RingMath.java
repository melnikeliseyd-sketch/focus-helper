package focus;
import java.util.function.BiPredicate;
final class RingMath {
 static boolean[] flags(int count,boolean pairs,BiPredicate<Integer,Integer> reaches){
  boolean[] result=new boolean[count];
  for(int i=0;i<(pairs?count:1);i++)for(int j=i+1;j<count;j++){
   if(result[i]&&result[j])continue;
   if(reaches.test(i,j)&&reaches.test(j,i))result[i]=result[j]=true;
  }
  return result;
 }
 static float radius(float reach,double factor){return (float)(reach*factor);}
}
