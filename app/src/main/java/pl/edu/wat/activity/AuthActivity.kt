package pl.edu.wat.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import pl.edu.wat.databinding.AuthLayoutBinding

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: AuthLayoutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = AuthLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        binding.toolbar.setNavigationOnClickListener{
            onBackPressedDispatcher.onBackPressed()
        }
    }
}