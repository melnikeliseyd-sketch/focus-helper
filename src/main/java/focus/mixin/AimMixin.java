package focus.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
@Mixin(InGameHud.class)
abstract class AimMixin {
 @Inject(method="method_1736",at=@At("HEAD"),cancellable=true,remap=false)
 private void aim(DrawContext g,RenderTickCounter t,CallbackInfo ci){if(focus.Tools.custom())ci.cancel();}
}
