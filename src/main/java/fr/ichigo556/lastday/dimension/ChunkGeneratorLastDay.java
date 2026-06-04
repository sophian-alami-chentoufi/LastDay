package fr.ichigo556.lastday.dimension;

import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome.SpawnListEntry;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkGeneratorOverworld;
import net.minecraft.world.gen.IChunkGenerator;

import java.util.List;

public class ChunkGeneratorLastDay implements IChunkGenerator {

    private final ChunkGeneratorOverworld overworldGenerator;

    public ChunkGeneratorLastDay(World world) {
        this.overworldGenerator =
                new ChunkGeneratorOverworld(
                        world,
                        world.getSeed(),
                        true,
                        ""
                );
    }

    @Override
    public Chunk generateChunk(int x, int z) {
        return overworldGenerator.generateChunk(x, z);
    }

    @Override
    public void populate(int x, int z) {
        overworldGenerator.populate(x, z);
    }

    @Override
    public boolean generateStructures(Chunk chunkIn, int x, int z) {
        return overworldGenerator.generateStructures(chunkIn, x, z);
    }

    @Override
    public List<SpawnListEntry> getPossibleCreatures(
            EnumCreatureType creatureType,
            BlockPos pos) {

        return overworldGenerator.getPossibleCreatures(
                creatureType,
                pos
        );
    }

    @Override
    public BlockPos getNearestStructurePos(
            World worldIn,
            String structureName,
            BlockPos position,
            boolean findUnexplored) {

        return overworldGenerator.getNearestStructurePos(
                worldIn,
                structureName,
                position,
                findUnexplored
        );
    }

    @Override
    public void recreateStructures(Chunk chunkIn, int x, int z) {
        overworldGenerator.recreateStructures(chunkIn, x, z);
    }

    @Override
    public boolean isInsideStructure(
            World worldIn,
            String structureName,
            BlockPos pos) {

        return overworldGenerator.isInsideStructure(
                worldIn,
                structureName,
                pos
        );
    }
}