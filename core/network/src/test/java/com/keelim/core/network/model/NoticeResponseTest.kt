package com.keelim.core.network.model

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.time.Instant

class NoticeResponseTest : FunSpec({
    test("decodes an offset timestamp and encodes it as the same UTC instant") {
        val notice = Json.decodeFromString<NoticeResponse>("""{"created_at":"2023-12-04T00:00:00+00:00"}""")

        notice.createdAt shouldBe Instant.parse("2023-12-04T00:00:00Z")
        Json.parseToJsonElement(Json.encodeToString(notice))
            .jsonObject.getValue("created_at").jsonPrimitive.content shouldBe "2023-12-04T00:00:00Z"
    }
})
