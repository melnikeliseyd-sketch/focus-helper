package focus.mixin;
import net.minecraft.client.realms.RealmsClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(RealmsClient.class)
public interface RealmsAccess {
 @Accessor(value="field_57916",remap=false) static void focusClear(RealmsClient client){throw new AssertionError();}
}
