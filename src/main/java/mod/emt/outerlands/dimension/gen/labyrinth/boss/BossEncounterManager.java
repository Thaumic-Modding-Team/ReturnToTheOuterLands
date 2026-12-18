package mod.emt.outerlands.dimension.gen.labyrinth.boss;

import mod.emt.outerlands.dimension.gen.labyrinth.CellLoc;
import mod.emt.outerlands.dimension.gen.labyrinth.MazeHandler;
import mod.emt.outerlands.dimension.gen.labyrinth.MazeSavedData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class BossEncounterManager {
    public static boolean canInitialize(World world, BlockPos lockPos) {
        if (!(world instanceof WorldServer) || world.getDifficulty() == EnumDifficulty.PEACEFUL) {
            return false;
        }

        CellLoc room = MazeHandler.findBossRoom(world, lockPos);

        return room != null
                && (MazeSavedData.get(world).hasBossEncounter(room) || BossRoomRegistry.contains(MazeHandler.resolveBossAssignment(world, room)))
                && MazeHandler.prepareBossRoom((WorldServer) world, room);
    }

    public static boolean initialize(World world, BlockPos lockPos) {
        if (!(world instanceof WorldServer)) {
            return false;
        }

        CellLoc room = MazeHandler.findBossRoom(world, lockPos);
        if (room == null) {
            return false;
        }

        MazeSavedData data = MazeSavedData.get(world);
        if (data.hasBossEncounter(room)) {
            return true;
        }

        if (world.getDifficulty() == EnumDifficulty.PEACEFUL || !MazeHandler.prepareBossRoom((WorldServer) world, room) || MazeHandler.getFromHashMap(world, new CellLoc(lockPos.getX() >> 4, lockPos.getZ() >> 4)) == null) {
            return false;
        }

        ResourceLocation id = MazeHandler.resolveBossAssignment(world, room);
        BossRoomEntry entry = BossRoomRegistry.get(id);

        if (entry == null) {
            return false;
        }

        BlockPos center = new BlockPos(room.x * 16 + 16, MazeHandler.ROOM_Y + 2, room.z * 16 + 16);
        BossRoomContext context = new BossRoomContext(world, center, lockPos, entry);

        if (!entry.getRoom().generate(context)) {
            return false;
        }

        data.registerBossEncounter(room, id, data.getBossCount() + 1);

        for (int a = 0; a < 2; ++a) {
            for (int b = 0; b < 2; ++b) {
                world.getChunk(room.x + a, room.z + b).markDirty();
            }
        }

        announce(world, lockPos, entry.getTranslationKey(), entry.getAnnouncementColor());
        return true;
    }

    private static void announce(World world, BlockPos pos, String translation, TextFormatting color) {
        TextComponentTranslation message = new TextComponentTranslation(translation);
        message.getStyle().setColor(color);

        for (EntityPlayer player : world.playerEntities) {
            if (player.getDistanceSq(pos) < 300.0D) {
                player.sendMessage(message);
            }
        }
    }
}