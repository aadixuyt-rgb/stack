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
 * When beetroot soup or a fire charge is held, skip the targeted block
 * interaction. Returning PASS lets vanilla continue to interactItem(), which
 * sends the normal item-use request to the server.
 */
@Mixin(ClientPlayerInteractionManager.class)
public abstract class ItemUsePriorityMixin {
    @Unique
    private static boolean kitAuto$hasPriorityItemInEitherHand(PlayerEntity player) {
        return PriorityItemUtil.hasPriorityItem(player, Hand.MAIN_HAND)
                || PriorityItemUtil.hasPriorityItem(player, Hand.OFF_HAND);
    }

    @Inject(method = "interactBlock", at = @At("HEAD"), cancellable = true)
    private void kitAuto$skipBlockInteraction(
            ClientPlayerEntity player,
            Hand hand,
            BlockHitResult hitResult,
            CallbackInfoReturnable<ActionResult> cir
    ) {
        if (kitAuto$hasPriorityItemInEitherHand(player)) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }
}
