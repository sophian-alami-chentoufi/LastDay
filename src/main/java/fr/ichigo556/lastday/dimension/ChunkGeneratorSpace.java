package fr.ichigo556.lastday.dimension;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Biomes;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.IChunkGenerator;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ChunkGeneratorSpace implements IChunkGenerator {

    // Arrivée : centre de la cage, debout sur le sol invisible
    public static final double SPAWN_X = 8.5D;
    public static final double SPAWN_Y = 101.0D;
    public static final double SPAWN_Z = 8.5D;

    // Coque de la cage : intérieur de 3 x 3 x 3 blocs
    private static final int WALL_MIN = 6;
    private static final int WALL_MAX = 10;
    private static final int FLOOR_Y = 100;
    private static final int CEILING_Y = 104;

    private final World world;

    public ChunkGeneratorSpace(World world) {
        this.world = world;
    }

    @Override
    public Chunk generateChunk(int x, int z) {

        ChunkPrimer primer = new ChunkPrimer();

        if (x == 0 && z == 0) {
            IBlockState barrier = Blocks.BARRIER.getDefaultState();
            for (int bx = WALL_MIN; bx <= WALL_MAX; bx++) {
                for (int bz = WALL_MIN; bz <= WALL_MAX; bz++) {
                    for (int by = FLOOR_Y; by <= CEILING_Y; by++) {
                        boolean shell = bx == WALL_MIN || bx == WALL_MAX
                                || bz == WALL_MIN || bz == WALL_MAX
                                || by == FLOOR_Y || by == CEILING_Y;
                        if (shell) {
                            primer.setBlockState(bx, by, bz, barrier);
                        }
                    }
                }
            }
        }

        Chunk chunk = new Chunk(world, primer, x, z);
        Arrays.fill(chunk.getBiomeArray(), (byte) Biome.getIdForBiome(Biomes.VOID));
        chunk.generateSkylightMap();
        return chunk;
    }

    @Override
    public void populate(int x, int z) {}

    @Override
    public boolean generateStructures(Chunk chunkIn, int x, int z) {
        return false;
    }

    @Override
    public List<Biome.SpawnListEntry> getPossibleCreatures(EnumCreatureType type, BlockPos pos) {
        return Collections.emptyList();
    }

    @Nullable
    @Override
    public BlockPos getNearestStructurePos(World worldIn, String name, BlockPos pos, boolean findUnexplored) {
        return null;
    }

    @Override
    public void recreateStructures(Chunk chunkIn, int x, int z) {}

    @Override
    public boolean isInsideStructure(World worldIn, String name, BlockPos pos) {
        return false;
    }
}