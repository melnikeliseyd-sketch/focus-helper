package focus.mixin;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import focus.Move;
@Mixin(ChatScreen.class)
abstract class ChatMixin {
 @Inject(method="method_25394",at=@At("TAIL"),remap=false)
 private void focusDraw(DrawContext g,int x,int y,float dt,CallbackInfo ci){Move.paint(g,x,y,false);}
 @Inject(method="method_25402",at=@At("HEAD"),cancellable=true,remap=false)
 private void focusClick(Click click,boolean twice,CallbackInfoReturnable<Boolean> ci){if(Move.start(click))ci.setReturnValue(true);}
 @Inject(method="method_25432",at=@At("HEAD"),remap=false)
 private void focusLeave(CallbackInfo ci){Move.leave();}
}
