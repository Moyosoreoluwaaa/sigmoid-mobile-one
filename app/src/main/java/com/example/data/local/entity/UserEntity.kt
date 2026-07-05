package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.UserProfile

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val email: String,
    val name: String,
    val handle: String,
    val avatar: String,
    val accuracy: Int,
    val historyValues: List<Int>,
    val historyMonths: List<String>
) {
    fun toDomain(): UserProfile = UserProfile(
        name = name,
        handle = handle,
        accuracy = accuracy,
        historyValues = historyValues,
        historyMonths = historyMonths
    )

    companion object {
        fun fromDomain(uid: String, email: String, profile: UserProfile): UserEntity = UserEntity(
            uid = uid,
            email = email,
            name = profile.name,
            handle = profile.handle,
            avatar = "https://api.dicebear.com/7.x/adventurer/svg?seed=${profile.name.replace(" ", "")}",
            accuracy = profile.accuracy,
            historyValues = profile.historyValues,
            historyMonths = profile.historyMonths
        )
    }
}
