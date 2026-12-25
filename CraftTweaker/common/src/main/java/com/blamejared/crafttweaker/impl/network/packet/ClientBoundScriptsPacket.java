package com.blamejared.crafttweaker.impl.network.packet;

import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import com.blamejared.crafttweaker.impl.script.ScriptSynchronizer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ClientBoundScriptsPacket(int index, int total, byte[] data) implements CraftTweakerPacket {
    
    public static final ResourceLocation ID = CraftTweakerConstants.rl("scripts");
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientBoundScriptsPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            ClientBoundScriptsPacket::index,
            ByteBufCodecs.VAR_INT,
            ClientBoundScriptsPacket::total,
            ByteBufCodecs.BYTE_ARRAY,
            ClientBoundScriptsPacket::data,
            ClientBoundScriptsPacket::new
    );
    
    @Override
    public void handle() {
        
        ScriptSynchronizer.receive(this);
    }
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        
        return ClientBoundPackets.SCRIPTS.type();
    }
    
}
