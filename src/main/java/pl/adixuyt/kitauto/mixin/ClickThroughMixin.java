package pl.adixuyt.kitauto.mixin;

import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.adixuyt.kitauto.PriorityItemUtil;

/**
 * Soup and fire charges retain their existing click-through behavior.
 * Golden apples and ender pearls are used through levers only.
 */
@Mixin(MinecraftClient.class)
public abstract class ClickThroughMixin {
    @Shadow
    private int itemUseCooldown;

    private static boolean kitAuto$isAimedAtLever(MinecraftClient client) {
        if (client.world == null || !(client.crosshairTarget instanceof BlockHitResult hit)) {
            return false;
        }
        return client.world.getBlockState(hit.getBlockPos()).isOf(Blocks.LEVER);
    }

    @Inject(method = "doItemUse", at = @At("HEAD"), cancellable = true)
    private void kitAuto$useItemThroughTargets(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        ClientPlayerEntity player = client.player;
        if (player == null || client.interactionManager == null) return;

        boolean aimedAtLever = kitAuto$isAimedAtLever(client);
        Hand hand;
        if (PriorityItemUtil.hasLegacyPriorityItem(player, Hand.MAIN_HAND)
                || (aimedAtLever && PriorityItemUtil.hasLeverPriorityItem(player, Hand.MAIN_HAND))) {
            hand = Hand.MAIN_HAND;
        } else if (player.getMainHandStack().isEmpty()
                && (PriorityItemUtil.hasLegacyPriorityItem(player, Hand.OFF_HAND)
                || (aimedAtLever && PriorityItemUtil.hasLeverPriorityItem(player, Hand.OFF_HAND)))) {
            hand = Hand.OFF_HAND;
        } else {
            return;
        }

        ci.cancel();
        if (client.interactionManager.isBreakingBlock()) return;

        // Preserve the existing use cadence; only bypass the targeted block.
        itemUseCooldown = 0;
        client.interactionManager.interactItem(player, hand);
    }
}
