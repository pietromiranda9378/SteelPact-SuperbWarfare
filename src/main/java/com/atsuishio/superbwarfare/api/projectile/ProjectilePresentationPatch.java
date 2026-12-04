package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.data.projectile.ProjectileTrailMode;
import com.google.gson.JsonObject;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class ProjectilePresentationPatch {
   @NotNull
   private final ProjectileTrailMode trailMode;
   private final float renderScale;
   private final JsonObject extensionData;

   public ProjectilePresentationPatch(@NotNull ProjectileTrailMode trailMode, float renderScale, @NotNull JsonObject extensions) {
      Intrinsics.checkNotNullParameter(trailMode, "trailMode");
      Intrinsics.checkNotNullParameter(extensions, "extensions");
      super();
      this.trailMode = trailMode;
      this.renderScale = renderScale;
      this.extensionData = extensions.deepCopy();
      float var4 = this.renderScale;
      if (Float.isInfinite(var4) || Float.isNaN(var4) || !(this.renderScale > 0.0F)) {
         int $i$a$_require_ProjectilePresentationPatch$1 = 0;
         String var6 = "Render scale must be finite and positive";
         throw new IllegalArgumentException(var6.toString());
      }
   }

   @NotNull
   public final ProjectileTrailMode getTrailMode() {
      return this.trailMode;
   }

   public final float getRenderScale() {
      return this.renderScale;
   }

   @NotNull
   public final JsonObject extensions() {
      JsonObject var10000 = this.extensionData.deepCopy();
      Intrinsics.checkNotNullExpressionValue(var10000, "deepCopy(...)");
      return var10000;
   }
}
