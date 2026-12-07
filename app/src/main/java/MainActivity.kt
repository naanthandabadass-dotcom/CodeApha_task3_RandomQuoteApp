package com.example.randomquotegenerator
import androidx.compose.foundation.layout.Box
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Quote(
    val id: String,
    val text: String,
    val author: String,
    val category: String
)

private val quoteLibrary = listOf(
    Quote("q1", "Believe you can and you're halfway there.", "Theodore Roosevelt", "Motivation"),
    Quote("q2", "The future depends on what you do today.", "Mahatma Gandhi", "Success"),
    Quote("q3", "Dream big and dare to fail.", "Norman Vaughan", "Dreams"),
    Quote("q4", "It always seems impossible until it's done.", "Nelson Mandela", "Motivation"),
    Quote("q5", "Success is not final, failure is not fatal: it is the courage to continue that counts.", "Winston Churchill", "Success"),
    Quote("q6", "Do what you can, with what you have, where you are.", "Theodore Roosevelt", "Life"),
    Quote("q7", "Stay hungry, stay foolish.", "Steve Jobs", "Dreams"),
    Quote("q8", "The secret of getting ahead is getting started.", "Mark Twain", "Motivation"),
    Quote("q9", "Great things take time. Keep showing up.", "Unknown", "Life"),
    Quote("q10", "Your limitation is only your imagination.", "Unknown", "Motivation"),
    Quote("q11", "It is never too late to be what you might have been.", "George Eliot", "Dreams"),
    Quote("q12", "Well done is better than well said.", "Benjamin Franklin", "Success"),
    Quote("q13", "Happiness depends upon ourselves.", "Aristotle", "Happiness"),
    Quote("q14", "Wherever you go, go with all your heart.", "Confucius", "Life"),
    Quote("q15", "The best way out is always through.", "Robert Frost", "Motivation"),
    Quote("q16", "Act as if what you do makes a difference. It does.", "William James", "Life"),
    Quote("q17", "Nothing will work unless you do.", "Maya Angelou", "Success"),
    Quote("q18", "Choose to be optimistic. It feels better.", "Dalai Lama", "Happiness"),
    Quote("q19", "You are never too old to set another goal or to dream a new dream.", "C. S. Lewis", "Dreams"),
    Quote("q20", "A little progress each day adds up to big results.", "Unknown", "Motivation")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { QuoteGeneratorApp() }
    }
}

@Composable
private fun QuoteGeneratorApp() {
    val context = LocalContext.current
    val preferences = remember {
        context.getSharedPreferences("quote_generator_preferences", Context.MODE_PRIVATE)
    }

    var isDark by remember { mutableStateOf(preferences.getBoolean("dark_mode", false)) }
    var showFavorites by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("All") }
    var currentQuote by remember { mutableStateOf(quoteLibrary.random()) }

    val favoriteIds = remember {
        mutableStateListOf<String>().apply {
            addAll(preferences.getStringSet("favorite_ids", emptySet()) ?: emptySet())
        }
    }

    val categories = listOf("All", "Motivation", "Success", "Life", "Dreams", "Happiness")
    val filteredQuotes = quoteLibrary.filter {
        (selectedCategory == "All" || it.category == selectedCategory) &&
            (!showFavorites || favoriteIds.contains(it.id))
    }
    val isFavorite = favoriteIds.contains(currentQuote.id)

    val colors = if (isDark) {
        darkColorScheme(
            primary = Color(0xFFB8C7FF),
            secondary = Color(0xFFE5BFA0),
            background = Color(0xFF111318),
            surface = Color(0xFF1C2028)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF435A78),
            secondary = Color(0xFF9A684A),
            background = Color(0xFFF5F2EC),
            surface = Color.White
        )
    }

    fun saveFavorites() {
        preferences.edit().putStringSet("favorite_ids", favoriteIds.toSet()).apply()
    }

    fun chooseAnotherQuote() {
        val pool = quoteLibrary.filter {
            (selectedCategory == "All" || it.category == selectedCategory) &&
                (!showFavorites || favoriteIds.contains(it.id)) &&
                it.id != currentQuote.id
        }
        if (pool.isNotEmpty()) currentQuote = pool.random()
        else if (filteredQuotes.isNotEmpty()) currentQuote = filteredQuotes.random()
        else Toast.makeText(context, "No saved quotes in this category yet.", Toast.LENGTH_SHORT).show()
    }

    MaterialTheme(colorScheme = colors) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "A MOMENT FOR YOU",
                            color = MaterialTheme.colorScheme.secondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "Daily Quotes",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(onClick = {
                        isDark = !isDark
                        preferences.edit().putBoolean("dark_mode", isDark).apply()
                    }) {
                        Text(if (isDark) "☀ Light" else "☾ Dark")
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "A little inspiration for wherever life takes you.",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(22.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    TextButton(
                        onClick = { showFavorites = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "✦ Discover",
                            fontWeight = if (!showFavorites) FontWeight.Bold else FontWeight.Normal,
                            color = if (!showFavorites) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    TextButton(
                        onClick = { showFavorites = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "♥ Favorites (${favoriteIds.size})",
                            fontWeight = if (showFavorites) FontWeight.Bold else FontWeight.Normal,
                            color = if (showFavorites) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Text(
                    text = "EXPLORE BY MOOD",
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Spacer(Modifier.height(9.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = category
                                val available = quoteLibrary.filter {
                                    (category == "All" || it.category == category) &&
                                        (!showFavorites || favoriteIds.contains(it.id))
                                }
                                if (available.isNotEmpty()) currentQuote = available.random()
                            },
                            label = { Text(category) }
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "“",
                            fontSize = 64.sp,
                            lineHeight = 60.sp,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currentQuote.text,
                            modifier = Modifier.fillMaxWidth(),
                            fontSize = 23.sp,
                            lineHeight = 34.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(22.dp))
                        Box(
                            modifier = Modifier
                                .size(width = 42.dp, height = 3.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = currentQuote.author,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(7.dp))
                        Text(
                            text = currentQuote.category.uppercase(),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            fontSize = 10.sp,
                            letterSpacing = 1.7.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (isFavorite) favoriteIds.remove(currentQuote.id)
                            else favoriteIds.add(currentQuote.id)
                            saveFavorites()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(if (isFavorite) "♥ Saved" else "♡ Save")
                    }
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(
                                ClipData.newPlainText("Quote", "“${currentQuote.text}” — ${currentQuote.author}")
                            )
                            Toast.makeText(context, "Quote copied", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("▢ Copy")
                    }
                    OutlinedButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "“${currentQuote.text}” — ${currentQuote.author}")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share quote"))
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("↗ Share")
                    }
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { chooseAnotherQuote() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Find another quote  →", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                if (showFavorites) {
                    Spacer(Modifier.height(24.dp))
                    Text(
                        text = "YOUR SAVED QUOTES",
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    if (filteredQuotes.isEmpty()) {
                        Text(
                            text = "No favorites here yet. Save a quote you love and it will appear here.",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)
                        )
                    } else {
                        filteredQuotes.forEach { quote ->
                            TextButton(
                                onClick = { currentQuote = quote },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "“${quote.text}”",
                                        color = MaterialTheme.colorScheme.onBackground,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = "— ${quote.author}",
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontSize = 12.sp,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
                Text(
                    text = "Take what inspires you. Leave what doesn't.",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}
