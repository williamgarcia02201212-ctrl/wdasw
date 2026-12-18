package com.spearmace.module.modules;

import com.spearmace.module.*;
import com.spearmace.setting.*;
import com.spearmace.util.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import java.util.concurrent.ThreadLocalRandom;

public class Triggerbot extends Module {
    private final NumberSetting cooldown = add(new NumberSetting("Cooldown Threshold", 0.95, 0.0, 1.0, 0.05));
    private final NumberSetting delay = add(new NumberSetting("Extra Delay (ticks)", 0, 0, 10, 1));
    private final BoolSetting jitter = add(new BoolSetting("Random Delay Jitter", false));
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", false));
    private int wait;

    public Triggerbot() { super("Triggerbot", "Attacks whatever your crosshair is on", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.currentScreen != null) return;
        if (!(mc.crosshairTarget instanceof EntityHitResult hit)) return;
        if (!TargetUtil.valid(hit.getEntity(), players.get(), mobs.get())) return;
        if (!TargetUtil.cooldownReady(cooldown.get())) { wait = -1; return; }
        if (wait < 0) wait = delay.asInt() + (jitter.get() ? ThreadLocalRandom.current().nextInt(0, 3) : 0);
        if (wait-- > 0) return;
        TargetUtil.attack((LivingEntity) hit.getEntity());
        wait = -1;
    }
}
