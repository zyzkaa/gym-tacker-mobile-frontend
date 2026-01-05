package pl.edu.wat.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.time.DayOfWeek

@Parcelize
data class DayWithData(
    var name: String,
    var weekday: Int?,
    val exercises: List<ExerciseWithDayData>
) : Parcelable
