package me.bubbles.bettertl.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

public class BetterTLClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        TLConfig.load();

        SendLocationKey.register();

        ClientReceiveMessageEvents.CHAT.register(ChatListener::onChatMessage);
        ClientReceiveMessageEvents.GAME.register(ChatListener::onGameMessage);

        HudRenderCallback.EVENT.register(Waypoints::renderHud);

        ClientCommands.register();
    }
}
