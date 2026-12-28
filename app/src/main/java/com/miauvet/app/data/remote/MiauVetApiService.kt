package com.miauvet.app.data.remote

import com.miauvet.app.data.remote.dto.ClienteDto
import com.miauvet.app.data.remote.dto.ClienteRequest
import com.miauvet.app.data.remote.dto.ConsultaDto
import com.miauvet.app.data.remote.dto.ConsultaRequest
import com.miauvet.app.data.remote.dto.LoginRequest
import com.miauvet.app.data.remote.dto.LoginResponse
import com.miauvet.app.data.remote.dto.PacienteDto
import com.miauvet.app.data.remote.dto.PacienteRequest
import com.miauvet.app.data.remote.dto.VeterinarioDto
import com.miauvet.app.data.remote.dto.VeterinarioRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface MiauVetApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("auth/logout")
    suspend fun logout()

    @GET("clients")
    suspend fun listClients(): List<ClienteDto>

    @GET("clients/{id}")
    suspend fun getClient(@Path("id") id: Int): ClienteDto

    @POST("clients")
    suspend fun createClient(@Body request: ClienteRequest): ClienteDto

    @PUT("clients/{id}")
    suspend fun updateClient(@Path("id") id: Int, @Body request: ClienteRequest): ClienteDto

    @DELETE("clients/{id}")
    suspend fun deleteClient(@Path("id") id: Int)

    @GET("patients")
    suspend fun listPatients(): List<PacienteDto>

    @GET("patients/{id}")
    suspend fun getPatient(@Path("id") id: Int): PacienteDto

    @POST("patients")
    suspend fun createPatient(@Body request: PacienteRequest): PacienteDto

    @PUT("patients/{id}")
    suspend fun updatePatient(@Path("id") id: Int, @Body request: PacienteRequest): PacienteDto

    @DELETE("patients/{id}")
    suspend fun deletePatient(@Path("id") id: Int)

    @GET("veterinarians")
    suspend fun listVeterinarians(): List<VeterinarioDto>

    @GET("veterinarians/{id}")
    suspend fun getVeterinarian(@Path("id") id: Int): VeterinarioDto

    @POST("veterinarians")
    suspend fun createVeterinarian(@Body request: VeterinarioRequest): VeterinarioDto

    @PUT("veterinarians/{id}")
    suspend fun updateVeterinarian(@Path("id") id: Int, @Body request: VeterinarioRequest): VeterinarioDto

    @DELETE("veterinarians/{id}")
    suspend fun deleteVeterinarian(@Path("id") id: Int)

    @GET("consultations")
    suspend fun listConsultations(): List<ConsultaDto>

    @GET("consultations/{id}")
    suspend fun getConsultation(@Path("id") id: Int): ConsultaDto

    @POST("consultations")
    suspend fun createConsultation(@Body request: ConsultaRequest): ConsultaDto

    @PUT("consultations/{id}")
    suspend fun updateConsultation(@Path("id") id: Int, @Body request: ConsultaRequest): ConsultaDto

    @DELETE("consultations/{id}")
    suspend fun deleteConsultation(@Path("id") id: Int)
}
