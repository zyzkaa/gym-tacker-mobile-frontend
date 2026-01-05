package pl.edu.wat.mapper

import pl.edu.wat.data.DayExerciseRequest
import pl.edu.wat.data.DayRequest
import pl.edu.wat.data.Plan
import pl.edu.wat.data.PlanRequest

class PlanMapper {

}

fun Plan.toRequest(): PlanRequest{
    val days = this.days.map {
            day ->
        val exercises = day.exercises.map {
            DayExerciseRequest(
                it.exercise.id,
                it.sets,
                it.reps,
                it.position
            )
        }
        DayRequest(
            day.name,
            day.weekday,
            exercises
        )
    }

    return PlanRequest(
        this.name,
        this.desc,
        this.isPublic,
        days
    )
}