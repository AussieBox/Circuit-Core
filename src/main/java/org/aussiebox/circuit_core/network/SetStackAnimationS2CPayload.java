package org.aussiebox.circuit_core.network;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtSizeTracker;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;
import org.aussiebox.circuit_core.CircuitCore;
import org.aussiebox.circuit_core.util.Hand;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public record SetStackAnimationS2CPayload(UUID playerUUID, Identifier controller, Identifier animation, Optional<ItemStack> stack, Hand hand) implements CustomPayload {
    public static final Id<SetStackAnimationS2CPayload> ID = new Id<>(CircuitCore.id("set_stack_animation"));
    public static final PacketCodec<RegistryByteBuf, SetStackAnimationS2CPayload> CODEC = PacketCodec.tuple(
            Uuids.PACKET_CODEC, SetStackAnimationS2CPayload::playerUUID,
            Identifier.PACKET_CODEC, SetStackAnimationS2CPayload::controller,
            Identifier.PACKET_CODEC, SetStackAnimationS2CPayload::animation,
            PacketCodecs.optional(ItemStack.PACKET_CODEC), SetStackAnimationS2CPayload::stack,
            //? <26.4
            //PacketCodecs.codec(Hand.CODEC), SetStackAnimationS2CPayload::hand,
            //? 26.4
            PacketCodecs.codec(Hand.CODEC, NbtSizeTracker::ofUnlimitedBytes), SetStackAnimationS2CPayload::hand,
            SetStackAnimationS2CPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() { return ID; }
}
