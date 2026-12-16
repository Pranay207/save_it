package com.phi.nance.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

private enum class SummaryPeriod(val tab: String, val description: String) {
    TODAY("Today", "today"), MONTH("Month", "this month"), YEAR("Year", "this year")
}

@Composable
fun SummaryCard(
    dailyExpenses: Double,
    dailyIncome: Double,
    monthlyExpenses: Double,
    monthlyIncome: Double,
    yearlyExpenses: Double,
    yearlyIncome: Double,
    currency: String,
    dailyCap: Double = 0.0,
    monthlyCap: Double = 0.0,
    yearlyCap: Double = 0.0,
    globalDailyExpenses: Double = 0.0,
    globalMonthlyExpenses: Double = 0.0,
    globalYearlyExpenses: Double = 0.0,
    totalOwedToMe: Double = 0.0,
    totalIOwe: Double = 0.0,
    brush: Brush? = null,
    modifier: Modifier = Modifier,
    onConfigureBudget: () -> Unit = {}
) {
    var period by rememberSaveable { mutableStateOf(SummaryPeriod.MONTH) }
    val locale = LocalLocale.current.platformLocale
    val expenses = when (period) {
        SummaryPeriod.TODAY -> dailyExpenses
        SummaryPeriod.MONTH -> monthlyExpenses
        SummaryPeriod.YEAR -> yearlyExpenses
    }
    val income = when (period) {
        SummaryPeriod.TODAY -> dailyIncome
        SummaryPeriod.MONTH -> monthlyIncome
        SummaryPeriod.YEAR -> yearlyIncome
    }
    val cap = when (period) {
        SummaryPeriod.TODAY -> dailyCap
        SummaryPeriod.MONTH -> monthlyCap
        SummaryPeriod.YEAR -> yearlyCap
    }
    val budgetSpent = when (period) {
        SummaryPeriod.TODAY -> globalDailyExpenses
        SummaryPeriod.MONTH -> globalMonthlyExpenses
        SummaryPeriod.YEAR -> globalYearlyExpenses
    }
    val progress by animateFloatAsState(
        targetValue = if (cap > 0.0) (budgetSpent / cap).coerceIn(0.0, 1.0).toFloat() else 0f,
        animationSpec = tween(350), label = "budget_progress"
    )
    val background = brush ?: Brush.linearGradient(listOf(Color(0xFF1640A0), Color(0xFF2865DB)))

    Column(modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(background).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                SummaryPeriod.entries.forEach { option ->
                    val selected = period == option
                    Box(
                        Modifier.weight(1f).clip(CircleShape)
                            .background(if (selected) Color.White.copy(alpha = .18f) else Color.Transparent)
                            .selectable(selected, role = Role.Tab, onClick = { period = option })
                            .defaultMinSize(minHeight = 48.dp)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(option.tab, color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Net ${period.description} · $currency", color = Color.White,
                    style = MaterialTheme.typography.labelLarge)
                DashboardAmount(income - expenses, color = Color.White, size = 36.sp)
                Text("Income minus expenses",
                    color = Color.White, style = MaterialTheme.typography.bodySmall)
            }

            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val stack = maxWidth < 300.dp || LocalDensity.current.fontScale > 1.2f
                if (stack) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SummaryMetric("Income", income)
                        SummaryMetric("Expenses", expenses)
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        Box(Modifier.weight(1f)) { SummaryMetric("Income", income) }
                        Box(Modifier.weight(1f)) { SummaryMetric("Expenses", expenses) }
                    }
                }
            }
        }

        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Budget ${period.description}", style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold)
                        Text("Across all accounts", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (cap > 0.0) {
                        TextButton(onClick = onConfigureBudget) { Text("Edit") }
                    }
                }
                if (cap > 0.0) {
                    Text("$currency ${formatDashboardAmount(budgetSpent, locale)} of ${formatDashboardAmount(cap, locale)}",
                        style = MaterialTheme.typography.bodyMedium)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = if (budgetSpent > cap) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                    Text(
                        if (budgetSpent > cap) "Over budget by $currency ${formatDashboardAmount(budgetSpent - cap, locale)}"
                        else "$currency ${formatDashboardAmount(cap - budgetSpent, locale)} left in this budget",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (budgetSpent > cap) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text("No limit set for this period.", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(onClick = onConfigureBudget) { Text("Set a budget") }
                }
            }
        }

        if (totalOwedToMe > 0.0 || totalIOwe > 0.0) {
            Column(Modifier.padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Shared expenses · all accounts", style = MaterialTheme.typography.labelLarge)
                Text("Owed to you: $currency ${formatDashboardAmount(totalOwedToMe, locale)}",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("You owe: $currency ${formatDashboardAmount(totalIOwe, locale)}",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SummaryMetric(label: String, amount: Double) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = Color.White, style = MaterialTheme.typography.bodySmall)
        DashboardAmount(amount, color = Color.White, size = 21.sp)
    }
}

@Composable
private fun DashboardAmount(amount: Double, color: Color, size: TextUnit) {
    val value = formatDashboardAmount(amount, LocalLocale.current.platformLocale)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val fontScale = LocalDensity.current.fontScale
        val fittingSize = minOf(size.value, maxWidth.value / (value.length.coerceAtLeast(1) * .65f * fontScale))
            .coerceAtLeast(16f).sp
        Text(value, color = color, fontSize = fittingSize, fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"))
    }
}

internal fun formatDashboardAmount(amount: Double, locale: Locale): String {
    if (!amount.isFinite()) return "Unavailable"
    return NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }.format(amount)
}
