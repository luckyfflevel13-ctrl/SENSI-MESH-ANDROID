package com.sensimesh.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*

private val Night = Color(0xFF070B12)
private val Night2 = Color(0xFF0D1520)
private val Glass = Color(0xFF172432).copy(alpha = .70f)
private val GlassBright = Color(0xFF243747).copy(alpha = .48f)
private val Mint = Color(0xFF67F5B4)
private val Aqua = Color(0xFF68D9E8)
private val Soft = Color(0xFFEAF4F4)
private val Dim = Color(0xFF91A5B1)
private val Stroke = Color.White.copy(alpha = .11f)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.rgb(7, 11, 18)
        window.decorView.systemUiVisibility = 0
        setContent { SensiGlassApp() }
    }
}

data class Peer(val name: String, val initials: String, val preview: String, val time: String, val unread: Int = 0, val online: Boolean = false)

@Composable
fun SensiGlassApp() {
    var tab by remember { mutableStateOf("Chats") }
    var query by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("Lucky") }
    var editName by remember { mutableStateOf(false) }
    var activeChat by remember { mutableStateOf<Peer?>(null) }
    val peers = remember { listOf(
        Peer("SENSI MESH Community", "SM", "Welcome to the mesh. Stay connected.", "Now", 3, true),
        Peer("Aarav Mehta", "AM", "Are you nearby?", "10:42", 1, true),
        Peer("Mira Shah", "MS", "Voice note · 0:12", "09:18", 0, true),
        Peer("Kabir Joshi", "KJ", "See you soon 👋", "Yesterday"),
        Peer("Family Circle", "FC", "Reached safely.", "Yesterday", 0, true)
    ) }
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Night, Color(0xFF0B1C25), Night2)))) {
        // Subtle ambient glass lighting
        Box(Modifier.align(Alignment.TopEnd).offset(x = 95.dp, y = (-80).dp).size(250.dp).background(Brush.radialGradient(listOf(Mint.copy(alpha=.16f), Color.Transparent)), CircleShape))
        Box(Modifier.align(Alignment.BottomStart).offset(x = (-110).dp, y = 80.dp).size(280.dp).background(Brush.radialGradient(listOf(Aqua.copy(alpha=.13f), Color.Transparent)), CircleShape))
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            if (activeChat == null) {
                when (tab) {
                    "Chats" -> ChatsPage(displayName, peers, query, { query = it }, { activeChat = it })
                    "Nearby" -> NearbyPage()
                    else -> SettingsPage(displayName, { editName = true })
                }
                GlassNavigation(tab) { tab = it }
            } else {
                ConversationPage(activeChat!!, onBack = { activeChat = null })
            }
        }
    }
    if (editName) {
        var draft by remember { mutableStateOf(displayName) }
        AlertDialog(onDismissRequest = { editName = false }, title = { Text("Your display name") },
            text = { OutlinedTextField(value = draft, onValueChange = { draft = it }, singleLine = true, label = { Text("Name") }) },
            confirmButton = { TextButton(onClick = { if (draft.isNotBlank()) displayName = draft.trim(); editName = false }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { editName = false }) { Text("Cancel") } },
            containerColor = Color(0xFF152432), titleContentColor = Soft, textContentColor = Dim)
    }
}

@Composable
fun ChatsPage(name: String, peers: List<Peer>, query: String, onQuery: (String)->Unit, onOpen: (Peer)->Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal=22.dp, vertical=18.dp), verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(Mint.copy(alpha=.32f), Aqua.copy(alpha=.12f)))).border(1.dp, Mint.copy(alpha=.3f), RoundedCornerShape(16.dp)), contentAlignment=Alignment.Center) {
                Icon(Icons.Default.Hub, null, tint=Mint, modifier=Modifier.size(25.dp))
            }
            Spacer(Modifier.width(13.dp))
            Column {
                Text("SENSI", color=Soft, fontSize=22.sp, fontWeight=FontWeight.ExtraBold, letterSpacing=3.sp)
                Text("M E S H", color=Mint, fontSize=9.sp, fontWeight=FontWeight.Bold, letterSpacing=4.sp)
            }
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment=Alignment.End) {
                Text(name, color=Soft, fontSize=12.sp, fontWeight=FontWeight.SemiBold)
                Text("PERSONAL SPACE", color=Dim, fontSize=8.sp, letterSpacing=1.5.sp)
            }
            Spacer(Modifier.width(10.dp))
            Avatar(name.take(1).uppercase(), 38)
        }
        Column(Modifier.padding(horizontal=18.dp)) {
            Text("Your circle,", color=Dim, fontSize=14.sp)
            Text("without boundaries.", color=Soft, fontSize=27.sp, fontWeight=FontWeight.Bold, letterSpacing=(-.7).sp)
            Spacer(Modifier.height(17.dp))
            GlassPanel(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(horizontal=14.dp, vertical=12.dp), verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, null, tint=Mint)
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(value=query, onValueChange=onQuery, modifier=Modifier.weight(1f), singleLine=true,
                        textStyle=androidx.compose.ui.text.TextStyle(color=Soft, fontSize=14.sp), decorationBox={ inner ->
                            if (query.isEmpty()) Text("Search conversations", color=Dim, fontSize=14.sp)
                            inner()
                        })
                    Icon(Icons.Default.Tune, null, tint=Dim, modifier=Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.height(17.dp))
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text("MESSAGES", color=Dim, fontSize=10.sp, fontWeight=FontWeight.Bold, letterSpacing=2.sp)
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(7.dp).background(Mint, CircleShape))
                Spacer(Modifier.width(7.dp))
                Text("ONLINE MODE", color=Mint, fontSize=9.sp, fontWeight=FontWeight.Bold, letterSpacing=1.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(Modifier.weight(1f), contentPadding=PaddingValues(horizontal=16.dp, vertical=4.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
            items(peers.filter { it.name.contains(query, true) || it.preview.contains(query, true) }) { peer ->
                GlassPanel(Modifier.fillMaxWidth().clickable { onOpen(peer) }) {
                    Row(Modifier.padding(14.dp), verticalAlignment=Alignment.CenterVertically) {
                        Box {
                            Avatar(peer.initials, 50)
                            if (peer.online) Box(Modifier.align(Alignment.BottomEnd).size(12.dp).border(2.dp, Color(0xFF172432), CircleShape).background(Mint, CircleShape))
                        }
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Text(peer.name, color=Soft, fontWeight=FontWeight.SemiBold, fontSize=14.sp, maxLines=1, overflow=TextOverflow.Ellipsis)
                            Spacer(Modifier.height(5.dp))
                            Text(peer.preview, color=Dim, fontSize=12.sp, maxLines=1, overflow=TextOverflow.Ellipsis)
                        }
                        Column(horizontalAlignment=Alignment.End) {
                            Text(peer.time, color=Dim, fontSize=10.sp)
                            if (peer.unread > 0) {
                                Spacer(Modifier.height(8.dp))
                                Box(Modifier.size(20.dp).background(Brush.linearGradient(listOf(Mint, Aqua)), CircleShape), contentAlignment=Alignment.Center) { Text(peer.unread.toString(), color=Night, fontSize=10.sp, fontWeight=FontWeight.Bold) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NearbyPage() {
    Column(Modifier.fillMaxSize().padding(horizontal=22.dp, vertical=26.dp), horizontalAlignment=Alignment.Start) {
        Text("OFFLINE NETWORK", color=Mint, fontSize=10.sp, fontWeight=FontWeight.Bold, letterSpacing=2.sp)
        Text("Find your nearby\nmesh.", color=Soft, fontSize=30.sp, fontWeight=FontWeight.Bold, lineHeight=36.sp)
        Spacer(Modifier.height(12.dp))
        Text("Discover nearby Android devices and build a local connection without mobile data or Wi-Fi internet.", color=Dim, fontSize=13.sp, lineHeight=20.sp)
        Spacer(Modifier.height(28.dp))
        GlassPanel(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment=Alignment.CenterHorizontally) {
                Box(Modifier.size(150.dp).border(1.dp, Mint.copy(alpha=.24f), CircleShape).padding(13.dp).border(1.dp, Aqua.copy(alpha=.24f), CircleShape), contentAlignment=Alignment.Center) {
                    Icon(Icons.Default.Radar, null, tint=Mint, modifier=Modifier.size(58.dp))
                }
                Spacer(Modifier.height(20.dp))
                Text("Bluetooth discovery", color=Soft, fontSize=17.sp, fontWeight=FontWeight.SemiBold)
                Text("Transport is not connected in this preview build.", color=Dim, fontSize=11.sp)
                Spacer(Modifier.height(18.dp))
                Surface(shape=RoundedCornerShape(50), color=Mint.copy(alpha=.12f), border=BorderStroke(1.dp, Mint.copy(alpha=.25f))) {
                    Text("OFFLINE ENGINE · IN DEVELOPMENT", color=Mint, fontSize=9.sp, fontWeight=FontWeight.Bold, letterSpacing=1.sp, modifier=Modifier.padding(horizontal=13.dp, vertical=9.dp))
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        GlassPanel(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(15.dp), verticalAlignment=Alignment.CenterVertically) {
                Icon(Icons.Default.Info, null, tint=Aqua)
                Spacer(Modifier.width(10.dp))
                Text("This screen is a UI preview. It does not yet scan, pair, or send messages over Bluetooth.", color=Dim, fontSize=11.sp, lineHeight=16.sp)
            }
        }
    }
}

@Composable
fun SettingsPage(name: String, onEdit: ()->Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp)) {
        Text("PREFERENCES", color=Mint, fontSize=10.sp, fontWeight=FontWeight.Bold, letterSpacing=2.sp)
        Text("Make it yours.", color=Soft, fontSize=29.sp, fontWeight=FontWeight.Bold)
        Spacer(Modifier.height(22.dp))
        GlassPanel(Modifier.fillMaxWidth().clickable { onEdit() }) {
            Row(Modifier.padding(17.dp), verticalAlignment=Alignment.CenterVertically) {
                Avatar(name.take(1).uppercase(), 48)
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) { Text(name, color=Soft, fontWeight=FontWeight.SemiBold); Text("Your display name", color=Dim, fontSize=11.sp) }
                Icon(Icons.Default.Edit, null, tint=Mint)
            }
        }
        Spacer(Modifier.height(12.dp))
        GlassPanel(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(17.dp), verticalAlignment=Alignment.CenterVertically) {
                Icon(Icons.Default.Security, null, tint=Mint)
                Spacer(Modifier.width(12.dp))
                Column { Text("Privacy first", color=Soft, fontWeight=FontWeight.SemiBold); Text("Local-first design direction", color=Dim, fontSize=11.sp) }
            }
        }
        Spacer(Modifier.height(12.dp))
        GlassPanel(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(17.dp), verticalAlignment=Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, null, tint=Aqua)
                Spacer(Modifier.width(12.dp))
                Column { Text("SENSI MESH", color=Soft, fontWeight=FontWeight.SemiBold); Text("Glass edition · UI preview 0.2.0", color=Dim, fontSize=11.sp) }
            }
        }
    }
}

@Composable
fun ConversationPage(peer: Peer, onBack: ()->Unit) {
    var draft by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(listOf<String>()) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment=Alignment.CenterVertically) {
            IconButton(onClick=onBack) { Icon(Icons.Default.ArrowBack, null, tint=Mint) }
            Avatar(peer.initials, 40)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) { Text(peer.name, color=Soft, fontWeight=FontWeight.SemiBold); Text("Conversation preview", color=Dim, fontSize=10.sp) }
            Icon(Icons.Default.MoreVert, null, tint=Dim)
        }
        HorizontalDivider(color=Stroke)
        Column(Modifier.weight(1f).fillMaxWidth().padding(18.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Text("Messages are stored locally in this UI preview only.", color=Dim, fontSize=11.sp)
            sent.forEach { msg ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.End) {
                    Surface(color=Mint.copy(alpha=.16f), shape=RoundedCornerShape(18.dp,18.dp,5.dp,18.dp), border=BorderStroke(1.dp, Mint.copy(alpha=.25f))) {
                        Text(msg, color=Soft, modifier=Modifier.padding(13.dp))
                    }
                }
            }
        }
        GlassPanel(Modifier.fillMaxWidth().padding(12.dp)) {
            Row(Modifier.padding(horizontal=12.dp, vertical=7.dp), verticalAlignment=Alignment.CenterVertically) {
                BasicTextField(value=draft, onValueChange={ draft=it }, modifier=Modifier.weight(1f), textStyle=androidx.compose.ui.text.TextStyle(color=Soft, fontSize=14.sp), decorationBox={ inner -> if (draft.isEmpty()) Text("Write a message…", color=Dim, fontSize=14.sp); inner() })
                IconButton(onClick={ if (draft.isNotBlank()) { sent = sent + draft.trim(); draft = "" } }) { Icon(Icons.Default.Send, null, tint=Mint) }
            }
        }
    }
}

@Composable
fun GlassNavigation(selected: String, onSelect: (String)->Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal=18.dp, vertical=9.dp).clip(RoundedCornerShape(25.dp)).background(Glass).border(1.dp, Stroke, RoundedCornerShape(25.dp)).padding(7.dp), horizontalArrangement=Arrangement.SpaceEvenly) {
        listOf(Triple("Chats", Icons.Default.ChatBubble, "Chats"), Triple("Nearby", Icons.Default.Radar, "Nearby"), Triple("Settings", Icons.Default.Settings, "Settings")).forEach { (label, icon, value) ->
            val active = selected == value
            Column(Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(if (active) Mint.copy(alpha=.13f) else Color.Transparent).clickable { onSelect(value) }.padding(vertical=8.dp), horizontalAlignment=Alignment.CenterHorizontally) {
                Icon(icon, null, tint=if (active) Mint else Dim, modifier=Modifier.size(19.dp))
                Spacer(Modifier.height(3.dp))
                Text(label, color=if (active) Mint else Dim, fontSize=10.sp, fontWeight=if (active) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

@Composable
fun GlassPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.()->Unit) {
    Column(modifier.clip(RoundedCornerShape(23.dp)).background(Brush.linearGradient(listOf(GlassBright, Glass))).border(1.dp, Stroke, RoundedCornerShape(23.dp)), content=content)
}

@Composable
fun Avatar(initial: String, size: Int) {
    Box(Modifier.size(size.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF1D5B55), Color(0xFF1A3447)))).border(1.dp, Mint.copy(alpha=.25f), CircleShape), contentAlignment=Alignment.Center) {
        Text(initial, color=Mint, fontWeight=FontWeight.Bold, fontSize=(size/2.8f).sp)
    }
}
