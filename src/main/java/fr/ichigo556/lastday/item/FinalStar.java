package fr.ichigo556.lastday.item;

import fr.ichigo556.lastday.LastDayText;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

public final class FinalStar {

    private static final String TAG = "lastday_final_star";

    private FinalStar() {}

    public static ItemStack create() {
        ItemStack stack = new ItemStack(Items.NETHER_STAR);
        stack.setTagInfo(TAG, new NBTTagByte((byte) 1));
        stack.setStackDisplayName(LastDayText.finalStarName());

        NBTTagList lore = new NBTTagList();
        for (String line : LastDayText.finalStarLore()) {
            lore.appendTag(new NBTTagString(line));
        }
        stack.getOrCreateSubCompound("display").setTag("Lore", lore);
        return stack;
    }

    public static boolean is(ItemStack stack) {
        return stack.getItem() == Items.NETHER_STAR
                && stack.hasTagCompound()
                && stack.getTagCompound().hasKey(TAG);
    }
}