package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.data.gun.ProjectileBeltTracer;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProjectilePresentationInput {
   @NotNull
   private final ResolvedProjectileProfile template;
   @NotNull
   private final ProjectilePresentationPurpose purpose;
   @Nullable
   private final ProjectileBeltTracer tracer;
   private final float renderScale;

   public ProjectilePresentationInput(
      @NotNull ResolvedProjectileProfile template, @NotNull ProjectilePresentationPurpose purpose, @Nullable ProjectileBeltTracer tracer, float renderScale
   ) {
      Intrinsics.checkNotNullParameter(template, "template");
      Intrinsics.checkNotNullParameter(purpose, "purpose");
      super();
      this.template = template;
      this.purpose = purpose;
      this.tracer = tracer;
      this.renderScale = renderScale;
   }

   @NotNull
   public final ResolvedProjectileProfile getTemplate() {
      return this.template;
   }

   @NotNull
   public final ProjectilePresentationPurpose getPurpose() {
      return this.purpose;
   }

   @Nullable
   public final ProjectileBeltTracer getTracer() {
      return this.tracer;
   }

   public final float getRenderScale() {
      return this.renderScale;
   }

   @NotNull
   public final ResolvedProjectileProfile component1() {
      return this.template;
   }

   @NotNull
   public final ProjectilePresentationPurpose component2() {
      return this.purpose;
   }

   @Nullable
   public final ProjectileBeltTracer component3() {
      return this.tracer;
   }

   public final float component4() {
      return this.renderScale;
   }

   @NotNull
   public final ProjectilePresentationInput copy(
      @NotNull ResolvedProjectileProfile template, @NotNull ProjectilePresentationPurpose purpose, @Nullable ProjectileBeltTracer tracer, float renderScale
   ) {
      Intrinsics.checkNotNullParameter(template, "template");
      Intrinsics.checkNotNullParameter(purpose, "purpose");
      return new ProjectilePresentationInput(template, purpose, tracer, renderScale);
   }

   // $VF: synthetic method
   public static ProjectilePresentationInput copy$default(
      ProjectilePresentationInput var0,
      ResolvedProjectileProfile var1,
      ProjectilePresentationPurpose var2,
      ProjectileBeltTracer var3,
      float var4,
      int var5,
      Object var6
   ) {
      if ((var5 & 1) != 0) {
         var1 = var0.template;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.purpose;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.tracer;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.renderScale;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "ProjectilePresentationInput(template="
         + this.template
         + ", purpose="
         + this.purpose
         + ", tracer="
         + this.tracer
         + ", renderScale="
         + this.renderScale
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.template.hashCode();
      result = result * 31 + this.purpose.hashCode();
      result = result * 31 + (this.tracer == null ? 0 : this.tracer.hashCode());
      return result * 31 + Float.hashCode(this.renderScale);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProjectilePresentationInput var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.template, var2.template)) {
         return false;
      } else if (this.purpose != var2.purpose) {
         return false;
      } else {
         return this.tracer != var2.tracer ? false : Float.compare(this.renderScale, var2.renderScale) == 0;
      }
   }
}
