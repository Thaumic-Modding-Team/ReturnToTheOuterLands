package mod.emt.outerlands.registry;

import mod.emt.outerlands.items.ItemDimensionTester;
import mod.emt.outerlands.items.base.ItemBase;
import net.minecraft.item.Item;

import java.util.ArrayList;
import java.util.List;

public class ModItemsOL {
    public static ItemDimensionTester DIMENSION_TESTER;
    public static ItemBase ELDRITCH_EYE;

    public static final List<Item> MOD_ITEMS = new ArrayList<>();

    public static void initItems() {
        MOD_ITEMS.add(DIMENSION_TESTER = new ItemDimensionTester());
        MOD_ITEMS.add(ELDRITCH_EYE = new ItemBase("eldritch_eye"));
    }
}