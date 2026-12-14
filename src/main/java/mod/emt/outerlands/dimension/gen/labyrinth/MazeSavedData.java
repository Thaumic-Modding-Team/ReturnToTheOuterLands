package mod.emt.outerlands.dimension.gen.labyrinth;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.util.Constants;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class MazeSavedData extends WorldSavedData {
    private static final String DATA_NAME = "outerlands_labyrinth";
    private final Map<CellLoc, Short> labyrinth = new HashMap<>();
    private final Map<CellLoc, Byte> bossEncounters = new HashMap<>();
    private final Map<CellLoc, Byte> bossAssignments = new HashMap<>();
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
    public byte getBossAssignment(CellLoc loc) {
        return bossAssignments.getOrDefault(loc, (byte) -1);
    }

    public void registerBossAssignments(Map<CellLoc, Byte> assignments) {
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

    public byte getBossEncounter(CellLoc loc) {
        return bossEncounters.getOrDefault(loc, (byte) -1);
    }

    public void registerBossEncounter(CellLoc loc, byte type, int count) {
        bossCount = count;
        bossEncounters.put(loc, type);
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
        bossEncounters.clear();

        NBTTagList encounters = nbt.getTagList("bossEncounters", Constants.NBT.TAG_COMPOUND);

        for (int i = 0; i < encounters.tagCount(); ++i) {
            NBTTagCompound entry = encounters.getCompoundTagAt(i);
            CellLoc loc = new CellLoc(entry.getInteger("x"), entry.getInteger("z"));
            bossEncounters.put(loc, entry.getByte("type"));
        }

        // Load Boss Assignments
        bossAssignments.clear();

        NBTTagList assignments = nbt.getTagList("bossAssignments", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < assignments.tagCount(); ++i) {
            NBTTagCompound entry = assignments.getCompoundTagAt(i);
            bossAssignments.put(new CellLoc(entry.getInteger("x"), entry.getInteger("z")), entry.getByte("type"));
        }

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
        NBTTagList encounters = new NBTTagList();

        for (Map.Entry<CellLoc, Byte> entry : bossEncounters.entrySet()) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("x", entry.getKey().x);
            tag.setInteger("z", entry.getKey().z);
            tag.setByte("type", entry.getValue());
            encounters.appendTag(tag);
        }

        nbt.setTag("bossEncounters", encounters);

        // Save Boss Assignments
        NBTTagList assignments = new NBTTagList();
        for (Map.Entry<CellLoc, Byte> entry : bossAssignments.entrySet()) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("x", entry.getKey().x);
            tag.setInteger("z", entry.getKey().z);
            tag.setByte("type", entry.getValue());
            assignments.appendTag(tag);
        }

        nbt.setTag("bossAssignments", assignments);
        return nbt;
    }
}
