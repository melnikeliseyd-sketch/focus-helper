package focus.mixin;
import focus.Extra;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.*;
import net.minecraft.client.render.entity.state.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.hud.*;
import net.minecraft.client.gui.screen.*;
import net.minecraft.client.gui.widget.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.*;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.text.*;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.TntEntity;
import java.util.*;

@Mixin(LightmapTextureManager.class)
abstract class GammaMixin {
 @Redirect(method="method_3313",at=@At(value="INVOKE",target="Ljava/lang/Double;floatValue()F",ordinal=1),remap=false)
 private float focusLight(Double d){return Extra.gamma(d.floatValue());}
}
@Mixin(GameRenderer.class)
abstract class ViewMixin {
 @Inject(method="method_3196",at=@At("RETURN"),cancellable=true,remap=false)
 private void zoom(CallbackInfoReturnable<Float> c){c.setReturnValue(Extra.fov(c.getReturnValue()));}
 @Inject(method="method_3192",at=@At("HEAD"),remap=false)
 private void smooth(CallbackInfo c){Extra.frame();}
}
@Mixin(net.minecraft.client.Mouse.class)
abstract class MouseViewMixin {
 @Redirect(method="method_1606",at=@At(value="INVOKE",target="Lnet/minecraft/class_746;method_5872(DD)V"),remap=false)
 private void focusLook(ClientPlayerEntity p,double x,double y){if(!Extra.look(x,y))p.changeLookDirection(x,y);}
 @Redirect(method="method_1598",at=@At(value="INVOKE",target="Lnet/minecraft/class_437;method_25401(DDDD)Z"),remap=false)
 private boolean focusScroll(Screen s,double x,double y,double h,double v){return Extra.scroll(s,x,y,h,v);}
}
@Mixin(Camera.class)
abstract class OrbitMixin {
 @ModifyArg(method="method_19321",at=@At(value="INVOKE",target="Lnet/minecraft/class_4184;method_19325(FF)V",ordinal=1),index=0,remap=false)
 private float focusYaw(float a){return Extra.angle(a,false);}
 @ModifyArg(method="method_19321",at=@At(value="INVOKE",target="Lnet/minecraft/class_4184;method_19325(FF)V",ordinal=1),index=1,remap=false)
 private float focusPitch(float a){return Extra.angle(a,true);}
}
@Mixin(InGameHud.class)
abstract class HotMixin {
 @ModifyArg(method="method_1759",at=@At(value="INVOKE",target="Lnet/minecraft/class_332;method_52706(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIII)V",ordinal=1),index=2,remap=false)
 private int focusSlide(int x){return Extra.slide(x);}
}
@Mixin(InGameOverlayRenderer.class)
abstract class FireMixin {
 @ModifyArg(method="method_23070",at=@At(value="INVOKE",target="Lnet/minecraft/class_4587;method_46416(FFF)V"),index=1,remap=false)
 private static float focusFireHeight(float y){return Extra.on(36)?y-(100-Extra.value("fire.size",45,5,100))*.006f:y;}
 @ModifyArg(method="method_23070",at=@At(value="INVOKE",target="Lnet/minecraft/class_4588;method_22915(FFFF)Lnet/minecraft/class_4588;"),index=0,remap=false)
 private static float focusRed(float v){return Extra.fire(0,v);}
 @ModifyArg(method="method_23070",at=@At(value="INVOKE",target="Lnet/minecraft/class_4588;method_22915(FFFF)Lnet/minecraft/class_4588;"),index=1,remap=false)
 private static float focusGreen(float v){return Extra.fire(1,v);}
 @ModifyArg(method="method_23070",at=@At(value="INVOKE",target="Lnet/minecraft/class_4588;method_22915(FFFF)Lnet/minecraft/class_4588;"),index=2,remap=false)
 private static float focusBlue(float v){return Extra.fire(2,v);}
}
@Mixin(TntEntityRenderer.class)
abstract class TimerMixin {
 @Inject(method="method_62558",at=@At("TAIL"),remap=false)
 private void focusTimer(TntEntity t,TntEntityRenderState s,float dt,CallbackInfo ci){
  if(!Extra.on(34)||s.squaredDistanceToCamera>4096)return;
  var name=t.hasCustomName()?t.getName().copy().append("  "):Text.empty();
  s.displayName=name.append(Text.literal(String.format(Locale.ROOT,"%.1f с",Math.max(0,t.getFuse()-dt)/20f)).withColor(0xff7575));
  if(s.nameLabelPos==null)s.nameLabelPos=new net.minecraft.util.math.Vec3d(0,s.height,0);
  s.sneaking=true;
 }
}
@Mixin(ItemEntityRenderer.class)
abstract class DropMixin {
 @org.spongepowered.asm.mixin.Unique private final Map<ItemEntityRenderState,Boolean> focusDrops=new WeakHashMap<>();
 @Inject(method="method_62470",at=@At("TAIL"),remap=false)
 private void focusDrop(ItemEntity e,ItemEntityRenderState s,float dt,CallbackInfo ci){if(Extra.on(30))focusDrops.put(s,Extra.drop(e.getStack()));}
 @Inject(method="method_3996",at=@At(value="INVOKE",target="Lnet/minecraft/class_4587;method_22903()V",shift=At.Shift.AFTER),remap=false)
 private void focusSize(ItemEntityRenderState s,MatrixStack m,net.minecraft.client.render.command.OrderedRenderCommandQueue q,net.minecraft.client.render.state.CameraRenderState c,CallbackInfo ci){
  if(Extra.on(30)&&Boolean.TRUE.equals(focusDrops.get(s))){float z=Extra.value("drop.scale",175,100,400)/100f;m.scale(z,z,z);}
 }
}
@Mixin(GameMenuScreen.class)
abstract class ExitMixin {
 @Inject(method="method_72129",at=@At("HEAD"),cancellable=true,remap=false)
 private void focusExit(CallbackInfo ci){if(Extra.confirm(null))ci.cancel();}
}
@Mixin(ClientPlayNetworkHandler.class)
abstract class LobbyMixin {
 @Inject(method="method_45730",at=@At("HEAD"),cancellable=true,remap=false)
 private void focusLobby(String command,CallbackInfo ci){if(Extra.confirm(command))ci.cancel();}
}
@Mixin(TitleScreen.class)
abstract class HomeMixin {
 @Redirect(method="method_25394",at=@At(value="INVOKE",target="Lnet/minecraft/class_442;method_57728(Lnet/minecraft/class_332;F)V"),remap=false)
 private void focusWall(TitleScreen title,DrawContext g,float dt){Extra.wall(g);}
}
@Mixin(PressableWidget.class)
abstract class KeysMixin {
 @Inject(method="method_75794",at=@At("HEAD"),cancellable=true,remap=false)
 private void focusStyle(DrawContext g,CallbackInfo ci){if(Extra.button((PressableWidget)(Object)this,g))ci.cancel();}
}
@Mixin(TextRenderer.class)
abstract class MaskMixin {
 @ModifyVariable(method={"method_71796","method_27521"},at=@At("HEAD"),argsOnly=true,ordinal=0,remap=false)
 private String focusString(String s){return Extra.mask(s);}
 @ModifyVariable(method={"method_71795","method_22942"},at=@At("HEAD"),argsOnly=true,ordinal=0,remap=false)
 private OrderedText focusText(OrderedText s){return Extra.mask(s);}
}
