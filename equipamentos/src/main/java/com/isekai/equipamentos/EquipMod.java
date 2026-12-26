package com.isekai.equipamentos;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

@Mod(EquipMod.ID)
public class EquipMod {
    public static final String ID = "isekai_equipamentos";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    static final ForgeTier MITHRIL_TIER = new ForgeTier(3, 900, 8f, 3f, 20,
            BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.of(item("mithril_ingot")));
    static final ForgeTier ADAMANTITE_TIER = new ForgeTier(4, 1600, 9f, 4f, 20,
            BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.of(item("adamantite_ingot")));
    static final ForgeTier RUBY_TIER = new ForgeTier(3, 1200, 9f, 5f, 20,
            BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.of(item("ruby_ingot")));
    static final ForgeTier ORICHALCUM_TIER = new ForgeTier(4, 1800, 12f, 5f, 20,
            BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.of(item("orichalcum_ingot")));
    static final ForgeTier ABYSSAL_TIER = new ForgeTier(5, 3000, 12f, 7f, 20,
            BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.of(item("abyssal_ingot")));

    private static Item item(String n) { return ForgeRegistries.ITEMS.getValue(new ResourceLocation(ID, n)); }
    private static void simple(String n) { ITEMS.register(n, () -> new Item(new Item.Properties())); }
    private static void ore(String n) {
        RegistryObject<Block> b = BLOCKS.register(n, () -> new DropExperienceBlock(
                BlockBehaviour.Properties.copy(Blocks.IRON_ORE).strength(2.5f, 4f).lightLevel(s -> 8), UniformInt.of(2, 6)));
        ITEMS.register(n, () -> new BlockItem(b.get(), new Item.Properties()));
    }
    private static void armorSet(String mat, int durability, int[] defense, float toughness) {
        ArmorMaterial m = new ArmorMaterial() {
            public int getDurabilityForType(ArmorItem.Type t) { return durability * switch (t) { case HELMET -> 11; case CHESTPLATE -> 16; case LEGGINGS -> 15; case BOOTS -> 13; }; }
            public int getDefenseForType(ArmorItem.Type t) { return defense[switch (t) { case HELMET -> 0; case CHESTPLATE -> 1; case LEGGINGS -> 2; case BOOTS -> 3; }]; }
            public int getEnchantmentValue() { return 22; }
            public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_NETHERITE; }
            public Ingredient getRepairIngredient() { return Ingredient.of(item(mat + "_ingot")); }
            public String getName() { return ID + ":" + mat; }
            public float getToughness() { return toughness; }
            public float getKnockbackResistance() { return 0.1f; }
        };
        String[] names = {"helmet", "chestplate", "leggings", "boots"};
        ArmorItem.Type[] types = {ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS};
        for (int i = 0; i < 4; i++) {
            ArmorItem.Type type = types[i];
            ITEMS.register(mat + "_" + names[i], () -> new ArmorItem(m, type, new Item.Properties().fireResistant()));
        }
    }

    static {
        simple("mana_crystal");
        simple("demon_core");
        ore("mana_ore");
        ore("mithril_ore");
        simple("mithril_ingot");
        ITEMS.register("mithril_sword", () -> new Blade(MITHRIL_TIER, 3, -2.3f, "none", new Item.Properties()));
        ITEMS.register("mithril_pickaxe", () -> new PickaxeItem(MITHRIL_TIER, 1, -2.8f, new Item.Properties()));
        ITEMS.register("mithril_axe", () -> new AxeItem(MITHRIL_TIER, 5, -3.0f, new Item.Properties()));
        armorSet("mithril", 36, new int[]{3,8,6,3}, 2.5f);
        ore("adamantite_ore");
        simple("adamantite_ingot");
        ITEMS.register("adamantite_sword", () -> new Blade(ADAMANTITE_TIER, 3, -2.3f, "none", new Item.Properties()));
        ITEMS.register("adamantite_pickaxe", () -> new PickaxeItem(ADAMANTITE_TIER, 1, -2.8f, new Item.Properties()));
        ITEMS.register("adamantite_axe", () -> new AxeItem(ADAMANTITE_TIER, 5, -3.0f, new Item.Properties()));
        armorSet("adamantite", 64, new int[]{4,9,7,4}, 3.0f);
        ore("ruby_ore");
        simple("ruby_ingot");
        ITEMS.register("ruby_sword", () -> new Blade(RUBY_TIER, 3, -2.3f, "none", new Item.Properties()));
        ITEMS.register("ruby_pickaxe", () -> new PickaxeItem(RUBY_TIER, 1, -2.8f, new Item.Properties()));
        ITEMS.register("ruby_axe", () -> new AxeItem(RUBY_TIER, 5, -3.0f, new Item.Properties()));
        armorSet("ruby", 48, new int[]{3,8,6,3}, 2.0f);
        ore("orichalcum_ore");
        simple("orichalcum_ingot");
        ITEMS.register("orichalcum_sword", () -> new Blade(ORICHALCUM_TIER, 3, -2.3f, "none", new Item.Properties()));
        ITEMS.register("orichalcum_pickaxe", () -> new PickaxeItem(ORICHALCUM_TIER, 1, -2.8f, new Item.Properties()));
        ITEMS.register("orichalcum_axe", () -> new AxeItem(ORICHALCUM_TIER, 5, -3.0f, new Item.Properties()));
        armorSet("orichalcum", 72, new int[]{3,9,7,4}, 3.0f);
        ore("abyssal_ore");
        simple("abyssal_ingot");
        ITEMS.register("abyssal_sword", () -> new Blade(ABYSSAL_TIER, 3, -2.3f, "none", new Item.Properties()));
        ITEMS.register("abyssal_pickaxe", () -> new PickaxeItem(ABYSSAL_TIER, 1, -2.8f, new Item.Properties()));
        ITEMS.register("abyssal_axe", () -> new AxeItem(ABYSSAL_TIER, 5, -3.0f, new Item.Properties()));
        armorSet("abyssal", 120, new int[]{5,10,8,5}, 4.0f);
        ITEMS.register("mana_blade", () -> new Blade(MITHRIL_TIER, 5, -2.0f, "none", new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
        ITEMS.register("flame_blade", () -> new Blade(RUBY_TIER, 4, -2.3f, "fire", new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
        ITEMS.register("frost_blade", () -> new Blade(MITHRIL_TIER, 5, -2.3f, "frost", new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
        ITEMS.register("shadow_katana", () -> new Blade(ADAMANTITE_TIER, 3, -1.6f, "wither", new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
        ITEMS.register("thunder_greatsword", () -> new Blade(ORICHALCUM_TIER, 8, -3.0f, "thunder", new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
        ITEMS.register("holy_sword", () -> new Blade(ORICHALCUM_TIER, 5, -2.2f, "holy", new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
        ITEMS.register("hero_sword", () -> new Blade(ABYSSAL_TIER, 6, -2.2f, "thunder", new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
        TABS.register("main", () -> CreativeModeTab.builder().title(Component.literal("Isekai Equipamentos")).icon(() -> new ItemStack(item("abyssal_sword")))
                .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get()))).build());
    }

    public EquipMod() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        MinecraftForge.EVENT_BUS.addListener(this::setBonus);
    }

    /** Conjunto completo de um material da bonus. */
    private void setBonus(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.player.level().isClientSide || e.player.tickCount % 40 != 0) return;
        String set = null;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!(e.player.getItemBySlot(slot).getItem() instanceof ArmorItem a)) return;
            String name = a.getMaterial().getName();
            if (set != null && !set.equals(name)) return;
            set = name;
        }
        if (set == null || !set.startsWith(ID)) return;
        MobEffect[] bonus = switch (set.substring(ID.length() + 1)) {
            case "mithril" -> new MobEffect[]{MobEffects.MOVEMENT_SPEED};
            case "adamantite" -> new MobEffect[]{MobEffects.DAMAGE_RESISTANCE};
            case "ruby" -> new MobEffect[]{MobEffects.FIRE_RESISTANCE, MobEffects.DAMAGE_BOOST};
            case "orichalcum" -> new MobEffect[]{MobEffects.DIG_SPEED, MobEffects.DAMAGE_BOOST};
            case "abyssal" -> new MobEffect[]{MobEffects.DAMAGE_RESISTANCE, MobEffects.DAMAGE_BOOST, MobEffects.NIGHT_VISION};
            default -> new MobEffect[0];
        };
        for (MobEffect fx : bonus) e.player.addEffect(new MobEffectInstance(fx, 260, 0, true, false));
    }
}
