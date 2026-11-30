package pl.adixuyt.kitauto.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.adixuyt.kitauto.PriorityItemUtil;

/**
 * Cancels the complete right-click handling path while beetroot soup or a
 * fire charge is held, without invoking item use or target interactions.
 */
@Mixin(MinecraftClient.class)
public abstract class PriorityItemUseMixin {
    @Inject(method = "doItemUse", at = @At("HEAD"), cancellable = true)
    private void kitAuto$skipAllRightClickActions(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        if (client.player == null) {
            return;
        }

        if (PriorityItemUtil.hasPriorityItem(client.player, Hand.MAIN_HAND)
                || PriorityItemUtil.hasPriorityItem(client.player, Hand.OFF_HAND)) {
            ci.cancel();
        }
    }
}
