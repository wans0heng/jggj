namespace Zx.Android.Server.App.Protocol;

/// <summary>
/// Message identifiers recovered from the original ILProject dynamic assembly.
/// This enum is the login/character-flow subset, not the full 1,559-entry registry.
/// </summary>
internal enum KnownMessageIds : uint
{
    CsLogin = 30101,
    ScLogin = 30102,
    CsAccountReconnect = 30103,
    ScAccountReconnectResult = 30104,
    ScSendQueueInfo = 30105,
    CsCancelLoginLineUp = 30106,
    CsHostingLogin = 30107,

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
    ScQueryAllHumans = 30214,
    ScKick = 30216,
    CsRandomName = 30217,
    ScRandomName = 30218,
    CsRoleLogout = 30219,
    ScRoleLogout = 30220,
    CsAccountLogout = 30221,
    ScAccountLogout = 30222,
    CsRefreshWhenDaySpan = 30223,
    ScRefreshWhenDaySpan = 30224,
    CsCharacterDeleteCancel = 30225,
    ScCharacterDeleteCancel = 30226,
    CsClientWakeUp = 30227,
    CsDownloadAward = 30228,
    ScDownloadAward = 30229,
    ScVersionChange = 30230,
    CsResetRegistrationId = 30231
}