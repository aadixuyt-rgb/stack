package pl.adixuyt.kitauto.mixin;

import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.adixuyt.kitauto.PriorityItemUtil;

/**
 * Soup and fire charges keep their existing click-through behavior.
 * Golden apples and ender pearls bypass only a targeted lever.
 */
@Mixin(ClientPlayerInteractionManager.class)
public abstract class ItemUsePriorityMixin {
    @Unique
    private static boolean kitAuto$hasLegacyPriorityItem(PlayerEntity player) {
        return PriorityItemUtil.hasLegacyPriorityItem(player, Hand.MAIN_HAND)
                || PriorityItemUtil.hasLegacyPriorityItem(player, Hand.OFF_HAND);
    }

    @Unique
    private static boolean kitAuto$hasLeverPriorityItem(PlayerEntity player) {
        return PriorityItemUtil.hasLeverPriorityItem(player, Hand.MAIN_HAND)
                || PriorityItemUtil.hasLeverPriorityItem(player, Hand.OFF_HAND);
    }

    @Inject(method = "interactBlock", at = @At("HEAD"), cancellable = true)
    private void kitAuto$skipBlockInteraction(
            ClientPlayerEntity player,
            Hand hand,
            BlockHitResult hitResult,
            CallbackInfoReturnable<ActionResult> cir
    ) {
        boolean isLever = player.getWorld()
                .getBlockState(hitResult.getBlockPos())
                .isOf(Blocks.LEVER);

        if (kitAuto$hasLegacyPriorityItem(player)
                || (isLever && kitAuto$hasLeverPriorityItem(player))) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }
}
