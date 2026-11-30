package pl.adixuyt.kitauto.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Direction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.adixuyt.kitauto.PriorityItemUtil;

/**
 * For beetroot soup and fire charges, temporarily treats the crosshair target
 * as a miss while vanilla handles one right-click. This bypasses block and
 * entity interactions but still lets vanilla call interactItem and send the
 * ordinary item-use packet to the server.
 */
@Mixin(MinecraftClient.class)
public abstract class ItemUsePriorityMixin {
    @Unique
    private HitResult kitAuto$originalCrosshairTarget;

    @Unique
    private boolean kitAuto$targetTemporarilyReplaced;

    @Inject(method = "doItemUse", at = @At("HEAD"))
    private void kitAuto$bypassTargetForPriorityItems(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        if (client.player == null || client.world == null) {
            return;
        }

        boolean priorityItem =
                PriorityItemUtil.hasPriorityItem(client.player, Hand.MAIN_HAND)
                || PriorityItemUtil.hasPriorityItem(client.player, Hand.OFF_HAND);

        if (!priorityItem) {
            return;
        }

        kitAuto$originalCrosshairTarget = client.crosshairTarget;
        client.crosshairTarget = BlockHitResult.createMissed(
                client.player.getEyePos(),
                Direction.UP,
                client.player.getBlockPos()
        );
        kitAuto$targetTemporarilyReplaced = true;
    }

    @Inject(method = "doItemUse", at = @At("RETURN"))
    private void kitAuto$restoreOriginalTarget(CallbackInfo ci) {
        if (!kitAuto$targetTemporarilyReplaced) {
            return;
        }

        MinecraftClient client = (MinecraftClient) (Object) this;
        client.crosshairTarget = kitAuto$originalCrosshairTarget;
        kitAuto$originalCrosshairTarget = null;
        kitAuto$targetTemporarilyReplaced = false;
    }
}
