package com.spearmace.module.modules;

import com.spearmace.module.*;
import com.spearmace.setting.*;
import com.spearmace.util.*;
import net.minecraft.entity.LivingEntity;

/** Fires a spear jab when a target enters the lunge window. */
public class AutoLunge extends Module {
    private final NumberSetting minDist = add(new NumberSetting("Min Distance", 2.0, 0.5, 6.0, 0.1));
    private final NumberSetting maxDist = add(new NumberSetting("Max Distance", 4.5, 1.0, 8.0, 0.1));
    private final BoolSetting requireSprint = add(new BoolSetting("Require Sprint", true));
    private final BoolSetting faceTarget = add(new BoolSetting("Face Target", true));
    private final NumberSetting cooldown = add(new NumberSetting("Cooldown Threshold", 1.0, 0.0, 1.0, 0.05));
    private final BoolSetting players = add(new BoolSetting("Players", true));

    public AutoLunge() { super("Auto Lunge", "Auto-jabs with the spear while closing distance", Category.COMBAT); }

    @Override public void onTick() {
        if (!InvUtil.isSpear(mc.player.getMainHandStack())) return;
        if (requireSprint.get() && !mc.player.isSprinting()) return;
        LivingEntity t = TargetUtil.nearest(maxDist.get(), 90, players.get(), false);
        if (t == null || mc.player.distanceTo(t) < minDist.get()) return;
        if (faceTarget.get()) RotationUtil.step(mc.player, TargetUtil.aimPoint(t, "Chest"), 30f);
        if (TargetUtil.cooldownReady(cooldown.get())) TargetUtil.attack(t);
    }
}
