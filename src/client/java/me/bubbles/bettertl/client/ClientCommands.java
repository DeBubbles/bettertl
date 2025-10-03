package me.bubbles.bettertl.client;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;

public final class ClientCommands {
    private ClientCommands() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            LiteralArgumentBuilder<FabricClientCommandSource> root =
                    net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal("tl");

            // /tl add x y z [name...]
            var add = net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal("add")
                    .then(net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument("x", IntegerArgumentType.integer())
                            .then(net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument("y", IntegerArgumentType.integer())
                                    .then(net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument("z", IntegerArgumentType.integer())
                                            .executes(ctx -> add((FabricClientCommandSource) ctx.getSource(),
                                                    IntegerArgumentType.getInteger(ctx, "x"),
                                                    IntegerArgumentType.getInteger(ctx, "y"),
                                                    IntegerArgumentType.getInteger(ctx, "z"),
                                                    "Ping"))
                                            .then(net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument("name", StringArgumentType.greedyString())
                                                    .executes(ctx -> add((FabricClientCommandSource) ctx.getSource(),
                                                            IntegerArgumentType.getInteger(ctx, "x"),
                                                            IntegerArgumentType.getInteger(ctx, "y"),
                                                            IntegerArgumentType.getInteger(ctx, "z"),
                                                            StringArgumentType.getString(ctx, "name")))))));

            // /tl ttl <seconden>  → schrijft meteen naar config
            var ttl = net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal("ttl")
                    .then(net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument("seconds", IntegerArgumentType.integer(1, 3600))
                            .executes(ctx -> {
                                int s = IntegerArgumentType.getInteger(ctx, "seconds");
                                TLConfig.setTtlAndSave(s);
                                ((FabricClientCommandSource) ctx.getSource())
                                        .sendFeedback(Text.literal("[TL] TTL gezet op " + TLConfig.get().ttlSeconds + "s"));
                                TLConfig.load();
                                return 1;
                            }));
            var ping = net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal("autoping")
                    .then(net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument("enabled", BoolArgumentType.bool())
                            .executes(ctx -> {
                                boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
                                TLConfig.setAutoPingAndSave(enabled);
                                ((FabricClientCommandSource) ctx.getSource())
                                        .sendFeedback(Text.literal("[TL] AutoPing gezet op " + TLConfig.get().instantping));
                                TLConfig.load();
                                return 1;
                            }));

            dispatcher.register(root.then(add).then(ttl).then(ping));
        });
    }


    private static int add(FabricClientCommandSource src, int x, int y, int z, String name) {
        Waypoints.addTemporaryPing(name, x, y, z);
        src.sendFeedback(Text.literal("[TL] Toegevoegd: " + name + " (" + x + ", " + y + ", " + z + ")"));
        return 1;
    }

}
