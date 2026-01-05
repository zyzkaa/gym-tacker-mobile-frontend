package pl.edu.wat.network

import pl.edu.wat.data.DayWithData
import pl.edu.wat.data.Exercise
import pl.edu.wat.data.ExerciseRecordResponse
import pl.edu.wat.data.LoginRequest
import pl.edu.wat.data.LoginResponse
import pl.edu.wat.data.Muscle
import pl.edu.wat.data.Plan
import pl.edu.wat.data.PlanRequest
import pl.edu.wat.data.PlanResponse
import pl.edu.wat.data.RegisterRequest
import pl.edu.wat.data.SearchExercisesRequest
import pl.edu.wat.data.ShortPlanResponse
import pl.edu.wat.data.ShortWorkoutResponse
import pl.edu.wat.data.UserResponse
import pl.edu.wat.data.WorkoutRequest
import pl.edu.wat.data.WorkoutResponse
import pl.edu.wat.data.WorkoutsPaginationResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

data class RefreshRequest(val refreshToken: String)
data class Tokens(val accessToken: String, val refreshToken: String?)

interface ApiService {
    @POST("user/refresh")
    suspend fun refresh(@Body body: RefreshRequest): Tokens

    @POST("user/add")
    suspend fun register(@Body body: RegisterRequest): UserResponse

    @POST("user/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @GET("exercise/muscles")
    suspend fun getMuscles(): List<Muscle>

    @POST("exercise/search")
    suspend fun searchExercises(@Body body: SearchExercisesRequest): List<Exercise>

    @POST("plan/add")
    suspend fun addPlan(@Body body: PlanRequest) : Int

    @GET("plan/list")
    suspend fun getMyPlans() : List<ShortPlanResponse>

    @GET("plan/details/{planId}")
    suspend fun getPlanDetails(@Path("planId") planId : Int) : PlanResponse

    @GET("workout/history/{amount}/{offset}")
    suspend fun getWorkoutsHistory(@Path("amount") amount: Int, @Path("offset") offset: Int) : WorkoutsPaginationResponse

    @GET("day/{id}")
    suspend fun getDayData(@Path("id") id: Int) : DayWithData

    @POST("workout/add")
    suspend fun addWorkout(@Body body: WorkoutRequest) : Int

    @GET("workout/{id}")
    suspend fun getWorkoutData(@Path("id") id: Int) : WorkoutResponse

    @GET("exercise/recorded")
    suspend fun getRecordedExercises() : List<Exercise>

    @GET("exercise/recorded/{id}")
    suspend fun getExerciseRecords(@Path("id") id: Int) : List<ExerciseRecordResponse>

    @DELETE("plan/remove/{id}")
    suspend fun removePlan(@Path("id") id: Int)
}