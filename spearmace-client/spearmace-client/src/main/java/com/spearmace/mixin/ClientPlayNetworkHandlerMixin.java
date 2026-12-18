package com.spearmace.mixin;

import com.spearmace.SpearMaceClient;
import com.spearmace.module.modules.Velocity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
    @Inject(method = "onEntityVelocityUpdate", at = @At("HEAD"), cancellable = true)
    private void spearmace$velocity(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        // The handler runs once on the network thread and is re-queued; only act on the game thread.
        if (!mc.isOnThread() || mc.player == null || packet.getEntityId() != mc.player.getId()) return;
        Velocity v = SpearMaceClient.modules.get(Velocity.class);
        if (!v.isEnabled()) return;
        mc.player.setVelocityClient(
            packet.getVelocityX() * v.horizontal(),
            packet.getVelocityY() * v.vertical(),
            packet.getVelocityZ() * v.horizontal());
        ci.cancel();
    }
}
