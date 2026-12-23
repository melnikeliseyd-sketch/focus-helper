package focus.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.scoreboard.ScoreboardObjective;
@Mixin(InGameHud.class)
abstract class BoardMixin {
 @Inject(method="method_1757",at=@At("HEAD"),cancellable=true,remap=false)
 private void board(DrawContext g,ScoreboardObjective o,CallbackInfo ci){if(focus.Board.replace(g,o))ci.cancel();}
}
