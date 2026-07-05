package fr.ichigo556.lastday;

import fr.ichigo556.lastday.init.ModItem;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

public class CreativeTabLastDay extends CreativeTabs {
    public static final CreativeTabs LASTDAY = new CreativeTabLastDay();

    public CreativeTabLastDay() {
        super("lastday"); // identifiant interne
    }

    @Override
    public ItemStack getTabIconItem() {
        return new ItemStack(ModItem.OBSERVATORY_TRIGGERER); // icône de l’onglet
    }
}
