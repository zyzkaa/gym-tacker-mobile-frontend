package pl.edu.wat.fragment

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import pl.edu.wat.activity.DashboardActivity
import pl.edu.wat.data.LoginRequest
import pl.edu.wat.databinding.LoginFragmentBinding
import pl.edu.wat.network.ApiService
import pl.edu.wat.network.InMemoryTokenStore
import pl.edu.wat.network.RetrofitClient
import retrofit2.HttpException

class LoginFragment : Fragment() {

    private var _binding: LoginFragmentBinding? = null
    private val binding get() = _binding!!
    val api = RetrofitClient.api
    val tokenStore = RetrofitClient.tokenStore()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = LoginFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        binding.buttonLogin.setOnClickListener {
//            val email = binding.emailEditText.text?.toString()?.trim().orEmpty()
//            val password = binding.passwordEditText.text?.toString()?.trim().orEmpty()

            val email = "user123@gmail.com"
            val password = "user123"

            if (email.isBlank() || password.isBlank()) {
                return@setOnClickListener
            }

            val loginRequest = LoginRequest(email, password)

            lifecycleScope.launch {
                try {
                    val response = api.login(loginRequest)
                    tokenStore.setValues(response)
                    Log.e("login", tokenStore.refreshToken.toString())
                    Log.e("login", tokenStore.accessToken.toString())
                } catch (e: HttpException){
                    val code = e.code()
                    val msg = e.response()?.errorBody()?.string().orEmpty()
                    Log.e("login","Błąd serwera ($code) ${msg.take(200)}")
                    return@launch
                } catch (e: Exception){
                    Log.e("login", "Unexpected error", e)
                    return@launch
                }

                val intent = Intent(requireContext(), DashboardActivity::class.java)
                startActivity(intent)
                requireActivity().finish()
            }


//            override fun onDestroyView() {
//                super.onDestroyView()
//                _binding = null
//            }
        }
    }
}
