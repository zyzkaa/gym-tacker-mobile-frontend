package pl.edu.wat.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Muscle(
    val id: Int,
    var name: String
) : Parcelable
