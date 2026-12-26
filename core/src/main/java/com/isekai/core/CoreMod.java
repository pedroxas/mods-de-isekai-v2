package com.isekai.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

@Mod(CoreMod.ID)
public class CoreMod {
    public static final String ID = "isekai_core";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    public static final RegistryObject<EntityType<Npc>> GUILD_MASTER = npc("guild_master");
    public static final RegistryObject<EntityType<Npc>> RECEPTIONIST = npc("receptionist");
    public static final RegistryObject<EntityType<Npc>> BLACKSMITH = npc("blacksmith");
    public static final RegistryObject<EntityType<Npc>> MERCHANT = npc("merchant");
    public static final RegistryObject<EntityType<Npc>> GUARD = npc("guard");
    public static final RegistryObject<EntityType<Npc>> CITIZEN = npc("citizen");
    public static final RegistryObject<Item> COIN = ITEMS.register("coin", () -> new Item(new Item.Properties()));

    private static RegistryObject<EntityType<Npc>> npc(String n) {
        return ENTITIES.register(n, () -> EntityType.Builder.<Npc>of(Npc::new, MobCategory.MISC).sized(0.6f, 1.95f).build(n));
    }
    static {
        ITEMS.register("guild_master_egg", () -> new ForgeSpawnEggItem(GUILD_MASTER, 8004656, 0xf0d070, new Item.Properties()));
        ITEMS.register("receptionist_egg", () -> new ForgeSpawnEggItem(RECEPTIONIST, 3111504, 0xf0d070, new Item.Properties()));
        ITEMS.register("blacksmith_egg", () -> new ForgeSpawnEggItem(BLACKSMITH, 5592415, 0xf0d070, new Item.Properties()));
        ITEMS.register("merchant_egg", () -> new ForgeSpawnEggItem(MERCHANT, 9071136, 0xf0d070, new Item.Properties()));
        ITEMS.register("guard_egg", () -> new ForgeSpawnEggItem(GUARD, 2771594, 0xf0d070, new Item.Properties()));
        ITEMS.register("citizen_egg", () -> new ForgeSpawnEggItem(CITIZEN, 9075290, 0xf0d070, new Item.Properties()));
        TABS.register("main", () -> CreativeModeTab.builder().title(Component.literal("Isekai Reino")).icon(() -> new ItemStack(COIN.get()))
                .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get()))).build());
    }

    public CoreMod() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(GUILD_MASTER.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 1).add(Attributes.FOLLOW_RANGE, 20).build());
            e.put(RECEPTIONIST.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 1).add(Attributes.FOLLOW_RANGE, 20).build());
            e.put(BLACKSMITH.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 1).add(Attributes.FOLLOW_RANGE, 20).build());
            e.put(MERCHANT.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 1).add(Attributes.FOLLOW_RANGE, 20).build());
            e.put(GUARD.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 60).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.FOLLOW_RANGE, 20).build());
            e.put(CITIZEN.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 1).add(Attributes.FOLLOW_RANGE, 20).build());
        });
        Net.register();
        MinecraftForge.EVENT_BUS.register(Progress.class);
    }
}
