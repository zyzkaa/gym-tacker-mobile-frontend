package pl.edu.wat.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import pl.edu.wat.R
import pl.edu.wat.databinding.PlanCreatorLayoutBinding

class WorkoutActivity : AppCompatActivity(){
    private lateinit var binding: PlanCreatorLayoutBinding
//
//    companion object {
//        const val EXTRA_START = "start"
//        const val NORMAL = "normal"
//        const val EMPTY = "empty"
//    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = PlanCreatorLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.toolbar.setNavigationOnClickListener{
            onBackPressedDispatcher.onBackPressed()
        }

        val navHost = supportFragmentManager
            .findFragmentById(R.id.fragment) as NavHostFragment
        val navController = navHost.navController
        navController.setGraph(R.navigation.workout)

        if(intent.getStringExtra("start") == "workoutDetails"){
            val args = bundleOf("workoutId" to intent.getIntExtra("workoutId", -1))
            val options = navOptions {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                launchSingleTop = true
            }
            navController.navigate(R.id.workout_details, args, options)
        }

    }
}