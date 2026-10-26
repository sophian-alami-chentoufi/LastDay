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
        tooltip.add(TextFormatting.RED + "Quand la nuit est skip...");
        tooltip.add(TextFormatting.ITALIC + "Une aube arriva bien trop tôt.");
        tooltip.add(TextFormatting.ITALIC + "Fascinés par cette anomalie, les chercheurs forgèrent une pierre capable de préserver l'accélération elle-même.");
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.UNCOMMON;
    }

}
