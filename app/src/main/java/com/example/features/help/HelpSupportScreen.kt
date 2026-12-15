package com.example.features.help

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.core.l10n.strings
import com.example.ui.components.Za2zo2aTopBar

private data class FaqEntry(val category: String, val question: String, val answer: String)

private val englishFaqs = listOf(
    FaqEntry("Moto Rides", "How do I book a motorcycle ride on TenoDrive?", "Tap 'Enter destination' on the home screen, choose your drop-off point on the map, select Moto ≤50cc, Moto +125cc, or Maxi Scooter, and tap Confirm & Request Moto. A helmet is provided on every trip."),
    FaqEntry("Documents", "What documents are required for Small vs Large Motorcycles?", "Small Motorcycles (≤ 50cc): Driver & Helmet Selfie, National ID (CIN), Ownership Title/Invoice, Insurance, Motorcycle Photo, and Criminal Record. Large Motorcycles (> 50cc): Driver & Helmet Selfie, National ID (CIN), Moto License (Cat. A/A1), Carte Grise, Insurance, Motorcycle Photo, and Criminal Record."),
    FaqEntry("Payments", "How do riders pay for motorcycle rides?", "Riders pay the exact fare in cash directly to the driver at drop-off. No bank card or rider wallet top-up is required."),
    FaqEntry("Promos", "How do I apply a promo code?", "When booking a motorcycle ride, tap the Promo chip on the booking sheet and enter a code like TENO20 or WELCOME10 to apply an instant discount."),
    FaqEntry("Rides", "How does the 4-digit ride PIN work?", "When a moto driver accepts your trip, TenoDrive generates a 4-digit PIN. Share it with your driver at pickup so they can start the trip safely."),
    FaqEntry("Safety", "How do I trigger SOS in an emergency?", "Open Safety & Emergency and hold the SOS button for 1 second. TenoDrive attaches your GPS coordinates and opens WhatsApp for your trusted contacts."),
    FaqEntry("Drivers", "How do driver balance and the 12% commission work?", "Moto drivers recharge their TenoDrive account balance in advance. On every completed cash trip, TenoDrive deducts a 12% commission from the driver's credit while the driver keeps 88% net cash.")
)

private val arabicFaqs = listOf(
    FaqEntry("رحلات الدراجات", "كيف أحجز رحلة دراجة نارية عبر TenoDrive؟", "اضغط على 'أدخل الوجهة' في الشاشة الرئيسية، حدد وجهتك على الخريطة، اختر دراجة ≤50cc أو دراجة +125cc أو ماكسي سكوتر، ثم اضغط تأكيد وطلب الدراجة. تتوفر الخوذة في كل رحلة."),
    FaqEntry("الوثائق", "ما هي وثائق الدراجة النارية الصغيرة والكبيرة؟", "الدراجة الصغيرة (≤ 50cc): صورة شخصية مع الخوذة، البطاقة الوطنية (CIN)، شهادة الملكية أو فاتورة الشراء، شهادة التأمين، صورة الدراجة، والسجل العدلي.\nالدراجة الكبيرة (> 50cc): صورة شخصية مع الخوذة، البطاقة الوطنية (CIN)، رخصة السياقة صنف A/A1، البطاقة الرمادية، شهادة التأمين، صورة الدراجة، والسجل العدلي."),
    FaqEntry("الدفع", "كيف يدفع الراكب قيمة الرحلة؟", "يدفع الراكب قيمة الأجرة نقدًا مباشرة للسائق عند نهاية كل رحلة، ولا يحتاج الراكب إلى بطاقة بنكية أو شحن محفظة."),
    FaqEntry("العروض", "كيف أستخدم كود الخصم؟", "أثناء حجز الرحلة، اضغط على زر كود الخصم وأدخل مثلًا TENO20 أو WELCOME10 للحصول على تخفيض فوري على الأجرة."),
    FaqEntry("الرحلات", "كيف يعمل رمز التحقق PIN المكون من ٤ أرقام؟", "عند قبول السائق لطلبك، ينشئ TenoDrive رمزًا من ٤ أرقام. شاركه مع السائق عند نقطة الانطلاق لبدء الرحلة بأمان."),
    FaqEntry("الأمان", "كيف أفعّل نداء الاستغاثة SOS في الطوارئ؟", "افتح الأمان والطوارئ واضغط مطولًا على زر الاستغاثة لثانية واحدة، وسيتم إرفاق موقعك المباشر لجهات الطوارئ عبر واتساب."),
    FaqEntry("السائقون", "كيف يعمل شحن حساب السائق وعمولة 12%؟", "يشحن سائق الدراجة النارية حسابه مسبقًا في TenoDrive، ومع كل رحلة مكتملة يتم خصم عمولة المنصة بنسبة 12% تلقائيًا من رصيد حسابه ويحتفظ السائق بـ 88% نقدًا.")
)

@Composable
fun HelpSupportScreen(onBack: () -> Unit) {
    val s = strings
    val context = LocalContext.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val entries = if (isRtl) arabicFaqs else englishFaqs
    var query by remember { mutableStateOf("") }
    var expandedIndex by remember { mutableStateOf<Int?>(0) }

    val filtered = remember(query, isRtl) {
        if (query.isBlank()) entries
        else entries.filter {
            it.question.contains(query, ignoreCase = true) ||
                it.answer.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
        }
    }

    Scaffold(topBar = { Za2zo2aTopBar(title = s.helpTitle, onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = s.helpHowCanWeHelp,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(if (isRtl) "ابحث في الأسئلة الشائعة…" else "Search FAQ…") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filtered.forEachIndexed { idx, item ->
                    val expanded = expandedIndex == idx
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedIndex = if (expanded) null else idx }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.category.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = item.question,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Icon(
                                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null
                                )
                            }
                            AnimatedVisibility(visible = expanded) {
                                Text(
                                    text = item.answer,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112")))
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("112")
                }
                OutlinedButton(
                    onClick = {
                        val mail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:support@tenodrive.app"))
                        runCatching { context.startActivity(mail) }
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Filled.Email, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isRtl) "راسلنا" else "Email")
                }
            }
        }
    }
}
