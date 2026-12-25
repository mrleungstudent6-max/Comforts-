package com.tmcrashes.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

public final class MixinRefmap {
   public static final MixinRefmap EMPTY = new MixinRefmap(Collections.emptyMap());
   private final Map<String, Map<String, String>> mappings;

   private MixinRefmap(Map<String, Map<String, String>> mappings) {
      this.mappings = mappings;
   }

   public static MixinRefmap parse(String json) {
      JsonObject root = new JsonParser().parse(json).getAsJsonObject();
      if (root.has("mappings") && root.get("mappings").isJsonObject()) {
         Map<String, Map<String, String>> out = new HashMap<>();

         for (Entry<String, JsonElement> cls : root.getAsJsonObject("mappings").entrySet()) {
            Map<String, String> refs = new HashMap<>();

            for (Entry<String, JsonElement> ref : cls.getValue().getAsJsonObject().entrySet()) {
               refs.put(ref.getKey(), ref.getValue().getAsString());
            }

            out.put(cls.getKey(), refs);
         }

         return new MixinRefmap(out);
      } else {
         return EMPTY;
      }
   }

   public String resolve(String mixinClass, String reference) {
      Map<String, String> refs = this.mappings.get(mixinClass);
      String mapped = refs == null ? null : refs.get(reference);
      return mapped == null ? reference : mapped;
   }
}
