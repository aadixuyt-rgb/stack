package pl.adixuyt.kitauto;

import net.minecraft.client.MinecraftClient;

/** One entry point for every crosshair-target adjustment this mod makes. */
public final class TargetOverrides {
    private TargetOverrides() {
    }

    public static void apply(MinecraftClient client, float tickDelta) {
        IronAxeTargetUtil.apply(client, tickDelta);
        SwordPierceUtil.apply(client, tickDelta);
    }
}
