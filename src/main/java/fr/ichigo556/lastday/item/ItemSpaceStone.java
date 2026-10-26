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

public class ItemSpaceStone extends Item {
    public ItemSpaceStone() {
        //Comment va se créer notre item ?
        setRegistryName(LastDay.MODID, "space_stone");
        setUnlocalizedName("space_stone");
        setMaxStackSize(64);
        setCreativeTab(CreativeTabLastDay.LASTDAY);
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        super.addInformation(stack, worldIn, tooltip, flagIn);
        tooltip.add(TextFormatting.DARK_PURPLE + "Lorsque vous changez de dimension...");
        tooltip.add(TextFormatting.ITALIC + "Les chercheurs découvrirent que le passage d'un monde à l'autre laissait de subtiles cicatrices dans le cours même du temps.");
        tooltip.add(TextFormatting.ITALIC + "Cette pierre fut forgée à partir de l'une d'elles.");
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.UNCOMMON;
    }

}