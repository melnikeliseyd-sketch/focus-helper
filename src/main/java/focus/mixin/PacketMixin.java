package focus.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.*;
import focus.Tools;
@Mixin(ClientPlayNetworkHandler.class)
abstract class PacketMixin {
 @Inject(method="method_49034",at=@At("TAIL"),remap=false)
 private void hit(EntityDamageS2CPacket p,CallbackInfo ci){Tools.hit(p);}
 @Inject(method="method_11087",at=@At("TAIL"),remap=false)
 private void cooldown(CooldownUpdateS2CPacket p,CallbackInfo ci){Tools.cooldown(p);}
}
