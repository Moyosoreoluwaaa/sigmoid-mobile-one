package com.example.data.local

import androidx.room.TypeConverter
import com.example.domain.model.Option
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class Converters {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    @TypeConverter
    fun fromOptionsList(options: List<Option>): String {
        val type = Types.newParameterizedType(List::class.java, Option::class.java)
        val adapter = moshi.adapter<List<Option>>(type)
        return adapter.toJson(options)
    }

    @TypeConverter
    fun toOptionsList(optionsJson: String): List<Option> {
        val type = Types.newParameterizedType(List::class.java, Option::class.java)
        val adapter = moshi.adapter<List<Option>>(type)
        return adapter.fromJson(optionsJson) ?: emptyList()
    }

    @TypeConverter
    fun fromStringList(list: List<String>): String {
        val type = Types.newParameterizedType(List::class.java, String::class.java)
        val adapter = moshi.adapter<List<String>>(type)
        return adapter.toJson(list)
    }

    @TypeConverter
    fun toStringList(listJson: String): List<String> {
        val type = Types.newParameterizedType(List::class.java, String::class.java)
        val adapter = moshi.adapter<List<String>>(type)
        return adapter.fromJson(listJson) ?: emptyList()
    }

    @TypeConverter
    fun fromIntList(list: List<Int>): String {
        val type = Types.newParameterizedType(List::class.java, Int::class.javaObjectType)
        val adapter = moshi.adapter<List<Int>>(type)
        return adapter.toJson(list)
    }

    @TypeConverter
    fun toIntList(listJson: String): List<Int> {
        val type = Types.newParameterizedType(List::class.java, Int::class.javaObjectType)
        val adapter = moshi.adapter<List<Int>>(type)
        return adapter.fromJson(listJson) ?: emptyList()
    }

    @TypeConverter
    fun fromSeriesMap(map: Map<String, List<Int>>): String {
        val type = Types.newParameterizedType(
            Map::class.java,
            String::class.java,
            Types.newParameterizedType(List::class.java, Int::class.javaObjectType)
        )
        val adapter = moshi.adapter<Map<String, List<Int>>>(type)
        return adapter.toJson(map)
    }

    @TypeConverter
    fun toSeriesMap(mapJson: String): Map<String, List<Int>> {
        val type = Types.newParameterizedType(
            Map::class.java,
            String::class.java,
            Types.newParameterizedType(List::class.java, Int::class.javaObjectType)
        )
        val adapter = moshi.adapter<Map<String, List<Int>>>(type)
        return adapter.fromJson(mapJson) ?: emptyMap()
    }
}
