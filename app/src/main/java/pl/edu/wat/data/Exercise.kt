package pl.edu.wat.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Exercise(
    val id: Int,
    val name: String,
    var muscles: List<Muscle>
) : Parcelable
