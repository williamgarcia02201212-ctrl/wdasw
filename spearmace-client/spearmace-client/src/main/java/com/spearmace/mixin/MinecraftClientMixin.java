package com.spearmace.mixin;

import com.spearmace.module.modules.CpsCounter;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    /** Counts physical left clicks only (module-driven attacks go through the interaction manager). */
    @Inject(method = "doAttack", at = @At("HEAD"))
    private void spearmace$click(CallbackInfoReturnable<Boolean> cir) { CpsCounter.registerClick(); }
}
