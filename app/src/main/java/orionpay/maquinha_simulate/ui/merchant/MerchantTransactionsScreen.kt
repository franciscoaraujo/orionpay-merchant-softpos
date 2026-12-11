package orionpay.maquinha_simulate.ui.merchant

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import orionpay.maquinha_simulate.domain.model.MerchantTransactionDomain
import orionpay.maquinha_simulate.domain.model.TxStatus
import orionpay.maquinha_simulate.infrastructure.auth.HttpTerminalAuthAdapter
import orionpay.maquinha_simulate.infrastructure.network.HttpMerchantAdapter
import orionpay.maquinha_simulate.ui.components.*
import orionpay.maquinha_simulate.ui.theme.*

@Composable
fun MerchantTransactionsScreen(onBack: (() -> Unit)?) {
    val scope = rememberCoroutineScope()
    val merchantAdapter = remember { HttpMerchantAdapter() }
    val authAdapter = remember { HttpTerminalAuthAdapter() }

    var transactions by remember { mutableStateOf<List<MerchantTransactionDomain>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedTransaction by remember { mutableStateOf<MerchantTransactionDomain?>(null) }
    var filter by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }

    val visible = transactions.filter { tx ->
        val byStatus = when (filter) {
            1 -> TxStatus.tone(tx.status) == TxStatus.Tone.APPROVED
            2 -> TxStatus.tone(tx.status) == TxStatus.Tone.FAILED
            else -> true
        }
        val q = query.trim()
        byStatus && (q.isEmpty() || listOf(tx.brand, tx.nsu, tx.authCode, tx.lastFour, tx.status, TxStatus.label(tx.status), tx.productType)
            .any { it.contains(q, ignoreCase = true) } ||
            String.format(java.util.Locale.US, "%.2f", tx.amount).contains(q.replace(',', '.')))
    }

    LaunchedEffect(Unit) {
        scope.launch {
            isLoading = true
            val token = authAdapter.login()
            if (token != null) {
                transactions = merchantAdapter.getTransactions(token, 0, 50)
            }
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OrionBackground)
    ) {
        val approved = transactions.filter { it.isSuccess }
        HeroHeader(
            title = "Histórico",
            onBack = onBack,
            actions = { RoundIconAction(Icons.Default.FilterList, "Filtrar") { filter = (filter + 1) % 3 } }
        ) {
            Spacer(Modifier.height(16.dp))
            Text("Vendas aprovadas", color = OrionWhite.copy(alpha = 0.65f), fontSize = 13.sp)
            Text(
                java.text.NumberFormat.getCurrencyInstance(java.util.Locale("pt", "BR")).format(approved.sumOf { it.amount }),
                color = OrionWhite,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeroChip("${approved.size} aprovadas", dot = OrionSuccess)
                HeroChip(
                    "${transactions.count { TxStatus.tone(it.status) == TxStatus.Tone.FAILED }} negadas",
                    dot = OrionError
                )
            }
        }

        Column(Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(20.dp))
            SegmentedPills(listOf("Todas", "Aprovadas", "Negadas"), filter, { filter = it })
            Spacer(Modifier.height(12.dp))
            SearchPill(query, { query = it }, "Buscar por NSU, bandeira, valor...")
            Spacer(Modifier.height(16.dp))
        }

        if (isLoading) {
            OrionInlineLoading("Carregando vendas...")
        } else if (visible.isEmpty()) {
            Column(
                Modifier.fillMaxWidth().padding(top = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TonalIcon(Icons.Default.Search, OrionTextLight, size = 56.dp)
                Spacer(Modifier.height(12.dp))
                Text("Nenhuma venda encontrada", color = OrionText, fontWeight = FontWeight.Bold)
                Text("Ajuste o filtro ou a busca", color = OrionTextLight, fontSize = 13.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp)
            ) {
                items(visible) { tx ->
                    TransactionCard(tx, onClick = { selectedTransaction = tx })
                }
            }
        }

        if (selectedTransaction != null) {
            TransactionDetailDialog(
                tx = selectedTransaction!!,
                onDismiss = { selectedTransaction = null }
            )
        }
    }
}

/** Verde = aprovada, âmbar = pendente, vermelho = recusada/cancelada/estornada. */
fun statusColor(status: String): Color = when (TxStatus.tone(status)) {
    TxStatus.Tone.APPROVED -> OrionSuccess
    TxStatus.Tone.PENDING -> OrionWarning
    TxStatus.Tone.FAILED -> OrionError
}

@Composable
fun TransactionCard(tx: MerchantTransactionDomain, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable { onClick() },
        color = OrionWhite,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val c = statusColor(tx.status)
            TonalIcon(
                if (tx.brand == "VISA") Icons.Default.CreditCard else Icons.Default.AddCard,
                c
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    listOf(tx.brand, tx.lastFour.takeIf { it.isNotBlank() }?.let { "•••• $it" })
                        .filterNotNull().joinToString("  "),
                    color = OrionText, fontWeight = FontWeight.Bold, fontSize = 15.sp
                )
                Text(tx.date, color = OrionTextLight, fontSize = 12.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    java.text.NumberFormat.getCurrencyInstance(java.util.Locale("pt", "BR")).format(tx.amount),
                    color = OrionText, fontWeight = FontWeight.Bold, fontSize = 15.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = TxStatus.label(tx.status),
                    color = c,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(c.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun TransactionDetailDialog(tx: MerchantTransactionDomain, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("FECHAR", color = OrionBlue, fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Text("Detalhes da Venda", color = OrionText, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                DetailRow("NSU", tx.nsu)
                DetailRow("Data", tx.date)
                DetailRow("Bandeira", tx.brand)
                DetailRow("Final Cartão", tx.lastFour)
                DetailRow("Tipo", tx.productType)
                DetailRow("Cod. Autorização", tx.authCode)
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = OrionBackground)
                DetailRow("Valor Bruto", "R$ ${String.format(java.util.Locale.US, "%.2f", tx.amount)}")
                DetailRow("Valor Líquido", "R$ ${String.format(java.util.Locale.US, "%.2f", tx.netAmount)}")
                DetailRow("Status", TxStatus.label(tx.status), color = statusColor(tx.status))
            }
        },
        containerColor = OrionWhite,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun DetailRow(label: String, value: String, color: Color = OrionText) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = OrionTextLight, fontSize = 14.sp)
        Text(value, color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TransactionVolumeChart(data: List<Double>) {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Text(
            text = "Volume das Últimas Transações",
            color = OrionText,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            color = OrionWhite,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, OrionBackground)
        ) {
            androidx.compose.foundation.Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 16.dp, bottom = 8.dp, start = 8.dp, end = 8.dp)
            ) {
                val width = size.width
                val height = size.height
                val maxVal = (data.maxOrNull() ?: 1.0).toFloat() * 1.1f
                val stepX = width / (data.size - 1).coerceAtLeast(1)

                val path = androidx.compose.ui.graphics.Path()
                val fillPath = androidx.compose.ui.graphics.Path()

                data.forEachIndexed { i, value ->
                    val x = i * stepX
                    val y = height - (value.toFloat() / maxVal * height)
                    if (i == 0) {
                        path.moveTo(x, y)
                        fillPath.moveTo(x, height)
                        fillPath.lineTo(x, y)
                    } else {
                        path.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                    if (i == data.size - 1) {
                        fillPath.lineTo(x, height)
                        fillPath.close()
                    }
                }

                drawPath(
                    path = fillPath,
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(OrionBlue.copy(alpha = 0.1f), Color.Transparent)
                    )
                )
                drawPath(
                    path = path,
                    color = OrionBlue,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                )
            }
        }
    }
}
