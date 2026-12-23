package focus.mixin;
import focus.Shake;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
@Mixin(GameRenderer.class)
abstract class ShakeMixin {
 // Only the damage roll. Leave the death animation and yaw transforms intact.
 @ModifyArg(method="method_3198",at=@At(value="INVOKE",target="Lnet/minecraft/class_7833;rotationDegrees(F)Lorg/joml/Quaternionf;",ordinal=2),index=0,remap=false)
 private float focusHurt(float value){return Shake.apply(0,value);}
 @ModifyArg(method="method_3186",at=@At(value="INVOKE",target="Lnet/minecraft/class_4587;method_46416(FFF)V"),index=0,remap=false)
 private float focusSide(float value){return Shake.apply(1,value);}
 @ModifyArg(method="method_3186",at=@At(value="INVOKE",target="Lnet/minecraft/class_4587;method_46416(FFF)V"),index=1,remap=false)
 private float focusUp(float value){return Shake.apply(2,value);}
 @ModifyArg(method="method_3186",at=@At(value="INVOKE",target="Lnet/minecraft/class_7833;rotationDegrees(F)Lorg/joml/Quaternionf;",ordinal=0),index=0,remap=false)
 private float focusRoll(float value){return Shake.apply(3,value);}
 @ModifyArg(method="method_3186",at=@At(value="INVOKE",target="Lnet/minecraft/class_7833;rotationDegrees(F)Lorg/joml/Quaternionf;",ordinal=1),index=0,remap=false)
 private float focusPitch(float value){return Shake.apply(4,value);}
}
