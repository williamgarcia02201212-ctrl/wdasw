package com.spearmace.module.modules;

import com.spearmace.module.*;
import com.spearmace.setting.*;
import net.minecraft.client.gui.DrawContext;
import java.util.ArrayDeque;
import java.util.Deque;

public class CpsCounter extends Module {
    private static final Deque<Long> clicks = new ArrayDeque<>();
    private final NumberSetting x = add(new NumberSetting("X", 10, 0, 1000, 1));
    private final NumberSetting y = add(new NumberSetting("Y", 10, 0, 600, 1));

    public CpsCounter() { super("CPS Counter", "Displays clicks per second", Category.HUD); }

    public static synchronized void registerClick() { clicks.addLast(System.currentTimeMillis()); }

    @Override public synchronized void onHud(DrawContext ctx) {
        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.pollFirst();
        ctx.drawTextWithShadow(mc.textRenderer, "CPS: " + clicks.size(), x.asInt(), y.asInt(), 0xFFFFFFFF);
    }
}
