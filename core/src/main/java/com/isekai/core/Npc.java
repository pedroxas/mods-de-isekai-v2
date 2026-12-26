package com.isekai.core;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.damagesource.DamageSource;

public class Npc extends PathfinderMob {
    public Npc(EntityType<? extends Npc> type, Level level) {
        super(type, level);
        setCustomName(type.getDescription());
    }

    private String role() { return getType().getDescriptionId().substring(getType().getDescriptionId().lastIndexOf('.') + 1); }

    @Override
    protected void registerGoals() {
        String role = getType().getDescriptionId();
        goalSelector.addGoal(0, new FloatGoal(this));
        if (role.endsWith("guard")) {
            goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
            targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Monster.class, true));
        }
        if (role.endsWith("citizen") || role.endsWith("guard")) {
            goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 0.6));
            goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.5));
        }
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8f));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        updateSwingTime();
        super.aiStep();
        if (!level().isClientSide && !hasRestriction()) restrictTo(blockPosition(), 14);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer p) {
            switch (role()) {
                case "guild_master", "receptionist" -> Progress.quests(p, 0);
                case "blacksmith", "merchant" -> Progress.shop(p, role());
                case "guard" -> p.sendSystemMessage(Component.literal("§7[Guarda] O portão da masmorra fica ao norte do reino. Cuidado lá embaixo."));
                default -> p.sendSystemMessage(Component.literal("§7[Cidadão] " + new String[]{
                        "Dizem que o Lorde Demônio dorme no andar 50.", "A guilda paga bem por monstros caçados.",
                        "Quanto mais fundo, mais fortes eles ficam.", "Você não é deste mundo, não é?"}[random.nextInt(4)]));
            }
            playSound(net.minecraft.sounds.SoundEvents.VILLAGER_AMBIENT, 1f, 1f);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof Player p && !p.isCreative()) return false;
        return super.hurt(source, amount * 0.3f);
    }

    @Override
    public boolean removeWhenFarAway(double d) { return false; }
}
