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
    @Test fun suppliedEntryAreaSpawnAssetsAreValidAndSceneScoped() {
        val context = RuntimeEnvironment.getApplication() as Context
        val expectedCounts = mapOf(302 to 45, 303 to 52, 304 to 90, 305 to 84, 306 to 86)
        val entry = mapOf(
            302 to (1153.2f to 1207.33f),
            303 to (904.7f to 899.47f),
            304 to (784.66f to 1218.2f),
            305 to (1127.01f to 825.92f),
            306 to (1155.7f to 1134.1f)
        )
        val allSpawnIds = mutableSetOf<Int>()
        expectedCounts.forEach { (sceneSn, expectedCount) ->
            val encoded = context.assets.open("data/scene_$sceneSn.tsv.gz.b64")
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
            val decoded = Base64.getMimeDecoder().decode(encoded)
            val rows = GZIPInputStream(ByteArrayInputStream(decoded))
                .bufferedReader(Charsets.UTF_8).readLines().filter { it.isNotBlank() }
            assertEquals(expectedCount, rows.size)
            rows.forEach { line ->
                val p = line.split('\t')
                assertEquals(9, p.size)
                assertEquals(sceneSn, p[0].toInt())
                assertTrue(allSpawnIds.add(p[1].toInt()))
                assertTrue(p[2].toInt() > 0)
                assertTrue(p[3].toInt() > 0)
                assertTrue(p[7].isNotBlank())
                val dx = p[4].toFloat() - entry.getValue(sceneSn).first
                val dz = p[6].toFloat() - entry.getValue(sceneSn).second
                assertTrue("scene $sceneSn spawn outside 200m entry region", dx * dx + dz * dz <= 200f * 200f)
            }
        }
        assertEquals(357, allSpawnIds.size)
    }

    @Test fun scene301AssetMatchesTheVerified100mEntryArea() {
        val context = RuntimeEnvironment.getApplication() as Context
        val compressed = java.io.ByteArrayOutputStream()
        for (part in 0..3) {
            context.assets.open("scene_301.tsv.gz.part$part").use { it.copyTo(compressed) }
        }
        val rows = GZIPInputStream(ByteArrayInputStream(compressed.toByteArray()))
            .bufferedReader(Charsets.UTF_8).readLines().filter { it.isNotBlank() && !it.startsWith("#") }
        val entryX = 1188.5f
        val entryZ = 1155.0f
        val monsterRows = rows.mapNotNull { line ->
            val p = line.split('\t')
            if (p.size < 15 || p[1].toIntOrNull() != 301 ||
                p[3].toIntOrNull() != 2 || p[13].toIntOrNull() == 5
            ) return@mapNotNull null
            val dx = p[7].toFloat() - entryX
            val dz = p[9].toFloat() - entryZ
            if (dx * dx + dz * dz > 100f * 100f) return@mapNotNull null
            p
        }
        assertEquals(24, monsterRows.size)
        val expectedIds = setOf(
            30102018, 30102019, 30102020, 30102021, 30102022, 30102023,
            30102101, 30102102, 30102103, 30102104, 30102105, 30102106,
            30102107, 30102108, 30102109, 30102138, 30102139, 30102140,
            30102141, 30102142, 30102143, 30102144, 30102148, 30102149
        )
        assertEquals(expectedIds, monsterRows.map { it[0].toInt() }.toSet())
        monsterRows.forEach { p ->
            val dx = p[7].toFloat() - entryX
            val dz = p[9].toFloat() - entryZ
            assertTrue("scene 301 spawn outside 100m entry region", dx * dx + dz * dz <= 100f * 100f)
        }
    }
}
