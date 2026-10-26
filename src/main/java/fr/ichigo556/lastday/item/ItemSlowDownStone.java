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
        tooltip.add(TextFormatting.BLUE + "Quand on sait faire preuve de patience...");
        tooltip.add(TextFormatting.ITALIC + "Contrairement aux jours qui s'écoulaient à toute vitesse, une plante en croissance savourait chaque seconde.");
        tooltip.add(TextFormatting.ITALIC + "Les chercheurs transformèrent cette découverte en pierre.");
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.UNCOMMON;
    }

}
