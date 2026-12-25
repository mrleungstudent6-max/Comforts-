package com.flanks255.simplylight.network;

import com.flanks255.simplylight.gui.EdgeEditorGUI;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class ClientPacketStuff {
    public static void OpenEdgeEditorPacket(OpenEdgeEditorPacket message) {
        Minecraft.getInstance().setScreen(new EdgeEditorGUI(message.target(), message.initialState()));
    }

    public static void sendToServer(CustomPacketPayload packet) {
        Minecraft.getInstance().getConnection().send(new ServerboundCustomPayloadPacket(packet));
    }
}
