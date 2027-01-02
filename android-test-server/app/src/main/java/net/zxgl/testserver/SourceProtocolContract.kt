package net.zxgl.testserver

/**
 * Wire-schema metadata converted from ZxProtocol C# MessageBase/WriteTo methods.
 * This catalog is descriptive only; runtime handlers remain unchanged until
 * each migrated module has passed regression and device tests.
 */
internal object SourceProtocolContract {
    enum class WireType { VARINT, LENGTH_DELIMITED, FIXED64 }

    data class Field(
        val number: Int,
        val name: String,
        val wireType: WireType,
        val nestedType: String? = null,
        val repeated: Boolean = false
    )

    data class Message(
        val id: Int,
        val sourceType: String,
        val sourcePath: String,
        val fields: List<Field>
    )

    private fun v(number: Int, name: String, repeated: Boolean = false) =
        Field(number, name, WireType.VARINT, repeated = repeated)

    private fun m(number: Int, name: String, nestedType: String, repeated: Boolean = false) =
        Field(number, name, WireType.LENGTH_DELIMITED, nestedType, repeated)

    val messages: Map<Int, Message> = listOf(
        Message(30101, "CSLogin", "ZxProtocol/Messages/CSLogin.cs", listOf(
            m(1, "snId", "string"), m(2, "serverId", "string"),
            m(3, "uid", "string"), m(4, "token", "string"),
            m(5, "version", "string"), m(6, "os", "string"),
            m(7, "serviceCode", "string"), m(8, "mac", "string"),
            v(9, "seed"), m(10, "deviceId", "string"),
            m(11, "serviceId", "string"), m(12, "ip", "string"),
            m(13, "channelUid", "string"), m(14, "deviceUuid", "string"),
            m(15, "platform", "string"), m(16, "mediaid", "string"),
            m(17, "language", "string"), m(18, "udid", "string"),
            m(19, "deviceModel", "string"), m(20, "deviceSys", "string"),
            m(21, "deviceRam", "string"), v(22, "platformOS")
        )),
        Message(30102, "SCLogin", "ZxProtocol/Messages/SCLogin.cs", listOf(
            v(1, "resultCode"), m(2, "resultReason", "string"),
            v(3, "banEndTime"), v(4, "serverTime"), v(5, "timeZone")
        )),
        Message(30201, "CSCharacterQuery", "ZxProtocol/Messages/CSCharacterQuery.cs", emptyList()),
        Message(30202, "SCCharacterQuery", "ZxProtocol/Messages/SCCharacterQuery.cs", listOf(
            m(1, "characters", "DCharacter", repeated = true)
        )),
        Message(30207, "CSCharacterLogin", "ZxProtocol/Messages/CSCharacterLogin.cs", listOf(
            v(1, "id")
        )),
        Message(30208, "SCCharacterLogin", "ZxProtocol/Messages/SCCharacterLogin.cs", listOf(
            v(1, "result"), v(2, "banEndTime"), v(3, "serverTimeZone")
        )),
        Message(30020, "CSExchangeMoney", "ZxProtocol/Messages/CSExchangeMoney.cs", listOf(
            v(1, "sn"), v(2, "times"), v(3, "sequence")
        )),
        Message(30021, "SCExchangeMoney", "ZxProtocol/Messages/SCExchangeMoney.cs", listOf(
            v(1, "result"), v(2, "sequence"), v(3, "sn"), v(4, "times")
        )),
        Message(39101, "CSDepositFunds", "ZxProtocol/Messages/CSDepositFunds.cs", listOf(m(1, "funds", "DFundsData", repeated = true))),
        Message(39102, "SCDepositFunds", "ZxProtocol/Messages/SCDepositFunds.cs", listOf(m(1, "funds", "DFundsData", repeated = true), v(2, "errorCode"))),
        Message(39103, "CSWithdrawFunds", "ZxProtocol/Messages/CSWithdrawFunds.cs", listOf(m(1, "funds", "DFundsData", repeated = true))),
        Message(39104, "SCWithdrawFunds", "ZxProtocol/Messages/SCWithdrawFunds.cs", listOf(m(1, "funds", "DFundsData", repeated = true), v(2, "errorCode"))),
        Message(39105, "CSLockAccount", "ZxProtocol/Messages/CSLockAccount.cs", listOf(m(1, "password", "string"))),
        Message(39106, "SCLockAccount", "ZxProtocol/Messages/SCLockAccount.cs", listOf(v(1, "errorCode"))),
        Message(39107, "CSUnlockAccount", "ZxProtocol/Messages/CSUnlockAccount.cs", listOf(m(1, "password", "string"), v(2, "noPswThisLogin"))),
        Message(39108, "SCUnlockAccount", "ZxProtocol/Messages/SCUnlockAccount.cs", listOf(v(1, "noPswThisLogin"), v(2, "errorCode"))),
        Message(39109, "CSSecurityTradeInfo", "ZxProtocol/Messages/CSSecurityTradeInfo.cs", emptyList()),
        Message(39110, "SCSecurityTradeInfo", "ZxProtocol/Messages/SCSecurityTradeInfo.cs", listOf(m(1, "sellDepth", "DSecurityTradeData", repeated = true), m(2, "buyDepth", "DSecurityTradeData", repeated = true), v(3, "copperAmount"), v(4, "silverIngots"), v(5, "isSetPassword"), v(6, "pwdUnlocked"), v(7, "errorCode"))),
        Message(39111, "CSPendingOrder", "ZxProtocol/Messages/CSPendingOrder.cs", listOf(v(1, "amount"), v(2, "price"), v(3, "type"))),
        Message(39112, "SCPendingOrder", "ZxProtocol/Messages/SCPendingOrder.cs", listOf(v(1, "copperAmount"), v(2, "silverIngots"), v(3, "errorCode"))),
        Message(39113, "CSCancelPendingOrder", "ZxProtocol/Messages/CSCancelPendingOrder.cs", listOf(v(1, "orderId"))),
        Message(39114, "SCCancelPendingOrder", "ZxProtocol/Messages/SCCancelPendingOrder.cs", listOf(v(1, "copperAmount"), v(2, "silverIngots"), v(3, "errorCode"))),
        Message(39115, "CSRefreshPendingOrder", "ZxProtocol/Messages/CSRefreshPendingOrder.cs", emptyList()),
        Message(39116, "SCRefreshPendingOrder", "ZxProtocol/Messages/SCRefreshPendingOrder.cs", listOf(m(1, "sellDepth", "DSecurityTradeData", repeated = true), m(2, "buyDepth", "DSecurityTradeData", repeated = true), v(3, "copperAmount"), v(4, "silverIngots"), v(5, "errorCode"))),
        Message(39117, "CSQueryOrderRecord", "ZxProtocol/Messages/CSQueryOrderRecord.cs", emptyList()),
        Message(39118, "SCQueryOrderRecord", "ZxProtocol/Messages/SCQueryOrderRecord.cs", listOf(m(1, "operationRecords", "DOperationRecord", repeated = true), m(2, "dealRecords", "DDealRecord", repeated = true), v(3, "errorCode"))),
        Message(30401, "SCQueryMails", "ZxProtocol/Messages/SCQueryMails.cs", listOf(m(1, "mails", "DMailInfo", repeated = true))),
        Message(30402, "CSReadMail", "ZxProtocol/Messages/CSReadMail.cs", listOf(m(1, "ids", "packed-int64", repeated = true), v(2, "type"))),
        Message(30404, "CSPickupMailItem", "ZxProtocol/Messages/CSPickupMailItem.cs", listOf(m(1, "ids", "packed-int64", repeated = true))),
        Message(30405, "SCPickupItemMailResult", "ZxProtocol/Messages/SCPickupItemMailResult.cs", listOf(m(1, "mailsInfo", "DEndTime", repeated = true), v(2, "result"), m(3, "award", "DAward"))),
        Message(30406, "CSMailRemove", "ZxProtocol/Messages/CSMailRemove.cs", listOf(m(1, "ids", "packed-int64", repeated = true), v(2, "type"))),
        Message(30407, "SCMailRemove", "ZxProtocol/Messages/SCMailRemove.cs", listOf(m(1, "mailTypes", "DMailType", repeated = true))),
        Message(30409, "CSRedPointMail", "ZxProtocol/Messages/CSRedPointMail.cs", emptyList()),
        Message(30410, "SCRedPointMail", "ZxProtocol/Messages/SCRedPointMail.cs", listOf(v(1, "redState", repeated = true))),
        Message(31625, "CSSendUnionMail", "ZxProtocol/Messages/CSSendUnionMail.cs", listOf(m(1, "title", "string"), m(2, "content", "string"))),
        Message(31626, "SCSendUnionMail", "ZxProtocol/Messages/SCSendUnionMail.cs", listOf(v(1, "errorCode"), v(2, "mailTimes"))),
        Message(31654, "CSUnionMailList", "ZxProtocol/Messages/CSUnionMailList.cs", emptyList()),
        Message(31655, "SCUnionMailList", "ZxProtocol/Messages/SCUnionMailList.cs", listOf(m(1, "mailList", "DUnionMailInfo", repeated = true), v(2, "sendMailToday"))),
        Message(30408, "CSQueryMails", "ZxProtocol/Messages/CSQueryMails.cs", emptyList()),
        Message(30411, "SCReadMail", "ZxProtocol/Messages/SCReadMail.cs", listOf(m(1, "mailsInfo", "DEndTime", repeated = true))),
        Message(31668, "CSUnionAuctionList", "ZxProtocol/Messages/CSUnionAuctionList.cs", emptyList()),
        Message(31669, "SCUnionAuctionList", "ZxProtocol/Messages/SCUnionAuctionList.cs", listOf(m(1, "items", "DUnionAuctionItemInfo", repeated = true))),
        Message(31670, "CSUnionAuctionBid", "ZxProtocol/Messages/CSUnionAuctionBid.cs", listOf(v(1, "itemId"), v(2, "price"), v(3, "nowBidder"))),
        Message(31671, "SCUnionAuctionBid", "ZxProtocol/Messages/SCUnionAuctionBid.cs", listOf(v(1, "errorCode"), m(2, "item", "DUnionAuctionItemInfo"))),
        Message(61001, "CSMagicCast", "ZxProtocol/Messages/CSMagicCast.cs", listOf(
            v(1, "magicSn"), m(2, "magicTarget", "DMagciTarget"),
            m(3, "casterDirection", "DVector3"), v(4, "actualMagicSn"),
            v(5, "isPrepare"), m(6, "casterPosition", "DVector3")
        )),
        Message(61011, "CSCastFire", "ZxProtocol/Messages/CSCastFire.cs", listOf(
            v(1, "magicSn"), m(2, "castTarget", "DMagciTarget"),
            m(3, "casterPosition", "DVector3"), m(4, "casterDirection", "DVector3")
        )),
        Message(61012, "SCCastFire", "ZxProtocol/Messages/SCCastFire.cs", listOf(
            v(1, "id"), v(2, "magicSn"), m(3, "castTarget", "DMagciTarget"),
            m(4, "casterPosition", "DVector3")
        )),
        Message(60002, "CSSceneObjectsInView", "ZxProtocol/Messages/CSSceneObjectsInView.cs", listOf(
            v(1, "id")
        )),
        Message(60009, "CSSynchronizePosition", "ZxProtocol/Messages/CSSynchronizePosition.cs", listOf(
            m(1, "position", "DVector3"), v(2, "arg")
        )),
        Message(60102, "CSCharacterControllerMoveInput", "ZxProtocol/Messages/CSCharacterControllerMoveInput.cs", listOf(
            m(1, "curPos", "DVector3"), m(2, "velocity", "DVector3"),
            m(3, "faceDir", "DVector3"), v(4, "moveType"), Field(5, "clientTime", WireType.FIXED64)
        )),
        Message(60104, "CSCharacterControllerMoveStop", "ZxProtocol/Messages/CSCharacterControllerMoveStop.cs", listOf(
            m(1, "stopPos", "DVector3"), m(2, "faceDir", "DVector3"),
            v(3, "moveType"), Field(4, "clientTime", WireType.FIXED64)
        )),
        Message(35520, "CSFashionInlayGem", "ZxProtocol/Messages/CSFashionInlayGem.cs", listOf(v(1,"fashionSn"),v(2,"gemSn"),v(3,"luckSn"))),
        Message(35521, "SCFashionInlayGem", "ZxProtocol/Messages/SCFashionInlayGem.cs", listOf(v(1,"success"),m(2,"fashionData","DSingleFashion"))),
        Message(35522, "CSFashionDumpGem", "ZxProtocol/Messages/CSFashionDumpGem.cs", listOf(v(1,"fashionSn"),v(2,"slotIndex"),v(3,"useItemSn"))),
        Message(35523, "SCFashionDumpGem", "ZxProtocol/Messages/SCFashionDumpGem.cs", listOf(m(1,"fashionData","DSingleFashion"))),
        Message(61304, "CSChangePkmode", "ZxProtocol/Messages/CSChangePkmode.cs", listOf(
            v(1, "pkModeSelected")
        )),
        Message(61305, "SCChangePkmode", "ZxProtocol/Messages/SCChangePkmode.cs", listOf(
            v(1, "result"), v(2, "pkModeSelected")
        )),
        Message(61367, "CSChangeDirection", "ZxProtocol/Messages/CSChangeDirection.cs", listOf(
            m(1, "direction", "DVector3")
        ))
    ).associateBy { it.id }

    /** Nested data object used by SCCharacterQuery. Field numbers follow DCharacter.WriteTo. */
    val dataTypes: Map<String, List<Field>> = mapOf(
        "DSingleFashion" to listOf(v(1,"power"),m(2,"exterior","DExterior"),v(3,"gemSns",repeated=true),v(4,"worstedLevel")),
        "DExterior" to listOf(v(1,"sn")),
        "DMailInfo" to listOf(m(1, "mails", "DMail", repeated = true), v(2, "type"), v(3, "left")),
        "DMail" to listOf(v(1, "id"), m(2, "from", "string"), v(3, "state"), m(4, "title", "string"), m(5, "content", "string"), m(6, "items", "DItem", repeated = true), v(7, "date"), v(8, "mailCfgId"), m(9, "titleParams", "string", repeated = true), m(10, "contentParams", "string", repeated = true), v(11, "endTime"), v(12, "mailType")),
        "DEndTime" to listOf(v(1, "mailId"), v(2, "endTime")),
        "DMailType" to listOf(m(1, "mails", "packed-int64", repeated = true), v(2, "type")),
        "DAward" to listOf(m(1, "items", "DItem", repeated = true), m(2, "beans", "DAwardBean", repeated = true)),
        "DAwardBean" to listOf(v(1, "type"), v(2, "value")),
        "DUnionMailInfo" to listOf(v(1, "senderId"), m(2, "senderName", "string"), v(3, "timestamp"), m(4, "title", "string"), m(5, "content", "string")),
        "DUnionAuctionItemInfo" to listOf(m(1, "item", "DItem"), v(2, "inTime"), v(3, "bidder"), v(4, "price"), v(5, "bidTime")),
        "DFundsData" to listOf(v(1, "moneyType"), v(2, "moneyCount")),
        "DSecurityTradeData" to listOf(v(1, "price"), v(2, "amount")),
        "DOperationRecord" to listOf(v(1, "orderId"), v(2, "orderType"), v(3, "amount"), v(4, "price"), v(5, "status"), v(6, "happenTime")),
        "DDealRecord" to listOf(v(1, "orderId"), v(2, "orderType"), v(3, "amount"), v(4, "dealPrice"), v(5, "charges"), v(6, "dealTime")),
        "DCharacter" to listOf(
            v(1, "id"), m(2, "name", "string"),
            v(3, "characterSn"), v(4, "profession"), v(5, "level"),
            v(6, "surviveTime"), m(7, "diy", "DCharacterDiy"),
            v(8, "combatPoint"), m(9, "equips", "packed-int32", repeated = true),
            m(10, "exteriors", "DExterior", repeated = true),
            m(11, "exteriorPrioritys", "DExteriorPrioriry", repeated = true),
            m(12, "dressSelect", "DDressSelect"),
            v(14, "lastLoginTime"), v(15, "deleteOverTime"),
            m(19, "wearShowPriority", "DWearShowPriority"),
            v(20, "weaponRefineLv"), v(21, "backSkinSn"),
            v(22, "aureoleSn"), v(23, "magicTitleSn"),
            v(24, "aureoleWeaponSn"), v(25, "faceId"), v(26, "hairId"),
            m(27, "equipInfos", "DEquipInfo", repeated = true),
            v(28, "fashionVisible")
        )
    )

    fun message(id: Int): Message? = messages[id]
}
