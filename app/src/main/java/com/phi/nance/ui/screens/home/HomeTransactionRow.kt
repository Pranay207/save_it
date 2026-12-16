package com.phi.nance.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.phi.nance.domain.model.Category
import com.phi.nance.domain.model.Transaction
import com.phi.nance.domain.model.TransactionType
import com.phi.nance.ui.components.formatDashboardAmount
import com.phi.nance.ui.components.iconRes
import java.text.SimpleDateFormat
import java.util.Date

@Composable
internal fun HomeTransactionRow(
    transaction: Transaction,
    currency: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = LocalLocale.current.platformLocale
    val category = Category.fromSlug(transaction.category)
    val expense = transaction.type == TransactionType.EXPENSE
    val incomeColor = if (MaterialTheme.colorScheme.background.luminance() < .5f)
        Color(0xFF6EE6AE) else Color(0xFF16643C)
    val amountColor = if (expense) MaterialTheme.colorScheme.error else incomeColor
    val amount = "${if (expense) "−" else "+"}${formatDashboardAmount(transaction.amount, locale)} $currency"
    val time = SimpleDateFormat("h:mm a", locale).format(Date(transaction.timestamp))

    Surface(onClick = onClick, modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(16.dp)) {
            val stackAmount = maxWidth < 300.dp || LocalDensity.current.fontScale > 1.2f
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Icon(painterResource(category.iconRes), contentDescription = null,
                        modifier = Modifier.padding(12.dp).size(20.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(transaction.title, style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("${category.label} · $time", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (stackAmount) {
                        Text(amount, color = amountColor, style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold)
                    }
                }
                if (!stackAmount) {
                    Spacer(Modifier.width(12.dp))
                    Text(amount, color = amountColor, style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(.8f))
                }
            }
        }
    }
}
