package com.poyka.ripdpi.core

import org.junit.Assert.assertThrows
import org.junit.Test

class EngineApiClasspathTest {
    @Test
    fun engineApiRunsWithoutTheApplicationSettingsSchema() {
        assertThrows(ClassNotFoundException::class.java) {
            Class.forName("com.poyka.ripdpi.proto.AppSettings", false, javaClass.classLoader)
        }
    }
}
