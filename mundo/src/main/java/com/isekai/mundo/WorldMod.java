package com.isekai.mundo;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.MinecraftForge;

@Mod(WorldMod.ID)
public class WorldMod {
    public static final String ID = "isekai_mundo";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    public static final RegistryObject<Block> RUNE_BRICK = block("rune_brick",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_BRICKS).lightLevel(s -> 9)));
    public static final RegistryObject<Block> GATE_CORE = special("gate_core");
    public static final RegistryObject<Block> SEAL = special("descent_seal");
    public static final RegistryObject<Block> RETURN = special("return_crystal");
    public static final RegistryObject<Block> ALTAR = special("challenge_altar");

    private static RegistryObject<Block> block(String n, java.util.function.Supplier<Block> s) {
        RegistryObject<Block> b = BLOCKS.register(n, s);
        ITEMS.register(n, () -> new BlockItem(b.get(), new Item.Properties()));
        return b;
    }
    private static RegistryObject<Block> special(String n) {
        return block(n, () -> new DungeonBlock(n, BlockBehaviour.Properties.copy(Blocks.BEDROCK).lightLevel(s -> 12)));
    }
    static { TABS.register("main", () -> CreativeModeTab.builder().title(Component.literal("Isekai Mundo")).icon(() -> new ItemStack(GATE_CORE.get()))
                .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get()))).build()); }

    public WorldMod() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        MinecraftForge.EVENT_BUS.register(Dungeon.class);
    }
}
