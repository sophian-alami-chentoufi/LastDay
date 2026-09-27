package fr.ichigo556.lastday.item;

import fr.ichigo556.lastday.CreativeTabLastDay;
import fr.ichigo556.lastday.LastDay;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class ItemTimeController extends Item {

    private static final int MIN_TICK_SPEED = 0;
    private static final int MAX_TICK_SPEED = 30;
    private static final int DEFAULT_TICK_SPEED = 3;
    private static final int STEP = 3;

    public ItemTimeController() {
        setRegistryName(LastDay.MODID, "time_controller");
        setUnlocalizedName("time_controller");
        setMaxStackSize(1);
        setCreativeTab(CreativeTabLastDay.LASTDAY);
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        super.addInformation(stack, worldIn, tooltip, flagIn);
        tooltip.add(TextFormatting.GOLD + "A fragment of the entity that once ruled over time itself.");
        tooltip.add(TextFormatting.ITALIC + "Stand still: freeze time.");
        tooltip.add(TextFormatting.ITALIC + "Walk or run: accelerate time.");
        tooltip.add(TextFormatting.ITALIC + "Sneak: slow down time.");
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.EPIC;
    }
}