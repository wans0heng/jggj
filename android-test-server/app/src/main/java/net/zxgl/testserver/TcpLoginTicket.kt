package net.zxgl.testserver

/**
 * Bridges the web-issued bearer ticket into CSLogin field 4. The expected UID
 * comes from field 3, but is only accepted when the ticket's account binding
 * matches it. The resolver atomically consumes the ticket for one TCP login.
 */
internal object TcpLoginTicket {
    fun authenticate(
        identity: CSLoginIdentity,
        nowMillis: Long,
        consume: (tokenDigest: String, expectedUid: String, nowMillis: Long) -> GameDatabase.Account?
    ): GameDatabase.Account? {
        if (identity.uid.isBlank() || identity.uid == "guest") return null
        val digest = WebAccountAuth.digestPresentedTicket(identity.token) ?: return null
        return consume(digest, identity.uid, nowMillis)
            ?.takeIf { it.uid == identity.uid }
    }
}
