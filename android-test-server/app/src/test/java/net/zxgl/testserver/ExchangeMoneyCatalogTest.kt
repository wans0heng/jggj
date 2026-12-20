package net.zxgl.testserver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExchangeMoneyCatalogTest {
    @Test fun parsesSourceExchangeRule() {
        val rules = ExchangeMoneyCatalog.parse(
            "# sn\texchange\tneed\tmultiple\n1\t1101\t1102\t1\n"
        )
        assertEquals(ExchangeMoneyRule(1, 1101, 1102, 1), rules[1])
        assertNull(rules[2])
    }

    @Test fun rejectsInvalidCurrencyOrMultiplier() {
        val rules = ExchangeMoneyCatalog.parse(
            "# sn\texchange\tneed\tmultiple\n" +
                "1\t0\t1102\t1\n2\t1101\t1102\t0\n3\t1101\t1102\t2\n"
        )
        assertEquals(1, rules.size)
        assertEquals(2, rules.getValue(3).multiple)
    }
}
