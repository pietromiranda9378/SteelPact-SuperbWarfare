package com.atsuishio.superbwarfare.client.molang;

import java.util.function.DoubleSupplier;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.core.molang.MolangParser;

public final class MolangVariable {
   @NotNull
   public static final MolangVariable INSTANCE = new MolangVariable();
   @NotNull
   public static final String SBW_SYSTEM_TIME = "query.sbw_system_time";
   @NotNull
   public static final String SBW_IS_EMPTY = "query.sbw_is_empty";

   private MolangVariable() {
   }

   public final void register() {
      this.register("query.sbw_system_time", MolangVariable::register$lambda$0);
      this.register("query.sbw_is_empty", MolangVariable::register$lambda$1);
   }

   private final void register(String name, DoubleSupplier supplier) {
      MolangParser.INSTANCE.setMemoizedValue(name, supplier);
   }

   private static final double register$lambda$0() {
      return 0.0;
   }

   private static final double register$lambda$1() {
      return 0.0;
   }
}
