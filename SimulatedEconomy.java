package com.zyven.totallylegit.module;

import com.zyven.totallylegit.item.FakeItems;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class SimulatedEconomy {
    private SimulatedEconomy() {}

    public static void announcePayment(ServerPlayerEntity sender, ServerPlayerEntity recipient, int amount) {
        Text notice = Text.literal("[DEMO PAYMENT RECEIVED] ").formatted(Formatting.GREEN)
                .append(Text.literal("$" + amount + " simulated • no money transferred").formatted(Formatting.WHITE));
        sender.sendMessage(notice, false);
        recipient.sendMessage(notice, false);

        recipient.getWorld().playSound(null, recipient.getBlockPos(),
                SoundEvents.BLOCK_NOTE_BLOCK_PLING, SoundCategory.PLAYERS, 0.8f, 1.2f);
        recipient.getWorld().playSound(null, recipient.getBlockPos(),
                SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.7f, 1.0f);

        ItemEntity dropped = new ItemEntity(recipient.getWorld(), recipient.getX(),
                recipient.getY() + 0.8, recipient.getZ(), FakeItems.create("bill"));
        recipient.getWorld().spawnEntity(dropped);
        DemoRuntime.trackTemporaryDrop(dropped, 200);
        recipient.sendMessage(Text.literal("A demo $50 bill prop appeared. It has no value.").formatted(Formatting.GRAY), false);
    }
}
