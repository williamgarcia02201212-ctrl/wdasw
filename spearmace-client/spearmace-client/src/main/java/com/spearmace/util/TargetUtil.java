package com.spearmace.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public final class TargetUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    /** Last entity any module engaged; used by the Target HUD. */
    public static LivingEntity lastTarget;
    public static long lastTargetTime;

    private TargetUtil() {}

    public static void mark(LivingEntity e) { lastTarget = e; lastTargetTime = System.currentTimeMillis(); }

    public static boolean valid(Entity e, boolean players, boolean mobs) {
        if (!(e instanceof LivingEntity le) || e == mc.player || !le.isAlive() || le.isSpectator()) return false;
        if (e instanceof PlayerEntity) return players;
        return mobs;
    }

    public static Vec3d aimPoint(LivingEntity e, String part) {
        return switch (part) {
            case "Head" -> e.getEyePos();
            case "Feet" -> e.getPos().add(0, 0.2, 0);
            default -> e.getPos().add(0, e.getHeight() * 0.6, 0);
        };
    }

    /** Closest valid entity within range and fov (fov in degrees, 360 = no limit). */
    public static LivingEntity nearest(double range, double fov, boolean players, boolean mobs) {
        LivingEntity best = null; double bestDist = Double.MAX_VALUE;
        for (Entity e : mc.world.getEntities()) {
            if (!valid(e, players, mobs)) continue;
            double d = mc.player.distanceTo(e);
            if (d > range || d >= bestDist) continue;
            if (fov < 360 && RotationUtil.angleTo(mc.player, aimPoint((LivingEntity) e, "Chest")) > fov / 2.0) continue;
            best = (LivingEntity) e; bestDist = d;
        }
        return best;
    }

    public static void attack(LivingEntity e) {
        mc.interactionManager.attackEntity(mc.player, e);
        mc.player.swingHand(Hand.MAIN_HAND);
        mark(e);
    }

    public static boolean cooldownReady(double threshold) {
        return mc.player.getAttackCooldownProgress(0.5f) >= threshold;
    }
}
