package orionpay.maquinha_simulate.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import orionpay.maquinha_simulate.ui.theme.*

/*
 * Sistema visual do SoftPOS: cabeçalho "herói" marinho com cantos inferiores arredondados, ações circulares
 * sobrepostas à borda do cabeçalho, cartões de aviso com barra de destaque, abas de segmento em pílula e barra
 * inferior escura com o item ativo em pílula. Cores: marinho + esmeralda do portal do lojista.
 */

val HeroShape = RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp)

/** Cabeçalho marinho com textura discreta (órbitas) e cantos inferiores arredondados. */
@Composable
fun HeroHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomSpace: Dp = 28.dp,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(HeroShape)
            .background(Brush.verticalGradient(listOf(OrionNavySoft, OrionNavy, OrionNavyDeep)))
    ) {
        HeroTexture(Modifier.matchParentSize())
        Column(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = bottomSpace)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    RoundIconAction(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", onClick = onBack)
                    Spacer(Modifier.width(12.dp))
                } else {
                    BrandMark()
                }
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), content = actions)
            }
            Spacer(Modifier.height(22.dp))
            if (eyebrow != null) {
                Text(eyebrow, color = OrionWhite.copy(alpha = 0.65f), fontSize = 14.sp)
                Spacer(Modifier.height(2.dp))
            }
            Text(
                title,
                color = OrionWhite,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}

/** Marca OrionPay: um ponto esmeralda em órbita + nome. */
@Composable
fun BrandMark(light: Boolean = true) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(30.dp).clip(CircleShape).background(OrionEmerald.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(OrionEmerald))
        }
        Spacer(Modifier.width(8.dp))
        Text(
            "OrionPay",
            color = if (light) OrionWhite else OrionNavy,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun HeroTexture(modifier: Modifier) {
    Canvas(modifier) {
        val ring = OrionWhite.copy(alpha = 0.05f)
        val c = Offset(size.width * 0.92f, size.height * 0.18f)
        listOf(0.35f, 0.6f, 0.85f, 1.1f).forEach { f ->
            drawCircle(ring, radius = size.width * f * 0.5f, center = c, style = Stroke(width = 1.2.dp.toPx()))
        }
        drawCircle(OrionEmerald.copy(alpha = 0.10f), radius = size.width * 0.28f, center = Offset(size.width * 0.05f, size.height))
    }
}

/** Botão redondo translúcido do canto do cabeçalho (busca, notificações, perfil...). */
@Composable
fun RoundIconAction(icon: ImageVector, description: String, onClick: () -> Unit = {}) {
    Box(
        Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(OrionWhite.copy(alpha = 0.12f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, description, tint = OrionWhite, modifier = Modifier.size(20.dp))
    }
}

/** Pílula translúcida dentro do cabeçalho (ex.: terminal, status). */
@Composable
fun HeroChip(text: String, icon: ImageVector? = null, dot: Color? = null) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(OrionWhite.copy(alpha = 0.12f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (dot != null) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
            Spacer(Modifier.width(6.dp))
        }
        if (icon != null) {
            Icon(icon, null, tint = OrionWhite, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, color = OrionWhite, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

/** Ação principal: círculo branco com sombra, sobreposto à borda do cabeçalho. */
@Composable
fun CircleAction(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(64.dp)
                .shadow(10.dp, CircleShape, ambientColor = OrionNavy, spotColor = OrionNavy)
                .clip(CircleShape)
                .background(if (highlighted) OrionEmerald else OrionWhite)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, label, tint = if (highlighted) OrionWhite else OrionNavy, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = OrionText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

/** Cartão de aviso: barra colorida à esquerda, ícone, título, descrição e seta. */
@Composable
fun NoticeCard(
    icon: ImageVector,
    title: String,
    description: String,
    accent: Color = OrionEmerald,
    onClick: (() -> Unit)? = null
) {
    Surface(
        color = OrionWhite,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.width(5.dp).fillMaxHeight().background(accent))
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                TonalIcon(icon, accent)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, color = OrionText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(description, color = OrionTextLight, fontSize = 13.sp, lineHeight = 18.sp)
                }
                if (onClick != null) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = OrionTextLight)
                }
            }
        }
    }
}

/** Ícone dentro de um quadrado arredondado tonal. */
@Composable
fun TonalIcon(icon: ImageVector, tint: Color = OrionNavy, size: Dp = 42.dp) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(14.dp)).background(tint.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

/** Abas de segmento em pílula. */
@Composable
fun SegmentedPills(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(OrionWhite)
            .padding(4.dp)
    ) {
        options.forEachIndexed { i, label ->
            val active = i == selected
            val bg by animateColorAsState(if (active) OrionNavy else Color.Transparent, label = "seg_bg")
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(bg)
                    .clickable { onSelect(i) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    color = if (active) OrionWhite else OrionTextLight,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Campo de busca em pílula. */
@Composable
fun SearchPill(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(OrionWhite)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Search, null, tint = OrionTextLight, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Text(placeholder, color = OrionTextLight, fontSize = 15.sp)
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = OrionText, fontSize = 15.sp),
                cursorBrush = SolidColor(OrionEmerald),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** Botão largo em pílula (ação principal da tela). */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    container: Color = OrionEmerald,
    trailingIcon: ImageVector? = null
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(50))
            .background(if (enabled) container else container.copy(alpha = 0.35f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text, color = OrionWhite, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            if (trailingIcon != null) {
                Spacer(Modifier.width(8.dp))
                Icon(trailingIcon, null, tint = OrionWhite, modifier = Modifier.size(20.dp))
            }
        }
    }
}

/** Opção em pílula de uma grade (ex.: parcelas). */
@Composable
fun ChoicePill(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) OrionNavy else OrionWhite)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (selected) OrionWhite else OrionText,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/** Rótulo de seção em maiúsculas. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        color = OrionTextLight,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
        modifier = modifier.padding(start = 4.dp, bottom = 10.dp)
    )
}

data class BottomItem(val label: String, val icon: ImageVector)

/** Barra inferior escura, curva no topo, com o item ativo em pílula. */
@Composable
fun OrionBottomBar(items: List<BottomItem>, selected: Int, onSelect: (Int) -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(OrionNavy)
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { i, item ->
                val active = i == selected
                val bg by animateColorAsState(
                    if (active) OrionEmerald.copy(alpha = 0.18f) else Color.Transparent,
                    label = "nav_bg"
                )
                Row(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(bg)
                        .clickable { onSelect(i) }
                        .padding(horizontal = if (active) 16.dp else 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        item.icon,
                        item.label,
                        tint = if (active) OrionEmerald else OrionWhite.copy(alpha = 0.6f),
                        modifier = Modifier.size(22.dp)
                    )
                    if (active) {
                        Spacer(Modifier.width(8.dp))
                        Text(item.label, color = OrionEmerald, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
