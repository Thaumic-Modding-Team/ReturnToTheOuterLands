package mod.emt.outerlands.items;

import mod.emt.outerlands.dimension.TeleporterOuterLandsTest;
import mod.emt.outerlands.items.base.ItemBase;
import mod.emt.outerlands.registry.ModDimensionsOL;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;

// TODO: Remove when the way to get to the dimension becomes finalized
public class ItemDimensionTester extends ItemBase {

    public ItemDimensionTester() {
        super("dimension_tester");
        setMaxStackSize(1);
    }

    @Override
    public @NotNull ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, @NotNull EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);

        if (!world.isRemote && player instanceof EntityPlayerMP) {
            int targetDimension = player.isSneaking() ? 0 : ModDimensionsOL.OUTER_LANDS_ID;

            if (player.dimension != targetDimension) {
                player.changeDimension(targetDimension, new TeleporterOuterLandsTest());
            }
        }

        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
