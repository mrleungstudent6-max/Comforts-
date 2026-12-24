package com.blamejared.crafttweaker.platform.network;

import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import com.blamejared.crafttweaker.api.util.GenericUtil;
import com.blamejared.crafttweaker.impl.network.packet.ClientBoundPackets;
import com.blamejared.crafttweaker.impl.network.packet.CraftTweakerPacket;
import com.blamejared.crafttweaker.platform.services.INetworkHelper;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;

public class ForgeNetworkHelper implements INetworkHelper {
    
    private static Channel<CustomPacketPayload> channel;
    
    public static void init() {
        
        var flow = ChannelBuilder.named(CraftTweakerConstants.rl("main"))
                .networkProtocolVersion(CraftTweakerConstants.NETWORK_VERSION)
                .acceptedVersions(Channel.VersionTest.exact(CraftTweakerConstants.NETWORK_VERSION).or(Channel.VersionTest.ACCEPT_MISSING).or(Channel.VersionTest.ACCEPT_VANILLA))
                .payloadChannel()
                .play()
                .clientbound();
        for(ClientBoundPackets packet : ClientBoundPackets.values()) {
            flow = flow.addMain(packet.type(), packet.streamCodec(), (payload, context) -> payload.handle());
        }
        channel = GenericUtil.uncheck(flow.build());
    }
    
    @Override
    public <T extends CraftTweakerPacket> void sendPacket(ServerPlayer target, T packet) {
        
        // Players without CraftTweaker can still join
        if(channel.isRemotePresent(target.connection.getConnection())) {
            channel.send(packet, PacketDistributor.PLAYER.with(target));
        }
    }
    
}
