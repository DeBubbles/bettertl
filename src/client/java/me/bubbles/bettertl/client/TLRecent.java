package me.bubbles.bettertl.client;

public class TLRecent {
    private static String lastKey = null;
    private static long lastTime = 0L;

    private TLRecent() {}

    public static void markSent(String name, int x, int y, int z) {
        lastKey = key(name, x, y, z);
        lastTime = System.currentTimeMillis();
    }

    public static boolean isOwnEcho(String name, int x, int y, int z, long windowMs) {
        if (lastKey == null) return false;
        if (!lastKey.equals(key(name, x, y, z))) return false;
        return System.currentTimeMillis() - lastTime < windowMs;
    }

    private static String key(String name, int x, int y, int z) {
        return (name == null ? "" : name.toLowerCase().trim())
                + "|" + x + "|" + y + "|" + z;
    }
}
