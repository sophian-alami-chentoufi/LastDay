package fr.ichigo556.lastday;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ModSounds {

    public static final ResourceLocation RESETING_LINK = new ResourceLocation("lastday", "reseting");
    public static final SoundEvent RESETING = new SoundEvent(RESETING_LINK).setRegistryName("reseting");

    public static final ResourceLocation BOSS_MUSIC_LINK = new ResourceLocation("lastday", "last_entity_theme");
    public static final SoundEvent BOSS_MUSIC = new SoundEvent(BOSS_MUSIC_LINK).setRegistryName("last_entity_theme");

    public static final ResourceLocation SUPERNOVA_LINK = new ResourceLocation("lastday", "supernova");
    public static final SoundEvent SUPERNOVA = new SoundEvent(SUPERNOVA_LINK).setRegistryName("supernova");


    @SubscribeEvent
    public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        event.getRegistry().register(ModSounds.RESETING);
        event.getRegistry().register(ModSounds.BOSS_MUSIC);
        event.getRegistry().register(ModSounds.SUPERNOVA);
    }

}