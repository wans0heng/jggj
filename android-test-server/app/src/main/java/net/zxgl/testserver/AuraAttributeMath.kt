package net.zxgl.testserver

/** Applies source-mapped Aura effects to the same attribute snapshot used by combat/UI. */
internal object AuraAttributeMath {
    private val fixedAttributeToBase = mapOf(71 to 70, 91 to 90)
    private val percentAttributeToBase = mapOf(72 to 70, 92 to 90)
    private const val PERCENT_SCALE = 10_000f

    fun apply(base: List<Pair<Int, Float?>>, active: List<AuraConsumableCatalog.Rule>): List<Pair<Int, Float?>> {
        if (active.isEmpty()) return base
        val result = linkedMapOf<Int, Float?>().apply { base.forEach { (key, value) -> put(key, value) } }
        val fixed = linkedMapOf<Int, Float>()
        val percent = linkedMapOf<Int, Float>()
        active.forEach { rule ->
            fixedAttributeToBase[rule.effectAttribute1]?.let { key -> fixed[key] = (fixed[key] ?: 0f) + rule.effectValue1 }
            percentAttributeToBase[rule.effectAttribute1]?.let { key -> percent[key] = (percent[key] ?: 0f) + rule.effectValue1 }
            fixedAttributeToBase[rule.effectAttribute2]?.let { key -> fixed[key] = (fixed[key] ?: 0f) + rule.effectValue2 }
            percentAttributeToBase[rule.effectAttribute2]?.let { key -> percent[key] = (percent[key] ?: 0f) + rule.effectValue2 }
        }
        (fixed.keys + percent.keys).forEach { key ->
            val original = result[key] ?: 0f
            result[key] = original * (1f + (percent[key] ?: 0f) / PERCENT_SCALE) + (fixed[key] ?: 0f)
        }
        return result.entries.map { it.key to it.value }
    }

    fun applyToValue(baseValue: Float, attributeKey: Int, active: List<AuraConsumableCatalog.Rule>): Float {
        if (active.isEmpty()) return baseValue
        var fixed = 0f
        var percent = 0f
        active.forEach { rule ->
            if (fixedAttributeToBase[rule.effectAttribute1] == attributeKey) fixed += rule.effectValue1
            if (percentAttributeToBase[rule.effectAttribute1] == attributeKey) percent += rule.effectValue1
            if (fixedAttributeToBase[rule.effectAttribute2] == attributeKey) fixed += rule.effectValue2
            if (percentAttributeToBase[rule.effectAttribute2] == attributeKey) percent += rule.effectValue2
        }
        return baseValue * (1f + percent / PERCENT_SCALE) + fixed
    }
}
