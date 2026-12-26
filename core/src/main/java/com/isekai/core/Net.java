package com.isekai.core;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public class Net {
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(CoreMod.ID, "main"), () -> "1", "1"::equals, "1"::equals);

    public static void register() {
        CHANNEL.registerMessage(0, Open.class, Open::encode, Open::decode, Open::handle);
    }

    public record Open(CompoundTag tag) {
        static void encode(Open m, FriendlyByteBuf b) { b.writeNbt(m.tag); }
        static Open decode(FriendlyByteBuf b) { return new Open(b.readNbt()); }
        static void handle(Open m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.isekai.core.client.MenuScreen.open(m.tag)));
            ctx.get().setPacketHandled(true);
        }
    }
}
