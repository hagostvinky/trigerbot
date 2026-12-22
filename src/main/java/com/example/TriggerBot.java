package com.example;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class TriggerBot implements ClientModInitializer {
    private static boolean enabled = false;

    @Override
    public void onInitializeClient() {
        var key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.triggerbot.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_COMMA,
                "category.triggerbot"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Переключение клавишей , (запятая)
            while (key.wasPressed()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("Trigger bot: " + (enabled ? "ON" : "OFF")), true);
                }
            }

            if (!enabled || client.currentScreen != null) return;
            if (client.player == null || client.interactionManager == null) return;
            if (!client.player.isAlive()) return;

            // Бьём только если прицел наведён на существо
            if (!(client.crosshairTarget instanceof EntityHitResult hit)) return;
            if (!(hit.getEntity() instanceof LivingEntity target)) return;
            if (target == client.player) return;

            // Раскомментируй строку ниже, чтобы бить ЛЮБЫХ существ (коровы, жители и т.д.)
            // if (true) {} else
            // Только враждебные мобы (зомби, скелеты, криперы и т.д.)
            if (!(target instanceof net.minecraft.entity.mob.HostileEntity)) return;

            // Не бьём прирученных питомцев
            if (target instanceof net.minecraft.entity.passive.TameableEntity t && t.isTamed()) return;

            // Ждём, пока откатится атака — как при обычной ЛКМ
            if (client.player.getAttackCooldownProgress(0.0f) < 1.0f) return;

            client.interactionManager.attackEntity(client.player, target);
            client.player.swingHand(Hand.MAIN_HAND);
        });
    }
}
