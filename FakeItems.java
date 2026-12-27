package com.zyven.totallylegit.item;

import com.zyven.totallylegit.TotallyLegitMod;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class FakeItems {
    private FakeItems() {}

    public static ItemStack create(String id) {
        String key = id.toLowerCase(Locale.ROOT);
        if (TotallyLegitMod.CONFIG.actuallyRealItemIds.contains(key)) {
            return ItemStack.EMPTY;
        }

        ItemStack stack;
        String displayName;
        List<Text> lore = new ArrayList<>();
        switch (key) {
            case "bill", "fifty" -> {
                stack = new ItemStack(Items.PAPER);
                displayName = "Demo $50 Bill";
                lore.add(line("Streamer prop • no monetary value", Formatting.GRAY));
            }
            case "receipt" -> {
                stack = new ItemStack(Items.WRITABLE_BOOK);
                displayName = "Payment Receipt";
                lore.add(line("Transaction: DEMO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT), Formatting.GRAY));
                lore.add(line("Refund page: simulated transaction only", Formatting.DARK_GRAY));
            }
            case "excalibur" -> {
                stack = new ItemStack(Items.WOODEN_SWORD);
                displayName = "Excalibur";
                lore.add(line("Sharpness X • Fire Aspect II (display text only)", Formatting.GRAY));
            }
            case "chestplate", "netherite_chestplate" -> {
                stack = new ItemStack(Items.LEATHER_CHESTPLATE);
                displayName = "Netherite Chestplate";
                lore.add(line("Dyed leather cosmetic • not netherite", Formatting.GRAY));
            }
            case "mending" -> {
                stack = new ItemStack(Items.BOOK);
                displayName = "Mending";
                lore.add(line("Display prop only • no enchantment applied", Formatting.GRAY));
            }
            case "fortune", "fortune3" -> {
                stack = new ItemStack(Items.BOOK);
                displayName = "Fortune III";
                lore.add(line("Display prop only • no enchantment applied", Formatting.GRAY));
            }
            case "diamonds", "diamond" -> {
                stack = new ItemStack(Items.DIAMOND);
                displayName = "Demo Diamond";
                lore.add(line("Simulated reward • no redeemable value", Formatting.GRAY));
            }
            case "trial" -> {
                stack = new ItemStack(Items.AMETHYST_SHARD);
                displayName = "Trial Token";
                lore.add(line("[DEMO TRIAL] Expires 60 seconds after delivery", Formatting.YELLOW));
            }
            default -> {
                stack = new ItemStack(Items.PAPER);
                displayName = "Demo Token";
                lore.add(line("Streamer prop • simulated only", Formatting.GRAY));
            }
        }

        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(displayName).formatted(Formatting.AQUA));
        lore.add(line("[DEMO — NOT REAL]", Formatting.DARK_GRAY));
        stack.set(DataComponentTypes.LORE, new LoreComponent(lore));
        stack.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
        return stack;
    }

    public static boolean isFake(ItemStack stack) {
        if (stack.isEmpty()) return false;
        LoreComponent lore = stack.get(DataComponentTypes.LORE);
        if (lore == null) return false;
        return lore.lines().stream().anyMatch(t -> t.getString().contains("[DEMO — NOT REAL]"));
    }

    public static boolean isTrial(ItemStack stack) {
        if (stack.isEmpty()) return false;
        LoreComponent lore = stack.get(DataComponentTypes.LORE);
        return lore != null && lore.lines().stream().anyMatch(t -> t.getString().contains("[DEMO TRIAL]"));
    }

    public static ItemStack addRevealLore(ItemStack original) {
        ItemStack copy = original.copy();
        LoreComponent old = copy.getOrDefault(DataComponentTypes.LORE, LoreComponent.DEFAULT);
        List<Text> lines = new ArrayList<>(old.lines());
        if (lines.stream().noneMatch(t -> t.getString().contains("[NOT REAL]"))) {
            lines.add(line("[NOT REAL]", Formatting.DARK_GRAY));
        }
        copy.set(DataComponentTypes.LORE, new LoreComponent(lines));
        return copy;
    }

    private static Text line(String text, Formatting color) {
        return Text.literal(text).formatted(color);
    }
}
