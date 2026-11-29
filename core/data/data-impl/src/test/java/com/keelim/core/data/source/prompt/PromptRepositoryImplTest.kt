package com.keelim.core.data.source.prompt

import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.type.GenerateContentResponse
import com.keelim.testing.util.MainDispatcherRule
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class PromptRepositoryImplTest : FunSpec({

    val testDispatcher = StandardTestDispatcher()

    extension(MainDispatcherRule(testDispatcher))

    test("getContent는 응답 text가 비어/null이면 빈 문자열 success로 감싼다") {
        runTest(testDispatcher) {
            val model = mockk<GenerativeModel>()
            val response = mockk<GenerateContentResponse>()
            coEvery { model.generateContent("프롬프트") } returns response
            every { response.text } returns null
            val repository = PromptRepositoryImpl({ model }, testDispatcher)

            val result = repository.getContent("프롬프트")

            result.isSuccess shouldBe true
            result.getOrNull() shouldBe ""
        }
    }

    test("reports Firebase initialization failure when a prompt is requested") {
        runTest(testDispatcher) {
            val failure = IllegalStateException("Firebase is unavailable")
            val repository = PromptRepositoryImpl({ throw failure }, testDispatcher)

            repository.getContent("프롬프트").exceptionOrNull() shouldBe failure
        }
    }
})
