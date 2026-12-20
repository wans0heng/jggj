package net.zxgl.testserver

import android.content.Context
import java.io.ByteArrayInputStream
import java.util.Base64
import java.util.zip.GZIPInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class SceneSpawnAssetTest {
    @Test fun suppliedSceneAssetsContainCompleteMonsterTables() {
        val context = RuntimeEnvironment.getApplication() as Context
        val expectedCounts = mapOf(302 to 458, 303 to 522, 304 to 435, 305 to 383, 306 to 425)
        val allSpawnIds = mutableSetOf<Int>()
        expectedCounts.forEach { (sceneSn, expectedCount) ->
            val encoded = context.assets.open("data/scene_$sceneSn.tsv.gz.b64")
                .bufferedReader(Charsets.US_ASCII).use { it.readText() }
            val decoded = Base64.getMimeDecoder().decode(encoded)
            val rows = GZIPInputStream(ByteArrayInputStream(decoded))
                .bufferedReader(Charsets.UTF_8).readLines().filter { it.isNotBlank() }
            assertEquals("scene $sceneSn full-map monster count", expectedCount, rows.size)
            rows.forEach { line ->
                val p = line.split('\t')
                assertEquals(9, p.size)
                assertEquals(sceneSn, p[0].toInt())
                assertTrue("duplicate spawn id in scene $sceneSn", allSpawnIds.add(p[1].toInt()))
                assertTrue(p[2].toInt() > 0)
                assertTrue(p[3].toInt() > 0)
                assertTrue(p[4].toFloat().isFinite())
                assertTrue(p[5].toFloat().isFinite())
                assertTrue(p[6].toFloat().isFinite())
                assertTrue(p[7].isNotBlank())
            }
        }
        assertEquals(2223, allSpawnIds.size)
    }

    @Test fun scene301AssetContainsTheCompleteServerMonsterTable() {
        val context = RuntimeEnvironment.getApplication() as Context
        val compressed = java.io.ByteArrayOutputStream()
        for (part in 0..3) {
            context.assets.open("scene_301.tsv.gz.part$part").use { it.copyTo(compressed) }
        }
        val rows = GZIPInputStream(ByteArrayInputStream(compressed.toByteArray()))
            .bufferedReader(Charsets.UTF_8).readLines().filter { it.isNotBlank() && !it.startsWith("#") }
        val monsters = rows.mapNotNull { line ->
            val p = line.split('\t')
            if (p.size < 15 || p[1].toIntOrNull() != 301 ||
                p[3].toIntOrNull() != 2 || p[13].toIntOrNull() == 5
            ) return@mapNotNull null
            p
        }
        assertEquals(465, monsters.size)
        val spawnIds = monsters.map { it[0].toInt() }
        assertEquals(465, spawnIds.toSet().size)
        monsters.forEach { p ->
            assertTrue(p[2].toInt() > 0)
            assertTrue(p[5].toInt() > 0)
            assertTrue(p[12].isNotBlank())
            assertTrue(p[14].toInt() >= 0)
            assertTrue(p[7].toFloat().isFinite())
            assertTrue(p[8].toFloat().isFinite())
            assertTrue(p[9].toFloat().isFinite())
        }
        val entryX = 1188.5f
        val entryZ = 1155.0f
        val entryCount = monsters.count { p ->
            val dx = p[7].toFloat() - entryX
            val dz = p[9].toFloat() - entryZ
            dx * dx + dz * dz <= 100f * 100f
        }
        assertEquals(24, entryCount)
        assertTrue("full scene table must include monsters outside the 100m entry sample", monsters.any { p ->
            val dx = p[7].toFloat() - entryX
            val dz = p[9].toFloat() - entryZ
            dx * dx + dz * dz > 100f * 100f
        })
    }
}
