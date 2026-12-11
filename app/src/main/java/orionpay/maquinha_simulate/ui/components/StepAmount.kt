package orionpay.maquinha_simulate.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import orionpay.maquinha_simulate.ui.theme.*

/**
 * Valor da venda: o valor fica grande e centralizado no cabeçalho marinho, o teclado embaixo e a ação principal
 * num botão largo em pílula. A barra de progresso (FlowHeader) já ocupa a área da status bar, por isso o cabeçalho
 * daqui não aplica statusBarsPadding.
 */
@Composable
fun StepAmount(
    formattedAmount: String, rawAmount: String,
    onDigit: (String) -> Unit, onBackspace: () -> Unit,
    onClear: () -> Unit, onNext: () -> Unit,
    onBack: () -> Unit
) {
    val enabled = rawAmount.isNotEmpty() && rawAmount.trimStart('0').isNotEmpty()

    Column(Modifier.fillMaxSize().background(OrionBackground)) {
        Box(
            Modifier
                .fillMaxWidth()
                .clip(HeroShape)
                .background(OrionNavy)
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 36.dp)
        ) {
            Column(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RoundIconAction(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", onClick = onBack)
                    Spacer(Modifier.weight(1f))
                    HeroChip("Ambiente seguro", icon = Icons.Outlined.Lock)
                }
                Spacer(Modifier.height(28.dp))
                Text(
                    "Valor da cobrança",
                    color = OrionWhite.copy(alpha = 0.65f),
                    fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        "R$",
                        color = OrionEmerald,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 10.dp, end = 8.dp)
                    )
                    Text(
                        formattedAmount.replace("R$", "").trim(),
                        color = OrionWhite,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Digite o valor e toque em continuar",
                    color = OrionWhite.copy(alpha = 0.45f),
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.weight(1f))

        // Teclado numérico
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("C", "0", "⌫")
            ).forEach { row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEach { key ->
                        NumPadKey(
                            key = if (key == "C") "." else key,
                            label = if (key == "C") "C" else null,
                            onTap = {
                                when (key) {
                                    "⌫" -> onBackspace()
                                    "C" -> onClear()
                                    else -> onDigit(key)
                                }
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        PillButton(
            text = "Continuar",
            onClick = onNext,
            enabled = enabled,
            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(Modifier.height(16.dp))
        Spacer(Modifier.navigationBarsPadding())
    }
}
