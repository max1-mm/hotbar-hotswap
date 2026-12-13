package com.example.hotswap;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ContainerInput;

/**
 * Client-only mod: swaps the selected hotbar slot with the inventory slot
 * directly above it (same column, bottom inventory row).
 *
 * Works on any server (even vanilla) because it just sends the same
 * "hotbar-number-key swap" click packet the normal inventory screen uses.
 */
public class HotswapClient implements ClientModInitializer {
    public static final String MOD_ID = "hotswap";

    private KeyMapping swapKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));

        // Shows up in Options > Controls > Key Binds, fully rebindable.
        swapKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.hotswap.swap",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_R,
                category));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(Minecraft mc) {
        // Drain all queued presses; one swap per tick so a double-tap
        // within a single tick can't swap and immediately un-swap.
        boolean pressed = false;
        while (swapKey.consumeClick()) {
            pressed = true;
        }
        if (!pressed) return;

        LocalPlayer player = mc.player;
        MultiPlayerGameMode gameMode = mc.gameMode;
        if (player == null || gameMode == null || player.isSpectator()) return;

        int hotbarIndex = player.getInventory().getSelectedSlot(); // 0-8

        // Player inventory menu layout: 9-35 = main inventory (27-35 is the
        // bottom row, directly above the hotbar), 36-44 = hotbar.
        int inventorySlot = 27 + hotbarIndex;

        // ContainerInput.SWAP with the "button" set to a hotbar index swaps that
        // hotbar slot with the clicked slot. Same as hovering a slot and
        // pressing a number key. No inventory screen needed.
        gameMode.handleContainerInput(
                player.inventoryMenu.containerId,
                inventorySlot,
                hotbarIndex,
                ContainerInput.SWAP,
                player);
    }
}
