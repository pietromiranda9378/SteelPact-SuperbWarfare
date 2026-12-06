package com.atsuishio.superbwarfare.data

import com.atsuishio.superbwarfare.serialization.SerializersModuleKt
import com.google.gson.Gson
import com.google.gson.TypeAdapter
import com.google.gson.TypeAdapterFactory
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.serializer
import java.io.IOException
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import kotlin.reflect.KClass
import kotlin.reflect.KProperty
import kotlin.reflect.full.createInstance

@Serializable(with = STOSerializer::class)
class StringToObject<T : DeserializeFromString>(@JvmField var value: T) {

    internal class AdapterFactory : TypeAdapterFactory {
        override fun <T> create(gson: Gson, type: TypeToken<T>): TypeAdapter<T>? {
            if (StringToObject::class.java.isAssignableFrom(type.rawType) && type.type is ParameterizedType) {
                @Suppress("UNCHECKED_CAST")
                return StringOrObjectAdapter<DeserializeFromString>(type.type, gson) as TypeAdapter<T>
            }
            return null
        }
    }

    internal class StringOrObjectAdapter<T : DeserializeFromString>(type: Type, private val gson: Gson) :
        TypeAdapter<StringToObject<T>>() {
        private val type: Type = (type as ParameterizedType).actualTypeArguments[0]

        @Throws(IOException::class)
        override fun write(jsonWriter: JsonWriter, obj: StringToObject<T>?) {
            if (obj == null) {
                jsonWriter.nullValue()
            } else {
                gson.toJson(obj.value, type, jsonWriter)
            }
        }

        @Throws(IOException::class)
        override fun read(jsonReader: JsonReader): StringToObject<T> {
            val token = jsonReader.peek()
            return if (token == JsonToken.NULL) {
                jsonReader.nextNull()
                @Suppress("UNCHECKED_CAST")
                gson.fromJson("{}", type)
            } else if (token != JsonToken.BEGIN_OBJECT && token != JsonToken.BEGIN_ARRAY) {
                val obj = gson.fromJson<DeserializeFromString>("{}", type)
                obj.deserializeFromString(gson.fromJson(jsonReader, String::class.java))
                @Suppress("UNCHECKED_CAST")
                StringToObject(obj as T)
            } else {
                @Suppress("UNCHECKED_CAST")
                StringToObject(gson.fromJson(jsonReader, type))
            }
        }
    }
}

class STOSerializer<T : DeserializeFromString>(private val serializer: KSerializer<T>) : KSerializer<StringToObject<T>> {
    override val descriptor: SerialDescriptor = serializer.descriptor

    override fun serialize(encoder: Encoder, value: StringToObject<T>) {
        encoder.encodeSerializableValue(serializer, value.value)
    }

    override fun deserialize(decoder: Decoder): StringToObject<T> {
        require(decoder is JsonDecoder) { "only JsonDecoder is supported!" }
        val element = decoder.decodeJsonElement()
        return if (element is JsonPrimitive && element.isString) {
            val factoryAnno = serializer.descriptor.annotations.filterIsInstance<STOFactory>().singleOrNull()
            val fac = factoryAnno?.factory
            requireNotNull(fac) {
                "No factory found for ${serializer.descriptor.serialName}! Add a @STOFactory annotation to your target class!"
            }
            @Suppress("UNCHECKED_CAST")
            StringToObject((getInstance(fac) as StringInstanceBuilder<*>).fromString(element.content) as T)
        } else {
            StringToObject(decoder.json.decodeFromJsonElement(serializer, element))
        }
    }
}

private val cachedInstances = mutableMapOf<KClass<*>, Any>()

private fun <T : Any> getInstance(kClass: KClass<T>): T {
    @Suppress("UNCHECKED_CAST")
    return cachedInstances.getOrPut(kClass) {
        kClass.objectInstance
            ?: runCatching { kClass.java.getDeclaredField("INSTANCE").get(null) }.getOrNull()
            ?: kClass.createInstance()
    } as T
}

@Suppress("UNCHECKED_CAST")
fun <V> KProperty<V>.serializer(): KSerializer<V> {
    return SerializersModuleKt.getSerializersModule().serializer(returnType) as KSerializer<V>
}
