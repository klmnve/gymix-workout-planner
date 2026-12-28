package kz.team.gymplanner.core

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.*
import androidx.core.view.WindowCompat
import kotlinx.coroutines.*
import kz.team.gymplanner.R

/** Төменнен шығатын терезе */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloatSheet(
    title: String,
    about: String? = null,
    onClose: () -> Unit,
    art: Int? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onClose,
        sheetState = state,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = null,
    ) {
        // терезе ашық тұрғанда сағат пен батарея белгілері телефонның емес, қосымшаның режиміне сай
        // боялады
        val view = LocalView.current
        SideEffect {
            (view.parent as? DialogWindowProvider)?.window?.let { w ->
                WindowCompat.getInsetsController(w, w.decorView).run {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
        }
        Column(Modifier.padding(horizontal = 10.dp, vertical = 12.dp).card(26.dp).padding(18.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (art != null)
                    Art(art, if (narrow()) 44.dp else 58.dp, Modifier.padding(end = 12.dp))
                Column(Modifier.weight(1f).padding(end = 10.dp)) {
                    FitText(
                        title,
                        Modifier.semantics { heading() },
                        MaterialTheme.typography.titleLarge,
                        weight = FontWeight.Bold,
                    )
                    if (about != null) Soft(about, Modifier.padding(top = 2.dp))
                }
                RoundButton(R.drawable.ic_close, tr("Жабу", "Закрыть", "Close")) {
                    scope.launch {
                        state.hide()
                        onClose()
                    }
                }
            }
            content()
        }
    }
}

/** Ортадан шығатын сұрақ терезесі */
@Composable
fun Popup(
    title: String,
    text: String?,
    onClose: () -> Unit,
    buttons: @Composable ColumnScope.() -> Unit,
) =
    Dialog(onClose) {
        HomeCard {
            Column(Modifier.padding(6.dp), Arrangement.spacedBy(10.dp)) {
                Text(
                    title,
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                if (text != null) Soft(text)
                Spacer(Modifier.height(2.dp))
                buttons()
            }
        }
    }

/** Өшіру не шығу алдындағы сұрақ: yes - қызыл батырма */
@Composable
fun Ask(title: String, text: String?, yes: String, onClose: () -> Unit, onYes: () -> Unit) =
    Popup(title, text, onClose) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SoftButton(tr("Бас тарту", "Отмена", "Cancel"), Modifier.weight(1f)) { onClose() }
            SoftButton(yes, Modifier.weight(1f), MaterialTheme.colorScheme.error) {
                onClose()
                onYes()
            }
        }
    }

class Toaster(private val scope: CoroutineScope) {
    val host = SnackbarHostState()

    fun say(text: String, undo: (() -> Unit)? = null) {
        scope.launch {
            host.currentSnackbarData?.dismiss()
            val pressed =
                host.showSnackbar(
                    text,
                    undo?.let { tr("Қайтару", "Отменить", "Undo") },
                    duration = if (undo == null) SnackbarDuration.Short else SnackbarDuration.Long,
                )
            if (pressed == SnackbarResult.ActionPerformed) undo?.invoke()
        }
    }
}

@Composable
fun Notice(data: SnackbarData) =
    Row(
        Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            .fillMaxWidth()
            .background(Color(0xFF232838), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFF465268), RoundedCornerShape(16.dp))
            .padding(start = 16.dp, end = 6.dp)
            .heightIn(min = 54.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(R.drawable.ic_check_circle),
            null,
            Modifier.size(20.dp),
            Color(0xFF34D399),
        )
        Text(
            data.visuals.message,
            Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 12.dp),
            Color.White,
            style = MaterialTheme.typography.bodyMedium,
        )
        data.visuals.actionLabel?.let {
            TextButton({ data.performAction() }) {
                Icon(
                    painterResource(R.drawable.ic_undo),
                    null,
                    Modifier.padding(end = 6.dp).size(18.dp),
                    Color(0xFF7DB6FF),
                )
                Text(it, color = Color(0xFF7DB6FF), fontWeight = FontWeight.Bold)
            }
        }
    }
