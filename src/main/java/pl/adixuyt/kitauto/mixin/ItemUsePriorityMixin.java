package pl.adixuyt.kitauto.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.CakeBlock;
import net.minecraft.block.ComparatorBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.NoteBlock;
import net.minecraft.block.RepeaterBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.adixuyt.kitauto.PriorityItemUtil;
import pl.adixuyt.kitauto.UseCooldownState;

/**
 * Beetroot soup skips every targeted block, so vanilla continues to
 * interactItem(). A fire charge clicks ordinary blocks normally and skips only
 * blocks that would open or toggle something (signs, chests, doors...).
 * Both paths have the one-second cooldown.
 */
@Mixin(ClientPlayerInteractionManager.class)
public abstract class ItemUsePriorityMixin {
    @Unique
    private static boolean kitAuto$hasPriorityItemInEitherHand(PlayerEntity player) {
        return PriorityItemUtil.hasPriorityItem(player, Hand.MAIN_HAND)
                || PriorityItemUtil.hasPriorityItem(player, Hand.OFF_HAND);
    }

    /** Czy klik w ten blok cos otwiera lub przelacza? */
    @Unique
    private static boolean kitAuto$isUsableBlock(World world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        return state.hasBlockEntity()
                || state.createScreenHandlerFactory(world, pos) != null
                || block instanceof DoorBlock
                || block instanceof TrapdoorBlock
                || block instanceof FenceGateBlock
                || block instanceof ButtonBlock
                || block instanceof LeverBlock
                || block instanceof NoteBlock
                || block instanceof RepeaterBlock
                || block instanceof ComparatorBlock
                || block instanceof CakeBlock;
    }

    @Inject(method = "interactBlock", at = @At("HEAD"), cancellable = true)
    private void kitAuto$skipBlockInteraction(
            ClientPlayerEntity player,
            Hand hand,
            BlockHitResult hitResult,
            CallbackInfoReturnable<ActionResult> cir
    ) {
        if (!kitAuto$hasPriorityItemInEitherHand(player)) {
            return;
        }

        if (player.getStackInHand(hand).isOf(Items.FIRE_CHARGE)
                && !kitAuto$isUsableBlock(player.getWorld(), hitResult.getBlockPos())) {
            // Zwykly blok: normalny klik dociera do serwera, tylko z cooldownem.
            if (UseCooldownState.shouldBlockUse(player, hand)) {
                cir.setReturnValue(ActionResult.FAIL);
            }
            return;
        }

        cir.setReturnValue(ActionResult.PASS);
    }
}
