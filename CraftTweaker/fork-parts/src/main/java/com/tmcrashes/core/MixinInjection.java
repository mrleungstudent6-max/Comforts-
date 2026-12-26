package com.tmcrashes.core;

import java.util.Objects;

public final class MixinInjection {
   private final String modId;
   private final String mixinClass;
   private final String handler;
   private final String kind;
   private final String targetClass;
   private final String targetMethod;
   private final String targetDesc;
   private final String at;
   private final boolean cancellable;

   public MixinInjection(String modId, String mixinClass, String handler, String kind, String targetClass, String targetMethod, String at, boolean cancellable) {
      this(modId, mixinClass, handler, kind, targetClass, targetMethod, "", at, cancellable);
   }

   public MixinInjection(
      String modId, String mixinClass, String handler, String kind, String targetClass, String targetMethod, String targetDesc, String at, boolean cancellable
   ) {
      this.modId = modId;
      this.mixinClass = mixinClass;
      this.handler = handler;
      this.kind = kind;
      this.targetClass = targetClass;
      this.targetMethod = targetMethod;
      this.targetDesc = targetDesc;
      this.at = at;
      this.cancellable = cancellable;
   }

   public String modId() {
      return this.modId;
   }

   public String mixinClass() {
      return this.mixinClass;
   }

   public String handler() {
      return this.handler;
   }

   public String kind() {
      return this.kind;
   }

   public String targetClass() {
      return this.targetClass;
   }

   public String targetMethod() {
      return this.targetMethod;
   }

   public String targetDesc() {
      return this.targetDesc;
   }

   public String at() {
      return this.at;
   }

   public boolean cancellable() {
      return this.cancellable;
   }

   public String targetKey() {
      return this.targetClass + "#" + this.targetMethod;
   }

   public String describe() {
      return this.modId + ": @" + this.kind + (this.cancellable ? "(cancellable)" : "") + " at " + this.at + "  [" + this.mixinClass + "." + this.handler + "]";
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         if (!(o instanceof MixinInjection)) {
            return false;
         }

         MixinInjection m = (MixinInjection)o;
         return this.cancellable == m.cancellable
               && Objects.equals(this.modId, m.modId)
               && Objects.equals(this.mixinClass, m.mixinClass)
               && Objects.equals(this.handler, m.handler)
               && Objects.equals(this.kind, m.kind)
               && Objects.equals(this.targetClass, m.targetClass)
               && Objects.equals(this.targetMethod, m.targetMethod)
               && Objects.equals(this.targetDesc, m.targetDesc)
               && Objects.equals(this.at, m.at);
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.modId, this.mixinClass, this.handler, this.kind, this.targetClass, this.targetMethod, this.targetDesc, this.at, this.cancellable);
   }

   @Override
   public String toString() {
      return this.describe();
   }
}
