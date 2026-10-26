package fr.ichigo556.lastday.handlers.EventHandler;

import net.minecraft.entity.Entity;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

public class TeleporterFixed extends Teleporter {

    private final double x, y, z;
    private final float yaw, pitch;

    public TeleporterFixed(WorldServer world, double x, double y, double z, float yaw, float pitch) {
        super(world);
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    @Override
    public void placeInPortal(Entity entity, float rotationYaw) {
        entity.setLocationAndAngles(x, y, z, yaw, pitch);
        entity.motionX = 0;
        entity.motionY = 0;
        entity.motionZ = 0;
        entity.fallDistance = 0F;
    }
}