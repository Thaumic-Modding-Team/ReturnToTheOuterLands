package mod.emt.outerlands.items;

import mod.emt.outerlands.items.base.ItemBase;
import mod.emt.outerlands.utils.world.EldritchLocatorSearchManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;

public class ItemSinisterLodestone extends ItemBase {
    public ItemSinisterLodestone(String name) {
        super(name);
        this.setMaxStackSize(1);
        this.setRarity(EnumRarity.EPIC);
    }

    @Override
    public void onUpdate(@NotNull ItemStack stack, @NotNull World world, @NotNull Entity entity, int itemSlot, boolean isSelected) {
        super.onUpdate(stack, world, entity, itemSlot, isSelected);

        if (!world.isRemote && entity instanceof EntityPlayerMP) {
            EldritchLocatorSearchManager.updatePlayerLocation((EntityPlayerMP) entity);
        }
    }
}