package com.spearmace.module.modules;

import com.spearmace.module.*;
import com.spearmace.setting.*;
import com.spearmace.util.TargetUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;

public class TargetHud extends Module {
    private final NumberSetting x = add(new NumberSetting("X", 10, 0, 1000, 1));
    private final NumberSetting y = add(new NumberSetting("Y", 60, 0, 600, 1));
    private final NumberSetting hideAfter = add(new NumberSetting("Hide After (s)", 3, 1, 15, 1));

    public TargetHud() { super("Target HUD", "Shows name and health of your current target", Category.HUD); }

    @Override public void onHud(DrawContext ctx) {
        LivingEntity t = TargetUtil.lastTarget;
        if (t == null || !t.isAlive() || System.currentTimeMillis() - TargetUtil.lastTargetTime > hideAfter.get() * 1000) return;
        int px = x.asInt(), py = y.asInt(), w = 120;
        float ratio = Math.min(1f, t.getHealth() / t.getMaxHealth());
        ctxFill(ctx, px, py, w, 34, 0xAA101018);
        ctx.drawTextWithShadow(mc.textRenderer, t.getName().getString(), px + 6, py + 5, 0xFFFFFFFF);
        ctxFill(ctx, px + 6, py + 18, w - 12, 5, 0xFF303040);
        int col = ratio > 0.5f ? 0xFF55FF55 : ratio > 0.25f ? 0xFFFFAA00 : 0xFFFF5555;
        ctxFill(ctx, px + 6, py + 18, (int) ((w - 12) * ratio), 5, col);
        ctx.drawTextWithShadow(mc.textRenderer, String.format("%.1f / %.1f", t.getHealth(), t.getMaxHealth()), px + 6, py + 25, 0xFFBBBBBB);
    }
    private static void ctxFill(DrawContext c, int x, int y, int w, int h, int col) { c.fill(x, y, x + w, y + h, col); }
}
