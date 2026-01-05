package pl.edu.wat.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import pl.edu.wat.databinding.DashboardLayoutBinding

class DashboardActivity : AppCompatActivity(){

    private lateinit var binding: DashboardLayoutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = DashboardLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = binding.navHost.getFragment<NavHostFragment>()
        val navController = navHost.navController

        binding.bottomBar.setupWithNavController(navController)
        binding.bottomBar.setOnItemReselectedListener {  }
    }
}