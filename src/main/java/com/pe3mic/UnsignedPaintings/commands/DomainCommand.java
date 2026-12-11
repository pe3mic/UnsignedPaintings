package com.pe3mic.UnsignedPaintings.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.pe3mic.UnsignedPaintings.DomainWarningScreen;
import com.pe3mic.UnsignedPaintings.UnsignedPaintingsClient;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;

public class DomainCommand {
    public static final SuggestionProvider<FabricClientCommandSource> untrust = (context, builder) -> {
        if (UnsignedPaintingsClient.imageManager.trustedDomains.contains("https://")) {
            builder.suggest("anything");
            return CompletableFuture.completedFuture(builder.build());
        }

        for (String url : UnsignedPaintingsClient.imageManager.trustedDomains) {
            builder.suggest(url);
        }
        if (UnsignedPaintingsClient.imageManager.trustedDomains.size() >= 2) {
            builder.suggest("all_trusted");
        }
        return CompletableFuture.completedFuture(builder.build());
    };

    public static final SuggestionProvider<FabricClientCommandSource> trust = (context, builder) -> {
        for (String url : UnsignedPaintingsClient.imageManager.blockPromptedDomains) {
            builder.suggest(url);
        }
        if (UnsignedPaintingsClient.imageManager.blockPromptedDomains.size() >= 2) {
            builder.suggest("all_prompted");
        }
        builder.suggest("anything", Component.translatable(UnsignedPaintingsClient.MODID+".domain.warning"));
        return CompletableFuture.completedFuture(builder.build());
    };

    public static LiteralCommandNode<FabricClientCommandSource> getCommandNode() {
        LiteralCommandNode<FabricClientCommandSource> domainNode = ClientCommands
                .literal("paintings:domain")
                .build();

        LiteralCommandNode<FabricClientCommandSource> trustNode = ClientCommands
                .literal("trust")
                .then(
                        ClientCommands.argument("domain", StringArgumentType.greedyString())
                                .suggests(trust)
                                .executes(DomainCommand::trust)
                )
                .build();

        LiteralCommandNode<FabricClientCommandSource> untrustNode = ClientCommands
                .literal("untrust")
                .then(
                        ClientCommands.argument("domain", StringArgumentType.greedyString())
                                .suggests(untrust)
                                .executes(DomainCommand::untrust)
                )
                .build();

        LiteralCommandNode<FabricClientCommandSource> listNode = ClientCommands
                .literal("list")
                .executes(DomainCommand::list)
                .build();

        domainNode.addChild(trustNode);
        domainNode.addChild(untrustNode);
        domainNode.addChild(listNode);
        return domainNode;
    }

    private static int trust(CommandContext<FabricClientCommandSource> context) {
        String domainTemp = StringArgumentType.getString(context, "domain");
        String domain;
        if (domainTemp.equals("anything")) {
            domain = "https://";
        } else {
            domain = domainTemp;
        }

        if (domain.endsWith("//")) {
            Component warning = Component.translatable(UnsignedPaintingsClient.MODID+".domain.warning");
            if (UnsignedPaintingsClient.imageManager.trustedDomains.contains(domain)) {
                UnsignedPaintingsClient.sayTranslated("commands.domain.trust.anything.exists", warning);
                return 0;
            }

            UnsignedPaintingsClient.client.schedule(() -> UnsignedPaintingsClient.client.setScreenAndShow(new DomainWarningScreen(domain, DomainCommand::confirmAnything)));
            return 1;
        } else if (domain.equals("all_prompted")) {
            int count = 0;
            for (String prompted : new ArrayList<>(UnsignedPaintingsClient.imageManager.blockPromptedDomains)) {
                if (UnsignedPaintingsClient.imageManager.trustDomain(prompted)) {
                    count++;
                }
            }
            UnsignedPaintingsClient.sayTranslated("commands.domain.trust.all", String.valueOf(count));
            return count;
        } else if (domain.contains("//")) {
            if (UnsignedPaintingsClient.imageManager.trustDomain(domain)) {
                UnsignedPaintingsClient.sayTranslated("commands.domain.trust", domain);
                return 1;
            }
            UnsignedPaintingsClient.sayTranslated("commands.domain.trust.exists", domain);
        } else {
            UnsignedPaintingsClient.sayTranslated("commands.domain.invalid", domain);
        }
        return 0;
    }

    private static void confirmAnything(String domain) {
        MutableComponent warning = Component.translatable(UnsignedPaintingsClient.MODID+".domain.warning");
        if (UnsignedPaintingsClient.imageManager.trustDomain(domain)) {
            if (domain.equals("https://")) {
                UnsignedPaintingsClient.sayTranslated("commands.domain.trust.anything", warning);
            } else {
                UnsignedPaintingsClient.sayTranslated("commands.domain.trust", domain);
                UnsignedPaintingsClient.sayRaw(warning.setStyle(Style.EMPTY.withColor(UnsignedPaintingsClient.textColor)));
            }
        } else {
            if (domain.equals("https://")) {
                UnsignedPaintingsClient.sayTranslated("commands.domain.trust.anything.exists", warning);
            } else {
                UnsignedPaintingsClient.sayTranslated("commands.domain.trust.exists", domain);
            }
        }
    }

    private static int untrust(CommandContext<FabricClientCommandSource> context) {
        String domain = StringArgumentType.getString(context, "domain");
        if (domain.equals("anything") || domain.equals("https://")) {
            // remove http for good measure, if explicitly removing it, then the usual // case will catch it
            UnsignedPaintingsClient.imageManager.untrustDomain("http://");

            if (UnsignedPaintingsClient.imageManager.untrustDomain("https://")) {
                UnsignedPaintingsClient.sayTranslated("commands.domain.untrust.anything");
                return 1;
            }
            UnsignedPaintingsClient.sayTranslated("commands.domain.untrust.anything.missing");
        } else if (domain.equals("all_trusted")) {
            int count = 0;
            for (String trusted : new ArrayList<>(UnsignedPaintingsClient.imageManager.trustedDomains)) {
                if (UnsignedPaintingsClient.imageManager.untrustDomain(trusted)) {
                    count++;
                }
            }
            UnsignedPaintingsClient.sayTranslated("commands.domain.untrust.all", String.valueOf(count));
            UnsignedPaintingsClient.imageManager.trustedDomains.clear();
            UnsignedPaintingsClient.imageManager.reloadAll();
            return count;
        } else if (domain.contains("//")) {
            if (UnsignedPaintingsClient.imageManager.untrustDomain(domain)) {
                UnsignedPaintingsClient.sayTranslated("commands.domain.untrust", domain);
                return 1;
            }
            UnsignedPaintingsClient.sayTranslated("commands.domain.untrust.missing", domain);
        } else {
            UnsignedPaintingsClient.sayTranslated("commands.domain.invalid", domain);
        }
        return 0;
    }

    private static int list(CommandContext<FabricClientCommandSource> context) {
        MutableComponent text = Component.translatable(UnsignedPaintingsClient.MODID+".commands.domain.list.start");
        for (String domain : UnsignedPaintingsClient.imageManager.trustedDomains) {
            if (!domain.equals("https://")) {
                text.append(Component.translatable(UnsignedPaintingsClient.MODID + ".commands.domain.list", domain).setStyle(UnsignedPaintingsClient.getUrlButton(domain)));
            }
        }
        if (UnsignedPaintingsClient.imageManager.trustedDomains.isEmpty()) {
            text.append(Component.translatable(UnsignedPaintingsClient.MODID+".commands.domain.list.none"));
        } else if (UnsignedPaintingsClient.imageManager.trustedDomains.contains("https://")) {
            text.append(Component.translatable(UnsignedPaintingsClient.MODID + ".commands.domain.list.anything", Component.translatable(UnsignedPaintingsClient.MODID + ".domain.warning")));
        }

        UnsignedPaintingsClient.longSay(text);
        return UnsignedPaintingsClient.imageManager.trustedDomains.size();
    }
}