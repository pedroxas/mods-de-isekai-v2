package com.isekai.monstros;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Chefe: rajada de fogo, golpe sismico, invocacao, teleporte e (fase 2) chuva de meteoros. */
public class DemonLord extends IsekaiMonster {
    private final ServerBossEvent bar = new ServerBossEvent(getDisplayName(),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
    private final List<Vec3> meteors = new ArrayList<>();
    private int cooldown = 80, skill = -1, windup;
    private boolean enraged;

    public DemonLord(EntityType<? extends IsekaiMonster> type, Level level) {
        super(type, level);
        xpReward = 300;
    }

    private void cast(int s, String anim, int delay) {
        skill = s;
        windup = delay;
        triggerAnim("action", anim);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel world = (ServerLevel) level();
        bar.setProgress(getHealth() / getMaxHealth());
        LivingEntity target = getTarget();

        if (!enraged && getHealth() < getMaxHealth() / 2) {
            enraged = true;
            bar.setColor(BossEvent.BossBarColor.PURPLE);
            addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, -1, 1));
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, -1, 0));
            cast(-1, "enrage", 40);
            playSound(SoundEvents.ENDER_DRAGON_GROWL, 2f, 0.7f);
        }
        if (enraged && tickCount % 4 == 0)
            world.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1.5, getZ(), 4, 0.8, 1.2, 0.8, 0.02);

        if (windup > 0) {
            windup--;
            getNavigation().stop();
            world.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.2, getZ(), 6, 1.2, 0.1, 1.2, 0.02);
            if (windup == 0) release(world, target);
            return;
        }
        if (target == null || --cooldown > 0) return;
        cooldown = enraged ? 60 : 100;
        int s = random.nextInt(enraged ? 5 : 4);
        if (s == 0) cast(0, "fire", 20);
        else if (s == 1) cast(1, "slam", 18);
        else if (s == 2) cast(2, "summon", 30);
        else if (s == 3) cast(3, "attack2", 8);
        else {
            meteors.clear();
            for (Player p : world.players())
                if (!p.isCreative() && !p.isSpectator() && p.distanceTo(this) < 30)
                    for (int i = 0; i < 4; i++)
                        meteors.add(p.position().add(i == 0 ? 0 : random.nextInt(9) - 4, 0, i == 0 ? 0 : random.nextInt(9) - 4));
            cast(4, "meteor", 35);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // aviso no chao onde os meteoros vao cair
        if (!level().isClientSide && skill == 4 && windup > 0 && tickCount % 3 == 0)
            for (Vec3 v : meteors)
                ((ServerLevel) level()).sendParticles(ParticleTypes.FLAME, v.x, v.y + 0.1, v.z, 12, 1.0, 0, 1.0, 0);
    }

    private void release(ServerLevel world, LivingEntity target) {
        int done = skill;
        skill = -1;
        if (done == 0 && target != null) {
            Vec3 aim = target.getEyePosition().subtract(getX(), getY() + 2.4, getZ()).normalize();
            for (int i = -3; i <= 3; i++) {
                Vec3 d = aim.yRot(i * 0.18f);
                SmallFireball ball = new SmallFireball(world, this, d.x, d.y, d.z);
                ball.setPos(getX() + d.x, getY() + 2.4, getZ() + d.z);
                world.addFreshEntity(ball);
            }
            playSound(SoundEvents.BLAZE_SHOOT, 2f, 0.6f);
        } else if (done == 1) {
            for (int a = 0; a < 360; a += 10)
                for (double r = 2; r <= 8; r += 2)
                    world.sendParticles(ParticleTypes.LAVA, getX() + Math.cos(Math.toRadians(a)) * r, getY() + 0.2,
                            getZ() + Math.sin(Math.toRadians(a)) * r, 1, 0, 0, 0, 0);
            for (Player p : world.players())
                if (p.distanceTo(this) < 8 && p.onGround()) {
                    p.hurt(damageSources().mobAttack(this), 14f);
                    p.push(0, 0.9, 0);
                    p.hurtMarked = true;
                }
            playSound(SoundEvents.GENERIC_EXPLODE, 2f, 0.7f);
        } else if (done == 2) {
            if (world.getEntitiesOfClass(IsekaiMonster.class, getBoundingBox().inflate(16)).size() < 9) {
                for (int i = -2; i <= 2; i++) {
                    Mob minion = (i == 0 ? MonsterMod.DEMON_KNIGHT : i % 2 == 0 ? MonsterMod.IMP : MonsterMod.HELL_WOLF).get().create(world);
                    if (minion == null) continue;
                    minion.moveTo(getX() + i * 1.5, getY(), getZ(), getYRot(), 0);
                    world.addFreshEntity(minion);
                    world.sendParticles(ParticleTypes.LARGE_SMOKE, minion.getX(), minion.getY() + 1, minion.getZ(), 25, 0.4, 0.8, 0.4, 0.02);
                }
            }
            playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 2f, 0.6f);
        } else if (done == 3 && target != null) {
            Vec3 back = target.position().subtract(target.getLookAngle().multiply(2.5, 0, 2.5));
            if (randomTeleport(back.x, target.getY(), back.z, true)) playSound(SoundEvents.ENDERMAN_TELEPORT, 2f, 0.6f);
            target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60));
        } else if (done == 4) {
            for (Vec3 v : meteors) {
                world.sendParticles(ParticleTypes.EXPLOSION_EMITTER, v.x, v.y + 0.5, v.z, 1, 0, 0, 0, 0);
                for (Player p : world.players())
                    if (p.position().distanceTo(v) < 2.2) { p.hurt(damageSources().indirectMagic(this, this), 12f); p.setSecondsOnFire(4); }
            }
            playSound(SoundEvents.GENERIC_EXPLODE, 2f, 0.5f);
            meteors.clear();
        }
    }

    @Override
    protected int deathLength() { return 70; }

    @Override
    public void setCustomName(net.minecraft.network.chat.Component name) { super.setCustomName(name); bar.setName(getDisplayName()); }
    @Override
    public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bar.addPlayer(p); }
    @Override
    public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bar.removePlayer(p); }
}
