package com.spearmace;

import com.spearmace.config.ProfileManager;
import com.spearmace.gui.ClickGuiScreen;
import com.spearmace.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class SpearMaceClient implements ClientModInitializer {
    public static ModuleManager modules;
    public static ProfileManager profiles;
    /** Opens the ClickGUI. Defaults to Right Shift; rebindable in Options > Controls > SpearMace. */
    public static KeyBinding guiKey;

    @Override
    public void onInitializeClient() {
        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.spearmace.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.spearmace"));

        modules = new ModuleManager();
        profiles = new ProfileManager(modules);
        profiles.load("default");

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (guiKey.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new ClickGuiScreen());
            }
            if (mc.player == null || mc.world == null) return;
            modules.tick();
        });
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> modules.renderHud(ctx));
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> profiles.save(profiles.current()));
    }
}
