package fr.ichigo556.lastday.item;

import fr.ichigo556.lastday.CreativeTabLastDay;
import fr.ichigo556.lastday.LastDay;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemObservatoryTriggerer extends Item {
    public ItemObservatoryTriggerer() {
        //Comment va se créer notre item ?
        setRegistryName(LastDay.MODID, "observatory_triggerer");
        setUnlocalizedName("observatory_triggerer");
        setMaxStackSize(1);
        setCreativeTab(CreativeTabLastDay.LASTDAY);
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        super.addInformation(stack, worldIn, tooltip, flagIn);
        tooltip.add(TextFormatting.GOLD + "Le seul objet capable de localiser l'ancien observatoire...");
        tooltip.add(TextFormatting.ITALIC + "Faites un clic droit pour obtenir les coordonnées exactes de l'ancien observatoire.");
    }

    /*
    //Effet visuel d'enchantement
    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack stack) {
        return true; // effet d'enchantement
    }
     */

    //Catégorie EPIC de minecraft
    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.RARE;
    }

}