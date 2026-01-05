package pl.edu.wat.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import pl.edu.wat.data.RegisterRequest
import pl.edu.wat.databinding.RegisterFragmentBinding
import pl.edu.wat.network.ApiService
import pl.edu.wat.network.RetrofitClient

class RegisterFragment : Fragment() {

    private var _binding: RegisterFragmentBinding? = null
    private val binding get() = _binding!!
    private lateinit var apiService: ApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        apiService = RetrofitClient.retrofit.create(ApiService::class.java)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = RegisterFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.confirmButton.setOnClickListener {
            val email = binding.emailInput.editText?.text.toString().trim()
            val username = binding.usernameInput.editText?.text.toString().trim()
            val password = binding.passwordInput.editText?.text.toString().trim()

//            val email = "mail@mail.com"
//            val username = "asd"
//            val password = "asd"

            val registerRequest = RegisterRequest(
                email = email,
                username = username,
                password = password,
                isAdmin = false
            )

            lifecycleScope.launch {
                val response = apiService.register(registerRequest)
//                val loginRequest = LoginRequest(username, password)
//                apiService.login(loginRequest)
//
//                val intent = Intent(requireContext(), MainActivity::class.java)
//                startActivity(intent)
//                requireActivity().finish()
            }
        }
    }

//    override fun onDestroyView() {
//        super.onDestroyView()
//        _binding = null
//    }
}