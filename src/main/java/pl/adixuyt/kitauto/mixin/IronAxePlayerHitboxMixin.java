package pl.adixuyt.kitauto.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.entity.projectile.ProjectileUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

/**
 * When an iron axe is held, player entities are excluded from the entity
 * targeting raycast. Block targeting and non-player entity targeting remain
 * unchanged.
 */
@Mixin(GameRenderer.class)
public abstract class IronAxePlayerHitboxMixin {
    @ModifyArg(
            method = "findCrosshairTarget",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/projectile/ProjectileUtil;raycast(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Box;Ljava/util/function/Predicate;D)Lnet/minecraft/util/hit/EntityHitResult;"
            ),
            index = 4
    )
    private Predicate<Entity> kitAuto$ignorePlayersWithIronAxe(Predicate<Entity> original) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return original;

        boolean holdingIronAxe =
                client.player.getStackInHand(Hand.MAIN_HAND).isOf(Items.IRON_AXE)
                || client.player.getStackInHand(Hand.OFF_HAND).isOf(Items.IRON_AXE);
        if (!holdingIronAxe) return original;

        return entity -> original.test(entity) && !(entity instanceof PlayerEntity);
    }
}
