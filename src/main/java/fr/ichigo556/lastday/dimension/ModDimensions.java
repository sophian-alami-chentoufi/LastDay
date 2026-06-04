package fr.ichigo556.lastday.dimension;

import fr.ichigo556.lastday.LastDay;
import net.minecraft.world.DimensionType;
import net.minecraftforge.common.DimensionManager;

public class ModDimensions {

    public static DimensionType LASTDAY_DIM;

    public static void registerDimensions() {
        LASTDAY_DIM = DimensionType.register(
                "lastday_dim",
                "_ld",
                LastDay.DIM_ID,
                WorldProviderLastDay.class,
                false
        );

        DimensionManager.registerDimension(LastDay.DIM_ID, LASTDAY_DIM);
    }
}