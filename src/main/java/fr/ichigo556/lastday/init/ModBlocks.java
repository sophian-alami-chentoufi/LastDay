package fr.ichigo556.lastday.init;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.blocks.BlockLocalisator;
import fr.ichigo556.lastday.blocks.BlockTimeChanger;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Objects;

@Mod.EventBusSubscriber(modid = LastDay.MODID)
public class ModBlocks {

    public static Block TIME_CHANGER = new BlockTimeChanger();
    public static Block LOCALISATOR = new BlockLocalisator();


    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event){
        event.getRegistry().register(TIME_CHANGER);
        event.getRegistry().register(LOCALISATOR);
    }

    @SubscribeEvent
    public static void registerItemBlocks(RegistryEvent.Register<Item> event){
        event.getRegistry().register(new ItemBlock(TIME_CHANGER).setRegistryName(Objects.requireNonNull(TIME_CHANGER.getRegistryName())));
        event.getRegistry().register(new ItemBlock(LOCALISATOR).setRegistryName(Objects.requireNonNull(LOCALISATOR.getRegistryName())));
    }
}
