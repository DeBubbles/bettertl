package me.bubbles.bettertl.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.awt.*;
import java.util.*;
import java.util.List;

public final class Waypoints {

    public static final class Ping {
        public final String name;
        public final int x, y, z;
        public final long expiresAtMs;
        public final int color; // ◄◄ kleur per ping

        public Ping(String name, int x, int y, int z, long expiresAtMs, int color) {
            this.name = name; this.x = x; this.y = y; this.z = z; this.expiresAtMs = expiresAtMs; this.color = color;
        }
    }


    // Keyed op lowercase naam → overschrijven bij dezelfde naam
    private static final Map<String, Ping> PINGS = new LinkedHashMap<>();
    private static long lastCleanup = 0L;

    private Waypoints() {}


    private static String keyOf(String name) {
        return name == null ? "" : name.toLowerCase(java.util.Locale.ROOT).trim();
    }


    /** Voeg toe of overschrijf bestaande ping met dezelfde naam; TTL wordt gereset. */
    public static void addTemporaryPing(String name, int x, int y, int z) {
        long until = System.currentTimeMillis() + TLConfig.get().ttlSeconds * 1000L;
        String k = keyOf(name);
        int color = Whitelist.getColor(name);
        synchronized (PINGS) {
            PINGS.remove(k);
            PINGS.put(k, new Ping(name, x, y, z, until, color));
        }
    }


    private static void cleanupIfNeeded() {
        long now = System.currentTimeMillis();
        if (now - lastCleanup <= 1000L) return;
        synchronized (PINGS) { PINGS.values().removeIf(p -> p.expiresAtMs <= now); }
        lastCleanup = now;
    }


    public static void renderHud(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.world == null || mc.player == null) return;


        cleanupIfNeeded();


        final TextRenderer tr = mc.textRenderer;
        int xText = 6, yText = 6;


        List<Ping> copy; synchronized (PINGS) { copy = new ArrayList<>(PINGS.values()); }


        float delta = tickCounter.getTickDelta(false);
        float yawDeg = mc.player.getYaw(delta);
        double yawRad = Math.toRadians(yawDeg);
        double fx = -Math.sin(yawRad);
        double fz = Math.cos(yawRad);


        for (Ping p : copy) {
            double dx = (p.x + 0.5) - mc.player.getX();
            double dy = (p.y + 0.0) - mc.player.getY();
            double dz = (p.z + 0.5) - mc.player.getZ();
            int dist = (int) Math.floor(Math.sqrt(dx*dx + dy*dy + dz*dz));


            double dot = fx*dx + fz*dz;
            double det = fx*dz - fz*dx; // 2D cross Z-component
            double rel = Math.atan2(det, dot);
            String arrow = arrowFor(rel);


            String line = arrow + " " + p.name + " (" + p.x + ", " + p.y + ", " + p.z + ") " + dist + "m";
            ctx.drawTextWithShadow(tr, line, xText, yText, p.color);
            yText += 10;
        }
    }


    private static String arrowFor(double relRad) {
        double deg = Math.toDegrees(relRad);
        deg = ((deg + 180) % 360 + 360) % 360 - 180; // [-180,180)
        if (deg > -22.5 && deg <= 22.5) return "↑";
        if (deg > 22.5 && deg <= 67.5) return "↗";
        if (deg > 67.5 && deg <= 112.5) return "→";
        if (deg > 112.5 && deg <= 157.5) return "↘";
        if (deg <= -157.5 || deg > 157.5) return "↓";
        if (deg > -157.5 && deg <= -112.5) return "↙";
        if (deg > -112.5 && deg <= -67.5) return "←";
        return "↖";
    }
}
