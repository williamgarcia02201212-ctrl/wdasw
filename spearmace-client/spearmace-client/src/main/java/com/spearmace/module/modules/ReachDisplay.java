package com.spearmace.module.modules;

import com.spearmace.module.*;
import com.spearmace.setting.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.hit.EntityHitResult;

public class ReachDisplay extends Module {
    private final NumberSetting x = add(new NumberSetting("X", 10, 0, 1000, 1));
    private final NumberSetting y = add(new NumberSetting("Y", 22, 0, 600, 1));
    private double last = -1; private long lastTime;

    public ReachDisplay() { super("Reach Display", "Shows distance to the entity under your crosshair", Category.HUD); }

    @Override public void onHud(DrawContext ctx) {
        if (mc.crosshairTarget instanceof EntityHitResult hit) {
            last = hit.getPos().distanceTo(mc.player.getEyePos()); lastTime = System.currentTimeMillis();
        }
        if (last < 0 || System.currentTimeMillis() - lastTime > 2000) return;
        ctx.drawTextWithShadow(mc.textRenderer, String.format("Reach: %.2f", last), x.asInt(), y.asInt(), 0xFFFFFFFF);
    }
}
