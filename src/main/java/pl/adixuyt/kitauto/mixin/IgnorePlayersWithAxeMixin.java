package pl.adixuyt.kitauto.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Items;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Predicate;

/**
 * With an iron axe in hand, the crosshair ignores other players: they are
 * skipped when the entity under the crosshair is picked. Blocks and mobs
 * (including mobs standing behind a player) are targeted as usual. Without
 * an iron axe nothing changes.
 */
@Mixin(GameRenderer.class)
public abstract class IgnorePlayersWithAxeMixin {
    @Redirect(
            method = "findCrosshairTarget",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/projectile/ProjectileUtil;raycast(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Box;Ljava/util/function/Predicate;D)Lnet/minecraft/util/hit/EntityHitResult;"
            )
    )
    private EntityHitResult kitAuto$skipPlayersWithIronAxe(
            Entity entity,
            Vec3d min,
            Vec3d max,
            Box box,
            Predicate<Entity> predicate,
            double maxDistance
    ) {
        ClientPlayerEntity self = MinecraftClient.getInstance().player;
        if (self != null && self.getMainHandStack().isOf(Items.IRON_AXE)) {
            Predicate<Entity> withoutPlayers = predicate.and(target -> !(target instanceof PlayerEntity));
            return ProjectileUtil.raycast(entity, min, max, box, withoutPlayers, maxDistance);
        }
        return ProjectileUtil.raycast(entity, min, max, box, predicate, maxDistance);
    }
}
