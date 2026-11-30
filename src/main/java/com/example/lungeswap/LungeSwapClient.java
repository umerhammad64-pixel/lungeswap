package com.example.lungeswap;

import com.example.lungeswap.mixin.MinecraftClientAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class LungeSwapClient implements ClientModInitializer {
    private static KeyBinding lungeKey;
    public static boolean enabled = true;

    @Override
    public void onInitializeClient() {
        Config.load();
        lungeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.lungeswap.lunge",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_Q,
                KeyBinding.Category.create(Identifier.of("lungeswap", "main"))
        ));

        // Runs every tick while the key is held (the fastest the game allows).
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.interactionManager == null) return;
            if (client.currentScreen != null) return;
            if (!enabled || !lungeKey.isPressed()) return;
            lungeSwap(client);
        });
    }

    private static boolean isSpear(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return Registries.ITEM.getId(stack.getItem()).getPath().endsWith("_spear");
    }

    private static void lungeSwap(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        PlayerInventory inv = player.getInventory();
        int original = inv.getSelectedSlot();

        // 1) Spear already in hand: just attack.
        if (isSpear(inv.getStack(original))) {
            attack(client);
            return;
        }

        // 2) Spear in hotbar: select it, attack, select original again.
        for (int i = 0; i < 9; i++) {
            if (i != original && isSpear(inv.getStack(i))) {
                selectSlot(player, inv, i);
                attack(client);
                selectSlot(player, inv, original);
                return;
            }
        }

        // 3) Spear in main inventory: swap it into the current hotbar slot,
        //    attack, then swap it back. Screen handler ids: 9-35 main, 36-44 hotbar.
        for (int i = 9; i < 36; i++) {
            if (isSpear(inv.getStack(i))) {
                int syncId = player.playerScreenHandler.syncId;
                client.interactionManager.clickSlot(syncId, i, original, SlotActionType.SWAP, player);
                attack(client);
                client.interactionManager.clickSlot(syncId, i, original, SlotActionType.SWAP, player);
                return;
            }
        }
        // No spear anywhere -> do nothing. Nothing else is ever used to attack.
    }

    private static void selectSlot(ClientPlayerEntity player, PlayerInventory inv, int slot) {
        inv.setSelectedSlot(slot);
        player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(slot));
    }

    private static void attack(MinecraftClient client) {
        MinecraftClientAccessor acc = (MinecraftClientAccessor) client;
        acc.lungeswap$setAttackCooldown(0);
        acc.lungeswap$doAttack();
    }
}
