package pl.adixuyt.kitauto;

import net.minecraft.block.AbstractBannerBlock;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeverBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/**
 * With a diamond or netherite sword in hand, the crosshair goes through
 * levers, signs, banners and minecarts: whatever vanilla picked among those is
 * replaced by what is behind them (a player, a mob, or a normal block).
 * Everything else, and every other item, behaves as before.
 */
public final class SwordPierceUtil {
    private static final int MAX_SKIPPED_BLOCKS = 16;

    private SwordPierceUtil() {
    }

    public static boolean holdingSword(ClientPlayerEntity player) {
        ItemStack stack = player.getStackInHand(Hand.MAIN_HAND);
        return stack.isOf(Items.DIAMOND_SWORD) || stack.isOf(Items.NETHERITE_SWORD);
    }

    private static boolean isSkippedBlock(BlockState state) {
        return state.getBlock() instanceof LeverBlock
                || state.getBlock() instanceof AbstractSignBlock
                || state.getBlock() instanceof AbstractBannerBlock;
    }

    public static void apply(MinecraftClient client, float tickDelta) {
        ClientPlayerEntity player = client.player;
        Entity camera = client.getCameraEntity();
        if (player == null || camera == null || client.world == null) return;
        if (!holdingSword(player)) return;

        HitResult current = client.crosshairTarget;
        boolean skipBlock = current instanceof BlockHitResult b
                && b.getType() == HitResult.Type.BLOCK
                && isSkippedBlock(client.world.getBlockState(b.getBlockPos()));
        boolean skipEntity = current instanceof EntityHitResult e
                && e.getEntity() instanceof AbstractMinecartEntity;
        if (!skipBlock && !skipEntity) return;

        double blockRange = player.getBlockInteractionRange();
        double entityRange = player.getEntityInteractionRange();
        double reach = Math.max(blockRange, entityRange);

        Vec3d start = camera.getCameraPosVec(tickDelta);
        Vec3d look = camera.getRotationVec(tickDelta);
        Vec3d end = start.add(look.x * reach, look.y * reach, look.z * reach);

        BlockHitResult blockHit = raycastPastSkipped(client, camera, start, end, look);

        double maxSq = reach * reach;
        if (blockHit.getType() == HitResult.Type.BLOCK) {
            maxSq = blockHit.getPos().squaredDistanceTo(start);
        }
        double entityReach = Math.sqrt(maxSq);
        Vec3d entityEnd = start.add(look.x * entityReach, look.y * entityReach, look.z * entityReach);
        Box box = camera.getBoundingBox().stretch(look.multiply(entityReach)).expand(1.0, 1.0, 1.0);

        EntityHitResult entityHit = ProjectileUtil.raycast(
                camera, start, entityEnd, box,
                e -> !e.isSpectator() && e.canHit() && !(e instanceof AbstractMinecartEntity),
                maxSq);

        if (entityHit != null
                && start.squaredDistanceTo(entityHit.getPos()) <= entityRange * entityRange) {
            client.crosshairTarget = entityHit;
            client.targetedEntity = entityHit.getEntity();
            return;
        }

        client.targetedEntity = null;
        if (blockHit.getType() == HitResult.Type.BLOCK
                && start.squaredDistanceTo(blockHit.getPos()) <= blockRange * blockRange) {
            client.crosshairTarget = blockHit;
        } else {
            Vec3d pos = blockHit.getPos();
            Vec3d dir = pos.subtract(start);
            client.crosshairTarget = BlockHitResult.createMissed(
                    pos, Direction.getFacing(dir.x, dir.y, dir.z), BlockPos.ofFloored(pos));
        }
    }

    /**
     * Block raycast that steps over levers, signs and banners: after hitting
     * one, the ray restarts just past that block's cell and continues.
     */
    private static BlockHitResult raycastPastSkipped(
            MinecraftClient client, Entity camera, Vec3d start, Vec3d end, Vec3d look) {
        double totalSq = end.squaredDistanceTo(start);
        Vec3d from = start;
        BlockHitResult hit = null;

        for (int i = 0; i < MAX_SKIPPED_BLOCKS; i++) {
            hit = client.world.raycast(new RaycastContext(
                    from, end,
                    RaycastContext.ShapeType.OUTLINE,
                    RaycastContext.FluidHandling.NONE,
                    camera));
            if (hit.getType() == HitResult.Type.MISS
                    || !isSkippedBlock(client.world.getBlockState(hit.getBlockPos()))) {
                return hit;
            }

            // Leave the skipped block's cell along the ray, then continue.
            Vec3d p = hit.getPos();
            BlockPos bp = hit.getBlockPos();
            double t = Double.MAX_VALUE;
            if (look.x > 1.0E-9) t = Math.min(t, (bp.getX() + 1 - p.x) / look.x);
            else if (look.x < -1.0E-9) t = Math.min(t, (bp.getX() - p.x) / look.x);
            if (look.y > 1.0E-9) t = Math.min(t, (bp.getY() + 1 - p.y) / look.y);
            else if (look.y < -1.0E-9) t = Math.min(t, (bp.getY() - p.y) / look.y);
            if (look.z > 1.0E-9) t = Math.min(t, (bp.getZ() + 1 - p.z) / look.z);
            else if (look.z < -1.0E-9) t = Math.min(t, (bp.getZ() - p.z) / look.z);
            if (t == Double.MAX_VALUE) break;

            from = p.add(look.x * (t + 1.0E-4), look.y * (t + 1.0E-4), look.z * (t + 1.0E-4));
            if (from.squaredDistanceTo(start) >= totalSq) {
                return BlockHitResult.createMissed(
                        end, Direction.getFacing(look.x, look.y, look.z), BlockPos.ofFloored(end));
            }
        }

        return BlockHitResult.createMissed(
                end, Direction.getFacing(look.x, look.y, look.z), BlockPos.ofFloored(end));
    }
}
