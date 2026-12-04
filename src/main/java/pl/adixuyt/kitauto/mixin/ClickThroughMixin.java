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
 * With beetroot soup or a fire charge in hand, a right click ignores whatever
 * is under the crosshair (blocks, minecarts, other entities) and only uses the
 * held item.
 */
@Mixin(MinecraftClient.class)
public abstract class ClickThroughMixin {
    @Shadow
    private int itemUseCooldown;

    @Inject(method = "doItemUse", at = @At("HEAD"), cancellable = true)
    private void kitAuto$useItemThroughTargets(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        ClientPlayerEntity player = client.player;
        if (player == null || client.interactionManager == null) return;

        Hand hand;
        if (PriorityItemUtil.hasPriorityItem(player, Hand.MAIN_HAND)) {
            hand = Hand.MAIN_HAND;
        } else if (player.getMainHandStack().isEmpty()
                && PriorityItemUtil.hasPriorityItem(player, Hand.OFF_HAND)) {
            hand = Hand.OFF_HAND;
        } else {
            return;
        }

        ci.cancel();
        if (client.interactionManager.isBreakingBlock()) return;

        // Do not impose a separate tap cooldown here. Individual taps after
        // releasing right-click are allowed immediately; the shared state
        // limits only repeated uses during one continuous hold.
        itemUseCooldown = 0;
        client.interactionManager.interactItem(player, hand);
    }
}
