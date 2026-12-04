package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ui.PortalText

enum class SubmissionStatus {
    PENDING,
    APPROVED,
    REJECTED;

    fun label(language: PortalLanguage): String = when (this) {
        PENDING -> PortalText.tr(language, "На розгляді", "In Prüfung", "Pending Review", "בבדיקה", "En attente", "На рассмотрении")
        APPROVED -> PortalText.tr(language, "Опубліковано", "Veröffentlicht", "Published", "פורסם", "Publié", "Опубликовано")
        REJECTED -> PortalText.tr(language, "Відхилено", "Abgelehnt", "Rejected", "נדחה", "Refusé", "Отклонено")
    }

    companion object {
        fun fromName(name: String): SubmissionStatus =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: PENDING
    }
}

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String = "",
    val phone: String = "",
    val birthdayDayMonth: String = "", // e.g., "19.12" (optional)
    val birthYear: String = "", // e.g., "1995" (optional)
    val postalAddress: String = "", // Shipping address for postal gifts / giveaways
    val giftPreferences: String = "", // Optional note/wishes for giveaways
    val wantsNewDealAlerts: Boolean = true,
    val isActive: Boolean = true,
    val bonusPoints: Int = 25,
    val checkInStreak: Int = 0,
    val lastCheckInDayEpoch: Long = 0L,
    val inviteCode: String = "",
    val invitedFriendsCount: Int = 0,
    val passwordHash: String,
    val passwordSalt: String,
    val recoveryCodeHash: String = "",
    val recoveryExpiresAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_submissions")
data class UserSubmissionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val authorName: String,
    val authorContact: String,
    val title: String,
    val category: String = DealCategory.GRATISPROBEN.name,
    val brandName: String = "",
    val summary: String,
    val description: String = "",
    val promoCode: String = "",
    val targetUrl: String = "",
    val imageUri: String = "",
    val status: String = SubmissionStatus.PENDING.name,
    val isEnabled: Boolean = true,
    val adminNote: String = "",
    val publishedDealId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "giveaways")
data class GiveawayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val prizeDescription: String,
    val emoji: String = "🎁",
    val drawDateLabel: String = "",
    val minPointsRequired: Int = 0,
    val isActive: Boolean = true,
    val winnerUserId: Long? = null,
    val winnerName: String = "",
    val winnerContactSummary: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "giveaway_entries")
data class GiveawayEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val giveawayId: Long,
    val userId: Long,
    val userName: String,
    val contactInfo: String,
    val postalAddress: String,
    val createdAt: Long = System.currentTimeMillis()
)
