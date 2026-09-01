package fr.ichigo556.lastday.handlers.EventHandler;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.data.LastDayData;
import fr.ichigo556.lastday.structures.AncientObservatoryGenerator;
import fr.ichigo556.lastday.structures.EternalPlaceGenerator;
import net.minecraft.init.Biomes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class StructuresHandler {





    //Génère une seul fois la position de l'Ancient Observatory
    @SubscribeEvent
    public void createObservatoryPosition(PlayerEvent.PlayerLoggedInEvent event){

        if(event.player.world.isRemote)
            return;

        if(event.player.dimension != 0)
            return;

        LastDayData data = LastDayData.get(event.player.world);

        if(data.observatoryPos != null)
            return;

        WorldServer world = (WorldServer) event.player.world;

        while (true) {

            int x = world.rand.nextInt(30000) - 15000;
            int z = world.rand.nextInt(30000) - 15000;

            BlockPos pos = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));

            Biome biome = world.getBiome(pos);

            if (biome != Biomes.PLAINS
                    && biome != Biomes.FOREST
                    && biome != Biomes.BIRCH_FOREST
                    && biome != Biomes.ROOFED_FOREST
                    && biome != Biomes.TAIGA)
                continue;

            if (!AncientObservatoryGenerator.isValidLocation(world, pos))
                continue;

            data.observatoryPos = pos;
            data.markDirty();
            break;
        }
    }






    //Générer l'Ancient Observatory quand un joueur s'approche
    @SubscribeEvent
    public void generateObservatory(TickEvent.PlayerTickEvent event){

        if(event.phase != TickEvent.Phase.END)
            return;

        if(event.player.world.isRemote)
            return;

        if(event.player.dimension != 0)
            return;

        WorldServer overworld = event.player.getServer().getWorld(0);
        LastDayData data = LastDayData.get(overworld);

        if(data.observatoryGenerated)
            return;

        if(data.observatoryPos == null)
            return;

        if(event.player.getDistanceSq(data.observatoryPos) > 200 * 200)
            return;

        AncientObservatoryGenerator.generate(
                (WorldServer)event.player.world,
                data.observatoryPos);

        data.observatoryGenerated = true;
        data.markDirty();
    }






    //Génère l'Ancient Observatory en ruine
    @SubscribeEvent
    public void generateRuinedObservatory(TickEvent.PlayerTickEvent event) {

        if(event.phase != TickEvent.Phase.END)
            return;

        if(event.player.world.isRemote)
            return;

        if(event.player.dimension != LastDay.DIM_ID)
            return;

        WorldServer overworld = event.player.getServer().getWorld(0);
        LastDayData data = LastDayData.get(overworld);

        if(data.ruinedObservatoryGenerated)
            return;

        if(data.observatoryPos == null)
            return;

        if(event.player.getDistanceSq(data.observatoryPos) > 200 * 200)
            return;

        AncientObservatoryGenerator.generateRuins(
                (WorldServer) event.player.world,
                data.observatoryPos);

        data.ruinedObservatoryGenerated = true;
        data.markDirty();
    }

















    private void createEternalPlacePosition(WorldServer world, LastDayData data) {

        if (data.eternalPlacePos != null)
            return;

        if (data.observatoryPos == null)
            return;

        int radius = 200;

        int offsetX;
        int offsetZ;

        do {
            offsetX = world.rand.nextInt(radius * 2 + 1) - radius;
            offsetZ = world.rand.nextInt(radius * 2 + 1) - radius;
        }
        while (offsetX * offsetX + offsetZ * offsetZ > radius * radius);

        int x = data.observatoryPos.getX() + offsetX;
        int z = data.observatoryPos.getZ() + offsetZ;

        int y = world.getTopSolidOrLiquidBlock(
                new BlockPos(x, 0, z)
        ).getY();

        data.eternalPlacePos = new BlockPos(x, y, z);

        data.markDirty();
    }

    @SubscribeEvent
    public void generateEternalPlace(TickEvent.PlayerTickEvent event) {

        if(event.phase != TickEvent.Phase.END)
            return;

        if(event.player.world.isRemote)
            return;

        if(event.player.dimension != LastDay.DIM_ID)
            return;

        WorldServer overworld = event.player.getServer().getWorld(0);
        LastDayData data = LastDayData.get(overworld);

        if(data.observatoryPos == null)
            return;

        if(data.eternalPlaceGenerated)
            return;

        createEternalPlacePosition(
                (WorldServer) event.player.world,
                data
        );

        if(data.eternalPlacePos == null)
            return;

        if(event.player.getDistanceSq(data.eternalPlacePos) > 200 * 200)
            return;

        // boucle vit sur l'instance LastDay, pas Overworld
        LastDayData lastDayData = LastDayData.get(event.player.world);
        int boucle = lastDayData.boucle;

        EternalPlaceGenerator.clear(
                (WorldServer) event.player.world,
                data.eternalPlacePos
        );

        EternalPlaceGenerator.generate(
                (WorldServer) event.player.world,
                data.eternalPlacePos,
                boucle
        );

        data.eternalPlaceGenerated = true;
        data.markDirty();
    }

}
