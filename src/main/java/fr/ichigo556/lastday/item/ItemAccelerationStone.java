package fr.ichigo556.lastday.item;

import fr.ichigo556.lastday.CreativeTabLastDay;
import fr.ichigo556.lastday.LastDay;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class ItemAccelerationStone extends Item {
    public ItemAccelerationStone() {
        //Comment va se créer notre item ?
        setRegistryName(LastDay.MODID, "acceleration_stone");
        setUnlocalizedName("acceleration_stone");
        setMaxStackSize(64);
        setCreativeTab(CreativeTabLastDay.LASTDAY);
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        super.addInformation(stack, worldIn, tooltip, flagIn);
        tooltip.add(TextFormatting.RED+"When the night was skipped...");
        tooltip.add(TextFormatting.ITALIC + "One dawn arrived far too early.");
        tooltip.add(TextFormatting.ITALIC + "Fascinated by this anomaly, the researchers forged a stone capable of preserving acceleration itself.");
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.UNCOMMON;
    }

}
