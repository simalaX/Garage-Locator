package com.garagelocator.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.garagelocator.ChatMessage
import com.garagelocator.Garage
import com.garagelocator.MockData
import com.garagelocator.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    garage: Garage,
    onBack: () -> Unit
) {
    var input    by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<ChatMessage>().also { it.addAll(MockData.chatMessages) } }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier         = Modifier.size(38.dp).clip(CircleShape)
                                .background(NavyLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(garage.name.first().toString(), color = Color.White,
                                fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(garage.name, style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold)
                                if (garage.isVerified) Icon(Icons.Filled.Verified, null,
                                    tint = AccentOrange, modifier = Modifier.size(12.dp))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape)
                                    .background(SuccessGreen))
                                Text("Online", style = MaterialTheme.typography.labelSmall,
                                    color = SuccessGreen)
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBackIosNew, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {}) { Icon(Icons.Filled.Phone, null) }
                    IconButton(onClick = {}) { Icon(Icons.Filled.MoreVert, null) }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            // Secure chat banner
            Surface(color = SuccessGreen.copy(alpha = 0.1f)) {
                Row(
                    modifier              = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Filled.Lock, null, tint = SuccessGreen, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("End-to-end encrypted", style = MaterialTheme.typography.labelSmall,
                        color = SuccessGreen)
                }
            }

            // Messages
            LazyColumn(
                state               = listState,
                modifier            = Modifier.weight(1f),
                contentPadding      = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Surface(shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant) {
                            Text("Today", modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                items(messages, key = { it.id }) { msg ->
                    ChatBubble(msg)
                }
            }

            // Quick reply chips
            LazyRow(
                contentPadding        = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val quickReplies = listOf("I'm on my way", "What's the cost?", "Can you check AC?", "Thank you!")
                items(quickReplies) { reply ->
                    Surface(
                        shape    = RoundedCornerShape(20.dp),
                        color    = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable {
                            messages.add(
                                ChatMessage(
                                    id = messages.size.toString(),
                                    text = reply, isMine = false,
                                    time = "Now"
                                )
                            )
                        }
                    ) {
                        Text(reply, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            // Input bar
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 4.dp) {
                Row(
                    modifier          = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = {}) {
                        Icon(Icons.Filled.AttachFile, null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedTextField(
                        value         = input,
                        onValueChange = { input = it },
                        placeholder   = { Text("Message...") },
                        singleLine    = false,
                        maxLines      = 4,
                        modifier      = Modifier.weight(1f),
                        shape         = RoundedCornerShape(24.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        colors        = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = AccentOrange,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Box(
                        modifier         = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (input.isNotBlank()) AccentOrange else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable(enabled = input.isNotBlank()) {
                                messages.add(
                                    ChatMessage(
                                        id = messages.size.toString(),
                                        text = input, isMine = false, time = "Now"
                                    )
                                )
                                input = ""
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Send, "Send",
                            tint = if (input.isNotBlank()) Color.White
                                   else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isMine) Arrangement.End else Arrangement.Start
    ) {
        if (!message.isMine) {
            Box(
                modifier         = Modifier.size(30.dp).clip(CircleShape).background(NavyLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Build, null, tint = Color.White, modifier = Modifier.size(14.dp))
            }
            Spacer(Modifier.width(6.dp))
        }
        Column(
            horizontalAlignment = if (message.isMine) Alignment.End else Alignment.Start,
            modifier            = Modifier.widthIn(max = 280.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart    = 16.dp,
                    topEnd      = 16.dp,
                    bottomStart = if (message.isMine) 16.dp else 4.dp,
                    bottomEnd   = if (message.isMine) 4.dp else 16.dp
                ),
                color = if (message.isMine) AccentOrange else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    message.text,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    style    = MaterialTheme.typography.bodyMedium,
                    color    = if (message.isMine) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(message.time, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (message.isMine) Icon(Icons.Filled.DoneAll, null,
                    tint = SuccessGreen, modifier = Modifier.size(12.dp))
            }
        }
    }
}
