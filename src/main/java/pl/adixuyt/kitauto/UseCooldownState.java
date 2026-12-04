package pl.adixuyt.kitauto;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/**
 * Limits repeated Fire Charge and beetroot soup use only while right-click
 * remains held. A release resets the shared 1.5-second interval.
 */
public final class UseCooldownState {
    private static final long HOLD_INTERVAL_NANOS = 1_500_000_000L;
    private static long lastAllowedUseNanos;

    private UseCooldownState() {
    }

    /**
     * Returns true only when this is a repeated use during one continuous
     * right-click hold and the 1.5-second interval has not elapsed.
     */
    public static boolean shouldBlockUse(PlayerEntity player, Hand hand) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (player != client.player) return false;

        ItemStack stack = player.getStackInHand(hand);
        if (!stack.isOf(Items.BEETROOT_SOUP) && !stack.isOf(Items.FIRE_CHARGE)) {
            return false;
        }

        if (!client.options.useKey.isPressed()) {
            lastAllowedUseNanos = 0L;
            return false;
        }

        long now = System.nanoTime();
        if (lastAllowedUseNanos != 0L
                && now - lastAllowedUseNanos < HOLD_INTERVAL_NANOS) {
            return true;
        }

        lastAllowedUseNanos = now;
        return false;
    }

    /** Called every client tick as a fallback release check. */
    public static void observeRightClick(MinecraftClient client) {
        if (client == null || !client.options.useKey.isPressed()) {
            reset();
        }
    }

    /** Called directly by the key binding when right-click is released. */
    public static void reset() {
        lastAllowedUseNanos = 0L;
    }
}
