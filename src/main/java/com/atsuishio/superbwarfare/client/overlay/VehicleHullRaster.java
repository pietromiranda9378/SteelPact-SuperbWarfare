package com.atsuishio.superbwarfare.client.overlay;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public final class VehicleHullRaster {
   @NotNull
   public static final VehicleHullRaster INSTANCE = new VehicleHullRaster();

   private VehicleHullRaster() {
   }

   @Nullable
   public final VehicleHullRaster.Image create(@NotNull JsonObject root, int size) {
      Intrinsics.checkNotNullParameter(root, "root");
      if (32 <= size ? size >= 257 : true) {
         String var51 = "Failed requirement.";
         throw new IllegalArgumentException(var51.toString());
      } else {
         JsonArray var10000 = root.getAsJsonArray("minecraft:geometry");
         if (var10000 != null) {
            JsonElement var189 = (JsonElement)CollectionsKt.firstOrNull((Iterable)var10000);
            if (var189 != null) {
               JsonObject var190 = var189.getAsJsonObject();
               if (var190 != null) {
                  JsonObject var193 = null;
                  JsonObject geometry = var190;
                  var10000 = geometry.getAsJsonArray("bones");
                  if (var10000 == null) {
                     return null;
                  }

                  Iterable $this$map$iv = (Iterable)var10000;
                  int $i$f$map = 0;
                  var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                  int $i$f$mapTo = 0;

                  for (Object item$iv$iv : $this$map$iv) {
                     JsonElement maxX = (JsonElement)item$iv$iv;
                     int $i$a$_map_VehicleHullRaster$create$bones$1 = 0;
                     destination$iv$iv.add(maxX.getAsJsonObject());
                  }

                  List bones = (List)destination$iv$iv;
                  if (bones.size() > 4096) {
                     return null;
                  }

                  Iterable $this$associateBy$iv = bones;
                  int $i$f$associateBy = 0;
                  $i$f$map = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$iv, 10)), 16);
                  Map destination$iv$ivx = new LinkedHashMap($i$f$map);
                  $i$f$mapTo = 0;

                  for (Object element$iv$iv : $this$associateBy$iv) {
                     JsonObject var83 = (JsonObject)element$iv$iv;
                     int $i$a$_associateBy_VehicleHullRaster$create$byName$1 = 0;
                     destination$iv$ivx.put(var83.get("name").getAsString(), element$iv$iv);
                  }

                  Map byName = destination$iv$ivx;
                  String[] var56 = new String[]{"hull", "body", "chassis", "vehicle", "root"};
                  Iterator transforms = CollectionsKt.listOf(var56).iterator();

                  while (true) {
                     if (!transforms.hasNext()) {
                        var193 = null;
                        break;
                     }

                     String name = (String)transforms.next();
                     $i$f$mapTo = 0;
                     Iterable $this$firstOrNull$iv = bones;
                     int $i$f$firstOrNull = 0;
                     Iterator var84 = $this$firstOrNull$iv.iterator();

                     JsonObject var62 = null;
                     while (true) {
                        if (var84.hasNext()) {
                           Object element$iv = var84.next();
                           JsonObject it = (JsonObject)element$iv;
                           int $i$a$_firstOrNull_VehicleHullRaster$create$hull$1$1 = 0;
                           if (!StringsKt.equals(it.get("name").getAsString(), name, true)) {
                              continue;
                           }

                           var62 = it;
                           break;
                        }

                        var62 = null;
                        break;
                     }

                     if (var62 != null) {
                        var193 = var62;
                        break;
                     }
                  }

                  if (var193 == null) {
                     Iterable $this$firstOrNull$iv = bones;
                     int $i$f$firstOrNull = 0;

                     JsonObject _hullFirst = null;
                     label338: {
                        for (Object element$iv : $this$firstOrNull$iv) {
                           JsonObject it = (JsonObject)element$iv;
                           int $i$a$_firstOrNull_VehicleHullRaster$create$hull$2 = 0;
                           if (!it.has("parent")) {
                              _hullFirst = it;
                              break label338;
                           }
                        }

                        _hullFirst = null;
                     }

                     var193 = _hullFirst;
                     if (_hullFirst == null) {
                        return null;
                     }
                  }

                  JsonObject hull = var193;
                  String hullName = hull.get("name").getAsString();
                  Regex excluded = new Regex(
                     "turret|barrel|barell|cannon|gun|wheel|track|weapon|rotor|propeller|missile|rocket|broken|wreck", RegexOption.IGNORE_CASE
                  );
                  HashMap transformsx = new HashMap();
                  ArrayList polygons = new ArrayList();
                  Iterable $this$filter$iv = bones;
                  int $i$f$filter = 0;
                  var destination$iv$ivxx = new ArrayList();
                  int $i$f$filterTo = 0;

                  for (Object element$iv$iv : $this$filter$iv) {
                     JsonObject it = (JsonObject)element$iv$iv;
                     int $i$a$_filter_VehicleHullRaster$create$1 = 0;
                     Intrinsics.checkNotNull(it);
                     if (create$belongs$default(hullName, excluded, byName, it, null, 16, null)) {
                        destination$iv$ivxx.add(element$iv$iv);
                     }
                  }

                  for (Object _boneObj : (List)destination$iv$ivxx) {
                     JsonObject bone = (JsonObject)_boneObj;
                     Intrinsics.checkNotNull(bone);
                     Matrix4d matrix = create$transform$default(transformsx, byName, bone, null, 8, null);
                     JsonObject mesh = bone.getAsJsonObject("poly_mesh");
                     if (mesh != null) {
                        JsonArray raw = mesh.getAsJsonArray("positions");
                        if (raw.size() > 1000000) {
                           int $i$a$_require_VehicleHullRaster$create$2 = 0;
                           String var109 = "Hull vertex limit exceeded";
                           throw new IllegalArgumentException(var109.toString());
                        }

                        Intrinsics.checkNotNull(raw);
                        Iterable $this$map$ivx = (Iterable)raw;
                        int $i$f$mapx = 0;
                        var destination$iv$ivxxx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
                        int $i$f$mapTox = 0;

                        for (Object item$iv$iv : $this$map$ivx) {
                           JsonElement cx = (JsonElement)item$iv$iv;
                           int $i$a$_map_VehicleHullRaster$create$positions$1 = 0;
                           destination$iv$ivxxx.add(matrix.transformPosition(create$vector$default(cx.getAsJsonArray(), null, 2, null)));
                        }

                        List positions = (List)destination$iv$ivxxx;
                        Iterator var195 = mesh.getAsJsonArray("polys").iterator();
                        Intrinsics.checkNotNullExpressionValue(var195, "iterator(...)");
                        Iterator var106 = var195;

                        while (var106.hasNext()) {
                           JsonElement face = (JsonElement)var106.next();
                           var10000 = face.getAsJsonArray();
                           Intrinsics.checkNotNullExpressionValue(var10000, "getAsJsonArray(...)");
                           Iterable $this$map$ivxx = (Iterable)var10000;
                           $i$f$mapTox = 0;
                           var destination$iv$ivxxxx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivxx, 10));
                           int $i$f$mapToxx = 0;

                           for (Object item$iv$iv : $this$map$ivxx) {
                              JsonElement var27 = (JsonElement)item$iv$iv;
                              int $i$a$_map_VehicleHullRaster$create$points$1 = 0;
                              destination$iv$ivxxxx.add((Vector3d)positions.get(var27.getAsJsonArray().get(0).getAsInt()));
                           }

                           List points = (List)destination$iv$ivxxxx;
                           int var125 = points.size();
                           if (3 <= var125 ? var125 < 17 : false) {
                              polygons.add(points);
                           }
                        }
                     }

                     var10000 = bone.getAsJsonArray("cubes");
                     if (var10000 == null) {
                        var10000 = new JsonArray();
                     }

                     Iterator var198 = var10000.iterator();
                     Intrinsics.checkNotNullExpressionValue(var198, "iterator(...)");
                     Iterator var93 = var198;

                     while (var93.hasNext()) {
                        JsonElement cubeElement = (JsonElement)var93.next();
                        JsonObject cube = cubeElement.getAsJsonObject();
                        Vector3d origin = create$vector$default(cube.getAsJsonArray("origin"), null, 2, null);
                        Vector3d extent = create$vector$default(cube.getAsJsonArray("size"), null, 2, null);
                        JsonElement var199 = cube.get("inflate");
                        double inflate = var199 != null ? var199.getAsDouble() : 0.0;
                        Matrix4d cubeMatrix = new Matrix4d((Matrix4dc)matrix)
                           .mul(
                              (Matrix4dc)create$rotation(
                                 create$vector$default(cube.getAsJsonArray("pivot"), null, 2, null),
                                 create$vector$default(cube.getAsJsonArray("rotation"), null, 2, null)
                              )
                           );
                        Iterable $this$map$ivx = (Iterable)(new IntRange(0, 7));
                        int $i$f$mapx = 0;
                        var destination$iv$ivxxx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
                        int $i$f$mapTox = 0;
                        Iterator destination$iv$ivxxxx = $this$map$ivx.iterator();

                        while (destination$iv$ivxxxx.hasNext()) {
                           int item$iv$iv = ((IntIterator)destination$iv$ivxxxx).nextInt();
                           int $i$a$_map_VehicleHullRaster$create$corners$1 = 0;
                           destination$iv$ivxxx.add(
                              cubeMatrix.transformPosition(
                                 new Vector3d(
                                    origin.x + ((item$iv$iv & 1) == 0 ? -inflate : extent.x + inflate),
                                    origin.y + ((item$iv$iv & 2) == 0 ? -inflate : extent.y + inflate),
                                    origin.z + ((item$iv$iv & 4) == 0 ? -inflate : extent.z + inflate)
                                 )
                              )
                           );
                        }

                        List corners = (List)destination$iv$ivxxx;
                        int[][] var154 = new int[6][];
                        int[] var157 = new int[]{0, 1, 3, 2};
                        var154[0] = var157;
                        var157 = new int[]{4, 6, 7, 5};
                        var154[1] = var157;
                        var157 = new int[]{0, 4, 5, 1};
                        var154[2] = var157;
                        var157 = new int[]{2, 3, 7, 6};
                        var154[3] = var157;
                        var157 = new int[]{0, 2, 6, 4};
                        var154[4] = var157;
                        var157 = new int[]{1, 5, 7, 3};
                        var154[5] = var157;

                        for (Object _fObj : CollectionsKt.listOf((Object[])var154)) {
                           int[] face = (int[])_fObj;
                           int $i$f$mapxx = 0;
                           int[] var170 = face;
                           var destination$iv$ivxxxxx = new ArrayList(face.length);
                           int $i$f$mapToxx = 0;
                           int projected = 0;

                           for (int var178 = face.length; projected < var178; projected++) {
                              int item$iv$iv = var170[projected];
                              int $i$a$_map_VehicleHullRaster$create$3 = 0;
                              destination$iv$ivxxxxx.add((Vector3d)corners.get(item$iv$iv));
                           }

                           polygons.add((List)destination$iv$ivxxxxx);
                        }
                     }

                     if (polygons.size() > 100000) {
                        $i$f$filterTo = 0;
                        String var100 = "Hull polygon limit exceeded";
                        throw new IllegalArgumentException(var100.toString());
                     }
                  }

                  List points = CollectionsKt.flatten(polygons);
                  if (!points.isEmpty()) {
                     $this$filter$iv = points;
                     $i$f$filter = 0;
                     boolean var200;
                     if ($this$filter$iv instanceof Collection && ((Collection)$this$filter$iv).isEmpty()) {
                        var200 = false;
                     } else {
                        label408: {
                           for (Object element$ivx : $this$filter$iv) {
                              Vector3d it = (Vector3d)element$ivx;
                              int $i$a$_any_VehicleHullRaster$create$5 = 0;
                              if (!it.isFinite()) {
                                 var200 = true;
                                 break label408;
                              }
                           }

                           var200 = false;
                        }
                     }

                     if (!var200) {
                        Iterator var95 = points.iterator();
                        if (!var95.hasNext()) {
                           throw new NoSuchElementException();
                        }

                        Vector3d it = (Vector3d)var95.next();
                        int $i$a$_minOf_VehicleHullRaster$create$minX$1 = 0;
                        double var116 = it.x;

                        while (var95.hasNext()) {
                           Vector3d itx = (Vector3d)var95.next();
                           int $i$a$_minOf_VehicleHullRaster$create$minX$1x = 0;
                           double var136 = itx.x;
                           var116 = Math.min(var116, var136);
                        }

                        Iterator var112 = points.iterator();
                        if (!var112.hasNext()) {
                           throw new NoSuchElementException();
                        }

                        Vector3d itx = (Vector3d)var112.next();
                        int $i$a$_maxOf_VehicleHullRaster$create$maxX$1 = 0;
                        double maxXVal = itx.x;

                        while (var112.hasNext()) {
                           Vector3d itxx = (Vector3d)var112.next();
                           int $i$a$_maxOf_VehicleHullRaster$create$maxX$1x = 0;
                           double var148 = itxx.x;
                           maxXVal = Math.max(maxXVal, var148);
                        }

                        Iterator var122 = points.iterator();
                        if (!var122.hasNext()) {
                           throw new NoSuchElementException();
                        }

                        Vector3d itxx = (Vector3d)var122.next();
                        int $i$a$_minOf_VehicleHullRaster$create$minZ$1 = 0;
                        double var138 = itxx.z;

                        while (var122.hasNext()) {
                           Vector3d itxxx = (Vector3d)var122.next();
                           int $i$a$_minOf_VehicleHullRaster$create$minZ$1x = 0;
                           double var163 = itxxx.z;
                           var138 = Math.min(var138, var163);
                        }

                        Iterator var134 = points.iterator();
                        if (!var134.hasNext()) {
                           throw new NoSuchElementException();
                        }

                        Vector3d itxxx = (Vector3d)var134.next();
                        int $i$a$_maxOf_VehicleHullRaster$create$maxZ$1 = 0;
                        double var150 = itxxx.z;

                        while (var134.hasNext()) {
                           Vector3d itxxxx = (Vector3d)var134.next();
                           int $i$a$_maxOf_VehicleHullRaster$create$maxZ$1x = 0;
                           double var171 = itxxxx.z;
                           var150 = Math.max(var150, var171);
                        }

                        double span = Math.max(maxXVal - var116, var150 - var138);
                        if (span < 1.0E-6) {
                           return null;
                        }

                        double scale = (size - 4) / span;
                        double cx = (var116 + maxXVal) / 2;
                        double cz = (var138 + var150) / 2;
                        byte[] mask = new byte[size * size];
                        Iterator var201 = polygons.iterator();
                        Intrinsics.checkNotNullExpressionValue(var201, "iterator(...)");
                        Iterator var174 = var201;

                        while (var174.hasNext()) {
                           List polygon = (List)var174.next();
                           Intrinsics.checkNotNullExpressionValue(polygon, "next(...)");
                           Iterable $this$map$ivx = polygon;
                           int $i$f$mapx = 0;
                           var destination$iv$ivxxx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
                           int $i$f$mapTox = 0;

                           for (Object item$iv$iv : $this$map$ivx) {
                              Vector3d left = (Vector3d)item$iv$iv;
                              int $i$a$_map_VehicleHullRaster$create$projected$1 = 0;
                              destination$iv$ivxxx.add(create$project(cx, scale, size, cz, left));
                           }

                           List projected = (List)destination$iv$ivxxx;
                           int i = 1;

                           for (int var182 = projected.size() - 1; i < var182; i++) {
                              Pair a = (Pair)projected.get(0);
                              Pair b = (Pair)projected.get(i);
                              Pair c = (Pair)projected.get(i + 1);
                              double area = create$edge(a, b, ((Number)c.getFirst()).doubleValue(), ((Number)c.getSecond()).doubleValue());
                              if (!(Math.abs(area) < 1.0E-8)) {
                                 int left = RangesKt.coerceIn(
                                    (int)Math.floor(
                                       Math.min(
                                          ((Number)a.getFirst()).doubleValue(),
                                          Math.min(((Number)b.getFirst()).doubleValue(), ((Number)c.getFirst()).doubleValue())
                                       )
                                    ),
                                    0,
                                    size - 1
                                 );
                                 int right = RangesKt.coerceIn(
                                    (int)Math.ceil(
                                       Math.max(
                                          ((Number)a.getFirst()).doubleValue(),
                                          Math.max(((Number)b.getFirst()).doubleValue(), ((Number)c.getFirst()).doubleValue())
                                       )
                                    ),
                                    0,
                                    size - 1
                                 );
                                 int top = RangesKt.coerceIn(
                                    (int)Math.floor(
                                       Math.min(
                                          ((Number)a.getSecond()).doubleValue(),
                                          Math.min(((Number)b.getSecond()).doubleValue(), ((Number)c.getSecond()).doubleValue())
                                       )
                                    ),
                                    0,
                                    size - 1
                                 );
                                 int bottom = RangesKt.coerceIn(
                                    (int)Math.ceil(
                                       Math.max(
                                          ((Number)a.getSecond()).doubleValue(),
                                          Math.max(((Number)b.getSecond()).doubleValue(), ((Number)c.getSecond()).doubleValue())
                                       )
                                    ),
                                    0,
                                    size - 1
                                 );
                                 int y = top;
                                 if (top <= bottom) {
                                    while (true) {
                                       int x = left;
                                       if (left <= right) {
                                          while (true) {
                                             double xx = x + 0.5;
                                             double yy = y + 0.5;
                                             if (create$edge(a, b, xx, yy) * area >= 0.0
                                                && create$edge(b, c, xx, yy) * area >= 0.0
                                                && create$edge(c, a, xx, yy) * area >= 0.0) {
                                                mask[y * size + x] = -1;
                                             }

                                             if (x == right) {
                                                break;
                                             }

                                             x++;
                                          }
                                       }

                                       if (y == bottom) {
                                          break;
                                       }

                                       y++;
                                    }
                                 }
                              }
                           }
                        }

                        return new VehicleHullRaster.Image(size, mask, polygons.size(), cx, cz, span);
                     }
                  }

                  return null;
               }
            }
         }

         return null;
      }
   }

   // $VF: synthetic method
   public static VehicleHullRaster.Image create$default(VehicleHullRaster var0, JsonObject var1, int var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = 192;
      }

      return var0.create(var1, var2);
   }

   private static final boolean create$belongs(String hullName, Regex excluded, Map<String, JsonObject> byName, JsonObject bone, Set<String> visited) {
      String name = bone.get("name").getAsString();
      Intrinsics.checkNotNull(name);
      if (!visited.add(name)) {
         return false;
      } else if (Intrinsics.areEqual(name, hullName)) {
         return true;
      } else if (excluded.containsMatchIn(name)) {
         return false;
      } else {
         JsonElement var10000 = bone.get("parent");
         if (var10000 != null) {
            String var10 = var10000.getAsString();
            if (var10 != null) {
               String it = var10;
               int $i$a$_let_VehicleHullRaster$create$belongs$1 = 0;
               JsonObject var11 = (JsonObject)byName.get(it);
               if (var11 != null) {
                  JsonObject itx = var11;
                  int $i$a$_let_VehicleHullRaster$create$belongs$2 = 0;
                  return create$belongs(hullName, excluded, byName, itx, visited);
               }
            }
         }

         return false;
      }
   }

   // $VF: synthetic method
   static boolean create$belongs$default(String var0, Regex var1, Map var2, JsonObject var3, Set var4, int var5, Object var6) {
      if ((var5 & 16) != 0) {
         var4 = new HashSet();
      }

      return create$belongs(var0, var1, var2, var3, var4);
   }

   private static final Vector3d create$vector(JsonArray array, Vector3d fallback) {
      return array != null && array.size() == 3 ? new Vector3d(array.get(0).getAsDouble(), array.get(1).getAsDouble(), array.get(2).getAsDouble()) : fallback;
   }

   // $VF: synthetic method
   static Vector3d create$vector$default(JsonArray var0, Vector3d var1, int var2, Object var3) {
      if ((var2 & 2) != 0) {
         var1 = new Vector3d();
      }

      return create$vector(var0, var1);
   }

   private static final Matrix4d create$rotation(Vector3d pivot, Vector3d angles) {
      Matrix4d var10000 = new Matrix4d()
         .translate((Vector3dc)pivot)
         .rotateZYX(Math.toRadians(angles.z), Math.toRadians(angles.y), Math.toRadians(angles.x))
         .translate(-pivot.x, -pivot.y, -pivot.z);
      Intrinsics.checkNotNullExpressionValue(var10000, "translate(...)");
      return var10000;
   }

   private static final Matrix4d create$transform(HashMap<String, Matrix4d> transforms, Map<String, JsonObject> byName, JsonObject bone, Set<String> visited) {
      String name = bone.get("name").getAsString();
      Matrix4d parent = (Matrix4d)transforms.get(name);
      if (parent != null) {
         int $i$a$_let_VehicleHullRaster$create$transform$1 = 0;
         return new Matrix4d((Matrix4dc)parent);
      } else {
         Intrinsics.checkNotNull(name);
         if (!visited.add(name)) {
            int $i$a$_require_VehicleHullRaster$create$transform$2 = 0;
            String var13 = "Cyclic hull bone hierarchy";
            throw new IllegalArgumentException(var13.toString());
         } else {
            JsonObject var15;
            label22: {
               JsonElement var10000 = bone.get("parent");
               if (var10000 != null) {
                  String var14 = var10000.getAsString();
                  if (var14 != null) {
                     String it = var14;
                     int $i$a$_let_VehicleHullRaster$create$transform$parent$1 = 0;
                     var15 = (JsonObject)byName.get(it);
                     break label22;
                  }
               }

               var15 = null;
            }

            JsonObject parentx = var15;
            Matrix4d result = parentx == null ? new Matrix4d() : create$transform(transforms, byName, parentx, visited);
            result.mul(
               (Matrix4dc)create$rotation(
                  create$vector$default(bone.getAsJsonArray("pivot"), null, 2, null), create$vector$default(bone.getAsJsonArray("rotation"), null, 2, null)
               )
            );
            transforms.put(name, new Matrix4d((Matrix4dc)result));
            return result;
         }
      }
   }

   // $VF: synthetic method
   static Matrix4d create$transform$default(HashMap var0, Map var1, JsonObject var2, Set var3, int var4, Object var5) {
      if ((var4 & 8) != 0) {
         var3 = new HashSet();
      }

      return create$transform(var0, var1, var2, var3);
   }

   private static final Pair<Double, Double> create$project(double cx, double scale, int $size, double cz, Vector3d point) {
      return new Pair((cx - point.x) * scale + $size / 2.0, (point.z - cz) * scale + $size / 2.0);
   }

   private static final double create$edge(Pair<Double, Double> a, Pair<Double, Double> b, double x, double y) {
      return (((Number)b.getFirst()).doubleValue() - ((Number)a.getFirst()).doubleValue()) * (y - ((Number)a.getSecond()).doubleValue())
         - (((Number)b.getSecond()).doubleValue() - ((Number)a.getSecond()).doubleValue()) * (x - ((Number)a.getFirst()).doubleValue());
   }

      public static final class Image {
      private final int size;
      @NotNull
      private final byte[] alpha;
      private final int polygonCount;
      private final double centerX;
      private final double centerZ;
      private final double span;

      public Image(int size, @NotNull byte[] alpha, int polygonCount, double centerX, double centerZ, double span) {
         super();
         Intrinsics.checkNotNullParameter(alpha, "alpha");
         this.size = size;
         this.alpha = alpha;
         this.polygonCount = polygonCount;
         this.centerX = centerX;
         this.centerZ = centerZ;
         this.span = span;
      }

      public final int getSize() {
         return this.size;
      }

      @NotNull
      public final byte[] getAlpha() {
         return this.alpha;
      }

      public final int getPolygonCount() {
         return this.polygonCount;
      }

      public final double getCenterX() {
         return this.centerX;
      }

      public final double getCenterZ() {
         return this.centerZ;
      }

      public final double getSpan() {
         return this.span;
      }

      public final double hudX(double modelX) {
         return (this.centerX - modelX) * (this.size - 4) / this.span * 36 / this.size;
      }

      public final double hudY(double modelZ) {
         return (modelZ - this.centerZ) * (this.size - 4) / this.span * 36 / this.size;
      }

      public final int component1() {
         return this.size;
      }

      @NotNull
      public final byte[] component2() {
         return this.alpha;
      }

      public final int component3() {
         return this.polygonCount;
      }

      public final double component4() {
         return this.centerX;
      }

      public final double component5() {
         return this.centerZ;
      }

      public final double component6() {
         return this.span;
      }

      @NotNull
      public final VehicleHullRaster.Image copy(int size, @NotNull byte[] alpha, int polygonCount, double centerX, double centerZ, double span) {
         Intrinsics.checkNotNullParameter(alpha, "alpha");
         return new VehicleHullRaster.Image(size, alpha, polygonCount, centerX, centerZ, span);
      }

      // $VF: synthetic method
      public static VehicleHullRaster.Image copy$default(
         VehicleHullRaster.Image var0, int var1, byte[] var2, int var3, double var4, double var6, double var8, int var10, Object var11
      ) {
         if ((var10 & 1) != 0) {
            var1 = var0.size;
         }

         if ((var10 & 2) != 0) {
            var2 = var0.alpha;
         }

         if ((var10 & 4) != 0) {
            var3 = var0.polygonCount;
         }

         if ((var10 & 8) != 0) {
            var4 = var0.centerX;
         }

         if ((var10 & 16) != 0) {
            var6 = var0.centerZ;
         }

         if ((var10 & 32) != 0) {
            var8 = var0.span;
         }

         return var0.copy(var1, var2, var3, var4, var6, var8);
      }

      @NotNull
      @Override
      public String toString() {
         return "Image(size="
            + this.size
            + ", alpha="
            + Arrays.toString(this.alpha)
            + ", polygonCount="
            + this.polygonCount
            + ", centerX="
            + this.centerX
            + ", centerZ="
            + this.centerZ
            + ", span="
            + this.span
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.size);
         result = result * 31 + Arrays.hashCode(this.alpha);
         result = result * 31 + Integer.hashCode(this.polygonCount);
         result = result * 31 + Double.hashCode(this.centerX);
         result = result * 31 + Double.hashCode(this.centerZ);
         return result * 31 + Double.hashCode(this.span);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleHullRaster.Image var2)) {
            return false;
         } else if (this.size != var2.size) {
            return false;
         } else if (!Intrinsics.areEqual(this.alpha, var2.alpha)) {
            return false;
         } else if (this.polygonCount != var2.polygonCount) {
            return false;
         } else if (Double.compare(this.centerX, var2.centerX) != 0) {
            return false;
         } else {
            return Double.compare(this.centerZ, var2.centerZ) != 0 ? false : Double.compare(this.span, var2.span) == 0;
         }
      }
   }
}
