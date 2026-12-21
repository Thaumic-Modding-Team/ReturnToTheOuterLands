package mod.emt.outerlands.utils.world;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.util.Constants;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class WorldSavedDataOL extends WorldSavedData {
    public static final String ID = "OuterLands-SaveData";
    private final Map<String, Set<BlockPos>> structurePositions = new HashMap<>();

    public static final String ELDRITCH_ALTAR = "eldritch_altar";
    public static final String ELDRITCH_PORTAL = "eldritch_portal";

    public WorldSavedDataOL(String name) {
        super(name);
    }

    public WorldSavedDataOL() {
        this(ID);
    }

    public Set<BlockPos> getStructurePositions(String structure) {
        return Collections.unmodifiableSet(this.structurePositions.getOrDefault(structure, Collections.emptySet()));
    }

    public void setStructurePosition(String structure, BlockPos pos) {
        if (this.structurePositions.computeIfAbsent(structure, key -> new HashSet<>()).add(pos.toImmutable())) {
            this.markDirty();
        }
    }

    public void removeStructurePosition(String structure, BlockPos pos) {
        Set<BlockPos> positions = this.structurePositions.get(structure);

        if (positions != null && positions.remove(pos)) {
            if (positions.isEmpty()) {
                this.structurePositions.remove(structure);
            }

            this.markDirty();
        }
    }

    @Override
    public void readFromNBT(@NotNull NBTTagCompound nbt) {
        this.structurePositions.clear();
        NBTTagCompound structureTag = nbt.getCompoundTag("structureData");

        for (String key : structureTag.getKeySet()) {
            Set<BlockPos> positions = new HashSet<>();
            NBTTagList list = structureTag.getTagList(key, Constants.NBT.TAG_LONG);

            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagLong tagLong = (NBTTagLong) list.get(i);
                positions.add(BlockPos.fromLong(tagLong.getLong()));
            }

            this.structurePositions.put(key, positions);
        }
    }

    @Override
    public @NotNull NBTTagCompound writeToNBT(@NotNull NBTTagCompound compound) {
        NBTTagCompound structureData = new NBTTagCompound();

        this.structurePositions.forEach((name, positions) -> {
            NBTTagList posList = new NBTTagList();

            for (BlockPos pos : positions) {
                posList.appendTag(new NBTTagLong(pos.toLong()));
            }

            structureData.setTag(name, posList);
        });

        compound.setTag("structureData", structureData);
        return compound;
    }
}
