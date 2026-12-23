package focus;
import java.util.*;
import java.util.concurrent.*;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.*;
import net.minecraft.client.session.report.*;
import net.minecraft.client.session.telemetry.TelemetryManager;
import net.minecraft.client.network.SocialInteractionsManager;
import net.minecraft.client.realms.*;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.yggdrasil.*;
import focus.mixin.*;
final class Identity {
 final Session session;final UserApiService api;final CompletableFuture<UserApiService.UserProperties> properties;
 final CompletableFuture<ProfileResult> profile;final ProfileKeys keys;final long expires;
 Identity(Session s,UserApiService a,CompletableFuture<UserApiService.UserProperties> p,CompletableFuture<ProfileResult> f,ProfileKeys k,long exp){
  session=s;api=a;properties=p;profile=f;keys=k;expires=exp;
 }
 static Identity original(MinecraftClient c){
  var access=(AccountAccess)(Object)c;
  return new Identity(c.getSession(),access.focusGetApi(),access.focusGetProperties(),access.focusGetProfile(),c.getProfileKeys(),Long.MAX_VALUE);
 }
 static Identity local(String name){
  if(!name.matches("[a-zA-Z0-9_]{3,16}"))throw new IllegalArgumentException();
  var id=UUID.nameUUIDFromBytes(("OfflinePlayer:"+name).getBytes(StandardCharsets.UTF_8));
  return new Identity(new Session(name,id,"0",Optional.empty(),Optional.empty()),UserApiService.OFFLINE,CompletableFuture.completedFuture(UserApiService.OFFLINE_PROPERTIES),CompletableFuture.completedFuture(null),ProfileKeys.MISSING,Long.MAX_VALUE);
 }
 static Identity online(MinecraftClient c,String name,UUID id,String token,long exp)throws Exception{
  var api=new YggdrasilAuthenticationService(c.getNetworkProxy()).createUserApiService(token);
  var props=api.fetchProperties();
  var s=new Session(name,id,token,Optional.empty(),Optional.empty());
  var result=c.getApiServices().sessionService().fetchProfile(id,true);
  if(result==null)throw new IllegalStateException();
  return new Identity(s,api,CompletableFuture.completedFuture(props),CompletableFuture.completedFuture(result),ProfileKeys.create(api,s,c.runDirectory.toPath()),exp);
 }
 void activate(MinecraftClient c){
  if(c.world!=null||c.getNetworkHandler()!=null||!(c.currentScreen instanceof Accounts))throw new IllegalStateException();
  var old=original(c);
  try{install(c);}catch(RuntimeException ex){old.install(c);throw ex;}
 }
 private void install(MinecraftClient c){
  var access=(AccountAccess)(Object)c;
  var social=new SocialInteractionsManager(c,api);
  var reports=AbuseReportContext.create(ReporterEnvironment.ofIntegratedServer(),api);
  var telemetry=new TelemetryManager(c,api,session);
  var old=c.getTelemetryManager();
  access.focusSetSession(session);access.focusSetApi(api);access.focusSetProperties(properties);access.focusSetProfile(profile);
  access.focusSetKeys(keys);access.focusSetSocial(social);access.focusSetReports(reports);access.focusSetTelemetry(telemetry);
  RealmsAccess.focusClear(null);access.focusSetRealms(new RealmsPeriodicCheckers(RealmsClient.createRealmsClient(c)));
  old.close();
 }
}
