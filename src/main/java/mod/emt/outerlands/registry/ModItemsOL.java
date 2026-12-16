package mod.emt.outerlands.registry;

import mod.emt.outerlands.items.ItemKnowledgeFragment;
import mod.emt.outerlands.items.base.ItemBase;
import net.minecraft.item.Item;

import java.util.ArrayList;
import java.util.List;

public class ModItemsOL {
    public static ItemBase ELDRITCH_EYE;
    public static ItemKnowledgeFragment KNOWLEDGE_FRAGMENT;

    public static final List<Item> MOD_ITEMS = new ArrayList<>();

    public static void initItems() {
        MOD_ITEMS.add(ELDRITCH_EYE = new ItemBase("eldritch_eye"));
        MOD_ITEMS.add(KNOWLEDGE_FRAGMENT = new ItemKnowledgeFragment("knowledge_fragment"));
    }
}