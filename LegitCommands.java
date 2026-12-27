package com.zyven.totallylegit.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.zyven.totallylegit.TotallyLegitMod;
import com.zyven.totallylegit.item.FakeItems;
import com.zyven.totallylegit.module.DemoRuntime;
import com.zyven.totallylegit.module.ShopModule;
import com.zyven.totallylegit.module.SimulatedEconomy;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;


import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class LegitCommands {
    private LegitCommands() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(literal("legit")
            .then(literal("item")
                .then(argument("id", StringArgumentType.word()).executes(ctx -> {
                    if (!TotallyLegitMod.CONFIG.fakeItemsEnabled) return disabled(ctx.getSource(), "Fake items");
                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                    var stack = FakeItems.create(StringArgumentType.getString(ctx, "id"));
                    if (stack.isEmpty()) {
                        ctx.getSource().sendError(Text.literal("That item ID is marked actually-real and cannot be spawned as a fake."));
                        return 0;
                    }
                    player.getInventory().offerOrDrop(stack);
                    ctx.getSource().sendFeedback(() -> Text.literal("[DEMO] Prop item granted."), false);
                    return 1;
                })))
            .then(literal("shop").executes(ctx -> {
                if (!TotallyLegitMod.CONFIG.shopEnabled) return disabled(ctx.getSource(), "Shop");
                ShopModule.show(ctx.getSource().getPlayerOrThrow());
                return 1;
            }))
            .then(literal("buy").then(argument("id", StringArgumentType.word()).executes(ctx -> {
                if (!TotallyLegitMod.CONFIG.shopEnabled) return disabled(ctx.getSource(), "Shop");
                ShopModule.buy(ctx.getSource().getPlayerOrThrow(), StringArgumentType.getString(ctx, "id"));
                return 1;
            })))
            .then(literal("spin").executes(ctx -> {
                if (!TotallyLegitMod.CONFIG.spinEnabled) return disabled(ctx.getSource(), "Spin");
                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                player.sendMessage(Text.literal("✦ DEMO SPIN ANIMATION ✦").formatted(Formatting.GOLD), false);
                player.sendMessage(Text.literal("CONFETTI • STREAMER SHOWCASE • NO RANDOM PRIZE OR STAKE").formatted(Formatting.YELLOW), false);
                player.getWorld().playSound(null, player.getBlockPos(),
                        net.minecraft.sound.SoundEvents.UI_BUTTON_CLICK,
                        net.minecraft.sound.SoundCategory.PLAYERS, 0.8f, 1.0f);
                return 1;
            }))
            .then(literal("giveaway").executes(ctx -> {
                if (!TotallyLegitMod.CONFIG.giveawaysEnabled) return disabled(ctx.getSource(), "Giveaway");
                DemoRuntime.startGiveaway(ctx.getSource().getPlayerOrThrow());
                return 1;
            }))
            .then(literal("restart").executes(ctx -> {
                if (!TotallyLegitMod.CONFIG.restartTimerEnabled) return disabled(ctx.getSource(), "Restart timer");
                DemoRuntime.startRestart(ctx.getSource().getPlayerOrThrow());
                return 1;
            }))
            .then(literal("reveal").then(argument("target", EntityArgumentType.player()).executes(ctx -> {
                if (!TotallyLegitMod.CONFIG.revealEnabled) return disabled(ctx.getSource(), "Reveal");
                ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
                int found = 0;
                for (int slot = 0; slot < target.getInventory().size(); slot++) {
                    var stack = target.getInventory().getStack(slot);
                    if (FakeItems.isFake(stack)) {
                        target.getInventory().setStack(slot, FakeItems.addRevealLore(stack));
                        found++;
                    }
                }
                int count = found;
                ctx.getSource().sendFeedback(() -> Text.literal("[NOT REAL] Marked " + count + " demo items in " + target.getName().getString() + "'s inventory."), false);
                target.sendMessage(Text.literal("[NOT REAL] " + found + " simulated item(s) identified.").formatted(Formatting.DARK_GRAY), false);
                return 1;
            })))
            .then(literal("config").executes(ctx -> {
                var c = TotallyLegitMod.CONFIG;
                ctx.getSource().sendFeedback(() -> Text.literal("Demo config: payments=" + c.paymentsEnabled
                        + ", items=" + c.fakeItemsEnabled + ", HUD=" + c.hudEnabled + ", shop=" + c.shopEnabled
                        + ", spin=" + c.spinEnabled + ", giveaways=" + c.giveawaysEnabled
                        + ", restart=" + c.restartTimerEnabled + ", reveal=" + c.revealEnabled), false);
                return 1;
            }))
            .then(literal("reload").requires(source -> source.hasPermissionLevel(2)).executes(ctx -> {
                TotallyLegitMod.CONFIG = com.zyven.totallylegit.config.ModConfig.load();
                ctx.getSource().sendFeedback(() -> Text.literal("Totally Legit config reloaded."), true);
                return 1;
            }))
        );

        dispatcher.register(literal("pay")
            .then(argument("player", EntityArgumentType.player())
            .then(argument("amount", IntegerArgumentType.integer(1, 1_000_000)).executes(ctx -> {
                if (!TotallyLegitMod.CONFIG.paymentsEnabled) return disabled(ctx.getSource(), "Payments");
                ServerPlayerEntity sender = ctx.getSource().getPlayerOrThrow();
                ServerPlayerEntity recipient = EntityArgumentType.getPlayer(ctx, "player");
                SimulatedEconomy.announcePayment(sender, recipient, IntegerArgumentType.getInteger(ctx, "amount"));
                return 1;
            }))));
    }

    private static int disabled(ServerCommandSource source, String module) {
        source.sendError(Text.literal(module + " module is disabled in config."));
        return 0;
    }
}
