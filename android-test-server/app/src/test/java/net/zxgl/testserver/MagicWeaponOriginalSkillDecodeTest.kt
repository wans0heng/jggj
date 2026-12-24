package net.zxgl.testserver

import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Test

class MagicWeaponOriginalSkillDecodeTest {
    @Test fun decodesEveryLittleEndianIntrinsicSkillAndLevelInOrder() {
        fun encoded(vararg values: Int): ByteArray = ByteBuffer
            .allocate(4 + values.size * 4)
            .order(ByteOrder.LITTLE_ENDIAN)
            .putInt(values.size)
            .apply { values.forEach(::putInt) }
            .array()

        val skills = MagicWeaponEnergyCatalog.decodeConfigIntArray(
            encoded(100001, 100002, 100003), "exSkill", 70013111
        )
        val levels = MagicWeaponEnergyCatalog.decodeConfigIntArray(
            encoded(1, 2, 3), "exSkillLevel", 70013111
        )

        assertEquals(listOf(100001, 100002, 100003), skills)
        assertEquals(listOf(1, 2, 3), levels)
        assertEquals(skills.size, levels.size)
    }
}
