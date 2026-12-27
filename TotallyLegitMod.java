package com.zyven.totallylegit;

import com.zyven.totallylegit.command.LegitCommands;
import com.zyven.totallylegit.config.ModConfig;
import com.zyven.totallylegit.module.DemoRuntime;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TotallyLegitMod implements ModInitializer {
    public static final String MOD_ID = "totally_legit";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static ModConfig CONFIG;

    @Override
    public void onInitialize() {
        CONFIG = ModConfig.load();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                LegitCommands.register(dispatcher));
        ServerTickEvents.END_SERVER_TICK.register(DemoRuntime::tick);
        ServerLifecycleEvents.SERVER_STARTED.register(DemoRuntime::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPING.register(DemoRuntime::onServerStopping);
        LOGGER.info("Totally Legit loaded: all economy values are explicitly simulated.");
    }
}
