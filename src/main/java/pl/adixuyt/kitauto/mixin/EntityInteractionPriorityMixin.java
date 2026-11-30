package pl.adixuyt.kitauto.mixin;

import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.adixuyt.kitauto.PriorityItemUtil;

/**
 * When beetroot soup or a fire charge is held, skip entity interactions
 * (including vehicle hitboxes). PASS lets vanilla continue to item use.
 */
@Mixin(ClientPlayerInteractionManager.class)
public abstract class EntityInteractionPriorityMixin {
    @Unique
    private static boolean kitAuto$hasPriorityItemInEitherHand(PlayerEntity player) {
        return PriorityItemUtil.hasPriorityItem(player, Hand.MAIN_HAND)
                || PriorityItemUtil.hasPriorityItem(player, Hand.OFF_HAND);
    }

    @Inject(method = "interactEntityAtLocation", at = @At("HEAD"), cancellable = true)
    private void kitAuto$skipEntityAtLocation(
            PlayerEntity player,
            Entity entity,
            EntityHitResult hitResult,
            Hand hand,
            CallbackInfoReturnable<ActionResult> cir
    ) {
        if (kitAuto$hasPriorityItemInEitherHand(player)) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }

    @Inject(method = "interactEntity", at = @At("HEAD"), cancellable = true)
    private void kitAuto$skipEntity(
            PlayerEntity player,
            Entity entity,
            Hand hand,
            CallbackInfoReturnable<ActionResult> cir
    ) {
        if (kitAuto$hasPriorityItemInEitherHand(player)) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }
}
