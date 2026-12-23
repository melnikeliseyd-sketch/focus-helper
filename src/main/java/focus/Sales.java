package focus;
import java.util.regex.*;
final class Sales {
 static final Pattern SOLD=Pattern.compile("(?iu)(?:ваш(?:а|е)? (?:предмет|лот|товар|вещь).{0,110}?(?:продан[ао]?|купили|куплен[ао]?|приобрели)|вы (?:успешно )?продали|купил[аи]? у вас|у вас купили|продажа на аукционе).{0,110}?(?:за|на сумму|получили|зачислено|цена)\\s*[:+]?\\s*([$]?\\s*[0-9][0-9., ']*[кkмmбb]{0,3})(?![а-яa-z])");
 static double amount(String s){
  s=s.replaceAll("§.","").replace('\u00a0',' ').replace('\u202f',' ');
  if(s.toLowerCase(java.util.Locale.ROOT).contains("коин")||s.contains("» Вы продали")&&s.contains(" → "))return 0;
  var m=SOLD.matcher(s);if(!m.find())return 0;
  double a=Market.price("Цена: "+m.group(1).replaceFirst("[., ]+$",""));
  return Double.isFinite(a)&&a>0?a:0;
 }
}
