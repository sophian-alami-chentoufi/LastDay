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
        tooltip.add(TextFormatting.WHITE + "Lorsque vous mourez...");
        tooltip.add(TextFormatting.ITALIC + "Pour les morts, toutes les horloges s'arrêtent.");
        tooltip.add(TextFormatting.ITALIC + "Obsédés par ce phénomène, les chercheurs préservèrent à jamais cet instant figé.");
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.UNCOMMON;
    }

}