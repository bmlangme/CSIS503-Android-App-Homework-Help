package com.example.homeworkhelpapp.data

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {

    private val gson = Gson()

    @TypeConverter
    fun fromActionStepList(actions: List<ActionStepEntity>): String {
        return gson.toJson(actions)
    }

    @TypeConverter
    fun toActionStepList(json: String): List<ActionStepEntity> {
        if (json.isBlank()) return emptyList()
        val type = object : TypeToken<List<ActionStepEntity>>() {}.type
        return gson.fromJson(json, type)
    }
}
