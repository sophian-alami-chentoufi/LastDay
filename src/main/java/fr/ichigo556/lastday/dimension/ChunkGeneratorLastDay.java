package fr.ichigo556.lastday.dimension;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldEntitySpawner;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.ChunkGeneratorSettings;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.MapGenBase;
import net.minecraft.world.gen.MapGenCaves;
import net.minecraft.world.gen.MapGenRavine;
import net.minecraft.world.gen.NoiseGeneratorOctaves;
import net.minecraft.world.gen.NoiseGeneratorPerlin;
import net.minecraft.world.gen.feature.WorldGenDungeons;
import net.minecraft.world.gen.feature.WorldGenLakes;
import net.minecraft.world.gen.structure.MapGenMineshaft;
import net.minecraft.world.gen.structure.MapGenScatteredFeature;
import net.minecraft.world.gen.structure.MapGenStronghold;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraft.world.gen.structure.StructureOceanMonument;
import net.minecraft.world.gen.structure.WoodlandMansion;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.terraingen.InitNoiseGensEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.event.terraingen.TerrainGen;
import net.minecraftforge.event.terraingen.InitMapGenEvent.EventType;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

public class ChunkGeneratorLastDay implements IChunkGenerator {

    // 85% des troncs supprimés
    private static final float TREE_REMOVE_CHANCE = 0.85f;

    // Probabilité de remplacer herbe/terre par sable ou magma (0.0 = jamais, 1.0 = toujours)
    private static final float WASTELAND_CHANCE = 0.5f;

    protected static final IBlockState STONE = Blocks.STONE.getDefaultState();
    protected static final IBlockState OCEAN = Blocks.AIR.getDefaultState();

    private final Random rand;
    private NoiseGeneratorOctaves minLimitPerlinNoise;
    private NoiseGeneratorOctaves maxLimitPerlinNoise;
    private NoiseGeneratorOctaves mainPerlinNoise;
    private NoiseGeneratorPerlin surfaceNoise;
    public NoiseGeneratorOctaves scaleNoise;
    public NoiseGeneratorOctaves depthNoise;
    public NoiseGeneratorOctaves forestNoise;
    private final World world;
    private final boolean mapFeaturesEnabled;
    private final WorldType terrainType;
    private final double[] heightMap;
    private final float[] biomeWeights;
    private ChunkGeneratorSettings settings;
    private double[] depthBuffer;
    private MapGenBase caveGenerator;
    private MapGenStronghold strongholdGenerator;
    private MapGenVillage villageGenerator;
    private MapGenMineshaft mineshaftGenerator;
    private MapGenScatteredFeature scatteredFeatureGenerator;
    private MapGenBase ravineGenerator;
    private StructureOceanMonument oceanMonumentGenerator;
    private WoodlandMansion woodlandMansionGenerator;
    private Biome[] biomesForGeneration;
    double[] mainNoiseRegion;
    double[] minLimitRegion;
    double[] maxLimitRegion;
    double[] depthRegion;

    public ChunkGeneratorLastDay(World world) {
        this.world = world;
        this.mapFeaturesEnabled = world.getWorldInfo().isMapFeaturesEnabled();
        this.terrainType = world.getWorldInfo().getTerrainType();
        this.rand = new Random(world.getSeed());
        this.minLimitPerlinNoise = new NoiseGeneratorOctaves(this.rand, 16);
        this.maxLimitPerlinNoise = new NoiseGeneratorOctaves(this.rand, 16);
        this.mainPerlinNoise = new NoiseGeneratorOctaves(this.rand, 8);
        this.surfaceNoise = new NoiseGeneratorPerlin(this.rand, 4);
        this.scaleNoise = new NoiseGeneratorOctaves(this.rand, 10);
        this.depthNoise = new NoiseGeneratorOctaves(this.rand, 16);
        this.forestNoise = new NoiseGeneratorOctaves(this.rand, 8);
        this.heightMap = new double[825];
        this.biomeWeights = new float[25];
        this.depthBuffer = new double[256];

        this.caveGenerator = new MapGenCaves();
        this.strongholdGenerator = new MapGenStronghold();
        this.villageGenerator = new MapGenVillage();
        this.mineshaftGenerator = new MapGenMineshaft();
        this.scatteredFeatureGenerator = new MapGenScatteredFeature();
        this.ravineGenerator = new MapGenRavine();
        this.oceanMonumentGenerator = new StructureOceanMonument();

        this.caveGenerator = TerrainGen.getModdedMapGen(this.caveGenerator, EventType.CAVE);
        this.strongholdGenerator = (MapGenStronghold) TerrainGen.getModdedMapGen(this.strongholdGenerator, EventType.STRONGHOLD);
        this.villageGenerator = (MapGenVillage) TerrainGen.getModdedMapGen(this.villageGenerator, EventType.VILLAGE);
        this.mineshaftGenerator = (MapGenMineshaft) TerrainGen.getModdedMapGen(this.mineshaftGenerator, EventType.MINESHAFT);
        this.scatteredFeatureGenerator = (MapGenScatteredFeature) TerrainGen.getModdedMapGen(this.scatteredFeatureGenerator, EventType.SCATTERED_FEATURE);
        this.ravineGenerator = TerrainGen.getModdedMapGen(this.ravineGenerator, EventType.RAVINE);
        this.oceanMonumentGenerator = (StructureOceanMonument) TerrainGen.getModdedMapGen(this.oceanMonumentGenerator, EventType.OCEAN_MONUMENT);
        this.woodlandMansionGenerator = null;

        for (int i = -2; i <= 2; ++i) {
            for (int j = -2; j <= 2; ++j) {
                float f = 10.0F / MathHelper.sqrt((float) (i * i + j * j) + 0.2F);
                this.biomeWeights[i + 2 + (j + 2) * 5] = f;
            }
        }

        ChunkGeneratorSettings.Factory factory = new ChunkGeneratorSettings.Factory();
        factory.useStrongholds = false;
        factory.useVillages = false;
        factory.useMonuments = false;
        factory.useTemples = false;
        factory.useMansions = false;
        this.settings = factory.build();
        world.setSeaLevel(63);

        InitNoiseGensEvent.ContextOverworld ctx = new InitNoiseGensEvent.ContextOverworld(
                this.minLimitPerlinNoise, this.maxLimitPerlinNoise, this.mainPerlinNoise,
                this.surfaceNoise, this.scaleNoise, this.depthNoise, this.forestNoise);
        ctx = (InitNoiseGensEvent.ContextOverworld) TerrainGen.getModdedNoiseGenerators(world, this.rand, ctx);
        this.minLimitPerlinNoise = ctx.getLPerlin1();
        this.maxLimitPerlinNoise = ctx.getLPerlin2();
        this.mainPerlinNoise = ctx.getPerlin();
        this.surfaceNoise = ctx.getHeight();
        this.scaleNoise = ctx.getScale();
        this.depthNoise = ctx.getDepth();
        this.forestNoise = ctx.getForest();
    }

    public void setBlocksInChunk(int x, int y, ChunkPrimer primer) {
        this.biomesForGeneration = this.world.getBiomeProvider().getBiomesForGeneration(
                this.biomesForGeneration, x * 4 - 2, y * 4 - 2, 10, 10);
        this.generateHeightmap(x * 4, 0, y * 4);

        for (int i = 0; i < 4; ++i) {
            int j = i * 5;
            int k = (i + 1) * 5;
            for (int l = 0; l < 4; ++l) {
                int i1 = (j + l) * 33;
                int j1 = (j + l + 1) * 33;
                int k1 = (k + l) * 33;
                int l1 = (k + l + 1) * 33;
                for (int i2 = 0; i2 < 32; ++i2) {
                    double d0 = 0.125D;
                    double d1 = this.heightMap[i1 + i2];
                    double d2 = this.heightMap[j1 + i2];
                    double d3 = this.heightMap[k1 + i2];
                    double d4 = this.heightMap[l1 + i2];
                    double d5 = (this.heightMap[i1 + i2 + 1] - d1) * 0.125D;
                    double d6 = (this.heightMap[j1 + i2 + 1] - d2) * 0.125D;
                    double d7 = (this.heightMap[k1 + i2 + 1] - d3) * 0.125D;
                    double d8 = (this.heightMap[l1 + i2 + 1] - d4) * 0.125D;
                    for (int j2 = 0; j2 < 8; ++j2) {
                        double d10 = d1;
                        double d11 = d2;
                        double d12 = (d3 - d1) * 0.25D;
                        double d13 = (d4 - d2) * 0.25D;
                        for (int k2 = 0; k2 < 4; ++k2) {
                            double d16 = (d11 - d10) * 0.25D;
                            double lvt = d10 - d16;
                            for (int l2 = 0; l2 < 4; ++l2) {
                                if ((lvt += d16) > 0.0D) {
                                    primer.setBlockState(i * 4 + k2, i2 * 8 + j2, l * 4 + l2, STONE);
                                } else if (i2 * 8 + j2 < this.settings.seaLevel) {
                                    // ← ICI : OCEAN = AIR au lieu de this.oceanBlock
                                    primer.setBlockState(i * 4 + k2, i2 * 8 + j2, l * 4 + l2, OCEAN);
                                }
                            }
                            d10 += d12;
                            d11 += d13;
                        }
                        d1 += d5;
                        d2 += d6;
                        d3 += d7;
                        d4 += d8;
                    }
                }
            }
        }
    }

    public void replaceBiomeBlocks(int x, int z, ChunkPrimer primer, Biome[] biomes) {
        if (ForgeEventFactory.onReplaceBiomeBlocks(this, x, z, primer, this.world)) {
            this.depthBuffer = this.surfaceNoise.getRegion(this.depthBuffer,
                    x * 16, z * 16, 16, 16, 0.0625D, 0.0625D, 1.0D);
            for (int i = 0; i < 16; ++i) {
                for (int j = 0; j < 16; ++j) {
                    Biome biome = biomes[j + i * 16];
                    biome.genTerrainBlocks(this.world, this.rand, primer,
                            x * 16 + i, z * 16 + j, this.depthBuffer[j + i * 16]);
                }
            }
        }
    }

    @Override
    public Chunk generateChunk(int x, int z) {
        this.rand.setSeed((long) x * 341873128712L + (long) z * 132897987541L);
        ChunkPrimer primer = new ChunkPrimer();
        this.setBlocksInChunk(x, z, primer);
        this.biomesForGeneration = this.world.getBiomeProvider().getBiomes(
                this.biomesForGeneration, x * 16, z * 16, 16, 16);
        this.replaceBiomeBlocks(x, z, primer, this.biomesForGeneration);

        if (this.settings.useCaves)
            this.caveGenerator.generate(this.world, x, z, primer);
        if (this.settings.useRavines)
            this.ravineGenerator.generate(this.world, x, z, primer);

        if (this.mapFeaturesEnabled) {
            if (this.settings.useMineShafts)
                this.mineshaftGenerator.generate(this.world, x, z, primer);
            if (this.settings.useVillages)
                this.villageGenerator.generate(this.world, x, z, primer);
            if (this.settings.useStrongholds)
                this.strongholdGenerator.generate(this.world, x, z, primer);
            if (this.settings.useTemples)
                this.scatteredFeatureGenerator.generate(this.world, x, z, primer);
            if (this.settings.useMonuments)
                this.oceanMonumentGenerator.generate(this.world, x, z, primer);
            if (this.settings.useMansions)
                this.woodlandMansionGenerator.generate(this.world, x, z, primer);
        }

        // Twist 1 : remplacer les blocs d'herbe par des blocs de magma / sable
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                for (int y = 0; y < 256; y++) {
                    IBlockState state = primer.getBlockState(localX, y, localZ);
                    //Twist 2 : bloc de magma / sable
                    if (state.getBlock() == Blocks.GRASS || state.getBlock() == Blocks.DIRT) {
                        if (this.rand.nextFloat()<WASTELAND_CHANCE) {
                            Block replacement = this.rand.nextBoolean() ? Blocks.MAGMA : Blocks.SAND;
                            primer.setBlockState(
                                    localX,
                                    y,
                                    localZ,
                                    replacement.getDefaultState()
                            );
                        }
                    }
                }
            }
        }

        Chunk chunk = new Chunk(this.world, primer, x, z);
        byte[] abyte = chunk.getBiomeArray();
        for (int i = 0; i < abyte.length; ++i) {
            abyte[i] = (byte) Biome.getIdForBiome(this.biomesForGeneration[i]);
        }
        chunk.generateSkylightMap();
        return chunk;
    }

    private void generateHeightmap(int x, int y, int z) {
        this.depthRegion = this.depthNoise.generateNoiseOctaves(this.depthRegion,
                x, z, 5, 5,
                this.settings.depthNoiseScaleX,
                this.settings.depthNoiseScaleZ,
                this.settings.depthNoiseScaleExponent);

        float f = this.settings.coordinateScale;
        float f1 = this.settings.heightScale;
        this.mainNoiseRegion = this.mainPerlinNoise.generateNoiseOctaves(
                this.mainNoiseRegion, x, y, z, 5, 33, 5,
                f / this.settings.mainNoiseScaleX,
                f1 / this.settings.mainNoiseScaleY,
                f / this.settings.mainNoiseScaleZ);
        this.minLimitRegion = this.minLimitPerlinNoise.generateNoiseOctaves(
                this.minLimitRegion, x, y, z, 5, 33, 5, f, f1, f);
        this.maxLimitRegion = this.maxLimitPerlinNoise.generateNoiseOctaves(
                this.maxLimitRegion, x, y, z, 5, 33, 5, f, f1, f);

        int i = 0, j = 0;
        for (int k = 0; k < 5; ++k) {
            for (int l = 0; l < 5; ++l) {
                float f2 = 0, f3 = 0, f4 = 0;
                Biome biome = this.biomesForGeneration[k + 2 + (l + 2) * 10];
                for (int j1 = -2; j1 <= 2; ++j1) {
                    for (int k1 = -2; k1 <= 2; ++k1) {
                        Biome b = this.biomesForGeneration[k + j1 + 2 + (l + k1 + 2) * 10];
                        float f5 = this.settings.biomeDepthOffSet + b.getBaseHeight() * this.settings.biomeDepthWeight;
                        float f6 = this.settings.biomeScaleOffset + b.getHeightVariation() * this.settings.biomeScaleWeight;
                        if (this.terrainType == WorldType.AMPLIFIED && f5 > 0) {
                            f5 = 1 + f5 * 2;
                            f6 = 1 + f6 * 4;
                        }
                        float f7 = this.biomeWeights[j1 + 2 + (k1 + 2) * 5] / (f5 + 2);
                        if (b.getBaseHeight() > biome.getBaseHeight()) f7 /= 2;
                        f2 += f6 * f7;
                        f3 += f5 * f7;
                        f4 += f7;
                    }
                }
                f2 /= f4; f3 /= f4;
                f2 = f2 * 0.9F + 0.1F;
                f3 = (f3 * 4 - 1) / 8F;
                double d7 = this.depthRegion[j++] / 8000D;
                if (d7 < 0) d7 = -d7 * 0.3;
                d7 = d7 * 3 - 2;
                if (d7 < 0) {
                    d7 /= 2;
                    if (d7 < -1) d7 = -1;
                    d7 /= 1.4;
                    d7 /= 2;
                } else {
                    if (d7 > 1) d7 = 1;
                    d7 /= 8;
                }
                double d8 = f3 + d7 * 0.2;
                d8 = d8 * this.settings.baseSize / 8D;
                double d0 = this.settings.baseSize + d8 * 4;
                for (int l1 = 0; l1 < 33; ++l1) {
                    double d1 = ((double) l1 - d0) * this.settings.stretchY * 128D / 256D / f2;
                    if (d1 < 0) d1 *= 4;
                    double d2 = this.minLimitRegion[i] / this.settings.lowerLimitScale;
                    double d3 = this.maxLimitRegion[i] / this.settings.upperLimitScale;
                    double d4 = (this.mainNoiseRegion[i] / 10D + 1D) / 2D;
                    double d5 = MathHelper.clampedLerp(d2, d3, d4) - d1;
                    if (l1 > 29) {
                        double d6 = (float) (l1 - 29) / 3F;
                        d5 = d5 * (1 - d6) + -10D * d6;
                    }
                    this.heightMap[i++] = d5;
                }
            }
        }
    }

    @Override
    public void populate(int x, int z) {
        BlockFalling.fallInstantly = true;
        int i = x * 16;
        int j = z * 16;
        BlockPos blockpos = new BlockPos(i, 0, j);
        Biome biome = this.world.getBiome(blockpos.add(16, 0, 16));
        this.rand.setSeed(this.world.getSeed());
        long k = this.rand.nextLong() / 2L * 2L + 1L;
        long l = this.rand.nextLong() / 2L * 2L + 1L;
        this.rand.setSeed((long) x * k + (long) z * l ^ this.world.getSeed());
        boolean flag = false;
        ChunkPos chunkpos = new ChunkPos(x, z);
        ForgeEventFactory.onChunkPopulate(true, this, this.world, this.rand, x, z, flag);

        if (this.mapFeaturesEnabled) {
            if (this.settings.useMineShafts)
                this.mineshaftGenerator.generateStructure(this.world, this.rand, chunkpos);
            if (this.settings.useVillages)
                flag = this.villageGenerator.generateStructure(this.world, this.rand, chunkpos);
            if (this.settings.useStrongholds)
                this.strongholdGenerator.generateStructure(this.world, this.rand, chunkpos);
            if (this.settings.useTemples)
                this.scatteredFeatureGenerator.generateStructure(this.world, this.rand, chunkpos);
            if (this.settings.useMonuments)
                this.oceanMonumentGenerator.generateStructure(this.world, this.rand, chunkpos);
            if (this.settings.useMansions)
                this.woodlandMansionGenerator.generateStructure(this.world, this.rand, chunkpos);
        }

        // Lacs d'eau supprimés volontairement (twist 2)

        if (!flag && this.rand.nextInt(this.settings.lavaLakeChance / 10) == 0
                && this.settings.useLavaLakes
                && TerrainGen.populate(this, this.world, this.rand, x, z, flag,
                PopulateChunkEvent.Populate.EventType.LAVA)) {
            int i2 = this.rand.nextInt(16) + 8;
            int l2 = this.rand.nextInt(this.rand.nextInt(248) + 8);
            int k3 = this.rand.nextInt(16) + 8;
            if (l2 < this.world.getSeaLevel() || this.rand.nextInt(this.settings.lavaLakeChance / 8) == 0)
                new WorldGenLakes(Blocks.LAVA).generate(this.world, this.rand, blockpos.add(i2, l2, k3));
        }

        if (this.settings.useDungeons
                && TerrainGen.populate(this, this.world, this.rand, x, z, flag,
                PopulateChunkEvent.Populate.EventType.DUNGEON)) {
            for (int j2 = 0; j2 < this.settings.dungeonChance; ++j2) {
                int i3 = this.rand.nextInt(16) + 8;
                int l3 = this.rand.nextInt(256);
                int l1 = this.rand.nextInt(16) + 8;
                new WorldGenDungeons().generate(this.world, this.rand, blockpos.add(i3, l3, l1));
            }
        }

        biome.decorate(this.world, this.rand, new BlockPos(i, 0, j));


        if (TerrainGen.populate(this, this.world, this.rand, x, z, flag,
                PopulateChunkEvent.Populate.EventType.ANIMALS))
            WorldEntitySpawner.performWorldGenSpawning(this.world, biome, i + 8, j + 8, 16, 16, this.rand);

        blockpos = blockpos.add(8, 0, 8);
        if (TerrainGen.populate(this, this.world, this.rand, x, z, flag,
                PopulateChunkEvent.Populate.EventType.ICE)) {
            for (int k2 = 0; k2 < 16; ++k2) {
                for (int j3 = 0; j3 < 16; ++j3) {
                    BlockPos bp1 = this.world.getPrecipitationHeight(blockpos.add(k2, 0, j3));
                    BlockPos bp2 = bp1.down();
                    if (this.world.canBlockFreezeWater(bp2))
                        this.world.setBlockState(bp2, Blocks.ICE.getDefaultState(), 2);
                    if (this.world.canSnowAt(bp1, true))
                        this.world.setBlockState(bp1, Blocks.SNOW_LAYER.getDefaultState(), 2);
                }
            }
        }

        int startX = x * 16;
        int startZ = z * 16;

        // Twist 3 : réduit le taux d'apparition d'arbres
        for (int bx = startX; bx < startX + 16; bx++) {
            for (int bz = startZ; bz < startZ + 16; bz++) {
                for (int by = 0; by < 128; by++) {
                    BlockPos pos = new BlockPos(bx, by, bz);
                    Block block = this.world.getBlockState(pos).getBlock();
                    if (block == Blocks.LOG || block == Blocks.LOG2
                            || block == Blocks.LEAVES || block == Blocks.LEAVES2) {
                        if (this.rand.nextFloat() < TREE_REMOVE_CHANCE) {
                            this.world.setBlockState(pos, Blocks.AIR.getDefaultState(), 2);
                        }
                    }
                }
            }
        }

        ForgeEventFactory.onChunkPopulate(false, this, this.world, this.rand, x, z, flag);
        BlockFalling.fallInstantly = false;
    }

    @Override
    public boolean generateStructures(Chunk chunk, int x, int z) {
        boolean flag = false;
        if (this.settings.useMonuments && this.mapFeaturesEnabled
                && chunk.getInhabitedTime() < 3600L)
            flag |= this.oceanMonumentGenerator.generateStructure(
                    this.world, this.rand, new ChunkPos(x, z));
        return flag;
    }

    @Override
    public List<Biome.SpawnListEntry> getPossibleCreatures(
            EnumCreatureType type, BlockPos pos) {
        Biome biome = this.world.getBiome(pos);
        if (this.mapFeaturesEnabled) {
            if (type == EnumCreatureType.MONSTER
                    && this.scatteredFeatureGenerator.isSwampHut(pos))
                return this.scatteredFeatureGenerator.getMonsters();
            if (type == EnumCreatureType.MONSTER && this.settings.useMonuments
                    && this.oceanMonumentGenerator.isPositionInStructure(this.world, pos))
                return this.oceanMonumentGenerator.getMonsters();
        }
        return biome.getSpawnableList(type);
    }

    @Override
    public boolean isInsideStructure(World worldIn, String name, BlockPos pos) {
        if (!this.mapFeaturesEnabled) return false;
        if ("Stronghold".equals(name) && this.strongholdGenerator != null)
            return this.strongholdGenerator.isInsideStructure(pos);
        if ("Mansion".equals(name) && this.woodlandMansionGenerator != null)
            return this.woodlandMansionGenerator.isInsideStructure(pos);
        if ("Monument".equals(name) && this.oceanMonumentGenerator != null)
            return this.oceanMonumentGenerator.isInsideStructure(pos);
        if ("Village".equals(name) && this.villageGenerator != null)
            return this.villageGenerator.isInsideStructure(pos);
        if ("Mineshaft".equals(name) && this.mineshaftGenerator != null)
            return this.mineshaftGenerator.isInsideStructure(pos);
        return "Temple".equals(name) && this.scatteredFeatureGenerator != null
                && this.scatteredFeatureGenerator.isInsideStructure(pos);
    }

    @Nullable
    @Override
    public BlockPos getNearestStructurePos(World worldIn, String name,
                                           BlockPos pos, boolean findUnexplored) {
        if (!this.mapFeaturesEnabled) return null;
        if ("Stronghold".equals(name) && this.strongholdGenerator != null)
            return this.strongholdGenerator.getNearestStructurePos(worldIn, pos, findUnexplored);
        if ("Mansion".equals(name) && this.woodlandMansionGenerator != null)
            return this.woodlandMansionGenerator.getNearestStructurePos(worldIn, pos, findUnexplored);
        if ("Monument".equals(name) && this.oceanMonumentGenerator != null)
            return this.oceanMonumentGenerator.getNearestStructurePos(worldIn, pos, findUnexplored);
        if ("Village".equals(name) && this.villageGenerator != null)
            return this.villageGenerator.getNearestStructurePos(worldIn, pos, findUnexplored);
        if ("Mineshaft".equals(name) && this.mineshaftGenerator != null)
            return this.mineshaftGenerator.getNearestStructurePos(worldIn, pos, findUnexplored);
        return "Temple".equals(name) && this.scatteredFeatureGenerator != null
                ? this.scatteredFeatureGenerator.getNearestStructurePos(worldIn, pos, findUnexplored)
                : null;
    }

    @Override
    public void recreateStructures(Chunk chunk, int x, int z) {
        if (this.mapFeaturesEnabled) {
            if (this.settings.useMineShafts)
                this.mineshaftGenerator.generate(this.world, x, z, null);
            if (this.settings.useVillages)
                this.villageGenerator.generate(this.world, x, z, null);
            if (this.settings.useStrongholds)
                this.strongholdGenerator.generate(this.world, x, z, null);
            if (this.settings.useTemples)
                this.scatteredFeatureGenerator.generate(this.world, x, z, null);
            if (this.settings.useMonuments)
                this.oceanMonumentGenerator.generate(this.world, x, z, null);
            if (this.settings.useMansions)
                this.woodlandMansionGenerator.generate(this.world, x, z, null);
        }
    }
}