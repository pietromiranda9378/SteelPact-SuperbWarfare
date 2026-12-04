package com.atsuishio.superbwarfare.data;

import com.google.gson.annotations.SerializedName;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.reflect.KMutableProperty1;
import kotlin.reflect.KProperty;
import kotlin.reflect.TypesJVMKt;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerialName;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import org.jetbrains.annotations.NotNull;

public abstract class Prop<DATA extends DefaultDataSupplier<DEFAULT_DATA>, DEFAULT_DATA, FIELD, RESULT, SELF extends Prop<DATA, DEFAULT_DATA, FIELD, RESULT, SELF>> {
   @NotNull
   public static final Prop.Companion Companion = new Prop.Companion(null);
   @NotNull
   private final KMutableProperty1<DEFAULT_DATA, FIELD> prop;
   @NotNull
   private final Function1<FIELD, RESULT> transform;
   @NotNull
   private final Type type;
   @NotNull
   private final Lazy serializer$delegate;
   @NotNull
   private final String serializationName;
   @JvmField
   @NotNull
   public static final List<Prop<?, ?, ?, ?, ?>> props = new ArrayList<>();

   protected Prop(@NotNull KMutableProperty1<DEFAULT_DATA, FIELD> prop, @NotNull Function1<? super FIELD, ? extends RESULT> transform) {
      super();
      Intrinsics.checkNotNullParameter(prop, "prop");
      Intrinsics.checkNotNullParameter(transform, "transform");
      this.prop = prop;
      this.transform = (Function1<FIELD,RESULT>)(Object)(Function1<FIELD,RESULT>)(Object)(transform);
      this.type = TypesJVMKt.getJavaType(this.prop.getReturnType());
      this.serializer$delegate = LazyKt.lazy(() -> Prop.serializer_delegate$lambda$0(this));
      Iterable $this$filterIsInstance$iv = this.prop.getAnnotations();
      int $i$f$filterIsInstance = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterIsInstanceTo = 0;

      for (Object element$iv$iv : $this$filterIsInstance$iv) {
         if (element$iv$iv instanceof SerialName) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      String var17;
      Prop var10000;
      label39: {
         List var10001 = (List)destination$iv$iv;
         var10000 = this;
         SerialName var16 = (SerialName)CollectionsKt.singleOrNull(var10001);
         if (var16 != null) {
            var17 = var16.value();
            if (var17 != null) {
               break label39;
            }
         }

         Iterable $this$filterIsInstance$ivx = this.prop.getAnnotations();
         int $i$f$filterIsInstancex = 0;
         var destination$iv$ivx = new ArrayList();
         int $i$f$filterIsInstanceTox = 0;

         for (Object element$iv$ivx : $this$filterIsInstance$ivx) {
            if (element$iv$ivx instanceof SerializedName) {
               destination$iv$ivx.add(element$iv$ivx);
            }
         }

         List var18 = (List)destination$iv$ivx;
         var10000 = this;
         SerializedName var19 = (SerializedName)CollectionsKt.singleOrNull(var18);
         var17 = var19 != null ? var19.value() : this.prop.getName();
      }

      var10000.serializationName = var17;
      props.add(this);
   }

   @NotNull
   public final KMutableProperty1<DEFAULT_DATA, FIELD> getProp() {
      return this.prop;
   }

   @NotNull
   public final Function1<FIELD, RESULT> getTransform() {
      return this.transform;
   }

   @NotNull
   protected final Type getType() {
      return this.type;
   }

   @NotNull
   public final KSerializer<FIELD> getSerializer() {
      Lazy var1 = this.serializer$delegate;
      return (KSerializer<FIELD>)var1.getValue();
   }

   @NotNull
   @Override
   public String toString() {
      return "Prop[" + this.serializationName + "]";
   }

   @NotNull
   public final String getSerializationName() {
      return this.serializationName;
   }

   public final RESULT getDefault(DEFAULT_DATA data) {
      return (RESULT)this.transform.invoke(this.prop.get(data));
   }

   public final RESULT deserialize(@NotNull JsonElement element) {
      Intrinsics.checkNotNullParameter(element, "element");
      return (RESULT)this.transform.invoke(Json.Default.decodeFromJsonElement((DeserializationStrategy)this.getSerializer(), element));
   }

   private static final KSerializer serializer_delegate$lambda$0(Prop this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      return StringToObjectKt.serializer((KProperty)this$0.prop);
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
