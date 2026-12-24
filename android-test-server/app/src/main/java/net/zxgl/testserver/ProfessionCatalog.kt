package net.zxgl.testserver

import android.content.Context
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Resolves the original client's character -> initial transfer job -> basic job chain.
 *
 * conf_Character.transJob is a little-endian int array of conf_TransJob SNs.
 * conf_TransJob.basicJob is the profession restriction stored by conf_Equipment.
 */
internal object ProfessionCatalog {
    fun basicJob(context: Context, characterSn: Int): Int? {
        if (characterSn <= 0) return null
        val transJobSn = OriginalClientConfigCatalog.query(
            context, "conf_Character", arrayOf("sn", "transJob"), "sn=?",
            arrayOf(characterSn.toString())
        ).use { cursor ->
            if (!cursor.moveToFirst()) return@use null
            val blob = cursor.getBlob(cursor.getColumnIndexOrThrow("transJob"))
                ?: return@use null
            decodeIntArray(blob).firstOrNull()?.takeIf { it > 0 }
        } ?: return null

        return OriginalClientConfigCatalog.query(
            context, "conf_TransJob", arrayOf("sn", "basicJob"), "sn=?",
            arrayOf(transJobSn.toString())
        ).use { cursor ->
            if (!cursor.moveToFirst()) null
            else cursor.getInt(cursor.getColumnIndexOrThrow("basicJob")).takeIf { it > 0 }
        }
    }


    /**
     * Mirrors HeroMod.ProfessionSn -> ConfTransJob.Get(sn).transNum.
     * The client explicitly falls back to zero when the config row is absent.
     */
    fun transJobNum(context: Context, professionSn: Int): Int {
        if (professionSn <= 0) return 0
        return OriginalClientConfigCatalog.query(
            context, "conf_TransJob", arrayOf("sn", "transNum"), "sn=?",
            arrayOf(professionSn.toString())
        ).use { cursor ->
            if (!cursor.moveToFirst()) clientTransJobNum(null)
            else clientTransJobNum(cursor.getInt(cursor.getColumnIndexOrThrow("transNum")) as Int?)
        }
    }

    internal fun clientTransJobNum(configuredTransNum: Int?): Int =
        configuredTransNum ?: 0

    fun canUseEquipment(context: Context, characterSn: Int, equipmentProfession: Int): Boolean {
        if (equipmentProfession == 0) return true
        val basicJob = basicJob(context, characterSn) ?: return false
        return basicJob == equipmentProfession
    }

    internal fun decodeIntArray(blob: ByteArray): List<Int> {
        require(blob.size >= 4 && blob.size % 4 == 0) {
            "Invalid original client integer array blob: ${blob.size} bytes"
        }
        val buffer = ByteBuffer.wrap(blob).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        require(count >= 0 && blob.size == 4 + count * 4) {
            "Invalid original client integer array header: count=$count bytes=${blob.size}"
        }
        return List(count) { buffer.int }
    }
}
