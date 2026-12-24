package com.blamejared.crafttweaker.natives.predicate;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.advancements.predicates.entity.EntitySubPredicate;

@ZenRegister
@Document("vanilla/api/predicate/EntitySubPredicate")
@NativeTypeRegistration(value = EntitySubPredicate.class, zenCodeName = "crafttweaker.api.predicate.EntitySubPredicate")
public final class ExpandEntitySubPredicate {
    
}
