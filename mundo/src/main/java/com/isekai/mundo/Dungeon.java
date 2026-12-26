package com.isekai.mundo;

import com.isekai.core.Progress;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/** Masmorra subterranea de 50 andares, gerada conforme os jogadores descem. */
public class Dungeon {
    public static final ResourceKey<Level> ABYSS = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(WorldMod.ID, "abismo"));
    public static final int FLOORS = 50;
    private static final String[][] TIERS = {
            {"goblin", "arcane_slime", "cave_bat", "kobold", "goblin_shaman", "skeleton_warrior", "hell_wolf"},
            {"crystal_spider", "orc_warrior", "zombie_mummy", "lizardman", "venom_spider", "toxic_slime", "harpy"},
            {"wraith", "dark_mage", "frost_wolf", "ice_golem", "minotaur", "gargoyle", "cursed_knight"},
            {"lava_golem", "imp", "necromancer", "troll", "shadow_assassin", "treant", "magma_slime"},
            {"demon_knight", "lich", "abyss_dragon", "baby_dragon", "abyss_spider", "crystal_golem"},
    };

    static int base(int floor) { return 300 - (floor - 1) * 7; }
    static int floorAt(int y) { return Math.max(1, Math.min(FLOORS, (306 - y) / 7 + 1)); }

    public static void gateMenu(ServerPlayer p) {
        ListTag lines = Progress.list(), buttons = Progress.list();
        int deepest = Math.max(1, Progress.stat(p, "deepest"));
        Progress.line(lines, Component.literal("50 andares. O Lorde Demônio espera no último."));
        Progress.line(lines, Component.literal("Seu andar mais fundo: " + deepest));
        for (int f = 1; f <= deepest; f += 10)
            Progress.button(buttons, Component.literal("Entrar no andar " + f), "isekai_masmorra " + f, true);
        if ((deepest - 1) % 10 != 0)
            Progress.button(buttons, Component.literal("Continuar no andar " + deepest), "isekai_masmorra " + deepest, true);
        Progress.send(p, "Portão da Masmorra", lines, buttons);
    }

    public static void enter(ServerPlayer p, int floor) {
        ServerLevel abyss = p.server.getLevel(ABYSS);
        if (abyss == null) return;
        if (p.level().dimension() != ABYSS) {
            CompoundTag d = Progress.data(p);
            d.putLong("back", p.blockPosition().asLong());
            d.putString("backdim", p.level().dimension().location().toString());
        }
        generate(abyss, floor);
        reached(p, floor);
        p.teleportTo(abyss, -12.5, base(floor) + 1, 0.5, -90, 0);
        p.playNotifySound(net.minecraft.sounds.SoundEvents.END_PORTAL_SPAWN, net.minecraft.sounds.SoundSource.AMBIENT, 0.4f, 0.6f);
        p.sendSystemMessage(Component.literal("§5Andar " + floor + " de " + FLOORS));
    }

    private static void reached(ServerPlayer p, int floor) {
        CompoundTag d = Progress.data(p);
        if (floor > d.getInt("deepest")) d.putInt("deepest", floor);
    }

    public static void leave(ServerPlayer p) {
        CompoundTag d = Progress.data(p);
        ServerLevel to = d.contains("backdim") ? p.server.getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(d.getString("backdim")))) : null;
        if (to == null) to = p.server.overworld();
        BlockPos pos = d.contains("back") ? BlockPos.of(d.getLong("back")) : to.getSharedSpawnPos();
        p.teleportTo(to, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, p.getYRot(), 0);
    }

    private static int alive(ServerLevel w, int floor) {
        int y = base(floor);
        return w.getEntitiesOfClass(Mob.class, new AABB(-20, y, -20, 21, y + 7, 21),
                m -> m.isAlive() && m.getTags().contains("isekai_dungeon")).size();
    }

    public static void descend(ServerPlayer p, BlockPos seal) {
        if (p.level().dimension() != ABYSS) return;
        ServerLevel w = p.serverLevel();
        int floor = floorAt(seal.getY());
        int left = alive(w, floor);
        if (left > 0) {
            p.displayClientMessage(Component.literal("§cO selo está fechado. Monstros restantes: " + left), false);
            return;
        }
        if (floor >= FLOORS) {
            p.sendSystemMessage(Component.literal("§6Você conquistou a masmorra!"));
            return;
        }
        generate(w, floor + 1);
        int y = base(floor), z = floor % 2 == 1 ? -14 : 13;
        BlockState stair = Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST);
        for (int i = 1; i <= 7; i++)
            for (int dz = 0; dz < 2; dz++) {
                for (int up = 1; up <= 4 && y - i + up <= y + 1; up++) set(w, 3 + i, y - i + up, z + dz, Blocks.AIR.defaultBlockState());
                set(w, 3 + i, y - i, z + dz, stair);
            }
        for (ServerPlayer other : w.players())
            if (floorAt(other.blockPosition().getY()) == floor) {
                reached(other, floor + 1);
                other.sendSystemMessage(Component.literal("§aA escada para o andar " + (floor + 1) + " se abriu!"));
            }
    }

    public static void challenge(ServerPlayer p, BlockPos altar) {
        if (p.level().dimension() != ABYSS) return;
        int floor = floorAt(altar.getY());
        if (alive(p.serverLevel(), floor) == 0) spawnMonsters(p.serverLevel(), floor);
        else p.displayClientMessage(Component.literal("§cAinda há monstros neste andar."), true);
    }

    private static void set(ServerLevel w, int x, int y, int z, BlockState s) { w.setBlock(new BlockPos(x, y, z), s, 2); }

    private static Block[] theme(int floor) {
        return switch ((floor - 1) / 10) {
            case 0 -> new Block[]{Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS};
            case 1 -> new Block[]{Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_BRICKS};
            case 2 -> new Block[]{Blocks.PRISMARINE_BRICKS, Blocks.DARK_PRISMARINE, Blocks.PACKED_ICE};
            case 3 -> new Block[]{Blocks.NETHER_BRICKS, Blocks.RED_NETHER_BRICKS, Blocks.BLACKSTONE};
            default -> new Block[]{Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN};
        };
    }

    public static void generate(ServerLevel w, int floor) {
        int y = base(floor);
        BlockPos marker = new BlockPos(-15, y + 1, 0);
        if (w.getBlockState(marker).is(WorldMod.RETURN.get())) return;
        RandomSource r = RandomSource.create(w.getSeed() + floor * 7919L);
        Block[] t = theme(floor);
        for (int x = -17; x <= 17; x++)
            for (int z = -17; z <= 17; z++) {
                boolean wall = Math.abs(x) == 17 || Math.abs(z) == 17;
                set(w, x, y, z, (z == 0 && x % 2 == 0 ? WorldMod.RUNE_BRICK.get() : t[r.nextInt(3)]).defaultBlockState());
                for (int h = 1; h <= 5; h++)
                    set(w, x, y + h, z, wall ? t[r.nextInt(3)].defaultBlockState() : Blocks.AIR.defaultBlockState());
                set(w, x, y + 6, z, t[0].defaultBlockState());
            }
        // pilares, luzes e muros
        for (int x = -8; x <= 8; x += 8)
            for (int z = -8; z <= 8; z += 8) {
                if (floor % 10 == 0 && z == 0) continue;
                for (int h = 1; h <= 5; h++) set(w, x, y + h, z, (h == 3 ? WorldMod.RUNE_BRICK.get() : t[1]).defaultBlockState());
                set(w, x + 1, y + 3, z, Blocks.SHROOMLIGHT.defaultBlockState());
            }
        if (floor % 10 != 0)
            for (int n = 0; n < 4; n++) {
                int x = -6 + r.nextInt(16), z = -7 + r.nextInt(15);
                boolean alongX = r.nextBoolean();
                for (int i = 0; i < 5; i++)
                    for (int h = 1; h <= 1 + r.nextInt(3); h++)
                        set(w, alongX ? x + i : x, y + h, alongX ? z : z + i, t[r.nextInt(3)].defaultBlockState());
            }
        for (int x = -12; x <= 12; x += 6)
            for (int z = -12; z <= 12; z += 6) set(w, x, y + 6, z, Blocks.SEA_LANTERN.defaultBlockState());
        set(w, -15, y + 1, 3, WorldMod.ALTAR.get().defaultBlockState());
        set(w, 2, y + 1, floor % 2 == 1 ? -14 : 13, WorldMod.SEAL.get().defaultBlockState());
        for (int i = 0; i < 2 + floor / 20; i++) {
            BlockPos chest = new BlockPos(16, y + 1, -9 + i * 6);
            w.setBlock(chest, Blocks.CHEST.defaultBlockState(), 2);
            RandomizableContainerBlockEntity.setLootTable(w, r, chest, new ResourceLocation(WorldMod.ID, "chests/floor_" + Math.min(4, (floor - 1) / 10)));
        }
        w.setBlock(marker, WorldMod.RETURN.get().defaultBlockState(), 2);
        spawnMonsters(w, floor);
    }

    private static void spawnMonsters(ServerLevel w, int floor) {
        RandomSource r = w.getRandom();
        int tier = Math.min(4, (floor - 1) / 10);
        if (floor == FLOORS) {
            spawn(w, "demon_lord", floor, 9, 0, false);
            return;
        }
        int count = 6 + floor / 4;
        for (int i = 0; i < count; i++) {
            int t = tier > 0 && r.nextInt(4) == 0 ? tier - 1 : tier;
            spawn(w, TIERS[t][r.nextInt(TIERS[t].length)], floor, -3 + r.nextInt(17), -10 + r.nextInt(21), false);
        }
        if (floor % 10 == 0) spawn(w, TIERS[tier][TIERS[tier].length - 1], floor, 9, 0, true);
    }

    private static void spawn(ServerLevel w, String id, int floor, int x, int z, boolean champion) {
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("isekai_monstros", id));
        if (type == null) return;
        Entity entity = type.create(w);
        if (!(entity instanceof Mob mob)) return;
        BlockPos pos = new BlockPos(x, base(floor) + 1, z);
        // libera o espaco para o monstro nao nascer preso
        int size = (int) Math.ceil(mob.getBbWidth() / 2);
        for (int dx = -size; dx <= size; dx++)
            for (int dz = -size; dz <= size; dz++)
                for (int h = 0; h < 4; h++)
                    if (!w.getBlockState(pos.offset(dx, h, dz)).is(WorldMod.SEAL.get())) w.setBlock(pos.offset(dx, h, dz), Blocks.AIR.defaultBlockState(), 2);
        mob.moveTo(x + 0.5, pos.getY(), z + 0.5, r(w), 0);
        mob.finalizeSpawn(w, w.getCurrentDifficultyAt(pos), MobSpawnType.STRUCTURE, null, null);
        mob.setPersistenceRequired();
        mob.addTag("isekai_dungeon");
        mob.getPersistentData().putInt("isekai_floor", floor);
        boost(mob, Attributes.MAX_HEALTH, 0.08 * (floor - 1) + (champion ? 3 : 0));
        boost(mob, Attributes.ATTACK_DAMAGE, 0.045 * (floor - 1) + (champion ? 0.5 : 0));
        mob.setHealth(mob.getMaxHealth());
        if (champion) {
            mob.setCustomName(Component.literal("§cGuardião: ").append(type.getDescription()));
            mob.setCustomNameVisible(true);
        }
        w.addFreshEntity(mob);
    }

    private static float r(ServerLevel w) { return w.getRandom().nextFloat() * 360; }

    private static void boost(Mob mob, Attribute attribute, double amount) {
        AttributeInstance inst = mob.getAttribute(attribute);
        if (inst != null && amount > 0)
            inst.addPermanentModifier(new AttributeModifier("isekai_floor", amount, AttributeModifier.Operation.MULTIPLY_BASE));
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("isekai_masmorra")
            .then(Commands.argument("floor", IntegerArgumentType.integer(1, FLOORS)).executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                int floor = IntegerArgumentType.getInteger(c, "floor");
                if (floor > Math.max(1, Progress.stat(p, "deepest"))) return 0;
                boolean atGate = BlockPos.betweenClosedStream(p.blockPosition().offset(-8, -4, -8), p.blockPosition().offset(8, 8, 8))
                        .anyMatch(b -> p.level().getBlockState(b).is(WorldMod.GATE_CORE.get()));
                if (atGate) enter(p, floor);
                return 1;
            })));
    }

    // a masmorra nao pode ser quebrada
    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent e) {
        Player p = e.getPlayer();
        if (p.level().dimension() == ABYSS && !p.isCreative()) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent e) {
        if (e.getEntity() instanceof Player p && p.level().dimension() == ABYSS && !p.isCreative()) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate e) {
        if (e.getLevel().dimension() == ABYSS) e.getAffectedBlocks().clear();
    }
}
