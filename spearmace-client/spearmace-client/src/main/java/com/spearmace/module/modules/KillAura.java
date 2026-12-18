package com.spearmace.module.modules;

import com.spearmace.module.*;
import com.spearmace.setting.*;
import com.spearmace.util.*;
import net.minecraft.entity.LivingEntity;

public class KillAura extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 3.0, 1.0, 6.0, 0.1));
    private final NumberSetting cooldown = add(new NumberSetting("Cooldown Threshold", 0.95, 0.0, 1.0, 0.05));
    private final NumberSetting fov = add(new NumberSetting("FOV", 360, 30, 360, 10));
    private final ModeSetting rotate = add(new ModeSetting("Rotation", "Smooth", "None", "Smooth", "Snap"));
    private final NumberSetting speed = add(new NumberSetting("Rotation Speed", 25, 1, 180, 1));
    private final ModeSetting part = add(new ModeSetting("Aim Part", "Chest", "Head", "Chest", "Feet"));
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", false));

    public KillAura() { super("Kill Aura", "Attacks the nearest valid target in range", Category.COMBAT); }

    @Override public void onTick() {
        LivingEntity t = TargetUtil.nearest(range.get(), fov.get(), players.get(), mobs.get());
        if (t == null) return;
        var point = TargetUtil.aimPoint(t, part.get());
        switch (rotate.get()) {
            case "Snap" -> RotationUtil.step(mc.player, point, 360f);
            case "Smooth" -> RotationUtil.step(mc.player, point, speed.asFloat());
        }
        if (TargetUtil.cooldownReady(cooldown.get())) TargetUtil.attack(t);
        else TargetUtil.mark(t);
    }
}
