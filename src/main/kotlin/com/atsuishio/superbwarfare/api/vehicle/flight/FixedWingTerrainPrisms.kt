package com.atsuishio.superbwarfare.api.vehicle.flight

import it.unimi.dsi.fastutil.ints.IntArrays
import it.unimi.dsi.fastutil.longs.LongArrayList
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.AABB
import kotlin.math.floor

internal object FixedWingTerrainPrisms {
    private val AXES = intArrayOf(2, 0, 1)
    private const val COORD_LIMIT = 1.0E9

    fun compact(terrain: List<AABB>): List<AABB> = compact(terrain, null)

    fun compact(terrain: List<AABB>, solidCells: LongArrayList?): List<AABB> {
        val cellCount = solidCells?.size ?: 0
        if (terrain.size + cellCount < 2) {
            if (cellCount == 0) {
                return terrain
            }
            val cell = solidCells!!.getLong(0)
            val x = BlockPos.getX(cell)
            val y = BlockPos.getY(cell)
            val z = BlockPos.getZ(cell)
            return listOf(AABB(x.toDouble(), y.toDouble(), z.toDouble(), x + 1.0, y + 1.0, z + 1.0))
        }

        val partial = ArrayList<AABB>()
        var boxes = IntArray(6 * (cellCount + 8))
        var n = 0

        for (i in 0 until cellCount) {
            val cell = solidCells!!.getLong(i)
            boxes = putCube(boxes, n++, BlockPos.getX(cell), BlockPos.getY(cell), BlockPos.getZ(cell))
        }

        for (box in terrain) {
            if (
                box.xsize == 1.0 &&
                    box.ysize == 1.0 &&
                    box.zsize == 1.0 &&
                    box.minX == floor(box.minX) &&
                    box.minY == floor(box.minY) &&
                    box.minZ == floor(box.minZ)
            ) {
                boxes = putCube(
                    boxes,
                    n++,
                    cubeCoord(box, box.minX, box.maxX),
                    cubeCoord(box, box.minY, box.maxY),
                    cubeCoord(box, box.minZ, box.maxZ),
                )
            } else {
                partial.add(box)
            }
        }

        val order = IntArray(n)
        val joined = IntArray(6 * n)

        for (axis in AXES) {
            val u = (axis + 1) % 3
            val v = (axis + 2) % 3
            for (k in 0 until n) {
                order[k] = k
            }
            val source = boxes
            IntArrays.quickSort(order, 0, n) { a, b ->
                compareBoxes(source, a * 6, b * 6, u, v, axis)
            }

            var m = 0
            for (k in 0 until n) {
                val i = order[k] * 6
                if (m > 0) {
                    val p = (m - 1) * 6
                    if (
                        joined[p + u] == source[i + u] &&
                            joined[p + 3 + u] == source[i + 3 + u] &&
                            joined[p + v] == source[i + v] &&
                            joined[p + 3 + v] == source[i + 3 + v] &&
                            joined[p + 3 + axis] == source[i + axis]
                    ) {
                        for (d in 0 until 3) {
                            joined[p + d] = minOf(joined[p + d], source[i + d])
                            joined[p + 3 + d] = maxOf(joined[p + 3 + d], source[i + 3 + d])
                        }
                        continue
                    }
                }
                System.arraycopy(source, i, joined, m * 6, 6)
                m++
            }

            System.arraycopy(joined, 0, boxes, 0, m * 6)
            n = m
        }

        partial.ensureCapacity(partial.size + n)
        for (k in 0 until n) {
            val i = k * 6
            partial.add(
                AABB(
                    boxes[i].toDouble(),
                    boxes[i + 1].toDouble(),
                    boxes[i + 2].toDouble(),
                    boxes[i + 3].toDouble(),
                    boxes[i + 4].toDouble(),
                    boxes[i + 5].toDouble(),
                )
            )
        }

        return partial
    }

    private fun compareBoxes(b: IntArray, x: Int, y: Int, u: Int, v: Int, axis: Int): Int {
        var c = b[x + u].compareTo(b[y + u])
        if (c != 0) return c
        c = b[x + 3 + u].compareTo(b[y + 3 + u])
        if (c != 0) return c
        c = b[x + v].compareTo(b[y + v])
        if (c != 0) return c
        c = b[x + 3 + v].compareTo(b[y + 3 + v])
        if (c != 0) return c
        c = b[x + axis].compareTo(b[y + axis])
        return if (c != 0) c else b[x + 3 + axis].compareTo(b[y + 3 + axis])
    }

    private fun putCube(boxes: IntArray, index: Int, x: Int, y: Int, z: Int): IntArray {
        val out = if (boxes.size < (index + 1) * 6) {
            boxes.copyOf(maxOf(boxes.size * 2, (index + 1) * 6))
        } else {
            boxes
        }
        val i = index * 6
        out[i] = x
        out[i + 1] = y
        out[i + 2] = z
        out[i + 3] = x + 1
        out[i + 4] = y + 1
        out[i + 5] = z + 1
        return out
    }

    private fun cubeCoord(box: AABB, lower: Double, upper: Double): Int {
        check(lower >= -COORD_LIMIT && lower <= COORD_LIMIT && upper == lower + 1.0) {
            "FixedWingTerrainPrisms: unit terrain box is not an exact integer cube: $box"
        }
        return lower.toInt()
    }
}
