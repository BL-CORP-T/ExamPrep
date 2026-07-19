package ru.examprep.examprep.di

import ru.examprep.examprep.data.remote.BankApi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {

    const val DEFAULT_BANK_URL = "https://raw.githubusercontent.com/BL-CORP-T/backend-test/main/dist/oge_bank.json"

    const val DEFAULT_APP_VERSION_URL = "https://raw.githubusercontent.com/BL-CORP-T/backend-test/main/dist/app-version.json"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS) // дольше — на случай скачивания самого APK
        .build()

    val bankApi: BankApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://raw.githubusercontent.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BankApi::class.java)
    }
}
