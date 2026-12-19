package pl.adixuyt.kitauto.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.adixuyt.kitauto.PriorityItemUtil;

/**
 * Enchanted golden apples and ender pearls are used before any targeted block
 * or entity interaction, preventing screens such as sign or minecart GUIs
 * from opening while either item is held.
 *
 * Beetroot soup and fire charges keep their previous behavior.
 */
@Mixin(MinecraftClient.class)
public abstract class ClickThroughMixin {
    @Shadow
    private int itemUseCooldown;

    @Inject(method = "doItemUse", at = @At("HEAD"), cancellable = true)
    private void kitAuto$useItemBeforeTargetInteraction(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        ClientPlayerEntity player = client.player;
        if (player == null || client.interactionManager == null) return;

        Hand hand;
        if (PriorityItemUtil.hasLegacyPriorityItem(player, Hand.MAIN_HAND)
                || PriorityItemUtil.hasUsePriorityItem(player, Hand.MAIN_HAND)) {
            hand = Hand.MAIN_HAND;
        } else if (player.getMainHandStack().isEmpty()
                && PriorityItemUtil.hasLegacyPriorityItem(player, Hand.OFF_HAND)) {
            hand = Hand.OFF_HAND;
        } else if (PriorityItemUtil.hasUsePriorityItem(player, Hand.OFF_HAND)) {
            hand = Hand.OFF_HAND;
        } else {
            return;
        }

        // Cancel vanilla block/entity targeting and send a normal item-use action.
        ci.cancel();
        itemUseCooldown = 0;
        client.interactionManager.interactItem(player, hand);
    }
}
