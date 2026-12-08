package br.com.appacademia

import android.app.Application
import androidx.room.Room
import br.com.appacademia.data.local.WorkoutDatabase

class WorkoutApplication : Application() {
    internal val database by lazy {
        Room.databaseBuilder(this, WorkoutDatabase::class.java, "workouts.db").build()
    }
}
