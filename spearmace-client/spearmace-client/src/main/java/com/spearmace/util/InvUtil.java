package com.spearmace.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.SlotActionType;
import java.util.function.Predicate;

/** All inventory + version-sensitive calls live here so porting touches one file. */
public final class InvUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private InvUtil() {}

    public static boolean isSpear(ItemStack s) {
        return !s.isEmpty() && Registries.ITEM.getId(s.getItem()).getPath().endsWith("_spear");
    }
    public static boolean isMace(ItemStack s) { return s.isOf(Items.MACE); }

    public static int selected() { return mc.player.getInventory().selectedSlot; }       // 1.21.5+: getSelectedSlot()
    public static void select(int slot) { mc.player.getInventory().selectedSlot = slot; } // 1.21.5+: setSelectedSlot(slot)

    public static int findHotbar(Predicate<ItemStack> p) {
        for (int i = 0; i < 9; i++) if (p.test(mc.player.getInventory().getStack(i))) return i;
        return -1;
    }
    public static int findInventory(Predicate<ItemStack> p) {
        for (int i = 0; i < 36; i++) if (p.test(mc.player.getInventory().getStack(i))) return i;
        return -1;
    }
    /** Swap inventory index (0-35) with the offhand using the player screen handler. */
    public static void swapWithOffhand(int invIndex) {
        int slotId = invIndex < 9 ? invIndex + 36 : invIndex;
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slotId, 40, SlotActionType.SWAP, mc.player);
    }
}
