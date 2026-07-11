package fr.ichigo556.lastday.blocks;

import fr.ichigo556.lastday.CreativeTabLastDay;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class BlockLocalisator extends Block {

    public BlockLocalisator() {
        super(Material.ROCK);

        setRegistryName("localisator");
        setUnlocalizedName("localisator");
        setCreativeTab(CreativeTabLastDay.LASTDAY);

        setHardness(-1F); // comme la bedrock
        setResistance(6000000F);
    }
}