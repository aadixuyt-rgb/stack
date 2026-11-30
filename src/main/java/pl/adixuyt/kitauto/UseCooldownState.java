package pl.adixuyt.kitauto;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

/**
 * Applies an independent one-second cooldown to beetroot soup and fire
 * charge use attempts. A blocked attempt is not sent again until its timer ends.
 */
public final class UseCooldownState {
    private static final long COOLDOWN_NANOS = 1_000_000_000L;

    private static long lastSoupAttemptNanos;
    private static long lastFireChargeAttemptNanos;

    private UseCooldownState() {
    }

    /**
     * Returns true while the held item's one-second cooldown is active.
     * Otherwise starts that item's cooldown for this attempt.
     */
    public static boolean shouldBlockUse(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        long now = System.nanoTime();

        if (stack.isOf(Items.BEETROOT_SOUP)) {
            if (isCoolingDown(lastSoupAttemptNanos, now)) {
                return true;
            }
            lastSoupAttemptNanos = now;
            return false;
        }

        if (stack.isOf(Items.FIRE_CHARGE)) {
            if (isCoolingDown(lastFireChargeAttemptNanos, now)) {
                return true;
            }
            lastFireChargeAttemptNanos = now;
            return false;
        }

        return false;
    }

    private static boolean isCoolingDown(long lastAttemptNanos, long now) {
        return lastAttemptNanos != 0L && now - lastAttemptNanos < COOLDOWN_NANOS;
    }

    // Cooldown starts at interactItem HEAD.
    public static void finishUse(Hand hand, ActionResult result) {
        // Intentionally empty.
    }

    // Moving items in the inventory is not an interaction attempt.
    public static void observeInventory(MinecraftClient client) {
        // Intentionally empty.
    }
}
