package fr.ichigo556.lastday.handlers.EventHandler;

import net.minecraftforge.common.MinecraftForge;

public class EventHandlerLastDay {

    public static void register() {
        MinecraftForge.EVENT_BUS.register(new EventHandlerLastDay());
        MinecraftForge.EVENT_BUS.register(new DebugHandler());
        MinecraftForge.EVENT_BUS.register(new ItemsHandler());
        MinecraftForge.EVENT_BUS.register(new CheckHandler());
        MinecraftForge.EVENT_BUS.register(new DimensionHandler());
        MinecraftForge.EVENT_BUS.register(new StonesHandler());
        MinecraftForge.EVENT_BUS.register(new StructuresHandler());
        MinecraftForge.EVENT_BUS.register(new TrialZoneHandler());
        MinecraftForge.EVENT_BUS.register(new StructureProtectionHandler());
        MinecraftForge.EVENT_BUS.register(new BossHandler());
        MinecraftForge.EVENT_BUS.register(new TimeControllerHandler());
        MinecraftForge.EVENT_BUS.register(new AdvancementHandler());
        MinecraftForge.EVENT_BUS.register(new SupernovaHandler());
    }
}