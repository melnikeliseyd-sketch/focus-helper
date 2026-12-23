package focus;
class ShakeTest{
 public static void main(String[] args){
  int checks=0;
  for(float v:new float[]{-25f,-.2f,0f,.25f,40f})for(int p:new int[]{-1,0,1,20,35,50,99,100,101}){
   float expected=v*Math.max(0,Math.min(100,p))/100f;
   if(Math.abs(Shake.scale(v,p)-expected)>.00001)throw new AssertionError();
   checks++;
  }System.out.println("Shake: "+checks+" checks passed");
 }
}
