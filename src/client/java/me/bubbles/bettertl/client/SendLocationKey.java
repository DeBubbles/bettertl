package me.bubbles.bettertl.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

public class SendLocationKey{

    private static KeyBinding SEND_LOC_KEY;
    private static long lastSentMs = 0L;

    private SendLocationKey() {}

    public static void register() {
        SEND_LOC_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Send Location",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_P,
                "BetterTL"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (SEND_LOC_KEY.wasPressed()) {
                sendMyLocation(client);
            }
        });
    }

    private static void sendMyLocation(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null) return;

        if (!Whitelist.isAllowedSelf(client)) {
            client.player.sendMessage(Text.literal("[TL] Niet toegestaan (whitelist)"), true);
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastSentMs < 2000L) {
            client.player.sendMessage(Text.literal("Even rustig aan…"), true);
            return;
        }
        lastSentMs = now;


        int x = (int) Math.floor(client.player.getX());
        int y = (int) Math.floor(client.player.getY());
        int z = (int) Math.floor(client.player.getZ());
        String myName = client.player.getName().getString();


// Vorm: [SL] x y z [naam...]
        String payload = "[TL] " + x + " " + y + " " + z + " " + myName;


        if (client.getNetworkHandler() != null) {
// 1) Broadcast als kale tekst
            client.getNetworkHandler().sendChatMessage(payload);


// 2) LOKAAL: klikbare regel die meteen een ping zet (RUN_COMMAND → instant)
            String cmd = String.format("/tl add %d %d %d %s", x, y, z, myName);
            Text clickable = Text.literal("[TL] Waypoint zetten → ")
                    .formatted(Formatting.AQUA)
                    .append(Text.literal(myName + " (" + x + ", " + y + ", " + z + ")")
                            .styled(s -> s
                                    .withColor(Formatting.YELLOW)
                                    .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, cmd))
                                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal(cmd)))));
            client.inGameHud.getChatHud().addMessage(clickable);

            TLRecent.markSent(myName, x, y, z);
        }
    }

}
