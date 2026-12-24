package com.velveyai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF050407)
private val Surface = Color(0xFF121018)
private val Violet = Color(0xFFB58CFF)
private val Muted = Color(0xFFAAA4B7)

data class Character(val name: String, val subtitle: String, val emoji: String, val accent: Color)

private val characters = listOf(
    Character("Aster", "The quiet artist who notices everything", "🌙", Color(0xFF8067B5)),
    Character("Mika", "Your chaotic, sunshine best friend", "✨", Color(0xFFB76B9A)),
    Character("Noah", "A thoughtful stranger at the late café", "☕", Color(0xFF8B735E)),
    Character("Riven", "A mysterious traveler with a story", "🗝️", Color(0xFF687EAA))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VelveyTheme { VelveyApp() } }
    }
}

@Composable
private fun VelveyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Ink, surface = Surface, primary = Violet,
            onBackground = Color.White, onSurface = Color.White,
            secondary = Color(0xFFD5C0FF)
        ),
        content = content
    )
}

@Composable
private fun VelveyApp() {
    var tab by remember { mutableStateOf("Home") }
    var selected by remember { mutableStateOf<Character?>(null) }
    var query by remember { mutableStateOf("") }
    val chats = remember { mutableStateMapOf<String, MutableList<String>>() }

    if (selected != null) {
        ChatScreen(
            character = selected!!,
            messages = chats.getOrPut(selected!!.name) { mutableStateListOf("Hey! I'm ${selected!!.name}. What would you like to talk about?") },
            onBack = { selected = null }
        )
    } else {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Surface, contentColor = Muted) {
                    listOf("Home", "Discover", "Chats", "Profile").forEach { item ->
                        val icon = when (item) {
                            "Home" -> Icons.Default.Home
                            "Discover" -> Icons.Default.Explore
                            "Chats" -> Icons.Default.Forum
                            else -> Icons.Default.Person
                        }
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = { Icon(icon, contentDescription = item) },
                            label = { Text(item) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Violet, selectedTextColor = Violet,
                                indicatorColor = Violet.copy(alpha = 0.14f),
                                unselectedIconColor = Muted, unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
                when (tab) {
                    "Home" -> {
                        Spacer(Modifier.height(24.dp))
                        Text("VELVEYAI", color = Violet, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                        Text("A little world\\njust for you.", color = Color.White, fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(22.dp))
                        SearchField(query, { query = it })
                        Spacer(Modifier.height(24.dp))
                        SectionTitle("Featured characters", "Meet someone new")
                        CharacterList(characters.filter { it.name.contains(query, true) || it.subtitle.contains(query, true) }) { selected = it }
                    }
                    "Discover" -> {
                        Spacer(Modifier.height(28.dp))
                        Text("Discover", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                        Text("Find a new conversation.", color = Muted)
                        Spacer(Modifier.height(18.dp))
                        SearchField(query, { query = it })
                        CharacterList(characters.filter { it.name.contains(query, true) || it.subtitle.contains(query, true) }) { selected = it }
                    }
                    "Chats" -> {
                        Spacer(Modifier.height(28.dp))
                        Text("Your chats", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        val active = characters.filter { chats.containsKey(it.name) }
                        if (active.isEmpty()) Text("Your conversations will appear here.", color = Muted)
                        else CharacterList(active) { selected = it }
                    }
                    else -> {
                        Spacer(Modifier.height(28.dp))
                        Text("Your profile", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(24.dp))
                        Box(Modifier.size(76.dp).background(Violet.copy(alpha = .18f), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Person, null, tint = Violet, modifier = Modifier.size(38.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Welcome to VelveyAI", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                        Text("Your space for stories and conversations.", color = Muted)
                        Spacer(Modifier.height(24.dp))
                        Text("Settings and account sync are coming later.", color = Muted)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Search characters...", color = Muted) },
        leadingIcon = { Icon(Icons.Default.Search, null, tint = Muted) },
        singleLine = true, shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Violet, unfocusedBorderColor = Surface,
            focusedContainerColor = Surface, unfocusedContainerColor = Surface,
            focusedTextColor = Color.White, unfocusedTextColor = Color.White
        )
    )
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Text(subtitle, color = Muted, fontSize = 13.sp)
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun CharacterList(list: List<Character>, onClick: (Character) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
        items(list) { character ->
            Row(
                Modifier.fillMaxWidth().background(Surface, RoundedCornerShape(20.dp))
                    .clickable { onClick(character) }.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(54.dp).background(character.accent.copy(alpha = .25f), CircleShape), contentAlignment = Alignment.Center) {
                    Text(character.emoji, fontSize = 25.sp)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(character.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                    Text(character.subtitle, color = Muted, fontSize = 12.sp)
                }
                Icon(Icons.Default.ChevronRight, null, tint = Muted)
            }
        }
    }
}

@Composable
private fun ChatScreen(character: Character, messages: List<String>, onBack: () -> Unit) {
    var draft by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Ink).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White) }
            Text(character.emoji, fontSize = 24.sp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(character.name, color = Color.White, fontWeight = FontWeight.Bold)
                Text("Local prototype chat", color = Muted, fontSize = 11.sp)
            }
        }
        HorizontalDivider(color = Surface)
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(messages) { message ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(message, color = Color.White, modifier = Modifier.widthIn(max = 290.dp).background(Surface, RoundedCornerShape(18.dp)).padding(14.dp))
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft, onValueChange = { draft = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("Message...", color = Muted) }, shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Violet, unfocusedBorderColor = Surface,
                    focusedContainerColor = Surface, unfocusedContainerColor = Surface,
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White
                )
            )
            IconButton(onClick = { if (draft.isNotBlank()) { (messages as? MutableList<String>)?.add(draft.trim()); draft = "" } }) {
                Icon(Icons.Default.Send, "Send", tint = Violet)
            }
        }
    }
}
