package me.bubbles.bettertl.client;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.message.MessageType;
import net.minecraft.network.message.SignedMessage;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.time.Instant;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ChatListener {
    // [TL] x y z [naam...], los matchen (servers hebben vaak prefixes/kleuren)
    private static final Pattern TL = Pattern.compile("\\[TL]\\s*(-?\\d+)\\s+(-?\\d+)\\s+(-?\\d+)(?:\\s+(.+))?", Pattern.CASE_INSENSITIVE);

    private ChatListener() {}


    public static void onChatMessage(Text message, SignedMessage signedMessage, GameProfile sender,
                                     MessageType.Parameters params, Instant timestamp) {
        // (optioneel) whitelist: laat alleen bekende afzenders door
        String nm = sender != null ? sender.getName() : null;
        if (!Whitelist.isAllowed(nm)) return;

        handle(message, sender != null ? sender.getName() : null, sender != null ? sender.getId() : null);
    }

    // Veel servers sturen plugin-teksten als "game/system"-message; we ondersteunen dat ook
    public static void onGameMessage(Text message, boolean overlay) {
        handle(message, null, null);
    }

    private static void handle(Text message, String senderName, java.util.UUID senderId) {
        if (message == null) return;

        String raw = message.getString();
        Matcher m = TL.matcher(raw);
        if (!m.find()) return;

        int x = Integer.parseInt(m.group(1));
        int y = Integer.parseInt(m.group(2));
        int z = Integer.parseInt(m.group(3));
        String name = m.group(4) != null ? m.group(4) : (senderName != null ? senderName : "Ping");

        boolean fromSelf = isSelf(senderId) || TLRecent.isOwnEcho(name, x, y, z, 5000);

        if (fromSelf) {
            // Je eigen echo (CHAT of GAME): niets doen → geen dubbele klikregel/ ping
            return;
        }

        // Bericht is van iemand anders → ping + klikbare regel
        if(TLConfig.get().instantping){
            Waypoints.addTemporaryPing(name, x, y, z);
        }
        addClickableLocalMessage(x, y, z, name);
    }

    private static boolean isSelf(UUID senderId) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || senderId == null) return false;
        return senderId.equals(mc.player.getUuid());
    }

    private static void addClickableLocalMessage(int x, int y, int z, String name) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.inGameHud == null) return;

        String cmd = String.format("/tl add %d %d %d %s", x, y, z, name);
        Text clickable = Text.literal("[TL] Waypoint zetten → ")
                .formatted(Formatting.AQUA)
                .append(Text.literal(name + " (" + x + ", " + y + ", " + z + ")")
                        .styled(s -> s
                                .withColor(Formatting.YELLOW)
                                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, cmd))
                                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal(cmd)))));

        mc.inGameHud.getChatHud().addMessage(clickable);
    }
}
