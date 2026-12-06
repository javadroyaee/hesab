package ir.jrweb.accounting

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

// JRweb Color Palette (Navy-Purple, Orange, White)
val NavyPurpleDark = Color(0xFF1E1B4B)
val NavyPurpleMid = Color(0xFF312E81)
val BrandOrange = Color(0xFFF97316)
val PureWhite = Color(0xFFFFFFFF)
val SoftBg = Color(0xFFF4F4F9)
val IncomeGreen = Color(0xFF16A34A)
val ExpenseRed = Color(0xFFDC2626)

enum class TransactionType {
    INCOME, EXPENSE
}

data class AccountingRecord(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val personName: String,
    val amount: Long,
    val type: TransactionType,
    val date: String
)

class StorageManager(context: Context) {
    private val prefs = context.getSharedPreferences("jrweb_accounting_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveRecords(records: List<AccountingRecord>) {
        val json = gson.toJson(records)
        prefs.edit().putString("records_list", json).apply()
    }

    fun loadRecords(): List<AccountingRecord> {
        val json = prefs.getString("records_list", null) ?: return emptyList()
        val type = object : TypeToken<List<AccountingRecord>>() {}.type
        return try {
            gson.fromJson(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val storage = StorageManager(this)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme(
                    colorScheme = lightColorScheme(
                        primary = NavyPurpleDark,
                        secondary = BrandOrange,
                        background = SoftBg,
                        surface = PureWhite
                    )
                ) {
                    AccountingAppScreen(storage)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountingAppScreen(storage: StorageManager) {
    val context = LocalContext.current
    var records by remember { mutableStateOf(storage.loadRecords()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("ALL") } // ALL, INCOME, EXPENSE

    val totalIncome = records.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val totalExpense = records.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    val balance = totalIncome - totalExpense

    val filteredRecords = when (selectedFilter) {
        "INCOME" -> records.filter { it.type == TransactionType.INCOME }
        "EXPENSE" -> records.filter { it.type == TransactionType.EXPENSE }
        else -> records
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = BrandOrange,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "سیستم حسابداری همراه",
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://jrweb.ir/business"))
                            context.startActivity(intent)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.SupportAgent,
                            contentDescription = "تماس با ما",
                            tint = BrandOrange,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "تماس با ما",
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyPurpleDark)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = BrandOrange,
                contentColor = PureWhite,
                icon = { Icon(Icons.Default.Add, contentDescription = "ثبت سند") },
                text = { Text("ثبت تراکنش جدید", fontWeight = FontWeight.Bold) }
            )
        },
        bottomBar = {
            Surface(
                color = NavyPurpleDark,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "طراحی به دست JRweb",
                        color = PureWhite.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                    Text(
                        text = "تماس با ما (پشتیبانی)",
                        color = BrandOrange,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.clickable {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://jrweb.ir/business"))
                            context.startActivity(intent)
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SoftBg)
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Balance Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(NavyPurpleDark, NavyPurpleMid)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Text(
                            text = "موجودی کل صندوق / تراز مالی",
                            color = PureWhite.copy(alpha = 0.8f),
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = " تومان",
                            color = PureWhite,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            SummaryBadge(
                                label = "کل دریافتی (درآمد)",
                                amount = totalIncome,
                                color = Color(0xFF4ADE80),
                                icon = Icons.Default.ArrowDownward
                            )
                            SummaryBadge(
                                label = "کل پرداختی (هزینه)",
                                amount = totalExpense,
                                color = BrandOrange,
                                icon = Icons.Default.ArrowUpward
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Filter Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChipItem("همه اسناد", selectedFilter == "ALL") { selectedFilter = "ALL" }
                FilterChipItem("دریافتی‌ها", selectedFilter == "INCOME") { selectedFilter = "INCOME" }
                FilterChipItem("پرداختی‌ها", selectedFilter == "EXPENSE") { selectedFilter = "EXPENSE" }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Transactions List
            if (filteredRecords.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = NavyPurpleMid.copy(alpha = 0.4f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "هنوز هیچ تراکنشی ثبت نشده است.\nروی دکمه «ثبت تراکنش جدید» بزنید.",
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredRecords.reversed(), key = { it.id }) { record ->
                        TransactionCard(
                            record = record,
                            onDelete = {
                                val updated = records.filterNot { it.id == record.id }
                                records = updated
                                storage.saveRecords(updated)
                            }
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            AddTransactionDialog(
                onDismiss = { showAddDialog = false },
                onSave = { title, person, amount, type ->
                    val sdf = SimpleDateFormat("yyyy/MM/dd - HH:mm", Locale.getDefault())
                    val newRecord = AccountingRecord(
                        title = title,
                        personName = person.ifBlank { "عمومی" },
                        amount = amount,
                        type = type,
                        date = sdf.format(Date())
                    )
                    val updated = records + newRecord
                    records = updated
                    storage.saveRecords(updated)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun SummaryBadge(label: String, amount: Long, color: Color, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(PureWhite.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = label, color = PureWhite.copy(alpha = 0.75f), fontSize = 11.sp)
            Text(
                text = " ت",
                color = PureWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun FilterChipItem(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) NavyPurpleDark else PureWhite,
        shadowElevation = 2.dp,
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = if (selected) PureWhite else NavyPurpleDark,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun TransactionCard(record: AccountingRecord, onDelete: () -> Unit) {
    val isIncome = record.type == TransactionType.INCOME
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isIncome) IncomeGreen.copy(alpha = 0.12f) else BrandOrange.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isIncome) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                        contentDescription = null,
                        tint = if (isIncome) IncomeGreen else BrandOrange
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = record.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = NavyPurpleDark
                    )
                    Text(
                        text = "طرف حساب: ",
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                    Text(
                        text = record.date,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = " ",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = if (isIncome) IncomeGreen else ExpenseRed
                )
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "حذف",
                        tint = Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddTransactionDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Long, TransactionType) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var person by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(TransactionType.INCOME) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text(
                text = "ثبت سند حسابداری جدید",
                fontWeight = FontWeight.Bold,
                color = NavyPurpleDark
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { type = TransactionType.INCOME },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (type == TransactionType.INCOME) IncomeGreen else SoftBg,
                            contentColor = if (type == TransactionType.INCOME) PureWhite else NavyPurpleDark
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("دریافتی (درآمد)")
                    }
                    Button(
                        onClick = { type = TransactionType.EXPENSE },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (type == TransactionType.EXPENSE) BrandOrange else SoftBg,
                            contentColor = if (type == TransactionType.EXPENSE) PureWhite else NavyPurpleDark
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("پرداختی (هزینه)")
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("شرح فاکتور / بابت") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = person,
                    onValueChange = { person = it },
                    label = { Text("نام مشتری / طرف حساب") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("مبلغ (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toLongOrNull() ?: 0L
                    if (title.isNotBlank() && amount > 0) {
                        onSave(title, person, amount, type)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPurpleDark)
            ) {
                Text("ثبت در حساب", color = PureWhite, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف", color = Color.Gray)
            }
        }
    )
}

fun formatCurrency(amount: Long): String {
    return NumberFormat.getNumberInstance(Locale.US).format(amount)
}
