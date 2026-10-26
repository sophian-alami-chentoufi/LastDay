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

public class ItemTimeSkipper extends Item {
    public ItemTimeSkipper() {
        //Comment va se créer notre item ?
        setRegistryName(LastDay.MODID, "time_skipper");
        setUnlocalizedName("time_skipper");
        setMaxStackSize(1);
        setCreativeTab(CreativeTabLastDay.LASTDAY);
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        super.addInformation(stack, worldIn, tooltip, flagIn);
        tooltip.add(TextFormatting.GOLD + "Un étrange sablier né de manipulations temporelles...");
        tooltip.add(TextFormatting.ITALIC + "Faites un clic droit dans la dimension Last Day pour avancer jusqu'à la dernière minute de son existence.");
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.RARE;
    }
}
