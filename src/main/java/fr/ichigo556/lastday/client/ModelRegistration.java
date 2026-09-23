package fr.ichigo556.lastday.client;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.init.ModBlocks;
import fr.ichigo556.lastday.init.ModItem;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = LastDay.MODID, value = Side.CLIENT)
public class ModelRegistration {

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        ModelLoader.setCustomModelResourceLocation(
                ModItem.ACCELERATION_STONE,
                0,
                new ModelResourceLocation(
                        ModItem.ACCELERATION_STONE.getRegistryName(),
                        "inventory"
                )
        );

        ModelLoader.setCustomModelResourceLocation(
                ModItem.SLOW_DOWN_STONE,
                0,
                new ModelResourceLocation(
                        ModItem.SLOW_DOWN_STONE.getRegistryName(),
                        "inventory"
                )
        );

        ModelLoader.setCustomModelResourceLocation(
                ModItem.STOP_STONE,
                0,
                new ModelResourceLocation(
                        ModItem.STOP_STONE.getRegistryName(),
                        "inventory"
                )
        );
        ModelLoader.setCustomModelResourceLocation(
                ModItem.SPACE_STONE,
                0,
                new ModelResourceLocation(
                        ModItem.SPACE_STONE.getRegistryName(),
                        "inventory"
                )
        );

        ModelLoader.setCustomModelResourceLocation(
                ModItem.OBSERVATORY_TRIGGERER,
                0,
                new ModelResourceLocation(
                        ModItem.OBSERVATORY_TRIGGERER.getRegistryName(),
                        "inventory"
                )
        );

        ModelLoader.setCustomModelResourceLocation(
                ModItem.TIME_RESETER,
                0,
                new ModelResourceLocation(
                        ModItem.TIME_RESETER.getRegistryName(),
                        "inventory"
                )
        );

        ModelLoader.setCustomModelResourceLocation(
                ModItem.TIME_SKIPPER,
                0,
                new ModelResourceLocation(
                        ModItem.TIME_SKIPPER.getRegistryName(),
                        "inventory"
                )
        );

        ModelLoader.setCustomModelResourceLocation(
                ModItem.TIME_CONTROLLER,
                0,
                new ModelResourceLocation(
                        ModItem.TIME_CONTROLLER.getRegistryName(),
                        "inventory"
                )
        );







        ModelLoader.setCustomModelResourceLocation(
                Item.getItemFromBlock(ModBlocks.TIME_CHANGER),
                0,
                new ModelResourceLocation(
                        ModBlocks.TIME_CHANGER.getRegistryName(),
                        "inventory"
                )
        );

        ModelLoader.setCustomModelResourceLocation(
                Item.getItemFromBlock(ModBlocks.LOCALISATOR),
                0,
                new ModelResourceLocation(
                        ModBlocks.LOCALISATOR.getRegistryName(),
                        "inventory"
                )
        );



    }

}