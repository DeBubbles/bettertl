package me.bubbles.bettertl.client;

import java.util.Set;

public class Whitelist {

    private static final Set<String> USERNAMES = Set.of(
            "Thrylantir",
            "CaptainFlorie",
            "Boziq",
            "Thijspjes",
            "Indiaan",
            "EmmaDePanda",
            "cashewnoot123"
    );

    private static final Set<String> ALLY = Set.of(
            ""
    );

    public static final int COLOR = 0xFF00E7FF; // lichtblauw
    public static final int ALLY_COLOR = 0xFFFF5555; // lichtrood
    public static final int DEFAULT_COLOR = 0xFFFFFFFF;

    private static boolean blockIfEmpty = false;

    public static boolean isAllowedSelf(net.minecraft.client.MinecraftClient mc) {
        if (mc == null || mc.player == null) return false;
        var gp = mc.player.getGameProfile();
        return isAllowed(gp.getName());
    }

    public static boolean isAllowed(String name) {
        boolean empty = USERNAMES.isEmpty();
        if (empty) return !blockIfEmpty;
        if(name != null && USERNAMES.contains(name)) return true;
        return name != null && ALLY.contains(name);
    }

    private static boolean isAlly(String name){
        return name != null && ALLY.contains(name);
    }

    public static int getColor(String name){
        if(name == null) return DEFAULT_COLOR;
        if(isAlly(name)) return ALLY_COLOR;
        if(USERNAMES.contains(name)) return COLOR;
        else return DEFAULT_COLOR;
    }
}
