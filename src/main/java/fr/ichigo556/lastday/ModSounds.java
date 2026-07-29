package fr.ichigo556.lastday;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ModSounds {

    public static final ResourceLocation RESETING_LINK = new ResourceLocation("lastday", "reseting");
    public static final SoundEvent RESETING = new SoundEvent(RESETING_LINK).setRegistryName("reseting");


    @SubscribeEvent
    public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        event.getRegistry().register(ModSounds.RESETING);
    }

}