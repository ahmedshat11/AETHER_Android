package com.aether.financialos

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private val Bg = Color(0xFF080D16)
private val Panel = Color(0xFF111A29)
private val Accent = Color(0xFF32C7A0)
private val Muted = Color(0xFF91A0B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AetherApp() }
    }
}

private val agents = listOf(
    "المدير التنفيذي" to "CEO", "التحليل الفني الكلاسيكي" to "TA", "VSA" to "VSA",
    "تدفق الأوامر والحجم" to "Order Flow", "موجات إليوت" to "Elliott", "التحليل الأساسي والاقتصادي" to "Macro",
    "استراتيجي المخاطر A" to "Risk A", "استراتيجي المخاطر B" to "Risk B", "مدير المخاطر" to "Risk Director",
    "الأنماط التوافقية" to "Harmonics", "الزمن والدورات" to "Cycles", "التحليل متعدد الأطر" to "MTF",
    "المؤشرات والزخم" to "Indicators", "Smart Money / ICT" to "ICT", "المحلل الكمي" to "Quant",
    "مهندس الاختبارات" to "Backtesting", "البحث والتطوير" to "R&D", "مسؤول أمن المنصة" to "Security"
)

@Composable
private fun AetherApp() {
    var page by remember { mutableStateOf("home") }
    var selectedAgent by remember { mutableStateOf(agents[1].first) }
    var symbol by remember { mutableStateOf("BTCUSDT") }
    var interval by remember { mutableStateOf("15m") }
    var provider by remember { mutableStateOf("openai") }
    var baseUrl by remember { mutableStateOf("https://api.openai.com/v1") }
    var model by remember { mutableStateOf("gpt-4o-mini") }
    var apiKey by remember { mutableStateOf(SecretStore.get("api_key")) }
    var status by remember { mutableStateOf("جاهز — بيانات Binance العامة") }
    var testResult by remember { mutableStateOf("") }
    var prompt by remember { mutableStateOf("حلل الاتجاه والبنية ومستويات الدعم والمقاومة، واذكر الأدلة والسيناريو البديل.") }
    var agentOutput by remember { mutableStateOf("") }
    val context = LocalContext.current

    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Bg, surface = Panel)) {
        Scaffold(containerColor = Bg, bottomBar = {
            NavigationBar(containerColor = Panel) {
                NavigationBarItem(selected = page == "home", onClick = { page = "home" }, icon = { Icon(Icons.Default.Dashboard, null) }, label = { Text("الرئيسية") })
                NavigationBarItem(selected = page == "chart", onClick = { page = "chart" }, icon = { Icon(Icons.Default.ShowChart, null) }, label = { Text("الشارت") })
                NavigationBarItem(selected = page == "team", onClick = { page = "team" }, icon = { Icon(Icons.Default.Groups, null) }, label = { Text("الفريق") })
                NavigationBarItem(selected = page == "settings", onClick = { page = "settings" }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("الإعدادات") })
            }
        }) { pad ->
            Column(Modifier.fillMaxSize().padding(pad).background(Bg).padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) { Text("AETHER", color = Color.White, style = MaterialTheme.typography.headlineMedium); Text("FINANCIAL INTELLIGENCE", color = Muted, style = MaterialTheme.typography.labelSmall) }
                    Surface(color = Color(0xFF12372F), shape = RoundedCornerShape(50)) { Text("● محلي", color = Accent, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) }
                }
                Spacer(Modifier.height(12.dp))
                when (page) {
                    "home" -> HomeScreen(status, symbol) { page = it }
                    "chart" -> ChartScreen(symbol, { symbol = it }, interval, { interval = it })
                    "team" -> TeamScreen(selectedAgent, { selectedAgent = it }, prompt, { prompt = it }, agentOutput, { agentOutput = it }, apiKey, baseUrl, model, { status = it })
                    "settings" -> SettingsScreen(provider, { provider = it }, baseUrl, { baseUrl = it }, model, { model = it }, apiKey, { apiKey = it }, testResult, { testResult = it })
                }
            }
        }
    }
}

@Composable private fun HomeScreen(status: String, symbol: String, navigate: (String) -> Unit) {
    Text("مركز القيادة", color = Color.White, style = MaterialTheme.typography.titleLarge)
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatCard("السوق المحدد", symbol, Modifier.weight(1f)); StatCard("وضع التشغيل", "قراءة وتحليل", Modifier.weight(1f))
    }
    Spacer(Modifier.height(10.dp))
    Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) { Text("حالة النظام", color = Accent); Spacer(Modifier.height(4.dp)); Text(status, color = Color.White) }
    }
    Spacer(Modifier.height(14.dp)); Text("مساحات العمل", color = Color.White, style = MaterialTheme.typography.titleMedium)
    listOf("الشارت الرئيسي" to "chart", "فريق المحللين" to "team", "إعدادات مزود الذكاء الاصطناعي" to "settings").forEach { (label, target) ->
        Surface(color = Panel, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { navigate(target) }) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Text(label, color = Color.White, modifier = Modifier.weight(1f)); Icon(Icons.Default.ChevronRight, null, tint = Accent) } }
    }
    Spacer(Modifier.height(10.dp)); Text("تنبيه: الإصدار الحالي للتحليل والبحث فقط. لا ينفذ أوامر تداول.", color = Muted, style = MaterialTheme.typography.bodySmall)
}

@Composable private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(color = Panel, shape = RoundedCornerShape(14.dp), modifier = modifier) { Column(Modifier.padding(13.dp)) { Text(title, color = Muted); Text(value, color = Color.White, style = MaterialTheme.typography.titleMedium) } }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable private fun ChartScreen(symbol: String, onSymbol: (String) -> Unit, interval: String, onInterval: (String) -> Unit) {
    var input by remember { mutableStateOf(symbol) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(input, { input = it.uppercase() }, label = { Text("رمز السوق") }, modifier = Modifier.weight(1f), singleLine = true)
        Spacer(Modifier.width(8.dp)); Button(onClick = { onSymbol(input.trim().ifBlank { "BTCUSDT" }) }) { Text("عرض") }
    }
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) { listOf("1m", "5m", "15m", "1h", "4h", "1d").forEach { FilterChip(selected = interval == it, onClick = { onInterval(it) }, label = { Text(it) }) } }
    Spacer(Modifier.height(8.dp))
    key(symbol, interval) {
        AndroidView(factory = { ctx -> WebView(ctx).apply {
            settings.javaScriptEnabled = true; settings.domStorageEnabled = true; webChromeClient = WebChromeClient(); webViewClient = WebViewClient()
            loadUrl("file:///android_asset/chart.html?symbol=$symbol&interval=$interval")
        } }, modifier = Modifier.fillMaxWidth().weight(1f))
    }
    Text("المصدر: Binance Spot — REST للتحميل الأولي وWebSocket للتحديثات. الرسومات محفوظة داخل مساحة التطبيق.", color = Muted, style = MaterialTheme.typography.bodySmall)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun TeamScreen(selected: String, onSelected: (String) -> Unit, prompt: String, onPrompt: (String) -> Unit, output: String, onOutput: (String) -> Unit, apiKey: String, baseUrl: String, model: String, onStatus: (String) -> Unit) {
    Text("مساحات الموظفين الخاصة", color = Color.White, style = MaterialTheme.typography.titleLarge)
    Text("كل موظف له مساحة تحليل مستقلة؛ لا تظهر ملاحظات موظف لآخر تلقائيًا.", color = Muted, style = MaterialTheme.typography.bodySmall)
    Spacer(Modifier.height(8.dp))
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(selected, {}, readOnly = true, label = { Text("اختر الموظف") }, modifier = Modifier.menuAnchor().fillMaxWidth(), trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) })
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) { agents.forEach { a -> DropdownMenuItem(text = { Text(a.first) }, onClick = { onSelected(a.first); expanded = false; onOutput(WorkspaceStore.get(a.first)) }) } }
    }
    Spacer(Modifier.height(8.dp))
    Surface(color = Panel, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
        Text("مساحة العمل: $selected", color = Accent)
        OutlinedTextField(prompt, onPrompt, label = { Text("مهمة التحليل") }, modifier = Modifier.fillMaxWidth().heightIn(min = 90.dp))
        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            if (apiKey.isBlank()) { onOutput("أضف مفتاح API من الإعدادات أولًا."); return@Button }
            onStatus("جارٍ إرسال طلب إلى مزود الذكاء الاصطناعي")
            AiClient.run(baseUrl, apiKey, model, selected + "\n" + prompt) { result -> onOutput(result); WorkspaceStore.put(selected, result); onStatus("اكتمل طلب الموظف") }
        }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.AutoAwesome, null); Spacer(Modifier.width(6.dp)); Text("تشغيل الموظف عبر API") }
        Spacer(Modifier.height(8.dp)); Text("تقرير الموظف", color = Muted)
        Text(output.ifBlank { "لا توجد نتائج محفوظة بعد." }, color = Color.White)
        Spacer(Modifier.height(8.dp)); OutlinedButton(onClick = { WorkspaceStore.put(selected, output); onOutput("تم حفظ التقرير في مساحة هذا الموظف.") }, modifier = Modifier.fillMaxWidth()) { Text("حفظ التقرير") }
    } }
    Spacer(Modifier.height(8.dp)); Text("الشارت الخاص بالموظف", color = Color.White, style = MaterialTheme.typography.titleMedium)
    key(selected) { AgentChart(selected) }
    Spacer(Modifier.height(8.dp)); Text("الموظفون: ${agents.size} تخصصًا مبدئيًا", color = Muted)
}


@SuppressLint("SetJavaScriptEnabled")
@Composable private fun AgentChart(agent: String) {
    AndroidView(factory = { ctx -> WebView(ctx).apply {
        settings.javaScriptEnabled = true; settings.domStorageEnabled = true; webChromeClient = WebChromeClient(); webViewClient = WebViewClient()
        val id = java.net.URLEncoder.encode(agent, "UTF-8")
        loadUrl("file:///android_asset/chart.html?symbol=BTCUSDT&interval=15m&agent=$id")
    } }, modifier = Modifier.fillMaxWidth().height(330.dp))
}

@Composable private fun SettingsScreen(provider: String, onProvider: (String) -> Unit, baseUrl: String, onBaseUrl: (String) -> Unit, model: String, onModel: (String) -> Unit, apiKey: String, onApiKey: (String) -> Unit, result: String, onResult: (String) -> Unit) {
    var showKey by remember { mutableStateOf(false) }
    Text("إعدادات الذكاء الاصطناعي", color = Color.White, style = MaterialTheme.typography.titleLarge)
    Text("يُخزّن المفتاح محليًا باستخدام Android Keystore. لا ترسله في المحادثة.", color = Muted, style = MaterialTheme.typography.bodySmall)
    Spacer(Modifier.height(10.dp))
    OutlinedTextField(provider, onProvider, label = { Text("المزود / الاسم") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
    OutlinedTextField(baseUrl, onBaseUrl, label = { Text("Base URL متوافق مع OpenAI") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
    OutlinedTextField(model, onModel, label = { Text("اسم النموذج") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
    OutlinedTextField(apiKey, { onApiKey(it); SecretStore.put("api_key", it) }, label = { Text("API Key") }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = if (showKey) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation())
    Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(showKey, { showKey = it }); Text("إظهار المفتاح", color = Muted) }
    Button(onClick = {
        SecretStore.put("api_key", apiKey)
        AiClient.run(baseUrl, apiKey, model, "Reply with the single word OK") { onResult(it.take(1200)) }
    }, modifier = Modifier.fillMaxWidth()) { Text("اختبار الاتصال الحقيقي") }
    if (result.isNotBlank()) Text("النتيجة: $result", color = Accent, modifier = Modifier.padding(top = 10.dp))
    Spacer(Modifier.height(8.dp)); Text("مثال OpenRouter: https://openrouter.ai/api/v1 — اختر اسم النموذج من المزود.", color = Muted, style = MaterialTheme.typography.bodySmall)
}

private object AiClient {
    private val client = OkHttpClient.Builder().callTimeout(45, TimeUnit.SECONDS).build()
    fun run(base: String, key: String, model: String, prompt: String, done: (String) -> Unit) {
        Thread {
            try {
                val url = base.trimEnd('/') + "/chat/completions"
                val json = JSONObject().put("model", model).put("messages", org.json.JSONArray().put(JSONObject().put("role", "user").put("content", prompt)))
                val body = json.toString().toRequestBody("application/json".toMediaType())
                val req = Request.Builder().url(url).header("Authorization", "Bearer $key").post(body).build()
                client.newCall(req).execute().use { response ->
                    val text = response.body?.string().orEmpty()
                    if (!response.isSuccessful) done("HTTP ${response.code}: ${text.take(900)}")
                    else done(JSONObject(text).optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("message")?.optString("content") ?: text.take(1500))
                }
            } catch (e: Exception) { done("تعذر الاتصال: ${e.message}") }
        }.start()
    }
}

private object SecretStore {
    private const val PREF = "aether_secure"
    private const val ALIAS = "AETHER_AES_KEY"
    private fun key(): java.security.Key {
        val ks = java.security.KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        if (ks.containsAlias(ALIAS)) return ks.getKey(ALIAS, null)
        val gen = javax.crypto.KeyGenerator.getInstance("AES", "AndroidKeyStore")
        gen.init(android.security.keystore.KeyGenParameterSpec.Builder(ALIAS, android.security.keystore.KeyProperties.PURPOSE_ENCRYPT or android.security.keystore.KeyProperties.PURPOSE_DECRYPT).setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE).build())
        return gen.generateKey()
    }
    fun put(name: String, value: String) {
        try { val c = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding"); c.init(javax.crypto.Cipher.ENCRYPT_MODE, key()); val iv = android.util.Base64.encodeToString(c.iv, android.util.Base64.NO_WRAP); val enc = android.util.Base64.encodeToString(c.doFinal(value.toByteArray()), android.util.Base64.NO_WRAP); App.instance.getSharedPreferences(PREF, 0).edit().putString(name, "$iv:$enc").apply() } catch (_: Exception) {}
    }
    fun get(name: String): String {
        return try { val v = App.instance.getSharedPreferences(PREF, 0).getString(name, "") ?: ""; if (v.isBlank()) return ""; val p = v.split(":", limit = 2); val c = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding"); c.init(javax.crypto.Cipher.DECRYPT_MODE, key(), javax.crypto.spec.GCMParameterSpec(128, android.util.Base64.decode(p[0], android.util.Base64.NO_WRAP))); String(c.doFinal(android.util.Base64.decode(p[1], android.util.Base64.NO_WRAP))) } catch (_: Exception) { "" }
    }
}

private object WorkspaceStore {
    fun put(agent: String, value: String) { App.instance.getSharedPreferences("agent_workspaces", 0).edit().putString(agent, value).apply() }
    fun get(agent: String): String = App.instance.getSharedPreferences("agent_workspaces", 0).getString(agent, "") ?: ""
}

class App : android.app.Application() { override fun onCreate() { super.onCreate(); instance = this }; companion object { lateinit var instance: App } }
