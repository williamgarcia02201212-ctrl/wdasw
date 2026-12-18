package com.spearmace.module.modules;

import com.spearmace.module.*;
import com.spearmace.setting.*;
import com.spearmace.util.*;
import net.minecraft.entity.LivingEntity;

public class AimAssist extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 4.5, 2.0, 8.0, 0.1));
    private final NumberSetting fov = add(new NumberSetting("FOV", 60, 10, 180, 5));
    private final NumberSetting strength = add(new NumberSetting("Strength", 6, 0.5, 30, 0.5));
    private final BoolSetting onlyAttacking = add(new BoolSetting("Only While Attacking", true));
    private final BoolSetting weaponOnly = add(new BoolSetting("Weapons Only", false));
    private final BoolSetting players = add(new BoolSetting("Players", true));

    public AimAssist() { super("Aim Assist", "Gently nudges your aim toward nearby targets", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.currentScreen != null) return;
        if (onlyAttacking.get() && !mc.options.attackKey.isPressed()) return;
        var held = mc.player.getMainHandStack();
        if (weaponOnly.get() && !(InvUtil.isSpear(held) || InvUtil.isMace(held) || held.getItem().toString().contains("sword"))) return;
        LivingEntity t = TargetUtil.nearest(range.get(), fov.get(), players.get(), false);
        if (t != null) RotationUtil.step(mc.player, TargetUtil.aimPoint(t, "Chest"), strength.asFloat());
    }
}
