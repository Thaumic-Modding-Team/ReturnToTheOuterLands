package mod.emt.outerlands.registry;

import mod.emt.outerlands.items.ItemDimensionTester;
import net.minecraft.item.Item;

import java.util.ArrayList;
import java.util.List;

public class ModItemsOL {
    public static ItemDimensionTester DIMENSION_TESTER;

    public static final List<Item> MOD_ITEMS = new ArrayList<>();

    public static void initItems() {
        MOD_ITEMS.add(DIMENSION_TESTER = new ItemDimensionTester());
    }
}