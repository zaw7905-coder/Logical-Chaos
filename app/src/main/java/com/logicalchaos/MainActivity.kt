package com.logicalchaos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private const val CDN = "https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/abilities/"
data class Ability(val name: String, val key: String, val image: String)
data class Spell(val name: String, val recipe: String, val image: String)

private val invokerSpells = listOf(
    Spell("Cold Snap","QQQ","invoker_cold_snap"), Spell("Ghost Walk","QQW","invoker_ghost_walk"),
    Spell("Ice Wall","QQE","invoker_ice_wall"), Spell("EMP","WWW","invoker_emp"),
    Spell("Tornado","WWQ","invoker_tornado"), Spell("Alacrity","WWE","invoker_alacrity"),
    Spell("Sun Strike","EEE","invoker_sun_strike"), Spell("Forge Spirit","EEQ","invoker_forge_spirit"),
    Spell("Chaos Meteor","EEW","invoker_chaos_meteor"), Spell("Deafening Blast","QWE","invoker_deafening_blast")
)
private val sfSteps = listOf(
    Ability("Eul's Scepter","Z","item_cyclone"), Ability("Requiem of Souls","R","nevermore_requiem"),
    Ability("Shadowraze ближняя","Q","nevermore_shadowraze1"), Ability("Shadowraze средняя","W","nevermore_shadowraze2"),
    Ability("Shadowraze дальняя","E","nevermore_shadowraze3")
)
private val sbAbilities = listOf(
    Ability("Charge of Darkness","Q","spirit_breaker_charge_of_darkness"),
    Ability("Bulldoze","W","spirit_breaker_bulldoze"),
    Ability("Greater Bash","E","spirit_breaker_greater_bash"),
    Ability("Nether Strike","R","spirit_breaker_nether_strike")
)
private val tinkerAbilities = listOf(
    Ability("Laser","Q","tinker_laser"),
    Ability("March of the Machines","W","tinker_march_of_the_machines"),
    Ability("Defense Matrix","E","tinker_defense_matrix"),
    Ability("Keen Conveyance","D","tinker_keen_teleport"),
    Ability("Rearm","R","tinker_rearm")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Trainer() }
    }
}

@Composable
private fun SkillImage(image: String, size: Int = 48) {
    if (image.isNotBlank()) {
        AsyncImage(
            model = CDN + image + ".png",
            contentDescription = image,
            modifier = Modifier.size(size.dp)
        )
    } else {
        Box(Modifier.size(size.dp).background(Color(0xFF353545), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
            Text("?", color = Color.White)
        }
    }
}

@Composable
fun Trainer() {
    var hero by remember { mutableStateOf("Invoker") }
    var mode by remember { mutableStateOf("Chaos") }
    var level by remember { mutableStateOf("Mid") }
    var active by remember { mutableStateOf(false) }
    var spell by remember { mutableStateOf(invokerSpells.random()) }
    var chaosSteps by remember { mutableStateOf(sfSteps.shuffled()) }
    var buildText by remember { mutableStateOf("") }
    var buildSteps by remember { mutableStateOf(listOf<String>()) }
    var step by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var errors by remember { mutableIntStateOf(0) }
    var orbInput by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("Нажми СТАРТ") }
    var buildFinished by remember { mutableStateOf(false) }

    val pink = Color(0xFFFF4FA3)
    val cyan = Color(0xFF46D9E8)
    val panel = Color(0xFF20202C)
    val heroes = listOf("Invoker", "Shadow Fiend", "Spirit Breaker", "Tinker")
    val invokerOrbImages = mapOf("Q" to "invoker_quas", "W" to "invoker_wex", "E" to "invoker_exort", "R" to "invoker_invoke")

    fun start() {
        step = 0
        orbInput = ""
        active = true
        buildFinished = false
        if (mode == "Chaos") {
            when (hero) {
                "Invoker" -> spell = invokerSpells.random()
                "Shadow Fiend" -> chaosSteps = sfSteps.shuffled()
                "Spirit Breaker" -> chaosSteps = sbAbilities.shuffled()
                "Tinker" -> chaosSteps = tinkerAbilities.shuffled()
            }
        }
        note = if (mode == "Build") "Выполняй свою последовательность" else "Выполняй последовательность"
    }

    fun currentChaosSteps(): List<Ability> = when (hero) {
        "Shadow Fiend" -> chaosSteps
        "Spirit Breaker" -> chaosSteps
        "Tinker" -> chaosSteps
        else -> emptyList()
    }

    fun confirmBuildStep() {
        if (!active || buildSteps.isEmpty()) return
        if (step < buildSteps.lastIndex) {
            step++
            note = "Следующий шаг"
        } else {
            active = false
            buildFinished = true
            score++
            note = "Последовательность выполнена!"
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = pink, secondary = cyan, background = Color(0xFF101018), surface = panel)) {
        Column(
            Modifier.fillMaxSize().background(Color(0xFF101018)).verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("LOGICAL CHAOS", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("DOTA 2 MECHANICS TRAINER", color = cyan, fontSize = 11.sp)
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                heroes.forEach { h -> Choice(h, hero == h) { hero = h; active = false; step = 0; orbInput = "" } }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("Chaos", "Build").forEach { m -> Choice(m, mode == m) { mode = m; active = false; step = 0 } }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                (if (hero == "Invoker") listOf("Easy","Mid","Hard","Piano","EBLAN") else listOf("Easy","Mid","Hard","EBLAN")).forEach {
                    Choice(it, level == it) { level = it }
                }
            }
            Spacer(Modifier.height(14.dp))
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = panel)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (mode == "Build") {
                        Text("BUILD MODE · СВОЯ ПОСЛЕДОВАТЕЛЬНОСТЬ", color = cyan, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = buildText, onValueChange = { buildText = it },
                            label = { Text("Название навыка / действие") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Button(
                            onClick = { if (buildText.isNotBlank()) { buildSteps = buildSteps + buildText.trim(); buildText = ""; active = false; buildFinished = false } },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Добавить шаг") }
                        buildSteps.forEachIndexed { index, item ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("${index + 1}. $item", color = Color.White, modifier = Modifier.weight(1f))
                                Text("✕", color = pink, modifier = Modifier.clickable {
                                    buildSteps = buildSteps.filterIndexed { i, _ -> i != index }
                                    active = false
                                }.padding(8.dp))
                            }
                        }
                        if (buildSteps.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            if (active) {
                                Text("ШАГ ${step + 1} / ${buildSteps.size}", color = pink, fontSize = 14.sp)
                                Text(buildSteps[step], color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                                Text("Выполни действие в Dota 2 и подтверди здесь", color = Color.LightGray, fontSize = 12.sp)
                                Button(onClick = { confirmBuildStep() }, modifier = Modifier.fillMaxWidth()) { Text("ВЫПОЛНЕНО · СЛЕДУЮЩИЙ ШАГ") }
                                OutlinedButton(onClick = { errors++; note = "Ошибка отмечена. Повтори текущий шаг." }, modifier = Modifier.fillMaxWidth()) { Text("ОШИБКА") }
                            } else {
                                Button(onClick = { start() }, modifier = Modifier.fillMaxWidth()) { Text("▶ ЗАПУСТИТЬ ПОСЛЕДОВАТЕЛЬНОСТЬ") }
                            }
                            if (buildFinished) Text("ГОТОВО! Последовательность пройдена.", color = cyan)
                        } else {
                            Text("Добавь шаги, затем нажми «Запустить последовательность».", color = Color.Gray, fontSize = 12.sp)
                        }
                    } else {
                        Text(hero.uppercase(), color = cyan, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        when (hero) {
                            "Invoker" -> {
                                SkillImage(spell.image, 88)
                                Text(if (active) spell.name else "ГОТОВ К ТРЕНИРОВКЕ", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                Text("Рецепт: ${if (active) spell.recipe else "Q / W / E → R"}", color = pink, fontSize = 20.sp)
                                Text("Орбы: $orbInput", color = Color.White, fontSize = 17.sp)
                                Text(note, color = Color.LightGray)
                                if (!active) Button(onClick = { start() }) { Text("СТАРТ") }
                                else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("Q","W","E","R").forEach { k ->
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                SkillImage(invokerOrbImages[k] ?: "", 44)
                                                Button(onClick = {
                                                    if (orbInput.length < 3) {
                                                        val next = orbInput + k
                                                        if (spell.recipe.startsWith(next)) {
                                                            orbInput = next
                                                            note = if (next.length == 3) "Орбы готовы. Нажми R (Invoke)" else "Верно!"
                                                        } else { errors++; orbInput = ""; note = "Ошибка. Начни рецепт заново." }
                                                    } else if (k == "R") {
                                                        score++; note = "Заклинание вызвано!"; start()
                                                    } else note = "Нажми R для Invoke"
                                                }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)) { Text(k) }
                                            }
                                        }
                                    }
                                }
                            }
                            else -> {
                                val steps = currentChaosSteps()
                                val current = if (active && steps.isNotEmpty()) steps[step.coerceIn(0, steps.lastIndex)] else null
                                if (current != null) SkillImage(current.image, 88)
                                Text(current?.name ?: "ГОТОВ К ТРЕНИРОВКЕ", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                Text(if (active) "ШАГ ${step + 1} / ${steps.size}" else "Случайная последовательность навыков", color = pink)
                                Text(note, color = Color.LightGray)
                                if (!active) Button(onClick = { start() }) { Text("СТАРТ") }
                                else {
                                    Text("Нажми клавишу действия:", color = Color.LightGray, fontSize = 12.sp)
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                        steps.forEach { a ->
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                SkillImage(a.image, 42)
                                                Button(onClick = {
                                                    if (a.key == current?.key) {
                                                        if (step == steps.lastIndex) { score++; start() }
                                                        else { step++; note = "Верно! Следующий навык." }
                                                    } else { errors++; note = "Не та клавиша. Нужна ${current?.key}" }
                                                }, contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp)) { Text(a.key) }
                                            }
                                        }
                                    }
                                }
                                if (steps.isNotEmpty()) {
                                    Spacer(Modifier.height(10.dp))
                                    steps.forEach { a ->
                                        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                            SkillImage(a.image, 34)
                                            Text(a.name, color = Color.White, modifier = Modifier.weight(1f))
                                            Text(a.key, color = pink, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("УСПЕХИ  $score       ОШИБКИ  $errors", color = cyan, fontWeight = FontWeight.Bold)
                    if (note.isNotBlank()) Text(note, color = Color.Gray, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Иконки навыков загружаются из CDN Dota 2. Ранний прототип.", color = Color.Gray, fontSize = 10.sp)
        }
    }
}

@Composable
fun Choice(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) Color(0xFFFF4FA3) else Color(0xFF292938),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(label, color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
    }
}
