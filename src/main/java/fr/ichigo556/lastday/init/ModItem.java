package fr.ichigo556.lastday.init;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.item.*;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = LastDay.MODID)
public class ModItem {

    public static final Item ACCELERATION_STONE = new ItemAccelerationStone();
    public static final Item SLOW_DOWN_STONE = new ItemSlowDownStone();
    public static final Item STOP_STONE = new ItemStopStone();
    public static final Item SPACE_STONE = new ItemSpaceStone();
    public static final Item OBSERVATORY_TRIGGERER = new ItemObservatoryTriggerer();
    public static final Item TIME_SKIPPER = new ItemTimeSkipper();
    public static final Item TIME_RESETER = new ItemTimeReseter();
    public static final Item TIME_CONTROLLER = new ItemTimeController();

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(ACCELERATION_STONE);
        event.getRegistry().register(SLOW_DOWN_STONE);
        event.getRegistry().register(STOP_STONE);
        event.getRegistry().register(SPACE_STONE);
        event.getRegistry().register(OBSERVATORY_TRIGGERER);
        event.getRegistry().register(TIME_RESETER);
        event.getRegistry().register(TIME_SKIPPER);
        event.getRegistry().register(TIME_CONTROLLER);
    }

}