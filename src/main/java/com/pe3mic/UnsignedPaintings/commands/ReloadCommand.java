package com.pe3mic.UnsignedPaintings.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.pe3mic.UnsignedPaintings.UnsignedPaintingsClient;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

public class ReloadCommand {
    public static LiteralCommandNode<FabricClientCommandSource> getCommandNode() {
        LiteralCommandNode<FabricClientCommandSource> reloadNode = ClientCommands
                .literal("paintings:reload")
                .executes(ReloadCommand::reloadAll)
                .then(
                        ClientCommands.argument("url", StringArgumentType.greedyString())
                        .suggests(UnsignedPaintingsCommands.images)
                        .executes(ReloadCommand::reload)
                )
                .build();

        return reloadNode;
    }

    private static int reloadAll(CommandContext<FabricClientCommandSource> context) {
        int amount = UnsignedPaintingsClient.imageManager.reloadAll();
        UnsignedPaintingsClient.sayTranslated("commands.refreshed", Integer.toString(amount));
        return 1;
    }

    private static int reload(CommandContext<FabricClientCommandSource> context) {
        String url = StringArgumentType.getString(context, "url");
        if (url.equals("all")) return reloadAll(context);

        int amount = UnsignedPaintingsClient.imageManager.reloadUrl(url);
        if (amount == 0) {
            amount = UnsignedPaintingsClient.imageManager.reloadDomain(url);
        }

        UnsignedPaintingsClient.sayTranslated("commands.refreshed", Integer.toString(amount));
        return 1;
    }
}
