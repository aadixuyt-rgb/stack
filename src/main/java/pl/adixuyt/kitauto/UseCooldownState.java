package pl.adixuyt.kitauto;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

/**
 * Applies a one-second cooldown from the moment the player attempts to use
 * beetroot soup. The interaction result does not matter.
 */
public final class UseCooldownState {
    private static final long COOLDOWN_NANOS = 1_000_000_000L;
    private static long lastSoupAttemptNanos;

    private UseCooldownState() {
    }

    /**
     * Returns true when beetroot soup is cooling down. Otherwise starts its
     * cooldown at the beginning of the interaction attempt.
     */
    public static boolean shouldBlockUse(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (!stack.isOf(Items.BEETROOT_SOUP)) {
            return false;
        }

        long now = System.nanoTime();
        if (lastSoupAttemptNanos != 0L
                && now - lastSoupAttemptNanos < COOLDOWN_NANOS) {
            return true;
        }

        lastSoupAttemptNanos = now;
        return false;
    }

    public static void finishUse(Hand hand, ActionResult result) {
        // Cooldown starts at interaction HEAD.
    }

    public static void observeInventory(MinecraftClient client) {
        // Inventory changes are not item-use attempts.
    }
}
