package mod.emt.outerlands.utils.misc;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import thaumcraft.api.capabilities.ThaumcraftCapabilities;
import thaumcraft.api.research.ScanBlock;

import javax.annotation.Nullable;

public class ScanBlockMessage extends ScanBlock {
    private final String researchRequired;
    private final String message;
    private final TextFormatting color;
    private final Integer dimensionRequired;

    public ScanBlockMessage(String research, Block block, String researchRequired, String message, TextFormatting color) {
        this(research, block, researchRequired, message, color, null);
    }

    public ScanBlockMessage(String research, Block block, String researchRequired, String message, TextFormatting color, @Nullable Integer dimensionRequired) {
        super(research, block);
        this.researchRequired = researchRequired;
        this.message = message;
        this.color = color;
        this.dimensionRequired = dimensionRequired;
    }

    @Override
    public boolean checkThing(EntityPlayer player, Object object) {
        return player != null && (this.dimensionRequired == null || player.dimension == this.dimensionRequired) && (this.researchRequired == null || ThaumcraftCapabilities.getKnowledge(player).isResearchKnown(this.researchRequired)) && super.checkThing(player, object);
    }

    @Override
    public void onSuccess(EntityPlayer player, Object object) {
        player.sendMessage(new TextComponentString(this.color + new TextComponentTranslation(this.message).getFormattedText()));
    }
}