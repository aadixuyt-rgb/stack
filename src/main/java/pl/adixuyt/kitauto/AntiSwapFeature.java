package pl.adixuyt.kitauto;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/**
 * AntiSwap prevents accidental offhand swaps while a totem is held.
 * The feature is enabled by default whenever the player joins a world.
 */
public final class AntiSwapFeature {
    private static boolean enabled = true;
    private static int statusTicks;
    private static Text statusText = Text.literal("Swap ON");

    private AntiSwapFeature() {
    }

    public static void initialize() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("antiswap")
                        .executes(context -> {
                            enabled = !enabled;
                            showStatus(enabled);
                            return 1;
                        }))
        );

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            enabled = true;
            showStatus(true);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (statusTicks > 0) {
                statusTicks--;
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (statusTicks <= 0 || client.player == null) {
                return;
            }

            int x = (client.getWindow().getScaledWidth() - client.textRenderer.getWidth(statusText)) / 2;
            int y = client.getWindow().getScaledHeight() - 68;
            drawContext.drawTextWithShadow(client.textRenderer, statusText, x, y, 0xFFFFFFFF);
        });
    }

    private static void showStatus(boolean state) {
        statusText = Text.literal(state ? "Swap ON" : "Swap OFF");
        statusTicks = 20;
    }

    public static boolean isEnabled() {
        return enabled;
    }
}
