package br.com.appacademia.ui.semana

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.appacademia.R
import br.com.appacademia.data.local.Exercise
import br.com.appacademia.data.local.normalizedExerciseName
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private val brazilianPortuguese = Locale.forLanguageTag("pt-BR")
private val weekDays = DayOfWeek.values()

@Composable
internal fun WeekScreen(viewModel: WeekViewModel) {
    var selectedDay by rememberSaveable { mutableStateOf(LocalDate.now().dayOfWeek) }
    var addingExercise by rememberSaveable { mutableStateOf(false) }
    val saveState by viewModel.saveState.collectAsStateWithLifecycle()
    val plannedExercises = key(selectedDay) {
        val exercises = remember(selectedDay) { viewModel.plannedExercises(selectedDay) }
        exercises.collectAsStateWithLifecycle(initialValue = null).value
    }

    LaunchedEffect(saveState) {
        if (saveState == ExerciseSaveState.SAVED) {
            addingExercise = false
            viewModel.clearSaveState()
        }
    }

    Scaffold { insets ->
        LazyColumn(
            modifier = Modifier.padding(insets),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Text(stringResource(R.string.workout_week), style = MaterialTheme.typography.headlineMedium)
            }

            items(weekDays.size) { index ->
                val day = weekDays[index]
                val isSelected = day == selectedDay
                val modifier = Modifier.fillMaxWidth().semantics { selected = isSelected }
                if (isSelected) {
                    Button(onClick = { selectedDay = day }, modifier = modifier) {
                        Text(day.label())
                    }
                } else {
                    OutlinedButton(onClick = { selectedDay = day }, modifier = modifier) {
                        Text(day.label())
                    }
                }
            }

            item {
                Text(selectedDay.label(), style = MaterialTheme.typography.titleLarge)
            }
            if (plannedExercises != null) {
                if (plannedExercises.isEmpty()) {
                    item { Text(stringResource(R.string.empty_workout)) }
                }
                items(plannedExercises, key = { it.id }) { exercise ->
                    Text(exercise.name, style = MaterialTheme.typography.bodyLarge)
                }
            }
            item {
                Button(onClick = { addingExercise = true }) {
                    Text(stringResource(R.string.add_exercise))
                }
            }
        }
    }

    if (addingExercise) {
        val catalog by viewModel.catalog.collectAsStateWithLifecycle(initialValue = emptyList())
        AddExerciseDialog(
            day = selectedDay,
            catalog = catalog,
            saveState = saveState,
            onEdit = viewModel::clearSaveState,
            onAdd = { viewModel.saveExercise(selectedDay, it) },
            onDismiss = {
                viewModel.clearSaveState()
                addingExercise = false
            },
        )
    }
}

@Composable
private fun AddExerciseDialog(
    day: DayOfWeek,
    catalog: List<Exercise>,
    saveState: ExerciseSaveState,
    onEdit: () -> Unit,
    onAdd: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    val canEdit = saveState != ExerciseSaveState.SAVING && saveState != ExerciseSaveState.SAVED
    val error = when (saveState) {
        ExerciseSaveState.ALREADY_PLANNED -> stringResource(R.string.exercise_already_planned)
        ExerciseSaveState.FAILED -> stringResource(R.string.exercise_save_failed)
        else -> null
    }
    val suggestions = remember(catalog, name) {
        val search = normalizedExerciseName(name)
        catalog.filter { exercise -> exercise.nameKey.contains(search) }
    }

    AlertDialog(
        onDismissRequest = { if (canEdit) onDismiss() },
        title = { Text(stringResource(R.string.add_exercise)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(day.label(), style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        onEdit()
                    },
                    label = { Text(stringResource(R.string.exercise_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = canEdit,
                    isError = error != null,
                    supportingText = error?.let { { Text(it) } },
                )
                if (suggestions.isNotEmpty()) {
                    Text(stringResource(R.string.saved_exercises), style = MaterialTheme.typography.labelLarge)
                    LazyColumn(modifier = Modifier.heightIn(max = 176.dp)) {
                        items(suggestions, key = { it.id }) { exercise ->
                            TextButton(
                                onClick = {
                                    name = exercise.name
                                    onEdit()
                                },
                                enabled = canEdit,
                            ) {
                                Text(exercise.name)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onAdd(name) }, enabled = canEdit && name.isNotBlank()) {
                Text(stringResource(R.string.add_exercise_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = canEdit) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

private fun DayOfWeek.label(): String = getDisplayName(TextStyle.FULL, brazilianPortuguese)
    .replaceFirstChar { it.titlecase(brazilianPortuguese) }
