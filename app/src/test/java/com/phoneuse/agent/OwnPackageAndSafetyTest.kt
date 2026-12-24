package com.phoneuse.agent

import com.phoneuse.BuildConfig
import com.phoneuse.model.ModelException
import com.phoneuse.service.AccessibilityTreeReader
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OwnPackageAndSafetyTest {
    @Test fun recognizesBothReleaseAndActiveDebugPackageIds() {
        assertTrue(AccessibilityTreeReader.isOwnPackage("com.phoneuse"))
        assertTrue(AccessibilityTreeReader.isOwnPackage(BuildConfig.APPLICATION_ID))
        assertFalse(AccessibilityTreeReader.isOwnPackage("com.android.settings"))
        assertFalse(AccessibilityTreeReader.isOwnPackage(null))
        assertTrue(BuildConfig.APPLICATION_ID in AgentLoop.NO_TIP_PACKAGES)
        assertTrue("com.phoneuse" in AgentLoop.NO_TIP_PACKAGES)
    }

    @Test fun recognizesPersianPasswordAndSensitiveFieldsWithoutFalsePositivesOnCrypto() {
        assertTrue(ToolExecutor.PASSWORD_FIELD.containsMatchIn("رمز عبور"))
        assertTrue(ToolExecutor.PASSWORD_FIELD.containsMatchIn("گذرواژه"))
        assertTrue(ToolExecutor.PASSWORD_FIELD.containsMatchIn("کد تأیید"))
        assertTrue(ToolExecutor.PASSWORD_FIELD.containsMatchIn("پین"))
        assertFalse(ToolExecutor.PASSWORD_FIELD.containsMatchIn("کیف پول رمز ارز"))

        assertTrue(ToolExecutor.SENSITIVE_FIELD.containsMatchIn("شماره کارت"))
        assertTrue(ToolExecutor.SENSITIVE_FIELD.containsMatchIn("شماره شبا"))
        assertTrue(ToolExecutor.SENSITIVE_FIELD.containsMatchIn("کد ملی"))
        assertTrue(ToolExecutor.SENSITIVE_FIELD.containsMatchIn("CVV2".lowercase()))
        assertTrue(ToolExecutor.SENSITIVE_FIELD.containsMatchIn("iban"))
        assertTrue(ToolExecutor.SENSITIVE_FIELD.containsMatchIn("تاریخ انقضا"))
        assertTrue(ToolExecutor.SENSITIVE_FIELD.containsMatchIn("رمز ایستا"))

        assertTrue(AgentLoop.SECRET_FIELD.containsMatchIn("رمز پویا"))
        assertTrue(AgentLoop.SECRET_FIELD.containsMatchIn("شماره شبا"))
        assertTrue(AgentLoop.SECRET_FIELD.containsMatchIn("iban"))
        assertTrue(AgentLoop.SECRET_FIELD.containsMatchIn("cvv2"))
        assertFalse(AgentLoop.SECRET_FIELD.containsMatchIn("قیمت رمز ارز"))
    }

    @Test fun modelRetryRetriesRequestTimeoutButNotClientBadRequestOrUsageLimit() {
        assertTrue(ModelRetry.shouldRetry(ModelException(408, "request timeout"), attempt = 0))
        assertTrue(ModelRetry.shouldRetry(ModelException(429, "rate limit"), attempt = 0))
        assertTrue(ModelRetry.shouldRetry(ModelException(503, "unavailable"), attempt = 0))
        assertFalse(ModelRetry.shouldRetry(ModelException(400, "bad request"), attempt = 0))
        assertFalse(ModelRetry.shouldRetry(ModelException(401, "unauthorized", retryable = false), attempt = 0))
        assertFalse(ModelRetry.shouldRetry(ModelException(403, "forbidden", retryable = false), attempt = 0))
        assertFalse(ModelRetry.shouldRetry(ModelException(429, "usage_limit_reached", code = "usage_limit_reached"), attempt = 0))
        assertFalse(ModelRetry.shouldRetry(ModelException(429, "You exceeded your current quota"), attempt = 0))
        assertFalse(ModelRetry.shouldRetry(ModelException(null, "too long", code = "context_length_exceeded"), attempt = 0))
    }
}
