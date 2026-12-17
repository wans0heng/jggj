namespace Zx.Android.Server.App.Protocol;

/// <summary>
/// Message identifiers explicitly recovered from the original client.
/// This is a verified subset, not the complete InitAllMsgType registry.
/// </summary>
internal enum KnownMessageIds : uint
{
    CsLogin = 30101,
    ScLogin = 30102,
    CsAccountReconnect = 30103,
    ScAccountReconnectResult = 30104,
    ScSendQueueInfo = 30105,
    CsCancelLoginLineUp = 30106,

    CsCharacterQuery = 30201,
    ScCharacterQuery = 30202,
    CsCharacterCreate = 30203,
    ScCharacterCreate = 30204,
    CsCharacterDelete = 30205,
    ScCharacterDelete = 30206,
    CsCharacterLogin = 30207,
    ScCharacterLogin = 30208,
    ScInitRoleBaseData = 30209,
    ScInitRoleDetailData = 30210,
    ScKick = 30216
}