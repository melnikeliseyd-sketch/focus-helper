package focus.mixin; import focus.Holy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
@Mixin(GameRenderer.class)
abstract class StretchMixin {
 @Inject(method="method_22973(F)Lorg/joml/Matrix4f;",at=@At("RETURN"),remap=false)
 private void focusAspect(float fov,CallbackInfoReturnable<Matrix4f> result){
  float ratio=Holy.aspect();
  if(ratio>0){var matrix=result.getReturnValue();matrix.m00(matrix.m11()/ratio);}
 }
}

