package pl.edu.wat.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import pl.edu.wat.R
import pl.edu.wat.databinding.PlanCreatorLayoutBinding

class PlanActivity : AppCompatActivity() {
    private lateinit var binding: PlanCreatorLayoutBinding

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
        navController.setGraph(R.navigation.plan)

        if(intent.getStringExtra("start") == "planDetails"){
            val args = bundleOf("planId" to intent.getIntExtra("planId", -1))
            val options = navOptions {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                launchSingleTop = true
            }
            navController.navigate(R.id.plan_details, args, options)
        }
    }
}