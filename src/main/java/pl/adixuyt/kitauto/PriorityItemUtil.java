package pl.adixuyt.kitauto;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/**
 * Shared check for items that bypass normal right-click target interactions.
 */
public final class PriorityItemUtil {
    private PriorityItemUtil() {
    }

    public static boolean hasPriorityItem(PlayerEntity player, Hand hand) {
        if (player == null || player != MinecraftClient.getInstance().player) {
            return false;
        }

        ItemStack stack = player.getStackInHand(hand);
        return stack.isOf(Items.FIRE_CHARGE) || stack.isOf(Items.BEETROOT_SOUP);
    }
}
