package mod.emt.outerlands.utils;

import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;

import javax.annotation.Nullable;

public class DamageSourceOL extends EntityDamageSource {
    public static final DamageSource BLACK_HOLE = new DamageSource("outerlands_black_hole").setDamageBypassesArmor().setDamageIsAbsolute();

    public DamageSourceOL(String damageType, @Nullable Entity damageSourceEntity) {
        super(damageType, damageSourceEntity);
        this.damageType = damageType;
    }
}