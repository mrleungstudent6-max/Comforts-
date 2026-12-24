package com.blamejared.crafttweaker.api.data.visitor;

import com.blamejared.crafttweaker.api.data.BoolData;
import com.blamejared.crafttweaker.api.data.ByteArrayData;
import com.blamejared.crafttweaker.api.data.ByteData;
import com.blamejared.crafttweaker.api.data.DoubleData;
import com.blamejared.crafttweaker.api.data.EmptyData;
import com.blamejared.crafttweaker.api.data.FloatData;
import com.blamejared.crafttweaker.api.data.IData;
import com.blamejared.crafttweaker.api.data.IntArrayData;
import com.blamejared.crafttweaker.api.data.IntData;
import com.blamejared.crafttweaker.api.data.ListData;
import com.blamejared.crafttweaker.api.data.LongArrayData;
import com.blamejared.crafttweaker.api.data.LongData;
import com.blamejared.crafttweaker.api.data.MapData;
import com.blamejared.crafttweaker.api.data.ShortData;
import com.blamejared.crafttweaker.api.data.StringData;
import com.blamejared.crafttweaker.api.data.converter.tag.TagToDataConverter;
import com.blamejared.crafttweaker.api.util.StringUtil;
import com.blamejared.crafttweaker.api.zencode.util.ZenKeywordUtil;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;

public enum DataToStringVisitor implements DataVisitor<String> {
    PLAIN(false),
    ESCAPE(true);
    
    private final boolean escapeString;
    
    DataToStringVisitor(boolean escapeString) {
        
        this.escapeString = escapeString;
    }
    
    public String visit(IData data) {
        
        return data.accept(this);
    }
    
    public String visitBool(BoolData data) {
        
        return Boolean.toString(data.asBool());
    }
    
    @Override
    public String visitByteArray(ByteArrayData data) {
        
        StringBuilder result = new StringBuilder();
        result.append("[");
        boolean first = true;
        for(byte value : data.getInternal().getAsByteArray()) {
            if(first) {
                first = false;
            } else {
                result.append(", ");
            }
            result.append(value);
        }
        result.append("]");
        return result.toString();
    }
    
    @Override
    public String visitByte(ByteData data) {
        
        return Byte.toString(data.getInternal().byteValue());
    }
    
    @Override
    public String visitDouble(DoubleData data) {
        
        return Double.toString(data.getInternal().doubleValue());
    }
    
    @Override
    public String visitFloat(FloatData data) {
        
        return Float.toString(data.getInternal().floatValue());
    }
    
    @Override
    public String visitIntArray(IntArrayData data) {
        
        StringBuilder result = new StringBuilder();
        result.append('[');
        boolean first = true;
        for(int value : data.getInternal().getAsIntArray()) {
            if(first) {
                first = false;
            } else {
                result.append(", ");
            }
            result.append(value);
        }
        result.append(']');
        return result.toString();
    }
    
    @Override
    public String visitInt(IntData data) {
        
        return Integer.toString(data.getInternal().intValue());
    }
    
    @Override
    public String visitList(ListData data) {
        
        StringBuilder output = new StringBuilder();
        output.append('[');
        boolean first = true;
        for(Tag inbt : data.getInternal()) {
            if(first) {
                first = false;
            } else {
                output.append(", ");
            }
            output.append(TagToDataConverter.convert(inbt).asString());
        }
        output.append(']');
        return output.toString();
    }
    
    
    @Override
    public String visitLongArray(LongArrayData data) {
        
        StringBuilder result = new StringBuilder();
        result.append('[');
        boolean first = true;
        for(long value : data.getInternal().getAsLongArray()) {
            if(first) {
                first = false;
            } else {
                result.append(", ");
            }
            result.append(value);
        }
        result.append(']');
        return result.toString();
    }
    
    @Override
    public String visitLong(LongData data) {
        
        return Long.toString(data.getInternal().longValue());
    }
    
    @Override
    public String visitMap(MapData data) {
        
        StringBuilder result = new StringBuilder();
        result.append('{');
        boolean first = true;
        for(String key : data.getInternal().keySet()) {
            IData value = data.getAt(key);
            if(first) {
                first = false;
            } else {
                result.append(", ");
            }
            
            if(isValidIdentifier(key)) {
                result.append(ZenKeywordUtil.sanitize(key));
            } else {
                result.append("\"").append(ZenKeywordUtil.sanitize(key)).append("\"");
            }
            
            result.append(": ");
            result.append(value.asString());
        }
        result.append('}');
        return result.toString();
        
    }
    
    @Override
    public String visitShort(ShortData data) {
        
        return Short.toString(data.getInternal().shortValue());
    }
    
    @Override
    public String visitString(StringData data) {
    
        String internalString = data.getInternal().value();
        return escapeString ? StringUtil.quoteAndEscape(internalString) : internalString;
    }
    
    @Override
    public String visitEmpty(EmptyData data) {
        
        return "";
    }
    
    
    private boolean isValidIdentifier(String str) {
        
        if(!Character.isJavaIdentifierStart(str.charAt(0))) {
            return false;
        }
        
        for(int i = 1; i < str.length(); i++) {
            if(!Character.isJavaIdentifierPart(str.charAt(i))) {
                return false;
            }
        }
        
        return true;
    }
    
}
