package net.zxgl.testserver

import android.content.Context

/**
 * The cultivation-page source is ConfMartial, not ConfMagicGroup/ConfMagicUnlock.
 * Values are read verbatim from the exact original client SQLite asset.
 */
internal data class MartialDefinition(
    val sn: Int,
    val magicIds: List<Int>,
    val nameId: Int,
    val icon: String?,
    val isAuxiliary: Int,
    val transjobId: Int,
    val transjobCondition: Int,
    val groupText: Int
)

internal data class TransJobDefinition(
    val sn: Int,
    val basicJob: Int,
    val transNum: Int,
    val transLevel: Int
)

internal object MartialCultivateCatalog {
    private const val MARTIAL_ROWS = 95
    private const val TRANS_JOB_ROWS = 21
    @Volatile private var loaded = false
    private val martials = linkedMapOf<Int, MartialDefinition>()
    private val transJobs = linkedMapOf<Int, TransJobDefinition>()

    @Synchronized
    private fun load(context: Context) {
        if (loaded) return
        val parsedJobs = linkedMapOf<Int, TransJobDefinition>()
        OriginalClientConfigCatalog.query(
            context, "conf_TransJob", arrayOf("sn", "basicJob", "transNum", "transLv")
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val row = TransJobDefinition(
                    cursor.getInt(cursor.getColumnIndexOrThrow("sn")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("basicJob")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("transNum")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("transLv"))
                )
                require(row.sn > 0 && parsedJobs.put(row.sn, row) == null) {
                    "Invalid or duplicate original conf_TransJob SN=${row.sn}"
                }
            }
        }
        require(parsedJobs.size == TRANS_JOB_ROWS) {
            "Original conf_TransJob row count mismatch: ${parsedJobs.size}"
        }

        val parsedMartials = linkedMapOf<Int, MartialDefinition>()
        OriginalClientConfigCatalog.query(
            context, "conf_Martial",
            arrayOf("sn", "magicAll", "nameId", "Icon", "isAuxiliary",
                "transjobId", "transjobCondition", "groupText")
        ).use { cursor ->
            val columns = listOf("sn", "magicAll", "nameId", "Icon", "isAuxiliary",
                "transjobId", "transjobCondition", "groupText")
                .associateWith { cursor.getColumnIndexOrThrow(it) }
            while (cursor.moveToNext()) {
                val sn = cursor.getInt(columns.getValue("sn"))
                val blob = cursor.getBlob(columns.getValue("magicAll"))
                val ids = MagicMartialCatalog.decodeIntArray(blob, "conf_Martial.magicAll SN=$sn")
                val row = MartialDefinition(
                    sn = sn,
                    magicIds = ids,
                    nameId = cursor.getInt(columns.getValue("nameId")),
                    icon = if (cursor.isNull(columns.getValue("Icon"))) null else cursor.getString(columns.getValue("Icon")),
                    isAuxiliary = cursor.getInt(columns.getValue("isAuxiliary")),
                    transjobId = cursor.getInt(columns.getValue("transjobId")),
                    transjobCondition = cursor.getInt(columns.getValue("transjobCondition")),
                    groupText = cursor.getInt(columns.getValue("groupText"))
                )
                require(sn > 0 && ids.isNotEmpty() && row.transjobId >= 0 &&
                    parsedMartials.put(sn, row) == null) {
                    "Invalid or duplicate original conf_Martial SN=$sn"
                }
            }
        }
        require(parsedMartials.size == MARTIAL_ROWS) {
            "Original conf_Martial row count mismatch: ${parsedMartials.size}"
        }
        transJobs.putAll(parsedJobs)
        martials.putAll(parsedMartials)
        loaded = true
    }

    fun rows(context: Context): List<MartialDefinition> {
        load(context)
        return martials.values.toList()
    }

    fun transJob(context: Context, sn: Int): TransJobDefinition? {
        load(context)
        return transJobs[sn]
    }

    /**
     * Mirrors the verified client IL: lookup transjobId, retry transjobId+1
     * only when absent, then compare ConfTransJob.basicJob to HeroMod.ClassSn.
     * No guessed class offset and no server-invented unlock filtering is applied.
     */
    fun visibleForClass(context: Context, classSn: Int): List<MartialDefinition> {
        load(context)
        return martials.values.filter { martial ->
            val job = transJobs[martial.transjobId] ?: transJobs[martial.transjobId + 1]
            job != null && job.basicJob == classSn
        }
    }
}
