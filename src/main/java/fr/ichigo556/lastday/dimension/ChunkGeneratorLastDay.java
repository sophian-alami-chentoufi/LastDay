package fr.ichigo556.lastday.dimension;

import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.IChunkGenerator;

public class ChunkGeneratorLastDay implements IChunkGenerator {

    private final World world;

    public ChunkGeneratorLastDay(World world) {
        this.world = world;
    }

    @Override
    public Chunk generateChunk(int x, int z) {
        Chunk chunk = new Chunk(this.world, x, z);
        // Sans ça, le chunk reste non éclairé et les blocs sont noirs
        chunk.generateSkylightMap();
        return chunk;
    }

    @Override
    public void populate(int x, int z) {}

    @Override
    public boolean generateStructures(Chunk chunkIn, int x, int z) { return false; }

    @Override
    public java.util.List<net.minecraft.world.biome.Biome.SpawnListEntry> getPossibleCreatures(
            net.minecraft.entity.EnumCreatureType creatureType,
            net.minecraft.util.math.BlockPos pos) {
        return java.util.Collections.emptyList();
    }

    @Override
    public net.minecraft.util.math.BlockPos getNearestStructurePos(
            World worldIn, String structureName,
            net.minecraft.util.math.BlockPos position, boolean findUnexplored) {
        return null;
    }

    @Override
    public void recreateStructures(Chunk chunkIn, int x, int z) {}

    @Override
    public boolean isInsideStructure(World worldIn, String structureName,
                                     net.minecraft.util.math.BlockPos pos) {
        return false;
    }

}