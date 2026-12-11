package com.deathqueue;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;

@Mod(DeathQueueMod.MOD_ID)
public class DeathQueueMod {

    public static final String MOD_ID = "deathqueue";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DeathQueueMod() {
        ModLoadingContext ctx = ModLoadingContext.get();

        // Mod solo de servidor: los jugadores no necesitan tenerlo instalado.
        ctx.registerExtensionPoint(
                IExtensionPoint.DisplayTest.class,
                () -> new IExtensionPoint.DisplayTest(
                        () -> IExtensionPoint.DisplayTest.IGNORESERVERONLY,
                        (remote, isServer) -> true));

        ctx.registerConfig(ModConfig.Type.COMMON, DQConfig.SPEC, "deathqueue-common.toml");

        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        DeathQueueCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            SoundQueue.tick(server);
        }
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        SoundQueue.clear();
    }
}
