package com.keelim.nandadiagnosis.wellness.ads

import com.google.android.ump.ConsentInformation.PrivacyOptionsRequirementStatus
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class WellnessConsentAdsStateTest : FunSpec({
    test("canRequestAds is true only when consent and MobileAds initialization both succeed") {
        wellnessAdsState(
            consentCanRequestAds = false,
            mobileAdsInitialized = false,
            privacyOptionsRequirementStatus = PrivacyOptionsRequirementStatus.NOT_REQUIRED,
        ).canRequestAds shouldBe false

        wellnessAdsState(
            consentCanRequestAds = true,
            mobileAdsInitialized = false,
            privacyOptionsRequirementStatus = PrivacyOptionsRequirementStatus.NOT_REQUIRED,
        ).canRequestAds shouldBe false

        wellnessAdsState(
            consentCanRequestAds = false,
            mobileAdsInitialized = true,
            privacyOptionsRequirementStatus = PrivacyOptionsRequirementStatus.NOT_REQUIRED,
        ).canRequestAds shouldBe false

        wellnessAdsState(
            consentCanRequestAds = true,
            mobileAdsInitialized = true,
            privacyOptionsRequirementStatus = PrivacyOptionsRequirementStatus.NOT_REQUIRED,
        ).canRequestAds shouldBe true
    }

    test("privacyOptionsRequired is true only when UMP requires privacy options") {
        wellnessAdsState(
            consentCanRequestAds = true,
            mobileAdsInitialized = true,
            privacyOptionsRequirementStatus = PrivacyOptionsRequirementStatus.REQUIRED,
        ).privacyOptionsRequired shouldBe true

        wellnessAdsState(
            consentCanRequestAds = true,
            mobileAdsInitialized = true,
            privacyOptionsRequirementStatus = PrivacyOptionsRequirementStatus.NOT_REQUIRED,
        ).privacyOptionsRequired shouldBe false

        wellnessAdsState(
            consentCanRequestAds = true,
            mobileAdsInitialized = true,
            privacyOptionsRequirementStatus = PrivacyOptionsRequirementStatus.UNKNOWN,
        ).privacyOptionsRequired shouldBe false
    }
})
