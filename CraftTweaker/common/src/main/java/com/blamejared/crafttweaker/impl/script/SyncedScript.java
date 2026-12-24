package com.blamejared.crafttweaker.impl.script;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * A script file that was run by the server and that has to be run on the clients as well.
 *
 * @param fileName The name of the file, relative to the script root, with '/' as a separator.
 * @param content  The content of the file.
 */
public record SyncedScript(String fileName, String content) {
    
    public static final StreamCodec<FriendlyByteBuf, SyncedScript> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            SyncedScript::fileName,
            // Strings have a size limit, raw bytes do not
            ByteBufCodecs.BYTE_ARRAY.map(it -> new String(it, java.nio.charset.StandardCharsets.UTF_8), it -> it.getBytes(java.nio.charset.StandardCharsets.UTF_8)),
            SyncedScript::content,
            SyncedScript::new
    );
    
}
