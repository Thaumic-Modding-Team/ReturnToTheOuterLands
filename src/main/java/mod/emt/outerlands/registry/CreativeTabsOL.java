package mod.emt.outerlands.registry;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;
import thecodex6824.thaumicaugmentation.api.TABlocks;

public class CreativeTabsOL extends CreativeTabs {
    public CreativeTabsOL(int length, String name) {
        super(length, name);
    }

    @SuppressWarnings("ConstantConditions")
    @SideOnly(Side.CLIENT)
    @Override
    public @NotNull ItemStack createIcon() {
        return new ItemStack(TABlocks.STRANGE_CRYSTAL);
    }
}
