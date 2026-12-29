package net.zxgl.testserver

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OriginalUpdateProtocolTest {
    // Regression coverage for the original logical script bundle download name.
    @Test
    fun handlesVersionedAndroidUpdateManifest() {
        assertTrue(OriginalUpdateProtocol.handles("/android/0.1.252/update.txt"))
        assertTrue(OriginalUpdateProtocol.handles("/android/1.2/update.txt"))
        assertTrue(OriginalUpdateProtocol.handles("/android/0.1.252/filelist.txt"))
        assertFalse(OriginalUpdateProtocol.handles("/android/0.1.252/not-update.txt"))
        assertFalse(OriginalUpdateProtocol.handles("/android/0.1.252/update.txt/extra"))
    }

    @Test
    fun clientUpdateDownloadPathsResolveInsideCurrentVersionDirectory() {
        assertTrue(ResourceCatalog.clientUpdateRequestRelativePath(
            "/android/0.1.252/1106ba89ce072d5819a2d0e9ce1bcfbd.bundle", "0.1.252"
        ) == "android/0.1.252/1106ba89ce072d5819a2d0e9ce1bcfbd.bundle")
        assertTrue(ResourceCatalog.clientUpdateRequestRelativePath(
            "/android/0.1.252/filelist.txt", "0.1.252"
        ) == "android/0.1.252/filelist.txt")
        assertTrue(ResourceCatalog.clientUpdateRequestRelativePath(
            "/android/0.1.251/old.bundle", "0.1.252"
        ) == null)
        assertTrue(ResourceCatalog.clientUpdateRequestRelativePath(
            "/android/0.1.252/../secret", "0.1.252"
        ) == null)
    }

    @Test
    fun updateManifestEntriesAreRelativeToPlatformAndVersionDirectory() {
        assertTrue(ResourceCatalog.clientUpdateRelativePath(
            "android/0.1.252/1106ba89ce072d5819a2d0e9ce1bcfbd.bundle", "0.1.252"
        ) == "1106ba89ce072d5819a2d0e9ce1bcfbd.bundle")
        assertTrue(ResourceCatalog.clientUpdateRelativePath(
            "android/0.1.252/filelist.txt", "0.1.252"
        ) == "filelist.txt")
        assertTrue(ResourceCatalog.clientUpdateRelativePath(
            "android/0.1.251/old.bundle", "0.1.252"
        ) == null)
    }

    @Test
    fun runtimeFileListUsesLogicalBundleNameNotPhysicalDownloadPath() {
        assertTrue(ResourceCatalog.clientRuntimeFileListEntry(
            "1106ba89ce072d5819a2d0e9ce1bcfbd", 12895635L
        ) == "script_lib.bundle|1106ba89ce072d5819a2d0e9ce1bcfbd|12895635|1")
    }

    @Test
    fun updateManifestUsesOriginalLogicalNameForPatchedScriptBundle() {
        val physical = "android/0.1.252/1106ba89ce072d5819a2d0e9ce1bcfbd.bundle"
        assertTrue(ResourceCatalog.clientUpdateRelativePath(physical, "0.1.252") ==
            "1106ba89ce072d5819a2d0e9ce1bcfbd.bundle")
        // updateManifestText publishes this entry as script_lib.bundle, and the HTTP route aliases it.
        assertTrue(ResourceCatalog.clientUpdateRequestRelativePath(
            "/android/0.1.252/script_lib.bundle", "0.1.252"
        ) == "android/0.1.252/script_lib.bundle")
    }

    @Test
    fun handlesLegacyAndGameAliases() {
        assertTrue(OriginalUpdateProtocol.handles("/update.txt"))
        assertTrue(OriginalUpdateProtocol.handles("/game/getVersion"))
    }
}
