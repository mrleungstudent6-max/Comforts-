package com.blamejared.crafttweaker.impl.script;

import com.blamejared.crafttweaker.CraftTweakerCommon;
import com.blamejared.crafttweaker.impl.network.packet.ClientBoundScriptsPacket;
import com.blamejared.crafttweaker.platform.Services;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Sends the scripts that the server ran to the clients.
 *
 * <p>Recipes are no longer synchronized to clients by the game, so scripts have their own packets. The scripts are
 * compressed together and split in parts, because the size of a packet is limited.</p>
 */
public final class ScriptSynchronizer {
    
    private static final int PART_SIZE = 512 * 1024;
    /** Upper limit for the decompressed scripts, so a malicious server cannot fill the memory of a client. */
    private static final int MAX_DECOMPRESSED_SIZE = 64 * 1024 * 1024;
    
    private static volatile List<ClientBoundScriptsPacket> packets = List.of();
    private static byte[][] received = new byte[0][];
    
    private ScriptSynchronizer() {}
    
    /**
     * Sets the scripts that players receive from now on.
     */
    public static void scripts(final Collection<SyncedScript> scripts) {
        
        packets = scripts.isEmpty() ? List.of() : split(encode(scripts));
    }
    
    public static void sendTo(final ServerPlayer player) {
        
        packets.forEach(packet -> Services.NETWORK.sendPacket(player, packet));
    }
    
    /**
     * Handles a part that a client received, and runs the scripts when all the parts are there.
     */
    public static void receive(final ClientBoundScriptsPacket packet) {
        
        if(packet.total() <= 0 || packet.total() > MAX_DECOMPRESSED_SIZE / PART_SIZE || packet.index() < 0 || packet.index() >= packet.total()) {
            CraftTweakerCommon.logger().error("Received invalid script part {} of {}", packet.index(), packet.total());
            return;
        }
        if(packet.index() == 0) {
            received = new byte[packet.total()][];
        }
        if(received.length != packet.total()) {
            CraftTweakerCommon.logger().error("Received an unexpected script part {} of {}", packet.index(), packet.total());
            return;
        }
        received[packet.index()] = packet.data();
        if(Arrays.stream(received).anyMatch(it -> it == null)) {
            return;
        }
        final byte[][] parts = received;
        received = new byte[0][];
        try {
            ClientScriptLoader.load(decode(parts));
        } catch(final Exception e) {
            CraftTweakerCommon.logger().error("Unable to read the scripts sent by the server", e);
        }
    }
    
    static byte[] encode(final Collection<SyncedScript> scripts) {
        
        final ByteBuf buffer = Unpooled.buffer();
        try(final ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            final FriendlyByteBuf friendly = new FriendlyByteBuf(buffer);
            friendly.writeVarInt(scripts.size());
            scripts.forEach(script -> SyncedScript.STREAM_CODEC.encode(friendly, script));
            try(final GZIPOutputStream gzip = new GZIPOutputStream(out)) {
                buffer.readBytes(gzip, buffer.readableBytes());
            }
            return out.toByteArray();
        } catch(final IOException e) {
            throw new IllegalStateException("Unable to compress scripts", e);
        } finally {
            buffer.release();
        }
    }
    
    static List<SyncedScript> decode(final byte[]... parts) throws IOException {
        
        final ByteArrayOutputStream joined = new ByteArrayOutputStream();
        for(final byte[] part : parts) {
            joined.write(part);
        }
        final byte[] data;
        try(final GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(joined.toByteArray()))) {
            data = gzip.readNBytes(MAX_DECOMPRESSED_SIZE + 1);
        }
        if(data.length > MAX_DECOMPRESSED_SIZE) {
            throw new IOException("Scripts are too big");
        }
        final FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
        final int count = buffer.readVarInt();
        final List<SyncedScript> scripts = new ArrayList<>();
        for(int i = 0; i < count; i++) {
            scripts.add(SyncedScript.STREAM_CODEC.decode(buffer));
        }
        return scripts;
    }
    
    private static List<ClientBoundScriptsPacket> split(final byte[] data) {
        
        final int total = Math.max(1, (data.length + PART_SIZE - 1) / PART_SIZE);
        final List<ClientBoundScriptsPacket> parts = new ArrayList<>(total);
        for(int i = 0; i < total; i++) {
            parts.add(new ClientBoundScriptsPacket(i, total, Arrays.copyOfRange(data, i * PART_SIZE, Math.min(data.length, (i + 1) * PART_SIZE))));
        }
        return List.copyOf(parts);
    }
    
}
