package dev.prateekthakur.paperlite.data.room.database

import androidx.room.TypeConverter
import dev.prateekthakur.paperlite.domain.model.ContentBlockType

class Converters {

    @TypeConverter
    fun fromContentBlockType(type: ContentBlockType): String = type.name

    @TypeConverter
    fun toContentBlockType(name: String): ContentBlockType = ContentBlockType.valueOf(name)
}