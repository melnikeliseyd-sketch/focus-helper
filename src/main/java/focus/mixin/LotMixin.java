package focus.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.screen.slot.Slot;
@Mixin(HandledScreen.class)
abstract class LotMixin {
 @Inject(method="method_2385",at=@At("TAIL"),remap=false)
 private void lot(DrawContext g,Slot slot,int x,int y,CallbackInfo ci){focus.Tools.lot(g,slot);}
}
