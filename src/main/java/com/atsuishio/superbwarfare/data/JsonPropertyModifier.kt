package com.atsuishio.superbwarfare.data

import com.atsuishio.superbwarfare.Mod
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import kotlinx.serialization.json.JsonPrimitive as KxJsonPrimitive

// TODO 取代StringPropModifier
class JsonPropertyModifier<DATA : DefaultDataSupplier<DEFAULT_DATA>, DEFAULT_DATA>(
    // TODO 实现VehicleProp后禁止该项为空
    val props: List<Prop<DATA, DEFAULT_DATA, *, *, *>>? = null
) : OldPropertyModifier<DATA, DEFAULT_DATA>, PropertyModifier<DATA, DEFAULT_DATA> {
    private var obj: JsonObject? = null
    private var str: String? = null
    private var resolved: Resolved? = null

    private class Resolved(
        val source: JsonObject,
        val entries: List<Pair<Prop<*, *, *, *, *>, kotlinx.serialization.json.JsonElement>>,
        val immutable: Array<Any?>
    )

    fun update(`object`: JsonObject?) {
        if (`object` !== this.obj) {
            this.resolved = null
        }
        this.obj = `object`
        this.str = null
    }

    fun update(string: String?) {
        if (string.isNullOrEmpty() || string == this.str) return
        this.str = string

        try {
            update(DataLoader.GSON.fromJson(string, JsonObject::class.java))
        } catch (exception: Exception) {
            Mod.LOGGER.error("Failed to parse string prop modifier: {}", string, exception)
        }
    }

    override fun computeProperties(data: DATA, rawData: DEFAULT_DATA): DEFAULT_DATA {
        if (obj == null || obj!!.size() == 0) return rawData

        val dataJson = DataLoader.GSON.toJsonTree(rawData).getAsJsonObject()
        for (entry in obj!!.entrySet()) {
            dataJson.add(entry.key, entry.value)
        }

        return DataLoader.GSON.fromJson(dataJson, rawData!!.javaClass)
    }

    private val propsMap by lazy {
        props?.associateBy { it.serializationName } ?: emptyMap()
    }

    override fun modifyProperty(modifier: PMC<DATA, DEFAULT_DATA>) {
        val source = obj ?: return
        var cache = resolved
        if (cache == null || cache.source !== source) {
            val element = propertyJson(source) as kotlinx.serialization.json.JsonObject
            val entries = ArrayList<Pair<Prop<*, *, *, *, *>, kotlinx.serialization.json.JsonElement>>(element.size)
            for ((key, value) in element) {
                val prop = propsMap[key] ?: continue
                entries.add(prop to value)
            }
            cache = Resolved(source, entries, arrayOfNulls(entries.size))
            resolved = cache
        }

        var index = 0
        for ((prop, value) in cache.entries) {
            val i = index++
            val deserialized = cache.immutable[i] ?: try {
                prop.deserialize(value)!!.also {
                    if (it is Number || it is String || it is Boolean || it is Enum<*>) {
                        cache.immutable[i] = it
                    }
                }
            } catch (exception: Exception) {
                Mod.LOGGER.error("Failed to deserialize prop: {}", value, exception)
                continue
            }
            @Suppress("UNCHECKED_CAST")
            modifier[prop as Prop<DATA, DEFAULT_DATA, *, Any, *>] = deserialized
        }
    }
}

private fun propertyJson(value: JsonElement): kotlinx.serialization.json.JsonElement {
    return when (value) {
        is JsonNull -> kotlinx.serialization.json.JsonNull
        is JsonObject -> kotlinx.serialization.json.JsonObject(
            buildMap(value.size()) {
                for (entry in value.entrySet()) {
                    val key = entry.key
                    val child = entry.value
                    if (!child.isJsonNull) {
                        put(key, propertyJson(child))
                    }
                }
            }
        )

        is JsonArray -> kotlinx.serialization.json.JsonArray(
            List(value.size()) { index -> propertyJson(value.get(index)) }
        )

        is JsonPrimitive -> when {
            value.isString -> KxJsonPrimitive(value.asString)
            value.isBoolean -> KxJsonPrimitive(value.asBoolean)
            else -> KxJsonPrimitive(value.asNumber)
        }

        else -> error("Unsupported JSON element")
    }
}
