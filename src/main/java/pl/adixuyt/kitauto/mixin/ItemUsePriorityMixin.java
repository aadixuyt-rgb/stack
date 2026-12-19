package pl.adixuyt.kitauto.mixin;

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
 * Priority consumables skip the targeted block interaction so the game can
 * perform the item's normal use action instead.
 */
@Mixin(ClientPlayerInteractionManager.class)
public abstract class ItemUsePriorityMixin {
    @Unique
    private static boolean kitAuto$hasPriorityItem(PlayerEntity player) {
        return PriorityItemUtil.hasLegacyPriorityItem(player, Hand.MAIN_HAND)
                || PriorityItemUtil.hasLegacyPriorityItem(player, Hand.OFF_HAND)
                || PriorityItemUtil.hasUsePriorityItem(player, Hand.MAIN_HAND)
                || PriorityItemUtil.hasUsePriorityItem(player, Hand.OFF_HAND);
    }

    @Inject(method = "interactBlock", at = @At("HEAD"), cancellable = true)
    private void kitAuto$skipBlockInteraction(
            ClientPlayerEntity player,
            Hand hand,
            BlockHitResult hitResult,
            CallbackInfoReturnable<ActionResult> cir
    ) {
        if (kitAuto$hasPriorityItem(player)) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }
}
