package focus;
class Verify {
 public static void main(String[] args) {
 String[] lines={"Вы продали алмаз за 10 000 $","Аукцион » Ваш товар Алмаз был куплен за $12,500","Ваш предмет Меч купили за 3к!","Вы купили меч за 50 000","Вы продали меч за 5 коинов","Вы выставили товар за 20 000","У вас купили 4 яблока за 3.5к","Ваш лот был продан за 1 200 000$."};
 double[] expected={10000,12500,3000,0,0,0,3500,1200000};
 for(int i=0;i<lines.length;i++){double got=Sales.amount(lines[i]);System.out.println(i+" "+got+" expected "+expected[i]);if(got!=expected[i])throw new AssertionError();}
 }
}
