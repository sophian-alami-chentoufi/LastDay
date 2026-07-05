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

public class ItemStopStone extends Item {
    public ItemStopStone() {
        //Comment va se créer notre item ?
        setRegistryName(LastDay.MODID, "stop_stone");
        setUnlocalizedName("stop_stone");
        setMaxStackSize(64);
        setCreativeTab(CreativeTabLastDay.LASTDAY);
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        super.addInformation(stack, worldIn, tooltip, flagIn);
        tooltip.add(TextFormatting.WHITE+"When you die...");
        tooltip.add(TextFormatting.ITALIC + "Every clock stops for the dead.");
        tooltip.add(TextFormatting.ITALIC + "Obsessed with this phenomenon, the researchers preserved that frozen instant forever.");
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.UNCOMMON;
    }

}