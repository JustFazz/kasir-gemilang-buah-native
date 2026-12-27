package id.justfazz.kasir.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import id.justfazz.kasir.data.TransactionRepository
import id.justfazz.kasir.data.local.PaymentMethods
import id.justfazz.kasir.data.local.TransactionEntity
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class PaymentOption(val code: String, val label: String)

private val paymentOptions = listOf(
    PaymentOption(PaymentMethods.CASH, "Tunai"),
    PaymentOption(PaymentMethods.QRIS_1, "QRIS 1"),
    PaymentOption(PaymentMethods.QRIS_2, "QRIS 2"),
    PaymentOption(PaymentMethods.BANK, "Transfer"),
    PaymentOption(PaymentMethods.OUT, "Pengeluaran")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(repository: TransactionRepository) {
    val transactions by repository.observeRecentTransactions().collectAsState(initial = emptyList())
    var showForm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Gemilang Buah", fontWeight = FontWeight.SemiBold)
                        Text("Catatan transaksi", style = MaterialTheme.typography.labelMedium)
                    }
                }
            )
        },
        floatingActionButton = {
            if (!showForm) {
                androidx.compose.material3.ExtendedFloatingActionButton(
                    onClick = { showForm = true },
                    text = { Text("Transaksi baru") }
                )
            }
        }
    ) { insets ->
        LazyColumn(
            modifier = Modifier.padding(insets),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp, top = 12.dp, end = 16.dp, bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (showForm) {
                item {
                    TransactionEntryCard(
                        repository = repository,
                        onCancel = { showForm = false },
                        onSaved = { showForm = false }
                    )
                }
            } else {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Transaksi tersimpan", style = MaterialTheme.typography.labelLarge)
                            Text(
                                transactions.size.toString(),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Menampilkan 100 transaksi terbaru", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if (transactions.isEmpty()) {
                    item {
                        Card {
                            Column(Modifier.padding(20.dp)) {
                                Text("Belum ada transaksi", style = MaterialTheme.typography.titleMedium)
                                Text("Tekan Transaksi baru untuk mencatat transaksi pertama.")
                            }
                        }
                    }
                } else {
                    items(transactions, key = { it.id }) { transaction ->
                        TransactionRow(transaction)
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionEntryCard(
    repository: TransactionRepository,
    onCancel: () -> Unit,
    onSaved: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf(PaymentMethods.CASH) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    Card {
        Column(
            modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Transaksi baru", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = amountText,
                onValueChange = { value -> amountText = value.filter(Char::isDigit) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nominal (Rp)") },
                placeholder = { Text("Contoh: 25000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            Text("Metode", style = MaterialTheme.typography.labelLarge)
            paymentOptions.chunked(3).forEach { rowOptions ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowOptions.forEach { option ->
                        FilterChip(
                            selected = selectedMethod == option.code,
                            onClick = { selectedMethod = option.code; error = null },
                            label = { Text(option.label) }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Catatan (opsional)") },
                minLines = 2,
                maxLines = 3
            )
            if (selectedMethod == PaymentMethods.OUT) {
                Text("Dicatat sebagai pengeluaran.", style = MaterialTheme.typography.bodySmall)
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onCancel, enabled = !saving) { Text("Batal") }
                Button(
                    onClick = {
                        val amount = amountText.toLongOrNull()
                        if (amount == null || amount <= 0L) {
                            error = "Masukkan nominal lebih dari Rp0."
                            return@Button
                        }
                        saving = true
                        error = null
                        scope.launch {
                            runCatching {
                                repository.createTransaction(
                                    amountRupiah = amount,
                                    paymentMethod = selectedMethod,
                                    note = note
                                )
                            }.onSuccess {
                                onSaved()
                            }.onFailure { throwable ->
                                error = throwable.message ?: "Transaksi gagal disimpan."
                                saving = false
                            }
                        }
                    },
                    enabled = !saving
                ) {
                    Text(if (saving) "Menyimpan..." else "Simpan transaksi")
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(transaction: TransactionEntity) {
    val methodLabel = paymentOptions.firstOrNull { it.code == transaction.paymentMethod }?.label
        ?: transaction.paymentMethod
    val currency = remember(transaction.amountRupiah) {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }.format(transaction.amountRupiah)
    }
    val date = remember(transaction.occurredAtEpochMillis) {
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
            .format(Date(transaction.occurredAtEpochMillis))
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(methodLabel, style = MaterialTheme.typography.labelLarge)
                Text(
                    currency,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (transaction.paymentMethod == PaymentMethods.OUT)
                        MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            }
            if (!transaction.note.isNullOrBlank()) {
                Text(transaction.note, style = MaterialTheme.typography.bodyMedium)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    if (transaction.syncState == "PENDING") "Menunggu sinkronisasi" else transaction.syncState,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
