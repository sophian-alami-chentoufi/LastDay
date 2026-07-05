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

public class ItemSlowDownStone extends Item {
    public ItemSlowDownStone() {
        //Comment va se créer notre item ?
        setRegistryName(LastDay.MODID, "slow_down_stone");
        setUnlocalizedName("slow_down_stone");
        setMaxStackSize(64);
        setCreativeTab(CreativeTabLastDay.LASTDAY);
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        super.addInformation(stack, worldIn, tooltip, flagIn);
        tooltip.add(TextFormatting.BLUE+"When you are patient...");
        tooltip.add(TextFormatting.ITALIC + "Unlike the rushing of days, a growing plant embraced every single second.");
        tooltip.add(TextFormatting.ITALIC + "The researchers turned this discovery into stone.");
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.UNCOMMON;
    }

}
