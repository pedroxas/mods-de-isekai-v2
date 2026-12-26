package com.isekai.magia;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import net.minecraft.commands.Commands;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

@Mod(MagicMod.ID)
public class MagicMod {
    public static final String ID = "isekai_magia";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);

    public static SoundEvent sound(String n) { return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(ID, n)); }

    static {
        for (String s : new String[]{"fire", "water", "earth", "air", "lightning", "ice", "dark", "light", "nature", "arcane"}) {
            SOUNDS.register(s, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID, s)));
        }
        ITEMS.register("fire_staff", () -> new StaffItem("fire", new Item.Properties().stacksTo(1)));
        ITEMS.register("water_staff", () -> new StaffItem("water", new Item.Properties().stacksTo(1)));
        ITEMS.register("earth_staff", () -> new StaffItem("earth", new Item.Properties().stacksTo(1)));
        ITEMS.register("air_staff", () -> new StaffItem("air", new Item.Properties().stacksTo(1)));
        ITEMS.register("lightning_staff", () -> new StaffItem("lightning", new Item.Properties().stacksTo(1)));
        ITEMS.register("ice_staff", () -> new StaffItem("ice", new Item.Properties().stacksTo(1)));
        ITEMS.register("dark_staff", () -> new StaffItem("dark", new Item.Properties().stacksTo(1)));
        ITEMS.register("light_staff", () -> new StaffItem("light", new Item.Properties().stacksTo(1)));
        ITEMS.register("nature_staff", () -> new StaffItem("nature", new Item.Properties().stacksTo(1)));
        ITEMS.register("arcane_staff", () -> new StaffItem("arcane", new Item.Properties().stacksTo(1)));
        TABS.register("main", () -> CreativeModeTab.builder().title(Component.literal("Isekai Magia")).icon(() -> new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(ID, "arcane_staff"))))
                .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get()))).build());
    }

    public MagicMod() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        TABS.register(bus);
        SOUNDS.register(bus);
        MinecraftForge.EVENT_BUS.addListener(this::commands);
        MinecraftForge.EVENT_BUS.addListener(this::shield);
    }

    private void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("isekai_magia")
            .then(Commands.literal("next").executes(c -> { StaffItem.cycle(c.getSource().getPlayerOrException(), 1); return 1; }))
            .then(Commands.literal("prev").executes(c -> { StaffItem.cycle(c.getSource().getPlayerOrException(), -1); return 1; })));
    }

    /** Escudo magico: absorve o dano; o escudo refletor devolve parte. */
    private void shield(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof Player p) || p.level().isClientSide) return;
        var d = p.getPersistentData();
        float left = d.getFloat("isekai_shield");
        if (left <= 0 || p.level().getGameTime() > d.getLong("isekai_shield_until")) return;
        float absorbed = Math.min(left, e.getAmount());
        d.putFloat("isekai_shield", left - absorbed);
        e.setAmount(e.getAmount() - absorbed);
        if (d.getBoolean("isekai_reflect") && e.getSource().getEntity() instanceof net.minecraft.world.entity.LivingEntity a && a != p)
            a.hurt(p.damageSources().magic(), absorbed);
        p.level().playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.SHIELD_BLOCK, net.minecraft.sounds.SoundSource.PLAYERS, 1f, 1.4f);
        if (left - absorbed <= 0) p.displayClientMessage(Component.literal("§cSeu escudo quebrou!"), true);
    }
}
