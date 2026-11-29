package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.TempleChimePlayer
import com.example.data.SettingsRepository
import com.example.data.TikFinityWebSocketClient
import com.example.model.AudienceStatistics
import com.example.model.ConnectionStatus
import com.example.model.ContributorStats
import com.example.model.EngagementPoint
import com.example.model.EventType
import com.example.model.LiveEventLog
import com.example.model.LiveUiState
import com.example.model.ParsedTikTokEvent
import com.example.model.SeatSlot
import com.example.model.SparkleEffect
import com.example.model.ViewerAvatar
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.random.Random

class LiveViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepo = SettingsRepository(application.applicationContext)
    private val wsClient = TikFinityWebSocketClient(viewModelScope)
    private val chimePlayer = TempleChimePlayer(viewModelScope)

    private val _uiState = MutableStateFlow(LiveUiState())
    val uiState: StateFlow<LiveUiState> = _uiState.asStateFlow()

    // 5 rows x 6 cols staggered mat seats (percentages inside the Dhamma mat)
    private val seatSlots: MutableList<SeatSlot> = mutableListOf()
    private val activeViewers = LinkedHashMap<String, ViewerAvatar>()
    private val contributorMap = LinkedHashMap<String, ContributorStats>()
    private val eventTimestamps = mutableListOf<Long>()

    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    private var currentBucket = MutableBucket(label = currentBucketLabel())
    private val completedBuckets = ArrayDeque<EngagementPoint>()

    private var toastJob: Job? = null
    private var demoStreamJob: Job? = null
    private var sessionStartMs = System.currentTimeMillis()
    private var lastLiveViewerCount = 0

    private data class SampleUser(val name: String, val isFemale: Boolean)

    private val sampleUsers = listOf(
        SampleUser("မောင်မောင်", false),
        SampleUser("မေသူ", true),
        SampleUser("ကိုကျော်", false),
        SampleUser("စုစု", true),
        SampleUser("အောင်အောင်", false),
        SampleUser("သီတာ", true),
        SampleUser("မင်းခန့်", false),
        SampleUser("ခင်နှင်းဝေ", true),
        SampleUser("ဇော်မျိုး", false),
        SampleUser("အိအိမွန်", true),
        SampleUser("ရန်ကုန်သားလေး", false),
        SampleUser("မန္တလေးသူ", true)
    )

    private val sampleComments = listOf(
        "သာဓု... သာဓု... သာဓု 🙏",
        "မင်္ဂလာနံနက်ခင်းပါ 🙏",
        "တရားတော် နာယူနေပါတယ်",
        "ကိုယ်စိတ်နှစ်ဖြာ ကျန်းမာကြပါစေ",
        "သာဓုခေါ်ဆိုပါတယ် ဘုရား 🙏",
        "အေးချမ်းလိုက်တာနော် ✨"
    )

    private val sampleGifts = listOf(
        "Lotus Offering 🪷" to 10,
        "Golden Candle 🕯️" to 5,
        "Rose Bouquet 🌹" to 1,
        "Dhamma Lantern 🏮" to 25
    )

    init {
        generateMatSeats()
        seedInitialVelocityHistory()
        observeSettingsAndSocket()
        startTickerLoops()
        seedInitialPeacefulListeners()
    }

    private fun generateMatSeats() {
        seatSlots.clear()
        val rows = 5
        val cols = 6
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val offsetX = if (r % 2 == 1) 4f else -4f
                val x = (14f + (c * (72f / (cols - 1))) + offsetX + (Random.nextFloat() * 2f - 1f))
                    .coerceIn(10f, 90f)
                val y = (23f + (r * 16.5f) + (Random.nextFloat() * 2f - 1f))
                    .coerceIn(18f, 92f)
                seatSlots.add(SeatSlot(id = "$r-$c", xPercent = x, yPercent = y, occupiedBy = null))
            }
        }
    }

    private fun seedInitialVelocityHistory() {
        completedBuckets.clear()
        val now = System.currentTimeMillis()
        for (i in 11 downTo 1) {
            completedBuckets.addLast(
                EngagementPoint(
                    bucketLabel = timeFormat.format(Date(now - i * 15_000L)),
                    comments = 0,
                    followsAndShares = 0,
                    gifts = 0,
                    likes = 0
                )
            )
        }
    }

    private fun observeSettingsAndSocket() {
        viewModelScope.launch {
            val saved = settingsRepo.settingsFlow.first()
            wsClient.setAutoReconnect(saved.autoReconnect)
            _uiState.update {
                it.copy(
                    wsUrl = saved.wsUrl,
                    chimeEnabled = saved.chimeEnabled,
                    autoReconnect = saved.autoReconnect
                )
            }
            wsClient.connect(saved.wsUrl)
        }

        viewModelScope.launch {
            wsClient.status.collect { socketStatus ->
                _uiState.update { state ->
                    val effectiveStatus = if (state.demoModeEnabled && socketStatus != ConnectionStatus.CONNECTED) {
                        ConnectionStatus.DEMO_ACTIVE
                    } else {
                        socketStatus
                    }
                    state.copy(connectionStatus = effectiveStatus)
                }
            }
        }

        viewModelScope.launch {
            wsClient.statusMessage.collect { msg ->
                _uiState.update { it.copy(connectionMessage = msg) }
            }
        }

        viewModelScope.launch {
            wsClient.events.collect { event ->
                when (event) {
                    is ParsedTikTokEvent.RoomViewerUpdate -> updateRoomViewerCount(event.viewerCount)
                    is ParsedTikTokEvent.ViewerInteraction -> processInteraction(event)
                }
            }
        }
    }

    private fun startTickerLoops() {
        // Rotate 15-second engagement velocity bucket & prune expired bubbles/sparkles
        viewModelScope.launch {
            var tickCounter = 0
            while (true) {
                delay(1000L)
                tickCounter++
                val now = System.currentTimeMillis()
                pruneTransientStageEffects(now)

                if (tickCounter % 15 == 0) {
                    rotateVelocityBucket()
                } else {
                    refreshStatistics()
                }
            }
        }
    }

    private fun seedInitialPeacefulListeners() {
        viewModelScope.launch {
            delay(550L)
            simulateEvent(EventType.FOLLOW)
            delay(950L)
            simulateEvent(EventType.COMMENT)
        }
    }

    fun connect(url: String) {
        val cleaned = url.trim()
        viewModelScope.launch {
            settingsRepo.saveWsUrl(cleaned)
        }
        _uiState.update { it.copy(wsUrl = cleaned) }
        wsClient.connect(cleaned)
    }

    fun disconnect() {
        wsClient.disconnect()
    }

    fun setAutoReconnect(enabled: Boolean) {
        wsClient.setAutoReconnect(enabled)
        _uiState.update { it.copy(autoReconnect = enabled) }
        viewModelScope.launch { settingsRepo.saveAutoReconnect(enabled) }
    }

    fun setChimeEnabled(enabled: Boolean) {
        _uiState.update { it.copy(chimeEnabled = enabled) }
        viewModelScope.launch { settingsRepo.saveChimeEnabled(enabled) }
    }

    fun toggleControlsOverlay() {
        _uiState.update { it.copy(showControlsOverlay = !it.showControlsOverlay) }
    }

    fun toggleCleanStageMode() {
        _uiState.update { it.copy(cleanStageMode = !it.cleanStageMode) }
    }

    fun setEventFilter(filter: EventType?) {
        _uiState.update { it.copy(selectedLogFilter = filter) }
    }

    fun toggleAutoDemoStream(enabled: Boolean) {
        demoStreamJob?.cancel()
        _uiState.update {
            val status = if (enabled && wsClient.status.value != ConnectionStatus.CONNECTED) {
                ConnectionStatus.DEMO_ACTIVE
            } else {
                wsClient.status.value
            }
            it.copy(demoModeEnabled = enabled, connectionStatus = status)
        }
        if (enabled) {
            demoStreamJob = viewModelScope.launch {
                while (true) {
                    delay(Random.nextLong(2200L, 4200L))
                    val roll = Random.nextInt(100)
                    val type = when {
                        roll < 42 -> EventType.COMMENT
                        roll < 68 -> EventType.FOLLOW
                        roll < 84 -> EventType.LIKE
                        roll < 94 -> EventType.GIFT
                        else -> EventType.SHARE
                    }
                    simulateEvent(type)
                }
            }
        }
    }

    fun simulateEvent(type: EventType) {
        // 60% chance an existing seated viewer sends a comment or like
        if ((type == EventType.COMMENT || type == EventType.LIKE) && activeViewers.isNotEmpty() && Random.nextFloat() < 0.6f) {
            val existing = activeViewers.values.elementAt(Random.nextInt(activeViewers.size))
            val comment = if (type == EventType.COMMENT) sampleComments.random() else ""
            processInteraction(
                ParsedTikTokEvent.ViewerInteraction(
                    userId = existing.id,
                    nickname = existing.name,
                    avatarUrl = existing.avatarUrl,
                    type = type,
                    comment = comment,
                    likeCount = if (type == EventType.LIKE) Random.nextInt(3, 18) else 1
                )
            )
            return
        }

        val sample = sampleUsers.random()
        val suffix = Random.nextInt(10, 99)
        val (giftName, giftValue) = sampleGifts.random()

        processInteraction(
            ParsedTikTokEvent.ViewerInteraction(
                userId = "${sample.name}_$suffix",
                nickname = sample.name,
                avatarUrl = null,
                type = type,
                comment = if (type == EventType.COMMENT) sampleComments.random() else "",
                giftName = if (type == EventType.GIFT) giftName else null,
                diamondCount = if (type == EventType.GIFT) giftValue else 0,
                likeCount = if (type == EventType.LIKE) Random.nextInt(5, 25) else 1
            )
        )
    }

    fun submitManualViewer(name: String, comment: String) {
        val cleanName = name.trim().ifBlank { "ဓမ္မမိတ်ဆွေ" }
        val cleanComment = comment.trim()
        val type = if (cleanComment.isNotEmpty()) EventType.COMMENT else EventType.FOLLOW
        processInteraction(
            ParsedTikTokEvent.ViewerInteraction(
                userId = cleanName,
                nickname = cleanName,
                avatarUrl = null,
                type = type,
                comment = cleanComment.ifBlank { "မင်္ဂလာနံနက်ခင်းပါ 🙏" }
            )
        )
    }

    fun clearHall() {
        activeViewers.clear()
        for (i in seatSlots.indices) {
            seatSlots[i] = seatSlots[i].copy(occupiedBy = null)
        }
        _uiState.update {
            it.copy(
                viewers = emptyList(),
                sparkles = emptyList()
            )
        }
        showWelcomeToast("ဓမ္မာရုံ နေရာများ ပြန်လည်ရှင်းလင်းပြီးပါပြီ")
        refreshStatistics()
    }

    fun resetStatistics() {
        contributorMap.clear()
        eventTimestamps.clear()
        sessionStartMs = System.currentTimeMillis()
        lastLiveViewerCount = activeViewers.size
        currentBucket = MutableBucket(label = currentBucketLabel())
        seedInitialVelocityHistory()
        _uiState.update {
            it.copy(
                eventLogs = emptyList(),
                lastStreamUpdateMs = 0L,
                isStreamActivelyUpdating = false,
                stats = AudienceStatistics(
                    seatedCount = activeViewers.size,
                    roomViewerCount = activeViewers.size,
                    peakConcurrent = activeViewers.size,
                    velocityHistory = completedBuckets.toList() + currentBucket.toPoint()
                )
            )
        }
    }

    private fun updateRoomViewerCount(viewerCount: Int) {
        val now = System.currentTimeMillis()
        lastLiveViewerCount = viewerCount
        _uiState.update {
            it.copy(
                lastStreamUpdateMs = now,
                isStreamActivelyUpdating = true
            )
        }
        refreshStatistics()
    }

    private fun processInteraction(event: ParsedTikTokEvent.ViewerInteraction) {
        val now = System.currentTimeMillis()
        val cleanName = event.nickname.trim().ifBlank { "ဓမ္မမိတ်ဆွေ" }
        val isGift = event.type == EventType.GIFT
        val existingViewer = activeViewers[event.userId]

        val viewer: ViewerAvatar
        if (existingViewer == null) {
            val seat = acquireSeat(event.userId)
            val newViewer = ViewerAvatar(
                id = event.userId,
                name = cleanName,
                avatarUrl = event.avatarUrl,
                seat = seat,
                isSeated = false,
                isVip = isGift,
                speechBubbleText = null,
                speechBubbleTimestampMs = 0L,
                commentCount = 0,
                giftCoins = 0,
                likeCount = 0,
                joinedAtMs = now,
                enterFromLeft = Random.nextBoolean()
            )
            activeViewers[event.userId] = newViewer
            viewer = newViewer

            // Transition from walking to sitting Anjali Mudra after walking duration
            viewModelScope.launch {
                delay(2350L)
                activeViewers[event.userId]?.let { current ->
                    activeViewers[event.userId] = current.copy(isSeated = true)
                    syncViewersToUi()
                }
            }
        } else {
            viewer = existingViewer
        }

        // Apply event updates to viewer
        var bubbleText: String? = viewer.speechBubbleText
        var bubbleTime = viewer.speechBubbleTimestampMs
        var isVip = viewer.isVip || isGift
        var commentInc = 0
        var giftCoinsInc = 0
        var likeInc = 0

        when (event.type) {
            EventType.FOLLOW -> {
                if (_uiState.value.chimeEnabled) chimePlayer.playGentleChime(isGift = false)
                showWelcomeToast("🙏 မင်္ဂလာနံနက်ခင်းပါ \"$cleanName\" ရေ... တရားနာယူရန် ကြိုဆိုပါတယ်")
                bubbleText = "မင်္ဂလာနံနက်ခင်းပါ 🙏"
                bubbleTime = now
                currentBucket.followsAndShares++
            }
            EventType.SHARE -> {
                showWelcomeToast("✨ \"$cleanName\" မှ တရားပွဲကို Share မျှဝေပေးပါသည်")
                bubbleText = "တရားတော် မျှဝေပါသည် ✨"
                bubbleTime = now
                currentBucket.followsAndShares++
            }
            EventType.JOIN -> {
                bubbleText = "တရားနာယူပါမည် 🙏"
                bubbleTime = now
                currentBucket.followsAndShares++
            }
            EventType.COMMENT -> {
                val text = event.comment.ifBlank { "သာဓု... သာဓု... သာဓု 🙏" }
                bubbleText = text
                bubbleTime = now
                commentInc = 1
                currentBucket.comments++
                if (text.contains("သာဓု")) {
                    addSparkle(viewer.seat.xPercent, viewer.seat.yPercent, "🙏")
                }
            }
            EventType.GIFT -> {
                isVip = true
                giftCoinsInc = event.diamondCount.coerceAtLeast(1)
                currentBucket.gifts++
                if (_uiState.value.chimeEnabled) chimePlayer.playGentleChime(isGift = true)
                addSparkle(viewer.seat.xPercent, viewer.seat.yPercent, "🪷")
                showWelcomeToast("✨ သာဓု... သာဓု... \"$cleanName\" ၏ ${event.giftName ?: "ပန်း၊ ဆီမီး"} ဒါနကုသိုလ် ✨")
                bubbleText = "ပန်းနှင့် ဆီမီး ပူဇော်ပါသည် 🪷"
                bubbleTime = now
            }
            EventType.LIKE -> {
                likeInc = event.likeCount.coerceAtLeast(1)
                currentBucket.likes += likeInc
                addSparkle(viewer.seat.xPercent, viewer.seat.yPercent, "✨")
            }
        }

        val updatedViewer = viewer.copy(
            avatarUrl = event.avatarUrl ?: viewer.avatarUrl,
            isVip = isVip,
            speechBubbleText = bubbleText,
            speechBubbleTimestampMs = bubbleTime,
            commentCount = viewer.commentCount + commentInc,
            giftCoins = viewer.giftCoins + giftCoinsInc,
            likeCount = viewer.likeCount + likeInc
        )
        activeViewers[event.userId] = updatedViewer

        // Update persistent session contributor stats
        val prevStats = contributorMap[event.userId]
        val newComments = (prevStats?.comments ?: 0) + commentInc
        val newGifts = (prevStats?.gifts ?: 0) + if (isGift) 1 else 0
        val newDiamonds = (prevStats?.diamondTotal ?: 0) + giftCoinsInc
        val newLikes = (prevStats?.likes ?: 0) + likeInc
        val score = (newComments * 5) + (newDiamonds * 10) + (newLikes) + (if (event.type == EventType.FOLLOW) 4 else 0) + (if (event.type == EventType.SHARE) 6 else 0)

        contributorMap[event.userId] = ContributorStats(
            userId = event.userId,
            name = cleanName,
            avatarUrl = updatedViewer.avatarUrl,
            isVip = (prevStats?.isVip == true) || isVip,
            comments = newComments,
            gifts = newGifts,
            diamondTotal = newDiamonds,
            likes = newLikes,
            engagementScore = score
        )

        eventTimestamps.add(now)

        // Append to live event log (capped at 150 newest entries)
        val logMsg = when (event.type) {
            EventType.COMMENT -> event.comment.ifBlank { "သာဓု 🙏" }
            EventType.FOLLOW -> "Joined & followed the Dhamma Hall"
            EventType.SHARE -> "Shared the live Dhamma session"
            EventType.JOIN -> "Entered the Dhamma Hall"
            EventType.GIFT -> "Offered ${event.giftName ?: "Lotus"} (${event.diamondCount}💎)"
            EventType.LIKE -> "Sent ${event.likeCount} likes"
        }

        val logEntry = LiveEventLog(
            id = UUID.randomUUID().toString(),
            userId = event.userId,
            userName = cleanName,
            avatarUrl = updatedViewer.avatarUrl,
            type = event.type,
            message = logMsg,
            giftName = event.giftName,
            diamondValue = event.diamondCount,
            likeCount = event.likeCount,
            timestampMs = now
        )

        _uiState.update { state ->
            state.copy(
                viewers = activeViewers.values.toList(),
                eventLogs = (listOf(logEntry) + state.eventLogs).take(150),
                lastStreamUpdateMs = now,
                isStreamActivelyUpdating = true
            )
        }
        refreshStatistics()
    }

    private fun acquireSeat(userId: String): SeatSlot {
        val existingIndex = seatSlots.indexOfFirst { it.occupiedBy == userId }
        if (existingIndex >= 0) return seatSlots[existingIndex]

        val freeIndices = seatSlots.indices.filter { seatSlots[it].occupiedBy == null }
        if (freeIndices.isNotEmpty()) {
            val chosenIdx = freeIndices.random()
            val updated = seatSlots[chosenIdx].copy(occupiedBy = userId)
            seatSlots[chosenIdx] = updated
            return updated
        }

        // Recycle earliest viewer's seat
        val oldestKey = activeViewers.keys.firstOrNull()
        if (oldestKey != null) {
            val oldViewer = activeViewers.remove(oldestKey)
            if (oldViewer != null) {
                val slotIndex = seatSlots.indexOfFirst { it.id == oldViewer.seat.id }
                if (slotIndex >= 0) {
                    val updated = seatSlots[slotIndex].copy(occupiedBy = userId)
                    seatSlots[slotIndex] = updated
                    return updated
                }
            }
        }
        val fallback = seatSlots[0].copy(occupiedBy = userId)
        seatSlots[0] = fallback
        return fallback
    }

    private fun addSparkle(xPercent: Float, yPercent: Float, emoji: String) {
        val now = System.currentTimeMillis()
        val newSparkles = (0 until 4).map {
            SparkleEffect(
                id = UUID.randomUUID().toString(),
                xPercent = (xPercent + (Random.nextFloat() * 12f - 6f)).coerceIn(5f, 95f),
                yPercent = (yPercent - 6f - Random.nextFloat() * 8f).coerceIn(5f, 95f),
                emoji = emoji,
                createdAtMs = now
            )
        }
        _uiState.update { state ->
            state.copy(sparkles = (state.sparkles + newSparkles).takeLast(32))
        }
    }

    private fun showWelcomeToast(message: String) {
        _uiState.update { it.copy(welcomeToast = message) }
        toastJob?.cancel()
        toastJob = viewModelScope.launch {
            delay(4200L)
            _uiState.update { it.copy(welcomeToast = null) }
        }
    }

    private fun pruneTransientStageEffects(now: Long) {
        var viewersChanged = false
        for ((key, v) in activeViewers) {
            if (v.speechBubbleText != null && now - v.speechBubbleTimestampMs > 4500L) {
                activeViewers[key] = v.copy(speechBubbleText = null)
                viewersChanged = true
            }
        }
        _uiState.update { state ->
            val filteredSparkles = state.sparkles.filter { now - it.createdAtMs < 2400L }
            if (viewersChanged || filteredSparkles.size != state.sparkles.size) {
                state.copy(
                    viewers = if (viewersChanged) activeViewers.values.toList() else state.viewers,
                    sparkles = filteredSparkles
                )
            } else {
                state
            }
        }
    }

    private fun syncViewersToUi() {
        _uiState.update { it.copy(viewers = activeViewers.values.toList()) }
    }

    private fun rotateVelocityBucket() {
        completedBuckets.addLast(currentBucket.toPoint())
        while (completedBuckets.size > 11) {
            completedBuckets.removeFirst()
        }
        currentBucket = MutableBucket(label = currentBucketLabel())
        refreshStatistics()
    }

    private fun refreshStatistics() {
        val now = System.currentTimeMillis()
        val oneMinAgo = now - 60_000L
        eventTimestamps.removeAll { it < oneMinAgo }

        val logs = _uiState.value.eventLogs
        val seatedCount = activeViewers.size
        val roomViewers = maxOf(lastLiveViewerCount, seatedCount)
        val prevPeak = _uiState.value.stats.peakConcurrent
        val peak = maxOf(prevPeak, roomViewers)

        val totalComments = contributorMap.values.sumOf { it.comments }
        val totalGifts = contributorMap.values.sumOf { it.gifts }
        val totalDiamonds = contributorMap.values.sumOf { it.diamondTotal }
        val totalLikes = contributorMap.values.sumOf { it.likes.toLong() }
        val totalFollows = logs.count { it.type == EventType.FOLLOW }
        val totalShares = logs.count { it.type == EventType.SHARE }
        val uniqueJoined = contributorMap.size

        val interactingUsers = contributorMap.values.count {
            it.comments > 0 || it.gifts > 0 || it.likes > 0
        }
        val engagementRate = if (uniqueJoined > 0) {
            ((interactingUsers.toFloat() / uniqueJoined.toFloat()) * 100f).coerceIn(0f, 100f)
        } else 0f

        val topContributors = contributorMap.values
            .sortedByDescending { it.engagementScore }
            .take(15)

        val history = completedBuckets.toList() + currentBucket.toPoint()

        _uiState.update { state ->
            val activelyUpdating = state.lastStreamUpdateMs > 0L && (now - state.lastStreamUpdateMs) <= 6_000L
            state.copy(
                isStreamActivelyUpdating = activelyUpdating,
                stats = AudienceStatistics(
                    seatedCount = seatedCount,
                    roomViewerCount = roomViewers,
                    peakConcurrent = peak,
                    totalUniqueJoined = uniqueJoined,
                    totalComments = totalComments,
                    totalFollows = totalFollows,
                    totalShares = totalShares,
                    totalGifts = totalGifts,
                    totalDiamonds = totalDiamonds,
                    totalLikes = totalLikes,
                    engagementRatePercent = engagementRate,
                    eventsPerMinute = eventTimestamps.size.toFloat(),
                    velocityHistory = history,
                    topContributors = topContributors
                )
            )
        }
    }

    private fun currentBucketLabel(): String = timeFormat.format(Date())

    private class MutableBucket(
        val label: String,
        var comments: Int = 0,
        var followsAndShares: Int = 0,
        var gifts: Int = 0,
        var likes: Int = 0
    ) {
        fun toPoint() = EngagementPoint(
            bucketLabel = label,
            comments = comments,
            followsAndShares = followsAndShares,
            gifts = gifts,
            likes = likes
        )
    }

    override fun onCleared() {
        super.onCleared()
        wsClient.disconnect()
    }
}
