package com.panda.arcane.registry;

import com.panda.arcane.ArcaneMod;
import com.panda.arcane.item.BookOfPortalsItem;
import com.panda.arcane.item.CodexItem;
import com.panda.arcane.item.TomeItem;
import com.panda.arcane.logic.Mastery;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import com.panda.arcane.platform.registry.DeferredItem;
import com.panda.arcane.platform.registry.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ArcaneMod.MODID);

    public static final DeferredItem<Item> LUMEN_DUST = ITEMS.registerSimpleItem("lumen_dust");
    public static final DeferredItem<Item> INK_VIAL = ITEMS.registerSimpleItem("ink_vial", p -> p.stacksTo(16));
    public static final DeferredItem<Item> QUILL_OF_INSIGHT = ITEMS.registerSimpleItem("quill_of_insight",
            p -> p.durability(48).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> ARCHIVISTS_SEAL = ITEMS.registerSimpleItem("archivists_seal",
            p -> p.rarity(Rarity.EPIC).stacksTo(1));
    public static final DeferredItem<BookOfPortalsItem> BOOK_OF_PORTALS = ITEMS.registerItem("book_of_portals",
            BookOfPortalsItem::new, p -> p.stacksTo(1).durability(16).rarity(Rarity.RARE));
    public static final DeferredItem<CodexItem> CODEX = ITEMS.registerItem("codex", CodexItem::new,
            p -> p.stacksTo(1).rarity(Rarity.UNCOMMON));

    public static final DeferredItem<TomeItem> TOME_GLIMPSED = ITEMS.registerItem("tome_glimpsed",
            p -> new TomeItem(p, Mastery.GLIMPSED), p -> p.stacksTo(16));
    public static final DeferredItem<TomeItem> TOME_STUDIED = ITEMS.registerItem("tome_studied",
            p -> new TomeItem(p, Mastery.STUDIED), p -> p.stacksTo(16).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<TomeItem> TOME_MASTERED = ITEMS.registerItem("tome_mastered",
            p -> new TomeItem(p, Mastery.MASTERED), p -> p.stacksTo(16).rarity(Rarity.RARE));

    public static final DeferredItem<Item> LUMEN_MOTH_SPAWN_EGG = spawnEgg("lumen_moth", ModEntities.LUMEN_MOTH);
    public static final DeferredItem<Item> SILENT_LIBRARIAN_SPAWN_EGG = spawnEgg("silent_librarian", ModEntities.SILENT_LIBRARIAN);
    public static final DeferredItem<Item> INK_GOLEM_SPAWN_EGG = spawnEgg("ink_golem", ModEntities.INK_GOLEM);
    public static final DeferredItem<Item> VAULT_WARD_SPAWN_EGG = spawnEgg("vault_ward", ModEntities.VAULT_WARD);
    public static final DeferredItem<Item> ARCHIVIST_SPAWN_EGG = spawnEgg("archivist", ModEntities.ARCHIVIST, p -> p.rarity(Rarity.EPIC));
    // ---- Creatures A ----
    public static final DeferredItem<Item> INKLING_SPAWN_EGG = spawnEgg("inkling", ModEntities.INKLING);
    // ---- end Creatures A ----

    // ---- Boss: the Archivist's reward ----
    public static final DeferredItem<com.panda.arcane.item.ArchivistsBookmarkItem> ARCHIVISTS_BOOKMARK = ITEMS.registerItem("archivists_bookmark",
            com.panda.arcane.item.ArchivistsBookmarkItem::new, p -> p.stacksTo(1).rarity(Rarity.EPIC));
    // ---- end Boss ----

    // ---- Creatures B spawn eggs ----------------------------------------------------------------------------------
    public static final DeferredItem<Item> PAGE_WRAITH_SPAWN_EGG = spawnEgg("page_wraith", ModEntities.PAGE_WRAITH);
    public static final DeferredItem<Item> TOME_MIMIC_SPAWN_EGG = spawnEgg("tome_mimic", ModEntities.TOME_MIMIC);
    public static final DeferredItem<Item> BOOKWYRM_SPAWN_EGG = spawnEgg("bookwyrm", ModEntities.BOOKWYRM);
    public static final DeferredItem<Item> QUILL_STALKER_SPAWN_EGG = spawnEgg("quill_stalker", ModEntities.QUILL_STALKER);
    public static final DeferredItem<Item> BOOKEND_GARGOYLE_SPAWN_EGG = spawnEgg("bookend_gargoyle", ModEntities.BOOKEND_GARGOYLE);
    // ---- end Creatures B -----------------------------------------------------------------------------------------

    private ModItems() {}

    /** A spawn egg as vanilla registers its own: used by hand, on a spawner or from a dispenser. */
    private static DeferredItem<Item> spawnEgg(String creature, Supplier<? extends EntityType<?>> type) {
        return spawnEgg(creature, type, p -> p);
    }

    private static DeferredItem<Item> spawnEgg(String creature, Supplier<? extends EntityType<?>> type, UnaryOperator<Item.Properties> extra) {
        return ITEMS.registerItem(creature + "_spawn_egg", SpawnEggItem::new,
                p -> extra.apply(p.spawns(type.get()).dispensed(DispenseBehaviorIds.SPAWN_EGG)));
    }

    public static DeferredItem<TomeItem> tome(Mastery mastery) {
        return switch (mastery) {
            case STUDIED -> TOME_STUDIED;
            case MASTERED -> TOME_MASTERED;
            default -> TOME_GLIMPSED;
        };
    }

}
