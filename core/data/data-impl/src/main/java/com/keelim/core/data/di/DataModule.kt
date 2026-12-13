package com.keelim.core.data.di

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.android.gms.time.TrustedTime
import com.google.android.gms.time.TrustedTimeClient
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.keelim.core.data.json.DefaultJsonParser
import com.keelim.core.data.source.local.ArduconDataSourceImpl
import com.keelim.core.data.source.local.TokenManager
import com.keelim.data.json.JsonParser
import com.keelim.data.repository.ArduconDataSource
import com.keelim.shared.data.database.dao.ArduconDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton
import kotlinx.serialization.json.Json

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideTokenManager(
        @ApplicationContext context: Context,
    ) = TokenManager(context)

    // Local
    @Singleton
    @Provides
    fun provideArduconDataSource(
        dao: ArduconDao,
    ): ArduconDataSource = ArduconDataSourceImpl(dao)

    @Provides
    @Singleton
    fun provideGenerativeModel(): GenerativeModel = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel(modelName = "gemini-3.5-flash-lite")

    @Provides
    @Singleton
    fun provideTrustTimeClient(
        @ApplicationContext context: Context,
    ): Task<TrustedTimeClient> = TrustedTime.createClient(
        context,
    )

    @Provides
    @Singleton
    fun provideJsonParser(
        json: Json
    ): JsonParser = DefaultJsonParser(json)
}
