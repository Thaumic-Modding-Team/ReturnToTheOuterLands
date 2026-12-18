package mod.emt.outerlands.dimension.gen.labyrinth;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.util.Constants;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public class MazeSavedData extends WorldSavedData {
    private static final String DATA_NAME = "outerlands_labyrinth";
    private final Map<CellLoc, Short> labyrinth = new HashMap<>();
    private final Map<CellLoc, ResourceLocation> bossEncounters = new HashMap<>();
    private final Map<CellLoc, ResourceLocation> bossAssignments = new HashMap<>();
    private int bossCount = 0;

    public MazeSavedData() {
        super(DATA_NAME);
    }

    public MazeSavedData(String name) {
        super(name);
    }

    public static MazeSavedData get(World world) {
        if (world.isRemote || world.getMinecraftServer() == null) {
            throw new IllegalStateException("Labyrinth data requires a server world");
        }

        WorldServer overworld = world.getMinecraftServer().getWorld(0);
        MapStorage storage = overworld.getMapStorage();

        if (storage == null) {
            throw new IllegalStateException("Overworld map storage is unavailable");
        }

        MazeSavedData data = (MazeSavedData) storage.getOrLoadData(MazeSavedData.class, DATA_NAME);

        if (data == null) {
            data = new MazeSavedData();
            storage.setData(DATA_NAME, data);
            data.markDirty();
        }

        return data;
    }

    Map<CellLoc, Short> getLabyrinth() {
        return labyrinth;
    }

    // Boss Assignment Data
    @Nullable
    public ResourceLocation getBossAssignment(CellLoc loc) {
        return bossAssignments.get(loc);
    }

    public void registerBossAssignments(Map<CellLoc, ResourceLocation> assignments) {
        bossAssignments.putAll(assignments);
        markDirty();
    }

    // Boss Encounter Data
    public int getBossCount() {
        return bossCount;
    }

    public boolean hasBossEncounter(CellLoc loc) {
        return bossEncounters.containsKey(loc);
    }

    @Nullable
    public ResourceLocation getBossEncounter(CellLoc loc) {
        return bossEncounters.get(loc);
    }

    public void registerBossEncounter(CellLoc loc, ResourceLocation id, int count) {
        bossCount = count;
        bossEncounters.put(loc, id);
        bossAssignments.put(loc, id);
        markDirty();
    }

    public void clearBossEncounters() {
        bossCount = 0;
        bossEncounters.clear();
        bossAssignments.clear();
        markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        // Load Labyrinth Cells
        labyrinth.clear();
        NBTTagList tagList = nbt.getTagList("cells", Constants.NBT.TAG_COMPOUND);

        for (int i = 0; i < tagList.tagCount(); ++i) {
            NBTTagCompound tag = tagList.getCompoundTagAt(i);
            int x = tag.getInteger("x");
            int z = tag.getInteger("z");
            short cell = tag.getShort("cell");

            if (cell > 0) {
                labyrinth.put(new CellLoc(x, z), cell);
            }
        }

        // Load Boss Encounters
        bossCount = nbt.getInteger("bossCount");
        readBossData(nbt, "bossEncounters", bossEncounters);

        // Load Boss Assignments
        readBossData(nbt, "bossAssignments", bossAssignments);
        bossAssignments.putAll(bossEncounters);
    }

    @Override
    public @NotNull NBTTagCompound writeToNBT(@NotNull NBTTagCompound nbt) {
        // Save Labyrinth Cells
        NBTTagList tagList = new NBTTagList();

        for (Map.Entry<CellLoc, Short> entry : labyrinth.entrySet()) {
            short cell = entry.getValue();

            if (cell <= 0) {
                continue;
            }

            CellLoc loc = entry.getKey();
            NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("x", loc.x);
            tag.setInteger("z", loc.z);
            tag.setShort("cell", cell);
            tagList.appendTag(tag);
        }

        nbt.setTag("cells", tagList);

        // Save Boss Encounters
        nbt.setInteger("bossCount", bossCount);
        writeBossData(nbt, "bossEncounters", bossEncounters);

        // Save Boss Assignments
        writeBossData(nbt, "bossAssignments", bossAssignments);
        return nbt;
    }

    private static void readBossData(NBTTagCompound nbt, String key, Map<CellLoc, ResourceLocation> bosses) {
        bosses.clear();
        NBTTagList list = nbt.getTagList(key, Constants.NBT.TAG_COMPOUND);

        for (int i = 0; i < list.tagCount(); ++i) {
            NBTTagCompound entry = list.getCompoundTagAt(i);

            if (!entry.hasKey("type", Constants.NBT.TAG_STRING)) {
                continue;
            }

            String type = entry.getString("type");

            if (type.isEmpty()) {
                continue;
            }

            CellLoc loc = new CellLoc(entry.getInteger("x"), entry.getInteger("z"));
            bosses.put(loc, new ResourceLocation(type));
        }
    }

    private static void writeBossData(NBTTagCompound nbt, String key, Map<CellLoc, ResourceLocation> bosses) {
        NBTTagList list = new NBTTagList();
        for (Map.Entry<CellLoc, ResourceLocation> entry : bosses.entrySet()) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("x", entry.getKey().x);
            tag.setInteger("z", entry.getKey().z);
            tag.setString("type", entry.getValue().toString());
            list.appendTag(tag);
        }

        nbt.setTag(key, list);
    }
}