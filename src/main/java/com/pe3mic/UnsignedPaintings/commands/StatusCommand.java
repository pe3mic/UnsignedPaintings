package com.pe3mic.UnsignedPaintings.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.pe3mic.UnsignedPaintings.UnsignedPaintingsClient;
import com.pe3mic.UnsignedPaintings.util.ImageStatus;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import java.util.ArrayList;
import java.util.Collections;

public class StatusCommand {
    public static LiteralCommandNode<FabricClientCommandSource> getCommandNode() {
        LiteralCommandNode<FabricClientCommandSource> statusNode = ClientCommands
                .literal("paintings:status")
                .executes(StatusCommand::statusAll)
                .then(
                        ClientCommands.argument("url", StringArgumentType.greedyString())
                        .suggests(UnsignedPaintingsCommands.images)
                        .executes(StatusCommand::status)
                )
                .build();

        return statusNode;
    }

    private static int statusAll(CommandContext<FabricClientCommandSource> context) {
        ArrayList<ImageStatus> statuses = UnsignedPaintingsClient.imageManager.getAllStatus();
        long totalSize = 0;
        statuses.sort(Collections.reverseOrder());
        for (ImageStatus status : statuses) {
            totalSize += status.getTotalSize();
        }

        MutableComponent text = getStatusText("unique", Integer.toString(statuses.size()));
        text.append(getStatusText("total_size", getKBString(totalSize)));
        for (ImageStatus status : statuses) {
            if (status.ready) {
                MutableComponent linkText = getStatusText("size.link", getKBString(status.getTotalSize()), status.url);
                linkText.setStyle(UnsignedPaintingsClient.getUrlButton(status.url));
                text.append(linkText);
            }
        }

        UnsignedPaintingsClient.longSay(text);
        return 1;
    }

    private static int status(CommandContext<FabricClientCommandSource> context) {
        String url = StringArgumentType.getString(context, "url");
        if (url.equals("all")) return statusAll(context);
        ImageStatus status = UnsignedPaintingsClient.imageManager.getUrlStatus(url);
        if (status == null || !status.ready) {
            UnsignedPaintingsClient.sayTranslated("commands.status.none", url);
            return 0;
        }

        MutableComponent text = Component.literal("").append(getStatusText("link", status.url).setStyle(UnsignedPaintingsClient.getUrlButton(status.url)));
        text.append(getStatusText("resolutions", Integer.toString(status.getResolutionsCount())));
        text.append(getStatusText("total_size", getKBString(status.getTotalSize())));

        status.resolutionStatuses.sort(Collections.reverseOrder());
        for (ImageStatus.ResolutionStatus r : status.resolutionStatuses) {
            String size = r.pixels().x+"x"+r.pixels().y;
            text.append(getStatusText("size."+(r.isScaled() ? "scaled" : "default"), getKBString(r.bytes()), size));
        }

        UnsignedPaintingsClient.longSay(text);
        return 1;
    }

    private static String getKBString(long bytes) {
        float amount = bytes/1024f;
        String unit = "KB";
        if (amount > 1024f) {
            amount /= 1024f;
            unit = "MB";
        }
        String s = Float.toString(UnsignedPaintingsClient.roundFloatTo3DP(amount));
        int index = s.indexOf('.');
        if (index >= 4) return s.substring(0, index)+unit;
        return s.substring(0, Math.min(5, s.length()))+unit;
    }

    private static MutableComponent getStatusText(String key, Object... args) {
        return Component.translatable(UnsignedPaintingsClient.MODID+".commands.status."+key, args);
    }
}
