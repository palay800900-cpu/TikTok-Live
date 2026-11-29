package com.example.model

enum class EventType {
    FOLLOW,
    COMMENT,
    GIFT,
    SHARE,
    LIKE,
    JOIN
}

enum class ConnectionStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    DEMO_ACTIVE,
    ERROR
}

data class SeatSlot(
    val id: String,
    val xPercent: Float,
    val yPercent: Float,
    val occupiedBy: String? = null
)

data class ViewerAvatar(
    val id: String,
    val name: String,
    val avatarUrl: String?,
    val seat: SeatSlot,
    val isSeated: Boolean,
    val isVip: Boolean,
    val speechBubbleText: String?,
    val speechBubbleTimestampMs: Long,
    val commentCount: Int,
    val giftCoins: Int,
    val likeCount: Int,
    val joinedAtMs: Long,
    val enterFromLeft: Boolean
)

data class SparkleEffect(
    val id: String,
    val xPercent: Float,
    val yPercent: Float,
    val emoji: String,
    val createdAtMs: Long
)

data class LiveEventLog(
    val id: String,
    val userId: String,
    val userName: String,
    val avatarUrl: String?,
    val type: EventType,
    val message: String,
    val giftName: String? = null,
    val diamondValue: Int = 0,
    val likeCount: Int = 1,
    val timestampMs: Long
)

data class EngagementPoint(
    val bucketLabel: String,
    val comments: Int,
    val followsAndShares: Int,
    val gifts: Int,
    val likes: Int
)

data class ContributorStats(
    val userId: String,
    val name: String,
    val avatarUrl: String?,
    val isVip: Boolean,
    val comments: Int,
    val gifts: Int,
    val diamondTotal: Int,
    val likes: Int,
    val engagementScore: Int
)

data class AudienceStatistics(
    val seatedCount: Int = 0,
    val roomViewerCount: Int = 0,
    val peakConcurrent: Int = 0,
    val totalUniqueJoined: Int = 0,
    val totalComments: Int = 0,
    val totalFollows: Int = 0,
    val totalShares: Int = 0,
    val totalGifts: Int = 0,
    val totalDiamonds: Int = 0,
    val totalLikes: Long = 0L,
    val engagementRatePercent: Float = 0f,
    val eventsPerMinute: Float = 0f,
    val velocityHistory: List<EngagementPoint> = emptyList(),
    val topContributors: List<ContributorStats> = emptyList()
)

sealed class ParsedTikTokEvent {
    data class ViewerInteraction(
        val userId: String,
        val nickname: String,
        val avatarUrl: String?,
        val type: EventType,
        val comment: String = "",
        val giftName: String? = null,
        val diamondCount: Int = 0,
        val likeCount: Int = 1
    ) : ParsedTikTokEvent()

    data class RoomViewerUpdate(
        val viewerCount: Int
    ) : ParsedTikTokEvent()
}

data class LiveUiState(
    val wsUrl: String = "ws://localhost:21213/",
    val connectionStatus: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val connectionMessage: String? = null,
    val autoReconnect: Boolean = true,
    val chimeEnabled: Boolean = true,
    val demoModeEnabled: Boolean = false,
    val showControlsOverlay: Boolean = true,
    val cleanStageMode: Boolean = false,
    val viewers: List<ViewerAvatar> = emptyList(),
    val sparkles: List<SparkleEffect> = emptyList(),
    val welcomeToast: String? = null,
    val eventLogs: List<LiveEventLog> = emptyList(),
    val selectedLogFilter: EventType? = null,
    val lastStreamUpdateMs: Long = 0L,
    val isStreamActivelyUpdating: Boolean = false,
    val stats: AudienceStatistics = AudienceStatistics()
)
