package pl.adixuyt.kitauto.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientCommonNetworkHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.adixuyt.kitauto.AntiSwapFeature;

/**
 * The F key used while playing sends SWAP_ITEM_WITH_OFFHAND directly,
 * instead of using clickSlot(). Filter that packet when AntiSwap protects
 * a totem in the offhand.
 */
@Mixin(ClientCommonNetworkHandler.class)
public abstract class AntiSwapWorldMixin {
    @Inject(method = "sendPacket", at = @At("HEAD"), cancellable = true)
    private void kitAuto$protectTotemDuringGameplay(Packet<?> packet, CallbackInfo ci) {
        if (!AntiSwapFeature.isEnabled()
                || !(packet instanceof PlayerActionC2SPacket actionPacket)
                || actionPacket.getAction() != PlayerActionC2SPacket.Action.SWAP_ITEM_WITH_OFFHAND) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null
                || !client.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            return;
        }

        ItemStack mainHand = client.player.getMainHandStack();
        boolean allowedSwap = mainHand.isOf(Items.FISHING_ROD)
                || mainHand.isOf(Items.LEVER)
                || mainHand.isOf(Items.TOTEM_OF_UNDYING);

        if (!allowedSwap) {
            ci.cancel();
        }
    }
}
