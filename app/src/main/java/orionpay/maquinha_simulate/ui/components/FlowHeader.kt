package orionpay.maquinha_simulate.ui.components

import android.content.Intent
import orionpay.maquinha_simulate.BuildConfig
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.IsoDep
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.*
import org.json.JSONObject
import orionpay.maquinha_simulate.ui.theme.*


@Composable
fun FlowHeader(currentStep: Int, totalSteps: Int, onBack: () -> Unit) {
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    // Faixa marinho sob a status bar com a barra de progresso esmeralda: emenda com o cabeçalho das etapas
    Column(
        Modifier
            .fillMaxWidth()
            .background(OrionNavy)
            .padding(top = statusBarHeight + 4.dp, start = 20.dp, end = 20.dp, bottom = 4.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50))
        ) {
            val progress = (currentStep.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f)
            if (progress > 0f) {
                Box(Modifier.fillMaxHeight().weight(progress).background(OrionEmerald))
            }
            if (progress < 1f) {
                Box(Modifier.fillMaxHeight().weight(1f - progress).background(OrionWhite.copy(alpha = 0.15f)))
            }
        }
    }
}
