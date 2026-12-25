package com.germanvokab.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Vocab(
    val german: String, val english: String, val punjabi: String,
    val example: String, val exampleEnglish: String, val examplePunjabi: String,
    val level: String, val type: String
)

private val seedWords = listOf(
    Vocab("sich kümmern um", "to take care of", "ਦਾ ਧਿਆਨ ਰੱਖਣਾ", "Ich kümmere mich um die Bestellung.", "I will take care of the order.", "ਮੈਂ ਆਰਡਰ ਦਾ ਧਿਆਨ ਰੱਖਾਂਗਾ।", "A2", "Verb"),
    Vocab("vereinbaren", "to arrange / agree", "ਤੈਅ ਕਰਨਾ", "Wir vereinbaren einen Termin.", "We arrange an appointment.", "ਅਸੀਂ ਇੱਕ ਸਮਾਂ ਤੈਅ ਕਰਦੇ ਹਾਂ।", "A2", "Verb"),
    Vocab("erledigen", "to get something done", "ਨਿਪਟਾਉਣਾ", "Ich muss heute viel erledigen.", "I have a lot to get done today.", "ਮੈਨੂੰ ਅੱਜ ਬਹੁਤ ਕੰਮ ਨਿਪਟਾਉਣਾ ਹੈ।", "B1", "Verb"),
    Vocab("sich bewerben", "to apply", "ਅਰਜ਼ੀ ਦੇਣਾ", "Ich bewerbe mich um diese Stelle.", "I am applying for this position.", "ਮੈਂ ਇਸ ਅਹੁਦੇ ਲਈ ਅਰਜ਼ੀ ਦੇ ਰਿਹਾ ਹਾਂ।", "B1", "Verb"),
    Vocab("zuverlässig", "reliable", "ਭਰੋਸੇਯੋਗ", "Sie ist sehr zuverlässig.", "She is very reliable.", "ਉਹ ਬਹੁਤ ਭਰੋਸੇਯੋਗ ਹੈ।", "B1", "Adjective"),
    Vocab("die Voraussetzung", "requirement / prerequisite", "ਲੋੜੀਂਦੀ ਸ਼ਰਤ", "Gute Deutschkenntnisse sind eine Voraussetzung.", "Good German skills are a requirement.", "ਚੰਗੀ ਜਰਮਨ ਭਾਸ਼ਾ ਦੀ ਜਾਣਕਾਰੀ ਇੱਕ ਲੋੜੀਂਦੀ ਸ਼ਰਤ ਹੈ।", "B2", "Noun"),
    Vocab("Bescheid geben", "to let someone know", "ਸੂਚਿਤ ਕਰਨਾ", "Gib mir bitte Bescheid.", "Please let me know.", "ਕਿਰਪਾ ਕਰਕੇ ਮੈਨੂੰ ਦੱਸ ਦੇਣਾ।", "B1", "Expression"),
    Vocab("abhängig von", "dependent on", "ਉੱਤੇ ਨਿਰਭਰ", "Das hängt vom Wetter ab.", "That depends on the weather.", "ਇਹ ਮੌਸਮ ਉੱਤੇ ਨਿਰਭਰ ਕਰਦਾ ਹੈ।", "B1", "Expression"),
    Vocab("zur Verfügung stehen", "to be available", "ਉਪਲਬਧ ਹੋਣਾ", "Ich stehe Ihnen morgen zur Verfügung.", "I am available to you tomorrow.", "ਮੈਂ ਕੱਲ੍ਹ ਤੁਹਾਡੇ ਲਈ ਉਪਲਬਧ ਹਾਂ।", "B2", "Expression"),
    Vocab("sich beschweren", "to complain", "ਸ਼ਿਕਾਇਤ ਕਰਨਾ", "Der Kunde beschwert sich über den Service.", "The customer complains about the service.", "ਗਾਹਕ ਸੇਵਾ ਬਾਰੇ ਸ਼ਿਕਾਇਤ ਕਰਦਾ ਹੈ।", "B1", "Verb")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GermanVokabApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GermanVokabApp() {
    var level by remember { mutableStateOf("All") }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Vocab?>(null) }
    var saved by remember { mutableStateOf(setOf<String>()) }
    val levels = listOf("All", "A1", "A2", "B1", "B2")
    val words = seedWords.filter {
        (level == "All" || it.level == level) &&
        (query.isBlank() || listOf(it.german, it.english, it.punjabi).any { s -> s.contains(query, true) })
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF2457D6), secondary = Color(0xFF16A6A1))) {
        Scaffold(topBar = {
            TopAppBar(title = { Column {
                Text("German Vokab", fontWeight = FontWeight.Bold)
                Text("Daily-use German • A1–B2", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } })
        }) { padding ->
            if (selected == null) {
                Column(Modifier.padding(padding).padding(horizontal = 16.dp).fillMaxSize()) {
                    OutlinedTextField(
                        value = query, onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search German, English or Punjabi") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Vocabulary level", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                        levels.forEach { item ->
                            FilterChip(selected = level == item, onClick = { level = item }, label = { Text(item) })
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("German", Modifier.weight(1.25f), fontWeight = FontWeight.Bold)
                        Text("English", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                        Text("Punjabi", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider()
                    LazyColumn {
                        items(words) { word ->
                            Row(Modifier.fillMaxWidth().clickable { selected = word }.padding(vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1.25f)) {
                                    Text(word.german, fontWeight = FontWeight.SemiBold)
                                    Text("${word.level} • ${word.type}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                }
                                Text(word.english, Modifier.weight(1f), fontSize = 13.sp)
                                Text(word.punjabi, Modifier.weight(1f), fontSize = 13.sp)
                            }
                            HorizontalDivider(color = Color(0xFFE9EDF4))
                        }
                    }
                    Text("Starter sample: ${seedWords.size} entries • 5,000-word target", modifier = Modifier.padding(vertical = 8.dp), fontSize = 11.sp, color = Color.Gray)
                }
            } else {
                val word = selected!!
                Column(Modifier.padding(padding).padding(20.dp).fillMaxSize()) {
                    Text("← Back to vocabulary", Modifier.clickable { selected = null }, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(20.dp))
                    Text(word.german, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Text("${word.level} • ${word.type}", color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(16.dp))
                    Text("English", fontWeight = FontWeight.Bold); Text(word.english)
                    Spacer(Modifier.height(8.dp))
                    Text("Punjabi", fontWeight = FontWeight.Bold); Text(word.punjabi)
                    Spacer(Modifier.height(18.dp)); HorizontalDivider(); Spacer(Modifier.height(18.dp))
                    Text("Example sentence", fontWeight = FontWeight.Bold)
                    Text(word.example, fontSize = 19.sp, color = MaterialTheme.colorScheme.primary)
                    Text(word.exampleEnglish); Text(word.examplePunjabi)
                    Spacer(Modifier.height(20.dp))
                    OutlinedButton(onClick = {
                        saved = if (word.german in saved) saved - word.german else saved + word.german
                    }) {
                        Icon(Icons.Default.Bookmark, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (word.german in saved) "Saved" else "Save word")
                    }
                }
            }
        }
    }
}
