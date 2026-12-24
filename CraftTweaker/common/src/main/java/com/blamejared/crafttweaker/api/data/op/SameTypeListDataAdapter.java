package com.blamejared.crafttweaker.api.data.op;

import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ByteArrayTag;
import com.blamejared.crafttweaker.api.data.IData;
import com.blamejared.crafttweaker.api.util.GenericUtil;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.Tag;

import java.util.function.Supplier;

final class SameTypeListDataAdapter<T extends IData> implements ListDataAdapter {
    private final IData.Type type;
    private final T data;
    
    private SameTypeListDataAdapter(final IData.Type type, final Supplier<T> creator) {
        this.type = type;
        this.data = creator.get();
    }
    
    static <T extends IData> SameTypeListDataAdapter<T> list(final IData data) {
        final IData.Type type = typeFromCollectionType(data);
        return new SameTypeListDataAdapter<>(type, () -> GenericUtil.uncheck(data.copyInternal()));
    }
    
    static <T extends IData> SameTypeListDataAdapter<T> element(final IData data, final Supplier<T> creator) {
        final SameTypeListDataAdapter<T> adapter = new SameTypeListDataAdapter<>(data.getType(), creator);
        return GenericUtil.uncheck(adapter.apply(data));
    }
    
    private static byte elementType(final CollectionTag tag) {
        
        return switch(tag) {
            case ByteArrayTag ignored -> Tag.TAG_BYTE;
            case IntArrayTag ignored -> Tag.TAG_INT;
            case LongArrayTag ignored -> Tag.TAG_LONG;
            // Lists can contain different types, but they are only created by this adapter if the types match
            case ListTag list -> list.isEmpty() ? Tag.TAG_END : list.getFirst().getId();
        };
    }
    
    private static IData.Type typeFromCollectionType(final IData data) {
        final byte elementType = elementType(GenericUtil.uncheck(data.getInternal()));
        return switch(elementType) {
            case Tag.TAG_END -> IData.Type.EMPTY;
            case Tag.TAG_BYTE -> IData.Type.BYTE;
            case Tag.TAG_SHORT -> IData.Type.SHORT;
            case Tag.TAG_INT -> IData.Type.INT;
            case Tag.TAG_LONG -> IData.Type.LONG;
            case Tag.TAG_FLOAT -> IData.Type.FLOAT;
            case Tag.TAG_DOUBLE -> IData.Type.DOUBLE;
            case Tag.TAG_BYTE_ARRAY -> IData.Type.BYTE_ARRAY;
            case Tag.TAG_STRING -> IData.Type.STRING;
            case Tag.TAG_LIST -> IData.Type.LIST;
            case Tag.TAG_COMPOUND -> IData.Type.MAP;
            case Tag.TAG_INT_ARRAY -> IData.Type.INT_ARRAY;
            case Tag.TAG_LONG_ARRAY -> IData.Type.LONG_ARRAY;
            default -> throw new IllegalStateException("Unexpected value: " + elementType);
        };
    }
    
    @Override
    public IData finish() {
        
        return this.data;
    }
    
    @Override
    public ListDataAdapter apply(final IData data) {
        
        if (data.getType() == this.type) {
            final CollectionTag tag = GenericUtil.uncheck(this.data.getInternal());
            tag.addTag(tag.size(), data.getInternal());
            return this;
        }
        
        final AnyTypeListDataAdapter adapter = AnyTypeListDataAdapter.list(this.finish());
        return adapter.apply(data);
    }
    
    @Override
    public String toString() {
        
        return "ListDataAdapter[%s/%s]".formatted(this.type, this.data);
    }
}
