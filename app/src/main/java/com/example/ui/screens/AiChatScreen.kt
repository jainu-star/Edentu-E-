package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.South
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.models.ChatMessage
import com.example.domain.models.RagSource
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldStar
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.EdentuViewModel
import kotlinx.coroutines.launch

// Structured Content Models for Tables and Flowcharts
sealed class ChatContentSegment {
    data class TextSegment(val text: String) : ChatContentSegment()
    data class TableSegment(val headers: List<String>, val rows: List<List<String>>) : ChatContentSegment()
    data class FlowchartSegment(val title: String, val nodes: List<FlowchartNodeData>) : ChatContentSegment()
}

data class FlowchartNodeData(
    val stepNumber: Int,
    val title: String,
    val description: String,
    val nodeType: String // START, DECISION, ACTION, RESULT
)

@Composable
fun AiChatScreen(
    viewModel: EdentuViewModel,
    onNavigate: (String) -> Unit = {}
) {
    val messages by viewModel.chatMessages.collectAsState()
    val isLoading by viewModel.isChatLoading.collectAsState()
    var inputText by remember { mutableStateOf("") }
    var isVoiceRecording by remember { mutableStateOf(false) }
    var attachedImageName by remember { mutableStateOf<String?>(null) }
    var showInfoDialog by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Auto scroll to bottom when new messages arrive or loading state changes
    LaunchedEffect(messages.size, isLoading) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1 + if (isLoading) 1 else 0)
        }
    }

    val quickTopics = listOf(
        "📊 LA Drug Comparison Table",
        "🔀 Pulpitis Treatment Flowchart",
        "🦷 Ameloblastoma vs OKC Table",
        "💉 Inferior Alveolar Nerve Block",
        "🦷 Resin Composite Protocol"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Chat Top Header Bar
        Surface(
            color = DarkSurface,
            tonalElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(EmeraldPrimary, CyanAccent)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "AI Tutor Avatar",
                            tint = DarkSurface,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Edentu AI Dental Tutor",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldPrimary)
                            )
                        }
                        Text(
                            text = "RAG Grounded • Tables & Flowcharts Ready",
                            style = MaterialTheme.typography.labelSmall.copy(color = EmeraldPrimary)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showInfoDialog = !showInfoDialog },
                        modifier = Modifier.testTag("chat_info_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "RAG Info",
                            tint = TextSecondary
                        )
                    }
                }
            }
        }

        // Expanded RAG Info Card
        AnimatedVisibility(
            visible = showInfoDialog,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                color = DarkSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "RAG Engine",
                                tint = CyanAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Grounded AI Dental Intelligence",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                        }
                        IconButton(
                            onClick = { showInfoDialog = false },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Edentu AI queries standard dental textbooks (Malamed, Cohen, Neville, Carranza, Sturdevant) to synthesize responses, comparative data tables, and diagnostic flowcharts.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondary,
                            lineHeight = 18.sp
                        )
                    )
                }
            }
        }

        // Quick Topic Suggestions Chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickTopics) { topic ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(DarkSurfaceVariant)
                        .border(1.dp, DarkBorder, RoundedCornerShape(20.dp))
                        .clickable {
                            val cleanPrompt = when {
                                topic.contains("LA Drug") -> "Compare Local Anesthetic agents in a structured table and show IANB injection flowchart."
                                topic.contains("Pulpitis") -> "Explain Reversible vs Irreversible Pulpitis diagnosis with a comparison table and decision flowchart."
                                topic.contains("Ameloblastoma") -> "Compare Ameloblastoma, OKC, and Dentigerous cyst with a comparison table and diagnostic flowchart."
                                else -> topic.replace("📊 ", "").replace("🔀 ", "").replace("🦷 ", "").replace("💉 ", "")
                            }
                            inputText = cleanPrompt
                            viewModel.sendChatMessage(cleanPrompt)
                            inputText = ""
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = topic,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }

        // Conversation History Scrolling Area
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatMessageBubble(
                    message = msg,
                    onBookmark = {
                        viewModel.bookmarkCurrentChat(
                            title = msg.text.take(40),
                            snippet = msg.text.take(120),
                            content = msg.text,
                            category = "AI Chat",
                            source = msg.citations.firstOrNull()?.bookName ?: "Edentu Library"
                        )
                        Toast.makeText(context, "Saved to Bookmarks!", Toast.LENGTH_SHORT).show()
                    },
                    onCopy = {
                        val clipboardManager = (context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager)
                        val clip = android.content.ClipData.newPlainText("Edentu Chat Response", msg.text)
                        clipboardManager?.setPrimaryClip(clip)
                        Toast.makeText(context, "Copied response to clipboard", Toast.LENGTH_SHORT).show()
                    },
                    onAddNote = {
                        viewModel.addNote(
                            title = "AI Chat Note - ${msg.text.take(25)}",
                            content = msg.text,
                            category = "AI Synthesis",
                            tags = listOf("AI Chat", "Dental")
                        )
                        Toast.makeText(context, "Added to Study Notes!", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            if (isLoading) {
                item {
                    AiThinkingIndicator()
                }
            }
        }

        // Image Attachment Badge (if simulated radiograph attached)
        AnimatedVisibility(visible = attachedImageName != null) {
            Surface(
                color = DarkSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, EmeraldPrimary.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "Attached",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Attached: $attachedImageName",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextPrimary)
                        )
                    }
                    IconButton(
                        onClick = { attachedImageName = null },
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove Attachment",
                            tint = TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Voice Recording Indicator Bar (if mic active)
        AnimatedVisibility(visible = isVoiceRecording) {
            Surface(
                color = EmeraldPrimary.copy(alpha = 0.15f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, EmeraldPrimary, RoundedCornerShape(8.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(EmeraldPrimary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Listening to voice prompt...",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Text(
                        text = "Tap Mic to finish",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                    )
                }
            }
        }

        // Bottom Message Input Field Surface
        Surface(
            color = DarkSurface,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Attach Radiograph / Image Simulation Button
                IconButton(
                    onClick = {
                        attachedImageName = "Mandibular_OPG_Radiograph.png"
                        Toast.makeText(context, "Attached simulated OPG Radiograph", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .testTag("chat_attach_button")
                        .size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AttachFile,
                        contentDescription = "Attach File",
                        tint = if (attachedImageName != null) EmeraldPrimary else TextSecondary
                    )
                }

                // Voice Dictation Toggle Button
                IconButton(
                    onClick = {
                        isVoiceRecording = !isVoiceRecording
                        if (isVoiceRecording) {
                            inputText = "Compare Local Anesthetics and show the injection flowchart"
                        }
                    },
                    modifier = Modifier
                        .testTag("chat_mic_button")
                        .size(38.dp)
                ) {
                    Icon(
                        imageVector = if (isVoiceRecording) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Voice Dictation",
                        tint = if (isVoiceRecording) EmeraldPrimary else TextSecondary
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Input TextField
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field"),
                    placeholder = {
                        Text(
                            text = "Ask dental question or topic...",
                            color = TextMuted,
                            fontSize = 14.sp
                        )
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DarkSurfaceVariant,
                        unfocusedContainerColor = DarkSurfaceVariant,
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    maxLines = 4
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Send Message Button
                val isSendEnabled = inputText.isNotBlank() || attachedImageName != null
                IconButton(
                    onClick = {
                        if (isSendEnabled) {
                            val promptToSend = if (attachedImageName != null) {
                                "[Attached Image: $attachedImageName] $inputText".trim()
                            } else {
                                inputText
                            }
                            viewModel.sendChatMessage(promptToSend)
                            inputText = ""
                            attachedImageName = null
                            isVoiceRecording = false
                        }
                    },
                    enabled = isSendEnabled,
                    modifier = Modifier
                        .testTag("chat_send_button")
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (isSendEnabled) EmeraldPrimary else DarkSurfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = if (isSendEnabled) DarkSurface else TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AiThinkingIndicator() {
    val infiniteTransition = rememberInfiniteTransition()
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(EmeraldPrimary.copy(alpha = pulseAlpha)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Psychology,
                contentDescription = "Searching",
                tint = DarkSurface,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = "Searching dental textbooks & synthesizing structured data...",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Text(
                text = "Malamed • Cohen • Neville • Carranza RAG Pipeline",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextMuted,
                    fontSize = 11.sp
                )
            )
        }
    }
}

@Composable
fun ChatMessageBubble(
    message: ChatMessage,
    onBookmark: () -> Unit,
    onCopy: () -> Unit,
    onAddNote: () -> Unit
) {
    var isBookmarked by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
    ) {
        // Main Message Card
        Box(
            modifier = Modifier
                .widthIn(max = 340.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (message.isUser) 18.dp else 4.dp,
                        bottomEnd = if (message.isUser) 4.dp else 18.dp
                    )
                )
                .background(
                    if (message.isUser) {
                        Brush.linearGradient(
                            colors = listOf(EmeraldPrimary, EmeraldPrimary.copy(alpha = 0.85f))
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(DarkSurfaceVariant, DarkSurface)
                        )
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (message.isUser) EmeraldPrimary else DarkBorder,
                    shape = RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (message.isUser) 18.dp else 4.dp,
                        bottomEnd = if (message.isUser) 4.dp else 18.dp
                    )
                )
                .padding(14.dp)
        ) {
            Column {
                if (message.isUser) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = DarkSurface,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 22.sp
                        )
                    )
                } else {
                    // AI Response with Structured Data Parser
                    val segments = remember(message.text) { parseChatMessageContent(message.text) }

                    segments.forEach { segment ->
                        when (segment) {
                            is ChatContentSegment.TextSegment -> {
                                Text(
                                    text = segment.text,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = TextPrimary,
                                        lineHeight = 22.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            is ChatContentSegment.TableSegment -> {
                                StructuredTableView(
                                    headers = segment.headers,
                                    rows = segment.rows
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                            is ChatContentSegment.FlowchartSegment -> {
                                FlowchartView(
                                    title = segment.title,
                                    nodes = segment.nodes
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }

                    // RAG Textbook Source Citations Card
                    if (message.citations.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = DarkSurface,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CyanAccent.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Book,
                                            contentDescription = "RAG Source",
                                            tint = CyanAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Textbook Citation (${(message.confidenceLevel * 100).toInt()}% Match)",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = CyanAccent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                message.citations.forEach { cite ->
                                    Text(
                                        text = "• ${cite.bookName} (${cite.author}) - ${cite.chapterOrPage}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Actions Bar for AI Messages
        if (!message.isUser) {
            Row(
                modifier = Modifier
                    .padding(top = 4.dp, start = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.clickable {
                        onBookmark()
                        isBookmarked = true
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Check else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) EmeraldPrimary else TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isBookmarked) "Saved" else "Save",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isBookmarked) EmeraldPrimary else TextMuted,
                            fontSize = 11.sp
                        )
                    )
                }

                Row(
                    modifier = Modifier.clickable { onCopy() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Copy",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    )
                }

                Row(
                    modifier = Modifier.clickable { onAddNote() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Add to Note",
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Add Note",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }
    }
}

// Structured Table View Composable
@Composable
fun StructuredTableView(
    headers: List<String>,
    rows: List<List<String>>
) {
    Surface(
        color = DarkSurface,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Table Header Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.TableChart,
                    contentDescription = "Table",
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Structured Comparative Table",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // Horizontally Scrollable Table Content
            val horizontalScrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .horizontalScroll(horizontalScrollState)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, DarkBorder, RoundedCornerShape(8.dp))
            ) {
                // Header Row
                Row(
                    modifier = Modifier.background(DarkSurfaceVariant)
                ) {
                    headers.forEach { header ->
                        Box(
                            modifier = Modifier
                                .width(130.dp)
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = header,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                }

                HorizontalDivider(color = DarkBorder)

                // Data Rows
                rows.forEachIndexed { index, row ->
                    Row(
                        modifier = Modifier.background(
                            if (index % 2 == 0) DarkSurface else DarkSurfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        row.forEach { cell ->
                            Box(
                                modifier = Modifier
                                    .width(130.dp)
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = cell,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextPrimary,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    )
                                )
                            }
                        }
                    }
                    if (index < rows.size - 1) {
                        HorizontalDivider(color = DarkBorder.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

// Structured Flowchart / Decision Tree View Composable
@Composable
fun FlowchartView(
    title: String,
    nodes: List<FlowchartNodeData>
) {
    Surface(
        color = DarkSurface,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Flowchart Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AccountTree,
                    contentDescription = "Flowchart",
                    tint = CyanAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title.ifBlank { "Clinical Decision Flowchart" },
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = CyanAccent,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // Vertical Flow Nodes
            nodes.forEachIndexed { index, node ->
                FlowchartNodeCard(node = node)

                if (index < nodes.size - 1) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.South,
                            contentDescription = "Next Step",
                            tint = CyanAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FlowchartNodeCard(node: FlowchartNodeData) {
    val nodeColor = when (node.nodeType.uppercase()) {
        "START" -> CyanAccent
        "DECISION" -> GoldStar
        "ACTION" -> EmeraldPrimary
        "RESULT" -> Color(0xFFB388FF) // Purple accent
        else -> EmeraldPrimary
    }

    Surface(
        color = DarkSurfaceVariant,
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, nodeColor.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STEP ${node.stepNumber}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextMuted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(nodeColor.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = node.nodeType.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = nodeColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = node.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 13.sp
                )
            )

            if (node.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = node.description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                )
            }
        }
    }
}

// Parser for extracting Text, Markdown Tables, and Flowchart Blocks from AI response text
fun parseChatMessageContent(fullText: String): List<ChatContentSegment> {
    val segments = mutableListOf<ChatContentSegment>()
    val lines = fullText.lines()

    var i = 0
    val textBuffer = StringBuilder()

    while (i < lines.size) {
        val line = lines[i]

        // Check for Flowchart Block
        if (line.trim().startsWith("FLOWCHART:", ignoreCase = true) || line.trim().startsWith("STEP 1:", ignoreCase = true)) {
            if (textBuffer.isNotBlank()) {
                segments.add(ChatContentSegment.TextSegment(textBuffer.toString().trim()))
                textBuffer.clear()
            }

            var title = "Clinical Decision Flowchart"
            if (line.trim().startsWith("FLOWCHART:", ignoreCase = true)) {
                title = line.substringAfter("FLOWCHART:").trim()
                i++
            }

            val nodes = mutableListOf<FlowchartNodeData>()
            var stepNum = 1

            while (i < lines.size && lines[i].trim().startsWith("STEP", ignoreCase = true)) {
                val stepLine = lines[i].trim()
                val parts = stepLine.split("|")
                val stepTitle = parts.getOrNull(0)?.substringAfter(":")?.trim() ?: "Step $stepNum"
                val stepDesc = parts.getOrNull(1)?.trim() ?: ""
                val stepType = parts.getOrNull(2)?.trim() ?: when {
                    stepNum == 1 -> "START"
                    stepTitle.contains("Check", ignoreCase = true) || stepTitle.contains("Test", ignoreCase = true) || stepTitle.contains("?") -> "DECISION"
                    stepTitle.contains("Diagnosis", ignoreCase = true) || stepTitle.contains("Confirmed", ignoreCase = true) -> "RESULT"
                    else -> "ACTION"
                }

                nodes.add(FlowchartNodeData(stepNum, stepTitle, stepDesc, stepType))
                stepNum++
                i++
            }

            if (nodes.isNotEmpty()) {
                segments.add(ChatContentSegment.FlowchartSegment(title, nodes))
            }
            continue
        }

        // Check for Markdown Table Block
        if (line.trim().startsWith("|") && line.trim().endsWith("|")) {
            if (textBuffer.isNotBlank()) {
                segments.add(ChatContentSegment.TextSegment(textBuffer.toString().trim()))
                textBuffer.clear()
            }

            val tableLines = mutableListOf<String>()
            while (i < lines.size && lines[i].trim().startsWith("|") && lines[i].trim().endsWith("|")) {
                tableLines.add(lines[i].trim())
                i++
            }

            if (tableLines.size >= 2) {
                val headers = tableLines[0]
                    .split("|")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }

                val rows = mutableListOf<List<String>>()
                for (rowIdx in 1 until tableLines.size) {
                    val rowLine = tableLines[rowIdx]
                    if (rowLine.contains("---")) continue // Skip separator line |---|---|
                    val cells = rowLine
                        .split("|")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                    if (cells.isNotEmpty()) {
                        rows.add(cells)
                    }
                }

                if (headers.isNotEmpty() && rows.isNotEmpty()) {
                    segments.add(ChatContentSegment.TableSegment(headers, rows))
                }
            }
            continue
        }

        textBuffer.append(line).append("\n")
        i++
    }

    if (textBuffer.isNotBlank()) {
        segments.add(ChatContentSegment.TextSegment(textBuffer.toString().trim()))
    }

    return if (segments.isEmpty()) listOf(ChatContentSegment.TextSegment(fullText)) else segments
}
