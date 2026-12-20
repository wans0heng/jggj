package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Base64
import java.util.zip.GZIPInputStream

class SceneMonsterSpawnAssetTest {
    @Test
    fun allSixScenesContainCompleteUniqueMonsterSpawnSets() {
        val assets = File("src/main/assets")
        assertTrue("Android assets directory not found: ${assets.absolutePath}", assets.isDirectory)

        for ((sceneSn, expectedCount) in SceneMonsterSpawnManifest.allSceneCounts()) {
            val text = if (sceneSn == 301) {
                val compressed = (0..3).fold(ByteArrayOutputStreamCompat()) { out, part ->
                    out.append(File(assets, "scene_301.tsv.gz.part$part").readBytes())
                }.toByteArray()
                GZIPInputStream(compressed.inputStream()).bufferedReader(Charsets.UTF_8).readText()
            } else {
                val encoded = File(assets, "data/scene_$sceneSn.tsv.gz.b64").readText()
                val compressed = Base64.getMimeDecoder().decode(encoded)
                GZIPInputStream(compressed.inputStream()).bufferedReader(Charsets.UTF_8).readText()
            }

            val rows = text.lineSequence().filter { it.isNotBlank() && !it.startsWith("#") }.toList()
            val monsterRows = rows.map { it.split('\t') }.filter { p ->
                if (sceneSn == 301) p.size >= 15 && p[1].toIntOrNull() == sceneSn &&
                    p[3].toIntOrNull() == 2 && p[13].toIntOrNull() != 5
                else p.size >= 9 && p[0].toIntOrNull() == sceneSn
            }
            val spawnIds = monsterRows.map { p ->
                (if (sceneSn == 301) p[0] else p[1]).toInt()
            }

            assertEquals("scene_$sceneSn full-map monster count", expectedCount, spawnIds.size)
            assertEquals("scene_$sceneSn duplicate spawn IDs", spawnIds.size, spawnIds.toSet().size)
            assertTrue("scene_$sceneSn has invalid creature/level/coordinates", monsterRows.all { p ->
                val creature = (if (sceneSn == 301) p[2] else p[2]).toIntOrNull() ?: 0
                val level = (if (sceneSn == 301) p[5] else p[3]).toIntOrNull() ?: 0
                val coords = if (sceneSn == 301) listOf(p[7], p[8], p[9]) else listOf(p[4], p[5], p[6])
                creature > 0 && level > 0 && coords.all { it.toFloatOrNull()?.isFinite() == true }
            })
        }
    }

    private class ByteArrayOutputStreamCompat {
        private val bytes = java.io.ByteArrayOutputStream()
        fun append(value: ByteArray): ByteArrayOutputStreamCompat { bytes.write(value); return this }
        fun toByteArray(): ByteArray = bytes.toByteArray()
    }
}
