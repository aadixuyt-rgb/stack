package pl.adixuyt.kitauto.mixin;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Skips block interactions while beetroot soup or a fire charge is held.
 * It does not invoke item use; vanilla remains responsible for item-use rules.
 */
@Mixin(ClientPlayerInteractionManager.class)
public abstract class ItemUsePriorityMixin {
    public static boolean kitAuto$hasPriorityItem(PlayerEntity player, Hand hand) {
        if (player == null || player != net.minecraft.client.MinecraftClient.getInstance().player) {
            return false;
        }

        ItemStack stack = player.getStackInHand(hand);
        return stack.isOf(Items.FIRE_CHARGE) || stack.isOf(Items.BEETROOT_SOUP);
    }

    @Inject(method = "interactBlock", at = @At("HEAD"), cancellable = true)
    private void kitAuto$prioritizeHeldItem(
            ClientPlayerEntity player,
            Hand hand,
            BlockHitResult hit,
            CallbackInfoReturnable<ActionResult> cir
    ) {
        if (kitAuto$hasPriorityItem(player, hand)) {
            cir.setReturnValue(ActionResult.PASS);
        }
    }
}
