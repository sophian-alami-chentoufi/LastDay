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

public class ItemTimeReseter extends Item {
    public ItemTimeReseter() {
        //Comment va se créer notre item ?
        setRegistryName(LastDay.MODID, "time_reseter");
        setUnlocalizedName("time_reseter");
        setMaxStackSize(1);
        setCreativeTab(CreativeTabLastDay.LASTDAY);
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        super.addInformation(stack, worldIn, tooltip, flagIn);
        tooltip.add(TextFormatting.GOLD + "Le monde pourra renaître...");
        tooltip.add(TextFormatting.GOLD + "Mais... pour combien de fois ?");
        tooltip.add(TextFormatting.ITALIC + "Faites un clic droit sur le Compresseur Temporelle pour revenir un jour en arrière.");
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.RARE;
    }
}
