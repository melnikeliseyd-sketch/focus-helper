package focus.mixin;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.*;
import net.minecraft.client.session.report.AbuseReportContext;
import net.minecraft.client.session.telemetry.TelemetryManager;
import net.minecraft.client.network.SocialInteractionsManager;
import net.minecraft.client.realms.RealmsPeriodicCheckers;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.yggdrasil.ProfileResult;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(MinecraftClient.class)
public interface AccountAccess {
 @Accessor(value="field_26902",remap=false) UserApiService focusGetApi();
 @Accessor(value="field_47680",remap=false) CompletableFuture<UserApiService.UserProperties> focusGetProperties();
 @Accessor(value="field_45899",remap=false) CompletableFuture<ProfileResult> focusGetProfile();
 @Mutable @Accessor(value="field_1726",remap=false) void focusSetSession(Session s);
 @Mutable @Accessor(value="field_26902",remap=false) void focusSetApi(UserApiService a);
 @Mutable @Accessor(value="field_47680",remap=false) void focusSetProperties(CompletableFuture<UserApiService.UserProperties> p);
 @Mutable @Accessor(value="field_45899",remap=false) void focusSetProfile(CompletableFuture<ProfileResult> p);
 @Mutable @Accessor(value="field_39068",remap=false) void focusSetKeys(ProfileKeys p);
 @Mutable @Accessor(value="field_26842",remap=false) void focusSetSocial(SocialInteractionsManager s);
 @Mutable @Accessor(value="field_41331",remap=false) void focusSetTelemetry(TelemetryManager t);
 @Accessor(value="field_39492",remap=false) void focusSetReports(AbuseReportContext a);
 @Mutable @Accessor(value="field_39718",remap=false) void focusSetRealms(RealmsPeriodicCheckers r);
}
