package com.flanks255.simplylight.network;

import com.flanks255.simplylight.SimplyLightCommon;
import com.flanks255.simplylight.blocks.EdgeLight;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.SimpleChannel;

public class SLNetwork {
    public static final ResourceLocation name = SimplyLightCommon.SLRes("network");
    public static SimpleChannel register() {
        final SimpleChannel network = ChannelBuilder.named(name).networkProtocolVersion(1).simpleChannel();

        network.messageBuilder(OpenEdgeEditorPacket.class).codec(OpenEdgeEditorPacket.STREAM_CODEC).consumerNetworkThread((packet, ctx) -> { ctx.enqueueWork(() -> ClientPacketStuff.OpenEdgeEditorPacket(packet)); ctx.setPacketHandled(true); }).add();
        network.messageBuilder(UpdateEdgeLightPacket.class).codec(UpdateEdgeLightPacket.STREAM_CODEC).consumerNetworkThread((packet, ctx) -> { ctx.enqueueWork(() -> EdgeLight.updateShape(ctx.getSender(), packet.pos(), packet.state())); ctx.setPacketHandled(true); }).add();
        network.build();

        return network;
    }

}
