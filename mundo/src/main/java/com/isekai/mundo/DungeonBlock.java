package com.isekai.mundo;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class DungeonBlock extends Block {
    private final String role;

    public DungeonBlock(String role, Properties p) { super(p); this.role = role; }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer p) {
            switch (role) {
                case "gate_core" -> Dungeon.gateMenu(p);
                case "descent_seal" -> Dungeon.descend(p, pos);
                case "return_crystal" -> Dungeon.leave(p);
                default -> Dungeon.challenge(p, pos);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
