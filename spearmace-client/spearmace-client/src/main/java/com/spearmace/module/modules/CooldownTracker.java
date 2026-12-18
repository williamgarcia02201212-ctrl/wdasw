package com.spearmace.module.modules;

import com.spearmace.module.*;
import com.spearmace.setting.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public class CooldownTracker extends Module {
    private final NumberSetting yOffset = add(new NumberSetting("Y Offset", 30, 10, 120, 1));
    private final BoolSetting showItem = add(new BoolSetting("Show Item Cooldown", true));

    public CooldownTracker() { super("Cooldown Tracker", "Attack and item cooldown bars below the crosshair", Category.HUD); }

    @Override public void onHud(DrawContext ctx) {
        int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2 + yOffset.asInt();
        bar(ctx, cx - 30, cy, 60, mc.player.getAttackCooldownProgress(0f), 0xFF55AAFF);
        if (showItem.get()) {
            ItemStack s = mc.player.getMainHandStack();
            float p = 1f - mc.player.getItemCooldownManager().getCooldownProgress(s, 0f);
            bar(ctx, cx - 30, cy + 7, 60, p, 0xFFFFAA33);
        }
    }
    private void bar(DrawContext c, int x, int y, int w, float p, int col) {
        c.fill(x, y, x + w, y + 4, 0xAA000000);
        c.fill(x, y, x + (int) (w * Math.max(0, Math.min(1, p))), y + 4, col);
    }
}
