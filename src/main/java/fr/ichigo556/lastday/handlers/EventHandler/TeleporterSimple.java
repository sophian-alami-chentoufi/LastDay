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
        entity.setPosition(entity.getPosition().getX(), entity.getPosition().getY(), entity.getPosition().getZ()); // position identique a l'overworld
        entity.motionX = 0;
        entity.motionY = 0;
        entity.motionZ = 0;
    }
}