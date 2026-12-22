package net.zxgl.testserver

import android.content.Context

/** Resolves Aura effect attribute IDs from the same original conf_Attribute table as titles. */
internal object AuraAttributeMath {
    internal data class SourceMappings(
        val fixed: Map<Int, Int>,
        val percent: Map<Int, Int>
    )

    fun sourceMappings(context: Context): SourceMappings {
        val fixed = linkedMapOf<Int, Int>()
        val percent = linkedMapOf<Int, Int>()
        OriginalClientConfigCatalog.query(
            context, "conf_Attribute", arrayOf("sn", "valueId", "percentId")
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val baseKey = cursor.getInt(0)
                val fixedId = cursor.getInt(1)
                val percentId = cursor.getInt(2)
                if (fixedId > 0) fixed[fixedId] = baseKey
                if (percentId > 0) percent[percentId] = baseKey
            }
        }
        return SourceMappings(fixed, percent)
    }

    fun apply(
        base: List<Pair<Int, Float?>>,
        active: List<AuraConsumableCatalog.Rule>,
        mappings: SourceMappings
    ): List<Pair<Int, Float?>> {
        if (active.isEmpty()) return base
        val result = linkedMapOf<Int, Float?>().apply { base.forEach { (key, value) -> put(key, value) } }
        val fixed = linkedMapOf<Int, Float>()
        val percent = linkedMapOf<Int, Float>()
        active.forEach { rule ->
            mappings.fixed[rule.effectAttribute1]?.let { key ->
                fixed[key] = (fixed[key] ?: 0f) + rule.effectValue1
            }
            mappings.percent[rule.effectAttribute1]?.let { key ->
                percent[key] = (percent[key] ?: 0f) + rule.effectValue1
            }
            mappings.fixed[rule.effectAttribute2]?.let { key ->
                fixed[key] = (fixed[key] ?: 0f) + rule.effectValue2
            }
            mappings.percent[rule.effectAttribute2]?.let { key ->
                percent[key] = (percent[key] ?: 0f) + rule.effectValue2
            }
        }
        (fixed.keys + percent.keys).forEach { key ->
            val original = result[key] ?: 0f
            result[key] = original * (1f + (percent[key] ?: 0f) / PERCENT_SCALE) +
                (fixed[key] ?: 0f)
        }
        return result.entries.map { it.key to it.value }
    }

    fun applyToValue(
        baseValue: Float,
        attributeKey: Int,
        active: List<AuraConsumableCatalog.Rule>,
        mappings: SourceMappings
    ): Float {
        if (active.isEmpty()) return baseValue
        var fixed = 0f
        var percent = 0f
        active.forEach { rule ->
            if (mappings.fixed[rule.effectAttribute1] == attributeKey) fixed += rule.effectValue1
            if (mappings.percent[rule.effectAttribute1] == attributeKey) percent += rule.effectValue1
            if (mappings.fixed[rule.effectAttribute2] == attributeKey) fixed += rule.effectValue2
            if (mappings.percent[rule.effectAttribute2] == attributeKey) percent += rule.effectValue2
        }
        return baseValue * (1f + percent / PERCENT_SCALE) + fixed
    }

    private const val PERCENT_SCALE = 10_000f
}
