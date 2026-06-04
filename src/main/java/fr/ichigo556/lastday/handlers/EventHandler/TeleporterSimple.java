package fr.ichigo556.lastday.handlers.EventHandler;

import net.minecraft.entity.Entity;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

public class TeleporterSimple extends Teleporter {

    private final WorldServer world;

    public TeleporterSimple(WorldServer worldIn) {
        super(worldIn);
        this.world = worldIn;
    }

    @Override
    public void placeInPortal(Entity entity, float rotationYaw) {
        entity.setPosition(0, 80, 0); // position safe
        entity.motionX = 0;
        entity.motionY = 0;
        entity.motionZ = 0;
    }
}