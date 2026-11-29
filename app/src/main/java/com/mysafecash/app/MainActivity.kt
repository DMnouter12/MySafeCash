
package com.mysafecash.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val Bg = Color(0xFF101820)
private val CardBg = Color(0xFF1C2A35)
private val Green = Color(0xFF55D6A0)
private val White = Color.White
private val Gray = Color(0xFF9AAAB5)
private val Red = Color(0xFFFF7777)

data class Transaction(
    val title: String,
    val amount: Double,
    val isIncome: Boolean
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                MySafeCashApp()
            }
        }
    }
}

@Composable
fun MySafeCashApp() {
    var balance by remember { mutableDoubleStateOf(0.0) }
    var income by remember { mutableDoubleStateOf(0.0) }
    var expenses by remember { mutableDoubleStateOf(0.0) }
    var amount by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }

    val transactions = remember {
        mutableStateListOf<Transaction>()
    }

    val tabs = listOf(
        "Главная",
        "Аналитика",
        "Операции",
        "Цели",
        "Настройки"
    )

    val icons = listOf("⌂", "▥", "↔", "◎", "⚙")

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Bg,
        bottomBar = {
            NavigationBar(
                containerColor = CardBg,
                contentColor = White
            ) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                        },
                        icon = {
                            Text(
                                icons[index],
                                fontSize = 21.sp
                            )
                        },
                        label = {
                            Text(tab, fontSize = 9.sp)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Green,
                            selectedTextColor = Green,
                            indicatorColor = Color(0xFF29483F),
                            unselectedIconColor = Gray,
                            unselectedTextColor = Gray
                        )
                    )
                }
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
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
                color = Gray,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (selectedTab) {

                    0 -> Dashboard(
                        balance = balance,
                        income = income,
                        expenses = expenses,
                        transactions = transactions,
                        amount = amount,
                        onAmountChange = { amount = it },
                        title = title,
                        onTitleChange = { title = it },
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
                                            if (isIncome) "Доход"
                                            else "Расход"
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

                    1 -> AnalyticsScreen(income, expenses)

                    2 -> TransactionsScreen(transactions)

                    3 -> GoalsScreen()

                    4 -> SettingsScreen()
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
    onAmountChange: (String) -> Unit,
    title: String,
    onTitleChange: (String) -> Unit,
    onAdd: (Double, String, Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = CardBg
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(Modifier.padding(22.dp)) {

                    Text(
                        "ОБЩИЙ БАЛАНС",
                        color = Gray,
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        money(balance),
                        color = White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(22.dp))

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Доходы", color = Gray)
                            Text(
                                "+ ${money(income)}",
                                color = Green,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column {
                            Text("Расходы", color = Gray)
                            Text(
                                "- ${money(expenses)}",
                                color = Red,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                "Добавить операцию",
                color = White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                label = { Text("Название операции") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = fieldColors()
            )
        }

        item {
            OutlinedTextField(
                value = amount,
                onValueChange = onAmountChange,
                label = { Text("Сумма в рублях") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = fieldColors()
            )
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val value = amount
                            .replace(',', '.')
                            .toDoubleOrNull()

                        if (value != null && value > 0) {
                            onAdd(value, title, true)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Green
                    )
                ) {
                    Text("Доход +", color = Bg)
                }

                Button(
                    onClick = {
                        val value = amount
                            .replace(',', '.')
                            .toDoubleOrNull()

                        if (
                            value != null &&
                            value > 0 &&
                            value <= balance
                        ) {
                            onAdd(value, title, false)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Red
                    )
                ) {
                    Text("Расход −", color = Bg)
                }
            }
        }

        item {
            Text(
                "Последние операции",
                color = White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (transactions.isEmpty()) {
            item {
                Text(
                    "Пока операций нет",
                    color = Gray
                )
            }
        } else {
            items(transactions.take(5)) { transaction ->
                TransactionRow(transaction)
            }
        }
    }
}

@Composable
fun TransactionRow(transaction: Transaction) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = CardBg
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                Modifier
                    .size(40.dp)
                    .background(
                        if (transaction.isIncome)
                            Color(0xFF244C3E)
                        else
                            Color(0xFF4A3036),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (transaction.isIncome) "+" else "−",
                    color = if (transaction.isIncome) Green else Red,
                    fontSize = 20.sp
                )
            }

            Spacer(Modifier.width(12.dp))

            Text(
                transaction.title,
                color = White,
                modifier = Modifier.weight(1f)
            )

            Text(
                "${if (transaction.isIncome) "+" else "−"} ${money(transaction.amount)}",
                color = if (transaction.isIncome) Green else Red,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AnalyticsScreen(income: Double, expenses: Double) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Аналитика",
            color = White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        InfoCard("Всего доходов", money(income), Green)
        InfoCard("Всего расходов", money(expenses), Red)

        InfoCard(
            "Разница",
            money(income - expenses),
            if (income >= expenses) Green else Red
        )
    }
}

@Composable
fun TransactionsScreen(transactions: List<Transaction>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Все операции",
                color = White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (transactions.isEmpty()) {
            item {
                Text("Операций пока нет", color = Gray)
            }
        } else {
            items(transactions) {
                TransactionRow(it)
            }
        }
    }
}

@Composable
fun GoalsScreen() {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Мои цели",
            color = White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        InfoCard(
            "Накопления",
            "Скоро здесь появятся твои цели",
            Green
        )
    }
}

@Composable
fun SettingsScreen() {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Настройки",
            color = White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        InfoCard(
            "MySafeCash",
            "Версия приложения 1.0",
            Green
        )
    }
}

@Composable
fun InfoCard(
    title: String,
    value: String,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = CardBg
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(title, color = Gray)

            Spacer(Modifier.height(8.dp))

            Text(
                value,
                color = color,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = White,
    unfocusedTextColor = White,
    focusedBorderColor = Green,
    unfocusedBorderColor = Gray,
    focusedLabelColor = Green,
    unfocusedLabelColor = Gray,
    cursorColor = Green
)

fun money(value: Double): String {
    return String.format(
        Locale("ru", "RU"),
        "%,.2f ₽",
        value
    )
}
