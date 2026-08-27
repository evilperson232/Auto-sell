package com.autosell.mod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class AutoSellClient implements ClientModInitializer {
    private static KeyBinding autoSellKey;
    private static boolean isAutoSellEnabled = false;
    private static int tickCooldown = 0;

    @Override
    public void onInitializeClient() {
        // Register keybind (Defaults to 'V')
        autoSellKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autosell.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                "category.autosell"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Toggle script on key press
            while (autoSellKey.wasPressed()) {
                isAutoSellEnabled = !isAutoSellEnabled;
                if (client.player != null) {
                    client.player.sendMessage(
                        Text.literal("Auto-Sell: " + (isAutoSellEnabled ? "ON" : "OFF")), 
                        true
                    );
                }
            }

            // Execute logic if enabled and menu is open
            if (isAutoSellEnabled) {
                if (tickCooldown > 0) {
                    tickCooldown--;
                    return;
                }

                if (client.player != null && client.currentScreen instanceof HandledScreen<?> screen) {
                    if (screen.getTitle().getString().contains("Sell")) {
                        ScreenHandler handler = screen.getScreenHandler();
                        
                        // Shift-click player inventory items (slots 54 to 89) into the top GUI
                        for (int i = 54; i < 90; i++) {
                            if (handler.getSlot(i).hasStack()) {
                                client.interactionManager.clickSlot(
                                    handler.syncId, i, 0, SlotActionType.QUICK_MOVE, client.player
                                );
                            }
                        }
                        
                        // Click the green confirm button (slot 53)
                        client.interactionManager.clickSlot(
                            handler.syncId, 53, 0, SlotActionType.PICKUP, client.player
                        );

                        // Cooldown delay (15 ticks = ~0.75 seconds) to avoid packet spam
                        tickCooldown = 15; 
                    }
                }
            }
        });
    }
}
