package pl.adixuyt.kitauto.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.adixuyt.kitauto.IronAxeTargetUtil;

/**
 * Re-targets past players right after vanilla picks the crosshair target.
 * Priority 2000 (default 1000) makes this run after other mods that also
 * rewrite the target at RETURN (e.g. Web Guard), so they cannot undo it.
 */
@Mixin(value = GameRenderer.class, priority = 2000)
public abstract class IgnorePlayersWithAxeMixin {
    @Inject(method = "updateCrosshairTarget", at = @At("RETURN"))
    private void kitAuto$ignorePlayersWithIronAxe(float tickDelta, CallbackInfo ci) {
        IronAxeTargetUtil.apply(MinecraftClient.getInstance(), tickDelta);
    }
}
