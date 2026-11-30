package pl.adixuyt.kitauto.mixin;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.adixuyt.kitauto.PriorityItemUtil;

/**
 * Skips block interactions while beetroot soup or a fire charge is held.
 * It does not invoke item use; vanilla remains responsible for item-use rules.
 */
@Mixin(ClientPlayerInteractionManager.class)
public abstract class ItemUsePriorityMixin {
    @Inject(method = "interactBlock", at = @At("HEAD"), cancellable = true)
    private void kitAuto$prioritizeHeldItem(
            ClientPlayerEntity player,
            Hand hand,
            BlockHitResult hit,
            CallbackInfoReturnable<ActionResult> cir
    ) {
        if (PriorityItemUtil.hasPriorityItem(player, hand)) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }
}
