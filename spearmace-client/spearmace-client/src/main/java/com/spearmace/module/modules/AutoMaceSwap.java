package com.spearmace.module.modules;

import com.spearmace.module.*;
import com.spearmace.setting.*;
import com.spearmace.util.*;
import net.minecraft.entity.LivingEntity;

/** SpearMace combo: hold the spear, swap to the mace while falling onto a target, swap back after. */
public class AutoMaceSwap extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 4.5, 2.0, 7.0, 0.1));
    private final NumberSetting minFall = add(new NumberSetting("Min Fall Distance", 1.5, 0.5, 10.0, 0.5));
    private final BoolSetting autoAttack = add(new BoolSetting("Auto Attack", true));
    private final BoolSetting swapBack = add(new BoolSetting("Swap Back", true));
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private int prevSlot = -1;

    public AutoMaceSwap() { super("Auto Mace Swap", "Swaps to the mace for smash attacks and back again", Category.COMBAT); }

    @Override public void onDisable() { restore(); }

    @Override public void onTick() {
        boolean falling = !mc.player.isOnGround() && mc.player.fallDistance >= minFall.get();
        LivingEntity t = TargetUtil.nearest(range.get(), 360, players.get(), false);
        if (falling && t != null) {
            int mace = InvUtil.findHotbar(InvUtil::isMace);
            if (mace < 0) return;
            if (InvUtil.selected() != mace) { prevSlot = InvUtil.selected(); InvUtil.select(mace); }
            if (autoAttack.get() && TargetUtil.cooldownReady(0.9)) TargetUtil.attack(t);
        } else if (mc.player.isOnGround() || t == null) {
            restore();
        }
    }

    private void restore() {
        if (prevSlot >= 0 && swapBack.get() && mc.player != null) InvUtil.select(prevSlot);
        prevSlot = -1;
    }
}
