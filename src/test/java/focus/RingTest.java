package focus;
import java.util.*;
class RingTest {
 static void check(String mask, boolean pairs, String expected){
  int n=expected.length();var actual=RingMath.flags(n,pairs,(i,j)->mask.contains(""+i+j));
  String s="";for(var b:actual)s+=b?"G":"R";
  if(!s.equals(expected))throw new AssertionError(s);System.out.println(s);
 }
 public static void main(String[] args){
  check("",false,"R");check("01",false,"RR");check("10",false,"RR");check("01 10",false,"GG");
  check("01 10 02",false,"GGR");check("12 21",false,"RRR");check("12 21",true,"RGG");check("01 10 12 21",true,"GGG");
  if(RingMath.radius(3,1)!=3||RingMath.radius(3,1.5)!=4.5||RingMath.radius(3,.5)!=1.5)throw new AssertionError();
 }
}
