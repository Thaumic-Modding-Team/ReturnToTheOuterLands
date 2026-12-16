package mod.emt.outerlands.items;

import com.invadermonky.thaumicapi.utils.helpers.ResearchHelper;
import mod.emt.outerlands.OuterLands;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.capabilities.IPlayerKnowledge;
import thaumcraft.api.research.ResearchCategory;
import thaumcraft.common.lib.SoundsTC;

import java.util.List;
import java.util.Objects;

public class ItemKnowledgeFragment extends Item {
    public ItemKnowledgeFragment(String name) {
        this.setRegistryName(OuterLands.MOD_ID, name);
        this.setTranslationKey(Objects.requireNonNull(this.getRegistryName()).toString());
        this.setCreativeTab(OuterLands.tabOL);
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull EnumRarity getRarity(@NotNull ItemStack stack) {
        return EnumRarity.UNCOMMON;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(@NotNull ItemStack stack, World worldIn, List<String> tooltip, @NotNull ITooltipFlag flag) {
        tooltip.add(new TextComponentTranslation("item.curio.text").getFormattedText());
    }

    @Override
    public @NotNull ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, @NotNull EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);

        if (!world.isRemote) {
            ResearchCategory[] categories = ResearchHelper.getResearchCategories();

            if (categories.length == 0) {
                return new ActionResult<>(EnumActionResult.FAIL, stack);
            }

            ThaumcraftApi.internalMethods.addKnowledge(player, IPlayerKnowledge.EnumKnowledgeType.OBSERVATION, categories[player.getRNG().nextInt(categories.length)], MathHelper.getInt(player.getRNG(), 8, 16));
            ThaumcraftApi.internalMethods.addKnowledge(player, IPlayerKnowledge.EnumKnowledgeType.THEORY, categories[player.getRNG().nextInt(categories.length)], MathHelper.getInt(player.getRNG(), 8, 16));
            world.playSound(null, player.posX, player.posY, player.posZ, SoundsTC.learn, SoundCategory.NEUTRAL, 0.5F, 0.4F / (player.getRNG().nextFloat() * 0.4F + 0.8F));

            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
            }

            TextComponentTranslation message = new TextComponentTranslation("tc.knowledge.gained");
            message.getStyle().setColor(TextFormatting.DARK_PURPLE);
            player.sendMessage(message);
            player.addStat(Objects.requireNonNull(StatList.getObjectUseStats(this)));
        }

        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}