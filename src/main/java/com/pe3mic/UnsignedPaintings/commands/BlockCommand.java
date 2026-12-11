package com.pe3mic.UnsignedPaintings.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.pe3mic.UnsignedPaintings.UnsignedPaintingsClient;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import java.util.concurrent.CompletableFuture;

public class BlockCommand {
    public static final SuggestionProvider<FabricClientCommandSource> blocked = (context, builder) -> {
        for (String url : UnsignedPaintingsClient.imageManager.blockedURLs) {
            builder.suggest(url);
        }
        if (UnsignedPaintingsClient.imageManager.blockedURLs.size() >= 2) {
            builder.suggest("all");
        }
        return CompletableFuture.completedFuture(builder.build());
    };

    public static LiteralCommandNode<FabricClientCommandSource> getCommandNode() {
        LiteralCommandNode<FabricClientCommandSource> blockNode = ClientCommands
                .literal("paintings:block")
                .build();

        LiteralCommandNode<FabricClientCommandSource> addNode = ClientCommands
                .literal("add")
                .then(
                        ClientCommands.argument("url", StringArgumentType.greedyString())
                        .suggests(UnsignedPaintingsCommands.images)
                        .executes(BlockCommand::block)
                )
                .build();

        LiteralCommandNode<FabricClientCommandSource> removeNode = ClientCommands
                .literal("remove")
                .then(
                        ClientCommands.argument("url", StringArgumentType.greedyString())
                        .suggests(blocked)
                        .executes(BlockCommand::unblock)
                )
                .build();

        LiteralCommandNode<FabricClientCommandSource> listNode = ClientCommands
                .literal("list")
                .executes(BlockCommand::list)
                .build();

        LiteralCommandNode<FabricClientCommandSource> autoNode = ClientCommands
                .literal("auto")
                .executes(BlockCommand::auto)
                .build();

        blockNode.addChild(addNode);
        blockNode.addChild(removeNode);
        blockNode.addChild(listNode);
        blockNode.addChild(autoNode);
        return blockNode;
    }

    private static int block(CommandContext<FabricClientCommandSource> context) {
        String url = StringArgumentType.getString(context, "url");
        if (url.equals("all")) {
            UnsignedPaintingsClient.imageManager.blockedURLs.addAll(UnsignedPaintingsClient.imageManager.getUrls());
            MutableComponent text = Component.translatable(UnsignedPaintingsClient.MODID+".commands.block.add.all");
            for (String newBlock : UnsignedPaintingsClient.imageManager.getUrls()) {
                text.append(Component.translatable(UnsignedPaintingsClient.MODID+".commands.block.list", newBlock).setStyle(UnsignedPaintingsClient.getUrlButton(newBlock)));
            }
            UnsignedPaintingsClient.imageManager.reloadAll();
            UnsignedPaintingsClient.longSay(text);
        } else {
            UnsignedPaintingsClient.imageManager.blockedURLs.add(url);
            UnsignedPaintingsClient.imageManager.reloadUrl(url);
            UnsignedPaintingsClient.sayStyled("commands.block.add", UnsignedPaintingsClient.getUrlButton(url), url);
        }
        UnsignedPaintingsClient.imageManager.makeChange();
        return 1;
    }

    private static int unblock(CommandContext<FabricClientCommandSource> context) {
        String url = StringArgumentType.getString(context, "url");
        boolean success = true;
        if (UnsignedPaintingsClient.imageManager.autoBlockNew) auto(context);
        if (url.equals("all")) {
            UnsignedPaintingsClient.imageManager.blockedURLs.clear();
            UnsignedPaintingsClient.imageManager.reloadAll();
            UnsignedPaintingsClient.sayTranslated("commands.block.remove.all");
        } else {
            success = UnsignedPaintingsClient.imageManager.blockedURLs.remove(url);
            UnsignedPaintingsClient.imageManager.reloadUrl(url);
            UnsignedPaintingsClient.sayStyled("commands.block.remove", UnsignedPaintingsClient.getUrlButton(url), url);
        }
        if (success) UnsignedPaintingsClient.imageManager.makeChange();
        return success ? 1 : 0;
    }

    private static int list(CommandContext<FabricClientCommandSource> context) {
        MutableComponent text = Component.translatable(UnsignedPaintingsClient.MODID+".commands.block.list.start");
        for (String url : UnsignedPaintingsClient.imageManager.blockedURLs) {
            text.append(Component.translatable(UnsignedPaintingsClient.MODID+".commands.block.list", url).setStyle(UnsignedPaintingsClient.getUrlButton(url)));
        }
        if (UnsignedPaintingsClient.imageManager.blockedURLs.isEmpty()) {
            text.append(Component.translatable(UnsignedPaintingsClient.MODID+".commands.block.list.none"));
        }
        UnsignedPaintingsClient.longSay(text);
        return UnsignedPaintingsClient.imageManager.blockedURLs.size();
    }

    private static int auto(CommandContext<FabricClientCommandSource> context) {
        UnsignedPaintingsClient.imageManager.autoBlockNew = !UnsignedPaintingsClient.imageManager.autoBlockNew;
        if (UnsignedPaintingsClient.imageManager.autoBlockNew) {
            UnsignedPaintingsClient.longSay(Component.translatable(UnsignedPaintingsClient.MODID+".commands.block.auto.on"));
            return 1;
        } else {
            UnsignedPaintingsClient.sayTranslated("commands.block.auto.off");
            return 2;
        }
    }
}
