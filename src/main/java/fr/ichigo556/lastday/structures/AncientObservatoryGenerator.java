package fr.ichigo556.lastday.structures;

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

    public static void generate(WorldServer world, BlockPos pos) {

        MinecraftServer server = world.getMinecraftServer();

        TemplateManager manager = world.getStructureTemplateManager();

        Template template = manager.get(server, new ResourceLocation("lastday", "lastday_test"));

        if (template == null) {
            System.out.println("Impossible de charger lastday_test.nbt");
            return;
        }

        PlacementSettings settings = new PlacementSettings()
                .setRotation(Rotation.NONE)
                .setMirror(Mirror.NONE);

        template.addBlocksToWorld(world, pos, settings);
    }

}