// ProvinceEntity.kt
package com.example.bdiatlas.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import androidx.room.ForeignKey


@Entity(
    tableName = "provinces",
    indices = [Index(value = ["name"], unique = true)]
)
data class ProvinceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String
)



@Entity(
    tableName = "communes",
    foreignKeys = [
        ForeignKey(
            entity = ProvinceEntity::class,
            parentColumns = ["id"],
            childColumns = ["provinceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("provinceId"), Index(value = ["name","provinceId"], unique = true)]
)
data class CommuneEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val provinceId: Int
)
