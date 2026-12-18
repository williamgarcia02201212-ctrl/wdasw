package com.spearmace.module.modules;

import com.spearmace.module.*;
import com.spearmace.setting.*;

/** Scales knockback; applied in ClientPlayNetworkHandlerMixin. */
public class Velocity extends Module {
    private final NumberSetting h = add(new NumberSetting("Horizontal %", 100, 0, 100, 1));
    private final NumberSetting v = add(new NumberSetting("Vertical %", 100, 0, 100, 1));

    public Velocity() { super("Velocity", "Scales incoming knockback", Category.MOVEMENT); }
    public double horizontal() { return h.get() / 100.0; }
    public double vertical() { return v.get() / 100.0; }
}
