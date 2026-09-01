package fr.ichigo556.lastday.structures;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;
import net.minecraft.world.gen.structure.template.TemplateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import java.util.List;

public class EternalPlaceGenerator {

    public static void generate(WorldServer world, BlockPos pos, int boucle) {

        if (boucle < 0)
            boucle = 0;

        if (boucle > 5)
            boucle = 5;

        String structureName = "eternal_place_" + boucle;

        TemplateManager templateManager =
                world.getStructureTemplateManager();

        Template template = templateManager.get(
                world.getMinecraftServer(),
                new ResourceLocation("lastday", structureName)
        );

        if (template == null) {
            System.err.println(
                    "[LastDay] Impossible de trouver la structure : "
                            + structureName
            );
            return;
        }

        PlacementSettings settings = new PlacementSettings();

        settings.setIgnoreEntities(false);

        template.addBlocksToWorld(
                world,
                pos,
                settings,
                2
        );
    }

    public static void clear(WorldServer world, BlockPos pos) {
        int width = 32;
        int length = 24;
        int height = 12;

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < length; z++) {
                for (int y = 0; y < height; y++) {
                    BlockPos blockPos = pos.add(x, y, z);
                    world.setBlockToAir(blockPos);
                }
            }
        }

        AxisAlignedBB area = new AxisAlignedBB(
                pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + width, pos.getY() + height, pos.getZ() + length
        );

        List<Entity> entities = world.getEntitiesWithinAABB(Entity.class, area);
        for (Entity entity : entities) {
            entity.setDead();
        }
    }

    public static void repair(WorldServer world, BlockPos pos, int boucle, boolean trial3Solved) {

        generate(world, pos, boucle);

        if (boucle == 3 && trial3Solved) {
            BlockPos block1 = new BlockPos(pos.getX() + 17, pos.getY() + 1, pos.getZ() + 12);
            BlockPos block2 = new BlockPos(pos.getX() + 17, pos.getY() + 2, pos.getZ() + 12);
            world.setBlockToAir(block1);
            world.setBlockToAir(block2);
        }
    }
}