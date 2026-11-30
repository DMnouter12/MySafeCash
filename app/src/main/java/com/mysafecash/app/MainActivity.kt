
package com.mysafecash.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private val Green = Color(0xFF55D6A0)
private val Red = Color(0xFFFF7777)
private val Gray = Color(0xFF9AAAB5)

data class Transaction(
    val title: String,
    val amount: Double,
    val isIncome: Boolean
)

data class SavingGoal(
    val id: Long,
    val name: String,
    val target: Double,
    val saved: Double
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MySafeCashApp()
        }
    }
}

@Composable
fun MySafeCashApp() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("mysafecash_data", Context.MODE_PRIVATE)
    }

    var balance by remember {
        mutableDoubleStateOf(prefs.getFloat("balance", 0f).toDouble())
    }
    var income by remember {
        mutableDoubleStateOf(prefs.getFloat("income", 0f).toDouble())
    }
    var expenses by remember {
        mutableDoubleStateOf(prefs.getFloat("expenses", 0f).toDouble())
    }

    var currency by remember {
        mutableStateOf(prefs.getString("currency", "₽") ?: "₽")
    }
    var darkMode by remember {
        mutableStateOf(prefs.getBoolean("darkMode", true))
    }

    var amount by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }

    val transactions = remember {
        mutableStateListOf<Transaction>().apply {
            try {
                val array = JSONArray(prefs.getString("transactions", "[]"))
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    add(
                        Transaction(
                            item.getString("title"),
                            item.getDouble("amount"),
                            item.getBoolean("isIncome")
                        )
                    )
                }
            } catch (_: Exception) {
            }
        }
    }

    val goals = remember {
        mutableStateListOf<SavingGoal>().apply {
            try {
                val array = JSONArray(prefs.getString("goals", "[]"))
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    add(
                        SavingGoal(
                            item.getLong("id"),
                            item.getString("name"),
                            item.getDouble("target"),
                            item.getDouble("saved")
                        )
                    )
                }
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(
        balance,
        income,
        expenses,
        transactions.toList(),
        goals.toList(),
        currency,
        darkMode
    ) {
        val transactionArray = JSONArray()
        transactions.forEach {
            transactionArray.put(
                JSONObject().apply {
                    put("title", it.title)
                    put("amount", it.amount)
                    put("isIncome", it.isIncome)
                }
            )
        }

        val goalArray = JSONArray()
        goals.forEach {
            goalArray.put(
                JSONObject().apply {
                    put("id", it.id)
                    put("name", it.name)
                    put("target", it.target)
                    put("saved", it.saved)
                }
            )
        }

        prefs.edit()
            .putFloat("balance", balance.toFloat())
            .putFloat("income", income.toFloat())
            .putFloat("expenses", expenses.toFloat())
            .putString("transactions", transactionArray.toString())
            .putString("goals", goalArray.toString())
            .putString("currency", currency)
            .putBoolean("darkMode", darkMode)
            .apply()
    }

    val bg = if (darkMode) Color(0xFF101820) else Color(0xFFF1F5F3)
    val card = if (darkMode) Color(0xFF1C2A35) else Color.White
    val foreground = if (darkMode) Color.White else Color(0xFF17252D)
    val secondary = if (darkMode) Gray else Color(0xFF657780)

    MaterialTheme(
        colorScheme = if (darkMode) darkColorScheme() else lightColorScheme()
    ) {
        Scaffold(
            containerColor = bg,
            bottomBar = {
                NavigationBar(containerColor = card) {
                    val tabs = listOf(
                        "Главная", "Аналитика", "Операции", "Цели", "Настройки"
                    )
                    val icons = listOf("⌂", "▥", "↔", "◎", "⚙")

                    tabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = {
                                Text(
                                    icons[index],
                                    fontSize = 21.sp,
                                    color = if (selectedTab == index) Green else secondary
                                )
                            },
                            label = {
                                Text(tab, fontSize = 9.sp, color = secondary)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Green,
                                selectedTextColor = Green,
                                indicatorColor = if (darkMode) {
                                    Color(0xFF29483F)
                                } else {
                                    Color(0xFFD8F3E7)
                                }
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 18.dp)
            ) {
                Spacer(Modifier.height(16.dp))

                Text(
                    "MySafeCash",
                    color = Green,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "ТВОИ ДЕНЬГИ. ТВОЙ КОНТРОЛЬ.",
                    color = secondary,
                    fontSize = 11.sp
                )

                Spacer(Modifier.height(16.dp))

                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (selectedTab) {
                        0 -> Dashboard(
                            balance, income, expenses,
                            transactions, amount, title,
                            { amount = it },
                            { title = it },
                            currency, card, foreground, secondary,
                            onAdd = { value, name, isIncome ->
                                if (value > 0) {
                                    if (isIncome) {
                                        income += value
                                        balance += value
                                    } else {
                                        expenses += value
                                        balance -= value
                                    }

                                    transactions.add(
                                        0,
                                        Transaction(
                                            name.ifBlank {
                                                if (isIncome) "Доход" else "Расход"
                                            },
                                            value,
                                            isIncome
                                        )
                                    )
                                    amount = ""
                                    title = ""
                                }
                            }
                        )

                        1 -> AnalyticsScreen(
                            income, expenses, balance,
                            currency, card, foreground, secondary
                        )

                        2 -> TransactionsScreen(
                            transactions, currency, card, foreground, secondary
                        )

                        3 -> GoalsScreen(
                            goals, currency, card, foreground, secondary
                        )

                        4 -> SettingsScreen(
                            currency, darkMode, card, foreground, secondary,
                            onCurrency = { currency = it },
                            onTheme = { darkMode = it },
                            onReset = {
                                balance = 0.0
                                income = 0.0
                                expenses = 0.0
                                transactions.clear()
                                goals.clear()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Dashboard(
    balance: Double,
    income: Double,
    expenses: Double,
    transactions: List<Transaction>,
    amount: String,
    title: String,
    onAmountChange: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    currency: String,
    card: Color,
    foreground: Color,
    secondary: Color,
    onAdd: (Double, String, Boolean) -> Unit
) {
    var isIncome by remember { mutableStateOf(true) }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            InfoCard(
                "Общий баланс",
                formatMoney(balance, currency),
                Green, card, foreground, secondary
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) {
                    InfoCard(
                        "Доходы",
                        formatMoney(income, currency),
                        Green, card, foreground, secondary
                    )
                }
                Box(Modifier.weight(1f)) {
                    InfoCard(
                        "Расходы",
                        formatMoney(expenses, currency),
                        Red, card, foreground, secondary
                    )
                }
            }
        }

        item {
            Text(
                "Совет от ИИ",
                color = foreground,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
            AiAdvice(income, expenses, balance, card, foreground, secondary)
        }

        item {
            Text(
                "Добавить операцию",
                color = foreground,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = card)) {
                Column(
                    Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { isIncome = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isIncome) Green else Color.Gray
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Доход")
                        }

                        Button(
                            onClick = { isIncome = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isIncome) Red else Color.Gray
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Расход")
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = onTitleChange,
                        label = { Text("Название операции") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = amount,
                        onValueChange = onAmountChange,
                        label = { Text("Сумма") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            val value = amount.replace(",", ".").toDoubleOrNull()
                            if (value != null && value > 0) {
                                onAdd(value, title, isIncome)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Green)
                    ) {
                        Text("Сохранить операцию", color = Color.Black)
                    }
                }
            }
        }

        item {
            Text(
                "Последние операции",
                color = foreground,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(transactions.take(5)) {
            TransactionRow(it, currency, card, foreground, secondary)
        }
    }
}

@Composable
fun AiAdvice(
    income: Double,
    expenses: Double,
    balance: Double,
    card: Color,
    foreground: Color,
    secondary: Color
) {
    val advice = when {
        income == 0.0 && expenses == 0.0 ->
            "Добавь первые доходы и расходы. Я начну анализировать твои финансы."

        expenses > income ->
            "Расходы превышают доходы. Попробуй временно сократить необязательные покупки."

        income > 0 && expenses / income >= 0.8 ->
            "Ты тратишь большую часть доходов. Попробуй откладывать хотя бы 10% каждого дохода."

        expenses == 0.0 && income > 0 ->
            "Отличное начало! Пока расходы не записаны. Попробуй поставить цель накопления."

        balance < 0 ->
            "Баланс отрицательный. Проверь расходы и постарайся сократить необязательные траты."

        else ->
            "Финансы выглядят неплохо. Продолжай записывать операции и регулярно откладывать часть дохода."
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = card),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "✦ Умный финансовый анализ",
                color = Green,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(advice, color = foreground, fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                "Анализ выполняется на телефоне по записанным операциям.",
                color = secondary,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun AnalyticsScreen(
    income: Double,
    expenses: Double,
    balance: Double,
    currency: String,
    card: Color,
    foreground: Color,
    secondary: Color
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(
                "Аналитика",
                color = foreground,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            InfoCard("Все доходы", formatMoney(income, currency), Green, card, foreground, secondary)
        }
        item {
            InfoCard("Все расходы", formatMoney(expenses, currency), Red, card, foreground, secondary)
        }
        item {
            InfoCard("Текущий баланс", formatMoney(balance, currency), Green, card, foreground, secondary)
        }

        item {
            val percent = if (income > 0) {
                (expenses / income).coerceIn(0.0, 1.0).toFloat()
            } else {
                0f
            }

            Card(colors = CardDefaults.cardColors(containerColor = card)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Доля расходов от доходов", color = foreground)
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = percent,
                        modifier = Modifier.fillMaxWidth(),
                        color = if (percent >= 0.8f) Red else Green
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("${(percent * 100).toInt()}%", color = secondary)
                }
            }
        }
    }
}

@Composable
fun TransactionsScreen(
    transactions: List<Transaction>,
    currency: String,
    card: Color,
    foreground: Color,
    secondary: Color
) {
    Column(Modifier.fillMaxSize()) {
        Text(
            "История операций",
            color = foreground,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))

        if (transactions.isEmpty()) {
            Text("Операций пока нет", color = secondary)
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(transactions) {
                    TransactionRow(it, currency, card, foreground, secondary)
                }
            }
        }
    }
}

@Composable
fun TransactionRow(
    transaction: Transaction,
    currency: String,
    card: Color,
    foreground: Color,
    secondary: Color
) {
    Card(colors = CardDefaults.cardColors(containerColor = card)) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    transaction.title,
                    color = foreground,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (transaction.isIncome) "Доход" else "Расход",
                    color = secondary,
                    fontSize = 12.sp
                )
            }

            Text(
                (if (transaction.isIncome) "+" else "−") +
                    formatMoney(transaction.amount, currency),
                color = if (transaction.isIncome) Green else Red,
                
                    fontWeight = FontWeight.Bold
                )
        }
    }
}

@Composable
fun GoalsScreen(
    goals: MutableList<SavingGoal>,
    currency: String,
    card: Color,
    foreground: Color,
    secondary: Color
) {
    var name by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var deposit by remember { mutableStateOf("") }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            Text(
                "Мои цели",
                color = foreground,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = card)) {
                Column(
                    Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Название цели") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = target,
                        onValueChange = { target = it },
                        label = { Text("Сколько нужно накопить?") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            val value = target.replace(",", ".").toDoubleOrNull()
                            if (name.isNotBlank() && value != null && value > 0) {
                                goals.add(
                                    SavingGoal(
                                        System.currentTimeMillis(),
                                        name.trim(),
                                        value,
                                        0.0
                                    )
                                )
                                name = ""
                                target = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Green)
                    ) {
                        Text("Создать цель", color = Color.Black)
                    }
                }
            }
        }

        items(goals.toList(), key = { it.id }) { goal ->
            Card(colors = CardDefaults.cardColors(containerColor = card)) {
                Column(
                    Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            goal.name,
                            color = foreground,
                            fontWeight = FontWeight.Bold
                        )

                        TextButton(onClick = {
                            goals.removeAll { it.id == goal.id }
                        }) {
                            Text("Удалить", color = Red)
                        }
                    }

                    Text(
                        "${formatMoney(goal.saved, currency)} / ${formatMoney(goal.target, currency)}",
                        color = secondary
                    )

                    LinearProgressIndicator(
                        progress = (goal.saved / goal.target).coerceIn(0.0, 1.0).toFloat(),
                        modifier = Modifier.fillMaxWidth(),
                        color = Green
                    )

                    OutlinedTextField(
                        value = deposit,
                        onValueChange = { deposit = it },
                        label = { Text("Сумма пополнения") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            val value = deposit.replace(",", ".").toDoubleOrNull()
                            if (value != null && value > 0) {
                                val index = goals.indexOfFirst { it.id == goal.id }
                                if (index >= 0) {
                                    goals[index] = goal.copy(
                                        saved = (goal.saved + value).coerceAtMost(goal.target)
                                    )
                                }
                                deposit = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Green)
                    ) {
                        Text("Пополнить цель", color = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    currency: String,
    darkMode: Boolean,
    card: Color,
    foreground: Color,
    secondary: Color,
    onCurrency: (String) -> Unit,
    onTheme: (Boolean) -> Unit,
    onReset: () -> Unit
) {
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(
                "Настройки",
                color = foreground,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = card)) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Валюта", color = foreground, fontWeight = FontWeight.Bold)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("₽", "\$", "€").forEach { symbol ->
                            Button(
                                onClick = { onCurrency(symbol) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (currency == symbol) Green else Color.Gray
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(symbol, color = Color.Black)
                            }
                        }
                    }

                    Divider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Тёмная тема", color = foreground)
                        Switch(
                            checked = darkMode,
                            onCheckedChange = onTheme
                        )
                    }

                    Divider()

                    Button(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Red)
                    ) {
                        Text("Сбросить все данные", color = Color.Black)
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Удалить все данные?") },
            text = { Text("Баланс, операции и цели будут удалены без возможности восстановления.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onReset()
                        showResetDialog = false
                    }
                ) {
                    Text("Удалить", color = Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
fun InfoCard(
    title: String,
    value: String,
    accent: Color,
    card: Color,
    foreground: Color,
    secondary: Color
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = card),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, color = secondary, fontSize = 13.sp)
            Text(
                value,
                color = accent,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun formatMoney(value: Double, currency: String): String {
    return "%,.2f %s".format(
        java.util.Locale("ru", "RU"),
        value,
        currency
    )
}
