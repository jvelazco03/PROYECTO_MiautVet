package com.miauvet.app

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.miauvet.app.data.auth.SessionStore
import com.miauvet.app.data.auth.SharedPrefsSessionManager
import com.miauvet.app.data.remote.MiauVetApiService
import com.miauvet.app.data.remote.RetrofitClient
import com.miauvet.app.data.repository.AuthRepository
import com.miauvet.app.data.repository.ClienteRepository
import com.miauvet.app.data.repository.ConsultaRepository
import com.miauvet.app.data.repository.PacienteRepository
import com.miauvet.app.data.repository.VeterinarioRepository
import com.miauvet.app.database.ClienteDao
import com.miauvet.app.database.ConsultaDao
import com.miauvet.app.database.Helper
import com.miauvet.app.database.PacienteDao
import com.miauvet.app.database.UsuarioDao
import com.miauvet.app.database.VeterinarioDao
import com.miauvet.app.ui.viewmodel.ClientesViewModel
import com.miauvet.app.ui.viewmodel.ConsultasViewModel
import com.miauvet.app.ui.viewmodel.LoginViewModel
import com.miauvet.app.ui.viewmodel.PacientesViewModel
import com.miauvet.app.ui.viewmodel.VeterinariosViewModel

class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val dbHelper: Helper = Helper.getInstance(appContext)
    val sessionStore: SessionStore = SharedPrefsSessionManager(appContext)

    private val apiService: MiauVetApiService = RetrofitClient.create(
        baseUrl = BuildConfig.API_BASE_URL,
        sessionStore = sessionStore
    )

    private val useRemoteApi: Boolean = BuildConfig.USE_REMOTE_API

    private val usuarioDao = UsuarioDao(dbHelper)
    private val clienteDao = ClienteDao(dbHelper)
    private val pacienteDao = PacienteDao(dbHelper)
    private val veterinarioDao = VeterinarioDao(dbHelper)
    private val consultaDao = ConsultaDao(dbHelper)

    val authRepository = AuthRepository(usuarioDao, apiService, sessionStore, useRemoteApi)
    val clienteRepository = ClienteRepository(clienteDao, apiService, sessionStore, useRemoteApi)
    val pacienteRepository = PacienteRepository(pacienteDao, apiService, sessionStore, useRemoteApi)
    val veterinarioRepository = VeterinarioRepository(veterinarioDao, apiService, sessionStore, useRemoteApi)
    val consultaRepository = ConsultaRepository(
        consultaDao = consultaDao,
        pacienteDao = pacienteDao,
        veterinarioDao = veterinarioDao,
        api = apiService,
        sessionStore = sessionStore,
        useRemoteApi = useRemoteApi
    )
}

class AppViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) ->
                LoginViewModel(container.authRepository) as T
            modelClass.isAssignableFrom(ClientesViewModel::class.java) ->
                ClientesViewModel(container.clienteRepository) as T
            modelClass.isAssignableFrom(PacientesViewModel::class.java) ->
                PacientesViewModel(container.pacienteRepository) as T
            modelClass.isAssignableFrom(VeterinariosViewModel::class.java) ->
                VeterinariosViewModel(container.veterinarioRepository) as T
            modelClass.isAssignableFrom(ConsultasViewModel::class.java) ->
                ConsultasViewModel(container.consultaRepository) as T
            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
    }
}
