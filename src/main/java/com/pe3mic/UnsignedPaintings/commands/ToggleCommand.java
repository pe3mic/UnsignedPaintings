package com.pe3mic.UnsignedPaintings.commands;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.pe3mic.UnsignedPaintings.UnsignedPaintingsClient;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

public class ToggleCommand {
    public static LiteralCommandNode<FabricClientCommandSource> getCommandNode() {
        LiteralCommandNode<FabricClientCommandSource> toggleNode = ClientCommands
                .literal("paintings:toggle")
                .executes(ToggleCommand::toggleAll)
                .build();

        LiteralCommandNode<FabricClientCommandSource> allNode = ClientCommands
                .literal("all")
                .executes(ToggleCommand::toggleAll)
                .build();

        LiteralCommandNode<FabricClientCommandSource> signNode = ClientCommands
                .literal("signs")
                .executes(ToggleCommand::toggleSigns)
                .build();

        LiteralCommandNode<FabricClientCommandSource> bannersNode = ClientCommands
                .literal("banners")
                .executes(ToggleCommand::toggleBanners)
                .build();

        LiteralCommandNode<FabricClientCommandSource> shieldsNode = ClientCommands
                .literal("shields")
                .executes(ToggleCommand::toggleShields)
                .build();

        LiteralCommandNode<FabricClientCommandSource> cullingNode = ClientCommands
                .literal("culling")
                .executes(ToggleCommand::toggleCulling)
                .build();

        toggleNode.addChild(allNode);
        toggleNode.addChild(signNode);
        toggleNode.addChild(bannersNode);
        toggleNode.addChild(shieldsNode);
        toggleNode.addChild(cullingNode);
        return toggleNode;
    }

    private static int toggleAll(CommandContext<FabricClientCommandSource> context) {
        boolean value = !(UnsignedPaintingsClient.renderSigns || UnsignedPaintingsClient.renderBanners || UnsignedPaintingsClient.renderShields);
        UnsignedPaintingsClient.renderSigns = value;
        UnsignedPaintingsClient.renderBanners = value;
        UnsignedPaintingsClient.renderShields = value;
        sayMessage("all", value);
        UnsignedPaintingsClient.imageManager.makeChange();
        UnsignedPaintingsClient.imageManager.requestAllSectionUpdates();
        return 1;
    }

    private static int toggleSigns(CommandContext<FabricClientCommandSource> context) {
        UnsignedPaintingsClient.renderSigns = !UnsignedPaintingsClient.renderSigns;
        sayMessage("signs", UnsignedPaintingsClient.renderSigns);
        UnsignedPaintingsClient.imageManager.makeChange();
        UnsignedPaintingsClient.imageManager.requestAllSectionUpdates();
        return 1;
    }

    private static int toggleBanners(CommandContext<FabricClientCommandSource> context) {
        UnsignedPaintingsClient.renderBanners = !UnsignedPaintingsClient.renderBanners;
        sayMessage("banners", UnsignedPaintingsClient.renderBanners);
        UnsignedPaintingsClient.imageManager.makeChange();
        return 1;
    }

    private static int toggleShields(CommandContext<FabricClientCommandSource> context) {
        UnsignedPaintingsClient.renderShields = !UnsignedPaintingsClient.renderShields;
        sayMessage("shields", UnsignedPaintingsClient.renderShields);
        UnsignedPaintingsClient.imageManager.makeChange();
        return 1;
    }

    private static int toggleCulling(CommandContext<FabricClientCommandSource> context) {
        UnsignedPaintingsClient.reduceCulling = !UnsignedPaintingsClient.reduceCulling;
        sayMessage("culling", UnsignedPaintingsClient.reduceCulling);
        UnsignedPaintingsClient.imageManager.makeChange();
        UnsignedPaintingsClient.imageManager.requestAllSectionUpdates();
        return 1;
    }

    private static void sayMessage(String key, boolean isOn) {
        UnsignedPaintingsClient.sayTranslated("commands.toggle."+key+(isOn ? ".on" : ".off"));
    }
}
