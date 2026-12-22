package mod.emt.outerlands.items.base;

import mod.emt.outerlands.OuterLands;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.IRarity;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class ItemBase extends Item {
    private IRarity rarity;

    public ItemBase(String unlocName, EnumRarity rarity) {
        this.setRegistryName(OuterLands.MOD_ID, unlocName);
        this.setTranslationKey(Objects.requireNonNull(this.getRegistryName()).toString());
        this.setCreativeTab(OuterLands.tabOL);
        this.rarity = rarity;
    }

    public void setRarity(@NotNull IRarity rarity) {
        this.rarity = rarity;
    }

    @Override
    public @NotNull IRarity getForgeRarity(@NotNull ItemStack stack) {
        return this.rarity;
    }
}