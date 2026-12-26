package com.isekai.monstros;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.HashMap;
import java.util.Map;

public class IsekaiMonster extends Monster implements GeoEntity {
    record Def(String voice, int xp, MobEffect effect, boolean ranged, boolean leap) {}
    private static final Map<String, Def> DEFS = new HashMap<>();
    static {
        DEFS.put("goblin", new Def("goblin", 12, null, false, false));
        DEFS.put("arcane_slime", new Def("slime", 10, MobEffects.MOVEMENT_SLOWDOWN, false, false));
        DEFS.put("cave_bat", new Def("insect", 11, null, false, true));
        DEFS.put("kobold", new Def("goblin", 12, null, false, false));
        DEFS.put("goblin_shaman", new Def("goblin", 18, MobEffects.WEAKNESS, true, false));
        DEFS.put("skeleton_warrior", new Def("undead", 16, null, false, false));
        DEFS.put("hell_wolf", new Def("beast", 18, null, false, true));
        DEFS.put("crystal_spider", new Def("insect", 22, MobEffects.POISON, false, true));
        DEFS.put("orc_warrior", new Def("beast", 26, null, false, false));
        DEFS.put("zombie_mummy", new Def("undead", 24, MobEffects.HUNGER, false, false));
        DEFS.put("lizardman", new Def("beast", 25, null, false, false));
        DEFS.put("venom_spider", new Def("insect", 24, MobEffects.POISON, false, true));
        DEFS.put("toxic_slime", new Def("slime", 20, MobEffects.POISON, false, false));
        DEFS.put("harpy", new Def("ghost", 26, null, false, true));
        DEFS.put("wraith", new Def("ghost", 30, MobEffects.DARKNESS, false, false));
        DEFS.put("dark_mage", new Def("mage", 38, MobEffects.BLINDNESS, true, false));
        DEFS.put("frost_wolf", new Def("beast", 32, MobEffects.MOVEMENT_SLOWDOWN, false, true));
        DEFS.put("ice_golem", new Def("golem", 50, MobEffects.MOVEMENT_SLOWDOWN, false, false));
        DEFS.put("minotaur", new Def("beast", 48, null, false, false));
        DEFS.put("gargoyle", new Def("golem", 36, null, false, true));
        DEFS.put("cursed_knight", new Def("undead", 45, null, false, false));
        DEFS.put("lava_golem", new Def("golem", 65, null, false, false));
        DEFS.put("imp", new Def("goblin", 35, MobEffects.WITHER, true, false));
        DEFS.put("necromancer", new Def("mage", 55, MobEffects.WITHER, true, false));
        DEFS.put("troll", new Def("beast", 60, MobEffects.CONFUSION, false, false));
        DEFS.put("shadow_assassin", new Def("mage", 52, MobEffects.BLINDNESS, false, true));
        DEFS.put("treant", new Def("golem", 58, MobEffects.POISON, false, false));
        DEFS.put("magma_slime", new Def("slime", 30, null, false, false));
        DEFS.put("demon_knight", new Def("demon", 75, MobEffects.WITHER, false, false));
        DEFS.put("lich", new Def("mage", 80, MobEffects.WITHER, true, false));
        DEFS.put("abyss_dragon", new Def("dragon", 120, MobEffects.WITHER, true, false));
        DEFS.put("baby_dragon", new Def("dragon", 70, null, false, true));
        DEFS.put("abyss_spider", new Def("insect", 65, MobEffects.WITHER, false, true));
        DEFS.put("crystal_golem", new Def("golem", 85, null, false, false));
        DEFS.put("demon_lord", new Def("demon", 800, MobEffects.WITHER, false, false));
    }
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation DEATH = RawAnimation.begin().thenPlayAndHold("death");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public IsekaiMonster(EntityType<? extends IsekaiMonster> type, Level level) {
        super(type, level);
        xpReward = def().xp() / 4 + 3;
        getPersistentData().putInt("isekai_xp", def().xp());
    }

    private Def def() { return DEFS.get(ForgeRegistries.ENTITY_TYPES.getKey(getType()).getPath()); }

    public static AttributeSupplier.Builder stats(double hp, double dmg, double speed, double armor) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, hp).add(Attributes.ATTACK_DAMAGE, dmg)
                .add(Attributes.MOVEMENT_SPEED, speed).add(Attributes.ARMOR, armor)
                .add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        if (def().leap()) goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.4f));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8f));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) { return 0f; }

    private SoundEvent voice(String action) {
        return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(MonsterMod.ID, def().voice() + "_" + action));
    }
    @Override
    protected SoundEvent getAmbientSound() { return voice("ambient"); }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return voice("hurt"); }
    @Override
    protected SoundEvent getDeathSound() { return voice("death"); }

    protected void attackAnimation() {
        triggerAnim("action", random.nextBoolean() ? "attack" : "attack2");
        playSound(voice("attack"), 1f, 0.9f + random.nextFloat() * 0.2f);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        attackAnimation();
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity t && def().effect() != null)
            t.addEffect(new MobEffectInstance(def().effect(), 80));
        return hit;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = getTarget();
        if (def().ranged() && target != null && tickCount % 55 == 0 && distanceTo(target) < 18 && hasLineOfSight(target)) {
            attackAnimation();
            var from = getEyePosition();
            var dir = target.getEyePosition().subtract(from);
            for (double i = 0; i <= 1; i += 0.06) {
                var at = from.add(dir.scale(i));
                ((ServerLevel) level()).sendParticles(ParticleTypes.WITCH, at.x, at.y, at.z, 2, 0.05, 0.05, 0.05, 0);
            }
            target.hurt(damageSources().indirectMagic(this, this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
            if (def().effect() != null) target.addEffect(new MobEffectInstance(def().effect(), 60));
        }
    }

    protected int deathLength() { return 30; }

    @Override
    protected void tickDeath() {
        if (++deathTime >= deathLength() && !level().isClientSide && !isRemoved()) {
            level().broadcastEntityEvent(this, (byte) 60);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "base", 5, state ->
                state.setAndContinue(isDeadOrDying() ? DEATH : state.isMoving() ? WALK : IDLE)));
        AnimationController<IsekaiMonster> action = new AnimationController<>(this, "action", 3, state -> PlayState.STOP);
        for (String name : new String[]{"attack", "attack2", "fire", "slam", "summon", "meteor", "enrage"})
            action.triggerableAnim(name, RawAnimation.begin().thenPlay(name));
        controllers.add(action);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
