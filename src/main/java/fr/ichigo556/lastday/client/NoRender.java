package fr.ichigo556.lastday.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class NoRender extends IRenderHandler {
    @Override
    public void render(float partialTicks, WorldClient world, Minecraft mc) {}
}