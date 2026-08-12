package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.TownKartGreen

data class TimelineStep(
    val key: String,
    val title: String,
    val subtitle: String
)

val ORDER_STEPS = listOf(
    TimelineStep("PLACED", "Order Placed", "We received your order"),
    TimelineStep("CONFIRMED", "Order Confirmed", "Store accepted your order"),
    TimelineStep("PICKING", "Picking Items", "Staff assembling products from store shelves"),
    TimelineStep("PACKED", "Packed", "Order sealed & ready for rider pickup"),
    TimelineStep("OUT_FOR_DELIVERY", "Out for Delivery", "Rider on the way to your address"),
    TimelineStep("DELIVERED", "Delivered", "Handed over at your doorstep")
)

@Composable
fun OrderStatusTimeline(
    currentStatus: String,
    modifier: Modifier = Modifier
) {
    val currentStepIndex = when (currentStatus) {
        "PLACED" -> 0
        "CONFIRMED" -> 1
        "PICKING" -> 2
        "PACKED" -> 3
        "OUT_FOR_DELIVERY" -> 4
        "DELIVERED" -> 5
        "CANCELLED" -> -1
        else -> 0
    }

    if (currentStatus == "CANCELLED") {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
            modifier = modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "This order was cancelled.",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFDC2626),
                    fontSize = 14.sp
                )
            }
        }
        return
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Live Order Tracking Status",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            ORDER_STEPS.forEachIndexed { index, step ->
                val isCompleted = index <= currentStepIndex
                val isCurrent = index == currentStepIndex

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    // Indicator Column
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(28.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isCurrent -> TownKartGreen
                                        isCompleted -> TownKartGreen.copy(alpha = 0.8f)
                                        else -> Color(0xFFE5E7EB)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCompleted) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            } else {
                                Text(
                                    text = "${index + 1}",
                                    fontSize = 10.sp,
                                    color = Color(0xFF9CA3AF),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (index < ORDER_STEPS.size - 1) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(32.dp)
                                    .background(
                                        if (index < currentStepIndex) TownKartGreen
                                        else Color(0xFFE5E7EB)
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Text Info
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (index < ORDER_STEPS.size - 1) 16.dp else 0.dp)
                    ) {
                        Text(
                            text = step.title,
                            fontSize = 13.sp,
                            fontWeight = if (isCurrent) FontWeight.ExtraBold else if (isCompleted) FontWeight.Bold else FontWeight.Medium,
                            color = if (isCompleted) MaterialTheme.colorScheme.onSurface else Color(0xFF9CA3AF)
                        )
                        Text(
                            text = step.subtitle,
                            fontSize = 11.sp,
                            color = if (isCurrent) TownKartGreen else Color(0xFF6B7280)
                        )
                    }
                }
            }
        }
    }
}
