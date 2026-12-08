package br.com.appacademia.ui.semana

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.appacademia.WorkoutApplication
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek

internal enum class ExerciseSaveState { IDLE, SAVING, SAVED, ALREADY_PLANNED, FAILED }

internal class WeekViewModel(application: Application) : AndroidViewModel(application) {
    private val exercises = (application as WorkoutApplication).database.exercises()
    private val mutableSaveState = MutableStateFlow(ExerciseSaveState.IDLE)

    val saveState = mutableSaveState.asStateFlow()
    val catalog = exercises.observeCatalog()

    fun plannedExercises(day: DayOfWeek) = exercises.observeDay(day.value)

    fun saveExercise(day: DayOfWeek, name: String) {
        if (name.isBlank() || mutableSaveState.value == ExerciseSaveState.SAVING) return
        mutableSaveState.value = ExerciseSaveState.SAVING

        viewModelScope.launch {
            mutableSaveState.value = try {
                if (exercises.addToDay(day.value, name)) {
                    ExerciseSaveState.SAVED
                } else {
                    ExerciseSaveState.ALREADY_PLANNED
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("WeekViewModel", "Could not save exercise", exception)
                ExerciseSaveState.FAILED
            }
        }
    }

    fun clearSaveState() {
        if (mutableSaveState.value != ExerciseSaveState.SAVING) {
            mutableSaveState.value = ExerciseSaveState.IDLE
        }
    }
}
