package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.HeistPlayerDatabase
import com.example.data.PlayerProgress
import com.example.data.ProgressDao
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

// Screen navigation enum
enum class ActiveScreen {
    HOME, HEIST_GAME, GARAGE, CLOTHES, CASINO, MULTIPLAYER
}

// Game models
data class VehicleItem(
    val id: String,
    val name: String,
    val price: Int,
    val speed: Int,      // 0-100
    val armor: Int,      // 0-100
    val stealth: Int,    // 0-100
    val description: String,
    val icon: String     // Vector representation name
)

data class SkinItem(
    val id: String,
    val name: String,
    val price: Int,
    val description: String,
    val colorHex: Long,
    val icon: String
)

data class PetItem(
    val id: String,
    val name: String,
    val price: Int,
    val description: String,
    val bonusType: String, // "LOOT", "ARMOR", "STEALTH", "CASINO"
    val bonusVal: Double,  // e.g. 1.25 for +25%
    val icon: String
)

class HeistViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HeistPlayerDatabase.getDatabase(application)
    private val dao = db.progressDao()
    val soundEngine = SoundEngine()

    // 1. Player state (loaded from Room)
    private val _progressState = MutableStateFlow(PlayerProgress())
    val progressState: StateFlow<PlayerProgress> = _progressState.asStateFlow()

    // Screen navigator
    private val _currentScreen = MutableStateFlow(ActiveScreen.HOME)
    val currentScreen: StateFlow<ActiveScreen> = _currentScreen.asStateFlow()

    init {
        // Collect DB updates
        viewModelScope.launch {
            dao.getProgress().collect { progress ->
                if (progress != null) {
                    _progressState.value = progress
                } else {
                    // Prepopulate DB if empty
                    val defaultProgress = PlayerProgress()
                    dao.saveProgress(defaultProgress)
                    _progressState.value = defaultProgress
                }
            }
        }
    }

    // Music control
    private val _musicEnabled = MutableStateFlow(false)
    val musicEnabled: StateFlow<Boolean> = _musicEnabled.asStateFlow()

    fun toggleMusic() {
        val nextState = !_musicEnabled.value
        _musicEnabled.value = nextState
        soundEngine.toggleMusic(nextState)
    }

    // --- GAME CONSTANTS ---
    val vehicles = listOf(
        VehicleItem("bike", "Flucht-Motorrad", 0, 45, 10, 90, "Sehr leise und wendig, aber extrem verwundbar gegenüber Polizeibeschuss.", "🏍️"),
        VehicleItem("limo", "Klassische Limousine", 5000, 60, 40, 60, "Unauffällig in der Stadt, bietet mäßigen Schutz bei der Verfolgung.", "🚗"),
        VehicleItem("suv", "Gepanzerter SUV 4x4", 15000, 70, 68, 40, "Robust, zertrümmert Straßensperren spielend. Perfekt zum Rammen.", "🚙"),
        VehicleItem("sport", "Hyper-Sportwagen GT", 40000, 98, 30, 48, "Absolute Höchstgeschwindigkeit, weicht Schüssen aus, fängt aber leicht Feuer.", "🏎️"),
        VehicleItem("truck", "Mil-Spec SWAT Truck", 100000, 50, 95, 12, "Ein rollender Safe. Praktisch unzerstörbar, aber extrem ungetarnt.", "🚚")
    )

    val skins = listOf(
        SkinItem("classic", "Retro Sturmhaube", 0, "Die traditionelle dunkle Wollmaske des diskreten Räubers.", 0xFF2C3E50, "👤"),
        SkinItem("hacker", "Cyberpunk Visier", 1200, "Spiegelt bunte Binärcodes wider. Erleichtert Kamerasystem-Hacks.", 0xFF00FFCC, "🛡️"),
        SkinItem("clown", "Grinsende Clown-Maske", 4500, "Schlägt Terror in die Herzen der Bankangestellten.", 0xFFFF5722, "🤡"),
        SkinItem("gentleman", "Zylinder & Monokel", 12000, "Ein Überfall mit feinem englischen Humor und makellosem Anzug.", 0xFF9C27B0, "🎩"),
        SkinItem("gold", "Vollgoldener Pharao", 45000, "Wer reinen Luxus trägt, stiehlt mit unbändigem Stolz.", 0xFFFFD700, "👑")
    )

    val pets = listOf(
        PetItem("none", "Keine Hilfe", 0, "Alleiniger Wolf auf Beutezug.", "NONE", 1.0, "🚫"),
        PetItem("monkey", "Heist-Affe 'Coco'", 3000, "Klettert durch Lüftungsschächte. Erhöht Beute-Loot um 25%.", "LOOT", 1.25, "🐒"),
        PetItem("dog", "Flucht-Guard 'Buster'", 6500, "Hält die Polizei bei Straßenkontrollen auf Trab. +30% Getaway-Rüstung.", "ARMOR", 1.30, "🐕"),
        PetItem("crow", "Spion-Rabe 'Odin'", 10000, "Zerstört Alarmsignale und späht Wächter aus. Verzögert Alarmskala um 20%.", "STEALTH", 0.80, "🦅"),
        PetItem("cat", "Glücks-Katze 'Maneki'", 18000, "Bringt göttliche Fügung bei Wetten. +15% Chance auf Jackpot-Kombinationen.", "CASINO", 1.15, "🐱")
    )

    // Current State Helpers
    val currentVehicleItem: VehicleItem
        get() = vehicles.firstOrNull { it.id == _progressState.value.currentVehicle } ?: vehicles[0]

    val currentSkinItem: SkinItem
        get() = skins.firstOrNull { it.id == _progressState.value.currentSkin } ?: skins[0]

    val currentPetItem: PetItem
        get() = pets.firstOrNull { it.id == _progressState.value.currentPet } ?: pets[0]

    // --- HEIST GAMEPLAY STATS ---
    private val _heistActive = MutableStateFlow(false)
    val heistActive: StateFlow<Boolean> = _heistActive.asStateFlow()

    private val _isGetaway = MutableStateFlow(false)
    val isGetaway: StateFlow<Boolean> = _isGetaway.asStateFlow()

    private val _heistTarget = MutableStateFlow("Kleiner Kiosk")
    val heistTarget: StateFlow<String> = _heistTarget.asStateFlow()

    private val _lootStolen = MutableStateFlow(0)
    val lootStolen: StateFlow<Int> = _lootStolen.asStateFlow()

    private val _alarmPercent = MutableStateFlow(0)
    val alarmPercent: StateFlow<Int> = _alarmPercent.asStateFlow()

    private val _heistTurn = MutableStateFlow(1)
    val heistTurn: StateFlow<Int> = _heistTurn.asStateFlow()

    val heistLogs = mutableStateListOf<String>()

    // Getaway States
    private val _escapeDistanceLeft = MutableStateFlow(1000) // meters
    val escapeDistanceLeft: StateFlow<Int> = _escapeDistanceLeft.asStateFlow()

    private val _policeDistanceBehind = MutableStateFlow(320) // meters
    val policeDistanceBehind: StateFlow<Int> = _policeDistanceBehind.asStateFlow()

    private val _vehicleArmorLeft = MutableStateFlow(100) // %
    val vehicleArmorLeft: StateFlow<Int> = _vehicleArmorLeft.asStateFlow()

    private val _roadblockActive = MutableStateFlow(false)
    val roadblockActive: StateFlow<Boolean> = _roadblockActive.asStateFlow()

    private val _lastGameOutcomeMessage = MutableStateFlow<String?>(null)
    val lastGameOutcomeMessage: StateFlow<String?> = _lastGameOutcomeMessage.asStateFlow()

    // --- MULTIPLAYER PROPERTIES ---
    private val _isMultiplayerMode = MutableStateFlow(false)
    val isMultiplayerMode: StateFlow<Boolean> = _isMultiplayerMode.asStateFlow()

    private val _activePlayerTurn = MutableStateFlow(1) // 1 or 2
    val activePlayerTurn: StateFlow<Int> = _activePlayerTurn.asStateFlow()

    private val _p1Class = MutableStateFlow("Hacker")
    val p1Class: StateFlow<String> = _p1Class.asStateFlow()

    private val _p2Class = MutableStateFlow("Sprengmeister")
    val p2Class: StateFlow<String> = _p2Class.asStateFlow()

    // Simulated online lobbies properties
    private val _isOnlineSimulated = MutableStateFlow(false)
    val isOnlineSimulated: StateFlow<Boolean> = _isOnlineSimulated.asStateFlow()

    val chatMessages = mutableStateListOf<String>()
    val onlineOpponents = mutableStateListOf<Map<String, Any>>() // list of players

    // --- CASINO MOEBIUS SLOT STATE ---
    private val _slotReels = MutableStateFlow(listOf("💰", "💰", "💰"))
    val slotReels: StateFlow<List<String>> = _slotReels.asStateFlow()

    private val _isSlotSpinning = MutableStateFlow(false)
    val isSlotSpinning: StateFlow<Boolean> = _isSlotSpinning.asStateFlow()

    private val _slotResultText = MutableStateFlow("Mache deinen Einsatz!")
    val slotResultText: StateFlow<String> = _slotResultText.asStateFlow()

    private val _currentBet = MutableStateFlow(50)
    val currentBet: StateFlow<Int> = _currentBet.asStateFlow()


    // Navigation triggers
    fun navigateTo(screen: ActiveScreen) {
        soundEngine.playHeistClick()
        _currentScreen.value = screen
    }

    // --- SHOP ACTIONS ---
    fun selectVehicle(vehicle: VehicleItem) {
        soundEngine.playHeistClick()
        val p = _progressState.value
        val list = p.unlockedVehicles.split(",")
        if (list.contains(vehicle.id)) {
            // Equip
            val updated = p.copy(currentVehicle = vehicle.id)
            saveToDb(updated)
        } else {
            // Buy
            if (p.cash >= vehicle.price) {
                val updatedList = (list + vehicle.id).joinToString(",")
                val updated = p.copy(
                    cash = p.cash - vehicle.price,
                    unlockedVehicles = updatedList,
                    currentVehicle = vehicle.id
                )
                saveToDb(updated)
                soundEngine.playSlotWin()
            } else {
                soundEngine.playSlotLose()
            }
        }
    }

    fun selectSkin(skin: SkinItem) {
        soundEngine.playHeistClick()
        val p = _progressState.value
        val list = p.unlockedSkins.split(",")
        if (list.contains(skin.id)) {
            val updated = p.copy(currentSkin = skin.id)
            saveToDb(updated)
        } else {
            if (p.cash >= skin.price) {
                val updatedList = (list + skin.id).joinToString(",")
                val updated = p.copy(
                    cash = p.cash - skin.price,
                    unlockedSkins = updatedList,
                    currentSkin = skin.id
                )
                saveToDb(updated)
                soundEngine.playSlotWin()
            } else {
                soundEngine.playSlotLose()
            }
        }
    }

    fun selectPet(pet: PetItem) {
        soundEngine.playHeistClick()
        val p = _progressState.value
        val list = p.unlockedPets.split(",")
        if (list.contains(pet.id)) {
            val updated = p.copy(currentPet = pet.id)
            saveToDb(updated)
        } else {
            if (p.cash >= pet.price) {
                val updatedList = (list + pet.id).joinToString(",")
                val updated = p.copy(
                    cash = p.cash - pet.price,
                    unlockedPets = updatedList,
                    currentPet = pet.id
                )
                saveToDb(updated)
                soundEngine.playSlotWin()
            } else {
                soundEngine.playSlotLose()
            }
        }
    }

    private fun saveToDb(progress: PlayerProgress) {
        viewModelScope.launch {
            dao.saveProgress(progress)
            _progressState.value = progress
        }
    }

    // --- PLAY SOLITARY HEIST ---
    fun startCampaignHeist(targetName: String, isMultiplayer: Boolean = false, onlineSimulated: Boolean = false) {
        soundEngine.playHeistClick()
        _heistActive.value = true
        _isGetaway.value = false
        _heistTarget.value = targetName
        _lootStolen.value = 0
        _alarmPercent.value = 0
        _heistTurn.value = 1
        _isMultiplayerMode.value = isMultiplayer
        _isOnlineSimulated.value = onlineSimulated
        _activePlayerTurn.value = 1
        _lastGameOutcomeMessage.value = null

        heistLogs.clear()
        heistLogs.add("🚔 Heist gestartet auf '$targetName'. Schalte still und heimlich die Systeme aus!")
        
        if (isMultiplayer) {
            heistLogs.add("👥 Koop Team-Modus: Spieler 1 ($p1Class) und Spieler 2 ($p2Class) agieren abwechselnd.")
        }
        if (onlineSimulated) {
            setupSimulatedLobby()
        }

        navigateTo(ActiveScreen.HEIST_GAME)
    }

    private fun setupSimulatedLobby() {
        chatMessages.clear()
        onlineOpponents.clear()
        val bots = listOf(
            mapOf("name" to "ShadowRobber_X", "status" to "Bereit", "role" to "Ablenkung"),
            mapOf("name" to "GhostLooter_42", "status" to "Bereit", "role" to "Hacker"),
            mapOf("name" to "Dr_Gold_Master", "status" to "Bereit", "role" to "Fluchtwagen")
        )
        onlineOpponents.addAll(bots)
        chatMessages.addAll(listOf(
            "ShadowRobber_X: Lets go, jungs! Die Tresortüre knacke ich.",
            "GhostLooter_42: Ich loope das Kamerasignal für 2 Runden.",
            "Dr_Gold_Master: Hab meinen Hyper-Sportwagen getuned. Die Bullen kriegen uns nie!"
        ))
    }

    // Heist Tactical Actions
    fun executeHeistAction(actionName: String) {
        soundEngine.playHeistClick()
        val isCoop = _isMultiplayerMode.value
        val activeP = _activePlayerTurn.value
        val pet = currentPetItem
        val skin = currentSkinItem

        // Base modifiers
        var lootModifier = 1.0
        var alarmRateModifier = 1.0

        if (pet.bonusType == "LOOT") {
            lootModifier = pet.bonusVal
        }
        if (pet.bonusType == "STEALTH") {
            alarmRateModifier = pet.bonusVal
        }
        if (skin.id == "hacker" && actionName == "HACK") {
            alarmRateModifier *= 0.7  // Special hacker mask reduction
        }
        if (skin.id == "clown" && actionName == "HOSTAGE") {
            lootModifier *= 1.15      // Terror hostage intimidation
        }

        var turnText = if (isCoop) "Spieler $activeP" else "Du"

        when (actionName) {
            "VAULT" -> {
                // High profit, high alarm
                val loot = (Random.nextInt(500, 1800) * lootModifier).toInt()
                val alarmAdd = (Random.nextInt(18, 30) * alarmRateModifier).toInt()
                _lootStolen.value += loot
                _alarmPercent.value += alarmAdd
                heistLogs.add("💵 $turnText knacker den Haupttresor! Stola \$${loot} geflohen. (Alarm +${alarmAdd}%)")
            }
            "PLUNDER" -> {
                // Low risk, low profit
                val loot = (Random.nextInt(200, 700) * lootModifier).toInt()
                val alarmAdd = (Random.nextInt(6, 12) * alarmRateModifier).toInt()
                _lootStolen.value += loot
                _alarmPercent.value += alarmAdd
                heistLogs.add("💼 $turnText plünderst die Schließfächer. +\$${loot} erbeutet. (Alarm +${alarmAdd}%)")
            }
            "HACK" -> {
                // Hack systems, reduces alarm increase or decreases alarm slightly
                val alarmDec = Random.nextInt(15, 25)
                _alarmPercent.value = maxOf(0, _alarmPercent.value - alarmDec)
                heistLogs.add("💻 $turnText hast das Sicherheitshub gehackt. Kameras eingefroren! (Alarm -${alarmDec}%)")
            }
            "HOSTAGE" -> {
                // Keep hostage, delays alarm
                val alarmDec = Random.nextInt(10, 18)
                _alarmPercent.value = maxOf(0, _alarmPercent.value - alarmDec)
                heistLogs.add("🗣️ $turnText schüchterst die Geiseln ein. Sie bleiben ruhig! (Alarm -${alarmDec}%)")
            }
            "PREP" -> {
                // Boost speed for getaway phase
                val prepBonus = Random.nextInt(8, 15)
                heistLogs.add("🔧 $turnText checkst die Reifen und die Fluchtroute. (Fluchtvorsprung +\$${prepBonus}%)")
            }
        }

        // Simulate chatbot co-op reaction
        if (_isOnlineSimulated.value && Random.nextBoolean()) {
            val names = onlineOpponents.map { it["name"].toString() }
            val botName = names.random()
            val answers = listOf(
                "Geil gemacht!", "Pass auf die Laser-Schranken auf!", "Beeilung, die Bullen rücken an!", "Sichert die Fluchttür!"
            )
            chatMessages.add("$botName: ${answers.random()}")
        }

        // Process turn end inside Bank Vault
        nextHeistTurn()
    }

    private fun nextHeistTurn() {
        // check Alarm condition
        if (_alarmPercent.value >= 100) {
            _alarmPercent.value = 100
            heistLogs.add("🚨 ALARM AUSGELÖST! Die Polizei umstellt das Gebäude! Starte die Fluchtphase!!")
            soundEngine.playAlarmAlert()
            startGetawayPhase()
            return
        }

        _heistTurn.value += 1

        // Toggle multiplayer turn
        if (_isMultiplayerMode.value) {
            _activePlayerTurn.value = if (_activePlayerTurn.value == 1) 2 else 1
        }
    }

    // Trigger explicit Flucht phase
    fun startGetawayPhase() {
        soundEngine.playHeistClick()
        soundEngine.playEngineRev()
        _isGetaway.value = true

        // Read getaway values from vehicle
        val vehicle = currentVehicleItem
        val pet = currentPetItem

        // Base values
        _escapeDistanceLeft.value = 1000 // meters to hideout
        _policeDistanceBehind.value = 250 + (vehicle.stealth * 1.5).toInt() // vehicles with high stealth start further away from police
        _vehicleArmorLeft.value = 100

        // Pet armor modifier
        if (pet.bonusType == "ARMOR") {
            // Dog increases virtual shield
            _vehicleArmorLeft.value = (100 * pet.bonusVal).toInt()
        }

        _roadblockActive.value = false
        heistLogs.add("🎬 FLUCHTPHASE! Du springst in den '${vehicle.name}'! Noch 1000m bis zum Versteck!")
    }

    fun executeGetawayTurn(actionName: String) {
        soundEngine.playHeistClick()
        val vehicle = currentVehicleItem
        val pet = currentPetItem
        val p = _progressState.value

        var vehicleActiveHealth = _vehicleArmorLeft.value
        val isCoop = _isMultiplayerMode.value
        val activeP = _activePlayerTurn.value
        var turnText = if (isCoop) "Spieler $activeP" else "Du"

        when (actionName) {
            "GAS" -> {
                // Step on gas: depends on speed stat
                soundEngine.playEngineRev()
                val distCleared = (Random.nextInt(180, 270) * (vehicle.speed / 50.0)).toInt()
                _escapeDistanceLeft.value = maxOf(0, _escapeDistanceLeft.value - distCleared)
                
                // Police catches up a bit less if we accelerate super fast
                val policeAcc = Random.nextInt(90, 140)
                _policeDistanceBehind.value -= (policeAcc - (vehicle.speed * 0.4).toInt())
                
                heistLogs.add("🏎️ $turnText gibst Vollgas! (${distCleared}m zurückgelegt. Bullen-Abstand: ${_policeDistanceBehind.value}m)")
            }
            "DRIFT" -> {
                // Evades police slightly, lower speed, reduces police accuracy
                val distCleared = (Random.nextInt(110, 170) * (vehicle.speed / 50.0)).toInt()
                _escapeDistanceLeft.value = maxOf(0, _escapeDistanceLeft.value - distCleared)
                _policeDistanceBehind.value += Random.nextInt(10, 50) // we lose them a bit in the alleys
                heistLogs.add("↪️ $turnText driftest sensationell durch staubige Nebengassen! Bullen-Abstand vergrößert.")
            }
            "RAM" -> {
                // Ram through roadblock if active
                if (_roadblockActive.value) {
                    val damageReceived = maxOf(5, (40 - (vehicle.armor * 0.35)).toInt())
                    _vehicleArmorLeft.value = maxOf(0, _vehicleArmorLeft.value - damageReceived)
                    _roadblockActive.value = false
                    // We successfully smashed through!
                    val distCleared = Random.nextInt(130, 220)
                    _escapeDistanceLeft.value = maxOf(0, _escapeDistanceLeft.value - distCleared)
                    heistLogs.add("💥 $turnText rammst die Straßensperre mit dem '${vehicle.name}'! (${damageReceived}% Schaden genommen). Weg ist frei!")
                } else {
                    // Ram police car drafting us
                    _policeDistanceBehind.value += Random.nextInt(40, 80)
                    val dmg = maxOf(2, (20 - (vehicle.armor * 0.2)).toInt())
                    _vehicleArmorLeft.value = maxOf(0, _vehicleArmorLeft.value - dmg)
                    heistLogs.add("🛡️ $turnText rammst den heranfahrenden Streifenwagen! Bullen zurückgedrängt (-${dmg}% Rüstung).")
                }
            }
            "DISTRACT" -> {
                // Use helper pet or hack traffic signals
                val delayed = Random.nextInt(70, 120)
                _policeDistanceBehind.value += delayed
                heistLogs.add("📱 Cyber-Hack auf die Ampeln schaltet grüne Welle für dich und Chaos für die Cops! (+${delayed}m Abstand)")
            }
        }

        // Check if we reached the sanctuary
        if (_escapeDistanceLeft.value <= 0) {
            heistVictory()
            return
        }

        // Police Turn Reaction
        policeTurnAction(vehicle)

        // Alternate co-op turns on escape as well
        if (_isMultiplayerMode.value) {
            _activePlayerTurn.value = if (_activePlayerTurn.value == 1) 2 else 1
        }
    }

    private fun policeTurnAction(vehicle: VehicleItem) {
        val copAcc = Random.nextInt(110, 190)
        _policeDistanceBehind.value -= copAcc

        // If police is very close (< 200m), they shoot!
        if (_policeDistanceBehind.value <= 200 && _policeDistanceBehind.value > 0) {
            // Police shoots
            val damageDone = maxOf(10, (30 - (vehicle.armor * 0.25)).toInt())
            _vehicleArmorLeft.value = maxOf(0, _vehicleArmorLeft.value - damageDone)
            heistLogs.add("💥 Die Polizei schießt auf deine Reifen! Autogehäuse erleidet -${damageDone}% Schaden!")
        }

        // Check lose conditions: caught or wrecked
        if (_policeDistanceBehind.value <= 0) {
            _policeDistanceBehind.value = 0
            heistDefeat("Polizei hat dich eingeholt und verhaftet!")
            return
        }

        if (_vehicleArmorLeft.value <= 0) {
            _vehicleArmorLeft.value = 0
            heistDefeat("Dein Auto wurde schrottreif geschossen und ging in Flammen auf!")
            return
        }

        // Randomly spawn a roadblock
        if (Random.nextInt(0, 100) < 30 && !_roadblockActive.value && _escapeDistanceLeft.value > 200) {
            _roadblockActive.value = true
            heistLogs.add("🚧 ACHTUNG! Die Polizei hat eine Nagelsperre / Barrikade voraus aufgebaut! Bereite dich darauf vor, sie zu rammen ('RAMMEN')!")
        }
    }

    private fun heistVictory() {
        soundEngine.playSlotWin()
        val earned = _lootStolen.value
        val p = _progressState.value
        val updated = p.copy(
            cash = p.cash + earned,
            totalHeists = p.totalHeists + 1,
            successfulHeists = p.successfulHeists + 1
        )
        saveToDb(updated)

        _lastGameOutcomeMessage.value = "ERFOLG! Du hast das Versteck erreicht und \$${earned} sauber entwendet!"
        _heistActive.value = false
    }

    private fun heistDefeat(reason: String) {
        soundEngine.playSlotLose()
        val p = _progressState.value
        // fine for bribe or bail
        val bail = minOf(150, p.cash)
        val updated = p.copy(
            cash = maxOf(0, p.cash - bail),
            totalHeists = p.totalHeists + 1
        )
        saveToDb(updated)

        _lastGameOutcomeMessage.value = "GESCHEITERT! $reason Du musstest \$${bail} Kaution zahlen, um aus dem Knast zu kommen."
        _heistActive.value = false
    }


    // --- SLOT MACHINE (EINARMIGER BANDIT) CASINO SYSTEM ---
    fun selectBetAmount(bet: Int) {
        soundEngine.playHeistClick()
        _currentBet.value = bet
    }

    fun spinSlotMachine() {
        if (_isSlotSpinning.value) return
        val currentCash = _progressState.value.cash
        val bet = _currentBet.value

        if (currentCash < bet) {
            _slotResultText.value = "Zu wenig Geld! Heiste mehr Banken aus."
            soundEngine.playSlotLose()
            return
        }

        _isSlotSpinning.value = true
        _slotResultText.value = "Die Rollen drehen sich..."

        // Deduct player cash first
        val p = _progressState.value
        val afterBetProgress = p.copy(cash = p.cash - bet, totalCasinoPlayed = p.totalCasinoPlayed + 1)
        saveToDb(afterBetProgress)

        viewModelScope.launch {
            // Simulated tick animation
            val symbols = listOf("💎", "💰", "🔔", "🍒", "👑", "👮")
            
            // Reel 1 stop
            delay(400)
            soundEngine.playSlotSpin(1)
            val r1 = pickSymbol(symbols)
            _slotReels.value = listOf(r1, "⏳", "⏳")

            // Reel 2 stop
            delay(400)
            soundEngine.playSlotSpin(2)
            val r2 = pickSymbol(symbols)
            _slotReels.value = listOf(r1, r2, "⏳")

            // Reel 3 stop
            delay(400)
            soundEngine.playSlotSpin(3)
            val r3 = pickSymbol(symbols)
            _slotReels.value = listOf(r1, r2, r3)

            _isSlotSpinning.value = false
            evaluateSlotsResult(r1, r2, r3, bet)
        }
    }

    private fun pickSymbol(symbols: List<String>): String {
        val pet = currentPetItem
        // If Lucky Cat is equipped, raise chances of Diamand/Gold slightly
        if (pet.bonusType == "CASINO" && Random.nextDouble() < 0.20) {
            return listOf("💎", "💰", "👑").random()
        }
        return symbols.random()
    }

    private fun evaluateSlotsResult(r1: String, r2: String, r3: String, bet: Int) {
        val finalProgress = _progressState.value
        var multiplier = 0
        var payoutText = ""

        if (r1 == r2 && r2 == r3) {
            // Triple jackpot
            when (r1) {
                "💎" -> { multiplier = 12; payoutText = "JACKPOT! Unglaubliche Kombination!" }
                "💰" -> { multiplier = 8; payoutText = "DREI GELDSÄCKE! Sensationelle Gewinne!" }
                "👑" -> { multiplier = 10; payoutText = "KÖNIGLICHER GEWINN!" }
                "🔔" -> { multiplier = 5; payoutText = "Glocken-Glück!" }
                "🍒" -> { multiplier = 3; payoutText = "Kirschen-Süße!" }
                "👮" -> { multiplier = 0; payoutText = "RAZZIA! Die Polizei beschlagnahmt deinen Einsatz." }
            }
        } else if (r1 == r2 || r2 == r3 || r1 == r3) {
            // Double mini payout
            val pairItem = if (r1 == r2) r1 else r3
            if (pairItem == "👮") {
                multiplier = 0
                payoutText = "Bullen haben dich im Visier. Keine Gewinne!"
            } else {
                multiplier = 2
                payoutText = "Doppelt hält besser! Kleiner Trostgewinn."
            }
        } else {
            payoutText = "Leider kein Gewinn. Versuch es erneut!"
        }

        val winAmount = bet * multiplier
        if (winAmount > 0) {
            soundEngine.playSlotWin()
            _slotResultText.value = "$payoutText +${winAmount} erhalten!"
            val updated = finalProgress.copy(
                cash = finalProgress.cash + winAmount,
                totalCasinoWinnings = finalProgress.totalCasinoWinnings + winAmount
            )
            saveToDb(updated)
        } else {
            soundEngine.playSlotLose()
            _slotResultText.value = payoutText
        }
    }

    // Adjust lobby stats for multiplayer chat injection
    fun submitMultiplayerChat(text: String) {
        if (text.isBlank()) return
        chatMessages.add("Du: $text")
        viewModelScope.launch {
            delay(800)
            val responses = listOf(
                "ShadowRobber_X: Klingt nach einem Plan!",
                "GhostLooter_42: Ich bin gehackt am Eingang.",
                "Dr_Gold_Master: Bereite die Lachgas-Einspritzung vor!"
            )
            chatMessages.add(responses.random())
        }
    }
}
