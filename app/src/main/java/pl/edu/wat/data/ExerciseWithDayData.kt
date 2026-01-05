package pl.edu.wat.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ExerciseWithDayData(
    val exercise: Exercise,
    var sets: Int,
    var reps: Int,
    var position: Int
) : Parcelable
