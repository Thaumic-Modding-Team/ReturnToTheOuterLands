package mod.emt.outerlands.dimension.gen.labyrinth;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskPart.ObeliskPart;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskPart;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskType.ObeliskType;
import thecodex6824.thaumicaugmentation.api.block.property.IObeliskType;

public final class GenObelisk {
    public static void generate(World world, BlockPos pos) {
        generate(world, pos, ObeliskType.ELDRITCH);
    }

    public static void generate(World world, BlockPos pos, ObeliskType type) {
        if (world.isRemote) {
            return;
        }

        IBlockState obelisk = TABlocks.OBELISK.getDefaultState().withProperty(IObeliskType.OBELISK_TYPE, type);
        IBlockState cap = obelisk.withProperty(IObeliskPart.OBELISK_PART, ObeliskPart.CAP);
        IBlockState inner = obelisk.withProperty(IObeliskPart.OBELISK_PART, ObeliskPart.INNER);
        IBlockState middle = obelisk.withProperty(IObeliskPart.OBELISK_PART, ObeliskPart.MIDDLE);

        // Obelisk
        world.setBlockState(pos, cap, 2);
        world.setBlockState(pos.up(), inner, 2);
        world.setBlockState(pos.up(2), middle, 2);
        world.setBlockState(pos.up(3), inner, 2);
        world.setBlockState(pos.up(4), cap, 2);
    }
}
