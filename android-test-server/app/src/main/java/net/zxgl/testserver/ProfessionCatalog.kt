package net.zxgl.testserver

import android.content.Context

/**
 * Runtime projection of conf_TransJob.tsv.
 *
 * Role profession values are trans-job SNs (for example 1001), while
 * equipment.tsv profession restrictions are basic-job IDs (for example 1).
 * Unknown trans-job SNs intentionally return null so callers cannot
 * accidentally bypass a class restriction.
 */
internal object ProfessionCatalog {
    @Volatile private var loaded = false
    private val basicJobByTransJobSn = mutableMapOf<Int, Int>()

    @Synchronized
    private fun load(context: Context) {
        if (loaded) return
        context.applicationContext.assets
            .open("data/trans_job_basic.tsv")
            .bufferedReader(Charsets.UTF_8)
            .useLines { lines ->
                lines.drop(1).forEach { line ->
                    val fields = line.split('\t')
                    if (fields.size >= 2) {
                        val transJobSn = fields[0].toIntOrNull()
                        val basicJob = fields[1].toIntOrNull()
                        if (transJobSn != null && basicJob != null) {
                            basicJobByTransJobSn[transJobSn] = basicJob
                        }
                    }
                }
            }
        loaded = true
    }

    fun basicJob(context: Context, transJobSn: Int): Int? {
        load(context)
        return basicJobByTransJobSn[transJobSn]
            ?.takeIf { it > 0 }
    }

    fun canUseEquipment(context: Context, transJobSn: Int, equipmentProfession: Int): Boolean {
        if (equipmentProfession == 0) return true
        val basicJob = basicJob(context, transJobSn) ?: return false
        return basicJob == equipmentProfession
    }
}
