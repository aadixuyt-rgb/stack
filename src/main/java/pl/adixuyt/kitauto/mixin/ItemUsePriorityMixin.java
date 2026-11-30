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
 * Passes through every block interaction while beetroot soup is held.
 * Vanilla then continues to the normal item-use path.
 */
@Mixin(ClientPlayerInteractionManager.class)
public abstract class ItemUsePriorityMixin {
    @Inject(method = "interactBlock", at = @At("HEAD"), cancellable = true)
    private void kitAuto$skipBlockTarget(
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
