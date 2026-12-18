package com.spearmace.util;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class RotationUtil {
    private RotationUtil() {}

    public static float yawTo(Vec3d from, Vec3d to) {
        Vec3d d = to.subtract(from);
        return (float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90f;
    }
    public static float pitchTo(Vec3d from, Vec3d to) {
        Vec3d d = to.subtract(from);
        return (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
    }
    /** Angular distance between the current view and a point. */
    public static double angleTo(ClientPlayerEntity p, Vec3d point) {
        Vec3d eye = p.getEyePos();
        float dy = MathHelper.wrapDegrees(yawTo(eye, point) - p.getYaw());
        float dp = pitchTo(eye, point) - p.getPitch();
        return Math.hypot(dy, dp);
    }
    /** Rotate toward a point by at most maxStep degrees. */
    public static void step(ClientPlayerEntity p, Vec3d point, float maxStep) {
        Vec3d eye = p.getEyePos();
        float dy = MathHelper.wrapDegrees(yawTo(eye, point) - p.getYaw());
        float dp = pitchTo(eye, point) - p.getPitch();
        float dist = (float) Math.hypot(dy, dp);
        if (dist < 0.001f) return;
        float k = Math.min(1f, maxStep / dist);
        p.setYaw(p.getYaw() + dy * k);
        p.setPitch(MathHelper.clamp(p.getPitch() + dp * k, -90f, 90f));
    }
}
