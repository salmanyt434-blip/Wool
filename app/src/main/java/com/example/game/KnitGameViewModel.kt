package com.example.game

import android.app.Activity
import android.app.Application
import android.view.View
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameRepository
import com.example.data.local.GameDatabase
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerWalletState
import com.example.data.local.WalletPreferences
import com.example.monetization.AdMobManager
import com.example.monetization.AdMobStatus
import com.example.monetization.BillingConnectionState
import com.example.monetization.BillingManager
import com.example.monetization.StoreProduct
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class PlayStatus {
    PLAYING,
    DOCK_FULL,
    WON,
}

data class GameUiState(
    val level: KnitLevelDefinition = LevelCatalog.levels.first(),
    val rows: Int = 20,
    val cols: Int = 20,
    val cells: List<KnitCell> = emptyList(),
    val activeSlots: List<ActiveSlot> = emptyList(),
    val boardColumns: List<List<SpoolItem>> = emptyList(),
    val flyingStrands: List<FlyingStrand> = emptyList(),
    val callouts: List<CalloutBadge> = emptyList(),
    val totalStitches: Int = 0,
    val unraveledStitches: Int = 0,
    val score: Int = 0,
    val combo: Int = 0,
    val status: PlayStatus = PlayStatus.PLAYING,
    val showTutorialHand: Boolean = true,
    val extraSlotUnlockedThisLevel: Boolean = false,
    val highlightedColumnIndex: Int? = null,
) {
    val progressFraction: Float
        get() = if (totalStitches == 0) 0f else unraveledStitches.toFloat() / totalStitches.toFloat()

    val remainingStitches: Int
        get() = (totalStitches - unraveledStitches).coerceAtLeast(0)
}

class KnitGameViewModel(application: Application) : AndroidViewModel(application) {

    private val database = GameDatabase.getInstance(application)
    private val walletPreferences = WalletPreferences(application)
    val repository = GameRepository(database.gameDao(), walletPreferences)
    val billingManager = BillingManager(application, repository)
    val adMobManager = AdMobManager(application)
    private val soundHaptics = SoundHapticsHelper()

    val walletState: StateFlow<PlayerWalletState> = repository.walletFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PlayerWalletState(),
    )

    val levelProgressList: StateFlow<List<LevelProgressEntity>> = repository.levelProgressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val billingConnectionState: StateFlow<BillingConnectionState> = billingManager.connectionState
    val storeProducts: StateFlow<List<StoreProduct>> = billingManager.products
    val adMobStatus: StateFlow<AdMobStatus> = adMobManager.status

    private val _gameState = MutableStateFlow(GameUiState())
    val gameState: StateFlow<GameUiState> = _gameState.asStateFlow()

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val toastMessages: SharedFlow<String> = _toastMessages.asSharedFlow()

    private var tickerJob: Job? = null
    private var nextEffectId = 1L
    private var stalledTicks = 0
    private var hasPlayedWinSound = false

    init {
        viewModelScope.launch {
            repository.ensureLevelsSeeded(LevelCatalog.levels.size)
        }
        billingManager.startConnection()
        adMobManager.initialize()

        viewModelScope.launch {
            billingManager.billingEvents.collect { msg ->
                _toastMessages.tryEmit(msg)
            }
        }

        viewModelScope.launch {
            walletState.collect { wallet ->
                if (_gameState.value.cells.isEmpty()) {
                    loadLevel(wallet.currentLevel, permanentExtraSlot = wallet.permanentExtraSlotUnlocked)
                } else if (wallet.permanentExtraSlotUnlocked && !_gameState.value.extraSlotUnlockedThisLevel) {
                    unlockExtraSlotInternal()
                }
            }
        }
    }

    fun loadLevel(levelNumber: Int, permanentExtraSlot: Boolean = walletState.value.permanentExtraSlotUnlocked) {
        val level = LevelCatalog.getLevel(levelNumber)
        val generated = PuzzleGenerator.generate(level)
        val hasExtraSlot = permanentExtraSlot

        val slots = listOf(
            ActiveSlot(index = 0, spool = null, isExtraSlot = false, isUnlocked = true),
            ActiveSlot(index = 1, spool = null, isExtraSlot = false, isUnlocked = true),
            ActiveSlot(index = 2, spool = null, isExtraSlot = false, isUnlocked = true),
            ActiveSlot(index = 3, spool = null, isExtraSlot = false, isUnlocked = true),
            ActiveSlot(index = 4, spool = null, isExtraSlot = true, isUnlocked = hasExtraSlot),
        )

        stalledTicks = 0
        hasPlayedWinSound = false

        _gameState.value = GameUiState(
            level = level,
            rows = generated.rows,
            cols = generated.cols,
            cells = generated.cells,
            activeSlots = slots,
            boardColumns = generated.columns,
            flyingStrands = emptyList(),
            callouts = emptyList(),
            totalStitches = generated.totalStitches,
            unraveledStitches = 0,
            score = 0,
            combo = 0,
            status = PlayStatus.PLAYING,
            showTutorialHand = levelNumber == 1,
            extraSlotUnlockedThisLevel = hasExtraSlot,
            highlightedColumnIndex = null,
        )

        viewModelScope.launch {
            repository.setCurrentLevel(level.levelNumber)
        }

        startUnravelTicker()
    }

    fun tapFrontSpool(columnIndex: Int, view: View?) {
        val current = _gameState.value
        if (current.status != PlayStatus.PLAYING) return

        val col = current.boardColumns.getOrNull(columnIndex) ?: return
        val frontSpool = col.firstOrNull() ?: return
        val targetSlot = current.activeSlots.firstOrNull { it.isUnlocked && it.spool == null }

        if (targetSlot == null) {
            _toastMessages.tryEmit("Spool dock is full! Unlock +1 or use Clear Slot.")
            return
        }

        val wallet = walletState.value
        soundHaptics.playSpoolPick(view, wallet.soundEnabled, wallet.hapticsEnabled)

        val updatedColumns = current.boardColumns.mapIndexed { idx, list ->
            if (idx == columnIndex) {
                list.drop(1).mapIndexed { depth, item -> item.copy(depthIndex = depth) }
            } else {
                list
            }
        }

        val hasExposedMatch = hasExposedColor(current.cells, current.rows, current.cols, frontSpool.color)
        val updatedSlots = current.activeSlots.map { slot ->
            if (slot.index == targetSlot.index) {
                slot.copy(spool = frontSpool, isRolling = hasExposedMatch)
            } else {
                slot
            }
        }

        stalledTicks = 0
        _gameState.value = current.copy(
            activeSlots = updatedSlots,
            boardColumns = updatedColumns,
            showTutorialHand = false,
            highlightedColumnIndex = null,
        )
    }

    fun tapTapestryColor(color: YarnColor, view: View?) {
        val current = _gameState.value
        if (current.status != PlayStatus.PLAYING) return

        // If a front-row spool already matches the tapped tapestry color, pick it & start rolling!
        val frontMatchingCol = current.boardColumns.indexOfFirst { col ->
            col.firstOrNull()?.color == color
        }
        if (frontMatchingCol != -1) {
            tapFrontSpool(frontMatchingCol, view)
            return
        }

        // If a spool of this color is already in the dock, pulse it
        val inDock = current.activeSlots.any { it.isUnlocked && it.spool?.color == color }
        if (inDock) {
            _toastMessages.tryEmit("${color.label} spool is already rolling in your dock!")
            return
        }

        // Otherwise highlight whichever column holds this color deeper in the queue
        val deeperCol = current.boardColumns.indexOfFirst { col ->
            col.any { it.color == color }
        }
        if (deeperCol != -1) {
            _gameState.update { it.copy(highlightedColumnIndex = deeperCol) }
            _toastMessages.tryEmit("Clear the front spool in column ${deeperCol + 1} to reach ${color.label}!")
        }
    }

    private fun isOpenOrUnraveled(cellMap: HashMap<Int, KnitCell>, cols: Int, r: Int, c: Int): Boolean {
        val neighbor = cellMap[r * cols + c]
        return neighbor == null || neighbor.isUnraveled
    }

    private fun hasExposedColor(cells: List<KnitCell>, rows: Int, cols: Int, color: YarnColor): Boolean {
        val cellMap = HashMap<Int, KnitCell>(cells.size)
        cells.forEach { cellMap[it.row * cols + it.col] = it }
        for (cell in cells) {
            if (!cell.isUnraveled && cell.color == color) {
                val r = cell.row
                val c = cell.col
                val exposed = r == rows - 1 ||
                    (r + 1 < rows && isOpenOrUnraveled(cellMap, cols, r + 1, c)) ||
                    (r - 1 >= 0 && isOpenOrUnraveled(cellMap, cols, r - 1, c)) ||
                    (c - 1 >= 0 && isOpenOrUnraveled(cellMap, cols, r, c - 1)) ||
                    (c + 1 < cols && isOpenOrUnraveled(cellMap, cols, r, c + 1))
                if (exposed) return true
            }
        }
        return false
    }

    private fun startUnravelTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (isActive) {
                delay(55L)
                stepUnravelFrame()
            }
        }
    }

    private fun stepUnravelFrame() {
        val current = _gameState.value
        if (current.status != PlayStatus.PLAYING) return

        val now = System.currentTimeMillis()
        val liveStrands = current.flyingStrands.filter { now - it.createdAtMs < 360L }.toMutableList()
        val liveCallouts = current.callouts.filter { now - it.createdAtMs < 1100L }.toMutableList()

        val cells = current.cells.toMutableList()
        val slots = current.activeSlots.toMutableList()
        var unraveledDelta = 0
        var scoreDelta = 0
        var combo = current.combo
        var coinsEarned = 0
        var anyCompletedThisTick = false

        val cellMap = HashMap<Int, KnitCell>(cells.size)
        cells.forEach { cellMap[it.row * current.cols + it.col] = it }

        fun isExposed(r: Int, c: Int): Boolean {
            if (r == current.rows - 1) return true
            if (r + 1 < current.rows && isOpenOrUnraveled(cellMap, current.cols, r + 1, c)) return true
            if (r - 1 >= 0 && isOpenOrUnraveled(cellMap, current.cols, r - 1, c)) return true
            if (c - 1 >= 0 && isOpenOrUnraveled(cellMap, current.cols, r, c - 1)) return true
            if (c + 1 < current.cols && isOpenOrUnraveled(cellMap, current.cols, r, c + 1)) return true
            return false
        }

        for (i in slots.indices) {
            val slot = slots[i]
            val spool = slot.spool
            if (spool == null) {
                if (slot.isRolling) slots[i] = slot.copy(isRolling = false)
                continue
            }
            if (spool.remainingStitches <= 0) {
                slots[i] = slot.copy(spool = null, isRolling = false)
                continue
            }

            var matchIdx = -1
            for (r in current.rows - 1 downTo 0) {
                for (c in 0 until current.cols) {
                    val cell = cellMap[r * current.cols + c] ?: continue
                    if (!cell.isUnraveled && cell.color == spool.color && isExposed(r, c)) {
                        matchIdx = r * current.cols + c
                        break
                    }
                }
                if (matchIdx != -1) break
            }

            if (matchIdx != -1) {
                val matched = cellMap[matchIdx]!!
                val updatedCell = matched.copy(isUnraveled = true)
                cellMap[matchIdx] = updatedCell
                val listPos = cells.indexOfFirst { it.row == matched.row && it.col == matched.col }
                if (listPos >= 0) cells[listPos] = updatedCell

                liveStrands.add(
                    FlyingStrand(
                        id = nextEffectId++,
                        fromRow = matched.row,
                        fromCol = matched.col,
                        toSlotIndex = slot.index,
                        color = spool.color,
                        createdAtMs = now,
                    ),
                )

                unraveledDelta++
                scoreDelta += 10 + combo * 2
                val newRem = spool.remainingStitches - 1
                if (newRem <= 0) {
                    slots[i] = slot.copy(spool = null, isRolling = false)
                    combo++
                    coinsEarned += 10
                    anyCompletedThisTick = true
                    val label = when {
                        combo >= 4 -> "SO SATISFYING!"
                        combo % 2 == 0 -> "Best!"
                        else -> "Awesome!"
                    }
                    liveCallouts.add(
                        CalloutBadge(
                            id = nextEffectId++,
                            text = label,
                            color = spool.color,
                            createdAtMs = now,
                        ),
                    )
                } else {
                    slots[i] = slot.copy(
                        spool = spool.copy(remainingStitches = newRem),
                        isRolling = true,
                    )
                }
            } else {
                slots[i] = slot.copy(isRolling = false)
            }
        }

        val newUnraveled = current.unraveledStitches + unraveledDelta
        val wallet = walletState.value

        if (unraveledDelta > 0) {
            stalledTicks = 0
            if (anyCompletedThisTick) {
                soundHaptics.playSpoolComplete(null, wallet.soundEnabled, wallet.hapticsEnabled)
            } else if (newUnraveled % 3 == 0) {
                soundHaptics.playStitchTick(wallet.soundEnabled)
            }
        } else {
            val allUnlockedOccupied = slots.filter { it.isUnlocked }.all { it.spool != null }
            if (allUnlockedOccupied && liveStrands.isEmpty() && newUnraveled < current.totalStitches) {
                stalledTicks++
            } else {
                stalledTicks = 0
            }
        }

        if (coinsEarned > 0) {
            viewModelScope.launch { repository.addCoins(coinsEarned) }
        }

        val won = newUnraveled >= current.totalStitches && current.totalStitches > 0
        val dockFull = !won && stalledTicks >= 10

        val nextStatus = when {
            won -> PlayStatus.WON
            dockFull -> PlayStatus.DOCK_FULL
            else -> PlayStatus.PLAYING
        }

        if (won && !hasPlayedWinSound) {
            hasPlayedWinSound = true
            soundHaptics.playLevelWin(null, wallet.soundEnabled, wallet.hapticsEnabled)
            val finalScore = current.score + scoreDelta + 250
            val stars = if (current.extraSlotUnlockedThisLevel && !wallet.permanentExtraSlotUnlocked) 2 else 3
            viewModelScope.launch {
                repository.recordLevelComplete(
                    levelNumber = current.level.levelNumber,
                    stars = stars,
                    score = finalScore,
                    totalLevels = LevelCatalog.levels.size,
                )
                repository.addCoins(60)
            }
        }

        _gameState.value = current.copy(
            cells = cells,
            activeSlots = slots,
            flyingStrands = liveStrands,
            callouts = liveCallouts,
            unraveledStitches = newUnraveled,
            score = current.score + scoreDelta,
            combo = combo,
            status = nextStatus,
        )
    }

    // --- Boosters ---

    fun useShuffle(view: View?) {
        val current = _gameState.value
        if (current.status != PlayStatus.PLAYING) return
        val wallet = walletState.value
        if (wallet.shuffleBoosters <= 0) {
            if (wallet.coins >= 80) {
                viewModelScope.launch { repository.spendCoins(80) }
            } else {
                _toastMessages.tryEmit("Out of Shuffle boosters! Visit Yarn Boutique or watch an ad.")
                return
            }
        } else {
            viewModelScope.launch { repository.useShuffleBooster() }
        }

        val allRemaining = current.boardColumns.flatten().shuffled()
        val rebalanced = List(5) { mutableListOf<SpoolItem>() }
        allRemaining.forEachIndexed { idx, spool ->
            val col = idx % 5
            rebalanced[col].add(spool.copy(columnIndex = col, depthIndex = rebalanced[col].size))
        }
        soundHaptics.playSpoolPick(view, wallet.soundEnabled, wallet.hapticsEnabled)
        _gameState.value = current.copy(boardColumns = rebalanced, highlightedColumnIndex = null)
        _toastMessages.tryEmit("Spools shuffled!")
    }

    fun useMagnet(view: View?) {
        val current = _gameState.value
        if (current.status != PlayStatus.PLAYING) return
        val activeSlot = current.activeSlots.firstOrNull { it.isUnlocked && it.spool != null && it.spool.remainingStitches > 0 }
        if (activeSlot == null) {
            _toastMessages.tryEmit("Place a yarn spool in the dock first to magnetize stitches!")
            return
        }
        val wallet = walletState.value
        if (wallet.magnetBoosters <= 0) {
            if (wallet.coins >= 100) {
                viewModelScope.launch { repository.spendCoins(100) }
            } else {
                _toastMessages.tryEmit("Out of Magnet boosters! Visit Yarn Boutique or watch an ad.")
                return
            }
        } else {
            viewModelScope.launch { repository.useMagnetBooster() }
        }

        val spool = activeSlot.spool!!
        val cells = current.cells.toMutableList()
        var pulled = 0
        val maxPull = minOf(12, spool.remainingStitches)
        val now = System.currentTimeMillis()
        val strands = current.flyingStrands.toMutableList()

        for (idx in cells.indices.reversed()) {
            if (pulled >= maxPull) break
            val c = cells[idx]
            if (!c.isUnraveled && c.color == spool.color) {
                cells[idx] = c.copy(isUnraveled = true)
                strands.add(
                    FlyingStrand(
                        id = nextEffectId++,
                        fromRow = c.row,
                        fromCol = c.col,
                        toSlotIndex = activeSlot.index,
                        color = spool.color,
                        createdAtMs = now,
                    ),
                )
                pulled++
            }
        }

        val newRem = spool.remainingStitches - pulled
        val updatedSlots = current.activeSlots.map { s ->
            if (s.index == activeSlot.index) {
                if (newRem <= 0) s.copy(spool = null, isRolling = false) else s.copy(spool = spool.copy(remainingStitches = newRem), isRolling = true)
            } else {
                s
            }
        }

        val callouts = current.callouts.toMutableList()
        if (newRem <= 0) {
            callouts.add(CalloutBadge(nextEffectId++, "Awesome!", spool.color, now))
        }
        soundHaptics.playSpoolComplete(view, wallet.soundEnabled, wallet.hapticsEnabled)

        val totalUnraveled = current.unraveledStitches + pulled
        val won = totalUnraveled >= current.totalStitches && current.totalStitches > 0
        if (won && !hasPlayedWinSound) {
            hasPlayedWinSound = true
            viewModelScope.launch {
                repository.recordLevelComplete(current.level.levelNumber, 3, current.score + 300, LevelCatalog.levels.size)
                repository.addCoins(60)
            }
        }

        _gameState.value = current.copy(
            cells = cells,
            activeSlots = updatedSlots,
            flyingStrands = strands,
            callouts = callouts,
            unraveledStitches = totalUnraveled,
            score = current.score + pulled * 12,
            status = if (won) PlayStatus.WON else current.status,
        )
    }

    fun useClearSlot(view: View?) {
        val current = _gameState.value
        val occupied = current.activeSlots.filter { it.isUnlocked && it.spool != null }
        if (occupied.isEmpty()) {
            _toastMessages.tryEmit("Dock slots are already clear!")
            return
        }
        val wallet = walletState.value
        if (wallet.clearSlotBoosters <= 0) {
            if (wallet.coins >= 100) {
                viewModelScope.launch { repository.spendCoins(100) }
            } else {
                _toastMessages.tryEmit("Out of Clear Slot boosters!")
                return
            }
        } else {
            viewModelScope.launch { repository.useClearSlotBooster() }
        }

        returnSlotsToBoard(count = 2, view = view)
    }

    private fun returnSlotsToBoard(count: Int, view: View?) {
        val current = _gameState.value
        val occupied = current.activeSlots.filter { it.isUnlocked && it.spool != null }.take(count)
        if (occupied.isEmpty()) return

        val updatedColumns = current.boardColumns.map { it.toMutableList() }
        occupied.forEach { slot ->
            val spool = slot.spool ?: return@forEach
            val targetCol = updatedColumns.indices.minByOrNull { updatedColumns[it].size } ?: 0
            updatedColumns[targetCol].add(
                spool.copy(
                    columnIndex = targetCol,
                    depthIndex = updatedColumns[targetCol].size,
                ),
            )
        }

        val clearedIndices = occupied.map { it.index }.toSet()
        val updatedSlots = current.activeSlots.map { slot ->
            if (slot.index in clearedIndices) slot.copy(spool = null, isRolling = false) else slot
        }

        stalledTicks = 0
        val wallet = walletState.value
        soundHaptics.playSpoolPick(view, wallet.soundEnabled, wallet.hapticsEnabled)
        _gameState.value = current.copy(
            activeSlots = updatedSlots,
            boardColumns = updatedColumns,
            status = PlayStatus.PLAYING,
        )
    }

    // --- AdMob & Coin Actions ---

    fun unlockExtraSlotWithAd(activity: Activity?) {
        adMobManager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                unlockExtraSlotInternal()
                _toastMessages.tryEmit("Extra +1 Spool Slot unlocked for this level!")
            },
            onUnavailable = { reason -> _toastMessages.tryEmit(reason) },
        )
    }

    fun unlockExtraSlotWithCoins() {
        viewModelScope.launch {
            if (repository.spendCoins(150)) {
                unlockExtraSlotInternal()
                _toastMessages.tryEmit("Extra +1 Spool Slot unlocked!")
            } else {
                _toastMessages.tryEmit("Need 150 coins (or watch an ad for free!).")
            }
        }
    }

    private fun unlockExtraSlotInternal() {
        _gameState.update { state ->
            state.copy(
                extraSlotUnlockedThisLevel = true,
                activeSlots = state.activeSlots.map { slot ->
                    if (slot.isExtraSlot) slot.copy(isUnlocked = true) else slot
                },
                status = if (state.status == PlayStatus.DOCK_FULL) PlayStatus.PLAYING else state.status,
            )
        }
        stalledTicks = 0
    }

    fun continueFromDockFullWithAd(activity: Activity?) {
        adMobManager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                returnSlotsToBoard(count = 2, view = null)
                _toastMessages.tryEmit("2 slots cleared! Keep unraveling!")
            },
            onUnavailable = { reason -> _toastMessages.tryEmit(reason) },
        )
    }

    fun continueFromDockFullWithCoins() {
        viewModelScope.launch {
            if (repository.spendCoins(100)) {
                returnSlotsToBoard(count = 2, view = null)
            } else {
                _toastMessages.tryEmit("Not enough coins (need 100).")
            }
        }
    }

    fun watchAdForFreeCoins(activity: Activity?) {
        adMobManager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                viewModelScope.launch { repository.addCoins(120) }
                _toastMessages.tryEmit("+120 Yarn Coins added to your wallet!")
            },
            onUnavailable = { reason -> _toastMessages.tryEmit(reason) },
        )
    }

    fun goToNextLevel(activity: Activity?) {
        val next = (_gameState.value.level.levelNumber % LevelCatalog.levels.size) + 1
        adMobManager.showInterstitialIfReady(
            activity = activity,
            adFreeUnlocked = walletState.value.adFreeUnlocked,
        ) {
            loadLevel(next)
        }
    }

    fun purchaseProduct(activity: Activity?, product: StoreProduct) {
        if (activity == null) return
        billingManager.launchPurchase(activity, product)
    }

    fun restorePurchases() {
        billingManager.queryActivePurchases()
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }

    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
        billingManager.endConnection()
    }
}
