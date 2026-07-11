package fr.ichigo556.lastday.blocks;

import fr.ichigo556.lastday.CreativeTabLastDay;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class BlockTimeChanger extends Block {

    public BlockTimeChanger() {
        super(Material.ROCK);

        setRegistryName("time_changer");
        setUnlocalizedName("time_changer");
        setCreativeTab(CreativeTabLastDay.LASTDAY);

        setHardness(-1F); // comme la bedrock
        setResistance(6000000F);
    }
}