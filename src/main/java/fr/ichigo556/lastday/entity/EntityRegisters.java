package fr.ichigo556.lastday.entity;

import fr.ichigo556.lastday.LastDay;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.EntityRegistry;

public class EntityRegisters {
    public static void register(){
        EntityRegistry.registerModEntity(
                new ResourceLocation(LastDay.MODID, "meteorite"),
                MeteoriteEntity.class,
                "meteorite",
                1,
                LastDay.instance,
                64, 1, false
        );

        EntityRegistry.registerModEntity(
                new ResourceLocation(LastDay.MODID, "last_entity"),
                LastEntity.class,
                "last_entity",
                2,
                LastDay.instance,
                160, 1, false
        );
    }
}
