package com.blamejared.crafttweaker.api.level;

import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedDataType;
import java.util.HashSet;
import java.util.List;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.data.IData;
import com.blamejared.crafttweaker.api.data.MapData;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;
import org.openzen.zencode.java.ZenCodeType;

import javax.annotation.Nonnull;

/**
 * Data that is saved and loaded with the world when it is saved and loaded from disk.
 *
 * <p>Saved Data is only on the server side, so you can only get it from a {@link net.minecraft.server.level.ServerLevel}.</p>
 *
 * @docParam this level.customData
 */
@ZenRegister
@Document("vanilla/api/world/CraftTweakerSavedData")
@ZenCodeType.Name("crafttweaker.api.world.CraftTweakerSavedData")
public class CraftTweakerSavedData extends SavedData {
    
    private MapData data;
    
    public CraftTweakerSavedData() {
        
        this.data = new MapData();
    }
    
    public CraftTweakerSavedData(@Nonnull MapData data) {
        
        this.data = data;
    }
    
    public static final Codec<CraftTweakerSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            CompoundTag.CODEC.optionalFieldOf("data", new CompoundTag()).forGetter(it -> it.data.getInternal()),
            Codec.STRING.listOf().optionalFieldOf("booleanKeys", List.of()).forGetter(it -> List.copyOf(it.data.boolDataKeys()))
    ).apply(instance, (data, booleanKeys) -> new CraftTweakerSavedData(new MapData(data.copy(), new HashSet<>(booleanKeys)))));
    
    public static final SavedDataType<CraftTweakerSavedData> TYPE = new SavedDataType<>(CraftTweakerConstants.rl("saved_data"), CraftTweakerSavedData::new, CODEC, DataFixTypes.OPTIONS);
    
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("data")
    public IData getData() {
        
        return data;
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Setter("data")
    public void setData(MapData data) {
        
        this.data = data;
    }
    
    @ZenCodeType.Method
    public void updateData(IData data) {
        
        this.data = (MapData) this.data.merge(data);
    }
    
    @Override
    public boolean isDirty() {
        
        return true;
    }
    
}
