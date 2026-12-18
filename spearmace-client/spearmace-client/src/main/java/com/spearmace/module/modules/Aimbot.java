package com.spearmace.module.modules;

import com.spearmace.module.*;
import com.spearmace.setting.*;
import com.spearmace.util.*;
import net.minecraft.entity.LivingEntity;

public class Aimbot extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 6.0, 2.0, 16.0, 0.5));
    private final NumberSetting fov = add(new NumberSetting("FOV", 120, 10, 360, 5));
    private final NumberSetting speed = add(new NumberSetting("Speed", 40, 1, 180, 1));
    private final ModeSetting part = add(new ModeSetting("Aim Part", "Chest", "Head", "Chest", "Feet"));
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", false));

    public Aimbot() { super("Aimbot", "Locks the view onto the best target in FOV", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.currentScreen != null) return;
        LivingEntity t = TargetUtil.nearest(range.get(), fov.get(), players.get(), mobs.get());
        if (t == null) return;
        TargetUtil.mark(t);
        RotationUtil.step(mc.player, TargetUtil.aimPoint(t, part.get()), speed.asFloat());
    }
}
