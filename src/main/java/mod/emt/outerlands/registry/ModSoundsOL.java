package mod.emt.outerlands.registry;

import mod.emt.outerlands.OuterLands;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;

public enum ModSoundsOL {
    ENTITY_CULTIST_CLERIC_EMPOWERED("entity.cultist.cleric.empowered"),
    PORTAL_OPEN("portal.open");

    private final SoundEvent soundEvent;

    ModSoundsOL(String path) {
        ResourceLocation resourceLocation = new ResourceLocation(OuterLands.MOD_ID, path);
        this.soundEvent = new SoundEvent(resourceLocation);
        this.soundEvent.setRegistryName(resourceLocation);
    }

    public SoundEvent getSoundEvent() {
        return this.soundEvent;
    }
}