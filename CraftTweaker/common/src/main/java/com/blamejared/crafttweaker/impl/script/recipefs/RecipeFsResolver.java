package com.blamejared.crafttweaker.impl.script.recipefs;

import com.blamejared.crafttweaker.impl.script.SyncedScript;

import java.io.IOException;

@FunctionalInterface
interface RecipeFsResolver {
    
    @FunctionalInterface
    interface Bound {
        
        SyncedScript resolve() throws IOException;
        
        default String resolveContents() throws IOException {
            
            return this.resolve().content();
        }
        
    }
    
    SyncedScript resolve(final RecipePath path) throws IOException;
    
    default String resolveContents(final RecipePath path) throws IOException {
        
        return this.resolve(path).content();
    }
    
    default Bound bind(final RecipePath path) {
        
        return () -> this.resolve(path);
    }
    
}
