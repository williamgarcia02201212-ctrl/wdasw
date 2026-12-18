package com.spearmace.module.modules;

import com.spearmace.module.*;
import com.spearmace.setting.*;
import com.spearmace.util.TargetUtil;
import net.minecraft.entity.Entity;

/** Client-side glow outline; cheap and needs no custom render pipeline. */
public class ESP extends Module {
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", false));
    private final NumberSetting range = add(new NumberSetting("Range", 64, 8, 128, 4));

    public ESP() { super("ESP", "Outlines entities through walls", Category.RENDER); }

    @Override public void onTick() {
        for (Entity e : mc.world.getEntities()) {
            boolean want = TargetUtil.valid(e, players.get(), mobs.get()) && mc.player.distanceTo(e) <= range.get();
            if (want != e.isGlowing() && e != mc.player) e.setGlowing(want);
        }
    }
    @Override public void onDisable() {
        if (mc.world == null) return;
        for (Entity e : mc.world.getEntities()) if (e != mc.player && e.isGlowing()) e.setGlowing(false);
    }
}
