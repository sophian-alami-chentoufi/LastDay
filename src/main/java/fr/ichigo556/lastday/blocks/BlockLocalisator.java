package fr.ichigo556.lastday.blocks;

import fr.ichigo556.lastday.CreativeTabLastDay;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;

public class BlockLocalisator extends Block {

    public static final PropertyBool ACTIVATED = PropertyBool.create("activated");

    public BlockLocalisator() {
        super(Material.ROCK);

        setRegistryName("localisator");
        setUnlocalizedName("localisator");
        setCreativeTab(CreativeTabLastDay.LASTDAY);

        setDefaultState(this.blockState.getBaseState().withProperty(ACTIVATED, false));

        setHardness(-1F); // comme la bedrock
        setResistance(6000000F);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, ACTIVATED);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(ACTIVATED, meta == 1);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(ACTIVATED) ? 1 : 0;
    }
}