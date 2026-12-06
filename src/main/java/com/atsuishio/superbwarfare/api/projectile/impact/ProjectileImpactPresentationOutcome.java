package com.atsuishio.superbwarfare.api.projectile.impact;

public enum ProjectileImpactPresentationOutcome {
   DEFAULT,
   NON_PENETRATION,
   RICOCHET,
   PENETRATION;

   // $VF: synthetic method
   private static ProjectileImpactPresentationOutcome[] $values() {
      return new ProjectileImpactPresentationOutcome[]{DEFAULT, NON_PENETRATION, RICOCHET, PENETRATION};
   }
}
