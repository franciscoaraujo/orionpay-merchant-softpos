package orionpay.maquinha_simulate

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Cores Oficiais OrionPay
// Cores Oficiais OrionPay: as mesmas do portal do lojista (marinho + esmeralda)
val OrionBlue      = Color(0xFF0A192F)
val OrionBlueDark  = Color(0xFF06101F)
val OrionText      = Color(0xFF0F172A) // Texto principal
val OrionTextLight = Color(0xFF64748B) // Texto secundário (Cinza)
val OrionWhite     = Color(0xFFFFFFFF)
val OrionSuccess   = Color(0xFF10B981)
val OrionError     = Color(0xFFEF4444)

@Composable
fun OrionPayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = OrionBlue,
            onPrimary = OrionWhite,
            secondary = OrionSuccess,
            onSecondary = OrionWhite,
            background = OrionWhite,
            onBackground = OrionText,
            surface = OrionWhite,
            onSurface = OrionText,
            error = OrionError
        ),
        content = content
    )
}

@Composable
fun orionTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor  = OrionBlue,
    unfocusedBorderColor = Color(0xFFE2E8F0),
    focusedTextColor     = OrionText,
    unfocusedTextColor   = OrionText,
    cursorColor          = OrionBlue
)
