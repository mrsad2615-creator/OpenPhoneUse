package com.phoneuse.phone

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MiuiDeviceTest {
    @Test fun detectsPocoXiaomiRedmiAndMiuiBuilds() {
        assertTrue(MiuiDevice.isMiuiBuild("Xiaomi", "POCO", null))
        assertTrue(MiuiDevice.isMiuiBuild("Xiaomi", "Redmi", null))
        assertTrue(MiuiDevice.isMiuiBuild("unknown", "unknown", "V130"))
        assertTrue(MiuiDevice.isMiuiBuild("XIAOMI", "xiaomi", ""))
        assertFalse(MiuiDevice.isMiuiBuild("samsung", "samsung", null))
        assertFalse(MiuiDevice.isMiuiBuild("Google", "google", ""))
    }
}
