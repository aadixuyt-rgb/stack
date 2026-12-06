package pl.adixuyt.kitauto.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * With an iron axe in hand, other players are ignored by the crosshair: after
 * vanilla picks its target, a player hit is replaced by what is behind them
 * (a block, or a non-player entity). Without an iron axe nothing changes.
 */
@Mixin(GameRenderer.class)
public abstract class IgnorePlayersWithAxeMixin {
    @Inject(method = "updateCrosshairTarget", at = @At("RETURN"))
    private void kitAuto$ignorePlayersWithIronAxe(float tickDelta, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        Entity camera = client.getCameraEntity();
        if (player == null || camera == null || client.world == null) return;

        if (!(client.crosshairTarget instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof PlayerEntity)) {
            return;
        }
        if (!player.getStackInHand(Hand.MAIN_HAND).isOf(Items.IRON_AXE)
                && !player.getStackInHand(Hand.OFF_HAND).isOf(Items.IRON_AXE)) {
            return;
        }

        double blockRange = player.getBlockInteractionRange();
        double entityRange = player.getEntityInteractionRange();
        double reach = Math.max(blockRange, entityRange);

        Vec3d start = camera.getCameraPosVec(tickDelta);
        Vec3d look = camera.getRotationVec(tickDelta);
        HitResult blockHit = camera.raycast(reach, tickDelta, false);

        double maxSq = reach * reach;
        if (blockHit.getType() != HitResult.Type.MISS) {
            maxSq = blockHit.getPos().squaredDistanceTo(start);
            reach = Math.sqrt(maxSq);
        }

        Vec3d end = start.add(look.x * reach, look.y * reach, look.z * reach);
        Box box = camera.getBoundingBox().stretch(look.multiply(reach)).expand(1.0, 1.0, 1.0);
        EntityHitResult entityHit = ProjectileUtil.raycast(
                camera, start, end, box,
                e -> !e.isSpectator() && e.canHit() && !(e instanceof PlayerEntity),
                maxSq);

        if (entityHit != null
                && start.squaredDistanceTo(entityHit.getPos()) <= entityRange * entityRange) {
            client.crosshairTarget = entityHit;
            client.targetedEntity = entityHit.getEntity();
            return;
        }

        client.targetedEntity = null;
        Vec3d pos = blockHit.getPos();
        if (blockHit instanceof BlockHitResult blockResult
                && blockHit.getType() == HitResult.Type.BLOCK
                && start.squaredDistanceTo(pos) <= blockRange * blockRange) {
            client.crosshairTarget = blockResult;
        } else {
            Vec3d dir = pos.subtract(start);
            client.crosshairTarget = BlockHitResult.createMissed(
                    pos, Direction.getFacing(dir.x, dir.y, dir.z), BlockPos.ofFloored(pos));
        }
    }
}
