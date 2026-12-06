package pl.adixuyt.kitauto.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.adixuyt.kitauto.IronAxeTargetUtil;

/**
 * Checks the target once more at the moment of a click, so mining and
 * attacking also go past players with an iron axe, whatever updated the
 * crosshair target before.
 */
@Mixin(value = MinecraftClient.class, priority = 2000)
public abstract class IronAxeClickMixin {
    @Inject(method = "doAttack", at = @At("HEAD"), require = 0)
    private void kitAuto$retargetOnAttack(CallbackInfoReturnable<Boolean> cir) {
        IronAxeTargetUtil.apply((MinecraftClient) (Object) this, 1.0F);
    }

    @Inject(method = "handleBlockBreaking", at = @At("HEAD"), require = 0)
    private void kitAuto$retargetOnBreaking(boolean breaking, CallbackInfo ci) {
        if (breaking) IronAxeTargetUtil.apply((MinecraftClient) (Object) this, 1.0F);
    }
}
