package com.velune.app.desktop.core.storage

import java.nio.file.Paths
import org.junit.Assert.assertEquals
import org.junit.Test

class AppPathsLinuxRootTest {

    @Test
    fun nativeInstallFollowsXdgDataHome() {
        val environment = mapOf("XDG_DATA_HOME" to "/data")
        assertEquals(Paths.get("/data", "Velune"), AppPaths.linuxRoot("/home/user", environment::get))
        assertEquals(Paths.get("/home/user", ".local", "share", "Velune"), AppPaths.linuxRoot("/home/user", emptyMap<String, String>()::get))
    }

    @Test
    fun flatpakSharesTheNativeDataDirectory() {
        val sandbox = mapOf("FLATPAK_ID" to "com.velune.app", "XDG_DATA_HOME" to "/home/user/.var/app/com.velune.app/data")
        assertEquals(Paths.get("/home/user", ".local", "share", "Velune"), AppPaths.linuxRoot("/home/user", sandbox::get))
        assertEquals(Paths.get("/host", "Velune"), AppPaths.linuxRoot("/home/user", (sandbox + ("HOST_XDG_DATA_HOME" to "/host"))::get))
    }
}
