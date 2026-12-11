package orionpay.maquinha_simulate.ui.home

import android.content.Intent
import android.nfc.NfcAdapter
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import orionpay.maquinha_simulate.OrionPayTheme
import orionpay.maquinha_simulate.domain.enums.ProductType
import orionpay.maquinha_simulate.domain.model.MerchantDomain
import orionpay.maquinha_simulate.domain.model.MerchantSummaryDomain
import orionpay.maquinha_simulate.infrastructure.auth.HttpTerminalAuthAdapter
import orionpay.maquinha_simulate.infrastructure.network.HttpMerchantAdapter
import orionpay.maquinha_simulate.ui.components.*
import orionpay.maquinha_simulate.ui.merchant.MerchantDashboard
import orionpay.maquinha_simulate.ui.merchant.MerchantSettingsScreen
import orionpay.maquinha_simulate.ui.merchant.MerchantTransactionsScreen
import orionpay.maquinha_simulate.ui.theme.*
import orionpay.maquinha_simulate.ui.transaction.TransactionActivity
import java.text.NumberFormat
import java.util.Locale

class HomeActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OrionPayTheme {
                MainHomeScreen(
                    onOptionClick = { product ->
                        val intent = Intent(this, TransactionActivity::class.java).apply {
                            putExtra("PRODUCT_TYPE", product.name)
                        }
                        startActivity(intent)
                    }
                )
            }
        }
    }
}

private val tabs = listOf(
    BottomItem("Vender", Icons.Outlined.Storefront),
    BottomItem("Histórico", Icons.AutoMirrored.Filled.ReceiptLong),
    BottomItem("Gestão", Icons.Outlined.Insights),
    BottomItem("Ajustes", Icons.Outlined.Settings)
)

@Composable
fun MainHomeScreen(onOptionClick: (ProductType) -> Unit) {
    var selectedItem by rememberSaveable { mutableIntStateOf(0) }

    // Voltar numa aba que não é a de vender leva para a de vender (em vez de fechar o app)
    BackHandler(enabled = selectedItem != 0) { selectedItem = 0 }

    // Carregamento de página a cada troca de aba, sobre a tela inteira (barra inferior inclusive)
    OrionPageHost(pageKey = selectedItem) {
        Scaffold(
            containerColor = OrionBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = { OrionBottomBar(tabs, selectedItem) { selectedItem = it } }
        ) { innerPadding ->
            Box(Modifier.padding(innerPadding).fillMaxSize()) {
                when (selectedItem) {
                    0 -> HomeScreen(onOptionClick, onOpenHistory = { selectedItem = 1 })
                    1 -> MerchantTransactionsScreen(onBack = null)
                    2 -> MerchantDashboard()
                    else -> MerchantSettingsScreen(onBack = null)
                }
            }
        }
    }
}

@Composable
fun HomeScreen(onOptionClick: (ProductType) -> Unit, onOpenHistory: () -> Unit = {}) {
    val context = LocalContext.current
    val nfcOn = remember { NfcAdapter.getDefaultAdapter(context)?.isEnabled == true }

    var summary by remember { mutableStateOf<MerchantSummaryDomain?>(null) }
    var merchant by remember { mutableStateOf<MerchantDomain?>(null) }
    var showBalance by rememberSaveable { mutableStateOf(true) }
    var showInstallments by rememberSaveable { mutableStateOf(false) }
    var installment by remember { mutableStateOf(ProductType.CREDIT_2X) }

    LaunchedEffect(Unit) {
        val token = HttpTerminalAuthAdapter().login() ?: return@LaunchedEffect
        val adapter = HttpMerchantAdapter()
        summary = adapter.getSummary(token)
        merchant = adapter.getMerchantMe(token)
    }

    BackHandler(enabled = showInstallments) { showInstallments = false }

    val brl = remember { NumberFormat.getCurrencyInstance(Locale("pt", "BR")) }
    val firstName = merchant?.name?.trim()?.split(" ")?.firstOrNull()?.lowercase()
        ?.replaceFirstChar { it.titlecase() }

    Column(
        Modifier
            .fillMaxSize()
            .background(OrionBackground)
            .verticalScroll(rememberScrollState())
    ) {
        // Cabeçalho herói + ações circulares sobrepostas à borda inferior
        Box {
            HeroHeader(
                eyebrow = if (firstName != null) "Olá, $firstName" else "Olá",
                title = "O que vamos\nvender hoje?",
                bottomSpace = 64.dp,
                actions = {
                    RoundIconAction(Icons.Outlined.History, "Histórico", onClick = onOpenHistory)
                    RoundIconAction(Icons.Outlined.Notifications, "Notificações")
                }
            ) {
                Spacer(Modifier.height(20.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Saldo disponível", color = OrionWhite.copy(alpha = 0.65f), fontSize = 13.sp)
                        Text(
                            when {
                                !showBalance -> "R$ ••••••"
                                summary == null -> "R$ —"
                                else -> brl.format(summary!!.availableBalance)
                            },
                            color = OrionWhite,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    RoundIconAction(
                        if (showBalance) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                        if (showBalance) "Ocultar saldo" else "Mostrar saldo",
                        onClick = { showBalance = !showBalance }
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeroChip(
                        if (showBalance && summary != null) "A receber ${brl.format(summary!!.toReceive)}" else "A receber",
                        icon = Icons.Outlined.Schedule
                    )
                    HeroChip(
                        if (nfcOn) "NFC ativo" else "NFC desligado",
                        dot = if (nfcOn) OrionEmerald else OrionWarning
                    )
                }
            }
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 44.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                CircleAction(Icons.Outlined.CreditCard, "Crédito") { onOptionClick(ProductType.CREDIT_AVISTA) }
                CircleAction(Icons.Outlined.AccountBalance, "Débito") { onOptionClick(ProductType.DEBIT) }
                CircleAction(Icons.Outlined.QrCode2, "Pix") { onOptionClick(ProductType.PIX) }
                CircleAction(
                    Icons.Outlined.CalendarMonth,
                    "Parcelado",
                    highlighted = showInstallments
                ) { showInstallments = !showInstallments }
            }
        }

        Spacer(Modifier.height(72.dp))

        Column(Modifier.padding(horizontal = 20.dp)) {
            AnimatedVisibility(visible = showInstallments) {
                Column {
                    SectionLabel("Parcelamento no crédito")
                    val options = listOf(ProductType.CREDIT_2X, ProductType.CREDIT_3X, ProductType.CREDIT_6X, ProductType.CREDIT_12X)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        options.forEach { p ->
                            ChoicePill(
                                p.label.removePrefix("Crédito ").trim(),
                                selected = installment == p,
                                modifier = Modifier.weight(1f)
                            ) { installment = p }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    PillButton(
                        "Cobrar em ${installment.label.removePrefix("Crédito ").trim()}",
                        onClick = { onOptionClick(installment) },
                        trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
                    )
                    Spacer(Modifier.height(28.dp))
                }
            }

            PillButton(
                "Nova venda no crédito",
                onClick = { onOptionClick(ProductType.CREDIT_AVISTA) },
                container = OrionNavy,
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
            )

            Spacer(Modifier.height(28.dp))
            SectionLabel("Para você")

            NoticeCard(
                icon = Icons.Outlined.Contactless,
                title = "Aproxime o cartão",
                description = "Encoste o cartão no verso do celular, perto da câmera, até a leitura terminar.",
                accent = OrionEmerald
            )
            Spacer(Modifier.height(12.dp))
            NoticeCard(
                icon = Icons.Outlined.Password,
                title = "Senha acima de R$ 200",
                description = "Vendas a partir de R$ 200,00 pedem a senha do cartão no próprio celular.",
                accent = OrionWarning
            )
            if (!nfcOn) {
                Spacer(Modifier.height(12.dp))
                NoticeCard(
                    icon = Icons.Outlined.Nfc,
                    title = "Ligue o NFC",
                    description = "Sem NFC o celular não lê o cartão. Ative nas configurações do aparelho.",
                    accent = OrionError,
                    onClick = {
                        context.startActivity(Intent(android.provider.Settings.ACTION_NFC_SETTINGS))
                    }
                )
            }
            Spacer(Modifier.height(12.dp))
            NoticeCard(
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                title = "Suas vendas",
                description = "Veja aprovadas, negadas e o detalhe de cada transação.",
                accent = OrionNavy,
                onClick = onOpenHistory
            )
            Spacer(Modifier.height(28.dp))
        }
    }
}
