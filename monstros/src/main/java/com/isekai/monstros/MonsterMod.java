package com.isekai.monstros;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.*;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

@Mod(MonsterMod.ID)
public class MonsterMod {
    public static final String ID = "isekai_monstros";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);
    public static final RegistryObject<EntityType<IsekaiMonster>> GOBLIN = ENTITIES.register("goblin",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.6f, 1.4f).build("goblin"));
    public static final RegistryObject<EntityType<IsekaiMonster>> ARCANE_SLIME = ENTITIES.register("arcane_slime",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.0f, 0.9f).build("arcane_slime"));
    public static final RegistryObject<EntityType<IsekaiMonster>> CAVE_BAT = ENTITIES.register("cave_bat",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.7f, 1.2f).build("cave_bat"));
    public static final RegistryObject<EntityType<IsekaiMonster>> KOBOLD = ENTITIES.register("kobold",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.6f, 1.4f).build("kobold"));
    public static final RegistryObject<EntityType<IsekaiMonster>> GOBLIN_SHAMAN = ENTITIES.register("goblin_shaman",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.6f, 1.6f).build("goblin_shaman"));
    public static final RegistryObject<EntityType<IsekaiMonster>> SKELETON_WARRIOR = ENTITIES.register("skeleton_warrior",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.6f, 1.9f).build("skeleton_warrior"));
    public static final RegistryObject<EntityType<IsekaiMonster>> HELL_WOLF = ENTITIES.register("hell_wolf",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.9f, 1.1f).fireImmune().build("hell_wolf"));
    public static final RegistryObject<EntityType<IsekaiMonster>> CRYSTAL_SPIDER = ENTITIES.register("crystal_spider",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.4f, 0.9f).build("crystal_spider"));
    public static final RegistryObject<EntityType<IsekaiMonster>> ORC_WARRIOR = ENTITIES.register("orc_warrior",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.8f, 2.1f).build("orc_warrior"));
    public static final RegistryObject<EntityType<IsekaiMonster>> ZOMBIE_MUMMY = ENTITIES.register("zombie_mummy",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.6f, 1.9f).build("zombie_mummy"));
    public static final RegistryObject<EntityType<IsekaiMonster>> LIZARDMAN = ENTITIES.register("lizardman",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.7f, 2.0f).build("lizardman"));
    public static final RegistryObject<EntityType<IsekaiMonster>> VENOM_SPIDER = ENTITIES.register("venom_spider",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.4f, 0.9f).build("venom_spider"));
    public static final RegistryObject<EntityType<IsekaiMonster>> TOXIC_SLIME = ENTITIES.register("toxic_slime",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.0f, 0.9f).build("toxic_slime"));
    public static final RegistryObject<EntityType<IsekaiMonster>> HARPY = ENTITIES.register("harpy",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.7f, 1.7f).build("harpy"));
    public static final RegistryObject<EntityType<IsekaiMonster>> WRAITH = ENTITIES.register("wraith",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.6f, 2.0f).build("wraith"));
    public static final RegistryObject<EntityType<IsekaiMonster>> DARK_MAGE = ENTITIES.register("dark_mage",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.6f, 2.0f).build("dark_mage"));
    public static final RegistryObject<EntityType<IsekaiMonster>> FROST_WOLF = ENTITIES.register("frost_wolf",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.9f, 1.1f).build("frost_wolf"));
    public static final RegistryObject<EntityType<IsekaiMonster>> ICE_GOLEM = ENTITIES.register("ice_golem",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.4f, 2.7f).build("ice_golem"));
    public static final RegistryObject<EntityType<IsekaiMonster>> MINOTAUR = ENTITIES.register("minotaur",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.0f, 2.4f).build("minotaur"));
    public static final RegistryObject<EntityType<IsekaiMonster>> GARGOYLE = ENTITIES.register("gargoyle",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.8f, 1.6f).build("gargoyle"));
    public static final RegistryObject<EntityType<IsekaiMonster>> CURSED_KNIGHT = ENTITIES.register("cursed_knight",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.8f, 2.1f).build("cursed_knight"));
    public static final RegistryObject<EntityType<IsekaiMonster>> LAVA_GOLEM = ENTITIES.register("lava_golem",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.4f, 2.7f).fireImmune().build("lava_golem"));
    public static final RegistryObject<EntityType<IsekaiMonster>> IMP = ENTITIES.register("imp",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.6f, 1.2f).fireImmune().build("imp"));
    public static final RegistryObject<EntityType<IsekaiMonster>> NECROMANCER = ENTITIES.register("necromancer",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.6f, 2.1f).build("necromancer"));
    public static final RegistryObject<EntityType<IsekaiMonster>> TROLL = ENTITIES.register("troll",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.2f, 2.6f).build("troll"));
    public static final RegistryObject<EntityType<IsekaiMonster>> SHADOW_ASSASSIN = ENTITIES.register("shadow_assassin",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.6f, 1.9f).build("shadow_assassin"));
    public static final RegistryObject<EntityType<IsekaiMonster>> TREANT = ENTITIES.register("treant",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.4f, 2.9f).build("treant"));
    public static final RegistryObject<EntityType<IsekaiMonster>> MAGMA_SLIME = ENTITIES.register("magma_slime",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.0f, 0.9f).fireImmune().build("magma_slime"));
    public static final RegistryObject<EntityType<IsekaiMonster>> DEMON_KNIGHT = ENTITIES.register("demon_knight",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.0f, 2.4f).fireImmune().build("demon_knight"));
    public static final RegistryObject<EntityType<IsekaiMonster>> LICH = ENTITIES.register("lich",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(0.6f, 2.2f).build("lich"));
    public static final RegistryObject<EntityType<IsekaiMonster>> ABYSS_DRAGON = ENTITIES.register("abyss_dragon",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.8f, 1.8f).fireImmune().build("abyss_dragon"));
    public static final RegistryObject<EntityType<IsekaiMonster>> BABY_DRAGON = ENTITIES.register("baby_dragon",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.2f, 1.2f).fireImmune().build("baby_dragon"));
    public static final RegistryObject<EntityType<IsekaiMonster>> ABYSS_SPIDER = ENTITIES.register("abyss_spider",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.6f, 1.0f).build("abyss_spider"));
    public static final RegistryObject<EntityType<IsekaiMonster>> CRYSTAL_GOLEM = ENTITIES.register("crystal_golem",
            () -> EntityType.Builder.<IsekaiMonster>of(IsekaiMonster::new, MobCategory.MONSTER).sized(1.4f, 2.7f).build("crystal_golem"));
    public static final RegistryObject<EntityType<DemonLord>> DEMON_LORD = ENTITIES.register("demon_lord",
            () -> EntityType.Builder.<DemonLord>of(DemonLord::new, MobCategory.MONSTER).sized(1.4f, 3.4f).fireImmune().build("demon_lord"));

    static {
        for (String kind : new String[]{"goblin", "beast", "undead", "golem", "insect", "slime", "ghost", "mage", "demon", "dragon"})
            for (String a : new String[]{"ambient", "hurt", "death", "attack"}) {
                String n = kind + "_" + a;
                SOUNDS.register(n, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID, n)));
            }
        ITEMS.register("goblin_egg", () -> new ForgeSpawnEggItem(GOBLIN, 6329918, 7359020, new Item.Properties()));
        ITEMS.register("arcane_slime_egg", () -> new ForgeSpawnEggItem(ARCANE_SLIME, 7358167, 9892095, new Item.Properties()));
        ITEMS.register("cave_bat_egg", () -> new ForgeSpawnEggItem(CAVE_BAT, 4073524, 13117500, new Item.Properties()));
        ITEMS.register("kobold_egg", () -> new ForgeSpawnEggItem(KOBOLD, 11165500, 4605530, new Item.Properties()));
        ITEMS.register("goblin_shaman_egg", () -> new ForgeSpawnEggItem(GOBLIN_SHAMAN, 6329918, 7874600, new Item.Properties()));
        ITEMS.register("skeleton_warrior_egg", () -> new ForgeSpawnEggItem(SKELETON_WARRIOR, 14078142, 5916220, new Item.Properties()));
        ITEMS.register("hell_wolf_egg", () -> new ForgeSpawnEggItem(HELL_WOLF, 3677726, 16742425, new Item.Properties()));
        ITEMS.register("crystal_spider_egg", () -> new ForgeSpawnEggItem(CRYSTAL_SPIDER, 2896978, 7926015, new Item.Properties()));
        ITEMS.register("orc_warrior_egg", () -> new ForgeSpawnEggItem(ORC_WARRIOR, 7242310, 5913640, new Item.Properties()));
        ITEMS.register("zombie_mummy_egg", () -> new ForgeSpawnEggItem(ZOMBIE_MUMMY, 13154700, 9863770, new Item.Properties()));
        ITEMS.register("lizardman_egg", () -> new ForgeSpawnEggItem(LIZARDMAN, 3968100, 9200680, new Item.Properties()));
        ITEMS.register("venom_spider_egg", () -> new ForgeSpawnEggItem(VENOM_SPIDER, 3294750, 11202620, new Item.Properties()));
        ITEMS.register("toxic_slime_egg", () -> new ForgeSpawnEggItem(TOXIC_SLIME, 5291570, 14483290, new Item.Properties()));
        ITEMS.register("harpy_egg", () -> new ForgeSpawnEggItem(HARPY, 12487790, 5929150, new Item.Properties()));
        ITEMS.register("wraith_egg", () -> new ForgeSpawnEggItem(WRAITH, 2629698, 7271935, new Item.Properties()));
        ITEMS.register("dark_mage_egg", () -> new ForgeSpawnEggItem(DARK_MAGE, 3806294, 15099135, new Item.Properties()));
        ITEMS.register("frost_wolf_egg", () -> new ForgeSpawnEggItem(FROST_WOLF, 12505830, 5949695, new Item.Properties()));
        ITEMS.register("ice_golem_egg", () -> new ForgeSpawnEggItem(ICE_GOLEM, 9879265, 15137535, new Item.Properties()));
        ITEMS.register("minotaur_egg", () -> new ForgeSpawnEggItem(MINOTAUR, 7883568, 3942430, new Item.Properties()));
        ITEMS.register("gargoyle_egg", () -> new ForgeSpawnEggItem(GARGOYLE, 7237240, 16747560, new Item.Properties()));
        ITEMS.register("cursed_knight_egg", () -> new ForgeSpawnEggItem(CURSED_KNIGHT, 4606552, 4652950, new Item.Properties()));
        ITEMS.register("lava_golem_egg", () -> new ForgeSpawnEggItem(LAVA_GOLEM, 4599082, 16739860, new Item.Properties()));
        ITEMS.register("imp_egg", () -> new ForgeSpawnEggItem(IMP, 11808040, 16755240, new Item.Properties()));
        ITEMS.register("necromancer_egg", () -> new ForgeSpawnEggItem(NECROMANCER, 1977896, 7274380, new Item.Properties()));
        ITEMS.register("troll_egg", () -> new ForgeSpawnEggItem(TROLL, 6587000, 5260850, new Item.Properties()));
        ITEMS.register("shadow_assassin_egg", () -> new ForgeSpawnEggItem(SHADOW_ASSASSIN, 1973288, 16724560, new Item.Properties()));
        ITEMS.register("treant_egg", () -> new ForgeSpawnEggItem(TREANT, 6308392, 10501340, new Item.Properties()));
        ITEMS.register("magma_slime_egg", () -> new ForgeSpawnEggItem(MAGMA_SLIME, 11153940, 16762920, new Item.Properties()));
        ITEMS.register("demon_knight_egg", () -> new ForgeSpawnEggItem(DEMON_KNIGHT, 5904416, 16742425, new Item.Properties()));
        ITEMS.register("lich_egg", () -> new ForgeSpawnEggItem(LICH, 1981510, 9240520, new Item.Properties()));
        ITEMS.register("abyss_dragon_egg", () -> new ForgeSpawnEggItem(ABYSS_DRAGON, 3283014, 14438655, new Item.Properties()));
        ITEMS.register("baby_dragon_egg", () -> new ForgeSpawnEggItem(BABY_DRAGON, 11806760, 16762940, new Item.Properties()));
        ITEMS.register("abyss_spider_egg", () -> new ForgeSpawnEggItem(ABYSS_SPIDER, 1970216, 16727240, new Item.Properties()));
        ITEMS.register("crystal_golem_egg", () -> new ForgeSpawnEggItem(CRYSTAL_GOLEM, 6186106, 8577535, new Item.Properties()));
        ITEMS.register("demon_lord_egg", () -> new ForgeSpawnEggItem(DEMON_LORD, 9051176, 16742425, new Item.Properties()));
        TABS.register("main", () -> CreativeModeTab.builder().title(Component.literal("Isekai Monstros")).icon(() -> new ItemStack(Items.WITHER_SKELETON_SKULL))
                .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get()))).build());
    }

    public MonsterMod() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        SOUNDS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        bus.addListener(this::attributes);
    }

    private void attributes(EntityAttributeCreationEvent e) {
        e.put(GOBLIN.get(), IsekaiMonster.stats(18, 3, 0.32, 0).build());
        e.put(ARCANE_SLIME.get(), IsekaiMonster.stats(22, 4, 0.26, 0).build());
        e.put(CAVE_BAT.get(), IsekaiMonster.stats(14, 3, 0.34, 0).build());
        e.put(KOBOLD.get(), IsekaiMonster.stats(18, 4, 0.31, 0).build());
        e.put(GOBLIN_SHAMAN.get(), IsekaiMonster.stats(22, 4, 0.27, 0).build());
        e.put(SKELETON_WARRIOR.get(), IsekaiMonster.stats(24, 5, 0.27, 2).build());
        e.put(HELL_WOLF.get(), IsekaiMonster.stats(28, 5, 0.36, 0).build());
        e.put(CRYSTAL_SPIDER.get(), IsekaiMonster.stats(32, 5, 0.33, 4).build());
        e.put(ORC_WARRIOR.get(), IsekaiMonster.stats(45, 7, 0.27, 4).build());
        e.put(ZOMBIE_MUMMY.get(), IsekaiMonster.stats(42, 6, 0.22, 3).build());
        e.put(LIZARDMAN.get(), IsekaiMonster.stats(38, 7, 0.31, 3).build());
        e.put(VENOM_SPIDER.get(), IsekaiMonster.stats(30, 6, 0.36, 2).build());
        e.put(TOXIC_SLIME.get(), IsekaiMonster.stats(36, 6, 0.27, 0).build());
        e.put(HARPY.get(), IsekaiMonster.stats(30, 6, 0.35, 0).build());
        e.put(WRAITH.get(), IsekaiMonster.stats(40, 7, 0.29, 0).build());
        e.put(DARK_MAGE.get(), IsekaiMonster.stats(38, 7, 0.25, 0).build());
        e.put(FROST_WOLF.get(), IsekaiMonster.stats(48, 8, 0.36, 2).build());
        e.put(ICE_GOLEM.get(), IsekaiMonster.stats(85, 10, 0.21, 8).build());
        e.put(MINOTAUR.get(), IsekaiMonster.stats(80, 11, 0.29, 5).build());
        e.put(GARGOYLE.get(), IsekaiMonster.stats(50, 8, 0.3, 10).build());
        e.put(CURSED_KNIGHT.get(), IsekaiMonster.stats(70, 9, 0.26, 10).build());
        e.put(LAVA_GOLEM.get(), IsekaiMonster.stats(120, 12, 0.21, 10).build());
        e.put(IMP.get(), IsekaiMonster.stats(38, 8, 0.36, 0).build());
        e.put(NECROMANCER.get(), IsekaiMonster.stats(60, 9, 0.25, 2).build());
        e.put(TROLL.get(), IsekaiMonster.stats(140, 12, 0.23, 4).build());
        e.put(SHADOW_ASSASSIN.get(), IsekaiMonster.stats(50, 12, 0.4, 2).build());
        e.put(TREANT.get(), IsekaiMonster.stats(130, 11, 0.2, 8).build());
        e.put(MAGMA_SLIME.get(), IsekaiMonster.stats(60, 9, 0.28, 4).build());
        e.put(DEMON_KNIGHT.get(), IsekaiMonster.stats(120, 13, 0.29, 12).build());
        e.put(LICH.get(), IsekaiMonster.stats(90, 11, 0.27, 4).build());
        e.put(ABYSS_DRAGON.get(), IsekaiMonster.stats(180, 15, 0.3, 10).build());
        e.put(BABY_DRAGON.get(), IsekaiMonster.stats(80, 11, 0.34, 6).build());
        e.put(ABYSS_SPIDER.get(), IsekaiMonster.stats(90, 12, 0.36, 8).build());
        e.put(CRYSTAL_GOLEM.get(), IsekaiMonster.stats(160, 14, 0.21, 12).build());
        e.put(DEMON_LORD.get(), IsekaiMonster.stats(800, 18, 0.29, 14).build());
    }
}
