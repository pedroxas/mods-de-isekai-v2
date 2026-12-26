package com.isekai.magia;

import com.isekai.core.Npc;
import com.isekai.core.Progress;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class StaffItem extends Item {
    public enum Kind { BEAM, CONE, NOVA, TARGET, CHAIN, DRAIN, PULL, DASH, BLINK, HEAL, SHIELD, DOME, MIRROR, BUFF }
    public record Spell(String name, Kind kind, float damage, int mana, int cooldown, int range, MobEffect effect, int duration, int amp) {}

    private final String school;

    public StaffItem(String school, Properties p) { super(p); this.school = school; }

    private Spell[] spells() {
        return switch (school) {
            case "fire" -> new Spell[]{
                    new Spell("Chamas", Kind.CONE, 7f, 18, 20, 9, null, 0, 0),
                    new Spell("Lança de Fogo", Kind.BEAM, 11f, 22, 25, 20, null, 0, 0),
                    new Spell("Explosão Solar", Kind.NOVA, 10f, 35, 60, 7, null, 0, 0),
                    new Spell("Meteoro", Kind.TARGET, 20f, 55, 100, 32, null, 0, 0),
                    new Spell("Fúria Ígnea", Kind.BUFF, 0f, 40, 300, 8, MobEffects.DAMAGE_BOOST, 600, 1)};
            case "water" -> new Spell[]{
                    new Spell("Jato d'Água", Kind.BEAM, 8f, 16, 20, 18, MobEffects.MOVEMENT_SLOWDOWN, 80, 1),
                    new Spell("Onda", Kind.CONE, 7f, 22, 25, 9, MobEffects.MOVEMENT_SLOWDOWN, 100, 2),
                    new Spell("Chuva Curativa", Kind.HEAL, 10f, 35, 80, 10, null, 0, 0),
                    new Spell("Redemoinho", Kind.PULL, 6f, 35, 80, 24, null, 0, 0),
                    new Spell("Bolha Protetora", Kind.SHIELD, 20f, 35, 100, 0, null, 400, 0)};
            case "earth" -> new Spell[]{
                    new Spell("Terremoto", Kind.NOVA, 10f, 30, 40, 7, MobEffects.MOVEMENT_SLOWDOWN, 60, 2),
                    new Spell("Espinhos de Pedra", Kind.CONE, 10f, 22, 25, 8, null, 0, 0),
                    new Spell("Desabamento", Kind.TARGET, 18f, 45, 80, 28, null, 0, 0),
                    new Spell("Pele de Pedra", Kind.BUFF, 0f, 35, 300, 8, MobEffects.DAMAGE_RESISTANCE, 600, 1),
                    new Spell("Muralha", Kind.SHIELD, 35f, 50, 160, 0, null, 500, 0)};
            case "air" -> new Spell[]{
                    new Spell("Lâmina de Vento", Kind.BEAM, 9f, 14, 15, 20, null, 0, 0),
                    new Spell("Rajada", Kind.CONE, 6f, 18, 20, 10, MobEffects.LEVITATION, 30, 1),
                    new Spell("Impulso", Kind.DASH, 6f, 15, 25, 0, null, 0, 0),
                    new Spell("Tornado", Kind.PULL, 9f, 35, 70, 24, MobEffects.LEVITATION, 40, 2),
                    new Spell("Passos do Vento", Kind.BUFF, 0f, 30, 300, 8, MobEffects.MOVEMENT_SPEED, 900, 2)};
            case "lightning" -> new Spell[]{
                    new Spell("Relâmpago", Kind.BEAM, 13f, 22, 25, 24, null, 0, 0),
                    new Spell("Corrente Elétrica", Kind.CHAIN, 11f, 35, 45, 16, null, 0, 0),
                    new Spell("Trovão", Kind.TARGET, 22f, 50, 80, 32, null, 0, 0),
                    new Spell("Descarga", Kind.NOVA, 12f, 35, 50, 7, MobEffects.MOVEMENT_SLOWDOWN, 60, 3),
                    new Spell("Passo Relâmpago", Kind.BLINK, 0f, 20, 30, 18, null, 0, 0)};
            case "ice" -> new Spell[]{
                    new Spell("Estilhaço", Kind.BEAM, 10f, 18, 18, 22, MobEffects.MOVEMENT_SLOWDOWN, 80, 2),
                    new Spell("Sopro Glacial", Kind.CONE, 8f, 25, 30, 9, MobEffects.MOVEMENT_SLOWDOWN, 100, 3),
                    new Spell("Nova Congelante", Kind.NOVA, 9f, 40, 80, 8, MobEffects.MOVEMENT_SLOWDOWN, 120, 6),
                    new Spell("Avalanche", Kind.TARGET, 18f, 45, 90, 28, MobEffects.MOVEMENT_SLOWDOWN, 100, 3),
                    new Spell("Armadura de Gelo", Kind.SHIELD, 28f, 40, 140, 0, null, 600, 0)};
            case "dark" -> new Spell[]{
                    new Spell("Raio Sombrio", Kind.BEAM, 12f, 22, 22, 22, MobEffects.WITHER, 80, 1),
                    new Spell("Dreno de Vida", Kind.DRAIN, 9f, 30, 35, 14, null, 0, 0),
                    new Spell("Buraco Negro", Kind.PULL, 10f, 45, 100, 24, MobEffects.WITHER, 60, 0),
                    new Spell("Maldição", Kind.NOVA, 7f, 35, 70, 9, MobEffects.WEAKNESS, 200, 1),
                    new Spell("Passo Sombrio", Kind.BLINK, 0f, 20, 30, 22, null, 0, 0),
                    new Spell("Véu das Sombras", Kind.BUFF, 0f, 35, 300, 0, MobEffects.INVISIBILITY, 400, 0)};
            case "light" -> new Spell[]{
                    new Spell("Feixe Sagrado", Kind.BEAM, 12f, 22, 22, 26, MobEffects.GLOWING, 100, 0),
                    new Spell("Julgamento", Kind.TARGET, 20f, 50, 90, 32, null, 0, 0),
                    new Spell("Bênção", Kind.HEAL, 14f, 40, 100, 10, MobEffects.REGENERATION, 160, 1),
                    new Spell("Domo Sagrado", Kind.DOME, 24f, 60, 200, 8, null, 400, 0),
                    new Spell("Espelho de Luz", Kind.MIRROR, 20f, 45, 160, 0, null, 300, 0)};
            case "nature" -> new Spell[]{
                    new Spell("Espinhos Venenosos", Kind.CONE, 7f, 20, 25, 9, MobEffects.POISON, 120, 1),
                    new Spell("Raízes", Kind.TARGET, 8f, 30, 50, 24, MobEffects.MOVEMENT_SLOWDOWN, 140, 6),
                    new Spell("Florescer", Kind.HEAL, 8f, 30, 80, 10, MobEffects.REGENERATION, 300, 1),
                    new Spell("Esporos", Kind.NOVA, 6f, 30, 50, 8, MobEffects.POISON, 160, 2),
                    new Spell("Vigor", Kind.BUFF, 0f, 40, 400, 8, MobEffects.HEALTH_BOOST, 1200, 2)};
            case "arcane" -> new Spell[]{
                    new Spell("Barreira", Kind.SHIELD, 25f, 30, 100, 0, null, 400, 0),
                    new Spell("Grande Barreira", Kind.SHIELD, 55f, 65, 240, 0, null, 600, 0),
                    new Spell("Domo Arcano", Kind.DOME, 30f, 70, 240, 8, null, 400, 0),
                    new Spell("Reforço: Força", Kind.BUFF, 0f, 40, 200, 8, MobEffects.DAMAGE_BOOST, 900, 1),
                    new Spell("Reforço: Defesa", Kind.BUFF, 0f, 40, 200, 8, MobEffects.DAMAGE_RESISTANCE, 900, 1),
                    new Spell("Reforço: Salto", Kind.BUFF, 0f, 20, 200, 8, MobEffects.JUMP, 900, 2),
                    new Spell("Míssil Arcano", Kind.CHAIN, 10f, 25, 25, 18, null, 0, 0)};
            default -> new Spell[0];
        };
    }

    private ParticleOptions particle() {
        return switch (school) {
            case "fire" -> ParticleTypes.FLAME;
            case "water" -> ParticleTypes.SPLASH;
            case "earth" -> ParticleTypes.CAMPFIRE_COSY_SMOKE;
            case "air" -> ParticleTypes.CLOUD;
            case "lightning" -> ParticleTypes.ELECTRIC_SPARK;
            case "ice" -> ParticleTypes.SNOWFLAKE;
            case "dark" -> ParticleTypes.SQUID_INK;
            case "light" -> ParticleTypes.END_ROD;
            case "nature" -> ParticleTypes.HAPPY_VILLAGER;
            case "arcane" -> ParticleTypes.ENCHANT;
            default -> ParticleTypes.ENCHANT;
        };
    }

    private Spell selected(ItemStack stack) {
        Spell[] all = spells();
        return all[Math.floorMod(stack.getTag() == null ? 0 : stack.getTag().getInt("spell"), all.length)];
    }

    public static void cycle(ServerPlayer p, int dir) {
        ItemStack stack = p.getMainHandItem();
        if (!(stack.getItem() instanceof StaffItem staff)) return;
        int n = staff.spells().length;
        stack.getOrCreateTag().putInt("spell", Math.floorMod(stack.getOrCreateTag().getInt("spell") + dir, n));
        Spell s = staff.selected(stack);
        p.displayClientMessage(Component.literal("§d✦ " + s.name() + " §b(" + s.mana() + " mana)"), true);
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().append(" §7[" + selected(stack).name() + "]");
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("§7R troca a magia (Shift+R volta)"));
        for (Spell s : spells()) tip.add(Component.literal((s == null ? "" : "§9• ") + s.name()));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer sp)) return InteractionResultHolder.success(stack);
        Spell s = selected(stack);
        if (!sp.getAbilities().instabuild && !Progress.useMana(sp, s.mana())) {
            sp.displayClientMessage(Component.literal("§cMana insuficiente!"), true);
            return InteractionResultHolder.fail(stack);
        }
        cast(sp, s);
        sp.serverLevel().playSound(null, sp.blockPosition(), MagicMod.sound(school), SoundSource.PLAYERS, 1f, 0.9f + sp.getRandom().nextFloat() * 0.2f);
        sp.getCooldowns().addCooldown(this, s.cooldown());
        sp.displayClientMessage(Component.literal("§d" + s.name() + " §b" + Progress.stat(sp, "mana") + "/" + Progress.maxMana(sp)), true);
        return InteractionResultHolder.success(stack);
    }

    private void cast(ServerPlayer sp, Spell s) {
        ServerLevel w = sp.serverLevel();
        float power = s.damage() * (1f + Progress.stat(sp, "int") * 0.06f);
        Vec3 look = sp.getLookAngle();
        ParticleOptions p = particle();
        switch (s.kind()) {
            case BEAM -> { line(w, p, sp.getEyePosition(), sp.getEyePosition().add(look.scale(s.range()))); hitAll(sp, s, power, around(sp, s.range(), 0.97)); }
            case CONE -> {
                for (int i = -2; i <= 2; i++) line(w, p, sp.getEyePosition(), sp.getEyePosition().add(look.yRot(i * 0.22f).scale(s.range())));
                hitAll(sp, s, power, around(sp, s.range(), 0.8));
            }
            case NOVA -> { ring(w, p, sp.position(), s.range()); hitAll(sp, s, power, around(sp, s.range(), -1)); }
            case TARGET -> {
                Vec3 at = aim(sp, s.range());
                ring(w, p, at, 4);
                w.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y + 0.5, at.z, 1, 0, 0, 0, 0);
                if (school.equals("lightning")) bolt(w, at);
                hitAll(sp, s, power, near(sp, at, 4.5));
            }
            case CHAIN -> {
                int jumps = 0;
                for (LivingEntity t : around(sp, s.range(), 0.3)) {
                    line(w, p, sp.getEyePosition(), t.getEyePosition());
                    if (school.equals("lightning")) bolt(w, t.position());
                    hit(sp, s, power, t);
                    if (++jumps >= 5) break;
                }
            }
            case DRAIN -> {
                for (LivingEntity t : around(sp, s.range(), 0.9)) { line(w, p, t.getEyePosition(), sp.getEyePosition()); hit(sp, s, power, t); sp.heal(power * 0.4f); }
            }
            case PULL -> {
                Vec3 at = aim(sp, s.range());
                ring(w, p, at, 6);
                for (LivingEntity t : near(sp, at, 7)) {
                    hit(sp, s, power, t);
                    t.setDeltaMovement(at.subtract(t.position()).normalize().scale(1.1).add(0, 0.2, 0));
                    t.hurtMarked = true;
                }
            }
            case DASH -> {
                sp.setDeltaMovement(look.x * 1.7, look.y + 0.4, look.z * 1.7);
                sp.hurtMarked = true;
                sp.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80));
                ring(w, p, sp.position(), 2);
                hitAll(sp, s, power, around(sp, 5, 0.5));
            }
            case BLINK -> {
                Vec3 to = aim(sp, s.range()).subtract(look.scale(1.2));
                ring(w, p, sp.position(), 2);
                if (w.noCollision(sp, sp.getBoundingBox().move(to.subtract(sp.position())))) sp.teleportTo(to.x, to.y, to.z);
                ring(w, p, to, 2);
            }
            case HEAL -> {
                for (Player ally : allies(sp, s.range())) {
                    ally.heal(power);
                    if (s.effect() != null) ally.addEffect(new MobEffectInstance(s.effect(), s.duration(), s.amp()));
                    ally.clearFire();
                    w.sendParticles(ParticleTypes.HEART, ally.getX(), ally.getY() + 2, ally.getZ(), 8, 0.5, 0.3, 0.5, 0);
                }
            }
            case SHIELD -> shield(sp, sp, power, s.duration(), false);
            case MIRROR -> shield(sp, sp, power, s.duration(), true);
            case DOME -> { ring(w, p, sp.position(), s.range()); for (Player ally : allies(sp, s.range())) shield(sp, ally, power, s.duration(), false); }
            case BUFF -> {
                for (Player ally : allies(sp, s.range())) {
                    if (s.effect() != null) ally.addEffect(new MobEffectInstance(s.effect(), s.duration(), s.amp()));
                    ring(w, p, ally.position(), 1.2);
                }
            }
        }
    }

    private void shield(ServerPlayer caster, Player target, float amount, int duration, boolean reflect) {
        var d = target.getPersistentData();
        d.putFloat("isekai_shield", amount);
        d.putLong("isekai_shield_until", target.level().getGameTime() + duration);
        d.putBoolean("isekai_reflect", reflect);
        ServerLevel w = caster.serverLevel();
        for (double y = 0; y <= 2.2; y += 0.45) ring(w, particle(), target.position().add(0, y, 0), 1.2);
    }

    private static List<Player> allies(ServerPlayer sp, int range) {
        return sp.serverLevel().getEntitiesOfClass(Player.class, sp.getBoundingBox().inflate(Math.max(range, 0.1)), Player::isAlive);
    }

    private static boolean enemy(ServerPlayer sp, LivingEntity e) {
        return e != sp && !(e instanceof Player) && !(e instanceof Npc) && e.isAlive();
    }

    private static List<LivingEntity> around(ServerPlayer sp, double range, double cone) {
        Vec3 look = sp.getLookAngle();
        return sp.serverLevel().getEntitiesOfClass(LivingEntity.class, sp.getBoundingBox().inflate(range), e ->
                enemy(sp, e) && e.distanceTo(sp) <= range && sp.hasLineOfSight(e)
                        && e.getBoundingBox().getCenter().subtract(sp.getEyePosition()).normalize().dot(look) >= cone);
    }

    private static List<LivingEntity> near(ServerPlayer sp, Vec3 at, double radius) {
        return sp.serverLevel().getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(at, at).inflate(radius), e -> enemy(sp, e));
    }

    private static Vec3 aim(ServerPlayer sp, int range) {
        Vec3 from = sp.getEyePosition(), to = from.add(sp.getLookAngle().scale(range));
        return sp.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, sp)).getLocation();
    }

    private void hitAll(ServerPlayer sp, Spell s, float power, List<LivingEntity> targets) {
        for (LivingEntity t : targets) hit(sp, s, power, t);
    }

    private void hit(ServerPlayer sp, Spell s, float power, LivingEntity t) {
        t.invulnerableTime = 0;
        t.hurt(sp.damageSources().indirectMagic(sp, sp), power);
        if (s.effect() != null) t.addEffect(new MobEffectInstance(s.effect(), s.duration(), s.amp()));
        if (school.equals("fire")) t.setSecondsOnFire(5);
        sp.serverLevel().sendParticles(particle(), t.getX(), t.getY() + 1, t.getZ(), 15, 0.3, 0.5, 0.3, 0.03);
    }

    private static void bolt(ServerLevel w, Vec3 at) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(w);
        if (bolt == null) return;
        bolt.setVisualOnly(true);
        bolt.moveTo(at);
        w.addFreshEntity(bolt);
    }

    private static void line(ServerLevel w, ParticleOptions p, Vec3 from, Vec3 to) {
        Vec3 dir = to.subtract(from);
        int steps = (int) (dir.length() * 3);
        for (int i = 3; i <= steps; i++) {
            Vec3 at = from.add(dir.scale((double) i / steps));
            w.sendParticles(p, at.x, at.y - 0.2, at.z, 2, 0.08, 0.08, 0.08, 0.01);
        }
    }

    private static void ring(ServerLevel w, ParticleOptions p, Vec3 c, double r) {
        for (int a = 0; a < 360; a += 10)
            w.sendParticles(p, c.x + Math.cos(Math.toRadians(a)) * r, c.y + 0.2, c.z + Math.sin(Math.toRadians(a)) * r, 2, 0.05, 0.1, 0.05, 0.01);
    }
}
