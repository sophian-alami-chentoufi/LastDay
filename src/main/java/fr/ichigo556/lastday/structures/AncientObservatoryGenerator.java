package fr.ichigo556.lastday.structures;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;
import net.minecraft.world.gen.structure.template.TemplateManager;

public class AncientObservatoryGenerator {

    public static final int HALF_SIZE = 20; // rayon de la structure

    public static void generate(WorldServer world, BlockPos pos) {

        MinecraftServer server = world.getMinecraftServer();

        TemplateManager manager = world.getStructureTemplateManager();

        Template template = manager.get(server,
                new ResourceLocation("lastday", "lastday_ancient_observatory"));

        PlacementSettings settings = new PlacementSettings()
                .setRotation(Rotation.NONE)
                .setMirror(Mirror.NONE);

        template.addBlocksToWorld(world, pos, settings);
    }

    public static void generateRuins(WorldServer world, BlockPos pos) {

        MinecraftServer server = world.getMinecraftServer();

        TemplateManager manager = world.getStructureTemplateManager();

        Template template = manager.get(
                server,
                new ResourceLocation(
                        "lastday",
                        "lastday_ancient_observatory_ruins"));

        PlacementSettings settings = new PlacementSettings()
                .setRotation(Rotation.NONE)
                .setMirror(Mirror.NONE);

        template.addBlocksToWorld(world, pos, settings);
    }

    public static boolean isValidLocation(WorldServer world, BlockPos center) {

        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;

        int goodGround = 0;
        int total = 0;

        for (int x = -HALF_SIZE; x <= HALF_SIZE; x++) {
            for (int z = -HALF_SIZE; z <= HALF_SIZE; z++) {

                BlockPos top = world.getTopSolidOrLiquidBlock(center.add(x, 0, z));
                BlockPos ground = top.down();

                Block block = world.getBlockState(ground).getBlock();

                // Refuse immédiatement eau ou lave
                if (block == Blocks.WATER
                        || block == Blocks.FLOWING_WATER
                        || block == Blocks.LAVA
                        || block == Blocks.FLOWING_LAVA)
                    return false;

                // Refuse immédiatement les arbres
                if (block == Blocks.LOG
                        || block == Blocks.LOG2
                        || block == Blocks.LEAVES
                        || block == Blocks.LEAVES2)
                    return false;

                // Hauteur
                int y = ground.getY();

                minY = Math.min(minY, y);
                maxY = Math.max(maxY, y);

                total++;

                // Sol acceptable
                if (block == Blocks.GRASS
                        || block == Blocks.DIRT
                        || block == Blocks.STONE)
                    goodGround++;
            }
        }

        // Terrain trop accidenté
        if (maxY - minY > 4)
            return false;

        // Au moins 95 % de la zone doit être de l'herbe, de la terre ou de la pierre
        if (goodGround < total * 0.95)
            return false;

        return true;
    }

}