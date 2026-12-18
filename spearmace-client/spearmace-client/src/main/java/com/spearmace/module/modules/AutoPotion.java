package com.spearmace.module.modules;

import com.spearmace.module.*;
import com.spearmace.setting.*;
import com.spearmace.util.*;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/** Throws a splash Instant Health potion at your feet when health is low. */
public class AutoPotion extends Module {
    private final NumberSetting health = add(new NumberSetting("Health Trigger", 8, 1, 19, 1));
    private final NumberSetting cooldownTicks = add(new NumberSetting("Cooldown (ticks)", 10, 0, 60, 1));
    private int cd;

    public AutoPotion() { super("Auto Potion", "Throws healing splash potions when low", Category.COMBAT); }

    private static boolean isHealingSplash(ItemStack s) {
        if (!s.isOf(Items.SPLASH_POTION)) return false;
        PotionContentsComponent c = s.get(DataComponentTypes.POTION_CONTENTS);
        if (c == null) return false;
        for (StatusEffectInstance e : c.getEffects()) if (e.getEffectType().equals(StatusEffects.INSTANT_HEALTH)) return true;
        return false;
    }

    @Override public void onTick() {
        if (cd > 0) { cd--; return; }
        if (mc.currentScreen != null || mc.player.getHealth() > health.get()) return;
        int slot = InvUtil.findHotbar(AutoPotion::isHealingSplash);
        if (slot < 0) return;
        int prev = InvUtil.selected(); float pitch = mc.player.getPitch();
        InvUtil.select(slot);
        mc.player.setPitch(90f);
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        mc.player.setPitch(pitch);
        InvUtil.select(prev);
        cd = cooldownTicks.asInt();
    }
}
