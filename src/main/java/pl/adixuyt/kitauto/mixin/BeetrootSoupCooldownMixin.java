package pl.adixuyt.kitauto.mixin;

import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.adixuyt.kitauto.UseCooldownState;

/**
 * Applies the one-second cooldown to beetroot soup item-use attempts.
 */
@Mixin(ClientPlayerInteractionManager.class)
public abstract class BeetrootSoupCooldownMixin {
    @Inject(method = "interactItem", at = @At("HEAD"), cancellable = true)
    private void kitAuto$checkItemUse(
            PlayerEntity player,
            Hand hand,
            CallbackInfoReturnable<ActionResult> cir
    ) {
        ItemStack stack = player.getStackInHand(hand);
        if (stack.isOf(Items.BEETROOT_SOUP)
                && UseCooldownState.shouldBlockUse(player, hand)) {
            cir.setReturnValue(ActionResult.FAIL);
        }
    }

    @Inject(method = "interactItem", at = @At("RETURN"))
    private void kitAuto$finishItemUse(
            PlayerEntity player,
            Hand hand,
            CallbackInfoReturnable<ActionResult> cir
    ) {
        UseCooldownState.finishUse(hand, cir.getReturnValue());
    }
}
