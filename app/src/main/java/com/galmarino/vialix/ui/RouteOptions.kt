// SPDX-FileCopyrightText: 2026 Eric Lemesre
// SPDX-License-Identifier: GPL-3.0-or-later

package com.galmarino.vialix.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.galmarino.vialix.R
import com.galmarino.vialix.settings.Avoidance

/**
 * The route options behind the preview sheet's [RouteOptionsRow]: one switch per
 * avoidance the profile offers, the same settings as Settings > Routing. Each switch applies at
 * once (the ViewModel re-fetches the preview), so the dialog only has a Done button.
 */
@Composable
internal fun RouteOptionsDialog(avoidances: Map<Avoidance, Boolean>, onChange: (Avoidance, Boolean) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(painter = painterResource(R.drawable.ic_tune), contentDescription = null) },
        title = { Text(stringResource(R.string.route_options)) },
        text = {
            Column {
                avoidances.forEach { (avoidance, avoided) ->
                    ListItem(
                        headlineContent = { Text(stringResource(avoidance.labelRes())) },
                        leadingContent = { Icon(painter = painterResource(avoidance.iconRes()), contentDescription = null) },
                        trailingContent = { Switch(checked = avoided, onCheckedChange = null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.toggleable(value = avoided, role = Role.Switch) { onChange(avoidance, it) },
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.done)) } },
    )
}

/**
 * The row under the profile switcher that opens [RouteOptionsDialog]: "Route options" while
 * nothing is avoided, "Avoid: Tolls, Ferries" otherwise, so a longer route explains itself and the
 * way to change it is where the eye already is. One line whatever the screen width, unlike a chip
 * per option.
 */
@Composable
internal fun RouteOptionsRow(active: List<Avoidance>, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val options = stringResource(R.string.route_options)
    val text = if (active.isEmpty()) {
        options
    } else {
        "${stringResource(R.string.avoid_heading)} ${active.map { stringResource(it.shortLabelRes()) }.joinToString(", ")}"
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = MIN_TOUCH_TARGET)
            .clickable(role = Role.Button, onClickLabel = options, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_tune),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** The full label of an avoidance: the Settings switch and the route options dialog. */
fun Avoidance.labelRes(): Int = when (this) {
    Avoidance.HIGHWAYS -> R.string.setting_avoid_highways
    Avoidance.TOLLS -> R.string.setting_avoid_tolls
    Avoidance.FERRIES -> R.string.setting_avoid_ferries
}

/** The short name of an avoidance in the preview's "Avoid: …" row. */
fun Avoidance.shortLabelRes(): Int = when (this) {
    Avoidance.HIGHWAYS -> R.string.avoid_highways_short
    Avoidance.TOLLS -> R.string.avoid_tolls_short
    Avoidance.FERRIES -> R.string.avoid_ferries_short
}

fun Avoidance.iconRes(): Int = when (this) {
    Avoidance.HIGHWAYS -> R.drawable.ic_road
    Avoidance.TOLLS -> R.drawable.ic_toll
    Avoidance.FERRIES -> R.drawable.ic_directions_boat
}
