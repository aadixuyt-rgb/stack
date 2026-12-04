package pl.adixuyt.kitauto.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.adixuyt.kitauto.UseCooldownState;

/**
 * Uses actual mouse/key state transitions, so clicks shorter than one game
 * tick still reset the held-use interval correctly.
 */
@Mixin(KeyBinding.class)
public abstract class UseKeyReleaseMixin {
    @Inject(method = "setPressed", at = @At("HEAD"))
    private void kitAuto$resetOnUseKeyStateChange(boolean pressed, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        KeyBinding binding = (KeyBinding) (Object) this;

        if (client.options != null
                && binding == client.options.useKey
                && binding.isPressed() != pressed) {
            UseCooldownState.reset();
        }
    }
}
