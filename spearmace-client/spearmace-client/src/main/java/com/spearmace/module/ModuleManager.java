package com.spearmace.module;

import com.spearmace.module.modules.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import java.util.*;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        Collections.addAll(modules,
            new KillAura(), new Aimbot(), new AimAssist(), new Triggerbot(),
            new AutoMaceSwap(), new AutoLunge(), new AutoTotem(), new AutoPotion(),
            new Velocity(), new ESP(),
            new TargetHud(), new CpsCounter(), new CooldownTracker(), new ReachDisplay());
        modules.sort(Comparator.comparing(m -> m.name));
    }

    public List<Module> all() { return modules; }

    @SuppressWarnings("unchecked")
    public <T extends Module> T get(Class<T> c) {
        for (Module m : modules) if (c.isInstance(m)) return (T) m;
        throw new IllegalStateException(c.getName());
    }

    public void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        for (Module m : modules) {
            if (m.key() >= 0 && mc.currentScreen == null) {
                boolean down = InputUtil.isKeyPressed(mc.getWindow().getHandle(), m.key());
                if (down && !m.keyWasDown) m.toggle();
                m.keyWasDown = down;
            }
            if (m.isEnabled()) {
                try { m.onTick(); } catch (Exception ex) { ex.printStackTrace(); }
            }
        }
    }

    public void renderHud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.hudHidden || mc.player == null) return;
        for (Module m : modules) {
            if (m.isEnabled() && m.category == Category.HUD) {
                try { m.onHud(ctx); } catch (Exception ex) { ex.printStackTrace(); }
            }
        }
    }
}
