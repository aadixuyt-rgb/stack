package pl.adixuyt.kitauto;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/**
 * Checks whether a held item should bypass right-click target interactions.
 */
public final class PriorityItemUtil {
    private PriorityItemUtil() {
    }

    public static boolean hasPriorityItem(PlayerEntity player, Hand hand) {
        if (player == null || player != MinecraftClient.getInstance().player) {
            return false;
        }

        ItemStack stack = player.getStackInHand(hand);
        return stack.isOf(Items.BEETROOT_SOUP)
                || stack.isOf(Items.FIRE_CHARGE)
                || stack.isOf(Items.GOLDEN_APPLE)
                || stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)
                || stack.isOf(Items.ENDER_PEARL);
    }
}
