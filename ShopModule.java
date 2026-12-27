package com.zyven.totallylegit.module;

import com.zyven.totallylegit.item.FakeItems;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * Safe command-driven demo shop. It never consumes diamonds or any other real inventory item.
 * A GUI can be added later without changing the simulation's no-real-payment rule.
 */
public final class ShopModule {
    private ShopModule() {}

    public static void show(ServerPlayerEntity player) {
        player.sendMessage(Text.literal("========== TOTALLY LEGIT DEMO SHOP ==========").formatted(Formatting.GOLD), false);
        player.sendMessage(Text.literal("[1] Excalibur — DEMO $250 (was $500) • Only 3 left!").formatted(Formatting.YELLOW), false);
        player.sendMessage(Text.literal("[2] Mending Book — DEMO $100 • Only 3 left!").formatted(Formatting.YELLOW), false);
        player.sendMessage(Text.literal("[3] Trial Token — DEMO $50 • Only 3 left!").formatted(Formatting.YELLOW), false);
        player.sendMessage(Text.literal("Buy with: /legit buy <excalibur|mending|trial>").formatted(Formatting.GRAY), false);
        player.sendMessage(Text.literal("All prices and stock are staged. No real items or currency are taken.").formatted(Formatting.DARK_GRAY), false);
    }

    public static void buy(ServerPlayerEntity player, String id) {
        String itemId = switch (id.toLowerCase()) {
            case "excalibur" -> "excalibur";
            case "mending" -> "mending";
            case "trial" -> "trial";
            default -> null;
        };
        if (itemId == null) {
            player.sendMessage(Text.literal("Unknown demo shop item.").formatted(Formatting.RED), false);
            return;
        }
        var stack = FakeItems.create(itemId);
        if (stack.isEmpty()) {
            player.sendMessage(Text.literal("That ID is marked as actually-real in config and is disabled for fake item creation.").formatted(Formatting.RED), false);
            return;
        }
        player.getInventory().offerOrDrop(stack);
        player.sendMessage(Text.literal("[DEMO SHOP] Item granted for the staged demo price. No payment was collected.").formatted(Formatting.GREEN), false);
    }
}
