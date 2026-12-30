package com.example.fastswap;

import com.example.fastswap.mixin.ContainerScreenAccessor;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;

public class FastSwap implements ClientModInitializer {
    private static final int SWAPS_PER_TICK = 11; // x20 = 220 por segundo
    private static final int HOTBAR_SLOT = 0;     // 0 = slot 1 da hotbar

    @Override
    public void onInitializeClient() {
        KeyMapping key = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.fastswap.swap", InputConstants.KEY_P, KeyMapping.Category.MISC));

        ScreenEvents.AFTER_INIT.register((mc, screen, width, height) -> {
            if (!(screen instanceof AbstractContainerScreen<?> container)
                    || screen instanceof CreativeModeInventoryScreen) return;

            boolean[] held = {false};

            ScreenKeyboardEvents.afterKeyPress(screen).register((s, event) -> {
                if (key.matches(event)) held[0] = true;
            });

            ScreenKeyboardEvents.afterKeyRelease(screen).register((s, event) -> {
                if (key.matches(event)) held[0] = false;
            });

            ScreenEvents.afterTick(screen).register(s -> {
                if (!held[0] || s.getFocused() instanceof EditBox box && box.canConsumeInput()) return;
                Slot slot = ((ContainerScreenAccessor) container).fastswap$getHoveredSlot();
                if (slot == null || mc.player == null || mc.gameMode == null
                        || !container.getMenu().getCarried().isEmpty()) return;

                for (int i = 0; i < SWAPS_PER_TICK; i++) {
                    mc.gameMode.handleContainerInput(container.getMenu().containerId,
                            slot.index, HOTBAR_SLOT, ContainerInput.SWAP, mc.player);
                }
            });
        });
    }
}
