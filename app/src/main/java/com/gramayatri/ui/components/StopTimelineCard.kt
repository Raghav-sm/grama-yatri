package com.gramayatri.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gramayatri.R
import com.gramayatri.data.model.StopUiState
import com.gramayatri.ui.theme.*

@Composable
fun StopTimelineCard(
    state: StopUiState,
    isLast: Boolean,
    modifier: Modifier = Modifier
) {
    val pulse = rememberInfiniteTransition(label = "pulse")
    val pulseScale by pulse.animateFloat(
        initialValue = 1f, targetValue = if (state.isBusHere) 1.6f else 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = EaseInOut), RepeatMode.Reverse),
        label = "scale"
    )

    Row(modifier = modifier.fillMaxWidth().padding(horizontal = 18.dp)) {

        // ── Timeline column ───────────────────────────────────────────────────
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(24.dp)) {

            // Dot
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(24.dp)) {
                when {
                    state.isBusHere -> {
                        Box(modifier = Modifier.size((14 * pulseScale).dp).clip(CircleShape)
                            .background(Orange.copy(alpha = 0.22f)))
                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Orange))
                    }
                    state.busAlreadyPassed ->
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(DotPassed))
                    else ->
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape)
                            .background(AppSurface)
                            .then(Modifier.padding(1.dp))) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(color = DotFuture, radius = size.minDimension / 2,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
                            }
                        }
                }
            }

            // Connecting line
            if (!isLast) {
                val lineColor = when {
                    state.busAlreadyPassed -> LinePassed
                    state.isBusHere        -> Orange.copy(alpha = 0.38f)
                    else                   -> LineFuture
                }
                Box(modifier = Modifier.width(2.dp)
                    .height(if (state.liveEta != null) 72.dp else 48.dp)
                    .background(lineColor))
            }
        }

        Spacer(Modifier.width(14.dp))

        // ── Content ───────────────────────────────────────────────────────────
        Column(modifier = Modifier.fillMaxWidth()
            .padding(top = 2.dp, bottom = if (isLast) 0.dp else 10.dp)) {

            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {

                Text(
                    text = state.stop.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (state.isBusHere) 14.sp else 12.sp,
                    color = when {
                        state.isBusHere        -> TextPrimary
                        state.busAlreadyPassed -> TextMuted
                        else                   -> TextPrimary
                    },
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = state.stop.scheduled_departure,
                    style = MaterialTheme.typography.labelMedium,
                    color = when {
                        state.isBusHere        -> Orange
                        state.busAlreadyPassed -> TextGhost
                        else                   -> TextGhost
                    },
                    fontWeight = if (state.isBusHere) FontWeight.ExtraBold else FontWeight.SemiBold
                )
            }

            // Sub-pills
            if (state.isBusHere) {
                Spacer(Modifier.height(4.dp))
                Surface(shape = RoundedCornerShape(20.dp), color = OrangeLight) {
                    Text("🚌 ${stringResource(R.string.bus_here)}", modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = Orange, fontWeight = FontWeight.ExtraBold)
                }
            }

            // Live ETA
            if (state.liveEta != null && !state.isBusHere) {
                Spacer(Modifier.height(3.dp))
                Text(text = state.liveEta,
                    style = MaterialTheme.typography.labelMedium,
                    color = Orange, fontWeight = FontWeight.Bold)
                if (state.reportedBy != null) {
                    Text(text = "via ${state.reportedBy}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted)
                }
            }
        }
    }
}
