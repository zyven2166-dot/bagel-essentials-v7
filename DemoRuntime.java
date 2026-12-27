package com.zyven.totallylegit.module;

import com.zyven.totallylegit.TotallyLegitMod;
import com.zyven.totallylegit.item.FakeItems;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.boss.BossBar;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class DemoRuntime {
    private static final Map<UUID, Integer> temporaryDrops = new HashMap<>();
    private static final Map<UUID, Integer> trialTicks = new HashMap<>();
    private static final ServerBossBar hudBar = new ServerBossBar(
            Text.literal("DEMO DONATION GOAL"), BossBar.Color.GREEN, BossBar.Style.PROGRESS);
    private static final ServerBossBar restartBar = new ServerBossBar(
            Text.literal("DEMO RESTART"), BossBar.Color.YELLOW, BossBar.Style.PROGRESS);

    private static MinecraftServer server;
    private static int ticks;
    private static int goalProgress;
    private static int restartTicks = -1;
    private static int giveawayTicks = -1;

    private DemoRuntime() {}

    public static void onServerStarted(MinecraftServer running) {
        server = running;
        ticks = 0;
        goalProgress = 0;
        if (TotallyLegitMod.CONFIG.hudEnabled) {
            for (ServerPlayerEntity player : running.getPlayerManager().getPlayerList()) {
                hudBar.addPlayer(player);
                restartBar.addPlayer(player);
            }
        }
    }

    public static void onServerStopping(MinecraftServer stopping) {
        temporaryDrops.clear();
        trialTicks.clear();
        server = null;
    }

    public static void trackTemporaryDrop(ItemEntity entity, int durationTicks) {
        temporaryDrops.put(entity.getUuid(), durationTicks);
    }

    public static void startGiveaway(ServerPlayerEntity host) {
        giveawayTicks = 20 * 60;
        broadcast(Text.literal("[DEMO GIVEAWAY] Countdown started: 60 seconds. No real prize.").formatted(Formatting.LIGHT_PURPLE));
    }

    public static void startRestart(ServerPlayerEntity host) {
        restartTicks = 20 * 300;
        restartBar.setVisible(true);
        restartBar.setPercent(1.0f);
        broadcast(Text.literal("[DEMO] Fake restart countdown started (5:00). The server will NOT restart.").formatted(Formatting.YELLOW));
    }

    public static void tick(MinecraftServer currentServer) {
        ticks++;
        tickDrops();
        tickTrials();
        tickGiveaway();
        tickRestart();

        if (TotallyLegitMod.CONFIG.hudEnabled && ticks % 20 == 0) {
            goalProgress = (goalProgress + 1) % 101;
            hudBar.setPercent(goalProgress / 100.0f);
            hudBar.setName(Text.literal("DEMO DONATION GOAL: $" + goalProgress + " / $100 (simulated)"));
            for (ServerPlayerEntity player : currentServer.getPlayerManager().getPlayerList()) {
                player.sendMessage(Text.literal("DEMO TPS: 20.0 • simulated readout").formatted(Formatting.DARK_AQUA), true);
            }
        }
    }

    private static void tickDrops() {
        if (server == null || temporaryDrops.isEmpty()) return;
        Iterator<Map.Entry<UUID, Integer>> it = temporaryDrops.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Integer> entry = it.next();
            int left = entry.getValue() - 1;
            ItemEntity entity = findItemEntity(entry.getKey());
            if (left <= 0) {
                if (entity != null) entity.discard();
                it.remove();
            } else {
                entry.setValue(left);
            }
        }
    }

    private static ItemEntity findItemEntity(UUID id) {
        if (server == null) return null;
        for (var world : server.getWorlds()) {
            var entity = world.getEntity(id);
            if (entity instanceof ItemEntity item) return item;
        }
        return null;
    }

    private static void tickTrials() {
        if (server == null || server.getTicks() % 20 != 0) return;
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            for (int slot = 0; slot < player.getInventory().size(); slot++) {
                var stack = player.getInventory().getStack(slot);
                if (!FakeItems.isTrial(stack)) continue;
                int left = trialTicks.getOrDefault(player.getUuid(), 60) - 1;
                trialTicks.put(player.getUuid(), left);
                if (left <= 0) {
                    player.getInventory().setStack(slot, net.minecraft.item.ItemStack.EMPTY);
                    player.sendMessage(Text.literal("Your demo trial has expired.").formatted(Formatting.GRAY), false);
                    trialTicks.remove(player.getUuid());
                }
            }
        }
    }

    private static void tickGiveaway() {
        if (giveawayTicks < 0 || server == null) return;
        giveawayTicks--;
        if (giveawayTicks == 0) {
            var players = server.getPlayerManager().getPlayerList();
            if (!players.isEmpty()) {
                ServerPlayerEntity winner = players.get(ThreadLocalRandom.current().nextInt(players.size()));
                winner.getInventory().offerOrDrop(FakeItems.create("diamonds"));
                broadcast(Text.literal("[DEMO GIVEAWAY] " + winner.getName().getString()
                        + " won a demo diamond! No real prize.").formatted(Formatting.LIGHT_PURPLE));
            }
            giveawayTicks = -1;
        } else if (giveawayTicks % 1200 == 0) {
            broadcast(Text.literal("[DEMO GIVEAWAY] " + (giveawayTicks / 20) + " seconds remaining.").formatted(Formatting.LIGHT_PURPLE));
        }
    }

    private static void tickRestart() {
        if (restartTicks < 0 || server == null) return;
        restartTicks--;
        if (restartTicks <= 0) {
            restartBar.setVisible(false);
            broadcast(Text.literal("[DEMO] Fake restart countdown finished. Nothing restarted.").formatted(Formatting.YELLOW));
            restartTicks = -1;
            return;
        }
        restartBar.setPercent(restartTicks / 6000.0f);
        int seconds = restartTicks / 20;
        restartBar.setName(Text.literal(String.format("DEMO RESTART: %d:%02d (server stays online)", seconds / 60, seconds % 60)));
    }

    public static void attachPlayer(ServerPlayerEntity player) {
        if (TotallyLegitMod.CONFIG.hudEnabled) {
            hudBar.addPlayer(player);
            restartBar.addPlayer(player);
        }
    }

    public static void detachPlayer(ServerPlayerEntity player) {
        hudBar.removePlayer(player);
        restartBar.removePlayer(player);
    }

    private static void broadcast(Text message) {
        if (server != null) server.getPlayerManager().broadcast(message, false);
    }
}
