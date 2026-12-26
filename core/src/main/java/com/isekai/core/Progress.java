package com.isekai.core;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.UUID;

/** Status, niveis, mana, missoes e lojas. Salvo por jogador (funciona em multiplayer). */
public class Progress {
    public record Quest(String target, int goal, int xp, int coins, String reward, int amount) {}
    public record Offer(String item, int count, int price) {}
    public static final List<Quest> QUESTS = List.of(
            new Quest("isekai_monstros:goblin", 10, 172, 5, "isekai_equipamentos:mithril_ingot", 4),
            new Quest("isekai_monstros:arcane_slime", 10, 160, 5, "isekai_equipamentos:mithril_ingot", 4),
            new Quest("isekai_monstros:cave_bat", 10, 166, 5, "isekai_equipamentos:mithril_ingot", 4),
            new Quest("isekai_monstros:kobold", 10, 172, 5, "isekai_equipamentos:mithril_ingot", 4),
            new Quest("isekai_monstros:goblin_shaman", 10, 208, 5, "isekai_equipamentos:mithril_ingot", 4),
            new Quest("isekai_monstros:skeleton_warrior", 10, 196, 5, "isekai_equipamentos:mithril_ingot", 4),
            new Quest("isekai_monstros:hell_wolf", 10, 208, 5, "isekai_equipamentos:mithril_ingot", 4),
            new Quest("isekai_monstros:crystal_spider", 9, 232, 13, "isekai_equipamentos:mana_crystal", 5),
            new Quest("isekai_monstros:orc_warrior", 9, 256, 13, "isekai_equipamentos:mana_crystal", 5),
            new Quest("isekai_monstros:zombie_mummy", 9, 244, 13, "isekai_equipamentos:mana_crystal", 5),
            new Quest("isekai_monstros:lizardman", 9, 250, 13, "isekai_equipamentos:mana_crystal", 5),
            new Quest("isekai_monstros:venom_spider", 9, 244, 13, "isekai_equipamentos:mana_crystal", 5),
            new Quest("isekai_monstros:toxic_slime", 9, 220, 13, "isekai_equipamentos:mana_crystal", 5),
            new Quest("isekai_monstros:harpy", 9, 256, 13, "isekai_equipamentos:mana_crystal", 5),
            new Quest("isekai_monstros:wraith", 8, 280, 21, "isekai_equipamentos:adamantite_ingot", 6),
            new Quest("isekai_monstros:dark_mage", 8, 328, 21, "isekai_equipamentos:adamantite_ingot", 6),
            new Quest("isekai_monstros:frost_wolf", 8, 292, 21, "isekai_equipamentos:adamantite_ingot", 6),
            new Quest("isekai_monstros:ice_golem", 8, 400, 21, "isekai_equipamentos:adamantite_ingot", 6),
            new Quest("isekai_monstros:minotaur", 8, 388, 21, "isekai_equipamentos:adamantite_ingot", 6),
            new Quest("isekai_monstros:gargoyle", 8, 316, 21, "isekai_equipamentos:adamantite_ingot", 6),
            new Quest("isekai_monstros:cursed_knight", 8, 370, 21, "isekai_equipamentos:adamantite_ingot", 6),
            new Quest("isekai_monstros:lava_golem", 7, 490, 29, "isekai_equipamentos:ruby_ingot", 7),
            new Quest("isekai_monstros:imp", 7, 310, 29, "isekai_equipamentos:ruby_ingot", 7),
            new Quest("isekai_monstros:necromancer", 7, 430, 29, "isekai_equipamentos:ruby_ingot", 7),
            new Quest("isekai_monstros:troll", 7, 460, 29, "isekai_equipamentos:ruby_ingot", 7),
            new Quest("isekai_monstros:shadow_assassin", 7, 412, 29, "isekai_equipamentos:ruby_ingot", 7),
            new Quest("isekai_monstros:treant", 7, 448, 29, "isekai_equipamentos:ruby_ingot", 7),
            new Quest("isekai_monstros:magma_slime", 7, 280, 29, "isekai_equipamentos:ruby_ingot", 7),
            new Quest("isekai_monstros:demon_knight", 6, 550, 37, "isekai_equipamentos:orichalcum_ingot", 8),
            new Quest("isekai_monstros:lich", 6, 580, 37, "isekai_equipamentos:orichalcum_ingot", 8),
            new Quest("isekai_monstros:abyss_dragon", 6, 820, 37, "isekai_equipamentos:orichalcum_ingot", 8),
            new Quest("isekai_monstros:baby_dragon", 6, 520, 37, "isekai_equipamentos:orichalcum_ingot", 8),
            new Quest("isekai_monstros:abyss_spider", 6, 490, 37, "isekai_equipamentos:orichalcum_ingot", 8),
            new Quest("isekai_monstros:crystal_golem", 6, 610, 37, "isekai_equipamentos:orichalcum_ingot", 8),
            new Quest("isekai_monstros:demon_lord", 1, 4900, 37, "isekai_equipamentos:orichalcum_ingot", 8),
            new Quest("floor", 5, 750, 20, "isekai_equipamentos:mithril_ingot", 6),
            new Quest("floor", 10, 1500, 40, "isekai_equipamentos:adamantite_ingot", 6),
            new Quest("floor", 20, 3000, 80, "isekai_equipamentos:ruby_ingot", 6),
            new Quest("floor", 30, 4500, 120, "isekai_equipamentos:orichalcum_ingot", 6),
            new Quest("floor", 40, 6000, 160, "isekai_equipamentos:abyssal_ingot", 6),
            new Quest("floor", 50, 7500, 200, "isekai_equipamentos:demon_core", 6));
    static final List<Offer> BLACKSMITH = List.of(
            new Offer("isekai_equipamentos:mithril_ingot", 2, 8),
            new Offer("isekai_equipamentos:adamantite_ingot", 2, 16),
            new Offer("isekai_equipamentos:ruby_ingot", 2, 14),
            new Offer("isekai_equipamentos:orichalcum_ingot", 2, 20),
            new Offer("isekai_equipamentos:mithril_sword", 1, 25),
            new Offer("isekai_equipamentos:flame_blade", 1, 90),
            new Offer("isekai_equipamentos:frost_blade", 1, 90),
            new Offer("minecraft:iron_ingot", 8, 6));
    static final List<Offer> MERCHANT = List.of(
            new Offer("minecraft:golden_apple", 1, 12),
            new Offer("minecraft:cooked_beef", 8, 4),
            new Offer("minecraft:torch", 32, 3),
            new Offer("isekai_equipamentos:mana_crystal", 4, 10),
            new Offer("minecraft:ender_pearl", 4, 14),
            new Offer("minecraft:totem_of_undying", 1, 120),
            new Offer("minecraft:experience_bottle", 8, 10),
            new Offer("minecraft:red_bed", 1, 5));

    private static final UUID STR = UUID.fromString("6a1d7c10-0b1e-4c57-9a51-1a2b3c4d0001");
    private static final UUID VIT = UUID.fromString("6a1d7c10-0b1e-4c57-9a51-1a2b3c4d0002");
    private static final UUID AGI = UUID.fromString("6a1d7c10-0b1e-4c57-9a51-1a2b3c4d0003");

    public static CompoundTag data(Player p) {
        CompoundTag root = p.getPersistentData();
        CompoundTag kept = root.getCompound(Player.PERSISTED_NBT_TAG);
        root.put(Player.PERSISTED_NBT_TAG, kept);
        if (!kept.contains("isekai")) {
            CompoundTag t = new CompoundTag();
            t.putInt("level", 1);
            t.putInt("quest", -1);
            t.putInt("mana", 100);
            kept.put("isekai", t);
        }
        return kept.getCompound("isekai");
    }

    public static int stat(Player p, String key) { return data(p).getInt(key); }
    public static int maxMana(Player p) { return 100 + stat(p, "int") * 6 + stat(p, "level") * 4; }
    public static int needed(int level) { return 50 + (level - 1) * 30; }

    public static boolean useMana(ServerPlayer p, int cost) {
        CompoundTag d = data(p);
        if (d.getInt("mana") < cost) return false;
        d.putInt("mana", d.getInt("mana") - cost);
        return true;
    }

    public static void addXp(ServerPlayer p, int amount) {
        CompoundTag d = data(p);
        int xp = d.getInt("xp") + amount, level = d.getInt("level");
        while (level < 200 && xp >= needed(level)) {
            xp -= needed(level);
            level++;
            d.putInt("points", d.getInt("points") + 3);
            p.sendSystemMessage(Component.literal("§6⬆ Nível " + level + "! (+3 pontos, aperte K)"));
            p.playSound(net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP, 1f, 1f);
        }
        d.putInt("xp", xp);
        d.putInt("level", level);
    }

    private static void modifier(ServerPlayer p, Attribute attr, UUID id, double value, AttributeModifier.Operation op) {
        AttributeInstance inst = p.getAttribute(attr);
        if (inst == null) return;
        inst.removeModifier(id);
        if (value > 0) inst.addPermanentModifier(new AttributeModifier(id, "isekai", value, op));
    }

    public static void apply(ServerPlayer p) {
        modifier(p, Attributes.ATTACK_DAMAGE, STR, stat(p, "str") * 0.5, AttributeModifier.Operation.ADDITION);
        modifier(p, Attributes.MAX_HEALTH, VIT, stat(p, "vit"), AttributeModifier.Operation.ADDITION);
        modifier(p, Attributes.MOVEMENT_SPEED, AGI, Math.min(stat(p, "agi"), 50) * 0.01, AttributeModifier.Operation.MULTIPLY_BASE);
    }

    // ---------- menus (o servidor monta o texto e os botoes) ----------
    public static ListTag list() { return new ListTag(); }
    public static void line(ListTag lines, Component text) {
        CompoundTag t = new CompoundTag();
        t.putString("text", Component.Serializer.toJson(text));
        lines.add(t);
    }
    public static void button(ListTag buttons, Component text, String cmd, boolean active) {
        CompoundTag t = new CompoundTag();
        t.putString("text", Component.Serializer.toJson(text));
        t.putString("cmd", cmd);
        t.putBoolean("active", active);
        buttons.add(t);
    }
    public static void send(ServerPlayer p, String title, ListTag lines, ListTag buttons) {
        CompoundTag t = new CompoundTag();
        t.putString("title", title);
        t.put("lines", lines);
        t.put("buttons", buttons);
        Net.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new Net.Open(t));
    }

    public static void status(ServerPlayer p) {
        CompoundTag d = data(p);
        ListTag lines = list(), buttons = list();
        int level = d.getInt("level");
        line(lines, Component.literal("Nível " + level + "  |  XP " + d.getInt("xp") + "/" + needed(level)));
        line(lines, Component.literal("§bMana " + d.getInt("mana") + "/" + maxMana(p) + "  §ePontos: " + d.getInt("points")));
        line(lines, Component.literal("Andar mais fundo: " + d.getInt("deepest")));
        String[][] stats = {{"str", "Força"}, {"vit", "Vitalidade"}, {"agi", "Agilidade"}, {"int", "Inteligência"}};
        for (String[] s : stats)
            button(buttons, Component.literal("+ " + s[1] + ": " + d.getInt(s[0])), "isekai up " + s[0], d.getInt("points") > 0);
        send(p, "Janela de Status", lines, buttons);
    }

    private static boolean nearNpc(ServerPlayer p, String... roles) {
        return !p.serverLevel().getEntitiesOfClass(Npc.class, p.getBoundingBox().inflate(8), n -> {
            for (String r : roles) if (n.getType().getDescriptionId().endsWith(r)) return true;
            return false;
        }).isEmpty();
    }

    private static MutableComponent describe(Quest q) {
        if (q.target().equals("floor")) return Component.literal("Alcançar o andar " + q.goal());
        var type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(q.target()));
        return Component.literal("Caçar " + q.goal() + "x ").append(type.getDescription());
    }

    private static Item item(String id) { return ForgeRegistries.ITEMS.getValue(new ResourceLocation(id)); }

    private static int progressOf(ServerPlayer p) {
        CompoundTag d = data(p);
        int q = d.getInt("quest");
        if (q < 0) return 0;
        return QUESTS.get(q).target().equals("floor") ? d.getInt("deepest") : d.getInt("progress");
    }

    public static void quests(ServerPlayer p, int page) {
        CompoundTag d = data(p);
        ListTag lines = list(), buttons = list();
        int active = d.getInt("quest"), per = 8, pages = (QUESTS.size() + per - 1) / per;
        page = Math.floorMod(page, pages);
        if (active >= 0) {
            Quest q = QUESTS.get(active);
            line(lines, Component.literal("§eAtual: ").append(describe(q)).append(" (" + Math.min(progressOf(p), q.goal()) + "/" + q.goal() + ")"));
            line(lines, Component.literal("Prêmio: " + q.amount() + "x ").append(item(q.reward()).getDescription()).append(", " + q.coins() + " moedas, " + q.xp() + " XP"));
        } else {
            line(lines, Component.literal("Escolha uma missão no quadro da guilda."));
        }
        line(lines, Component.literal("Página " + (page + 1) + "/" + pages));
        for (int i = page * per; i < Math.min(QUESTS.size(), (page + 1) * per); i++)
            button(buttons, describe(QUESTS.get(i)), "isekai accept " + i, active < 0);
        button(buttons, Component.literal("< Anterior"), "isekai page " + Math.floorMod(page - 1, pages), true);
        button(buttons, Component.literal("Próxima >"), "isekai page " + ((page + 1) % pages), true);
        button(buttons, Component.literal("§aReceber prêmio"), "isekai claim", active >= 0 && progressOf(p) >= QUESTS.get(active).goal());
        button(buttons, Component.literal("§cAbandonar"), "isekai abandon", active >= 0);
        send(p, "Guilda dos Aventureiros", lines, buttons);
    }

    public static void shop(ServerPlayer p, String who) {
        ListTag lines = list(), buttons = list();
        List<Offer> offers = who.equals("blacksmith") ? BLACKSMITH : MERCHANT;
        line(lines, Component.literal("§6Suas moedas: " + p.getInventory().countItem(CoreMod.COIN.get())));
        for (int i = 0; i < offers.size(); i++) {
            Offer o = offers.get(i);
            button(buttons, Component.literal(o.count() + "x ").append(item(o.item()).getDescription()).append(" §6" + o.price()),
                    "isekai buy " + who + " " + i, true);
        }
        send(p, who.equals("blacksmith") ? "Ferreiro" : "Mercador", lines, buttons);
    }

    private static void give(ServerPlayer p, ItemStack stack) {
        if (!p.getInventory().add(stack)) p.drop(stack, false);
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent e) {
        LivingEntity dead = e.getEntity();
        if (dead.level().isClientSide || !dead.getTags().contains("isekai_dungeon")) return;
        if (!(e.getSource().getEntity() instanceof ServerPlayer killer)) return;
        int floor = Math.max(1, dead.getPersistentData().getInt("isekai_floor"));
        int base = Math.max(5, dead.getPersistentData().getInt("isekai_xp"));
        int xp = (int) (base * (1 + 0.12 * (floor - 1)));
        String id = ForgeRegistries.ENTITY_TYPES.getKey(dead.getType()).toString();
        give(killer, new ItemStack(CoreMod.COIN.get(), 1 + floor / 8 + (base >= 400 ? 40 : 0)));
        // grupo: quem esta perto tambem recebe XP e progresso
        for (ServerPlayer p : killer.serverLevel().players()) {
            if (p != killer && p.distanceTo(killer) > 32) continue;
            addXp(p, xp);
            p.displayClientMessage(Component.literal("§a+" + xp + " XP (andar " + floor + ")"), true);
            CompoundTag d = data(p);
            int q = d.getInt("quest");
            if (q >= 0 && QUESTS.get(q).target().equals(id) && d.getInt("progress") < QUESTS.get(q).goal()) {
                d.putInt("progress", d.getInt("progress") + 1);
                if (d.getInt("progress") >= QUESTS.get(q).goal())
                    p.sendSystemMessage(Component.literal("§eMissão concluída! Volte à guilda."));
            }
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.tickCount % 20 != 0) return;
        CompoundTag d = data(p);
        int max = maxMana(p);
        if (d.getInt("mana") < max) d.putInt("mana", Math.min(max, d.getInt("mana") + 6 + d.getInt("int") / 4));
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            apply(p);
            if (!data(p).getBoolean("welcomed")) {
                data(p).putBoolean("welcomed", true);
                p.sendSystemMessage(Component.literal("§dVocê renasceu em outro mundo... Procure a guilda do reino. K = status, J = missão atual."));
            }
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) { apply(p); p.setHealth(p.getMaxHealth()); }
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("isekai")
            .then(Commands.literal("status").executes(c -> { status(c.getSource().getPlayerOrException()); return 1; }))
            .then(Commands.literal("tracker").executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                int q = data(p).getInt("quest");
                p.sendSystemMessage(q < 0 ? Component.literal("Sem missão. Fale com a recepcionista da guilda.")
                        : describe(QUESTS.get(q)).append(" (" + Math.min(progressOf(p), QUESTS.get(q).goal()) + "/" + QUESTS.get(q).goal() + ")"));
                return 1;
            }))
            .then(Commands.literal("up").then(Commands.argument("stat", StringArgumentType.word()).executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                String s = StringArgumentType.getString(c, "stat");
                CompoundTag d = data(p);
                if (List.of("str", "vit", "agi", "int").contains(s) && d.getInt("points") > 0) {
                    d.putInt("points", d.getInt("points") - 1);
                    d.putInt(s, d.getInt(s) + 1);
                    apply(p);
                }
                status(p);
                return 1;
            })))
            .then(Commands.literal("page").then(Commands.argument("n", IntegerArgumentType.integer(0)).executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                if (nearNpc(p, "guild_master", "receptionist")) quests(p, IntegerArgumentType.getInteger(c, "n"));
                return 1;
            })))
            .then(Commands.literal("accept").then(Commands.argument("id", IntegerArgumentType.integer(0, QUESTS.size() - 1)).executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                if (!nearNpc(p, "guild_master", "receptionist")) return 0;
                CompoundTag d = data(p);
                int id = IntegerArgumentType.getInteger(c, "id");
                if (d.getInt("quest") < 0) {
                    d.putInt("quest", id);
                    d.putInt("progress", 0);
                }
                quests(p, id / 8);
                return 1;
            })))
            .then(Commands.literal("abandon").executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                if (!nearNpc(p, "guild_master", "receptionist")) return 0;
                data(p).putInt("quest", -1);
                quests(p, 0);
                return 1;
            }))
            .then(Commands.literal("claim").executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                if (!nearNpc(p, "guild_master", "receptionist")) return 0;
                CompoundTag d = data(p);
                int q = d.getInt("quest");
                if (q >= 0 && progressOf(p) >= QUESTS.get(q).goal()) {
                    Quest quest = QUESTS.get(q);
                    d.putInt("quest", -1);
                    give(p, new ItemStack(item(quest.reward()), quest.amount()));
                    give(p, new ItemStack(CoreMod.COIN.get(), quest.coins()));
                    addXp(p, quest.xp());
                }
                quests(p, 0);
                return 1;
            }))
            .then(Commands.literal("buy").then(Commands.argument("who", StringArgumentType.word())
                    .then(Commands.argument("id", IntegerArgumentType.integer(0, 7)).executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                String who = StringArgumentType.getString(c, "who");
                if (!(who.equals("blacksmith") || who.equals("merchant")) || !nearNpc(p, who)) return 0;
                Offer o = (who.equals("blacksmith") ? BLACKSMITH : MERCHANT).get(IntegerArgumentType.getInteger(c, "id"));
                if (p.getInventory().countItem(CoreMod.COIN.get()) >= o.price()) {
                    p.getInventory().clearOrCountMatchingItems(s -> s.is(CoreMod.COIN.get()), o.price(), p.inventoryMenu.getCraftSlots());
                    give(p, new ItemStack(item(o.item()), o.count()));
                }
                shop(p, who);
                return 1;
            })))));
    }
}
