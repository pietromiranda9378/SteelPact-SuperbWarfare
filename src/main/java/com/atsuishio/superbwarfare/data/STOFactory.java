package com.atsuishio.superbwarfare.data;

import java.lang.annotation.ElementType;
import java.lang.annotation.RetentionPolicy;
import kotlin.annotation.AnnotationRetention;
import kotlin.annotation.AnnotationTarget;
import kotlin.annotation.Retention;
import kotlin.annotation.Target;
import kotlin.jvm.JvmClassMappingKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.reflect.KClass;
import kotlinx.serialization.SerialInfo;
import org.jetbrains.annotations.NotNull;

@Retention(AnnotationRetention.RUNTIME)
@Target(allowedTargets = AnnotationTarget.CLASS)
@java.lang.annotation.Retention(RetentionPolicy.RUNTIME)
@java.lang.annotation.Target(ElementType.TYPE)
@SerialInfo
public @interface STOFactory {
   Class<? extends StringInstanceBuilder<?>> factory();

   // $VF: synthetic class
      public static class Impl implements STOFactory {
      // $VF: synthetic field
      private final Class factory;

      public Impl(@NotNull KClass<? extends StringInstanceBuilder<?>> factory) {
         super();
         Intrinsics.checkNotNullParameter(factory, "factory");
         this.factory = JvmClassMappingKt.getJavaClass(factory);
      }

      // $VF: synthetic method
      @Override
      public final Class factory() {
         return this.factory;
      }

      @Override
      public Class<? extends java.lang.annotation.Annotation> annotationType() {
         return STOFactory.class;
      }
   }
}
