package fr.ichigo556.lastday.handlers.EventHandler;

import fr.ichigo556.lastday.LastDay;
import fr.ichigo556.lastday.blocks.BlockLocalisator;
import fr.ichigo556.lastday.data.LastDayData;
import fr.ichigo556.lastday.dimension.WorldProviderLastDay;
import fr.ichigo556.lastday.entity.MeteoriteEntity;
import fr.ichigo556.lastday.init.ModBlocks;
import fr.ichigo556.lastday.init.ModItem;
import fr.ichigo556.lastday.network.PacketHandler;
import fr.ichigo556.lastday.network.PacketStartTimeChanger;
import fr.ichigo556.lastday.structures.AncientObservatoryGenerator;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Biomes;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class EventHandlerLastDay {
    public static int nbFlammes = 5; //Nombres de flammes par econdes

    // ── Paramètres éclairs ───────────────────────────────────────────────────────
    public static int LIGHTNING_FREQUENCY_MIN = 60;   // 3 secondes
    public static int LIGHTNING_FREQUENCY_MAX = 120;  // 6 secondes
    public static int LIGHTNING_COUNT_MIN = 1;
    public static int LIGHTNING_COUNT_MAX = 4;
    public static int LIGHTNING_RANGE = 40;
    // ────────────────────────────────────────────────────────────────────────────


    private long nextLightningTick = -1;
    private long nextFireTick = -1;
    private long nextMeteoriteTick = -1;

    // Délai initial avant le premier déclenchement (en ticks)
    public static int INITIAL_DELAY = 200; // 10 secondes



    //Debug : accès facile a la dimension
    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        //Handler éphémère pour tester le monde
        if (event.getWorld().isRemote) return;
        if (event.getItemStack().getItem() != Items.STICK) return;

        EntityPlayerMP player = (EntityPlayerMP) event.getEntityPlayer();
        int targetDim = (player.dimension == 0) ? LastDay.DIM_ID : 0;
        WorldServer world = player.getServer().getWorld(targetDim);
        player.changeDimension(targetDim, new TeleporterSimple(world));
    }


    //Debug : affiche les ticks de la dimension
    /*
    @SubscribeEvent
    public void onDebugTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player.world.provider instanceof WorldProviderLastDay)) return;
        event.player.sendMessage(new net.minecraft.util.text.TextComponentString("[LastDay DEBUG] Tick : " + event.player.world.getTotalWorldTime()));
    }
    */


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





    // ── Toutes les stones ───────────────────────────────────────────────────────


    @SubscribeEvent
    public void getAccelerationStone(PlayerWakeUpEvent event) {

        if (event.updateWorld()) return;

        EntityPlayer player = event.getEntityPlayer();

        if (player.world.isRemote) return;

        ItemStack stack = new ItemStack(ModItem.ACCELERATION_STONE);

        if (!player.inventory.hasItemStack(stack)) {
            player.addItemStackToInventory(stack);
        }
    }

    @SubscribeEvent
    public void getSlowDownStone(BlockEvent.HarvestDropsEvent event) {

        if(event.getWorld().isRemote) return;

        if(!(event.getHarvester() instanceof EntityPlayer))
            return;

        Block block = event.getState().getBlock();
        if(block != Blocks.WHEAT && block != Blocks.POTATOES && block != Blocks.CARROTS && block != Blocks.BEETROOTS)
            return;

        BlockCrops crop = (BlockCrops) event.getState().getBlock();

        if(!crop.isMaxAge(event.getState()))
            return;

        EntityPlayer player = event.getHarvester();

        ItemStack stack = new ItemStack(ModItem.SLOW_DOWN_STONE);

        if(!player.inventory.hasItemStack(stack)) {
            player.addItemStackToInventory(stack);
        }
    }

    @SubscribeEvent
    public void getStopStone1(LivingDeathEvent event) {

        if (!(event.getEntityLiving() instanceof EntityPlayerMP))
            return;

        EntityPlayerMP player = (EntityPlayerMP) event.getEntityLiving();

        LastDayData data = LastDayData.get(event.getEntity().world);

        data.candidatStopStone.add(player.getUniqueID());

        data.markDirty();
    }
    @SubscribeEvent
    public void getStopStone2(PlayerEvent.PlayerRespawnEvent event) {

        EntityPlayer player = event.player;

        LastDayData data = LastDayData.get(event.player.world);

        if (!data.candidatStopStone.remove(player.getUniqueID()))
            return;

        ItemStack stack = new ItemStack(ModItem.STOP_STONE);

        if (!player.inventory.hasItemStack(stack)) {
            player.addItemStackToInventory(stack);
        }
    }

    @SubscribeEvent
    public void getSpaceStone(PlayerEvent.PlayerChangedDimensionEvent event) {

        EntityPlayer player = event.player;

        if(player.world.isRemote)
            return;

        ItemStack stack = new ItemStack(ModItem.SPACE_STONE);

        if(!player.inventory.hasItemStack(stack)) {
            player.addItemStackToInventory(stack);
        }
    }

    //Donne les coos de l'Ancient Observatory quand on clique droit avec l'Observatory Triggerer
    @SubscribeEvent
    public void onUseObservatoryTriggerer(PlayerInteractEvent.RightClickItem event) {

        if (event.getWorld().isRemote)
            return;

        if (event.getItemStack().getItem() != ModItem.OBSERVATORY_TRIGGERER)
            return;

        WorldServer overworld = event.getEntityPlayer().getServer().getWorld(0);

        LastDayData overworldData = LastDayData.get(overworld);
        LastDayData currentWorldData = LastDayData.get(event.getWorld());

        if (overworldData.observatoryPos == null) {
            event.getEntityPlayer().sendMessage(
                    new TextComponentString("Observatory not generated.")
            );
            return;
        }

        BlockPos pos = overworldData.observatoryPos;

        event.getEntityPlayer().sendMessage(
                new TextComponentString(
                        TextFormatting.GRAY + "The Triggerer resonates...\n" +
                                TextFormatting.DARK_PURPLE+ "Forgotten coordinates recovered:\n"+
                        TextFormatting.GRAY + "  X: " +TextFormatting.GOLD + pos.getX() +
                        TextFormatting.GRAY + "  Y: " +TextFormatting.GOLD + "???" +
                        TextFormatting.GRAY + "  Z: " +TextFormatting.GOLD + pos.getZ()
                )
        );

        int x = overworldData.observatoryPos.getX()+16;
        int z = overworldData.observatoryPos.getZ()+18;
        int y = 100;
        for(int i = 0; i<256; i++){
            BlockPos checkPos = new BlockPos(x,i,z);
            if (event.getWorld().getBlockState(checkPos).getBlock() == ModBlocks.LOCALISATOR) {
                y = i;
                break;
            }
        }
        BlockPos localisatorPos = new BlockPos(x,y,z);
        //Trouver la pos du localisator
        event.getWorld().setBlockState(
                localisatorPos,
                event.getWorld().getBlockState(localisatorPos)
                        .withProperty(BlockLocalisator.ACTIVATED, true)
        );

        currentWorldData.activatedLocalisator = localisatorPos;
        currentWorldData.localisatorDeactivateTick = event.getWorld().getTotalWorldTime() + 100;
        currentWorldData.markDirty();
    }

    @SubscribeEvent
    public void updateLocalisator(TickEvent.WorldTickEvent event) {

        if (event.phase != TickEvent.Phase.END)
            return;

        if (event.world.isRemote)
            return;

        LastDayData data = LastDayData.get(event.world);

        if (data.activatedLocalisator == null)
            return;

        if (event.world.getTotalWorldTime() < data.localisatorDeactivateTick)
            return;

        event.world.setBlockState(
                data.activatedLocalisator,
                event.world.getBlockState(data.activatedLocalisator)
                        .withProperty(BlockLocalisator.ACTIVATED, false)
        );

        data.activatedLocalisator = null;
        data.localisatorDeactivateTick = -1;
        data.markDirty();
    }



















    /* Event en lien avec l'ambiance de la dimension */
    //Event 2 : Incendies aléatoire autour du joueur
    @SubscribeEvent
    public void onServerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.player.world.isRemote) return;
        if (!(event.player.world.provider instanceof WorldProviderLastDay)) return;

        EntityPlayer player = event.player;
        long now = player.world.getTotalWorldTime();

        if (nextFireTick == -1) {
            nextFireTick = now + INITIAL_DELAY + player.world.rand.nextInt(100);
            return;
        }
        if (now < nextFireTick) return;

        // Planifie le prochain incendie
        nextFireTick = now + 20 + player.world.rand.nextInt(60);

        if (player.world.rand.nextInt(3) != 0) return;

        for (int i = 0; i < nbFlammes; i++) {
            int range = 50;
            int x = (int) player.posX + player.world.rand.nextInt(range * 2) - range;
            int z = (int) player.posZ + player.world.rand.nextInt(range * 2) - range;
            BlockPos ground = player.world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));
            if (player.world.isAirBlock(ground)) {
                player.world.setBlockState(ground, Blocks.FIRE.getDefaultState(), 3);
            }
        }
    }

    //Event 3 : Eclaires aléatoire autour du joueur
    @SubscribeEvent
    public void onLightningStrike(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.player.world.isRemote) return;
        if (!(event.player.world.provider instanceof WorldProviderLastDay)) return;

        EntityPlayer player = event.player;
        World world = player.world;
        long now = world.getTotalWorldTime();

        if (nextLightningTick == -1) {
            nextLightningTick = now + INITIAL_DELAY + world.rand.nextInt(100);
            return;
        }
        if (now < nextLightningTick) return;

        // Planifie le prochain éclair
        nextLightningTick = now + LIGHTNING_FREQUENCY_MIN + world.rand.nextInt(
                LIGHTNING_FREQUENCY_MAX - LIGHTNING_FREQUENCY_MIN);

        int count = LIGHTNING_COUNT_MIN + world.rand.nextInt(
                LIGHTNING_COUNT_MAX - LIGHTNING_COUNT_MIN + 1);

        for (int i = 0; i < count; i++) {
            int x = (int) player.posX + world.rand.nextInt(LIGHTNING_RANGE * 2) - LIGHTNING_RANGE;
            int z = (int) player.posZ + world.rand.nextInt(LIGHTNING_RANGE * 2) - LIGHTNING_RANGE;
            BlockPos pos = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));
            world.addWeatherEffect(new EntityLightningBolt(world, pos.getX(), pos.getY(), pos.getZ(), false));
        }
    }

    //Event 4 : Pluie de météorites
    @SubscribeEvent
    public void onMeteoriteSpawn(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.player.world.isRemote) return;
        if (!(event.player.world.provider instanceof WorldProviderLastDay)) return;

        EntityPlayer player = event.player;
        World world = player.world;
        long now = world.getTotalWorldTime();

        if (nextMeteoriteTick == -1) {
            nextMeteoriteTick = now + INITIAL_DELAY + world.rand.nextInt(100);
            return;
        }
        if (now < nextMeteoriteTick) return;

        // Planifie la prochaine vague
        nextMeteoriteTick = now + MeteoriteEntity.FREQUENCY_MIN + world.rand.nextInt(
                MeteoriteEntity.FREQUENCY_MAX - MeteoriteEntity.FREQUENCY_MIN);

        if (world.rand.nextInt(2) != 0) return;

        int count = MeteoriteEntity.COUNT_MIN + world.rand.nextInt(
                MeteoriteEntity.COUNT_MAX - MeteoriteEntity.COUNT_MIN + 1);
        int range = 30;

        for (int i = 0; i < count; i++) {
            double x = player.posX + world.rand.nextInt(range * 2) - range;
            double z = player.posZ + world.rand.nextInt(range * 2) - range;
            double y = player.posY + 60 + world.rand.nextInt(20);
            world.spawnEntity(new MeteoriteEntity(world, x, y, z));
        }
    }



    //Activer l'animation de tp, puis tp le joueur vers LastDay (ou l'overworld)
    @SubscribeEvent
    public void onRightClickTimeChanger(PlayerInteractEvent.RightClickBlock event){

        if(event.getWorld().isRemote)
            return;

        if(event.getWorld().getBlockState(event.getPos()).getBlock() != ModBlocks.TIME_CHANGER)
            return;

        EntityPlayerMP player = (EntityPlayerMP) event.getEntityPlayer();


        if(player.dimension == 0) {
            PacketHandler.INSTANCE.sendTo(
                    new PacketStartTimeChanger(),
                    player);

            event.setCanceled(true);
        }
        else{
            player.changeDimension(0, new TeleporterSimple(player.getServerWorld()));
            player.sendMessage(new TextComponentString(
                    TextFormatting.GRAY +
                            "The flow of time has stabilized."
            ));
        }
    }






    public static void register() {
        MinecraftForge.EVENT_BUS.register(new EventHandlerLastDay());
    }
}