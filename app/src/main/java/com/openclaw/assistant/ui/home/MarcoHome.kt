package com.openclaw.assistant.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openclaw.assistant.R
import com.openclaw.assistant.backend.ThinkingLevel

/** Own build: the parts of the start page, drawn after the Marco design. */

enum class Link { CHECKING, OK, DOWN, NOT_SET }

private val Green = Color(0xFF3DD68C)
private val Ring = Color(0xFF221814)

@Composable
fun HomeHeader(link: Link, backendName: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Marco", fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Dot(if (link == Link.OK) Green else if (link == Link.CHECKING) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.error)
                Text(
                    text = when (link) {
                        Link.CHECKING -> stringResource(R.string.home_checking, backendName)
                        Link.OK -> stringResource(R.string.home_connected, backendName)
                        Link.DOWN -> stringResource(R.string.home_unreachable, backendName)
                        Link.NOT_SET -> stringResource(R.string.home_not_set)
                    },
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 7.dp),
                )
            }
        }
    }
}

@Composable
private fun Dot(color: Color) {
    Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
}

@Composable
fun TalkButton(onTalk: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(156.dp).background(Ring, CircleShape), contentAlignment = Alignment.Center) {
            Surface(
                onClick = onTalk,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(116.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Mic, contentDescription = stringResource(R.string.home_talk_to), modifier = Modifier.size(48.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(stringResource(R.string.home_tap_to_talk), fontSize = 21.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Questions that go to Marco with one tap: what stands on the button, and what is sent. */
@Composable
fun Suggestions(onAsk: (String) -> Unit) {
    val items = listOf(
        stringResource(R.string.home_suggest_agenda) to stringResource(R.string.home_ask_agenda),
        stringResource(R.string.home_suggest_lights) to stringResource(R.string.home_ask_lights),
        stringResource(R.string.home_suggest_tv) to stringResource(R.string.home_ask_tv),
        stringResource(R.string.home_suggest_server) to stringResource(R.string.home_ask_server),
    )
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.forEach { (label, question) ->
            Surface(
                onClick = { onAsk(question) },
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.heightIn(min = 40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(label, fontSize = 13.sp, maxLines = 1, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                }
            }
        }
    }
}

@Composable
fun TodayCard(preview: String?, onOpen: () -> Unit) {
    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.home_today_chat), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    preview ?: stringResource(R.string.home_today_empty),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
fun StateTile(title: String, state: String, on: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.heightIn(min = 56.dp),
    ) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold)
                Text(state, fontSize = 12.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box(modifier = Modifier.size(10.dp).background(if (on) Green else MaterialTheme.colorScheme.outline, CircleShape))
        }
    }
}

/** How long Marco thinks before answering; a tap steps to the next level. */
@Composable
fun ThinkingChip(selected: ThinkingLevel, onSelect: (ThinkingLevel) -> Unit) {
    val name = stringResource(
        when (selected) {
            ThinkingLevel.LOW -> R.string.home_thinking_low
            ThinkingLevel.MEDIUM -> R.string.home_thinking_medium
            ThinkingLevel.HIGH -> R.string.home_thinking_high
        },
    )
    TextButton(onClick = { onSelect(ThinkingLevel.entries[(selected.ordinal + 1) % ThinkingLevel.entries.size]) }) {
        Text(stringResource(R.string.home_thinking, name), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
