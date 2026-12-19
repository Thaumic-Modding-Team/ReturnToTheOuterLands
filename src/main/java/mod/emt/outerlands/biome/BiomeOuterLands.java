package mod.emt.outerlands.biome;

import com.invadermonky.thaumicapi.api.biome.ITaintedBiome;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkPrimer;
import org.jetbrains.annotations.NotNull;
import thaumcraft.common.entities.monster.EntityInhabitedZombie;
import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.ITAStoneType;
import thecodex6824.thaumicaugmentation.common.entity.EntityTAEldritchGuardian;

import java.util.Random;

public class BiomeOuterLands extends Biome implements ITaintedBiome {
    public static BiomeProperties properties = new BiomeProperties("The Outer Lands");

    static {
        properties.setTemperature(0.25F);
        properties.setRainDisabled();
        properties.setBaseHeight(0.0F);
        properties.setHeightVariation(0.0F);
        properties.setWaterColor(0xAA00AA);
    }

    public BiomeOuterLands() {
        super(properties);
        this.topBlock = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, ITAStoneType.StoneType.STONE_VOID);
        this.fillerBlock = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, ITAStoneType.StoneType.STONE_VOID);
        this.flowers.clear();
        this.spawnableCaveCreatureList.clear();
        this.spawnableCreatureList.clear();
        this.spawnableMonsterList.clear();
        this.spawnableWaterCreatureList.clear();
        this.spawnableMonsterList.add(new SpawnListEntry(EntityInhabitedZombie.class, 1, 1, 1));
        this.spawnableMonsterList.add(new SpawnListEntry(EntityTAEldritchGuardian.class, 1, 1, 1));
    }

    @Override
    public void decorate(@NotNull World world, @NotNull Random rand, @NotNull BlockPos pos) {
    }

    @Override
    public boolean canRain() {
        return false;
    }

    @Override
    public int getSkyColorByTemp(float currentTemperature) {
        return 0;
    }

    @Override
    public void genTerrainBlocks(@NotNull World world, @NotNull Random rand, @NotNull ChunkPrimer chunkPrimer, int x, int z, double noiseVal) {
    }

    @Override
    public float getBaseFluxConcentration() {
        return 0.25F;
    }
}