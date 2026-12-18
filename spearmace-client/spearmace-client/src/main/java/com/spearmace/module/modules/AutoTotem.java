package com.spearmace.module.modules;

import com.spearmace.module.*;
import com.spearmace.setting.*;
import com.spearmace.util.*;
import net.minecraft.item.Items;

public class AutoTotem extends Module {
    private final NumberSetting healthTrigger = add(new NumberSetting("Health Trigger", 20, 1, 20, 1));
    private final NumberSetting delay = add(new NumberSetting("Delay (ticks)", 1, 0, 10, 1));
    private int timer;

    public AutoTotem() { super("Auto Totem", "Keeps a totem of undying in your offhand", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.currentScreen != null) return;
        if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) { timer = 0; return; }
        if (mc.player.getHealth() + mc.player.getAbsorptionAmount() > healthTrigger.get()) return;
        if (timer++ < delay.asInt()) return;
        int slot = InvUtil.findInventory(s -> s.isOf(Items.TOTEM_OF_UNDYING));
        if (slot >= 0) { InvUtil.swapWithOffhand(slot); timer = 0; }
    }
}
