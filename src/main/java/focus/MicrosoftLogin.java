package focus;
import java.net.*;
import java.net.http.*;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import com.google.gson.*;
import net.minecraft.client.MinecraftClient;
final class MicrosoftLogin {
 static final String MS="https://login.microsoftonline.com/consumers/oauth2/v2.0/";
 static final String MC="https://api.minecraftservices.com/";
 static final Gson gson=new Gson();
 final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(12)).followRedirects(HttpClient.Redirect.NEVER).build();
 volatile String status="Подключение к Microsoft…",code="";
 volatile boolean cancelled,done;
 volatile Identity result;
 private String stage="Microsoft";
 static String enc(String s){return URLEncoder.encode(s,StandardCharsets.UTF_8);}
 JsonObject request(String url,String form,Object json,String bearer)throws Exception{
  if(cancelled)throw new InterruptedException();
  var b=HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(20)).header("Accept","application/json");
  if(bearer!=null)b.header("Authorization","Bearer "+bearer);
  if(form!=null)b.header("Content-Type","application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(form));
  if(json!=null)b.header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(gson.toJson(json)));
  var r=http.send(b.build(),HttpResponse.BodyHandlers.ofString());
  if(r.statusCode()!=200&&!(url.equals(MS+"token")&&r.statusCode()==400)){
   status=stage+" • HTTP "+r.statusCode();throw new IllegalStateException();
  }
  return JsonParser.parseString(r.body()).getAsJsonObject();
 }
 static String str(JsonObject o,String key){return o.get(key).getAsString();}
 void begin(MinecraftClient client,String app){
  Thread.startVirtualThread(()->{
   try{
    String prefix="client_id="+enc(app);
    var device=request(MS+"devicecode",prefix+"&scope="+enc("XboxLive.signin"),null,null);
    int wait=Math.max(5,device.get("interval").getAsInt());
    long until=Market.now()+1000L*device.get("expires_in").getAsInt();
    code=str(device,"user_code");status="Введи код на microsoft.com/devicelogin";
    String body=prefix+"&grant_type="+enc("urn:ietf:params:oauth:grant-type:device_code")+"&device_code="+enc(str(device,"device_code"));
    JsonObject oauth=null;
    while(!cancelled&&Market.now()<until){
     Thread.sleep(1000L*wait);var res=request(MS+"token",body,null,null);
     if(res.has("access_token")){oauth=res;break;}
     String error=str(res,"error");
     if(error.equals("slow_down"))wait+=5;
     else if(!error.equals("authorization_pending")){status="Microsoft: "+error;return;}
    }
    if(oauth==null){status="Код истёк или вход отменён";return;}
    code="";stage="Xbox Live";status="Проверка Xbox Live…";
    var xbox=request("https://user.auth.xboxlive.com/user/authenticate",null,Map.of("Properties",Map.of("AuthMethod","RPS","SiteName","user.auth.xboxlive.com","RpsTicket","d="+str(oauth,"access_token")),"RelyingParty","http://auth.xboxlive.com","TokenType","JWT"),null);
    stage="Xbox XSTS";
    var xsts=request("https://xsts.auth.xboxlive.com/xsts/authorize",null,Map.of("Properties",Map.of("SandboxId","RETAIL","UserTokens",List.of(str(xbox,"Token"))),"RelyingParty","rp://api.minecraftservices.com/","TokenType","JWT"),null);
    String hash=str(xsts.getAsJsonObject("DisplayClaims").getAsJsonArray("xui").get(0).getAsJsonObject(),"uhs");
    stage="Minecraft Services";status="Проверка профиля Java Edition…";
    var login=request(MC+"authentication/login_with_xbox",null,Map.of("identityToken","XBL3.0 x="+hash+";"+str(xsts,"Token")),null);
    String token=str(login,"access_token");long exp=System.currentTimeMillis()+1000L*login.get("expires_in").getAsInt();
    stage="Профиль Java Edition";
    var user=request(MC+"minecraft/profile",null,null,token);
    UUID id=UUID.fromString(str(user,"id").replaceFirst("(.{8})(.{4})(.{4})(.{4})(.{12})","$1-$2-$3-$4-$5"));
    if(cancelled)return;
    var identity=Identity.online(client,str(user,"name"),id,token,exp);
    if(!cancelled){result=identity;status="Добавлен аккаунт "+identity.session.getUsername();}
   }catch(Exception e){if(!status.contains("HTTP"))status="Вход не выполнен • "+stage;}
   finally{code="";done=true;}
  });
 }
}
