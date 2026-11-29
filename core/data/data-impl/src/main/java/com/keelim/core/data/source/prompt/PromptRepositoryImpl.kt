package com.keelim.core.data.source.prompt

import com.google.firebase.ai.GenerativeModel
import com.keelim.common.Dispatcher
import com.keelim.common.KeelimDispatchers
import com.keelim.data.repository.PromptRepository
import dagger.Lazy
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import timber.log.Timber

class PromptRepositoryImpl @Inject constructor(
    private val generativeModel: Lazy<GenerativeModel>,
    @Dispatcher(KeelimDispatchers.IO) private val dispatcher: CoroutineDispatcher,
) : PromptRepository {
    override suspend fun getContent(prompt: String): Result<String> {
        return runCatching {
            withContext(dispatcher) {
                val response = generativeModel.get().generateContent(prompt)
                response.text ?: ""
            }
        }.onFailure { throwable ->
            if (throwable is CancellationException) throw throwable
            Timber.e(throwable)
        }
    }
}
