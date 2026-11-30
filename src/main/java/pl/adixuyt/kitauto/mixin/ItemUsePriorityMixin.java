package pl.adixuyt.kitauto.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.adixuyt.kitauto.PriorityItemUtil;

/**
 * Temporarily removes the crosshair target while a priority item is used.
 * This makes vanilla take its normal interactItem path instead of interacting
 * with the targeted block or entity. The original target is restored as soon
 * as the right-click handling finishes.
 */
@Mixin(MinecraftClient.class)
public abstract class ItemUsePriorityMixin {
    @Unique
    private HitResult kitAuto$originalCrosshairTarget;

    @Unique
    private boolean kitAuto$targetTemporarilyCleared;

    @Inject(method = "doItemUse", at = @At("HEAD"))
    private void kitAuto$skipBlockAndEntityTargets(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        if (client.player == null) {
            return;
        }

        boolean hasPriorityItem =
                PriorityItemUtil.hasPriorityItem(client.player, Hand.MAIN_HAND)
                || PriorityItemUtil.hasPriorityItem(client.player, Hand.OFF_HAND);

        if (hasPriorityItem) {
            kitAuto$originalCrosshairTarget = client.crosshairTarget;
            client.crosshairTarget = null;
            kitAuto$targetTemporarilyCleared = true;
        }
    }

    @Inject(method = "doItemUse", at = @At("RETURN"))
    private void kitAuto$restoreCrosshairTarget(CallbackInfo ci) {
        if (!kitAuto$targetTemporarilyCleared) {
            return;
        }

        MinecraftClient client = (MinecraftClient) (Object) this;
        client.crosshairTarget = kitAuto$originalCrosshairTarget;
        kitAuto$originalCrosshairTarget = null;
        kitAuto$targetTemporarilyCleared = false;
    }
}
