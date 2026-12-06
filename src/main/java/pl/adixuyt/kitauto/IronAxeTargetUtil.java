package pl.adixuyt.kitauto;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * With any axe in hand, other players are ignored by the crosshair: a
 * player hit is replaced by what is behind them (a block, or a non-player
 * entity). Without an axe nothing changes.
 */
public final class IronAxeTargetUtil {
    private IronAxeTargetUtil() {
    }

    /** Like Web Guard does for pickaxes: any axe (item tag), in either hand. */
    public static boolean holdingAxe(PlayerEntity player) {
        ItemStack main = player.getStackInHand(Hand.MAIN_HAND);
        ItemStack off = player.getStackInHand(Hand.OFF_HAND);
        return main.isIn(ItemTags.AXES) || off.isIn(ItemTags.AXES);
    }

    /** Replaces a player under the crosshair with whatever lies behind it. */
    public static void apply(MinecraftClient client, float tickDelta) {
        ClientPlayerEntity player = client.player;
        Entity camera = client.getCameraEntity();
        if (player == null || camera == null || client.world == null) return;

        if (!(client.crosshairTarget instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof PlayerEntity)) {
            return;
        }
        if (!holdingAxe(player)) return;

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
