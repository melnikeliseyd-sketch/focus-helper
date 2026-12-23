package focus;
import com.google.gson.*;
import java.util.*;
import java.util.regex.*;
import java.time.Duration;
import java.net.URI;
import java.net.http.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

final class Market {
 static final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6)).build();
 static volatile double rate;
 static volatile long fetched;
 static volatile List<String> rows=List.of();
 static volatile String status="Загрузка…";
 static volatile Map<String,String> names=Map.of();
 static volatile long nextRate,nextEvents,nextNames;
 static long now(){return System.nanoTime()/1000000;}
 static boolean valid(){return rate>0&&now()-fetched<120000;}
 static JsonElement read(String path)throws Exception{
  var req=HttpRequest.newBuilder(URI.create("https://api.holyworld.me/v1/"+path)).timeout(Duration.ofSeconds(8)).GET().build();
  var res=http.send(req,HttpResponse.BodyHandlers.ofString(java.nio.charset.StandardCharsets.UTF_8));
  if(res.statusCode()!=200)throw new java.io.IOException();
  return JsonParser.parseString(res.body());
 }
 static void refresh(boolean events,boolean coins){
  long t=now();
  if(coins&&t>=nextRate){
   nextRate=t+30000;
   Thread.startVirtualThread(()->{
    try{rate=latest(read("coins-trades?limit=5"));fetched=now();}catch(Exception ignored){rate=0;}
   });
  }
  if(events&&t>=nextEvents){
   nextEvents=t+20000;
   Thread.startVirtualThread(()->{
    try{
     if(now()>=nextNames){
      nextNames=now()+600000;
      try{var map=new HashMap<String,String>();read("servers").getAsJsonObject().entrySet().forEach(e->map.put(e.getKey(),e.getValue().getAsString()));names=Map.copyOf(map);}catch(Exception ignored){}
     }
     rows=parse(read("events"));status=rows.isEmpty()?"Активных ивентов нет":"Ивентов: "+rows.size();
    }catch(Exception e){rows=List.of();status="API недоступен";}
   });
  }
 }
 static double latest(JsonElement input){
  double value=0;long last=0;
  for(var item:input.getAsJsonArray()){
   var trade=item.getAsJsonObject();long stamp=trade.get("datetime").getAsLong();
   double r=trade.get("rate").getAsDouble();
   if(stamp>last&&r>0&&Double.isFinite(r)){last=stamp;value=r;}
  }return value;
 }
 static List<String> parse(JsonElement input){
  List<String> lines=new ArrayList<>();
  var obj=input.getAsJsonObject();
  for(String server:obj.keySet().stream().filter(k->k.matches("LITE_(NEW_)?ANARCHY_[0-9]+")).sorted(Comparator.comparingInt(k->Integer.parseInt(k.substring(k.lastIndexOf('_')+1)))).toList()){
   String title=names.getOrDefault(server,(server.startsWith("LITE_NEW")?"Лайт 1.21":"Лайт")+" #"+server.substring(server.lastIndexOf('_')+1));
   for(var el:obj.getAsJsonArray(server)){
    var e=el.getAsJsonObject();var meta=e.getAsJsonObject("metadata");
    String name=meta!=null&&meta.has("displayName")?meta.get("displayName").getAsString():e.get("id").getAsString();
    String rare=meta!=null&&meta.has("rare")?meta.get("rare").getAsString():"";
    String tag=switch(rare.toUpperCase(Locale.ROOT).replaceFirst("_(DESERT|PLAINS)$","")){case "DEFAULT"->"Обычный";case "SHIP_ROSKOSHNI"->"Роскошный";case "MYTHICAL"->"Мифический";case "RARE"->"Редкий";case "NORMAL"->"Обычный";case "MEDIUM"->"Средний";case "EPIC"->"Эпический";case "LEGENDARY"->"Легендарный";case "EXPLOSIVE"->"Взрывной";case "DEADLY"->"Смертельный";default->rare.contains("_")?"":rare;};
    lines.add(title+"  §f"+name+"  §7"+tag);
   }
  }return List.copyOf(lines);
 }
 static final Pattern PRICE=Pattern.compile("(?iu)(?:цена(?: лота| за всё| за все)?|стоимость(?: лота)?|купить за)\\s*[:»→—\\-]?\\s*[$₽⛃]?\\s*([0-9][0-9., ']*)([kкmмbб]{0,3})(?![а-яa-z])");
 static double price(String line){
  line=line.replaceAll("§.","").replace('\u00a0',' ').replace('\u202f',' ').toLowerCase(Locale.ROOT);
  if(line.contains("коин")||line.contains("за шт")||line.contains("за 1 шт"))return -1;
  var m=PRICE.matcher(line);if(!m.find())return -1;
  String n=m.group(1).replace(" ","").replace("'","").replace(',','.');
  if(n.matches("\\d{1,3}(\\.\\d{3})+"))n=n.replace(".","");
  double mult=switch(m.group(2).replace('к','k')){case "k"->1e3;case "kk","м","m"->1e6;case "kkk","б","b"->1e9;case ""->1;default->0;};
  try{return Double.parseDouble(n)*mult;}catch(Exception e){return -1;}
 }
 static String fmt(double n){
  var sym=DecimalFormatSymbols.getInstance(Locale.ROOT);sym.setGroupingSeparator(' ');sym.setDecimalSeparator(',');
  return n>0&&n<.0001?"<0,0001":new DecimalFormat("#,##0.####",sym).format(n);
 }
}

