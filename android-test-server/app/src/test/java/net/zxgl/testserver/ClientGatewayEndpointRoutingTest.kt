package net.zxgl.testserver

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClientGatewayEndpointRoutingTest {
    @Test
    fun acceptsServerListAliasesAtConfiguredGameBaseUrl() {
        listOf(
            "/game/getARecommendServer",
            "/game/recommendServerList",
            "/game/selectServerList",
            "/game/test/getARecommendServer",
            "/game/test/recommendServerList",
            "/game/test/selectServerList"
        ).forEach { path ->
            assertTrue("$path must be routed to the local server catalog", ClientGatewayProtocol.handles(path))
        }
    }

    @Test
    fun acceptsPatchedShortGatewayAliases() {
        listOf("/getARecommendServer", "/recommendServerList", "/selectServerList").forEach { path ->
            assertTrue("$path must be routed locally", ClientGatewayProtocol.handles(path))
        }
    }

    @Test
    fun doesNotClaimUnrelatedPaths() {
        listOf("/game/unknown", "/original-cdn/recommendServerList", "/game/test/unknown").forEach { path ->
            assertFalse("$path must not be handled as a local catalog endpoint", ClientGatewayProtocol.handles(path))
        }
    }
}
