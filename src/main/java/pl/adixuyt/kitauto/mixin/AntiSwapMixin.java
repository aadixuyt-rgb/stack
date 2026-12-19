package pl.adixuyt.kitauto.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.adixuyt.kitauto.AntiSwapFeature;

/**
 * When AntiSwap is enabled and a totem is in the offhand, F may swap it only
 * with a fishing rod, lever, or another totem in the player's own inventory.
 */
@Mixin(ClientPlayerInteractionManager.class)
public abstract class AntiSwapMixin {
    @Inject(method = "clickSlot", at = @At("HEAD"), cancellable = true)
    private void kitAuto$protectTotemOffhand(
            int syncId,
            int slotId,
            int button,
            SlotActionType actionType,
            PlayerEntity player,
            CallbackInfo ci
    ) {
        if (!AntiSwapFeature.isEnabled()
                || player == null
                || player != MinecraftClient.getInstance().player
                || actionType != SlotActionType.SWAP
                || button != 40
                || !player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            return;
        }

        // Restrict this protection to the player's own inventory screen.
        if (!(player.currentScreenHandler instanceof PlayerScreenHandler handler)
                || syncId != handler.syncId
                || slotId < 0
                || slotId >= handler.slots.size()) {
            return;
        }

        Slot targetSlot = handler.getSlot(slotId);
        if (targetSlot.inventory != player.getInventory() || slotId == 45) {
            return;
        }

        ItemStack targetStack = targetSlot.getStack();
        boolean allowedSwap = targetStack.isOf(Items.FISHING_ROD)
                || targetStack.isOf(Items.LEVER)
                || targetStack.isOf(Items.TOTEM_OF_UNDYING);

        if (!allowedSwap) {
            ci.cancel();
        }
    }
}
