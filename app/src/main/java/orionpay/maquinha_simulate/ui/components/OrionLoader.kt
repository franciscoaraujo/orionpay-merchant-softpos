package orionpay.maquinha_simulate.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import kotlinx.coroutines.delay
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import orionpay.maquinha_simulate.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

/*
 * Carregamento no padrão do app: a marca OrionPay dentro de um círculo, com dois arcos em órbita girando em sentidos
 * opostos e pontos que acompanham os arcos. Dois usos:
 *  - OrionLoadingOverlay: tela cheia, escurece o conteúdo por trás (troca de tela, envio).
 *  - OrionInlineLoading: marca pequena girando + texto, no lugar do conteúdo que está chegando ("Carregando vendas...").
 */

/** Marca em órbita. [size] é o diâmetro externo (arco maior). */
@Composable
fun OrionOrbitLoader(
    size: Dp = 120.dp,
    ringColor: Color = Color(0xFFCBD5E1),
    showName: Boolean = true
) {
    val t = rememberInfiniteTransition(label = "orbit")
    val outer by t.animateFloat(
        0f, 360f,
        infiniteRepeatable(tween(1400, easing = LinearEasing)), label = "outer"
    )
    val inner by t.animateFloat(
        360f, 0f,
        infiniteRepeatable(tween(2200, easing = LinearEasing)), label = "inner"
    )
    val pulse by t.animateFloat(
        0.85f, 1f,
        infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse"
    )

    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        // Arco externo: 3/4 de volta com um ponto na ponta, girando no sentido horário
        Canvas(Modifier.fillMaxSize().rotate(outer)) {
            val stroke = this.size.minDimension * 0.025f
            val r = this.size.minDimension / 2 - stroke * 2
            drawArc(
                ringColor, startAngle = -80f, sweepAngle = 250f, useCenter = false,
                topLeft = Offset(center.x - r, center.y - r),
                size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
            drawCircle(ringColor, radius = stroke * 1.9f, center = pointOn(center, r, -90f))
            drawCircle(ringColor.copy(alpha = 0.7f), radius = stroke * 1.3f, center = pointOn(center, r, 0f))
        }
        // Arco interno: mais fino, girando ao contrário
        Canvas(Modifier.fillMaxSize(0.82f).rotate(inner)) {
            val stroke = this.size.minDimension * 0.012f
            val r = this.size.minDimension / 2 - stroke
            drawArc(
                ringColor.copy(alpha = 0.8f), startAngle = 110f, sweepAngle = 200f, useCenter = false,
                topLeft = Offset(center.x - r, center.y - r),
                size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
            drawCircle(ringColor, radius = stroke * 2.6f, center = pointOn(center, r + stroke * 6, 90f))
        }
        // Miolo: disco translúcido com a marca (ponto esmeralda em órbita) e o nome
        Box(
            Modifier
                .fillMaxSize(0.6f * pulse)
                .clip(CircleShape)
                .background(OrionWhite.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(size * 0.24f).clip(CircleShape).background(OrionEmerald.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(size * 0.11f).clip(CircleShape).background(OrionEmerald))
                }
                if (showName) {
                    Spacer(Modifier.height(size * 0.02f))
                    Text(
                        "OrionPay",
                        color = OrionWhite,
                        fontSize = (size.value * 0.085f).sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

private fun pointOn(c: Offset, r: Float, deg: Float): Offset {
    val rad = Math.toRadians(deg.toDouble())
    return Offset(c.x + r * cos(rad).toFloat(), c.y + r * sin(rad).toFloat())
}

/**
 * Carregamento de página: quem hospeda as páginas (Home com abas) mostra um único overlay sobre a tela inteira,
 * com o conteúdo borrado por trás, como no app de referência. Ele aparece:
 *  - por um instante a cada troca de página ([OrionPageHost] com outra [pageKey] ou [PageLoaderState.pulse]);
 *  - enquanto alguma tela declarar que está carregando ([PageLoading]).
 * Um único overlay evita empilhar duas camadas escuras quando as duas coisas acontecem juntas.
 */
class PageLoaderState {
    internal var holds by mutableIntStateOf(0)
    internal var pulses by mutableIntStateOf(0)

    /** Mostra o carregamento de página como numa troca de aba (navegação interna de uma aba). */
    fun pulse() { pulses++ }
}

val LocalPageLoader = staticCompositionLocalOf<PageLoaderState?> { null }

/** A tela declara que está carregando dados: mantém o overlay da página. Sem host, desenha o próprio overlay. */
@Composable
fun PageLoading(active: Boolean) {
    val state = LocalPageLoader.current
    if (state == null) {
        OrionLoadingOverlay(active)
        return
    }
    DisposableEffect(active) {
        if (active) state.holds++
        onDispose { if (active) state.holds-- }
    }
}

@Composable
fun OrionPageHost(
    pageKey: Any,
    minMillis: Long = 650,
    content: @Composable () -> Unit
) {
    val state = remember { PageLoaderState() }
    var transition by remember { mutableStateOf(true) }
    LaunchedEffect(pageKey, state.pulses) {
        transition = true
        delay(minMillis)
        transition = false
    }
    val loading = transition || state.holds > 0
    val blur by animateDpAsState(if (loading) 14.dp else 0.dp, tween(250), label = "page_blur")

    CompositionLocalProvider(LocalPageLoader provides state) {
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().blur(blur)) { content() }
            OrionLoadingOverlay(loading)
        }
    }
}

/** Tela cheia: escurece o que está por trás e mostra a marca em órbita no centro. Bloqueia toques. */
@Composable
fun OrionLoadingOverlay(visible: Boolean, message: String? = null) {
    AnimatedVisibility(visible, enter = fadeIn(tween(150)), exit = fadeOut(tween(250))) {
        Box(
            Modifier
                .fillMaxSize()
                .background(OrionNavyDeep.copy(alpha = 0.62f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {},
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                OrionOrbitLoader(size = 132.dp)
                if (message != null) {
                    Spacer(Modifier.height(20.dp))
                    Text(message, color = OrionWhite.copy(alpha = 0.8f), fontSize = 15.sp)
                }
            }
        }
    }
}

/** Dentro do conteúdo: marca pequena girando ao lado do texto. */
@Composable
fun OrionInlineLoading(text: String, modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "inline")
    val angle by t.animateFloat(
        0f, 360f, infiniteRepeatable(tween(1100, easing = LinearEasing)), label = "spin"
    )
    Row(
        modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().rotate(angle)) {
                val s = 2.5.dp.toPx()
                val r = this.size.minDimension / 2 - s
                drawArc(
                    OrionEmerald, -90f, 220f, false,
                    topLeft = Offset(center.x - r, center.y - r),
                    size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
                    style = Stroke(s, cap = StrokeCap.Round)
                )
            }
            Box(
                Modifier.size(18.dp).clip(CircleShape).background(OrionNavy),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(OrionEmerald))
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(text, color = OrionTextLight, fontSize = 16.sp)
    }
}

/** Indicador pequeno para dentro de botões (substitui o spinner padrão). */
@Composable
fun OrionButtonSpinner(color: Color = OrionWhite, size: Dp = 20.dp) {
    val t = rememberInfiniteTransition(label = "btn")
    val angle by t.animateFloat(
        0f, 360f, infiniteRepeatable(tween(900, easing = LinearEasing)), label = "spin"
    )
    Canvas(Modifier.size(size).rotate(angle)) {
        val s = 2.dp.toPx()
        val r = this.size.minDimension / 2 - s
        drawArc(
            color, -90f, 260f, false,
            topLeft = Offset(center.x - r, center.y - r),
            size = androidx.compose.ui.geometry.Size(r * 2, r * 2),
            style = Stroke(s, cap = StrokeCap.Round)
        )
        drawCircle(color, radius = s * 1.2f, center = pointOn(center, r, 170f))
    }
}
