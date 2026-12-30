package com.openclaw.assistant.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openclaw.assistant.R
import com.openclaw.assistant.backend.MarcoModel
import com.openclaw.assistant.backend.ThinkingLevel
import java.util.Locale

/** Own build: the parts of the start page. Everything is on one screen, so the parts stay small. */

enum class Link { CHECKING, OK, DOWN, NOT_SET }

private val Green = Color(0xFF3DD68C)
private val Ring = Color(0xFF221814)

@Composable
fun HomeHeader(link: Link, backendName: String, onHelp: () -> Unit, onSettings: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Marco", fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Dot(if (link == Link.OK) Green else if (link == Link.CHECKING) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.error)
                Text(
                    text = when (link) {
                        Link.CHECKING -> stringResource(R.string.home_checking, backendName)
                        Link.OK -> stringResource(R.string.home_connected, backendName)
                        Link.DOWN -> stringResource(R.string.home_unreachable, backendName)
                        Link.NOT_SET -> stringResource(R.string.home_not_set)
                    },
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 7.dp),
                )
            }
        }
        IconButton(onClick = onHelp) {
            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = stringResource(R.string.how_to_use))
        }
        IconButton(onClick = onSettings) {
            Icon(Icons.Default.Tune, contentDescription = stringResource(R.string.settings_title))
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
        Box(modifier = Modifier.size(128.dp).background(Ring, CircleShape), contentAlignment = Alignment.Center) {
            Surface(
                onClick = onTalk,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(96.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Mic, contentDescription = stringResource(R.string.home_talk_to), modifier = Modifier.size(40.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(stringResource(R.string.home_tap_to_talk), fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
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
    Column {
        items.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                pair.forEach { (label, question) ->
                    Surface(
                        onClick = { onAsk(question) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f).heightIn(min = 40.dp),
                    ) {
                        Box(contentAlignment = Alignment.CenterStart) {
                            Text(label, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TodayCard(preview: String?, onOpen: () -> Unit) {
    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.home_today_chat), fontSize = 11.sp, lineHeight = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    preview ?: stringResource(R.string.home_today_empty),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

/** A small button with a name and what it is set to. A dot shows whether it is on. */
@Composable
fun StateTile(title: String, state: String, modifier: Modifier = Modifier, on: Boolean? = null, menu: Boolean = false, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.heightIn(min = 46.dp),
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 11.sp, lineHeight = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(state, fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (on != null) Box(modifier = Modifier.size(9.dp).background(if (on) Green else MaterialTheme.colorScheme.outline, CircleShape))
            if (menu) Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
    }
}

/** The model that answers, for the chat and the side button, with a rough price per question. */
@Composable
fun ModelTile(selected: MarcoModel, modifier: Modifier = Modifier, onSelect: (MarcoModel) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        StateTile(title = stringResource(R.string.home_model), state = selected.label, menu = true, modifier = Modifier.fillMaxWidth()) { open = true }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            MarcoModel.entries.forEach { model ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(model.label, fontSize = 14.sp, fontWeight = if (model == selected) FontWeight.Bold else FontWeight.Normal)
                            Text(stringResource(R.string.home_cost_per_question, model.centsPerQuestion), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    onClick = {
                        open = false
                        onSelect(model)
                    },
                )
            }
        }
    }
}

/** How long Marco thinks before answering; a tap steps to the next level. */
@Composable
fun ThinkingTile(selected: ThinkingLevel, modifier: Modifier = Modifier, onSelect: (ThinkingLevel) -> Unit) {
    val name = stringResource(
        when (selected) {
            ThinkingLevel.LOW -> R.string.home_thinking_low
            ThinkingLevel.MEDIUM -> R.string.home_thinking_medium
            ThinkingLevel.HIGH -> R.string.home_thinking_high
        },
    )
    StateTile(title = stringResource(R.string.home_thinking), state = name, modifier = modifier) {
        onSelect(ThinkingLevel.entries[(selected.ordinal + 1) % ThinkingLevel.entries.size])
    }
}

/** What a question costs with this model, and what Hermes estimates was spent today. */
@Composable
fun CostLine(model: MarcoModel, spentToday: Double?) {
    val perQuestion = stringResource(R.string.home_cost_per_question, model.centsPerQuestion)
    val spent = spentToday?.let { stringResource(R.string.home_cost_today, String.format(Locale.US, "%.2f", it)) }
    Text(
        listOfNotNull(perQuestion, spent).joinToString("  ·  "),
        fontSize = 11.sp,
        lineHeight = 15.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
