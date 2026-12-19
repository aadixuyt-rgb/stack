package pl.adixuyt.kitauto;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/**
 * Checks which held items should take priority over normal right-click targets.
 */
public final class PriorityItemUtil {
    private PriorityItemUtil() {
    }

    private static ItemStack getLocalPlayerStack(PlayerEntity player, Hand hand) {
        if (player == null || player != MinecraftClient.getInstance().player) {
            return ItemStack.EMPTY;
        }
        return player.getStackInHand(hand);
    }

    /** Existing click-through behavior for soup and fire charges. */
    public static boolean hasLegacyPriorityItem(PlayerEntity player, Hand hand) {
        ItemStack stack = getLocalPlayerStack(player, hand);
        return stack.isOf(Items.BEETROOT_SOUP) || stack.isOf(Items.FIRE_CHARGE);
    }

    /**
     * Enchanted golden apples and ender pearls are always used on right-click,
     * regardless of whether the crosshair points at a block or an entity.
     */
    public static boolean hasUsePriorityItem(PlayerEntity player, Hand hand) {
        ItemStack stack = getLocalPlayerStack(player, hand);
        return stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)
                || stack.isOf(Items.ENDER_PEARL);
    }

    /** Combined check retained for callers that need either priority group. */
    public static boolean hasPriorityItem(PlayerEntity player, Hand hand) {
        return hasLegacyPriorityItem(player, hand) || hasUsePriorityItem(player, hand);
    }
}
