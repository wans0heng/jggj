# Original client movement-symbol scan

This is symbol discovery only; a candidate name does not prove runtime joystick transmission.

## Exact movement sync type declarations

492547: 	// RVA: 0x1D8FB88 Offset: 0x1D8FB88 VA: 0x1D8FB88
492548: 	public void .ctor() { }
492549: }
492550: 
492551: // Namespace: 
492552: private struct GOEEntityMoveToSync.MoveSyncPacket : IComparable<GOEEntityMoveToSync.MoveSyncPacket>, IEquatable<GOEEntityMoveToSync.MoveSyncPacket> // TypeDefIndex: 8613
492553: {
492554: 	// Fields
492555: 	public readonly Vector3 Pos; // 0x0
492556: 	public readonly Vector3 Velocity; // 0xC
492557: 	public readonly Vector3 FaceDir; // 0x18
492558: 	public readonly int MoveType; // 0x24
492559: 	public readonly double Timestamp; // 0x28
492560: 	public readonly bool IsStop; // 0x30
492561: 	public readonly int PathId; // 0x34
492562: 	public readonly int Id; // 0x38
492563: 	private static int NextId; // 0x0
492564: 	public static readonly GOEEntityMoveToSync.MoveSyncPacket Null; // 0x8
492565: 
492566: 	// Methods
492567: 
492568: 	// RVA: 0x182D74C Offset: 0x182D74C VA: 0x182D74C
492569: 	public void .ctor(Vector3 pos, Vector3 velocity, Vector3 faceDir, int moveType, double timestamp, bool isStop, int pathId) { }
492570: 
492571: 	// RVA: 0x182D84C Offset: 0x182D84C VA: 0x182D84C
492572: 	private void .ctor(double timestamp) { }
492573: 
492574: 	// RVA: 0x182D870 Offset: 0x182D870 VA: 0x182D870 Slot: 4
492575: 	public int CompareTo(GOEEntityMoveToSync.MoveSyncPacket other) { }
492576: 
492577: 	// RVA: 0x182D8D0 Offset: 0x182D8D0 VA: 0x182D8D0 Slot: 5
492578: 	public bool Equals(GOEEntityMoveToSync.MoveSyncPacket other) { }
492579: 
492580: 	// RVA: 0x182D8E4 Offset: 0x182D8E4 VA: 0x182D8E4 Slot: 0
492581: 	public override bool Equals(object obj) { }
492582: 
492583: 	// RVA: 0x182D968 Offset: 0x182D968 VA: 0x182D968 Slot: 2
492584: 	public override int GetHashCode() { }
492585: 
492586: 	// RVA: 0x182D994 Offset: 0x182D994 VA: 0x182D994
492587: 	public static bool op_Equality(GOEEntityMoveToSync.MoveSyncPacket left, GOEEntityMoveToSync.MoveSyncPacket right) { }
492588: 
492589: 	// RVA: 0x182D9A8 Offset: 0x182D9A8 VA: 0x182D9A8
492590: 	public static bool op_Inequality(GOEEntityMoveToSync.MoveSyncPacket left, GOEEntityMoveToSync.MoveSyncPacket right) { }
492591: 
492592: 	// RVA: 0x182DA20 Offset: 0x182DA20 VA: 0x182DA20
492593: 	public static GOEEntityMoveToSync.MoveSyncPacket CreateUpperBound(double timestamp) { }
492594: 
492595: 	// RVA: 0x182DA44 Offset: 0x182DA44 VA: 0x182DA44
492596: 	private static void .cctor() { }
492597: }
492598: 
492599: // Namespace: 
492600: private class GOEEntityMoveToSync.MoveSyncPacketBuffer // TypeDefIndex: 8614
492601: {
492602: 	// Fields
492603: 	private SortedSet<GOEEntityMoveToSync.MoveSyncPacket> mQueue; // 0x10
492604: 
492605: 	// Properties
492606: 	public int Count { get; }
492607: 
492608: 	// Methods
492609: 
492610: 	// RVA: 0x182DA48 Offset: 0x182DA48 VA: 0x182DA48
492611: 	public void Enqueue(GOEEntityMoveToSync.MoveSyncPacket item) { }
492612: 
492613: 	// RVA: 0x182DAD8 Offset: 0x182DAD8 VA: 0x182DAD8
492614: 	public bool TryPeekFirst(out GOEEntityMoveToSync.MoveSyncPacket item) { }
492615: 
492616: 	// RVA: 0x182DBE4 Offset: 0x182DBE4 VA: 0x182DBE4
492617: 	public bool TryGetFloor(double timestamp, out GOEEntityMoveToSync.MoveSyncPacket item) { }
492618: 
492619: 	// RVA: 0x182DE30 Offset: 0x182DE30 VA: 0x182DE30
492620: 	public bool TryPeekLast(out GOEEntityMoveToSync.MoveSyncPacket item) { }
492621: 
492622: 	// RVA: 0x182DF3C Offset: 0x182DF3C VA: 0x182DF3C
492623: 	public bool TryDequeue(out GOEEntityMoveToSync.MoveSyncPacket item) { }
492624: 
492625: 	// RVA: 0x182DFE8 Offset: 0x182DFE8 VA: 0x182DFE8
492626: 	public void Clear() { }
492627: 
492628: 	// RVA: 0x182E00C Offset: 0x182E00C VA: 0x182E00C
492629: 	public int get_Count() { }
492630: 
492631: 	// RVA: 0x182E060 Offset: 0x182E060 VA: 0x182E060
492632: 	public void .ctor() { }
492633: }
492634: 
492635: // Namespace: GOEngine.Implement
492636: public class GOEEntityMoveToSync : GOEEntityComponent // TypeDefIndex: 8615
492637: {
492638: 	// Fields
492639: 	private bool mIsMoving; // 0x21
492640: 	private bool mIsJumpAction; // 0x22
492641: 	private bool mIsYuKong; // 0x23
492642: 	private bool mIsMoveAirborne; // 0x24
492643: 	private int mAirborneSeq; // 0x28
492644: 	private Vector3 mLogicPos; // 0x2C
492645: 	private double mLastUpdateLogicPosTime; // 0x38
492646: 	private double mLastUpdateRenderPosTime; // 0x40
492647: 	private double mLastDequeuePacketTime; // 0x48
492648: 	private double mLastDequeueMovePacketTime; // 0x50
492649: 	private double mLastPacketTimestamp; // 0x58
492650: 	private double mPlaybackSpeed; // 0x60
492651: 	private Nullable<Vector3> mFaceDirection; // 0x68
---
492595: 	// RVA: 0x182DA44 Offset: 0x182DA44 VA: 0x182DA44
492596: 	private static void .cctor() { }
492597: }
492598: 
492599: // Namespace: 
492600: private class GOEEntityMoveToSync.MoveSyncPacketBuffer // TypeDefIndex: 8614
492601: {
492602: 	// Fields
492603: 	private SortedSet<GOEEntityMoveToSync.MoveSyncPacket> mQueue; // 0x10
492604: 
492605: 	// Properties
492606: 	public int Count { get; }
492607: 
492608: 	// Methods
492609: 
492610: 	// RVA: 0x182DA48 Offset: 0x182DA48 VA: 0x182DA48
492611: 	public void Enqueue(GOEEntityMoveToSync.MoveSyncPacket item) { }
492612: 
492613: 	// RVA: 0x182DAD8 Offset: 0x182DAD8 VA: 0x182DAD8
492614: 	public bool TryPeekFirst(out GOEEntityMoveToSync.MoveSyncPacket item) { }
492615: 
492616: 	// RVA: 0x182DBE4 Offset: 0x182DBE4 VA: 0x182DBE4
492617: 	public bool TryGetFloor(double timestamp, out GOEEntityMoveToSync.MoveSyncPacket item) { }
492618: 
492619: 	// RVA: 0x182DE30 Offset: 0x182DE30 VA: 0x182DE30
492620: 	public bool TryPeekLast(out GOEEntityMoveToSync.MoveSyncPacket item) { }
492621: 
492622: 	// RVA: 0x182DF3C Offset: 0x182DF3C VA: 0x182DF3C
492623: 	public bool TryDequeue(out GOEEntityMoveToSync.MoveSyncPacket item) { }
492624: 
492625: 	// RVA: 0x182DFE8 Offset: 0x182DFE8 VA: 0x182DFE8
492626: 	public void Clear() { }
492627: 
492628: 	// RVA: 0x182E00C Offset: 0x182E00C VA: 0x182E00C
492629: 	public int get_Count() { }
492630: 
492631: 	// RVA: 0x182E060 Offset: 0x182E060 VA: 0x182E060
492632: 	public void .ctor() { }
492633: }
492634: 
492635: // Namespace: GOEngine.Implement
492636: public class GOEEntityMoveToSync : GOEEntityComponent // TypeDefIndex: 8615
492637: {
492638: 	// Fields
492639: 	private bool mIsMoving; // 0x21
492640: 	private bool mIsJumpAction; // 0x22
492641: 	private bool mIsYuKong; // 0x23
492642: 	private bool mIsMoveAirborne; // 0x24
492643: 	private int mAirborneSeq; // 0x28
492644: 	private Vector3 mLogicPos; // 0x2C
492645: 	private double mLastUpdateLogicPosTime; // 0x38
492646: 	private double mLastUpdateRenderPosTime; // 0x40
492647: 	private double mLastDequeuePacketTime; // 0x48
492648: 	private double mLastDequeueMovePacketTime; // 0x50
492649: 	private double mLastPacketTimestamp; // 0x58
492650: 	private double mPlaybackSpeed; // 0x60
492651: 	private Nullable<Vector3> mFaceDirection; // 0x68
492652: 	private float mCorrectionTime; // 0x78
492653: 	private float mCorrectionDuration; // 0x7C
492654: 	private Vector3 mCorrectionTarget; // 0x80
492655: 	private Action mOnCorrectionFinished; // 0x90
492656: 	private GOEEntityMoveToSync.MoveSyncPacket mPacket; // 0x98
492657: 	private Nullable<float> mVerticalVelocity; // 0xD8
492658: 	private Action mNextFrameAction; // 0xE0
492659: 	private GOEEntityMoveToSync.MoveSyncPacketBuffer mBuffer; // 0xE8
492660: 	private double mNetworkDelayCompensation; // 0xF0
492661: 	private float mStopDistanceTolerance; // 0xF8
492662: 	private float mStopHightTolerance; // 0xFC
492663: 	private const float StopDistanceToleranceMin = 0.25;
492664: 	private const float StopDistanceToleranceMax = 1.25;
492665: 	private const float StopHeightToleranceMin = 0.05;
492666: 	private const float StopHeightToleranceMax = 0.25;
492667: 	private const float RobotStopHightTolerance = 2;
492668: 	private const float MaxExtrapolationTimeSeconds = 0.45000002;
492669: 	private const double LagThreshold = 0.4;
492670: 	private const double MaxPlaybackSpeedMultiplier = 2;
492671: 	private static int NextPathId; // 0x0
492672: 
492673: 	// Properties
492674: 	public GOEActorEntity MoveProxyActor { get; }
492675: 	public bool IsMoving { get; }
492676: 	public bool IsAirborne { get; }
492677: 	public bool IsFalling { get; }
492678: 	public bool IsJump { get; }
492679: 	public bool IsYuKong { get; }
492680: 	public int AirborneSeq { get; }
492681: 	public Nullable<Vector3> FaceDirection { get; }
492682: 	private double RenderTimestamp { get; }
492683: 
492684: 	// Methods
492685: 
492686: 	// RVA: 0x1D8FB90 Offset: 0x1D8FB90 VA: 0x1D8FB90
492687: 	public GOEActorEntity get_MoveProxyActor() { }
492688: 
492689: 	// RVA: 0x1D8FBD4 Offset: 0x1D8FBD4 VA: 0x1D8FBD4
492690: 	public bool get_IsMoving() { }
492691: 
492692: 	// RVA: 0x1D8FBDC Offset: 0x1D8FBDC VA: 0x1D8FBDC
492693: 	public bool get_IsAirborne() { }
492694: 
492695: 	// RVA: 0x1D8FBFC Offset: 0x1D8FBFC VA: 0x1D8FBFC
492696: 	public bool get_IsFalling() { }
492697: 
492698: 	// RVA: 0x1D8FC04 Offset: 0x1D8FC04 VA: 0x1D8FC04
492699: 	public bool get_IsJump() { }
---
492631: 	// RVA: 0x182E060 Offset: 0x182E060 VA: 0x182E060
492632: 	public void .ctor() { }
492633: }
492634: 
492635: // Namespace: GOEngine.Implement
492636: public class GOEEntityMoveToSync : GOEEntityComponent // TypeDefIndex: 8615
492637: {
492638: 	// Fields
492639: 	private bool mIsMoving; // 0x21
492640: 	private bool mIsJumpAction; // 0x22
492641: 	private bool mIsYuKong; // 0x23
492642: 	private bool mIsMoveAirborne; // 0x24
492643: 	private int mAirborneSeq; // 0x28
492644: 	private Vector3 mLogicPos; // 0x2C
492645: 	private double mLastUpdateLogicPosTime; // 0x38
492646: 	private double mLastUpdateRenderPosTime; // 0x40
492647: 	private double mLastDequeuePacketTime; // 0x48
492648: 	private double mLastDequeueMovePacketTime; // 0x50
492649: 	private double mLastPacketTimestamp; // 0x58
492650: 	private double mPlaybackSpeed; // 0x60
492651: 	private Nullable<Vector3> mFaceDirection; // 0x68
492652: 	private float mCorrectionTime; // 0x78
492653: 	private float mCorrectionDuration; // 0x7C
492654: 	private Vector3 mCorrectionTarget; // 0x80
492655: 	private Action mOnCorrectionFinished; // 0x90
492656: 	private GOEEntityMoveToSync.MoveSyncPacket mPacket; // 0x98
492657: 	private Nullable<float> mVerticalVelocity; // 0xD8
492658: 	private Action mNextFrameAction; // 0xE0
492659: 	private GOEEntityMoveToSync.MoveSyncPacketBuffer mBuffer; // 0xE8
492660: 	private double mNetworkDelayCompensation; // 0xF0
492661: 	private float mStopDistanceTolerance; // 0xF8
492662: 	private float mStopHightTolerance; // 0xFC
492663: 	private const float StopDistanceToleranceMin = 0.25;
492664: 	private const float StopDistanceToleranceMax = 1.25;
492665: 	private const float StopHeightToleranceMin = 0.05;
492666: 	private const float StopHeightToleranceMax = 0.25;
492667: 	private const float RobotStopHightTolerance = 2;
492668: 	private const float MaxExtrapolationTimeSeconds = 0.45000002;
492669: 	private const double LagThreshold = 0.4;
492670: 	private const double MaxPlaybackSpeedMultiplier = 2;
492671: 	private static int NextPathId; // 0x0
492672: 
492673: 	// Properties
492674: 	public GOEActorEntity MoveProxyActor { get; }
492675: 	public bool IsMoving { get; }
492676: 	public bool IsAirborne { get; }
492677: 	public bool IsFalling { get; }
492678: 	public bool IsJump { get; }
492679: 	public bool IsYuKong { get; }
492680: 	public int AirborneSeq { get; }
492681: 	public Nullable<Vector3> FaceDirection { get; }
492682: 	private double RenderTimestamp { get; }
492683: 
492684: 	// Methods
492685: 
492686: 	// RVA: 0x1D8FB90 Offset: 0x1D8FB90 VA: 0x1D8FB90
492687: 	public GOEActorEntity get_MoveProxyActor() { }
492688: 
492689: 	// RVA: 0x1D8FBD4 Offset: 0x1D8FBD4 VA: 0x1D8FBD4
492690: 	public bool get_IsMoving() { }
492691: 
492692: 	// RVA: 0x1D8FBDC Offset: 0x1D8FBDC VA: 0x1D8FBDC
492693: 	public bool get_IsAirborne() { }
492694: 
492695: 	// RVA: 0x1D8FBFC Offset: 0x1D8FBFC VA: 0x1D8FBFC
492696: 	public bool get_IsFalling() { }
492697: 
492698: 	// RVA: 0x1D8FC04 Offset: 0x1D8FC04 VA: 0x1D8FC04
492699: 	public bool get_IsJump() { }
492700: 
492701: 	// RVA: 0x1D8FC0C Offset: 0x1D8FC0C VA: 0x1D8FC0C
492702: 	public bool get_IsYuKong() { }
492703: 
492704: 	// RVA: 0x1D8FC14 Offset: 0x1D8FC14 VA: 0x1D8FC14
492705: 	public int get_AirborneSeq() { }
492706: 
492707: 	// RVA: 0x1D8FC1C Offset: 0x1D8FC1C VA: 0x1D8FC1C
492708: 	public Nullable<Vector3> get_FaceDirection() { }
492709: 
492710: 	// RVA: 0x1D8FC28 Offset: 0x1D8FC28 VA: 0x1D8FC28
492711: 	private void ResetJumpData() { }
492712: 
492713: 	// RVA: 0x1D8FC38 Offset: 0x1D8FC38 VA: 0x1D8FC38
492714: 	private void ResetCommonData() { }
492715: 
492716: 	// RVA: 0x1D8FC40 Offset: 0x1D8FC40 VA: 0x1D8FC40
492717: 	private void ResetCorrectionData() { }
492718: 
492719: 	// RVA: 0x1D8FC7C Offset: 0x1D8FC7C VA: 0x1D8FC7C
492720: 	private void ResetMoveData() { }
492721: 
492722: 	// RVA: 0x1D8FD24 Offset: 0x1D8FD24 VA: 0x1D8FD24
492723: 	private void ResetAll() { }
492724: 
492725: 	// RVA: 0x1D8FD84 Offset: 0x1D8FD84 VA: 0x1D8FD84 Slot: 5
492726: 	internal override void Update() { }
492727: 
492728: 	// RVA: 0x1D90154 Offset: 0x1D90154 VA: 0x1D90154
492729: 	private void HandleBufferLag(double now) { }
492730: 
492731: 	// RVA: 0x1D8FF74 Offset: 0x1D8FF74 VA: 0x1D8FF74
492732: 	private void InvokeNextFrameAction() { }
492733: 
492734: 	// RVA: 0x1D90010 Offset: 0x1D90010 VA: 0x1D90010
492735: 	private void UpdateCorrection(double now) { }
---
## Focused GOEEntityMoveToSync / MoveSyncPacket evidence

4481: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<CurveMeshBuilder.CurveSegment2D>
4482: 	|
4483: 	|-RVA: 0xD71500 Offset: 0xD71500 VA: 0xD71500
4484: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<DeepReflection.PathStep>
4485: 	|
4486: 	|-RVA: 0xD71514 Offset: 0xD71514 VA: 0xD71514
4487: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<FormatterLocator.FormatterInfo>
4488: 	|
4489: 	|-RVA: 0xD71528 Offset: 0xD71528 VA: 0xD71528
4490: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<FormatterLocator.FormatterLocatorInfo>
4491: 	|
4492: 	|-RVA: 0xD7153C Offset: 0xD7153C VA: 0xD7153C
4493: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<GOEEntityMoveToSync.MoveSyncPacket>
4494: 	|
4495: 	|-RVA: 0xD71550 Offset: 0xD71550 VA: 0xD71550
4496: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<GameClientLog.LogInfo>
4497: 	|
4498: 	|-RVA: 0xD71564 Offset: 0xD71564 VA: 0xD71564
4499: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<LodDisUpdater.LodCheckResult>
4500: 	|
4501: 	|-RVA: 0xD71578 Offset: 0xD71578 VA: 0xD71578
4502: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<LookAtController.LookLimitedData>
4503: 	|
4504: 	|-RVA: 0xD7158C Offset: 0xD7158C VA: 0xD7158C
4505: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<ParticleSystem.Particle>
4506: 	|
4507: 	|-RVA: 0xD715A0 Offset: 0xD715A0 VA: 0xD715A0
4508: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<RenderGraphDebugData.PassDebugData>
4509: 	|
4510: 	|-RVA: 0xD715B4 Offset: 0xD715B4 VA: 0xD715B4
4511: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<RenderGraphDebugData.ResourceDebugData>
4512: 	|
4513: 	|-RVA: 0xD715C8 Offset: 0xD715C8 VA: 0xD715C8
4514: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<ShadowUtility.Edge>
4515: 	|
4516: 	|-RVA: 0xD715DC Offset: 0xD715DC VA: 0xD715DC
4517: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<TexturePacker_JsonArray.Frame>
4518: 	|
4519: 	|-RVA: 0xD715F0 Offset: 0xD715F0 VA: 0xD715F0
4520: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<TimeNotificationBehaviour.NotificationEntry>
4521: 	|
4522: 	|-RVA: 0xD71604 Offset: 0xD71604 VA: 0xD71604
4523: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<UnitySynchronizationContext.WorkRequest>
4524: 	|
4525: 	|-RVA: 0xD71618 Offset: 0xD71618 VA: 0xD71618
4526: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<XmlSchemaObjectTable.XmlSchemaObjectEntry>
4527: 	|
4528: 	|-RVA: 0xD7162C Offset: 0xD7162C VA: 0xD7162C
4529: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<AutoExposureRenderer.Renderer.BufferData>
4530: 	|
4531: 	|-RVA: 0xD71640 Offset: 0xD71640 VA: 0xD71640
4532: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<InstructionList.DebugView.InstructionView>
4533: 	|
4534: 	|-RVA: 0xD71654 Offset: 0xD71654 VA: 0xD71654
4535: 	|-ThrowHelper.IfNullAndNullsAreIllegalThenThrow<TargetPositionCache.CacheCurve.Item>
4536: 	|
4537: 	|-RVA: 0xD71668 Offset: 0xD71668 VA: 0xD71668
---
6901: 	|-Array.InternalEnumerator<ExtensionRegistry.ExtensionIntPair>..ctor
6902: 	|
6903: 	|-RVA: 0xCD8C20 Offset: 0xCD8C20 VA: 0xCD8C20
6904: 	|-Array.InternalEnumerator<FastDepthOfFieldRenderer.LayerDef>..ctor
6905: 	|
6906: 	|-RVA: 0xCD8E88 Offset: 0xCD8E88 VA: 0xCD8E88
6907: 	|-Array.InternalEnumerator<FormatterLocator.FormatterInfo>..ctor
6908: 	|
6909: 	|-RVA: 0xCD90EC Offset: 0xCD90EC VA: 0xCD90EC
6910: 	|-Array.InternalEnumerator<FormatterLocator.FormatterLocatorInfo>..ctor
6911: 	|
6912: 	|-RVA: 0xCD9328 Offset: 0xCD9328 VA: 0xCD9328
6913: 	|-Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>..ctor
6914: 	|
6915: 	|-RVA: 0xCD9590 Offset: 0xCD9590 VA: 0xCD9590
6916: 	|-Array.InternalEnumerator<GameClientLog.LogInfo>..ctor
6917: 	|
6918: 	|-RVA: 0xCD97F4 Offset: 0xCD97F4 VA: 0xCD97F4
6919: 	|-Array.InternalEnumerator<Hashtable.bucket>..ctor
6920: 	|
6921: 	|-RVA: 0xCD9A58 Offset: 0xCD9A58 VA: 0xCD9A58
6922: 	|-Array.InternalEnumerator<HeadingTracker.Item>..ctor
6923: 	|
6924: 	|-RVA: 0xCD9CC0 Offset: 0xCD9CC0 VA: 0xCD9CC0
6925: 	|-Array.InternalEnumerator<LightUtility.ParametricLightMeshVertex>..ctor
6926: 	|
6927: 	|-RVA: 0xCD9F28 Offset: 0xCD9F28 VA: 0xCD9F28
6928: 	|-Array.InternalEnumerator<LightUtility.SpriteLightMeshVertex>..ctor
6929: 	|
6930: 	|-RVA: 0xCDA198 Offset: 0xCDA198 VA: 0xCDA198
6931: 	|-Array.InternalEnumerator<LodDisUpdater.HandleData>..ctor
6932: 	|
6933: 	|-RVA: 0xCDA3D4 Offset: 0xCDA3D4 VA: 0xCDA3D4
6934: 	|-Array.InternalEnumerator<LodDisUpdater.Lod>..ctor
6935: 	|
6936: 	|-RVA: 0xCDA638 Offset: 0xCDA638 VA: 0xCDA638
6937: 	|-Array.InternalEnumerator<LodDisUpdater.LodCheckResult>..ctor
6938: 	|
6939: 	|-RVA: 0xCDA864 Offset: 0xCDA864 VA: 0xCDA864
6940: 	|-Array.InternalEnumerator<LodGroupBase.LodLevel>..ctor
6941: 	|
6942: 	|-RVA: 0xCDAAD0 Offset: 0xCDAAD0 VA: 0xCDAAD0
6943: 	|-Array.InternalEnumerator<LodGroupBase.LodObj>..ctor
6944: 	|
6945: 	|-RVA: 0xCDAD34 Offset: 0xCDAD34 VA: 0xCDAD34
6946: 	|-Array.InternalEnumerator<LookAtController.LookLimitedData>..ctor
6947: 	|
6948: 	|-RVA: 0xCDAF98 Offset: 0xCDAF98 VA: 0xCDAF98
6949: 	|-Array.InternalEnumerator<NoiseSettings.TransformNoiseParams>..ctor
6950: 	|
6951: 	|-RVA: 0xCDB208 Offset: 0xCDB208 VA: 0xCDB208
6952: 	|-Array.InternalEnumerator<OptData3D8Bit.LayerBuf>..ctor
6953: 	|
6954: 	|-RVA: 0xCDB460 Offset: 0xCDB460 VA: 0xCDB460
6955: 	|-Array.InternalEnumerator<ParameterizedStrings.FormatParam>..ctor
6956: 	|
6957: 	|-RVA: 0xCDB69C Offset: 0xCDB69C VA: 0xCDB69C
---
8229: 	|-Array.InternalEnumerator<ExtensionRegistry.ExtensionIntPair>.Dispose
8230: 	|
8231: 	|-RVA: 0xCD8C30 Offset: 0xCD8C30 VA: 0xCD8C30
8232: 	|-Array.InternalEnumerator<FastDepthOfFieldRenderer.LayerDef>.Dispose
8233: 	|
8234: 	|-RVA: 0xCD8E98 Offset: 0xCD8E98 VA: 0xCD8E98
8235: 	|-Array.InternalEnumerator<FormatterLocator.FormatterInfo>.Dispose
8236: 	|
8237: 	|-RVA: 0xCD90FC Offset: 0xCD90FC VA: 0xCD90FC
8238: 	|-Array.InternalEnumerator<FormatterLocator.FormatterLocatorInfo>.Dispose
8239: 	|
8240: 	|-RVA: 0xCD9338 Offset: 0xCD9338 VA: 0xCD9338
8241: 	|-Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>.Dispose
8242: 	|
8243: 	|-RVA: 0xCD95A0 Offset: 0xCD95A0 VA: 0xCD95A0
8244: 	|-Array.InternalEnumerator<GameClientLog.LogInfo>.Dispose
8245: 	|
8246: 	|-RVA: 0xCD9804 Offset: 0xCD9804 VA: 0xCD9804
8247: 	|-Array.InternalEnumerator<Hashtable.bucket>.Dispose
8248: 	|
8249: 	|-RVA: 0xCD9A68 Offset: 0xCD9A68 VA: 0xCD9A68
8250: 	|-Array.InternalEnumerator<HeadingTracker.Item>.Dispose
8251: 	|
8252: 	|-RVA: 0xCD9CD0 Offset: 0xCD9CD0 VA: 0xCD9CD0
8253: 	|-Array.InternalEnumerator<LightUtility.ParametricLightMeshVertex>.Dispose
8254: 	|
8255: 	|-RVA: 0xCD9F38 Offset: 0xCD9F38 VA: 0xCD9F38
8256: 	|-Array.InternalEnumerator<LightUtility.SpriteLightMeshVertex>.Dispose
8257: 	|
8258: 	|-RVA: 0xCDA1A8 Offset: 0xCDA1A8 VA: 0xCDA1A8
8259: 	|-Array.InternalEnumerator<LodDisUpdater.HandleData>.Dispose
8260: 	|
8261: 	|-RVA: 0xCDA3E4 Offset: 0xCDA3E4 VA: 0xCDA3E4
8262: 	|-Array.InternalEnumerator<LodDisUpdater.Lod>.Dispose
8263: 	|
8264: 	|-RVA: 0xCDA648 Offset: 0xCDA648 VA: 0xCDA648
8265: 	|-Array.InternalEnumerator<LodDisUpdater.LodCheckResult>.Dispose
8266: 	|
8267: 	|-RVA: 0xCDA874 Offset: 0xCDA874 VA: 0xCDA874
8268: 	|-Array.InternalEnumerator<LodGroupBase.LodLevel>.Dispose
8269: 	|
8270: 	|-RVA: 0xCDAAE0 Offset: 0xCDAAE0 VA: 0xCDAAE0
8271: 	|-Array.InternalEnumerator<LodGroupBase.LodObj>.Dispose
8272: 	|
8273: 	|-RVA: 0xCDAD44 Offset: 0xCDAD44 VA: 0xCDAD44
8274: 	|-Array.InternalEnumerator<LookAtController.LookLimitedData>.Dispose
8275: 	|
8276: 	|-RVA: 0xCDAFA8 Offset: 0xCDAFA8 VA: 0xCDAFA8
8277: 	|-Array.InternalEnumerator<NoiseSettings.TransformNoiseParams>.Dispose
8278: 	|
8279: 	|-RVA: 0xCDB218 Offset: 0xCDB218 VA: 0xCDB218
8280: 	|-Array.InternalEnumerator<OptData3D8Bit.LayerBuf>.Dispose
8281: 	|
8282: 	|-RVA: 0xCDB470 Offset: 0xCDB470 VA: 0xCDB470
8283: 	|-Array.InternalEnumerator<ParameterizedStrings.FormatParam>.Dispose
8284: 	|
8285: 	|-RVA: 0xCDB6AC Offset: 0xCDB6AC VA: 0xCDB6AC
---
9557: 	|-Array.InternalEnumerator<ExtensionRegistry.ExtensionIntPair>.MoveNext
9558: 	|
9559: 	|-RVA: 0xCD8C34 Offset: 0xCD8C34 VA: 0xCD8C34
9560: 	|-Array.InternalEnumerator<FastDepthOfFieldRenderer.LayerDef>.MoveNext
9561: 	|
9562: 	|-RVA: 0xCD8E9C Offset: 0xCD8E9C VA: 0xCD8E9C
9563: 	|-Array.InternalEnumerator<FormatterLocator.FormatterInfo>.MoveNext
9564: 	|
9565: 	|-RVA: 0xCD9100 Offset: 0xCD9100 VA: 0xCD9100
9566: 	|-Array.InternalEnumerator<FormatterLocator.FormatterLocatorInfo>.MoveNext
9567: 	|
9568: 	|-RVA: 0xCD933C Offset: 0xCD933C VA: 0xCD933C
9569: 	|-Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>.MoveNext
9570: 	|
9571: 	|-RVA: 0xCD95A4 Offset: 0xCD95A4 VA: 0xCD95A4
9572: 	|-Array.InternalEnumerator<GameClientLog.LogInfo>.MoveNext
9573: 	|
9574: 	|-RVA: 0xCD9808 Offset: 0xCD9808 VA: 0xCD9808
9575: 	|-Array.InternalEnumerator<Hashtable.bucket>.MoveNext
9576: 	|
9577: 	|-RVA: 0xCD9A6C Offset: 0xCD9A6C VA: 0xCD9A6C
9578: 	|-Array.InternalEnumerator<HeadingTracker.Item>.MoveNext
9579: 	|
9580: 	|-RVA: 0xCD9CD4 Offset: 0xCD9CD4 VA: 0xCD9CD4
9581: 	|-Array.InternalEnumerator<LightUtility.ParametricLightMeshVertex>.MoveNext
9582: 	|
9583: 	|-RVA: 0xCD9F3C Offset: 0xCD9F3C VA: 0xCD9F3C
9584: 	|-Array.InternalEnumerator<LightUtility.SpriteLightMeshVertex>.MoveNext
9585: 	|
9586: 	|-RVA: 0xCDA1AC Offset: 0xCDA1AC VA: 0xCDA1AC
9587: 	|-Array.InternalEnumerator<LodDisUpdater.HandleData>.MoveNext
9588: 	|
9589: 	|-RVA: 0xCDA3E8 Offset: 0xCDA3E8 VA: 0xCDA3E8
9590: 	|-Array.InternalEnumerator<LodDisUpdater.Lod>.MoveNext
9591: 	|
9592: 	|-RVA: 0xCDA64C Offset: 0xCDA64C VA: 0xCDA64C
9593: 	|-Array.InternalEnumerator<LodDisUpdater.LodCheckResult>.MoveNext
9594: 	|
9595: 	|-RVA: 0xCDA878 Offset: 0xCDA878 VA: 0xCDA878
9596: 	|-Array.InternalEnumerator<LodGroupBase.LodLevel>.MoveNext
9597: 	|
9598: 	|-RVA: 0xCDAAE4 Offset: 0xCDAAE4 VA: 0xCDAAE4
9599: 	|-Array.InternalEnumerator<LodGroupBase.LodObj>.MoveNext
9600: 	|
9601: 	|-RVA: 0xCDAD48 Offset: 0xCDAD48 VA: 0xCDAD48
9602: 	|-Array.InternalEnumerator<LookAtController.LookLimitedData>.MoveNext
9603: 	|
9604: 	|-RVA: 0xCDAFAC Offset: 0xCDAFAC VA: 0xCDAFAC
9605: 	|-Array.InternalEnumerator<NoiseSettings.TransformNoiseParams>.MoveNext
9606: 	|
9607: 	|-RVA: 0xCDB21C Offset: 0xCDB21C VA: 0xCDB21C
9608: 	|-Array.InternalEnumerator<OptData3D8Bit.LayerBuf>.MoveNext
9609: 	|
9610: 	|-RVA: 0xCDB474 Offset: 0xCDB474 VA: 0xCDB474
9611: 	|-Array.InternalEnumerator<ParameterizedStrings.FormatParam>.MoveNext
9612: 	|
9613: 	|-RVA: 0xCDB6B0 Offset: 0xCDB6B0 VA: 0xCDB6B0
---
10885: 	|-Array.InternalEnumerator<ExtensionRegistry.ExtensionIntPair>.get_Current
10886: 	|
10887: 	|-RVA: 0xCD8C94 Offset: 0xCD8C94 VA: 0xCD8C94
10888: 	|-Array.InternalEnumerator<FastDepthOfFieldRenderer.LayerDef>.get_Current
10889: 	|
10890: 	|-RVA: 0xCD8EFC Offset: 0xCD8EFC VA: 0xCD8EFC
10891: 	|-Array.InternalEnumerator<FormatterLocator.FormatterInfo>.get_Current
10892: 	|
10893: 	|-RVA: 0xCD9160 Offset: 0xCD9160 VA: 0xCD9160
10894: 	|-Array.InternalEnumerator<FormatterLocator.FormatterLocatorInfo>.get_Current
10895: 	|
10896: 	|-RVA: 0xCD939C Offset: 0xCD939C VA: 0xCD939C
10897: 	|-Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>.get_Current
10898: 	|
10899: 	|-RVA: 0xCD9604 Offset: 0xCD9604 VA: 0xCD9604
10900: 	|-Array.InternalEnumerator<GameClientLog.LogInfo>.get_Current
10901: 	|
10902: 	|-RVA: 0xCD9868 Offset: 0xCD9868 VA: 0xCD9868
10903: 	|-Array.InternalEnumerator<Hashtable.bucket>.get_Current
10904: 	|
10905: 	|-RVA: 0xCD9ACC Offset: 0xCD9ACC VA: 0xCD9ACC
10906: 	|-Array.InternalEnumerator<HeadingTracker.Item>.get_Current
10907: 	|
10908: 	|-RVA: 0xCD9D34 Offset: 0xCD9D34 VA: 0xCD9D34
10909: 	|-Array.InternalEnumerator<LightUtility.ParametricLightMeshVertex>.get_Current
10910: 	|
10911: 	|-RVA: 0xCD9F9C Offset: 0xCD9F9C VA: 0xCD9F9C
10912: 	|-Array.InternalEnumerator<LightUtility.SpriteLightMeshVertex>.get_Current
10913: 	|
10914: 	|-RVA: 0xCDA20C Offset: 0xCDA20C VA: 0xCDA20C
10915: 	|-Array.InternalEnumerator<LodDisUpdater.HandleData>.get_Current
10916: 	|
10917: 	|-RVA: 0xCDA448 Offset: 0xCDA448 VA: 0xCDA448
10918: 	|-Array.InternalEnumerator<LodDisUpdater.Lod>.get_Current
10919: 	|
10920: 	|-RVA: 0xCDA6AC Offset: 0xCDA6AC VA: 0xCDA6AC
10921: 	|-Array.InternalEnumerator<LodDisUpdater.LodCheckResult>.get_Current
10922: 	|
10923: 	|-RVA: 0xCDA8D8 Offset: 0xCDA8D8 VA: 0xCDA8D8
10924: 	|-Array.InternalEnumerator<LodGroupBase.LodLevel>.get_Current
10925: 	|
10926: 	|-RVA: 0xCDAB44 Offset: 0xCDAB44 VA: 0xCDAB44
10927: 	|-Array.InternalEnumerator<LodGroupBase.LodObj>.get_Current
10928: 	|
10929: 	|-RVA: 0xCDADA8 Offset: 0xCDADA8 VA: 0xCDADA8
10930: 	|-Array.InternalEnumerator<LookAtController.LookLimitedData>.get_Current
10931: 	|
10932: 	|-RVA: 0xCDB00C Offset: 0xCDB00C VA: 0xCDB00C
10933: 	|-Array.InternalEnumerator<NoiseSettings.TransformNoiseParams>.get_Current
10934: 	|
10935: 	|-RVA: 0xCDB27C Offset: 0xCDB27C VA: 0xCDB27C
10936: 	|-Array.InternalEnumerator<OptData3D8Bit.LayerBuf>.get_Current
10937: 	|
10938: 	|-RVA: 0xCDB4D4 Offset: 0xCDB4D4 VA: 0xCDB4D4
10939: 	|-Array.InternalEnumerator<ParameterizedStrings.FormatParam>.get_Current
10940: 	|
10941: 	|-RVA: 0xCDB710 Offset: 0xCDB710 VA: 0xCDB710
---
12213: 	|-Array.InternalEnumerator<ExtensionRegistry.ExtensionIntPair>.System.Collections.IEnumerator.Reset
12214: 	|
12215: 	|-RVA: 0xCD8DDC Offset: 0xCD8DDC VA: 0xCD8DDC
12216: 	|-Array.InternalEnumerator<FastDepthOfFieldRenderer.LayerDef>.System.Collections.IEnumerator.Reset
12217: 	|
12218: 	|-RVA: 0xCD9040 Offset: 0xCD9040 VA: 0xCD9040
12219: 	|-Array.InternalEnumerator<FormatterLocator.FormatterInfo>.System.Collections.IEnumerator.Reset
12220: 	|
12221: 	|-RVA: 0xCD928C Offset: 0xCD928C VA: 0xCD928C
12222: 	|-Array.InternalEnumerator<FormatterLocator.FormatterLocatorInfo>.System.Collections.IEnumerator.Reset
12223: 	|
12224: 	|-RVA: 0xCD94E4 Offset: 0xCD94E4 VA: 0xCD94E4
12225: 	|-Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.IEnumerator.Reset
12226: 	|
12227: 	|-RVA: 0xCD9748 Offset: 0xCD9748 VA: 0xCD9748
12228: 	|-Array.InternalEnumerator<GameClientLog.LogInfo>.System.Collections.IEnumerator.Reset
12229: 	|
12230: 	|-RVA: 0xCD99AC Offset: 0xCD99AC VA: 0xCD99AC
12231: 	|-Array.InternalEnumerator<Hashtable.bucket>.System.Collections.IEnumerator.Reset
12232: 	|
12233: 	|-RVA: 0xCD9C14 Offset: 0xCD9C14 VA: 0xCD9C14
12234: 	|-Array.InternalEnumerator<HeadingTracker.Item>.System.Collections.IEnumerator.Reset
12235: 	|
12236: 	|-RVA: 0xCD9E7C Offset: 0xCD9E7C VA: 0xCD9E7C
12237: 	|-Array.InternalEnumerator<LightUtility.ParametricLightMeshVertex>.System.Collections.IEnumerator.Reset
12238: 	|
12239: 	|-RVA: 0xCDA0E8 Offset: 0xCDA0E8 VA: 0xCDA0E8
12240: 	|-Array.InternalEnumerator<LightUtility.SpriteLightMeshVertex>.System.Collections.IEnumerator.Reset
12241: 	|
12242: 	|-RVA: 0xCDA338 Offset: 0xCDA338 VA: 0xCDA338
12243: 	|-Array.InternalEnumerator<LodDisUpdater.HandleData>.System.Collections.IEnumerator.Reset
12244: 	|
12245: 	|-RVA: 0xCDA58C Offset: 0xCDA58C VA: 0xCDA58C
12246: 	|-Array.InternalEnumerator<LodDisUpdater.Lod>.System.Collections.IEnumerator.Reset
12247: 	|
12248: 	|-RVA: 0xCDA7D0 Offset: 0xCDA7D0 VA: 0xCDA7D0
12249: 	|-Array.InternalEnumerator<LodDisUpdater.LodCheckResult>.System.Collections.IEnumerator.Reset
12250: 	|
12251: 	|-RVA: 0xCDAA20 Offset: 0xCDAA20 VA: 0xCDAA20
12252: 	|-Array.InternalEnumerator<LodGroupBase.LodLevel>.System.Collections.IEnumerator.Reset
12253: 	|
12254: 	|-RVA: 0xCDAC88 Offset: 0xCDAC88 VA: 0xCDAC88
12255: 	|-Array.InternalEnumerator<LodGroupBase.LodObj>.System.Collections.IEnumerator.Reset
12256: 	|
12257: 	|-RVA: 0xCDAEEC Offset: 0xCDAEEC VA: 0xCDAEEC
12258: 	|-Array.InternalEnumerator<LookAtController.LookLimitedData>.System.Collections.IEnumerator.Reset
12259: 	|
12260: 	|-RVA: 0xCDB158 Offset: 0xCDB158 VA: 0xCDB158
12261: 	|-Array.InternalEnumerator<NoiseSettings.TransformNoiseParams>.System.Collections.IEnumerator.Reset
12262: 	|
12263: 	|-RVA: 0xCDB3BC Offset: 0xCDB3BC VA: 0xCDB3BC
12264: 	|-Array.InternalEnumerator<OptData3D8Bit.LayerBuf>.System.Collections.IEnumerator.Reset
12265: 	|
12266: 	|-RVA: 0xCDB600 Offset: 0xCDB600 VA: 0xCDB600
12267: 	|-Array.InternalEnumerator<ParameterizedStrings.FormatParam>.System.Collections.IEnumerator.Reset
12268: 	|
12269: 	|-RVA: 0xCDB858 Offset: 0xCDB858 VA: 0xCDB858
---
13541: 	|-Array.InternalEnumerator<ExtensionRegistry.ExtensionIntPair>.System.Collections.IEnumerator.get_Current
13542: 	|
13543: 	|-RVA: 0xCD8DE8 Offset: 0xCD8DE8 VA: 0xCD8DE8
13544: 	|-Array.InternalEnumerator<FastDepthOfFieldRenderer.LayerDef>.System.Collections.IEnumerator.get_Current
13545: 	|
13546: 	|-RVA: 0xCD904C Offset: 0xCD904C VA: 0xCD904C
13547: 	|-Array.InternalEnumerator<FormatterLocator.FormatterInfo>.System.Collections.IEnumerator.get_Current
13548: 	|
13549: 	|-RVA: 0xCD9298 Offset: 0xCD9298 VA: 0xCD9298
13550: 	|-Array.InternalEnumerator<FormatterLocator.FormatterLocatorInfo>.System.Collections.IEnumerator.get_Current
13551: 	|
13552: 	|-RVA: 0xCD94F0 Offset: 0xCD94F0 VA: 0xCD94F0
13553: 	|-Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.IEnumerator.get_Current
13554: 	|
13555: 	|-RVA: 0xCD9754 Offset: 0xCD9754 VA: 0xCD9754
13556: 	|-Array.InternalEnumerator<GameClientLog.LogInfo>.System.Collections.IEnumerator.get_Current
13557: 	|
13558: 	|-RVA: 0xCD99B8 Offset: 0xCD99B8 VA: 0xCD99B8
13559: 	|-Array.InternalEnumerator<Hashtable.bucket>.System.Collections.IEnumerator.get_Current
13560: 	|
13561: 	|-RVA: 0xCD9C20 Offset: 0xCD9C20 VA: 0xCD9C20
13562: 	|-Array.InternalEnumerator<HeadingTracker.Item>.System.Collections.IEnumerator.get_Current
13563: 	|
13564: 	|-RVA: 0xCD9E88 Offset: 0xCD9E88 VA: 0xCD9E88
13565: 	|-Array.InternalEnumerator<LightUtility.ParametricLightMeshVertex>.System.Collections.IEnumerator.get_Current
13566: 	|
13567: 	|-RVA: 0xCDA0F4 Offset: 0xCDA0F4 VA: 0xCDA0F4
13568: 	|-Array.InternalEnumerator<LightUtility.SpriteLightMeshVertex>.System.Collections.IEnumerator.get_Current
13569: 	|
13570: 	|-RVA: 0xCDA344 Offset: 0xCDA344 VA: 0xCDA344
13571: 	|-Array.InternalEnumerator<LodDisUpdater.HandleData>.System.Collections.IEnumerator.get_Current
13572: 	|
13573: 	|-RVA: 0xCDA598 Offset: 0xCDA598 VA: 0xCDA598
13574: 	|-Array.InternalEnumerator<LodDisUpdater.Lod>.System.Collections.IEnumerator.get_Current
13575: 	|
13576: 	|-RVA: 0xCDA7DC Offset: 0xCDA7DC VA: 0xCDA7DC
13577: 	|-Array.InternalEnumerator<LodDisUpdater.LodCheckResult>.System.Collections.IEnumerator.get_Current
13578: 	|
13579: 	|-RVA: 0xCDAA2C Offset: 0xCDAA2C VA: 0xCDAA2C
13580: 	|-Array.InternalEnumerator<LodGroupBase.LodLevel>.System.Collections.IEnumerator.get_Current
13581: 	|
13582: 	|-RVA: 0xCDAC94 Offset: 0xCDAC94 VA: 0xCDAC94
13583: 	|-Array.InternalEnumerator<LodGroupBase.LodObj>.System.Collections.IEnumerator.get_Current
13584: 	|
13585: 	|-RVA: 0xCDAEF8 Offset: 0xCDAEF8 VA: 0xCDAEF8
13586: 	|-Array.InternalEnumerator<LookAtController.LookLimitedData>.System.Collections.IEnumerator.get_Current
13587: 	|
13588: 	|-RVA: 0xCDB164 Offset: 0xCDB164 VA: 0xCDB164
13589: 	|-Array.InternalEnumerator<NoiseSettings.TransformNoiseParams>.System.Collections.IEnumerator.get_Current
13590: 	|
13591: 	|-RVA: 0xCDB3C8 Offset: 0xCDB3C8 VA: 0xCDB3C8
13592: 	|-Array.InternalEnumerator<OptData3D8Bit.LayerBuf>.System.Collections.IEnumerator.get_Current
13593: 	|
13594: 	|-RVA: 0xCDB60C Offset: 0xCDB60C VA: 0xCDB60C
13595: 	|-Array.InternalEnumerator<ParameterizedStrings.FormatParam>.System.Collections.IEnumerator.get_Current
13596: 	|
13597: 	|-RVA: 0xCDB864 Offset: 0xCDB864 VA: 0xCDB864
---
14882: 	|-Array.EmptyInternalEnumerator<ExtensionRegistry.ExtensionIntPair>.Dispose
14883: 	|
14884: 	|-RVA: 0xBE5B60 Offset: 0xBE5B60 VA: 0xBE5B60
14885: 	|-Array.EmptyInternalEnumerator<FastDepthOfFieldRenderer.LayerDef>.Dispose
14886: 	|
14887: 	|-RVA: 0xBE5D40 Offset: 0xBE5D40 VA: 0xBE5D40
14888: 	|-Array.EmptyInternalEnumerator<FormatterLocator.FormatterInfo>.Dispose
14889: 	|
14890: 	|-RVA: 0xBE5F1C Offset: 0xBE5F1C VA: 0xBE5F1C
14891: 	|-Array.EmptyInternalEnumerator<FormatterLocator.FormatterLocatorInfo>.Dispose
14892: 	|
14893: 	|-RVA: 0xBE60DC Offset: 0xBE60DC VA: 0xBE60DC
14894: 	|-Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>.Dispose
14895: 	|
14896: 	|-RVA: 0xBE62BC Offset: 0xBE62BC VA: 0xBE62BC
14897: 	|-Array.EmptyInternalEnumerator<GameClientLog.LogInfo>.Dispose
14898: 	|
14899: 	|-RVA: 0xBE6498 Offset: 0xBE6498 VA: 0xBE6498
14900: 	|-Array.EmptyInternalEnumerator<Hashtable.bucket>.Dispose
14901: 	|
14902: 	|-RVA: 0xBE6674 Offset: 0xBE6674 VA: 0xBE6674
14903: 	|-Array.EmptyInternalEnumerator<HeadingTracker.Item>.Dispose
14904: 	|
14905: 	|-RVA: 0xBE6854 Offset: 0xBE6854 VA: 0xBE6854
14906: 	|-Array.EmptyInternalEnumerator<LightUtility.ParametricLightMeshVertex>.Dispose
14907: 	|
14908: 	|-RVA: 0xBE6A34 Offset: 0xBE6A34 VA: 0xBE6A34
14909: 	|-Array.EmptyInternalEnumerator<LightUtility.SpriteLightMeshVertex>.Dispose
14910: 	|
14911: 	|-RVA: 0xBE6C14 Offset: 0xBE6C14 VA: 0xBE6C14
14912: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.HandleData>.Dispose
14913: 	|
14914: 	|-RVA: 0xBE6DD4 Offset: 0xBE6DD4 VA: 0xBE6DD4
14915: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.Lod>.Dispose
14916: 	|
14917: 	|-RVA: 0xBE6FB0 Offset: 0xBE6FB0 VA: 0xBE6FB0
14918: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.LodCheckResult>.Dispose
14919: 	|
14920: 	|-RVA: 0xBE7168 Offset: 0xBE7168 VA: 0xBE7168
14921: 	|-Array.EmptyInternalEnumerator<LodGroupBase.LodLevel>.Dispose
14922: 	|
14923: 	|-RVA: 0xBE7344 Offset: 0xBE7344 VA: 0xBE7344
14924: 	|-Array.EmptyInternalEnumerator<LodGroupBase.LodObj>.Dispose
14925: 	|
14926: 	|-RVA: 0xBE7520 Offset: 0xBE7520 VA: 0xBE7520
14927: 	|-Array.EmptyInternalEnumerator<LookAtController.LookLimitedData>.Dispose
14928: 	|
14929: 	|-RVA: 0xBE76FC Offset: 0xBE76FC VA: 0xBE76FC
14930: 	|-Array.EmptyInternalEnumerator<NoiseSettings.TransformNoiseParams>.Dispose
14931: 	|
14932: 	|-RVA: 0xBE78DC Offset: 0xBE78DC VA: 0xBE78DC
14933: 	|-Array.EmptyInternalEnumerator<OptData3D8Bit.LayerBuf>.Dispose
14934: 	|
14935: 	|-RVA: 0xBE7AAC Offset: 0xBE7AAC VA: 0xBE7AAC
14936: 	|-Array.EmptyInternalEnumerator<ParameterizedStrings.FormatParam>.Dispose
14937: 	|
14938: 	|-RVA: 0xBE7C6C Offset: 0xBE7C6C VA: 0xBE7C6C
---
16210: 	|-Array.EmptyInternalEnumerator<ExtensionRegistry.ExtensionIntPair>.MoveNext
16211: 	|
16212: 	|-RVA: 0xBE5B64 Offset: 0xBE5B64 VA: 0xBE5B64
16213: 	|-Array.EmptyInternalEnumerator<FastDepthOfFieldRenderer.LayerDef>.MoveNext
16214: 	|
16215: 	|-RVA: 0xBE5D44 Offset: 0xBE5D44 VA: 0xBE5D44
16216: 	|-Array.EmptyInternalEnumerator<FormatterLocator.FormatterInfo>.MoveNext
16217: 	|
16218: 	|-RVA: 0xBE5F20 Offset: 0xBE5F20 VA: 0xBE5F20
16219: 	|-Array.EmptyInternalEnumerator<FormatterLocator.FormatterLocatorInfo>.MoveNext
16220: 	|
16221: 	|-RVA: 0xBE60E0 Offset: 0xBE60E0 VA: 0xBE60E0
16222: 	|-Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>.MoveNext
16223: 	|
16224: 	|-RVA: 0xBE62C0 Offset: 0xBE62C0 VA: 0xBE62C0
16225: 	|-Array.EmptyInternalEnumerator<GameClientLog.LogInfo>.MoveNext
16226: 	|
16227: 	|-RVA: 0xBE649C Offset: 0xBE649C VA: 0xBE649C
16228: 	|-Array.EmptyInternalEnumerator<Hashtable.bucket>.MoveNext
16229: 	|
16230: 	|-RVA: 0xBE6678 Offset: 0xBE6678 VA: 0xBE6678
16231: 	|-Array.EmptyInternalEnumerator<HeadingTracker.Item>.MoveNext
16232: 	|
16233: 	|-RVA: 0xBE6858 Offset: 0xBE6858 VA: 0xBE6858
16234: 	|-Array.EmptyInternalEnumerator<LightUtility.ParametricLightMeshVertex>.MoveNext
16235: 	|
16236: 	|-RVA: 0xBE6A38 Offset: 0xBE6A38 VA: 0xBE6A38
16237: 	|-Array.EmptyInternalEnumerator<LightUtility.SpriteLightMeshVertex>.MoveNext
16238: 	|
16239: 	|-RVA: 0xBE6C18 Offset: 0xBE6C18 VA: 0xBE6C18
16240: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.HandleData>.MoveNext
16241: 	|
16242: 	|-RVA: 0xBE6DD8 Offset: 0xBE6DD8 VA: 0xBE6DD8
16243: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.Lod>.MoveNext
16244: 	|
16245: 	|-RVA: 0xBE6FB4 Offset: 0xBE6FB4 VA: 0xBE6FB4
16246: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.LodCheckResult>.MoveNext
16247: 	|
16248: 	|-RVA: 0xBE716C Offset: 0xBE716C VA: 0xBE716C
16249: 	|-Array.EmptyInternalEnumerator<LodGroupBase.LodLevel>.MoveNext
16250: 	|
16251: 	|-RVA: 0xBE7348 Offset: 0xBE7348 VA: 0xBE7348
16252: 	|-Array.EmptyInternalEnumerator<LodGroupBase.LodObj>.MoveNext
16253: 	|
16254: 	|-RVA: 0xBE7524 Offset: 0xBE7524 VA: 0xBE7524
16255: 	|-Array.EmptyInternalEnumerator<LookAtController.LookLimitedData>.MoveNext
16256: 	|
16257: 	|-RVA: 0xBE7700 Offset: 0xBE7700 VA: 0xBE7700
16258: 	|-Array.EmptyInternalEnumerator<NoiseSettings.TransformNoiseParams>.MoveNext
16259: 	|
16260: 	|-RVA: 0xBE78E0 Offset: 0xBE78E0 VA: 0xBE78E0
16261: 	|-Array.EmptyInternalEnumerator<OptData3D8Bit.LayerBuf>.MoveNext
16262: 	|
16263: 	|-RVA: 0xBE7AB0 Offset: 0xBE7AB0 VA: 0xBE7AB0
16264: 	|-Array.EmptyInternalEnumerator<ParameterizedStrings.FormatParam>.MoveNext
16265: 	|
16266: 	|-RVA: 0xBE7C70 Offset: 0xBE7C70 VA: 0xBE7C70
---
17538: 	|-Array.EmptyInternalEnumerator<ExtensionRegistry.ExtensionIntPair>.get_Current
17539: 	|
17540: 	|-RVA: 0xBE5B6C Offset: 0xBE5B6C VA: 0xBE5B6C
17541: 	|-Array.EmptyInternalEnumerator<FastDepthOfFieldRenderer.LayerDef>.get_Current
17542: 	|
17543: 	|-RVA: 0xBE5D4C Offset: 0xBE5D4C VA: 0xBE5D4C
17544: 	|-Array.EmptyInternalEnumerator<FormatterLocator.FormatterInfo>.get_Current
17545: 	|
17546: 	|-RVA: 0xBE5F28 Offset: 0xBE5F28 VA: 0xBE5F28
17547: 	|-Array.EmptyInternalEnumerator<FormatterLocator.FormatterLocatorInfo>.get_Current
17548: 	|
17549: 	|-RVA: 0xBE60E8 Offset: 0xBE60E8 VA: 0xBE60E8
17550: 	|-Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>.get_Current
17551: 	|
17552: 	|-RVA: 0xBE62C8 Offset: 0xBE62C8 VA: 0xBE62C8
17553: 	|-Array.EmptyInternalEnumerator<GameClientLog.LogInfo>.get_Current
17554: 	|
17555: 	|-RVA: 0xBE64A4 Offset: 0xBE64A4 VA: 0xBE64A4
17556: 	|-Array.EmptyInternalEnumerator<Hashtable.bucket>.get_Current
17557: 	|
17558: 	|-RVA: 0xBE6680 Offset: 0xBE6680 VA: 0xBE6680
17559: 	|-Array.EmptyInternalEnumerator<HeadingTracker.Item>.get_Current
17560: 	|
17561: 	|-RVA: 0xBE6860 Offset: 0xBE6860 VA: 0xBE6860
17562: 	|-Array.EmptyInternalEnumerator<LightUtility.ParametricLightMeshVertex>.get_Current
17563: 	|
17564: 	|-RVA: 0xBE6A40 Offset: 0xBE6A40 VA: 0xBE6A40
17565: 	|-Array.EmptyInternalEnumerator<LightUtility.SpriteLightMeshVertex>.get_Current
17566: 	|
17567: 	|-RVA: 0xBE6C20 Offset: 0xBE6C20 VA: 0xBE6C20
17568: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.HandleData>.get_Current
17569: 	|
17570: 	|-RVA: 0xBE6DE0 Offset: 0xBE6DE0 VA: 0xBE6DE0
17571: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.Lod>.get_Current
17572: 	|
17573: 	|-RVA: 0xBE6FBC Offset: 0xBE6FBC VA: 0xBE6FBC
17574: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.LodCheckResult>.get_Current
17575: 	|
17576: 	|-RVA: 0xBE7174 Offset: 0xBE7174 VA: 0xBE7174
17577: 	|-Array.EmptyInternalEnumerator<LodGroupBase.LodLevel>.get_Current
17578: 	|
17579: 	|-RVA: 0xBE7350 Offset: 0xBE7350 VA: 0xBE7350
17580: 	|-Array.EmptyInternalEnumerator<LodGroupBase.LodObj>.get_Current
17581: 	|
17582: 	|-RVA: 0xBE752C Offset: 0xBE752C VA: 0xBE752C
17583: 	|-Array.EmptyInternalEnumerator<LookAtController.LookLimitedData>.get_Current
17584: 	|
17585: 	|-RVA: 0xBE7708 Offset: 0xBE7708 VA: 0xBE7708
17586: 	|-Array.EmptyInternalEnumerator<NoiseSettings.TransformNoiseParams>.get_Current
17587: 	|
17588: 	|-RVA: 0xBE78E8 Offset: 0xBE78E8 VA: 0xBE78E8
17589: 	|-Array.EmptyInternalEnumerator<OptData3D8Bit.LayerBuf>.get_Current
17590: 	|
17591: 	|-RVA: 0xBE7AB8 Offset: 0xBE7AB8 VA: 0xBE7AB8
17592: 	|-Array.EmptyInternalEnumerator<ParameterizedStrings.FormatParam>.get_Current
17593: 	|
17594: 	|-RVA: 0xBE7C78 Offset: 0xBE7C78 VA: 0xBE7C78
---
18866: 	|-Array.EmptyInternalEnumerator<ExtensionRegistry.ExtensionIntPair>.System.Collections.IEnumerator.get_Current
18867: 	|
18868: 	|-RVA: 0xBE5BC0 Offset: 0xBE5BC0 VA: 0xBE5BC0
18869: 	|-Array.EmptyInternalEnumerator<FastDepthOfFieldRenderer.LayerDef>.System.Collections.IEnumerator.get_Current
18870: 	|
18871: 	|-RVA: 0xBE5DA0 Offset: 0xBE5DA0 VA: 0xBE5DA0
18872: 	|-Array.EmptyInternalEnumerator<FormatterLocator.FormatterInfo>.System.Collections.IEnumerator.get_Current
18873: 	|
18874: 	|-RVA: 0xBE5F7C Offset: 0xBE5F7C VA: 0xBE5F7C
18875: 	|-Array.EmptyInternalEnumerator<FormatterLocator.FormatterLocatorInfo>.System.Collections.IEnumerator.get_Current
18876: 	|
18877: 	|-RVA: 0xBE613C Offset: 0xBE613C VA: 0xBE613C
18878: 	|-Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.IEnumerator.get_Current
18879: 	|
18880: 	|-RVA: 0xBE631C Offset: 0xBE631C VA: 0xBE631C
18881: 	|-Array.EmptyInternalEnumerator<GameClientLog.LogInfo>.System.Collections.IEnumerator.get_Current
18882: 	|
18883: 	|-RVA: 0xBE64F8 Offset: 0xBE64F8 VA: 0xBE64F8
18884: 	|-Array.EmptyInternalEnumerator<Hashtable.bucket>.System.Collections.IEnumerator.get_Current
18885: 	|
18886: 	|-RVA: 0xBE66D4 Offset: 0xBE66D4 VA: 0xBE66D4
18887: 	|-Array.EmptyInternalEnumerator<HeadingTracker.Item>.System.Collections.IEnumerator.get_Current
18888: 	|
18889: 	|-RVA: 0xBE68B4 Offset: 0xBE68B4 VA: 0xBE68B4
18890: 	|-Array.EmptyInternalEnumerator<LightUtility.ParametricLightMeshVertex>.System.Collections.IEnumerator.get_Current
18891: 	|
18892: 	|-RVA: 0xBE6A94 Offset: 0xBE6A94 VA: 0xBE6A94
18893: 	|-Array.EmptyInternalEnumerator<LightUtility.SpriteLightMeshVertex>.System.Collections.IEnumerator.get_Current
18894: 	|
18895: 	|-RVA: 0xBE6C74 Offset: 0xBE6C74 VA: 0xBE6C74
18896: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.HandleData>.System.Collections.IEnumerator.get_Current
18897: 	|
18898: 	|-RVA: 0xBE6E34 Offset: 0xBE6E34 VA: 0xBE6E34
18899: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.Lod>.System.Collections.IEnumerator.get_Current
18900: 	|
18901: 	|-RVA: 0xBE7010 Offset: 0xBE7010 VA: 0xBE7010
18902: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.LodCheckResult>.System.Collections.IEnumerator.get_Current
18903: 	|
18904: 	|-RVA: 0xBE71C8 Offset: 0xBE71C8 VA: 0xBE71C8
18905: 	|-Array.EmptyInternalEnumerator<LodGroupBase.LodLevel>.System.Collections.IEnumerator.get_Current
18906: 	|
18907: 	|-RVA: 0xBE73A4 Offset: 0xBE73A4 VA: 0xBE73A4
18908: 	|-Array.EmptyInternalEnumerator<LodGroupBase.LodObj>.System.Collections.IEnumerator.get_Current
18909: 	|
18910: 	|-RVA: 0xBE7580 Offset: 0xBE7580 VA: 0xBE7580
18911: 	|-Array.EmptyInternalEnumerator<LookAtController.LookLimitedData>.System.Collections.IEnumerator.get_Current
18912: 	|
18913: 	|-RVA: 0xBE775C Offset: 0xBE775C VA: 0xBE775C
18914: 	|-Array.EmptyInternalEnumerator<NoiseSettings.TransformNoiseParams>.System.Collections.IEnumerator.get_Current
18915: 	|
18916: 	|-RVA: 0xBE793C Offset: 0xBE793C VA: 0xBE793C
18917: 	|-Array.EmptyInternalEnumerator<OptData3D8Bit.LayerBuf>.System.Collections.IEnumerator.get_Current
18918: 	|
18919: 	|-RVA: 0xBE7B0C Offset: 0xBE7B0C VA: 0xBE7B0C
18920: 	|-Array.EmptyInternalEnumerator<ParameterizedStrings.FormatParam>.System.Collections.IEnumerator.get_Current
18921: 	|
18922: 	|-RVA: 0xBE7CCC Offset: 0xBE7CCC VA: 0xBE7CCC
---
20194: 	|-Array.EmptyInternalEnumerator<ExtensionRegistry.ExtensionIntPair>.System.Collections.IEnumerator.Reset
20195: 	|
20196: 	|-RVA: 0xBE5C4C Offset: 0xBE5C4C VA: 0xBE5C4C
20197: 	|-Array.EmptyInternalEnumerator<FastDepthOfFieldRenderer.LayerDef>.System.Collections.IEnumerator.Reset
20198: 	|
20199: 	|-RVA: 0xBE5E28 Offset: 0xBE5E28 VA: 0xBE5E28
20200: 	|-Array.EmptyInternalEnumerator<FormatterLocator.FormatterInfo>.System.Collections.IEnumerator.Reset
20201: 	|
20202: 	|-RVA: 0xBE5FE8 Offset: 0xBE5FE8 VA: 0xBE5FE8
20203: 	|-Array.EmptyInternalEnumerator<FormatterLocator.FormatterLocatorInfo>.System.Collections.IEnumerator.Reset
20204: 	|
20205: 	|-RVA: 0xBE61C8 Offset: 0xBE61C8 VA: 0xBE61C8
20206: 	|-Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.IEnumerator.Reset
20207: 	|
20208: 	|-RVA: 0xBE63A4 Offset: 0xBE63A4 VA: 0xBE63A4
20209: 	|-Array.EmptyInternalEnumerator<GameClientLog.LogInfo>.System.Collections.IEnumerator.Reset
20210: 	|
20211: 	|-RVA: 0xBE6580 Offset: 0xBE6580 VA: 0xBE6580
20212: 	|-Array.EmptyInternalEnumerator<Hashtable.bucket>.System.Collections.IEnumerator.Reset
20213: 	|
20214: 	|-RVA: 0xBE6760 Offset: 0xBE6760 VA: 0xBE6760
20215: 	|-Array.EmptyInternalEnumerator<HeadingTracker.Item>.System.Collections.IEnumerator.Reset
20216: 	|
20217: 	|-RVA: 0xBE6940 Offset: 0xBE6940 VA: 0xBE6940
20218: 	|-Array.EmptyInternalEnumerator<LightUtility.ParametricLightMeshVertex>.System.Collections.IEnumerator.Reset
20219: 	|
20220: 	|-RVA: 0xBE6B20 Offset: 0xBE6B20 VA: 0xBE6B20
20221: 	|-Array.EmptyInternalEnumerator<LightUtility.SpriteLightMeshVertex>.System.Collections.IEnumerator.Reset
20222: 	|
20223: 	|-RVA: 0xBE6CE0 Offset: 0xBE6CE0 VA: 0xBE6CE0
20224: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.HandleData>.System.Collections.IEnumerator.Reset
20225: 	|
20226: 	|-RVA: 0xBE6EBC Offset: 0xBE6EBC VA: 0xBE6EBC
20227: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.Lod>.System.Collections.IEnumerator.Reset
20228: 	|
20229: 	|-RVA: 0xBE7074 Offset: 0xBE7074 VA: 0xBE7074
20230: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.LodCheckResult>.System.Collections.IEnumerator.Reset
20231: 	|
20232: 	|-RVA: 0xBE7250 Offset: 0xBE7250 VA: 0xBE7250
20233: 	|-Array.EmptyInternalEnumerator<LodGroupBase.LodLevel>.System.Collections.IEnumerator.Reset
20234: 	|
20235: 	|-RVA: 0xBE742C Offset: 0xBE742C VA: 0xBE742C
20236: 	|-Array.EmptyInternalEnumerator<LodGroupBase.LodObj>.System.Collections.IEnumerator.Reset
20237: 	|
20238: 	|-RVA: 0xBE7608 Offset: 0xBE7608 VA: 0xBE7608
20239: 	|-Array.EmptyInternalEnumerator<LookAtController.LookLimitedData>.System.Collections.IEnumerator.Reset
20240: 	|
20241: 	|-RVA: 0xBE77E8 Offset: 0xBE77E8 VA: 0xBE77E8
20242: 	|-Array.EmptyInternalEnumerator<NoiseSettings.TransformNoiseParams>.System.Collections.IEnumerator.Reset
20243: 	|
20244: 	|-RVA: 0xBE79B8 Offset: 0xBE79B8 VA: 0xBE79B8
20245: 	|-Array.EmptyInternalEnumerator<OptData3D8Bit.LayerBuf>.System.Collections.IEnumerator.Reset
20246: 	|
20247: 	|-RVA: 0xBE7B78 Offset: 0xBE7B78 VA: 0xBE7B78
20248: 	|-Array.EmptyInternalEnumerator<ParameterizedStrings.FormatParam>.System.Collections.IEnumerator.Reset
20249: 	|
20250: 	|-RVA: 0xBE7D58 Offset: 0xBE7D58 VA: 0xBE7D58
---
21522: 	|-Array.EmptyInternalEnumerator<ExtensionRegistry.ExtensionIntPair>..ctor
21523: 	|
21524: 	|-RVA: 0xBE5C50 Offset: 0xBE5C50 VA: 0xBE5C50
21525: 	|-Array.EmptyInternalEnumerator<FastDepthOfFieldRenderer.LayerDef>..ctor
21526: 	|
21527: 	|-RVA: 0xBE5E2C Offset: 0xBE5E2C VA: 0xBE5E2C
21528: 	|-Array.EmptyInternalEnumerator<FormatterLocator.FormatterInfo>..ctor
21529: 	|
21530: 	|-RVA: 0xBE5FEC Offset: 0xBE5FEC VA: 0xBE5FEC
21531: 	|-Array.EmptyInternalEnumerator<FormatterLocator.FormatterLocatorInfo>..ctor
21532: 	|
21533: 	|-RVA: 0xBE61CC Offset: 0xBE61CC VA: 0xBE61CC
21534: 	|-Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>..ctor
21535: 	|
21536: 	|-RVA: 0xBE63A8 Offset: 0xBE63A8 VA: 0xBE63A8
21537: 	|-Array.EmptyInternalEnumerator<GameClientLog.LogInfo>..ctor
21538: 	|
21539: 	|-RVA: 0xBE6584 Offset: 0xBE6584 VA: 0xBE6584
21540: 	|-Array.EmptyInternalEnumerator<Hashtable.bucket>..ctor
21541: 	|
21542: 	|-RVA: 0xBE6764 Offset: 0xBE6764 VA: 0xBE6764
21543: 	|-Array.EmptyInternalEnumerator<HeadingTracker.Item>..ctor
21544: 	|
21545: 	|-RVA: 0xBE6944 Offset: 0xBE6944 VA: 0xBE6944
21546: 	|-Array.EmptyInternalEnumerator<LightUtility.ParametricLightMeshVertex>..ctor
21547: 	|
21548: 	|-RVA: 0xBE6B24 Offset: 0xBE6B24 VA: 0xBE6B24
21549: 	|-Array.EmptyInternalEnumerator<LightUtility.SpriteLightMeshVertex>..ctor
21550: 	|
21551: 	|-RVA: 0xBE6CE4 Offset: 0xBE6CE4 VA: 0xBE6CE4
21552: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.HandleData>..ctor
21553: 	|
21554: 	|-RVA: 0xBE6EC0 Offset: 0xBE6EC0 VA: 0xBE6EC0
21555: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.Lod>..ctor
21556: 	|
21557: 	|-RVA: 0xBE7078 Offset: 0xBE7078 VA: 0xBE7078
21558: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.LodCheckResult>..ctor
21559: 	|
21560: 	|-RVA: 0xBE7254 Offset: 0xBE7254 VA: 0xBE7254
21561: 	|-Array.EmptyInternalEnumerator<LodGroupBase.LodLevel>..ctor
21562: 	|
21563: 	|-RVA: 0xBE7430 Offset: 0xBE7430 VA: 0xBE7430
21564: 	|-Array.EmptyInternalEnumerator<LodGroupBase.LodObj>..ctor
21565: 	|
21566: 	|-RVA: 0xBE760C Offset: 0xBE760C VA: 0xBE760C
21567: 	|-Array.EmptyInternalEnumerator<LookAtController.LookLimitedData>..ctor
21568: 	|
21569: 	|-RVA: 0xBE77EC Offset: 0xBE77EC VA: 0xBE77EC
21570: 	|-Array.EmptyInternalEnumerator<NoiseSettings.TransformNoiseParams>..ctor
21571: 	|
21572: 	|-RVA: 0xBE79BC Offset: 0xBE79BC VA: 0xBE79BC
21573: 	|-Array.EmptyInternalEnumerator<OptData3D8Bit.LayerBuf>..ctor
21574: 	|
21575: 	|-RVA: 0xBE7B7C Offset: 0xBE7B7C VA: 0xBE7B7C
21576: 	|-Array.EmptyInternalEnumerator<ParameterizedStrings.FormatParam>..ctor
21577: 	|
21578: 	|-RVA: 0xBE7D5C Offset: 0xBE7D5C VA: 0xBE7D5C
---
22850: 	|-Array.EmptyInternalEnumerator<ExtensionRegistry.ExtensionIntPair>..cctor
22851: 	|
22852: 	|-RVA: 0xBE5C68 Offset: 0xBE5C68 VA: 0xBE5C68
22853: 	|-Array.EmptyInternalEnumerator<FastDepthOfFieldRenderer.LayerDef>..cctor
22854: 	|
22855: 	|-RVA: 0xBE5E44 Offset: 0xBE5E44 VA: 0xBE5E44
22856: 	|-Array.EmptyInternalEnumerator<FormatterLocator.FormatterInfo>..cctor
22857: 	|
22858: 	|-RVA: 0xBE6004 Offset: 0xBE6004 VA: 0xBE6004
22859: 	|-Array.EmptyInternalEnumerator<FormatterLocator.FormatterLocatorInfo>..cctor
22860: 	|
22861: 	|-RVA: 0xBE61E4 Offset: 0xBE61E4 VA: 0xBE61E4
22862: 	|-Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>..cctor
22863: 	|
22864: 	|-RVA: 0xBE63C0 Offset: 0xBE63C0 VA: 0xBE63C0
22865: 	|-Array.EmptyInternalEnumerator<GameClientLog.LogInfo>..cctor
22866: 	|
22867: 	|-RVA: 0xBE659C Offset: 0xBE659C VA: 0xBE659C
22868: 	|-Array.EmptyInternalEnumerator<Hashtable.bucket>..cctor
22869: 	|
22870: 	|-RVA: 0xBE677C Offset: 0xBE677C VA: 0xBE677C
22871: 	|-Array.EmptyInternalEnumerator<HeadingTracker.Item>..cctor
22872: 	|
22873: 	|-RVA: 0xBE695C Offset: 0xBE695C VA: 0xBE695C
22874: 	|-Array.EmptyInternalEnumerator<LightUtility.ParametricLightMeshVertex>..cctor
22875: 	|
22876: 	|-RVA: 0xBE6B3C Offset: 0xBE6B3C VA: 0xBE6B3C
22877: 	|-Array.EmptyInternalEnumerator<LightUtility.SpriteLightMeshVertex>..cctor
22878: 	|
22879: 	|-RVA: 0xBE6CFC Offset: 0xBE6CFC VA: 0xBE6CFC
22880: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.HandleData>..cctor
22881: 	|
22882: 	|-RVA: 0xBE6ED8 Offset: 0xBE6ED8 VA: 0xBE6ED8
22883: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.Lod>..cctor
22884: 	|
22885: 	|-RVA: 0xBE7090 Offset: 0xBE7090 VA: 0xBE7090
22886: 	|-Array.EmptyInternalEnumerator<LodDisUpdater.LodCheckResult>..cctor
22887: 	|
22888: 	|-RVA: 0xBE726C Offset: 0xBE726C VA: 0xBE726C
22889: 	|-Array.EmptyInternalEnumerator<LodGroupBase.LodLevel>..cctor
22890: 	|
22891: 	|-RVA: 0xBE7448 Offset: 0xBE7448 VA: 0xBE7448
22892: 	|-Array.EmptyInternalEnumerator<LodGroupBase.LodObj>..cctor
22893: 	|
22894: 	|-RVA: 0xBE7624 Offset: 0xBE7624 VA: 0xBE7624
22895: 	|-Array.EmptyInternalEnumerator<LookAtController.LookLimitedData>..cctor
22896: 	|
22897: 	|-RVA: 0xBE7804 Offset: 0xBE7804 VA: 0xBE7804
22898: 	|-Array.EmptyInternalEnumerator<NoiseSettings.TransformNoiseParams>..cctor
22899: 	|
22900: 	|-RVA: 0xBE79D4 Offset: 0xBE79D4 VA: 0xBE79D4
22901: 	|-Array.EmptyInternalEnumerator<OptData3D8Bit.LayerBuf>..cctor
22902: 	|
22903: 	|-RVA: 0xBE7B94 Offset: 0xBE7B94 VA: 0xBE7B94
22904: 	|-Array.EmptyInternalEnumerator<ParameterizedStrings.FormatParam>..cctor
22905: 	|
22906: 	|-RVA: 0xBE7D74 Offset: 0xBE7D74 VA: 0xBE7D74
---
23681: 	|-Array.BinarySearch<CurveMeshBuilder.CurveSegment2D>
23682: 	|
23683: 	|-RVA: 0x1D7C600 Offset: 0x1D7C600 VA: 0x1D7C600
23684: 	|-Array.BinarySearch<DeepReflection.PathStep>
23685: 	|
23686: 	|-RVA: 0x1D7C75C Offset: 0x1D7C75C VA: 0x1D7C75C
23687: 	|-Array.BinarySearch<FormatterLocator.FormatterInfo>
23688: 	|
23689: 	|-RVA: 0x1D7C8B8 Offset: 0x1D7C8B8 VA: 0x1D7C8B8
23690: 	|-Array.BinarySearch<FormatterLocator.FormatterLocatorInfo>
23691: 	|
23692: 	|-RVA: 0x1D7C9E0 Offset: 0x1D7C9E0 VA: 0x1D7C9E0
23693: 	|-Array.BinarySearch<GOEEntityMoveToSync.MoveSyncPacket>
23694: 	|
23695: 	|-RVA: 0x1D7CB3C Offset: 0x1D7CB3C VA: 0x1D7CB3C
23696: 	|-Array.BinarySearch<GameClientLog.LogInfo>
23697: 	|
23698: 	|-RVA: 0x1D7CC98 Offset: 0x1D7CC98 VA: 0x1D7CC98
23699: 	|-Array.BinarySearch<LodDisUpdater.LodCheckResult>
23700: 	|
23701: 	|-RVA: 0x1D7CDC4 Offset: 0x1D7CDC4 VA: 0x1D7CDC4
23702: 	|-Array.BinarySearch<LookAtController.LookLimitedData>
23703: 	|
23704: 	|-RVA: 0x1D7CF20 Offset: 0x1D7CF20 VA: 0x1D7CF20
23705: 	|-Array.BinarySearch<ParticleSystem.Particle>
23706: 	|
23707: 	|-RVA: 0x1D7D0B8 Offset: 0x1D7D0B8 VA: 0x1D7D0B8
23708: 	|-Array.BinarySearch<RenderGraphDebugData.PassDebugData>
23709: 	|
23710: 	|-RVA: 0x1D7D204 Offset: 0x1D7D204 VA: 0x1D7D204
23711: 	|-Array.BinarySearch<RenderGraphDebugData.ResourceDebugData>
23712: 	|
23713: 	|-RVA: 0x1D7D360 Offset: 0x1D7D360 VA: 0x1D7D360
23714: 	|-Array.BinarySearch<ShadowUtility.Edge>
23715: 	|
23716: 	|-RVA: 0x1D7D4BC Offset: 0x1D7D4BC VA: 0x1D7D4BC
23717: 	|-Array.BinarySearch<TexturePacker_JsonArray.Frame>
23718: 	|
23719: 	|-RVA: 0x1D7D618 Offset: 0x1D7D618 VA: 0x1D7D618
23720: 	|-Array.BinarySearch<TimeNotificationBehaviour.NotificationEntry>
23721: 	|
23722: 	|-RVA: 0x1D7D774 Offset: 0x1D7D774 VA: 0x1D7D774
23723: 	|-Array.BinarySearch<UnitySynchronizationContext.WorkRequest>
23724: 	|
23725: 	|-RVA: 0x1D7D8D0 Offset: 0x1D7D8D0 VA: 0x1D7D8D0
23726: 	|-Array.BinarySearch<XmlSchemaObjectTable.XmlSchemaObjectEntry>
23727: 	|
23728: 	|-RVA: 0x1D7D9F8 Offset: 0x1D7D9F8 VA: 0x1D7D9F8
23729: 	|-Array.BinarySearch<AutoExposureRenderer.Renderer.BufferData>
23730: 	|
23731: 	|-RVA: 0x1D7DB54 Offset: 0x1D7DB54 VA: 0x1D7DB54
23732: 	|-Array.BinarySearch<InstructionList.DebugView.InstructionView>
23733: 	|
23734: 	|-RVA: 0x1D7DCA0 Offset: 0x1D7DCA0 VA: 0x1D7DCA0
23735: 	|-Array.BinarySearch<TargetPositionCache.CacheCurve.Item>
23736: 	|
23737: 	|-RVA: 0x1D7DDFC Offset: 0x1D7DDFC VA: 0x1D7DDFC
---
24061: 	|-Array.IndexOf<CurveMeshBuilder.CurveSegment2D>
24062: 	|
24063: 	|-RVA: 0xC889CC Offset: 0xC889CC VA: 0xC889CC
24064: 	|-Array.IndexOf<DeepReflection.PathStep>
24065: 	|
24066: 	|-RVA: 0xC88B04 Offset: 0xC88B04 VA: 0xC88B04
24067: 	|-Array.IndexOf<FormatterLocator.FormatterInfo>
24068: 	|
24069: 	|-RVA: 0xC88C3C Offset: 0xC88C3C VA: 0xC88C3C
24070: 	|-Array.IndexOf<FormatterLocator.FormatterLocatorInfo>
24071: 	|
24072: 	|-RVA: 0xC88D40 Offset: 0xC88D40 VA: 0xC88D40
24073: 	|-Array.IndexOf<GOEEntityMoveToSync.MoveSyncPacket>
24074: 	|
24075: 	|-RVA: 0xC88E78 Offset: 0xC88E78 VA: 0xC88E78
24076: 	|-Array.IndexOf<GameClientLog.LogInfo>
24077: 	|
24078: 	|-RVA: 0xC88FB0 Offset: 0xC88FB0 VA: 0xC88FB0
24079: 	|-Array.IndexOf<LodDisUpdater.LodCheckResult>
24080: 	|
24081: 	|-RVA: 0xC890B8 Offset: 0xC890B8 VA: 0xC890B8
24082: 	|-Array.IndexOf<LookAtController.LookLimitedData>
24083: 	|
24084: 	|-RVA: 0xC891F0 Offset: 0xC891F0 VA: 0xC891F0
24085: 	|-Array.IndexOf<ParticleSystem.Particle>
24086: 	|
24087: 	|-RVA: 0xC89350 Offset: 0xC89350 VA: 0xC89350
24088: 	|-Array.IndexOf<RenderGraphDebugData.PassDebugData>
24089: 	|
24090: 	|-RVA: 0xC89478 Offset: 0xC89478 VA: 0xC89478
24091: 	|-Array.IndexOf<RenderGraphDebugData.ResourceDebugData>
24092: 	|
24093: 	|-RVA: 0xC895B0 Offset: 0xC895B0 VA: 0xC895B0
24094: 	|-Array.IndexOf<ShadowUtility.Edge>
24095: 	|
24096: 	|-RVA: 0xC896E8 Offset: 0xC896E8 VA: 0xC896E8
24097: 	|-Array.IndexOf<TexturePacker_JsonArray.Frame>
24098: 	|
24099: 	|-RVA: 0xC89820 Offset: 0xC89820 VA: 0xC89820
24100: 	|-Array.IndexOf<TimeNotificationBehaviour.NotificationEntry>
24101: 	|
24102: 	|-RVA: 0xC89958 Offset: 0xC89958 VA: 0xC89958
24103: 	|-Array.IndexOf<UnitySynchronizationContext.WorkRequest>
24104: 	|
24105: 	|-RVA: 0xC89A90 Offset: 0xC89A90 VA: 0xC89A90
24106: 	|-Array.IndexOf<XmlSchemaObjectTable.XmlSchemaObjectEntry>
24107: 	|
24108: 	|-RVA: 0xC89B94 Offset: 0xC89B94 VA: 0xC89B94
24109: 	|-Array.IndexOf<AutoExposureRenderer.Renderer.BufferData>
24110: 	|
24111: 	|-RVA: 0xC89CCC Offset: 0xC89CCC VA: 0xC89CCC
24112: 	|-Array.IndexOf<InstructionList.DebugView.InstructionView>
24113: 	|
24114: 	|-RVA: 0xC89DF4 Offset: 0xC89DF4 VA: 0xC89DF4
24115: 	|-Array.IndexOf<TargetPositionCache.CacheCurve.Item>
24116: 	|
24117: 	|-RVA: 0xC89F2C Offset: 0xC89F2C VA: 0xC89F2C
---
24437: 	|-Array.LastIndexOf<CurveMeshBuilder.CurveSegment2D>
24438: 	|
24439: 	|-RVA: 0xE1C39C Offset: 0xE1C39C VA: 0xE1C39C
24440: 	|-Array.LastIndexOf<DeepReflection.PathStep>
24441: 	|
24442: 	|-RVA: 0xE1C4F4 Offset: 0xE1C4F4 VA: 0xE1C4F4
24443: 	|-Array.LastIndexOf<FormatterLocator.FormatterInfo>
24444: 	|
24445: 	|-RVA: 0xE1C64C Offset: 0xE1C64C VA: 0xE1C64C
24446: 	|-Array.LastIndexOf<FormatterLocator.FormatterLocatorInfo>
24447: 	|
24448: 	|-RVA: 0xE1C778 Offset: 0xE1C778 VA: 0xE1C778
24449: 	|-Array.LastIndexOf<GOEEntityMoveToSync.MoveSyncPacket>
24450: 	|
24451: 	|-RVA: 0xE1C8D0 Offset: 0xE1C8D0 VA: 0xE1C8D0
24452: 	|-Array.LastIndexOf<GameClientLog.LogInfo>
24453: 	|
24454: 	|-RVA: 0xE1CA28 Offset: 0xE1CA28 VA: 0xE1CA28
24455: 	|-Array.LastIndexOf<LodDisUpdater.LodCheckResult>
24456: 	|
24457: 	|-RVA: 0xE1CB58 Offset: 0xE1CB58 VA: 0xE1CB58
24458: 	|-Array.LastIndexOf<LookAtController.LookLimitedData>
24459: 	|
24460: 	|-RVA: 0xE1CCB0 Offset: 0xE1CCB0 VA: 0xE1CCB0
24461: 	|-Array.LastIndexOf<ParticleSystem.Particle>
24462: 	|
24463: 	|-RVA: 0xE1CE30 Offset: 0xE1CE30 VA: 0xE1CE30
24464: 	|-Array.LastIndexOf<RenderGraphDebugData.PassDebugData>
24465: 	|
24466: 	|-RVA: 0xE1CF78 Offset: 0xE1CF78 VA: 0xE1CF78
24467: 	|-Array.LastIndexOf<RenderGraphDebugData.ResourceDebugData>
24468: 	|
24469: 	|-RVA: 0xE1D0D0 Offset: 0xE1D0D0 VA: 0xE1D0D0
24470: 	|-Array.LastIndexOf<SequenceNode.SequenceConstructPosContext>
24471: 	|
24472: 	|-RVA: 0xE1D228 Offset: 0xE1D228 VA: 0xE1D228
24473: 	|-Array.LastIndexOf<ShadowUtility.Edge>
24474: 	|
24475: 	|-RVA: 0xE1D380 Offset: 0xE1D380 VA: 0xE1D380
24476: 	|-Array.LastIndexOf<TexturePacker_JsonArray.Frame>
24477: 	|
24478: 	|-RVA: 0xE1D4D8 Offset: 0xE1D4D8 VA: 0xE1D4D8
24479: 	|-Array.LastIndexOf<TimeNotificationBehaviour.NotificationEntry>
24480: 	|
24481: 	|-RVA: 0xE1D630 Offset: 0xE1D630 VA: 0xE1D630
24482: 	|-Array.LastIndexOf<UnitySynchronizationContext.WorkRequest>
24483: 	|
24484: 	|-RVA: 0xE1D788 Offset: 0xE1D788 VA: 0xE1D788
24485: 	|-Array.LastIndexOf<XmlSchemaObjectTable.XmlSchemaObjectEntry>
24486: 	|
24487: 	|-RVA: 0xE1D8B4 Offset: 0xE1D8B4 VA: 0xE1D8B4
24488: 	|-Array.LastIndexOf<AutoExposureRenderer.Renderer.BufferData>
24489: 	|
24490: 	|-RVA: 0xE1DA0C Offset: 0xE1DA0C VA: 0xE1DA0C
24491: 	|-Array.LastIndexOf<BindingRestrictions.TestBuilder.AndNode>
24492: 	|
24493: 	|-RVA: 0xE1DB38 Offset: 0xE1DB38 VA: 0xE1DB38
---
24795: 	|-Array.Reverse<CurveMeshBuilder.CurveSegment2D>
24796: 	|
24797: 	|-RVA: 0x15EE618 Offset: 0x15EE618 VA: 0x15EE618
24798: 	|-Array.Reverse<DeepReflection.PathStep>
24799: 	|
24800: 	|-RVA: 0x15EE810 Offset: 0x15EE810 VA: 0x15EE810
24801: 	|-Array.Reverse<FormatterLocator.FormatterInfo>
24802: 	|
24803: 	|-RVA: 0x15EEA04 Offset: 0x15EEA04 VA: 0x15EEA04
24804: 	|-Array.Reverse<FormatterLocator.FormatterLocatorInfo>
24805: 	|
24806: 	|-RVA: 0x15EEBBC Offset: 0x15EEBBC VA: 0x15EEBBC
24807: 	|-Array.Reverse<GOEEntityMoveToSync.MoveSyncPacket>
24808: 	|
24809: 	|-RVA: 0x15EEDB4 Offset: 0x15EEDB4 VA: 0x15EEDB4
24810: 	|-Array.Reverse<GameClientLog.LogInfo>
24811: 	|
24812: 	|-RVA: 0x15EEFA8 Offset: 0x15EEFA8 VA: 0x15EEFA8
24813: 	|-Array.Reverse<LodDisUpdater.LodCheckResult>
24814: 	|
24815: 	|-RVA: 0x15EF160 Offset: 0x15EF160 VA: 0x15EF160
24816: 	|-Array.Reverse<LookAtController.LookLimitedData>
24817: 	|
24818: 	|-RVA: 0x15EF354 Offset: 0x15EF354 VA: 0x15EF354
24819: 	|-Array.Reverse<ParticleSystem.Particle>
24820: 	|
24821: 	|-RVA: 0x15EF57C Offset: 0x15EF57C VA: 0x15EF57C
24822: 	|-Array.Reverse<RenderGraphDebugData.PassDebugData>
24823: 	|
24824: 	|-RVA: 0x15EF750 Offset: 0x15EF750 VA: 0x15EF750
24825: 	|-Array.Reverse<RenderGraphDebugData.ResourceDebugData>
24826: 	|
24827: 	|-RVA: 0x15EF948 Offset: 0x15EF948 VA: 0x15EF948
24828: 	|-Array.Reverse<ShadowUtility.Edge>
24829: 	|
24830: 	|-RVA: 0x15EFB48 Offset: 0x15EFB48 VA: 0x15EFB48
24831: 	|-Array.Reverse<TexturePacker_JsonArray.Frame>
24832: 	|
24833: 	|-RVA: 0x15EFD40 Offset: 0x15EFD40 VA: 0x15EFD40
24834: 	|-Array.Reverse<TimeNotificationBehaviour.NotificationEntry>
24835: 	|
24836: 	|-RVA: 0x15EFF34 Offset: 0x15EFF34 VA: 0x15EFF34
24837: 	|-Array.Reverse<UnitySynchronizationContext.WorkRequest>
24838: 	|
24839: 	|-RVA: 0x15F0128 Offset: 0x15F0128 VA: 0x15F0128
24840: 	|-Array.Reverse<XmlSchemaObjectTable.XmlSchemaObjectEntry>
24841: 	|
24842: 	|-RVA: 0x15F02E0 Offset: 0x15F02E0 VA: 0x15F02E0
24843: 	|-Array.Reverse<AutoExposureRenderer.Renderer.BufferData>
24844: 	|
24845: 	|-RVA: 0x15F04D4 Offset: 0x15F04D4 VA: 0x15F04D4
24846: 	|-Array.Reverse<InstructionList.DebugView.InstructionView>
24847: 	|
24848: 	|-RVA: 0x15F06A8 Offset: 0x15F06A8 VA: 0x15F06A8
24849: 	|-Array.Reverse<TargetPositionCache.CacheCurve.Item>
24850: 	|
24851: 	|-RVA: 0x15F08A8 Offset: 0x15F08A8 VA: 0x15F08A8
---
25203: 	|-Array.Sort<DeepReflection.PathStep>
25204: 	|
25205: 	|-RVA: 0xC602BC Offset: 0xC602BC VA: 0xC602BC
25206: 	|-Array.Sort<DeferredTiler.PrePunctualLight>
25207: 	|
25208: 	|-RVA: 0xC603F8 Offset: 0xC603F8 VA: 0xC603F8
25209: 	|-Array.Sort<FormatterLocator.FormatterInfo>
25210: 	|
25211: 	|-RVA: 0xC60534 Offset: 0xC60534 VA: 0xC60534
25212: 	|-Array.Sort<FormatterLocator.FormatterLocatorInfo>
25213: 	|
25214: 	|-RVA: 0xC60670 Offset: 0xC60670 VA: 0xC60670
25215: 	|-Array.Sort<GOEEntityMoveToSync.MoveSyncPacket>
25216: 	|
25217: 	|-RVA: 0xC607AC Offset: 0xC607AC VA: 0xC607AC
25218: 	|-Array.Sort<GameClientLog.LogInfo>
25219: 	|
25220: 	|-RVA: 0xC608E8 Offset: 0xC608E8 VA: 0xC608E8
25221: 	|-Array.Sort<LodDisUpdater.LodCheckResult>
25222: 	|
25223: 	|-RVA: 0xC60A24 Offset: 0xC60A24 VA: 0xC60A24
25224: 	|-Array.Sort<LookAtController.LookLimitedData>
25225: 	|
25226: 	|-RVA: 0xC60B60 Offset: 0xC60B60 VA: 0xC60B60
25227: 	|-Array.Sort<ParticleSystem.Particle>
25228: 	|
25229: 	|-RVA: 0xC60C9C Offset: 0xC60C9C VA: 0xC60C9C
25230: 	|-Array.Sort<RenderGraphDebugData.PassDebugData>
25231: 	|
25232: 	|-RVA: 0xC60DD8 Offset: 0xC60DD8 VA: 0xC60DD8
25233: 	|-Array.Sort<RenderGraphDebugData.ResourceDebugData>
25234: 	|
25235: 	|-RVA: 0xC60F14 Offset: 0xC60F14 VA: 0xC60F14
25236: 	|-Array.Sort<ShadowUtility.Edge>
25237: 	|
25238: 	|-RVA: 0xC61050 Offset: 0xC61050 VA: 0xC61050
25239: 	|-Array.Sort<TexturePacker_JsonArray.Frame>
25240: 	|
25241: 	|-RVA: 0xC6118C Offset: 0xC6118C VA: 0xC6118C
25242: 	|-Array.Sort<TimeNotificationBehaviour.NotificationEntry>
25243: 	|
25244: 	|-RVA: 0xC612C8 Offset: 0xC612C8 VA: 0xC612C8
25245: 	|-Array.Sort<UnitySynchronizationContext.WorkRequest>
25246: 	|
25247: 	|-RVA: 0xC61404 Offset: 0xC61404 VA: 0xC61404
25248: 	|-Array.Sort<XmlSchemaObjectTable.XmlSchemaObjectEntry>
25249: 	|
25250: 	|-RVA: 0xC61540 Offset: 0xC61540 VA: 0xC61540
25251: 	|-Array.Sort<AutoExposureRenderer.Renderer.BufferData>
25252: 	|
25253: 	|-RVA: 0xC6167C Offset: 0xC6167C VA: 0xC6167C
25254: 	|-Array.Sort<InstructionList.DebugView.InstructionView>
25255: 	|
25256: 	|-RVA: 0xC617B8 Offset: 0xC617B8 VA: 0xC617B8
25257: 	|-Array.Sort<TargetPositionCache.CacheCurve.Item>
25258: 	|
25259: 	|-RVA: 0xC618F4 Offset: 0xC618F4 VA: 0xC618F4
---
26583: 	|-Array.InternalArray__IEnumerable_GetEnumerator<ExtensionRegistry.ExtensionIntPair>
26584: 	|
26585: 	|-RVA: 0xC28F64 Offset: 0xC28F64 VA: 0xC28F64
26586: 	|-Array.InternalArray__IEnumerable_GetEnumerator<FastDepthOfFieldRenderer.LayerDef>
26587: 	|
26588: 	|-RVA: 0xC29068 Offset: 0xC29068 VA: 0xC29068
26589: 	|-Array.InternalArray__IEnumerable_GetEnumerator<FormatterLocator.FormatterInfo>
26590: 	|
26591: 	|-RVA: 0xC2916C Offset: 0xC2916C VA: 0xC2916C
26592: 	|-Array.InternalArray__IEnumerable_GetEnumerator<FormatterLocator.FormatterLocatorInfo>
26593: 	|
26594: 	|-RVA: 0xC29270 Offset: 0xC29270 VA: 0xC29270
26595: 	|-Array.InternalArray__IEnumerable_GetEnumerator<GOEEntityMoveToSync.MoveSyncPacket>
26596: 	|
26597: 	|-RVA: 0xC29374 Offset: 0xC29374 VA: 0xC29374
26598: 	|-Array.InternalArray__IEnumerable_GetEnumerator<GameClientLog.LogInfo>
26599: 	|
26600: 	|-RVA: 0xC29478 Offset: 0xC29478 VA: 0xC29478
26601: 	|-Array.InternalArray__IEnumerable_GetEnumerator<Hashtable.bucket>
26602: 	|
26603: 	|-RVA: 0xC2957C Offset: 0xC2957C VA: 0xC2957C
26604: 	|-Array.InternalArray__IEnumerable_GetEnumerator<HeadingTracker.Item>
26605: 	|
26606: 	|-RVA: 0xC29680 Offset: 0xC29680 VA: 0xC29680
26607: 	|-Array.InternalArray__IEnumerable_GetEnumerator<LightUtility.ParametricLightMeshVertex>
26608: 	|
26609: 	|-RVA: 0xC29784 Offset: 0xC29784 VA: 0xC29784
26610: 	|-Array.InternalArray__IEnumerable_GetEnumerator<LightUtility.SpriteLightMeshVertex>
26611: 	|
26612: 	|-RVA: 0xC29888 Offset: 0xC29888 VA: 0xC29888
26613: 	|-Array.InternalArray__IEnumerable_GetEnumerator<LodDisUpdater.HandleData>
26614: 	|
26615: 	|-RVA: 0xC2998C Offset: 0xC2998C VA: 0xC2998C
26616: 	|-Array.InternalArray__IEnumerable_GetEnumerator<LodDisUpdater.Lod>
26617: 	|
26618: 	|-RVA: 0xC29A90 Offset: 0xC29A90 VA: 0xC29A90
26619: 	|-Array.InternalArray__IEnumerable_GetEnumerator<LodDisUpdater.LodCheckResult>
26620: 	|
26621: 	|-RVA: 0xC29B94 Offset: 0xC29B94 VA: 0xC29B94
26622: 	|-Array.InternalArray__IEnumerable_GetEnumerator<LodGroupBase.LodLevel>
26623: 	|
26624: 	|-RVA: 0xC29C98 Offset: 0xC29C98 VA: 0xC29C98
26625: 	|-Array.InternalArray__IEnumerable_GetEnumerator<LodGroupBase.LodObj>
26626: 	|
26627: 	|-RVA: 0xC29D9C Offset: 0xC29D9C VA: 0xC29D9C
26628: 	|-Array.InternalArray__IEnumerable_GetEnumerator<LookAtController.LookLimitedData>
26629: 	|
26630: 	|-RVA: 0xC29EA0 Offset: 0xC29EA0 VA: 0xC29EA0
26631: 	|-Array.InternalArray__IEnumerable_GetEnumerator<NoiseSettings.TransformNoiseParams>
26632: 	|
26633: 	|-RVA: 0xC29FA4 Offset: 0xC29FA4 VA: 0xC29FA4
26634: 	|-Array.InternalArray__IEnumerable_GetEnumerator<OptData3D8Bit.LayerBuf>
26635: 	|
26636: 	|-RVA: 0xC2A0A8 Offset: 0xC2A0A8 VA: 0xC2A0A8
26637: 	|-Array.InternalArray__IEnumerable_GetEnumerator<ParameterizedStrings.FormatParam>
26638: 	|
26639: 	|-RVA: 0xC2A1AC Offset: 0xC2A1AC VA: 0xC2A1AC
---
27914: 	|-Array.InternalArray__ICollection_Add<ExtensionRegistry.ExtensionIntPair>
27915: 	|
27916: 	|-RVA: 0xC95388 Offset: 0xC95388 VA: 0xC95388
27917: 	|-Array.InternalArray__ICollection_Add<FastDepthOfFieldRenderer.LayerDef>
27918: 	|
27919: 	|-RVA: 0xC953DC Offset: 0xC953DC VA: 0xC953DC
27920: 	|-Array.InternalArray__ICollection_Add<FormatterLocator.FormatterInfo>
27921: 	|
27922: 	|-RVA: 0xC95430 Offset: 0xC95430 VA: 0xC95430
27923: 	|-Array.InternalArray__ICollection_Add<FormatterLocator.FormatterLocatorInfo>
27924: 	|
27925: 	|-RVA: 0xC95484 Offset: 0xC95484 VA: 0xC95484
27926: 	|-Array.InternalArray__ICollection_Add<GOEEntityMoveToSync.MoveSyncPacket>
27927: 	|
27928: 	|-RVA: 0xC954D8 Offset: 0xC954D8 VA: 0xC954D8
27929: 	|-Array.InternalArray__ICollection_Add<GameClientLog.LogInfo>
27930: 	|
27931: 	|-RVA: 0xC9552C Offset: 0xC9552C VA: 0xC9552C
27932: 	|-Array.InternalArray__ICollection_Add<Hashtable.bucket>
27933: 	|
27934: 	|-RVA: 0xC95580 Offset: 0xC95580 VA: 0xC95580
27935: 	|-Array.InternalArray__ICollection_Add<HeadingTracker.Item>
27936: 	|
27937: 	|-RVA: 0xC955D4 Offset: 0xC955D4 VA: 0xC955D4
27938: 	|-Array.InternalArray__ICollection_Add<LightUtility.ParametricLightMeshVertex>
27939: 	|
27940: 	|-RVA: 0xC95628 Offset: 0xC95628 VA: 0xC95628
27941: 	|-Array.InternalArray__ICollection_Add<LightUtility.SpriteLightMeshVertex>
27942: 	|
27943: 	|-RVA: 0xC9567C Offset: 0xC9567C VA: 0xC9567C
27944: 	|-Array.InternalArray__ICollection_Add<LodDisUpdater.HandleData>
27945: 	|
27946: 	|-RVA: 0xC956D0 Offset: 0xC956D0 VA: 0xC956D0
27947: 	|-Array.InternalArray__ICollection_Add<LodDisUpdater.Lod>
27948: 	|
27949: 	|-RVA: 0xC95724 Offset: 0xC95724 VA: 0xC95724
27950: 	|-Array.InternalArray__ICollection_Add<LodDisUpdater.LodCheckResult>
27951: 	|
27952: 	|-RVA: 0xC95778 Offset: 0xC95778 VA: 0xC95778
27953: 	|-Array.InternalArray__ICollection_Add<LodGroupBase.LodLevel>
27954: 	|
27955: 	|-RVA: 0xC957CC Offset: 0xC957CC VA: 0xC957CC
27956: 	|-Array.InternalArray__ICollection_Add<LodGroupBase.LodObj>
27957: 	|
27958: 	|-RVA: 0xC95820 Offset: 0xC95820 VA: 0xC95820
27959: 	|-Array.InternalArray__ICollection_Add<LookAtController.LookLimitedData>
27960: 	|
27961: 	|-RVA: 0xC95874 Offset: 0xC95874 VA: 0xC95874
27962: 	|-Array.InternalArray__ICollection_Add<NoiseSettings.TransformNoiseParams>
27963: 	|
27964: 	|-RVA: 0xC958C8 Offset: 0xC958C8 VA: 0xC958C8
27965: 	|-Array.InternalArray__ICollection_Add<OptData3D8Bit.LayerBuf>
27966: 	|
27967: 	|-RVA: 0xC9591C Offset: 0xC9591C VA: 0xC9591C
27968: 	|-Array.InternalArray__ICollection_Add<ParameterizedStrings.FormatParam>
27969: 	|
27970: 	|-RVA: 0xC95970 Offset: 0xC95970 VA: 0xC95970
---
29242: 	|-Array.InternalArray__ICollection_Remove<ExtensionRegistry.ExtensionIntPair>
29243: 	|
29244: 	|-RVA: 0xC0FAD0 Offset: 0xC0FAD0 VA: 0xC0FAD0
29245: 	|-Array.InternalArray__ICollection_Remove<FastDepthOfFieldRenderer.LayerDef>
29246: 	|
29247: 	|-RVA: 0xC0FB24 Offset: 0xC0FB24 VA: 0xC0FB24
29248: 	|-Array.InternalArray__ICollection_Remove<FormatterLocator.FormatterInfo>
29249: 	|
29250: 	|-RVA: 0xC0FB78 Offset: 0xC0FB78 VA: 0xC0FB78
29251: 	|-Array.InternalArray__ICollection_Remove<FormatterLocator.FormatterLocatorInfo>
29252: 	|
29253: 	|-RVA: 0xC0FBCC Offset: 0xC0FBCC VA: 0xC0FBCC
29254: 	|-Array.InternalArray__ICollection_Remove<GOEEntityMoveToSync.MoveSyncPacket>
29255: 	|
29256: 	|-RVA: 0xC0FC20 Offset: 0xC0FC20 VA: 0xC0FC20
29257: 	|-Array.InternalArray__ICollection_Remove<GameClientLog.LogInfo>
29258: 	|
29259: 	|-RVA: 0xC0FC74 Offset: 0xC0FC74 VA: 0xC0FC74
29260: 	|-Array.InternalArray__ICollection_Remove<Hashtable.bucket>
29261: 	|
29262: 	|-RVA: 0xC0FCC8 Offset: 0xC0FCC8 VA: 0xC0FCC8
29263: 	|-Array.InternalArray__ICollection_Remove<HeadingTracker.Item>
29264: 	|
29265: 	|-RVA: 0xC0FD1C Offset: 0xC0FD1C VA: 0xC0FD1C
29266: 	|-Array.InternalArray__ICollection_Remove<LightUtility.ParametricLightMeshVertex>
29267: 	|
29268: 	|-RVA: 0xC0FD70 Offset: 0xC0FD70 VA: 0xC0FD70
29269: 	|-Array.InternalArray__ICollection_Remove<LightUtility.SpriteLightMeshVertex>
29270: 	|
29271: 	|-RVA: 0xC0FDC4 Offset: 0xC0FDC4 VA: 0xC0FDC4
29272: 	|-Array.InternalArray__ICollection_Remove<LodDisUpdater.HandleData>
29273: 	|
29274: 	|-RVA: 0xC0FE18 Offset: 0xC0FE18 VA: 0xC0FE18
29275: 	|-Array.InternalArray__ICollection_Remove<LodDisUpdater.Lod>
29276: 	|
29277: 	|-RVA: 0xC0FE6C Offset: 0xC0FE6C VA: 0xC0FE6C
29278: 	|-Array.InternalArray__ICollection_Remove<LodDisUpdater.LodCheckResult>
29279: 	|
29280: 	|-RVA: 0xC0FEC0 Offset: 0xC0FEC0 VA: 0xC0FEC0
29281: 	|-Array.InternalArray__ICollection_Remove<LodGroupBase.LodLevel>
29282: 	|
29283: 	|-RVA: 0xC0FF14 Offset: 0xC0FF14 VA: 0xC0FF14
29284: 	|-Array.InternalArray__ICollection_Remove<LodGroupBase.LodObj>
29285: 	|
29286: 	|-RVA: 0xC0FF68 Offset: 0xC0FF68 VA: 0xC0FF68
29287: 	|-Array.InternalArray__ICollection_Remove<LookAtController.LookLimitedData>
29288: 	|
29289: 	|-RVA: 0xC0FFBC Offset: 0xC0FFBC VA: 0xC0FFBC
29290: 	|-Array.InternalArray__ICollection_Remove<NoiseSettings.TransformNoiseParams>
29291: 	|
29292: 	|-RVA: 0xC10010 Offset: 0xC10010 VA: 0xC10010
29293: 	|-Array.InternalArray__ICollection_Remove<OptData3D8Bit.LayerBuf>
29294: 	|
29295: 	|-RVA: 0xC10064 Offset: 0xC10064 VA: 0xC10064
29296: 	|-Array.InternalArray__ICollection_Remove<ParameterizedStrings.FormatParam>
29297: 	|
29298: 	|-RVA: 0xC100B8 Offset: 0xC100B8 VA: 0xC100B8
---
30570: 	|-Array.InternalArray__ICollection_Contains<ExtensionRegistry.ExtensionIntPair>
30571: 	|
30572: 	|-RVA: 0xBF68BC Offset: 0xBF68BC VA: 0xBF68BC
30573: 	|-Array.InternalArray__ICollection_Contains<FastDepthOfFieldRenderer.LayerDef>
30574: 	|
30575: 	|-RVA: 0xBF6A54 Offset: 0xBF6A54 VA: 0xBF6A54
30576: 	|-Array.InternalArray__ICollection_Contains<FormatterLocator.FormatterInfo>
30577: 	|
30578: 	|-RVA: 0xBF6BEC Offset: 0xBF6BEC VA: 0xBF6BEC
30579: 	|-Array.InternalArray__ICollection_Contains<FormatterLocator.FormatterLocatorInfo>
30580: 	|
30581: 	|-RVA: 0xBF6D70 Offset: 0xBF6D70 VA: 0xBF6D70
30582: 	|-Array.InternalArray__ICollection_Contains<GOEEntityMoveToSync.MoveSyncPacket>
30583: 	|
30584: 	|-RVA: 0xBF6EC0 Offset: 0xBF6EC0 VA: 0xBF6EC0
30585: 	|-Array.InternalArray__ICollection_Contains<GameClientLog.LogInfo>
30586: 	|
30587: 	|-RVA: 0xBF7058 Offset: 0xBF7058 VA: 0xBF7058
30588: 	|-Array.InternalArray__ICollection_Contains<Hashtable.bucket>
30589: 	|
30590: 	|-RVA: 0xBF71F0 Offset: 0xBF71F0 VA: 0xBF71F0
30591: 	|-Array.InternalArray__ICollection_Contains<HeadingTracker.Item>
30592: 	|
30593: 	|-RVA: 0xBF7388 Offset: 0xBF7388 VA: 0xBF7388
30594: 	|-Array.InternalArray__ICollection_Contains<LightUtility.ParametricLightMeshVertex>
30595: 	|
30596: 	|-RVA: 0xBF7524 Offset: 0xBF7524 VA: 0xBF7524
30597: 	|-Array.InternalArray__ICollection_Contains<LightUtility.SpriteLightMeshVertex>
30598: 	|
30599: 	|-RVA: 0xBF76C8 Offset: 0xBF76C8 VA: 0xBF76C8
30600: 	|-Array.InternalArray__ICollection_Contains<LodDisUpdater.HandleData>
30601: 	|
30602: 	|-RVA: 0xBF784C Offset: 0xBF784C VA: 0xBF784C
30603: 	|-Array.InternalArray__ICollection_Contains<LodDisUpdater.Lod>
30604: 	|
30605: 	|-RVA: 0xBF79E4 Offset: 0xBF79E4 VA: 0xBF79E4
30606: 	|-Array.InternalArray__ICollection_Contains<LodDisUpdater.LodCheckResult>
30607: 	|
30608: 	|-RVA: 0xBF7B64 Offset: 0xBF7B64 VA: 0xBF7B64
30609: 	|-Array.InternalArray__ICollection_Contains<LodGroupBase.LodLevel>
30610: 	|
30611: 	|-RVA: 0xBF7D08 Offset: 0xBF7D08 VA: 0xBF7D08
30612: 	|-Array.InternalArray__ICollection_Contains<LodGroupBase.LodObj>
30613: 	|
30614: 	|-RVA: 0xBF7EA0 Offset: 0xBF7EA0 VA: 0xBF7EA0
30615: 	|-Array.InternalArray__ICollection_Contains<LookAtController.LookLimitedData>
30616: 	|
30617: 	|-RVA: 0xBF8038 Offset: 0xBF8038 VA: 0xBF8038
30618: 	|-Array.InternalArray__ICollection_Contains<NoiseSettings.TransformNoiseParams>
30619: 	|
30620: 	|-RVA: 0xBF81DC Offset: 0xBF81DC VA: 0xBF81DC
30621: 	|-Array.InternalArray__ICollection_Contains<OptData3D8Bit.LayerBuf>
30622: 	|
30623: 	|-RVA: 0xBF8364 Offset: 0xBF8364 VA: 0xBF8364
30624: 	|-Array.InternalArray__ICollection_Contains<ParameterizedStrings.FormatParam>
30625: 	|
30626: 	|-RVA: 0xBF84E8 Offset: 0xBF84E8 VA: 0xBF84E8
---
31898: 	|-Array.InternalArray__ICollection_CopyTo<ExtensionRegistry.ExtensionIntPair>
31899: 	|
31900: 	|-RVA: 0xC06530 Offset: 0xC06530 VA: 0xC06530
31901: 	|-Array.InternalArray__ICollection_CopyTo<FastDepthOfFieldRenderer.LayerDef>
31902: 	|
31903: 	|-RVA: 0xC06598 Offset: 0xC06598 VA: 0xC06598
31904: 	|-Array.InternalArray__ICollection_CopyTo<FormatterLocator.FormatterInfo>
31905: 	|
31906: 	|-RVA: 0xC06600 Offset: 0xC06600 VA: 0xC06600
31907: 	|-Array.InternalArray__ICollection_CopyTo<FormatterLocator.FormatterLocatorInfo>
31908: 	|
31909: 	|-RVA: 0xC06668 Offset: 0xC06668 VA: 0xC06668
31910: 	|-Array.InternalArray__ICollection_CopyTo<GOEEntityMoveToSync.MoveSyncPacket>
31911: 	|
31912: 	|-RVA: 0xC066D0 Offset: 0xC066D0 VA: 0xC066D0
31913: 	|-Array.InternalArray__ICollection_CopyTo<GameClientLog.LogInfo>
31914: 	|
31915: 	|-RVA: 0xC06738 Offset: 0xC06738 VA: 0xC06738
31916: 	|-Array.InternalArray__ICollection_CopyTo<Hashtable.bucket>
31917: 	|
31918: 	|-RVA: 0xC067A0 Offset: 0xC067A0 VA: 0xC067A0
31919: 	|-Array.InternalArray__ICollection_CopyTo<HeadingTracker.Item>
31920: 	|
31921: 	|-RVA: 0xC06808 Offset: 0xC06808 VA: 0xC06808
31922: 	|-Array.InternalArray__ICollection_CopyTo<LightUtility.ParametricLightMeshVertex>
31923: 	|
31924: 	|-RVA: 0xC06870 Offset: 0xC06870 VA: 0xC06870
31925: 	|-Array.InternalArray__ICollection_CopyTo<LightUtility.SpriteLightMeshVertex>
31926: 	|
31927: 	|-RVA: 0xC068D8 Offset: 0xC068D8 VA: 0xC068D8
31928: 	|-Array.InternalArray__ICollection_CopyTo<LodDisUpdater.HandleData>
31929: 	|
31930: 	|-RVA: 0xC06940 Offset: 0xC06940 VA: 0xC06940
31931: 	|-Array.InternalArray__ICollection_CopyTo<LodDisUpdater.Lod>
31932: 	|
31933: 	|-RVA: 0xC069A8 Offset: 0xC069A8 VA: 0xC069A8
31934: 	|-Array.InternalArray__ICollection_CopyTo<LodDisUpdater.LodCheckResult>
31935: 	|
31936: 	|-RVA: 0xC06A10 Offset: 0xC06A10 VA: 0xC06A10
31937: 	|-Array.InternalArray__ICollection_CopyTo<LodGroupBase.LodLevel>
31938: 	|
31939: 	|-RVA: 0xC06A78 Offset: 0xC06A78 VA: 0xC06A78
31940: 	|-Array.InternalArray__ICollection_CopyTo<LodGroupBase.LodObj>
31941: 	|
31942: 	|-RVA: 0xC06AE0 Offset: 0xC06AE0 VA: 0xC06AE0
31943: 	|-Array.InternalArray__ICollection_CopyTo<LookAtController.LookLimitedData>
31944: 	|
31945: 	|-RVA: 0xC06B48 Offset: 0xC06B48 VA: 0xC06B48
31946: 	|-Array.InternalArray__ICollection_CopyTo<NoiseSettings.TransformNoiseParams>
31947: 	|
31948: 	|-RVA: 0xC06BB0 Offset: 0xC06BB0 VA: 0xC06BB0
31949: 	|-Array.InternalArray__ICollection_CopyTo<OptData3D8Bit.LayerBuf>
31950: 	|
31951: 	|-RVA: 0xC06C18 Offset: 0xC06C18 VA: 0xC06C18
31952: 	|-Array.InternalArray__ICollection_CopyTo<ParameterizedStrings.FormatParam>
31953: 	|
31954: 	|-RVA: 0xC06C80 Offset: 0xC06C80 VA: 0xC06C80
---
33226: 	|-Array.InternalArray__IReadOnlyList_get_Item<ExtensionRegistry.ExtensionIntPair>
33227: 	|
33228: 	|-RVA: 0xC3E014 Offset: 0xC3E014 VA: 0xC3E014
33229: 	|-Array.InternalArray__IReadOnlyList_get_Item<FastDepthOfFieldRenderer.LayerDef>
33230: 	|
33231: 	|-RVA: 0xC3E0DC Offset: 0xC3E0DC VA: 0xC3E0DC
33232: 	|-Array.InternalArray__IReadOnlyList_get_Item<FormatterLocator.FormatterInfo>
33233: 	|
33234: 	|-RVA: 0xC3E19C Offset: 0xC3E19C VA: 0xC3E19C
33235: 	|-Array.InternalArray__IReadOnlyList_get_Item<FormatterLocator.FormatterLocatorInfo>
33236: 	|
33237: 	|-RVA: 0xC3E248 Offset: 0xC3E248 VA: 0xC3E248
33238: 	|-Array.InternalArray__IReadOnlyList_get_Item<GOEEntityMoveToSync.MoveSyncPacket>
33239: 	|
33240: 	|-RVA: 0xC3E314 Offset: 0xC3E314 VA: 0xC3E314
33241: 	|-Array.InternalArray__IReadOnlyList_get_Item<GameClientLog.LogInfo>
33242: 	|
33243: 	|-RVA: 0xC3E3D4 Offset: 0xC3E3D4 VA: 0xC3E3D4
33244: 	|-Array.InternalArray__IReadOnlyList_get_Item<Hashtable.bucket>
33245: 	|
33246: 	|-RVA: 0xC3E494 Offset: 0xC3E494 VA: 0xC3E494
33247: 	|-Array.InternalArray__IReadOnlyList_get_Item<HeadingTracker.Item>
33248: 	|
33249: 	|-RVA: 0xC3E55C Offset: 0xC3E55C VA: 0xC3E55C
33250: 	|-Array.InternalArray__IReadOnlyList_get_Item<LightUtility.ParametricLightMeshVertex>
33251: 	|
33252: 	|-RVA: 0xC3E628 Offset: 0xC3E628 VA: 0xC3E628
33253: 	|-Array.InternalArray__IReadOnlyList_get_Item<LightUtility.SpriteLightMeshVertex>
33254: 	|
33255: 	|-RVA: 0xC3E6FC Offset: 0xC3E6FC VA: 0xC3E6FC
33256: 	|-Array.InternalArray__IReadOnlyList_get_Item<LodDisUpdater.HandleData>
33257: 	|
33258: 	|-RVA: 0xC3E7A8 Offset: 0xC3E7A8 VA: 0xC3E7A8
33259: 	|-Array.InternalArray__IReadOnlyList_get_Item<LodDisUpdater.Lod>
33260: 	|
33261: 	|-RVA: 0xC3E868 Offset: 0xC3E868 VA: 0xC3E868
33262: 	|-Array.InternalArray__IReadOnlyList_get_Item<LodDisUpdater.LodCheckResult>
33263: 	|
33264: 	|-RVA: 0xC3E914 Offset: 0xC3E914 VA: 0xC3E914
33265: 	|-Array.InternalArray__IReadOnlyList_get_Item<LodGroupBase.LodLevel>
33266: 	|
33267: 	|-RVA: 0xC3E9E0 Offset: 0xC3E9E0 VA: 0xC3E9E0
33268: 	|-Array.InternalArray__IReadOnlyList_get_Item<LodGroupBase.LodObj>
33269: 	|
33270: 	|-RVA: 0xC3EAA0 Offset: 0xC3EAA0 VA: 0xC3EAA0
33271: 	|-Array.InternalArray__IReadOnlyList_get_Item<LookAtController.LookLimitedData>
33272: 	|
33273: 	|-RVA: 0xC3EB60 Offset: 0xC3EB60 VA: 0xC3EB60
33274: 	|-Array.InternalArray__IReadOnlyList_get_Item<NoiseSettings.TransformNoiseParams>
33275: 	|
33276: 	|-RVA: 0xC3EC34 Offset: 0xC3EC34 VA: 0xC3EC34
33277: 	|-Array.InternalArray__IReadOnlyList_get_Item<OptData3D8Bit.LayerBuf>
33278: 	|
33279: 	|-RVA: 0xC3ECF4 Offset: 0xC3ECF4 VA: 0xC3ECF4
33280: 	|-Array.InternalArray__IReadOnlyList_get_Item<ParameterizedStrings.FormatParam>
33281: 	|
33282: 	|-RVA: 0xC3EDA0 Offset: 0xC3EDA0 VA: 0xC3EDA0
---
34557: 	|-Array.InternalArray__Insert<ExtensionRegistry.ExtensionIntPair>
34558: 	|
34559: 	|-RVA: 0xCDF6E4 Offset: 0xCDF6E4 VA: 0xCDF6E4
34560: 	|-Array.InternalArray__Insert<FastDepthOfFieldRenderer.LayerDef>
34561: 	|
34562: 	|-RVA: 0xCDF738 Offset: 0xCDF738 VA: 0xCDF738
34563: 	|-Array.InternalArray__Insert<FormatterLocator.FormatterInfo>
34564: 	|
34565: 	|-RVA: 0xCDF78C Offset: 0xCDF78C VA: 0xCDF78C
34566: 	|-Array.InternalArray__Insert<FormatterLocator.FormatterLocatorInfo>
34567: 	|
34568: 	|-RVA: 0xCDF7E0 Offset: 0xCDF7E0 VA: 0xCDF7E0
34569: 	|-Array.InternalArray__Insert<GOEEntityMoveToSync.MoveSyncPacket>
34570: 	|
34571: 	|-RVA: 0xCDF834 Offset: 0xCDF834 VA: 0xCDF834
34572: 	|-Array.InternalArray__Insert<GameClientLog.LogInfo>
34573: 	|
34574: 	|-RVA: 0xCDF888 Offset: 0xCDF888 VA: 0xCDF888
34575: 	|-Array.InternalArray__Insert<Hashtable.bucket>
34576: 	|
34577: 	|-RVA: 0xCDF8DC Offset: 0xCDF8DC VA: 0xCDF8DC
34578: 	|-Array.InternalArray__Insert<HeadingTracker.Item>
34579: 	|
34580: 	|-RVA: 0xCDF930 Offset: 0xCDF930 VA: 0xCDF930
34581: 	|-Array.InternalArray__Insert<LightUtility.ParametricLightMeshVertex>
34582: 	|
34583: 	|-RVA: 0xCDF984 Offset: 0xCDF984 VA: 0xCDF984
34584: 	|-Array.InternalArray__Insert<LightUtility.SpriteLightMeshVertex>
34585: 	|
34586: 	|-RVA: 0xCDF9D8 Offset: 0xCDF9D8 VA: 0xCDF9D8
34587: 	|-Array.InternalArray__Insert<LodDisUpdater.HandleData>
34588: 	|
34589: 	|-RVA: 0xCDFA2C Offset: 0xCDFA2C VA: 0xCDFA2C
34590: 	|-Array.InternalArray__Insert<LodDisUpdater.Lod>
34591: 	|
34592: 	|-RVA: 0xCDFA80 Offset: 0xCDFA80 VA: 0xCDFA80
34593: 	|-Array.InternalArray__Insert<LodDisUpdater.LodCheckResult>
34594: 	|
34595: 	|-RVA: 0xCDFAD4 Offset: 0xCDFAD4 VA: 0xCDFAD4
34596: 	|-Array.InternalArray__Insert<LodGroupBase.LodLevel>
34597: 	|
34598: 	|-RVA: 0xCDFB28 Offset: 0xCDFB28 VA: 0xCDFB28
34599: 	|-Array.InternalArray__Insert<LodGroupBase.LodObj>
34600: 	|
34601: 	|-RVA: 0xCDFB7C Offset: 0xCDFB7C VA: 0xCDFB7C
34602: 	|-Array.InternalArray__Insert<LookAtController.LookLimitedData>
34603: 	|
34604: 	|-RVA: 0xCDFBD0 Offset: 0xCDFBD0 VA: 0xCDFBD0
34605: 	|-Array.InternalArray__Insert<NoiseSettings.TransformNoiseParams>
34606: 	|
34607: 	|-RVA: 0xCDFC24 Offset: 0xCDFC24 VA: 0xCDFC24
34608: 	|-Array.InternalArray__Insert<OptData3D8Bit.LayerBuf>
34609: 	|
34610: 	|-RVA: 0xCDFC78 Offset: 0xCDFC78 VA: 0xCDFC78
34611: 	|-Array.InternalArray__Insert<ParameterizedStrings.FormatParam>
34612: 	|
34613: 	|-RVA: 0xCDFCCC Offset: 0xCDFCCC VA: 0xCDFCCC
---
35888: 	|-Array.InternalArray__IndexOf<ExtensionRegistry.ExtensionIntPair>
35889: 	|
35890: 	|-RVA: 0xFCDCDC Offset: 0xFCDCDC VA: 0xFCDCDC
35891: 	|-Array.InternalArray__IndexOf<FastDepthOfFieldRenderer.LayerDef>
35892: 	|
35893: 	|-RVA: 0xFCDE80 Offset: 0xFCDE80 VA: 0xFCDE80
35894: 	|-Array.InternalArray__IndexOf<FormatterLocator.FormatterInfo>
35895: 	|
35896: 	|-RVA: 0xFCE024 Offset: 0xFCE024 VA: 0xFCE024
35897: 	|-Array.InternalArray__IndexOf<FormatterLocator.FormatterLocatorInfo>
35898: 	|
35899: 	|-RVA: 0xFCE1BC Offset: 0xFCE1BC VA: 0xFCE1BC
35900: 	|-Array.InternalArray__IndexOf<GOEEntityMoveToSync.MoveSyncPacket>
35901: 	|
35902: 	|-RVA: 0xFCE318 Offset: 0xFCE318 VA: 0xFCE318
35903: 	|-Array.InternalArray__IndexOf<GameClientLog.LogInfo>
35904: 	|
35905: 	|-RVA: 0xFCE4BC Offset: 0xFCE4BC VA: 0xFCE4BC
35906: 	|-Array.InternalArray__IndexOf<Hashtable.bucket>
35907: 	|
35908: 	|-RVA: 0xFCE660 Offset: 0xFCE660 VA: 0xFCE660
35909: 	|-Array.InternalArray__IndexOf<HeadingTracker.Item>
35910: 	|
35911: 	|-RVA: 0xFCE804 Offset: 0xFCE804 VA: 0xFCE804
35912: 	|-Array.InternalArray__IndexOf<LightUtility.ParametricLightMeshVertex>
35913: 	|
35914: 	|-RVA: 0xFCE9AC Offset: 0xFCE9AC VA: 0xFCE9AC
35915: 	|-Array.InternalArray__IndexOf<LightUtility.SpriteLightMeshVertex>
35916: 	|
35917: 	|-RVA: 0xFCEB54 Offset: 0xFCEB54 VA: 0xFCEB54
35918: 	|-Array.InternalArray__IndexOf<LodDisUpdater.HandleData>
35919: 	|
35920: 	|-RVA: 0xFCECEC Offset: 0xFCECEC VA: 0xFCECEC
35921: 	|-Array.InternalArray__IndexOf<LodDisUpdater.Lod>
35922: 	|
35923: 	|-RVA: 0xFCEE90 Offset: 0xFCEE90 VA: 0xFCEE90
35924: 	|-Array.InternalArray__IndexOf<LodDisUpdater.LodCheckResult>
35925: 	|
35926: 	|-RVA: 0xFCF01C Offset: 0xFCF01C VA: 0xFCF01C
35927: 	|-Array.InternalArray__IndexOf<LodGroupBase.LodLevel>
35928: 	|
35929: 	|-RVA: 0xFCF1C4 Offset: 0xFCF1C4 VA: 0xFCF1C4
35930: 	|-Array.InternalArray__IndexOf<LodGroupBase.LodObj>
35931: 	|
35932: 	|-RVA: 0xFCF368 Offset: 0xFCF368 VA: 0xFCF368
35933: 	|-Array.InternalArray__IndexOf<LookAtController.LookLimitedData>
35934: 	|
35935: 	|-RVA: 0xFCF50C Offset: 0xFCF50C VA: 0xFCF50C
35936: 	|-Array.InternalArray__IndexOf<NoiseSettings.TransformNoiseParams>
35937: 	|
35938: 	|-RVA: 0xFCF6B4 Offset: 0xFCF6B4 VA: 0xFCF6B4
35939: 	|-Array.InternalArray__IndexOf<OptData3D8Bit.LayerBuf>
35940: 	|
35941: 	|-RVA: 0xFCF848 Offset: 0xFCF848 VA: 0xFCF848
35942: 	|-Array.InternalArray__IndexOf<ParameterizedStrings.FormatParam>
35943: 	|
35944: 	|-RVA: 0xFCF9E0 Offset: 0xFCF9E0 VA: 0xFCF9E0
---
37216: 	|-Array.InternalArray__get_Item<ExtensionRegistry.ExtensionIntPair>
37217: 	|
37218: 	|-RVA: 0xCF1C44 Offset: 0xCF1C44 VA: 0xCF1C44
37219: 	|-Array.InternalArray__get_Item<FastDepthOfFieldRenderer.LayerDef>
37220: 	|
37221: 	|-RVA: 0xCF1D0C Offset: 0xCF1D0C VA: 0xCF1D0C
37222: 	|-Array.InternalArray__get_Item<FormatterLocator.FormatterInfo>
37223: 	|
37224: 	|-RVA: 0xCF1DCC Offset: 0xCF1DCC VA: 0xCF1DCC
37225: 	|-Array.InternalArray__get_Item<FormatterLocator.FormatterLocatorInfo>
37226: 	|
37227: 	|-RVA: 0xCF1E78 Offset: 0xCF1E78 VA: 0xCF1E78
37228: 	|-Array.InternalArray__get_Item<GOEEntityMoveToSync.MoveSyncPacket>
37229: 	|
37230: 	|-RVA: 0xCF1F44 Offset: 0xCF1F44 VA: 0xCF1F44
37231: 	|-Array.InternalArray__get_Item<GameClientLog.LogInfo>
37232: 	|
37233: 	|-RVA: 0xCF2004 Offset: 0xCF2004 VA: 0xCF2004
37234: 	|-Array.InternalArray__get_Item<Hashtable.bucket>
37235: 	|
37236: 	|-RVA: 0xCF20C4 Offset: 0xCF20C4 VA: 0xCF20C4
37237: 	|-Array.InternalArray__get_Item<HeadingTracker.Item>
37238: 	|
37239: 	|-RVA: 0xCF218C Offset: 0xCF218C VA: 0xCF218C
37240: 	|-Array.InternalArray__get_Item<LightUtility.ParametricLightMeshVertex>
37241: 	|
37242: 	|-RVA: 0xCF2258 Offset: 0xCF2258 VA: 0xCF2258
37243: 	|-Array.InternalArray__get_Item<LightUtility.SpriteLightMeshVertex>
37244: 	|
37245: 	|-RVA: 0xCF232C Offset: 0xCF232C VA: 0xCF232C
37246: 	|-Array.InternalArray__get_Item<LodDisUpdater.HandleData>
37247: 	|
37248: 	|-RVA: 0xCF23D8 Offset: 0xCF23D8 VA: 0xCF23D8
37249: 	|-Array.InternalArray__get_Item<LodDisUpdater.Lod>
37250: 	|
37251: 	|-RVA: 0xCF2498 Offset: 0xCF2498 VA: 0xCF2498
37252: 	|-Array.InternalArray__get_Item<LodDisUpdater.LodCheckResult>
37253: 	|
37254: 	|-RVA: 0xCF2544 Offset: 0xCF2544 VA: 0xCF2544
37255: 	|-Array.InternalArray__get_Item<LodGroupBase.LodLevel>
37256: 	|
37257: 	|-RVA: 0xCF2610 Offset: 0xCF2610 VA: 0xCF2610
37258: 	|-Array.InternalArray__get_Item<LodGroupBase.LodObj>
37259: 	|
37260: 	|-RVA: 0xCF26D0 Offset: 0xCF26D0 VA: 0xCF26D0
37261: 	|-Array.InternalArray__get_Item<LookAtController.LookLimitedData>
37262: 	|
37263: 	|-RVA: 0xCF2790 Offset: 0xCF2790 VA: 0xCF2790
37264: 	|-Array.InternalArray__get_Item<NoiseSettings.TransformNoiseParams>
37265: 	|
37266: 	|-RVA: 0xCF2864 Offset: 0xCF2864 VA: 0xCF2864
37267: 	|-Array.InternalArray__get_Item<OptData3D8Bit.LayerBuf>
37268: 	|
37269: 	|-RVA: 0xCF2924 Offset: 0xCF2924 VA: 0xCF2924
37270: 	|-Array.InternalArray__get_Item<ParameterizedStrings.FormatParam>
37271: 	|
37272: 	|-RVA: 0xCF29D0 Offset: 0xCF29D0 VA: 0xCF29D0
---
38544: 	|-Array.InternalArray__set_Item<ExtensionRegistry.ExtensionIntPair>
38545: 	|
38546: 	|-RVA: 0xE0F0BC Offset: 0xE0F0BC VA: 0xE0F0BC
38547: 	|-Array.InternalArray__set_Item<FastDepthOfFieldRenderer.LayerDef>
38548: 	|
38549: 	|-RVA: 0xE0F248 Offset: 0xE0F248 VA: 0xE0F248
38550: 	|-Array.InternalArray__set_Item<FormatterLocator.FormatterInfo>
38551: 	|
38552: 	|-RVA: 0xE0F3D4 Offset: 0xE0F3D4 VA: 0xE0F3D4
38553: 	|-Array.InternalArray__set_Item<FormatterLocator.FormatterLocatorInfo>
38554: 	|
38555: 	|-RVA: 0xE0F540 Offset: 0xE0F540 VA: 0xE0F540
38556: 	|-Array.InternalArray__set_Item<GOEEntityMoveToSync.MoveSyncPacket>
38557: 	|
38558: 	|-RVA: 0xE0F6CC Offset: 0xE0F6CC VA: 0xE0F6CC
38559: 	|-Array.InternalArray__set_Item<GameClientLog.LogInfo>
38560: 	|
38561: 	|-RVA: 0xE0F858 Offset: 0xE0F858 VA: 0xE0F858
38562: 	|-Array.InternalArray__set_Item<Hashtable.bucket>
38563: 	|
38564: 	|-RVA: 0xE0F9E4 Offset: 0xE0F9E4 VA: 0xE0F9E4
38565: 	|-Array.InternalArray__set_Item<HeadingTracker.Item>
38566: 	|
38567: 	|-RVA: 0xE0FB70 Offset: 0xE0FB70 VA: 0xE0FB70
38568: 	|-Array.InternalArray__set_Item<LightUtility.ParametricLightMeshVertex>
38569: 	|
38570: 	|-RVA: 0xE0FCFC Offset: 0xE0FCFC VA: 0xE0FCFC
38571: 	|-Array.InternalArray__set_Item<LightUtility.SpriteLightMeshVertex>
38572: 	|
38573: 	|-RVA: 0xE0FE88 Offset: 0xE0FE88 VA: 0xE0FE88
38574: 	|-Array.InternalArray__set_Item<LodDisUpdater.HandleData>
38575: 	|
38576: 	|-RVA: 0xE0FFF4 Offset: 0xE0FFF4 VA: 0xE0FFF4
38577: 	|-Array.InternalArray__set_Item<LodDisUpdater.Lod>
38578: 	|
38579: 	|-RVA: 0xE10180 Offset: 0xE10180 VA: 0xE10180
38580: 	|-Array.InternalArray__set_Item<LodDisUpdater.LodCheckResult>
38581: 	|
38582: 	|-RVA: 0xE102EC Offset: 0xE102EC VA: 0xE102EC
38583: 	|-Array.InternalArray__set_Item<LodGroupBase.LodLevel>
38584: 	|
38585: 	|-RVA: 0xE10478 Offset: 0xE10478 VA: 0xE10478
38586: 	|-Array.InternalArray__set_Item<LodGroupBase.LodObj>
38587: 	|
38588: 	|-RVA: 0xE10604 Offset: 0xE10604 VA: 0xE10604
38589: 	|-Array.InternalArray__set_Item<LookAtController.LookLimitedData>
38590: 	|
38591: 	|-RVA: 0xE10790 Offset: 0xE10790 VA: 0xE10790
38592: 	|-Array.InternalArray__set_Item<NoiseSettings.TransformNoiseParams>
38593: 	|
38594: 	|-RVA: 0xE1091C Offset: 0xE1091C VA: 0xE1091C
38595: 	|-Array.InternalArray__set_Item<OptData3D8Bit.LayerBuf>
38596: 	|
38597: 	|-RVA: 0xE10AA0 Offset: 0xE10AA0 VA: 0xE10AA0
38598: 	|-Array.InternalArray__set_Item<ParameterizedStrings.FormatParam>
38599: 	|
38600: 	|-RVA: 0xE10C0C Offset: 0xE10C0C VA: 0xE10C0C
---
39196: 	|-Array.IndexOfImpl<CurveMeshBuilder.CurveSegment2D>
39197: 	|
39198: 	|-RVA: 0xC8CC88 Offset: 0xC8CC88 VA: 0xC8CC88
39199: 	|-Array.IndexOfImpl<DeepReflection.PathStep>
39200: 	|
39201: 	|-RVA: 0xC8CD1C Offset: 0xC8CD1C VA: 0xC8CD1C
39202: 	|-Array.IndexOfImpl<FormatterLocator.FormatterInfo>
39203: 	|
39204: 	|-RVA: 0xC8CDB0 Offset: 0xC8CDB0 VA: 0xC8CDB0
39205: 	|-Array.IndexOfImpl<FormatterLocator.FormatterLocatorInfo>
39206: 	|
39207: 	|-RVA: 0xC8CE24 Offset: 0xC8CE24 VA: 0xC8CE24
39208: 	|-Array.IndexOfImpl<GOEEntityMoveToSync.MoveSyncPacket>
39209: 	|
39210: 	|-RVA: 0xC8CEB8 Offset: 0xC8CEB8 VA: 0xC8CEB8
39211: 	|-Array.IndexOfImpl<GameClientLog.LogInfo>
39212: 	|
39213: 	|-RVA: 0xC8CF4C Offset: 0xC8CF4C VA: 0xC8CF4C
39214: 	|-Array.IndexOfImpl<LodDisUpdater.LodCheckResult>
39215: 	|
39216: 	|-RVA: 0xC8CFB0 Offset: 0xC8CFB0 VA: 0xC8CFB0
39217: 	|-Array.IndexOfImpl<LookAtController.LookLimitedData>
39218: 	|
39219: 	|-RVA: 0xC8D044 Offset: 0xC8D044 VA: 0xC8D044
39220: 	|-Array.IndexOfImpl<ParticleSystem.Particle>
39221: 	|
39222: 	|-RVA: 0xC8D0F0 Offset: 0xC8D0F0 VA: 0xC8D0F0
39223: 	|-Array.IndexOfImpl<RenderGraphDebugData.PassDebugData>
39224: 	|
39225: 	|-RVA: 0xC8D174 Offset: 0xC8D174 VA: 0xC8D174
39226: 	|-Array.IndexOfImpl<RenderGraphDebugData.ResourceDebugData>
39227: 	|
39228: 	|-RVA: 0xC8D208 Offset: 0xC8D208 VA: 0xC8D208
39229: 	|-Array.IndexOfImpl<ShadowUtility.Edge>
39230: 	|
39231: 	|-RVA: 0xC8D29C Offset: 0xC8D29C VA: 0xC8D29C
39232: 	|-Array.IndexOfImpl<TexturePacker_JsonArray.Frame>
39233: 	|
39234: 	|-RVA: 0xC8D330 Offset: 0xC8D330 VA: 0xC8D330
39235: 	|-Array.IndexOfImpl<TimeNotificationBehaviour.NotificationEntry>
39236: 	|
39237: 	|-RVA: 0xC8D3C4 Offset: 0xC8D3C4 VA: 0xC8D3C4
39238: 	|-Array.IndexOfImpl<UnitySynchronizationContext.WorkRequest>
39239: 	|
39240: 	|-RVA: 0xC8D458 Offset: 0xC8D458 VA: 0xC8D458
39241: 	|-Array.IndexOfImpl<XmlSchemaObjectTable.XmlSchemaObjectEntry>
39242: 	|
39243: 	|-RVA: 0xC8D4CC Offset: 0xC8D4CC VA: 0xC8D4CC
39244: 	|-Array.IndexOfImpl<AutoExposureRenderer.Renderer.BufferData>
39245: 	|
39246: 	|-RVA: 0xC8D560 Offset: 0xC8D560 VA: 0xC8D560
39247: 	|-Array.IndexOfImpl<InstructionList.DebugView.InstructionView>
39248: 	|
39249: 	|-RVA: 0xC8D5E4 Offset: 0xC8D5E4 VA: 0xC8D5E4
39250: 	|-Array.IndexOfImpl<TargetPositionCache.CacheCurve.Item>
39251: 	|
39252: 	|-RVA: 0xC8D678 Offset: 0xC8D678 VA: 0xC8D678
---
39534: 	|-Array.LastIndexOfImpl<CurveMeshBuilder.CurveSegment2D>
39535: 	|
39536: 	|-RVA: 0x15E19B0 Offset: 0x15E19B0 VA: 0x15E19B0
39537: 	|-Array.LastIndexOfImpl<DeepReflection.PathStep>
39538: 	|
39539: 	|-RVA: 0x15E1A44 Offset: 0x15E1A44 VA: 0x15E1A44
39540: 	|-Array.LastIndexOfImpl<FormatterLocator.FormatterInfo>
39541: 	|
39542: 	|-RVA: 0x15E1AD8 Offset: 0x15E1AD8 VA: 0x15E1AD8
39543: 	|-Array.LastIndexOfImpl<FormatterLocator.FormatterLocatorInfo>
39544: 	|
39545: 	|-RVA: 0x15E1B4C Offset: 0x15E1B4C VA: 0x15E1B4C
39546: 	|-Array.LastIndexOfImpl<GOEEntityMoveToSync.MoveSyncPacket>
39547: 	|
39548: 	|-RVA: 0x15E1BE0 Offset: 0x15E1BE0 VA: 0x15E1BE0
39549: 	|-Array.LastIndexOfImpl<GameClientLog.LogInfo>
39550: 	|
39551: 	|-RVA: 0x15E1C74 Offset: 0x15E1C74 VA: 0x15E1C74
39552: 	|-Array.LastIndexOfImpl<LodDisUpdater.LodCheckResult>
39553: 	|
39554: 	|-RVA: 0x15E1CD8 Offset: 0x15E1CD8 VA: 0x15E1CD8
39555: 	|-Array.LastIndexOfImpl<LookAtController.LookLimitedData>
39556: 	|
39557: 	|-RVA: 0x15E1D6C Offset: 0x15E1D6C VA: 0x15E1D6C
39558: 	|-Array.LastIndexOfImpl<ParticleSystem.Particle>
39559: 	|
39560: 	|-RVA: 0x15E1E18 Offset: 0x15E1E18 VA: 0x15E1E18
39561: 	|-Array.LastIndexOfImpl<RenderGraphDebugData.PassDebugData>
39562: 	|
39563: 	|-RVA: 0x15E1E9C Offset: 0x15E1E9C VA: 0x15E1E9C
39564: 	|-Array.LastIndexOfImpl<RenderGraphDebugData.ResourceDebugData>
39565: 	|
39566: 	|-RVA: 0x15E1F30 Offset: 0x15E1F30 VA: 0x15E1F30
39567: 	|-Array.LastIndexOfImpl<SequenceNode.SequenceConstructPosContext>
39568: 	|
39569: 	|-RVA: 0x15E1FC4 Offset: 0x15E1FC4 VA: 0x15E1FC4
39570: 	|-Array.LastIndexOfImpl<ShadowUtility.Edge>
39571: 	|
39572: 	|-RVA: 0x15E2058 Offset: 0x15E2058 VA: 0x15E2058
39573: 	|-Array.LastIndexOfImpl<TexturePacker_JsonArray.Frame>
39574: 	|
39575: 	|-RVA: 0x15E20EC Offset: 0x15E20EC VA: 0x15E20EC
39576: 	|-Array.LastIndexOfImpl<TimeNotificationBehaviour.NotificationEntry>
39577: 	|
39578: 	|-RVA: 0x15E2180 Offset: 0x15E2180 VA: 0x15E2180
39579: 	|-Array.LastIndexOfImpl<UnitySynchronizationContext.WorkRequest>
39580: 	|
39581: 	|-RVA: 0x15E2214 Offset: 0x15E2214 VA: 0x15E2214
39582: 	|-Array.LastIndexOfImpl<XmlSchemaObjectTable.XmlSchemaObjectEntry>
39583: 	|
39584: 	|-RVA: 0x15E2288 Offset: 0x15E2288 VA: 0x15E2288
39585: 	|-Array.LastIndexOfImpl<AutoExposureRenderer.Renderer.BufferData>
39586: 	|
39587: 	|-RVA: 0x15E231C Offset: 0x15E231C VA: 0x15E231C
39588: 	|-Array.LastIndexOfImpl<BindingRestrictions.TestBuilder.AndNode>
39589: 	|
39590: 	|-RVA: 0x15E2390 Offset: 0x15E2390 VA: 0x15E2390
---
39878: 	|-Array.UnsafeLoad<CurveMeshBuilder.CurveSegment2D>
39879: 	|
39880: 	|-RVA: 0xC63A0C Offset: 0xC63A0C VA: 0xC63A0C
39881: 	|-Array.UnsafeLoad<DeepReflection.PathStep>
39882: 	|
39883: 	|-RVA: 0xC63A54 Offset: 0xC63A54 VA: 0xC63A54
39884: 	|-Array.UnsafeLoad<FormatterLocator.FormatterInfo>
39885: 	|
39886: 	|-RVA: 0xC63A9C Offset: 0xC63A9C VA: 0xC63A9C
39887: 	|-Array.UnsafeLoad<FormatterLocator.FormatterLocatorInfo>
39888: 	|
39889: 	|-RVA: 0xC63AD8 Offset: 0xC63AD8 VA: 0xC63AD8
39890: 	|-Array.UnsafeLoad<GOEEntityMoveToSync.MoveSyncPacket>
39891: 	|
39892: 	|-RVA: 0xC63B20 Offset: 0xC63B20 VA: 0xC63B20
39893: 	|-Array.UnsafeLoad<GameClientLog.LogInfo>
39894: 	|
39895: 	|-RVA: 0xC63B68 Offset: 0xC63B68 VA: 0xC63B68
39896: 	|-Array.UnsafeLoad<LodDisUpdater.LodCheckResult>
39897: 	|
39898: 	|-RVA: 0xC63BA0 Offset: 0xC63BA0 VA: 0xC63BA0
39899: 	|-Array.UnsafeLoad<LookAtController.LookLimitedData>
39900: 	|
39901: 	|-RVA: 0xC63BE8 Offset: 0xC63BE8 VA: 0xC63BE8
39902: 	|-Array.UnsafeLoad<ParticleSystem.Particle>
39903: 	|
39904: 	|-RVA: 0xC63C34 Offset: 0xC63C34 VA: 0xC63C34
39905: 	|-Array.UnsafeLoad<RenderGraphDebugData.PassDebugData>
39906: 	|
39907: 	|-RVA: 0xC63C74 Offset: 0xC63C74 VA: 0xC63C74
39908: 	|-Array.UnsafeLoad<RenderGraphDebugData.ResourceDebugData>
39909: 	|
39910: 	|-RVA: 0xC63CBC Offset: 0xC63CBC VA: 0xC63CBC
39911: 	|-Array.UnsafeLoad<ShadowUtility.Edge>
39912: 	|
39913: 	|-RVA: 0xC63D04 Offset: 0xC63D04 VA: 0xC63D04
39914: 	|-Array.UnsafeLoad<TexturePacker_JsonArray.Frame>
39915: 	|
39916: 	|-RVA: 0xC63D4C Offset: 0xC63D4C VA: 0xC63D4C
39917: 	|-Array.UnsafeLoad<TimeNotificationBehaviour.NotificationEntry>
39918: 	|
39919: 	|-RVA: 0xC63D94 Offset: 0xC63D94 VA: 0xC63D94
39920: 	|-Array.UnsafeLoad<UnitySynchronizationContext.WorkRequest>
39921: 	|
39922: 	|-RVA: 0xC63DDC Offset: 0xC63DDC VA: 0xC63DDC
39923: 	|-Array.UnsafeLoad<XmlSchemaObjectTable.XmlSchemaObjectEntry>
39924: 	|
39925: 	|-RVA: 0xC63E18 Offset: 0xC63E18 VA: 0xC63E18
39926: 	|-Array.UnsafeLoad<AutoExposureRenderer.Renderer.BufferData>
39927: 	|
39928: 	|-RVA: 0xC63E60 Offset: 0xC63E60 VA: 0xC63E60
39929: 	|-Array.UnsafeLoad<InstructionList.DebugView.InstructionView>
39930: 	|
39931: 	|-RVA: 0xC63EA0 Offset: 0xC63EA0 VA: 0xC63EA0
39932: 	|-Array.UnsafeLoad<TargetPositionCache.CacheCurve.Item>
39933: 	|
39934: 	|-RVA: 0xC63EE8 Offset: 0xC63EE8 VA: 0xC63EE8
---
42510: 	|-Action<CurveMeshBuilder.CurveSegment2D>..ctor
42511: 	|
42512: 	|-RVA: 0x1760DF8 Offset: 0x1760DF8 VA: 0x1760DF8
42513: 	|-Action<DeepReflection.PathStep>..ctor
42514: 	|
42515: 	|-RVA: 0x17611A4 Offset: 0x17611A4 VA: 0x17611A4
42516: 	|-Action<FormatterLocator.FormatterInfo>..ctor
42517: 	|
42518: 	|-RVA: 0x1761550 Offset: 0x1761550 VA: 0x1761550
42519: 	|-Action<FormatterLocator.FormatterLocatorInfo>..ctor
42520: 	|
42521: 	|-RVA: 0x1761858 Offset: 0x1761858 VA: 0x1761858
42522: 	|-Action<GOEEntityMoveToSync.MoveSyncPacket>..ctor
42523: 	|
42524: 	|-RVA: 0x1761C08 Offset: 0x1761C08 VA: 0x1761C08
42525: 	|-Action<GameClientLog.LogInfo>..ctor
42526: 	|
42527: 	|-RVA: 0x1761FB4 Offset: 0x1761FB4 VA: 0x1761FB4
42528: 	|-Action<LodDisUpdater.LodCheckResult>..ctor
42529: 	|
42530: 	|-RVA: 0x17622DC Offset: 0x17622DC VA: 0x17622DC
42531: 	|-Action<LookAtController.LookLimitedData>..ctor
42532: 	|
42533: 	|-RVA: 0x1762688 Offset: 0x1762688 VA: 0x1762688
42534: 	|-Action<ParticleSystem.Particle>..ctor
42535: 	|
42536: 	|-RVA: 0x1762A38 Offset: 0x1762A38 VA: 0x1762A38
42537: 	|-Action<RenderGraphDebugData.PassDebugData>..ctor
42538: 	|
42539: 	|-RVA: 0x1762D90 Offset: 0x1762D90 VA: 0x1762D90
42540: 	|-Action<RenderGraphDebugData.ResourceDebugData>..ctor
42541: 	|
42542: 	|-RVA: 0x176313C Offset: 0x176313C VA: 0x176313C
42543: 	|-Action<ShadowUtility.Edge>..ctor
42544: 	|
42545: 	|-RVA: 0x17634EC Offset: 0x17634EC VA: 0x17634EC
42546: 	|-Action<TexturePacker_JsonArray.Frame>..ctor
42547: 	|
42548: 	|-RVA: 0x176389C Offset: 0x176389C VA: 0x176389C
42549: 	|-Action<TimeNotificationBehaviour.NotificationEntry>..ctor
42550: 	|
42551: 	|-RVA: 0x1763C48 Offset: 0x1763C48 VA: 0x1763C48
42552: 	|-Action<UnitySynchronizationContext.WorkRequest>..ctor
42553: 	|
42554: 	|-RVA: 0x1763FF4 Offset: 0x1763FF4 VA: 0x1763FF4
42555: 	|-Action<XmlSchemaObjectTable.XmlSchemaObjectEntry>..ctor
42556: 	|
42557: 	|-RVA: 0x17642FC Offset: 0x17642FC VA: 0x17642FC
42558: 	|-Action<AutoExposureRenderer.Renderer.BufferData>..ctor
42559: 	|
42560: 	|-RVA: 0x17646A8 Offset: 0x17646A8 VA: 0x17646A8
42561: 	|-Action<InstructionList.DebugView.InstructionView>..ctor
42562: 	|
42563: 	|-RVA: 0x1764A00 Offset: 0x1764A00 VA: 0x1764A00
42564: 	|-Action<TargetPositionCache.CacheCurve.Item>..ctor
42565: 	|
42566: 	|-RVA: 0x1764DB0 Offset: 0x1764DB0 VA: 0x1764DB0
---
42926: 	|-Action<CurveMeshBuilder.CurveSegment2D>.Invoke
42927: 	|
42928: 	|-RVA: 0x1760E08 Offset: 0x1760E08 VA: 0x1760E08
42929: 	|-Action<DeepReflection.PathStep>.Invoke
42930: 	|
42931: 	|-RVA: 0x17611B4 Offset: 0x17611B4 VA: 0x17611B4
42932: 	|-Action<FormatterLocator.FormatterInfo>.Invoke
42933: 	|
42934: 	|-RVA: 0x1761560 Offset: 0x1761560 VA: 0x1761560
42935: 	|-Action<FormatterLocator.FormatterLocatorInfo>.Invoke
42936: 	|
42937: 	|-RVA: 0x1761868 Offset: 0x1761868 VA: 0x1761868
42938: 	|-Action<GOEEntityMoveToSync.MoveSyncPacket>.Invoke
42939: 	|
42940: 	|-RVA: 0x1761C18 Offset: 0x1761C18 VA: 0x1761C18
42941: 	|-Action<GameClientLog.LogInfo>.Invoke
42942: 	|
42943: 	|-RVA: 0x1761FC4 Offset: 0x1761FC4 VA: 0x1761FC4
42944: 	|-Action<LodDisUpdater.LodCheckResult>.Invoke
42945: 	|
42946: 	|-RVA: 0x17622EC Offset: 0x17622EC VA: 0x17622EC
42947: 	|-Action<LookAtController.LookLimitedData>.Invoke
42948: 	|
42949: 	|-RVA: 0x1762698 Offset: 0x1762698 VA: 0x1762698
42950: 	|-Action<ParticleSystem.Particle>.Invoke
42951: 	|
42952: 	|-RVA: 0x1762A48 Offset: 0x1762A48 VA: 0x1762A48
42953: 	|-Action<RenderGraphDebugData.PassDebugData>.Invoke
42954: 	|
42955: 	|-RVA: 0x1762DA0 Offset: 0x1762DA0 VA: 0x1762DA0
42956: 	|-Action<RenderGraphDebugData.ResourceDebugData>.Invoke
42957: 	|
42958: 	|-RVA: 0x176314C Offset: 0x176314C VA: 0x176314C
42959: 	|-Action<ShadowUtility.Edge>.Invoke
42960: 	|
42961: 	|-RVA: 0x17634FC Offset: 0x17634FC VA: 0x17634FC
42962: 	|-Action<TexturePacker_JsonArray.Frame>.Invoke
42963: 	|
42964: 	|-RVA: 0x17638AC Offset: 0x17638AC VA: 0x17638AC
42965: 	|-Action<TimeNotificationBehaviour.NotificationEntry>.Invoke
42966: 	|
42967: 	|-RVA: 0x1763C58 Offset: 0x1763C58 VA: 0x1763C58
42968: 	|-Action<UnitySynchronizationContext.WorkRequest>.Invoke
42969: 	|
42970: 	|-RVA: 0x1764004 Offset: 0x1764004 VA: 0x1764004
42971: 	|-Action<XmlSchemaObjectTable.XmlSchemaObjectEntry>.Invoke
42972: 	|
42973: 	|-RVA: 0x176430C Offset: 0x176430C VA: 0x176430C
42974: 	|-Action<AutoExposureRenderer.Renderer.BufferData>.Invoke
42975: 	|
42976: 	|-RVA: 0x17646B8 Offset: 0x17646B8 VA: 0x17646B8
42977: 	|-Action<InstructionList.DebugView.InstructionView>.Invoke
42978: 	|
42979: 	|-RVA: 0x1764A10 Offset: 0x1764A10 VA: 0x1764A10
42980: 	|-Action<TargetPositionCache.CacheCurve.Item>.Invoke
42981: 	|
42982: 	|-RVA: 0x1764DC0 Offset: 0x1764DC0 VA: 0x1764DC0
---
43282: 	|-Action<CurveMeshBuilder.CurveSegment2D>.BeginInvoke
43283: 	|
43284: 	|-RVA: 0x1761108 Offset: 0x1761108 VA: 0x1761108
43285: 	|-Action<DeepReflection.PathStep>.BeginInvoke
43286: 	|
43287: 	|-RVA: 0x17614B4 Offset: 0x17614B4 VA: 0x17614B4
43288: 	|-Action<FormatterLocator.FormatterInfo>.BeginInvoke
43289: 	|
43290: 	|-RVA: 0x17617C4 Offset: 0x17617C4 VA: 0x17617C4
43291: 	|-Action<FormatterLocator.FormatterLocatorInfo>.BeginInvoke
43292: 	|
43293: 	|-RVA: 0x1761B6C Offset: 0x1761B6C VA: 0x1761B6C
43294: 	|-Action<GOEEntityMoveToSync.MoveSyncPacket>.BeginInvoke
43295: 	|
43296: 	|-RVA: 0x1761F18 Offset: 0x1761F18 VA: 0x1761F18
43297: 	|-Action<GameClientLog.LogInfo>.BeginInvoke
43298: 	|
43299: 	|-RVA: 0x1762248 Offset: 0x1762248 VA: 0x1762248
43300: 	|-Action<LodDisUpdater.LodCheckResult>.BeginInvoke
43301: 	|
43302: 	|-RVA: 0x17625EC Offset: 0x17625EC VA: 0x17625EC
43303: 	|-Action<LookAtController.LookLimitedData>.BeginInvoke
43304: 	|
43305: 	|-RVA: 0x176299C Offset: 0x176299C VA: 0x176299C
43306: 	|-Action<ParticleSystem.Particle>.BeginInvoke
43307: 	|
43308: 	|-RVA: 0x1762CF4 Offset: 0x1762CF4 VA: 0x1762CF4
43309: 	|-Action<RenderGraphDebugData.PassDebugData>.BeginInvoke
43310: 	|
43311: 	|-RVA: 0x17630A0 Offset: 0x17630A0 VA: 0x17630A0
43312: 	|-Action<RenderGraphDebugData.ResourceDebugData>.BeginInvoke
43313: 	|
43314: 	|-RVA: 0x1763450 Offset: 0x1763450 VA: 0x1763450
43315: 	|-Action<ShadowUtility.Edge>.BeginInvoke
43316: 	|
43317: 	|-RVA: 0x1763800 Offset: 0x1763800 VA: 0x1763800
43318: 	|-Action<TexturePacker_JsonArray.Frame>.BeginInvoke
43319: 	|
43320: 	|-RVA: 0x1763BAC Offset: 0x1763BAC VA: 0x1763BAC
43321: 	|-Action<TimeNotificationBehaviour.NotificationEntry>.BeginInvoke
43322: 	|
43323: 	|-RVA: 0x1763F58 Offset: 0x1763F58 VA: 0x1763F58
43324: 	|-Action<UnitySynchronizationContext.WorkRequest>.BeginInvoke
43325: 	|
43326: 	|-RVA: 0x1764268 Offset: 0x1764268 VA: 0x1764268
43327: 	|-Action<XmlSchemaObjectTable.XmlSchemaObjectEntry>.BeginInvoke
43328: 	|
43329: 	|-RVA: 0x176460C Offset: 0x176460C VA: 0x176460C
43330: 	|-Action<AutoExposureRenderer.Renderer.BufferData>.BeginInvoke
43331: 	|
43332: 	|-RVA: 0x1764964 Offset: 0x1764964 VA: 0x1764964
43333: 	|-Action<InstructionList.DebugView.InstructionView>.BeginInvoke
43334: 	|
43335: 	|-RVA: 0x1764D14 Offset: 0x1764D14 VA: 0x1764D14
43336: 	|-Action<TargetPositionCache.CacheCurve.Item>.BeginInvoke
43337: 	|
43338: 	|-RVA: 0x17650C0 Offset: 0x17650C0 VA: 0x17650C0
---
43638: 	|-Action<CurveMeshBuilder.CurveSegment2D>.EndInvoke
43639: 	|
43640: 	|-RVA: 0x1761198 Offset: 0x1761198 VA: 0x1761198
43641: 	|-Action<DeepReflection.PathStep>.EndInvoke
43642: 	|
43643: 	|-RVA: 0x1761544 Offset: 0x1761544 VA: 0x1761544
43644: 	|-Action<FormatterLocator.FormatterInfo>.EndInvoke
43645: 	|
43646: 	|-RVA: 0x176184C Offset: 0x176184C VA: 0x176184C
43647: 	|-Action<FormatterLocator.FormatterLocatorInfo>.EndInvoke
43648: 	|
43649: 	|-RVA: 0x1761BFC Offset: 0x1761BFC VA: 0x1761BFC
43650: 	|-Action<GOEEntityMoveToSync.MoveSyncPacket>.EndInvoke
43651: 	|
43652: 	|-RVA: 0x1761FA8 Offset: 0x1761FA8 VA: 0x1761FA8
43653: 	|-Action<GameClientLog.LogInfo>.EndInvoke
43654: 	|
43655: 	|-RVA: 0x17622D0 Offset: 0x17622D0 VA: 0x17622D0
43656: 	|-Action<LodDisUpdater.LodCheckResult>.EndInvoke
43657: 	|
43658: 	|-RVA: 0x176267C Offset: 0x176267C VA: 0x176267C
43659: 	|-Action<LookAtController.LookLimitedData>.EndInvoke
43660: 	|
43661: 	|-RVA: 0x1762A2C Offset: 0x1762A2C VA: 0x1762A2C
43662: 	|-Action<ParticleSystem.Particle>.EndInvoke
43663: 	|
43664: 	|-RVA: 0x1762D84 Offset: 0x1762D84 VA: 0x1762D84
43665: 	|-Action<RenderGraphDebugData.PassDebugData>.EndInvoke
43666: 	|
43667: 	|-RVA: 0x1763130 Offset: 0x1763130 VA: 0x1763130
43668: 	|-Action<RenderGraphDebugData.ResourceDebugData>.EndInvoke
43669: 	|
43670: 	|-RVA: 0x17634E0 Offset: 0x17634E0 VA: 0x17634E0
43671: 	|-Action<ShadowUtility.Edge>.EndInvoke
43672: 	|
43673: 	|-RVA: 0x1763890 Offset: 0x1763890 VA: 0x1763890
43674: 	|-Action<TexturePacker_JsonArray.Frame>.EndInvoke
43675: 	|
43676: 	|-RVA: 0x1763C3C Offset: 0x1763C3C VA: 0x1763C3C
43677: 	|-Action<TimeNotificationBehaviour.NotificationEntry>.EndInvoke
43678: 	|
43679: 	|-RVA: 0x1763FE8 Offset: 0x1763FE8 VA: 0x1763FE8
43680: 	|-Action<UnitySynchronizationContext.WorkRequest>.EndInvoke
43681: 	|
43682: 	|-RVA: 0x17642F0 Offset: 0x17642F0 VA: 0x17642F0
43683: 	|-Action<XmlSchemaObjectTable.XmlSchemaObjectEntry>.EndInvoke
43684: 	|
43685: 	|-RVA: 0x176469C Offset: 0x176469C VA: 0x176469C
43686: 	|-Action<AutoExposureRenderer.Renderer.BufferData>.EndInvoke
43687: 	|
43688: 	|-RVA: 0x17649F4 Offset: 0x17649F4 VA: 0x17649F4
43689: 	|-Action<InstructionList.DebugView.InstructionView>.EndInvoke
43690: 	|
43691: 	|-RVA: 0x1764DA4 Offset: 0x1764DA4 VA: 0x1764DA4
43692: 	|-Action<TargetPositionCache.CacheCurve.Item>.EndInvoke
43693: 	|
43694: 	|-RVA: 0x1765150 Offset: 0x1765150 VA: 0x1765150
---
48481: 	|-Comparison<DeepReflection.PathStep>..ctor
48482: 	|
48483: 	|-RVA: 0x1EFC1D0 Offset: 0x1EFC1D0 VA: 0x1EFC1D0
48484: 	|-Comparison<DeferredTiler.PrePunctualLight>..ctor
48485: 	|
48486: 	|-RVA: 0x1EFC5E4 Offset: 0x1EFC5E4 VA: 0x1EFC5E4
48487: 	|-Comparison<FormatterLocator.FormatterInfo>..ctor
48488: 	|
48489: 	|-RVA: 0x1EFCAA8 Offset: 0x1EFCAA8 VA: 0x1EFCAA8
48490: 	|-Comparison<FormatterLocator.FormatterLocatorInfo>..ctor
48491: 	|
48492: 	|-RVA: 0x1EFCE38 Offset: 0x1EFCE38 VA: 0x1EFCE38
48493: 	|-Comparison<GOEEntityMoveToSync.MoveSyncPacket>..ctor
48494: 	|
48495: 	|-RVA: 0x1EFD308 Offset: 0x1EFD308 VA: 0x1EFD308
48496: 	|-Comparison<GameClientLog.LogInfo>..ctor
48497: 	|
48498: 	|-RVA: 0x1EFD7CC Offset: 0x1EFD7CC VA: 0x1EFD7CC
48499: 	|-Comparison<LodDisUpdater.LodCheckResult>..ctor
48500: 	|
48501: 	|-RVA: 0x1EFDB78 Offset: 0x1EFDB78 VA: 0x1EFDB78
48502: 	|-Comparison<LookAtController.LookLimitedData>..ctor
48503: 	|
48504: 	|-RVA: 0x1EFE03C Offset: 0x1EFE03C VA: 0x1EFE03C
48505: 	|-Comparison<ParticleSystem.Particle>..ctor
48506: 	|
48507: 	|-RVA: 0x1EFE508 Offset: 0x1EFE508 VA: 0x1EFE508
48508: 	|-Comparison<RenderGraphDebugData.PassDebugData>..ctor
48509: 	|
48510: 	|-RVA: 0x1EFE91C Offset: 0x1EFE91C VA: 0x1EFE91C
48511: 	|-Comparison<RenderGraphDebugData.ResourceDebugData>..ctor
48512: 	|
48513: 	|-RVA: 0x1EFEDE0 Offset: 0x1EFEDE0 VA: 0x1EFEDE0
48514: 	|-Comparison<ShadowUtility.Edge>..ctor
48515: 	|
48516: 	|-RVA: 0x1EFF2B4 Offset: 0x1EFF2B4 VA: 0x1EFF2B4
48517: 	|-Comparison<TexturePacker_JsonArray.Frame>..ctor
48518: 	|
48519: 	|-RVA: 0x1EFF784 Offset: 0x1EFF784 VA: 0x1EFF784
48520: 	|-Comparison<TimeNotificationBehaviour.NotificationEntry>..ctor
48521: 	|
48522: 	|-RVA: 0x1EFFC48 Offset: 0x1EFFC48 VA: 0x1EFFC48
48523: 	|-Comparison<UnitySynchronizationContext.WorkRequest>..ctor
48524: 	|
48525: 	|-RVA: 0x1F0010C Offset: 0x1F0010C VA: 0x1F0010C
48526: 	|-Comparison<XmlSchemaObjectTable.XmlSchemaObjectEntry>..ctor
48527: 	|
48528: 	|-RVA: 0x1F0049C Offset: 0x1F0049C VA: 0x1F0049C
48529: 	|-Comparison<AutoExposureRenderer.Renderer.BufferData>..ctor
48530: 	|
48531: 	|-RVA: 0x1F00960 Offset: 0x1F00960 VA: 0x1F00960
48532: 	|-Comparison<InstructionList.DebugView.InstructionView>..ctor
48533: 	|
48534: 	|-RVA: 0x1F00D74 Offset: 0x1F00D74 VA: 0x1F00D74
48535: 	|-Comparison<TargetPositionCache.CacheCurve.Item>..ctor
48536: 	|
48537: 	|-RVA: 0x1F01248 Offset: 0x1F01248 VA: 0x1F01248
---
48823: 	|-Comparison<DeepReflection.PathStep>.Invoke
48824: 	|
48825: 	|-RVA: 0x1EFC1E0 Offset: 0x1EFC1E0 VA: 0x1EFC1E0
48826: 	|-Comparison<DeferredTiler.PrePunctualLight>.Invoke
48827: 	|
48828: 	|-RVA: 0x1EFC5F4 Offset: 0x1EFC5F4 VA: 0x1EFC5F4
48829: 	|-Comparison<FormatterLocator.FormatterInfo>.Invoke
48830: 	|
48831: 	|-RVA: 0x1EFCAB8 Offset: 0x1EFCAB8 VA: 0x1EFCAB8
48832: 	|-Comparison<FormatterLocator.FormatterLocatorInfo>.Invoke
48833: 	|
48834: 	|-RVA: 0x1EFCE48 Offset: 0x1EFCE48 VA: 0x1EFCE48
48835: 	|-Comparison<GOEEntityMoveToSync.MoveSyncPacket>.Invoke
48836: 	|
48837: 	|-RVA: 0x1EFD318 Offset: 0x1EFD318 VA: 0x1EFD318
48838: 	|-Comparison<GameClientLog.LogInfo>.Invoke
48839: 	|
48840: 	|-RVA: 0x1EFD7DC Offset: 0x1EFD7DC VA: 0x1EFD7DC
48841: 	|-Comparison<LodDisUpdater.LodCheckResult>.Invoke
48842: 	|
48843: 	|-RVA: 0x1EFDB88 Offset: 0x1EFDB88 VA: 0x1EFDB88
48844: 	|-Comparison<LookAtController.LookLimitedData>.Invoke
48845: 	|
48846: 	|-RVA: 0x1EFE04C Offset: 0x1EFE04C VA: 0x1EFE04C
48847: 	|-Comparison<ParticleSystem.Particle>.Invoke
48848: 	|
48849: 	|-RVA: 0x1EFE518 Offset: 0x1EFE518 VA: 0x1EFE518
48850: 	|-Comparison<RenderGraphDebugData.PassDebugData>.Invoke
48851: 	|
48852: 	|-RVA: 0x1EFE92C Offset: 0x1EFE92C VA: 0x1EFE92C
48853: 	|-Comparison<RenderGraphDebugData.ResourceDebugData>.Invoke
48854: 	|
48855: 	|-RVA: 0x1EFEDF0 Offset: 0x1EFEDF0 VA: 0x1EFEDF0
48856: 	|-Comparison<ShadowUtility.Edge>.Invoke
48857: 	|
48858: 	|-RVA: 0x1EFF2C4 Offset: 0x1EFF2C4 VA: 0x1EFF2C4
48859: 	|-Comparison<TexturePacker_JsonArray.Frame>.Invoke
48860: 	|
48861: 	|-RVA: 0x1EFF794 Offset: 0x1EFF794 VA: 0x1EFF794
48862: 	|-Comparison<TimeNotificationBehaviour.NotificationEntry>.Invoke
48863: 	|
48864: 	|-RVA: 0x1EFFC58 Offset: 0x1EFFC58 VA: 0x1EFFC58
48865: 	|-Comparison<UnitySynchronizationContext.WorkRequest>.Invoke
48866: 	|
48867: 	|-RVA: 0x1F0011C Offset: 0x1F0011C VA: 0x1F0011C
48868: 	|-Comparison<XmlSchemaObjectTable.XmlSchemaObjectEntry>.Invoke
48869: 	|
48870: 	|-RVA: 0x1F004AC Offset: 0x1F004AC VA: 0x1F004AC
48871: 	|-Comparison<AutoExposureRenderer.Renderer.BufferData>.Invoke
48872: 	|
48873: 	|-RVA: 0x1F00970 Offset: 0x1F00970 VA: 0x1F00970
48874: 	|-Comparison<InstructionList.DebugView.InstructionView>.Invoke
48875: 	|
48876: 	|-RVA: 0x1F00D84 Offset: 0x1F00D84 VA: 0x1F00D84
48877: 	|-Comparison<TargetPositionCache.CacheCurve.Item>.Invoke
48878: 	|
48879: 	|-RVA: 0x1F01258 Offset: 0x1F01258 VA: 0x1F01258
---
49164: 	|-Comparison<DeepReflection.PathStep>.BeginInvoke
49165: 	|
49166: 	|-RVA: 0x1EFC510 Offset: 0x1EFC510 VA: 0x1EFC510
49167: 	|-Comparison<DeferredTiler.PrePunctualLight>.BeginInvoke
49168: 	|
49169: 	|-RVA: 0x1EFC9D4 Offset: 0x1EFC9D4 VA: 0x1EFC9D4
49170: 	|-Comparison<FormatterLocator.FormatterInfo>.BeginInvoke
49171: 	|
49172: 	|-RVA: 0x1EFCD6C Offset: 0x1EFCD6C VA: 0x1EFCD6C
49173: 	|-Comparison<FormatterLocator.FormatterLocatorInfo>.BeginInvoke
49174: 	|
49175: 	|-RVA: 0x1EFD234 Offset: 0x1EFD234 VA: 0x1EFD234
49176: 	|-Comparison<GOEEntityMoveToSync.MoveSyncPacket>.BeginInvoke
49177: 	|
49178: 	|-RVA: 0x1EFD6F8 Offset: 0x1EFD6F8 VA: 0x1EFD6F8
49179: 	|-Comparison<GameClientLog.LogInfo>.BeginInvoke
49180: 	|
49181: 	|-RVA: 0x1EFDAB0 Offset: 0x1EFDAB0 VA: 0x1EFDAB0
49182: 	|-Comparison<LodDisUpdater.LodCheckResult>.BeginInvoke
49183: 	|
49184: 	|-RVA: 0x1EFDF68 Offset: 0x1EFDF68 VA: 0x1EFDF68
49185: 	|-Comparison<LookAtController.LookLimitedData>.BeginInvoke
49186: 	|
49187: 	|-RVA: 0x1EFE434 Offset: 0x1EFE434 VA: 0x1EFE434
49188: 	|-Comparison<ParticleSystem.Particle>.BeginInvoke
49189: 	|
49190: 	|-RVA: 0x1EFE848 Offset: 0x1EFE848 VA: 0x1EFE848
49191: 	|-Comparison<RenderGraphDebugData.PassDebugData>.BeginInvoke
49192: 	|
49193: 	|-RVA: 0x1EFED0C Offset: 0x1EFED0C VA: 0x1EFED0C
49194: 	|-Comparison<RenderGraphDebugData.ResourceDebugData>.BeginInvoke
49195: 	|
49196: 	|-RVA: 0x1EFF1E0 Offset: 0x1EFF1E0 VA: 0x1EFF1E0
49197: 	|-Comparison<ShadowUtility.Edge>.BeginInvoke
49198: 	|
49199: 	|-RVA: 0x1EFF6B0 Offset: 0x1EFF6B0 VA: 0x1EFF6B0
49200: 	|-Comparison<TexturePacker_JsonArray.Frame>.BeginInvoke
49201: 	|
49202: 	|-RVA: 0x1EFFB74 Offset: 0x1EFFB74 VA: 0x1EFFB74
49203: 	|-Comparison<TimeNotificationBehaviour.NotificationEntry>.BeginInvoke
49204: 	|
49205: 	|-RVA: 0x1F00038 Offset: 0x1F00038 VA: 0x1F00038
49206: 	|-Comparison<UnitySynchronizationContext.WorkRequest>.BeginInvoke
49207: 	|
49208: 	|-RVA: 0x1F003D0 Offset: 0x1F003D0 VA: 0x1F003D0
49209: 	|-Comparison<XmlSchemaObjectTable.XmlSchemaObjectEntry>.BeginInvoke
49210: 	|
49211: 	|-RVA: 0x1F0088C Offset: 0x1F0088C VA: 0x1F0088C
49212: 	|-Comparison<AutoExposureRenderer.Renderer.BufferData>.BeginInvoke
49213: 	|
49214: 	|-RVA: 0x1F00CA0 Offset: 0x1F00CA0 VA: 0x1F00CA0
49215: 	|-Comparison<InstructionList.DebugView.InstructionView>.BeginInvoke
49216: 	|
49217: 	|-RVA: 0x1F01174 Offset: 0x1F01174 VA: 0x1F01174
49218: 	|-Comparison<TargetPositionCache.CacheCurve.Item>.BeginInvoke
49219: 	|
49220: 	|-RVA: 0x1F01638 Offset: 0x1F01638 VA: 0x1F01638
---
49505: 	|-Comparison<DeepReflection.PathStep>.EndInvoke
49506: 	|
49507: 	|-RVA: 0x1EFC5B8 Offset: 0x1EFC5B8 VA: 0x1EFC5B8
49508: 	|-Comparison<DeferredTiler.PrePunctualLight>.EndInvoke
49509: 	|
49510: 	|-RVA: 0x1EFCA7C Offset: 0x1EFCA7C VA: 0x1EFCA7C
49511: 	|-Comparison<FormatterLocator.FormatterInfo>.EndInvoke
49512: 	|
49513: 	|-RVA: 0x1EFCE0C Offset: 0x1EFCE0C VA: 0x1EFCE0C
49514: 	|-Comparison<FormatterLocator.FormatterLocatorInfo>.EndInvoke
49515: 	|
49516: 	|-RVA: 0x1EFD2DC Offset: 0x1EFD2DC VA: 0x1EFD2DC
49517: 	|-Comparison<GOEEntityMoveToSync.MoveSyncPacket>.EndInvoke
49518: 	|
49519: 	|-RVA: 0x1EFD7A0 Offset: 0x1EFD7A0 VA: 0x1EFD7A0
49520: 	|-Comparison<GameClientLog.LogInfo>.EndInvoke
49521: 	|
49522: 	|-RVA: 0x1EFDB4C Offset: 0x1EFDB4C VA: 0x1EFDB4C
49523: 	|-Comparison<LodDisUpdater.LodCheckResult>.EndInvoke
49524: 	|
49525: 	|-RVA: 0x1EFE010 Offset: 0x1EFE010 VA: 0x1EFE010
49526: 	|-Comparison<LookAtController.LookLimitedData>.EndInvoke
49527: 	|
49528: 	|-RVA: 0x1EFE4DC Offset: 0x1EFE4DC VA: 0x1EFE4DC
49529: 	|-Comparison<ParticleSystem.Particle>.EndInvoke
49530: 	|
49531: 	|-RVA: 0x1EFE8F0 Offset: 0x1EFE8F0 VA: 0x1EFE8F0
49532: 	|-Comparison<RenderGraphDebugData.PassDebugData>.EndInvoke
49533: 	|
49534: 	|-RVA: 0x1EFEDB4 Offset: 0x1EFEDB4 VA: 0x1EFEDB4
49535: 	|-Comparison<RenderGraphDebugData.ResourceDebugData>.EndInvoke
49536: 	|
49537: 	|-RVA: 0x1EFF288 Offset: 0x1EFF288 VA: 0x1EFF288
49538: 	|-Comparison<ShadowUtility.Edge>.EndInvoke
49539: 	|
49540: 	|-RVA: 0x1EFF758 Offset: 0x1EFF758 VA: 0x1EFF758
49541: 	|-Comparison<TexturePacker_JsonArray.Frame>.EndInvoke
49542: 	|
49543: 	|-RVA: 0x1EFFC1C Offset: 0x1EFFC1C VA: 0x1EFFC1C
49544: 	|-Comparison<TimeNotificationBehaviour.NotificationEntry>.EndInvoke
49545: 	|
49546: 	|-RVA: 0x1F000E0 Offset: 0x1F000E0 VA: 0x1F000E0
49547: 	|-Comparison<UnitySynchronizationContext.WorkRequest>.EndInvoke
49548: 	|
49549: 	|-RVA: 0x1F00470 Offset: 0x1F00470 VA: 0x1F00470
49550: 	|-Comparison<XmlSchemaObjectTable.XmlSchemaObjectEntry>.EndInvoke
49551: 	|
49552: 	|-RVA: 0x1F00934 Offset: 0x1F00934 VA: 0x1F00934
49553: 	|-Comparison<AutoExposureRenderer.Renderer.BufferData>.EndInvoke
49554: 	|
49555: 	|-RVA: 0x1F00D48 Offset: 0x1F00D48 VA: 0x1F00D48
49556: 	|-Comparison<InstructionList.DebugView.InstructionView>.EndInvoke
49557: 	|
49558: 	|-RVA: 0x1F0121C Offset: 0x1F0121C VA: 0x1F0121C
49559: 	|-Comparison<TargetPositionCache.CacheCurve.Item>.EndInvoke
49560: 	|
49561: 	|-RVA: 0x1F016E0 Offset: 0x1F016E0 VA: 0x1F016E0
---
49971: 	|-Predicate<CurveMeshBuilder.CurveSegment2D>..ctor
49972: 	|
49973: 	|-RVA: 0x1632194 Offset: 0x1632194 VA: 0x1632194
49974: 	|-Predicate<DeepReflection.PathStep>..ctor
49975: 	|
49976: 	|-RVA: 0x163256C Offset: 0x163256C VA: 0x163256C
49977: 	|-Predicate<FormatterLocator.FormatterInfo>..ctor
49978: 	|
49979: 	|-RVA: 0x1632944 Offset: 0x1632944 VA: 0x1632944
49980: 	|-Predicate<FormatterLocator.FormatterLocatorInfo>..ctor
49981: 	|
49982: 	|-RVA: 0x1632C78 Offset: 0x1632C78 VA: 0x1632C78
49983: 	|-Predicate<GOEEntityMoveToSync.MoveSyncPacket>..ctor
49984: 	|
49985: 	|-RVA: 0x1633054 Offset: 0x1633054 VA: 0x1633054
49986: 	|-Predicate<GameClientLog.LogInfo>..ctor
49987: 	|
49988: 	|-RVA: 0x163342C Offset: 0x163342C VA: 0x163342C
49989: 	|-Predicate<LodDisUpdater.LodCheckResult>..ctor
49990: 	|
49991: 	|-RVA: 0x1633780 Offset: 0x1633780 VA: 0x1633780
49992: 	|-Predicate<LookAtController.LookLimitedData>..ctor
49993: 	|
49994: 	|-RVA: 0x1633B58 Offset: 0x1633B58 VA: 0x1633B58
49995: 	|-Predicate<ParticleSystem.Particle>..ctor
49996: 	|
49997: 	|-RVA: 0x1633F34 Offset: 0x1633F34 VA: 0x1633F34
49998: 	|-Predicate<RenderGraphDebugData.PassDebugData>..ctor
49999: 	|
50000: 	|-RVA: 0x16342B8 Offset: 0x16342B8 VA: 0x16342B8
50001: 	|-Predicate<RenderGraphDebugData.ResourceDebugData>..ctor
50002: 	|
50003: 	|-RVA: 0x1634690 Offset: 0x1634690 VA: 0x1634690
50004: 	|-Predicate<ShadowUtility.Edge>..ctor
50005: 	|
50006: 	|-RVA: 0x1634A6C Offset: 0x1634A6C VA: 0x1634A6C
50007: 	|-Predicate<TexturePacker_JsonArray.Frame>..ctor
50008: 	|
50009: 	|-RVA: 0x1634E48 Offset: 0x1634E48 VA: 0x1634E48
50010: 	|-Predicate<TimeNotificationBehaviour.NotificationEntry>..ctor
50011: 	|
50012: 	|-RVA: 0x1635220 Offset: 0x1635220 VA: 0x1635220
50013: 	|-Predicate<TimelineHelper.EffectData>..ctor
50014: 	|
50015: 	|-RVA: 0x1635554 Offset: 0x1635554 VA: 0x1635554
50016: 	|-Predicate<UnitySynchronizationContext.WorkRequest>..ctor
50017: 	|
50018: 	|-RVA: 0x163592C Offset: 0x163592C VA: 0x163592C
50019: 	|-Predicate<XmlSchemaObjectTable.XmlSchemaObjectEntry>..ctor
50020: 	|
50021: 	|-RVA: 0x1635C60 Offset: 0x1635C60 VA: 0x1635C60
50022: 	|-Predicate<AutoExposureRenderer.Renderer.BufferData>..ctor
50023: 	|
50024: 	|-RVA: 0x1636038 Offset: 0x1636038 VA: 0x1636038
50025: 	|-Predicate<InstructionList.DebugView.InstructionView>..ctor
50026: 	|
50027: 	|-RVA: 0x16363BC Offset: 0x16363BC VA: 0x16363BC
---
50310: 	|-Predicate<CurveMeshBuilder.CurveSegment2D>.Invoke
50311: 	|
50312: 	|-RVA: 0x16321A4 Offset: 0x16321A4 VA: 0x16321A4
50313: 	|-Predicate<DeepReflection.PathStep>.Invoke
50314: 	|
50315: 	|-RVA: 0x163257C Offset: 0x163257C VA: 0x163257C
50316: 	|-Predicate<FormatterLocator.FormatterInfo>.Invoke
50317: 	|
50318: 	|-RVA: 0x1632954 Offset: 0x1632954 VA: 0x1632954
50319: 	|-Predicate<FormatterLocator.FormatterLocatorInfo>.Invoke
50320: 	|
50321: 	|-RVA: 0x1632C88 Offset: 0x1632C88 VA: 0x1632C88
50322: 	|-Predicate<GOEEntityMoveToSync.MoveSyncPacket>.Invoke
50323: 	|
50324: 	|-RVA: 0x1633064 Offset: 0x1633064 VA: 0x1633064
50325: 	|-Predicate<GameClientLog.LogInfo>.Invoke
50326: 	|
50327: 	|-RVA: 0x163343C Offset: 0x163343C VA: 0x163343C
50328: 	|-Predicate<LodDisUpdater.LodCheckResult>.Invoke
50329: 	|
50330: 	|-RVA: 0x1633790 Offset: 0x1633790 VA: 0x1633790
50331: 	|-Predicate<LookAtController.LookLimitedData>.Invoke
50332: 	|
50333: 	|-RVA: 0x1633B68 Offset: 0x1633B68 VA: 0x1633B68
50334: 	|-Predicate<ParticleSystem.Particle>.Invoke
50335: 	|
50336: 	|-RVA: 0x1633F44 Offset: 0x1633F44 VA: 0x1633F44
50337: 	|-Predicate<RenderGraphDebugData.PassDebugData>.Invoke
50338: 	|
50339: 	|-RVA: 0x16342C8 Offset: 0x16342C8 VA: 0x16342C8
50340: 	|-Predicate<RenderGraphDebugData.ResourceDebugData>.Invoke
50341: 	|
50342: 	|-RVA: 0x16346A0 Offset: 0x16346A0 VA: 0x16346A0
50343: 	|-Predicate<ShadowUtility.Edge>.Invoke
50344: 	|
50345: 	|-RVA: 0x1634A7C Offset: 0x1634A7C VA: 0x1634A7C
50346: 	|-Predicate<TexturePacker_JsonArray.Frame>.Invoke
50347: 	|
50348: 	|-RVA: 0x1634E58 Offset: 0x1634E58 VA: 0x1634E58
50349: 	|-Predicate<TimeNotificationBehaviour.NotificationEntry>.Invoke
50350: 	|
50351: 	|-RVA: 0x1635230 Offset: 0x1635230 VA: 0x1635230
50352: 	|-Predicate<TimelineHelper.EffectData>.Invoke
50353: 	|
50354: 	|-RVA: 0x1635564 Offset: 0x1635564 VA: 0x1635564
50355: 	|-Predicate<UnitySynchronizationContext.WorkRequest>.Invoke
50356: 	|
50357: 	|-RVA: 0x163593C Offset: 0x163593C VA: 0x163593C
50358: 	|-Predicate<XmlSchemaObjectTable.XmlSchemaObjectEntry>.Invoke
50359: 	|
50360: 	|-RVA: 0x1635C70 Offset: 0x1635C70 VA: 0x1635C70
50361: 	|-Predicate<AutoExposureRenderer.Renderer.BufferData>.Invoke
50362: 	|
50363: 	|-RVA: 0x1636048 Offset: 0x1636048 VA: 0x1636048
50364: 	|-Predicate<InstructionList.DebugView.InstructionView>.Invoke
50365: 	|
50366: 	|-RVA: 0x16363CC Offset: 0x16363CC VA: 0x16363CC
---
50648: 	|-Predicate<CurveMeshBuilder.CurveSegment2D>.BeginInvoke
50649: 	|
50650: 	|-RVA: 0x16324B0 Offset: 0x16324B0 VA: 0x16324B0
50651: 	|-Predicate<DeepReflection.PathStep>.BeginInvoke
50652: 	|
50653: 	|-RVA: 0x1632888 Offset: 0x1632888 VA: 0x1632888
50654: 	|-Predicate<FormatterLocator.FormatterInfo>.BeginInvoke
50655: 	|
50656: 	|-RVA: 0x1632BC4 Offset: 0x1632BC4 VA: 0x1632BC4
50657: 	|-Predicate<FormatterLocator.FormatterLocatorInfo>.BeginInvoke
50658: 	|
50659: 	|-RVA: 0x1632F98 Offset: 0x1632F98 VA: 0x1632F98
50660: 	|-Predicate<GOEEntityMoveToSync.MoveSyncPacket>.BeginInvoke
50661: 	|
50662: 	|-RVA: 0x1633370 Offset: 0x1633370 VA: 0x1633370
50663: 	|-Predicate<GameClientLog.LogInfo>.BeginInvoke
50664: 	|
50665: 	|-RVA: 0x16336CC Offset: 0x16336CC VA: 0x16336CC
50666: 	|-Predicate<LodDisUpdater.LodCheckResult>.BeginInvoke
50667: 	|
50668: 	|-RVA: 0x1633A9C Offset: 0x1633A9C VA: 0x1633A9C
50669: 	|-Predicate<LookAtController.LookLimitedData>.BeginInvoke
50670: 	|
50671: 	|-RVA: 0x1633E78 Offset: 0x1633E78 VA: 0x1633E78
50672: 	|-Predicate<ParticleSystem.Particle>.BeginInvoke
50673: 	|
50674: 	|-RVA: 0x16341FC Offset: 0x16341FC VA: 0x16341FC
50675: 	|-Predicate<RenderGraphDebugData.PassDebugData>.BeginInvoke
50676: 	|
50677: 	|-RVA: 0x16345D4 Offset: 0x16345D4 VA: 0x16345D4
50678: 	|-Predicate<RenderGraphDebugData.ResourceDebugData>.BeginInvoke
50679: 	|
50680: 	|-RVA: 0x16349B0 Offset: 0x16349B0 VA: 0x16349B0
50681: 	|-Predicate<ShadowUtility.Edge>.BeginInvoke
50682: 	|
50683: 	|-RVA: 0x1634D8C Offset: 0x1634D8C VA: 0x1634D8C
50684: 	|-Predicate<TexturePacker_JsonArray.Frame>.BeginInvoke
50685: 	|
50686: 	|-RVA: 0x1635164 Offset: 0x1635164 VA: 0x1635164
50687: 	|-Predicate<TimeNotificationBehaviour.NotificationEntry>.BeginInvoke
50688: 	|
50689: 	|-RVA: 0x16354A0 Offset: 0x16354A0 VA: 0x16354A0
50690: 	|-Predicate<TimelineHelper.EffectData>.BeginInvoke
50691: 	|
50692: 	|-RVA: 0x1635870 Offset: 0x1635870 VA: 0x1635870
50693: 	|-Predicate<UnitySynchronizationContext.WorkRequest>.BeginInvoke
50694: 	|
50695: 	|-RVA: 0x1635BAC Offset: 0x1635BAC VA: 0x1635BAC
50696: 	|-Predicate<XmlSchemaObjectTable.XmlSchemaObjectEntry>.BeginInvoke
50697: 	|
50698: 	|-RVA: 0x1635F7C Offset: 0x1635F7C VA: 0x1635F7C
50699: 	|-Predicate<AutoExposureRenderer.Renderer.BufferData>.BeginInvoke
50700: 	|
50701: 	|-RVA: 0x1636300 Offset: 0x1636300 VA: 0x1636300
50702: 	|-Predicate<InstructionList.DebugView.InstructionView>.BeginInvoke
50703: 	|
50704: 	|-RVA: 0x16366DC Offset: 0x16366DC VA: 0x16366DC
---
50986: 	|-Predicate<CurveMeshBuilder.CurveSegment2D>.EndInvoke
50987: 	|
50988: 	|-RVA: 0x1632540 Offset: 0x1632540 VA: 0x1632540
50989: 	|-Predicate<DeepReflection.PathStep>.EndInvoke
50990: 	|
50991: 	|-RVA: 0x1632918 Offset: 0x1632918 VA: 0x1632918
50992: 	|-Predicate<FormatterLocator.FormatterInfo>.EndInvoke
50993: 	|
50994: 	|-RVA: 0x1632C4C Offset: 0x1632C4C VA: 0x1632C4C
50995: 	|-Predicate<FormatterLocator.FormatterLocatorInfo>.EndInvoke
50996: 	|
50997: 	|-RVA: 0x1633028 Offset: 0x1633028 VA: 0x1633028
50998: 	|-Predicate<GOEEntityMoveToSync.MoveSyncPacket>.EndInvoke
50999: 	|
51000: 	|-RVA: 0x1633400 Offset: 0x1633400 VA: 0x1633400
51001: 	|-Predicate<GameClientLog.LogInfo>.EndInvoke
51002: 	|
51003: 	|-RVA: 0x1633754 Offset: 0x1633754 VA: 0x1633754
51004: 	|-Predicate<LodDisUpdater.LodCheckResult>.EndInvoke
51005: 	|
51006: 	|-RVA: 0x1633B2C Offset: 0x1633B2C VA: 0x1633B2C
51007: 	|-Predicate<LookAtController.LookLimitedData>.EndInvoke
51008: 	|
51009: 	|-RVA: 0x1633F08 Offset: 0x1633F08 VA: 0x1633F08
51010: 	|-Predicate<ParticleSystem.Particle>.EndInvoke
51011: 	|
51012: 	|-RVA: 0x163428C Offset: 0x163428C VA: 0x163428C
51013: 	|-Predicate<RenderGraphDebugData.PassDebugData>.EndInvoke
51014: 	|
51015: 	|-RVA: 0x1634664 Offset: 0x1634664 VA: 0x1634664
51016: 	|-Predicate<RenderGraphDebugData.ResourceDebugData>.EndInvoke
51017: 	|
51018: 	|-RVA: 0x1634A40 Offset: 0x1634A40 VA: 0x1634A40
51019: 	|-Predicate<ShadowUtility.Edge>.EndInvoke
51020: 	|
51021: 	|-RVA: 0x1634E1C Offset: 0x1634E1C VA: 0x1634E1C
51022: 	|-Predicate<TexturePacker_JsonArray.Frame>.EndInvoke
51023: 	|
51024: 	|-RVA: 0x16351F4 Offset: 0x16351F4 VA: 0x16351F4
51025: 	|-Predicate<TimeNotificationBehaviour.NotificationEntry>.EndInvoke
51026: 	|
51027: 	|-RVA: 0x1635528 Offset: 0x1635528 VA: 0x1635528
51028: 	|-Predicate<TimelineHelper.EffectData>.EndInvoke
51029: 	|
51030: 	|-RVA: 0x1635900 Offset: 0x1635900 VA: 0x1635900
51031: 	|-Predicate<UnitySynchronizationContext.WorkRequest>.EndInvoke
51032: 	|
51033: 	|-RVA: 0x1635C34 Offset: 0x1635C34 VA: 0x1635C34
51034: 	|-Predicate<XmlSchemaObjectTable.XmlSchemaObjectEntry>.EndInvoke
51035: 	|
51036: 	|-RVA: 0x163600C Offset: 0x163600C VA: 0x163600C
51037: 	|-Predicate<AutoExposureRenderer.Renderer.BufferData>.EndInvoke
51038: 	|
51039: 	|-RVA: 0x1636390 Offset: 0x1636390 VA: 0x1636390
51040: 	|-Predicate<InstructionList.DebugView.InstructionView>.EndInvoke
51041: 	|
51042: 	|-RVA: 0x163676C Offset: 0x163676C VA: 0x163676C
---
115943: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>..ctor
115944: 	|
115945: 	|-RVA: 0x1699064 Offset: 0x1699064 VA: 0x1699064
115946: 	|-ReadOnlyCollection<DeepReflection.PathStep>..ctor
115947: 	|
115948: 	|-RVA: 0x169A154 Offset: 0x169A154 VA: 0x169A154
115949: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>..ctor
115950: 	|
115951: 	|-RVA: 0x169B234 Offset: 0x169B234 VA: 0x169B234
115952: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>..ctor
115953: 	|
115954: 	|-RVA: 0x169C228 Offset: 0x169C228 VA: 0x169C228
115955: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>..ctor
115956: 	|
115957: 	|-RVA: 0x169D314 Offset: 0x169D314 VA: 0x169D314
115958: 	|-ReadOnlyCollection<GameClientLog.LogInfo>..ctor
115959: 	|
115960: 	|-RVA: 0x169E3F4 Offset: 0x169E3F4 VA: 0x169E3F4
115961: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>..ctor
115962: 	|
115963: 	|-RVA: 0x169F3E8 Offset: 0x169F3E8 VA: 0x169F3E8
115964: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>..ctor
115965: 	|
115966: 	|-RVA: 0x16A04C8 Offset: 0x16A04C8 VA: 0x16A04C8
115967: 	|-ReadOnlyCollection<ParticleSystem.Particle>..ctor
115968: 	|
115969: 	|-RVA: 0x16A15E4 Offset: 0x16A15E4 VA: 0x16A15E4
115970: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>..ctor
115971: 	|
115972: 	|-RVA: 0x16A265C Offset: 0x16A265C VA: 0x16A265C
115973: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>..ctor
115974: 	|
115975: 	|-RVA: 0x16A374C Offset: 0x16A374C VA: 0x16A374C
115976: 	|-ReadOnlyCollection<ShadowUtility.Edge>..ctor
115977: 	|
115978: 	|-RVA: 0x16A4838 Offset: 0x16A4838 VA: 0x16A4838
115979: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>..ctor
115980: 	|
115981: 	|-RVA: 0x16A5924 Offset: 0x16A5924 VA: 0x16A5924
115982: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>..ctor
115983: 	|
115984: 	|-RVA: 0x16A6A04 Offset: 0x16A6A04 VA: 0x16A6A04
115985: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>..ctor
115986: 	|
115987: 	|-RVA: 0x16A7AE4 Offset: 0x16A7AE4 VA: 0x16A7AE4
115988: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>..ctor
115989: 	|
115990: 	|-RVA: 0x16A8AD8 Offset: 0x16A8AD8 VA: 0x16A8AD8
115991: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>..ctor
115992: 	|
115993: 	|-RVA: 0x16A9BB8 Offset: 0x16A9BB8 VA: 0x16A9BB8
115994: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>..ctor
115995: 	|
115996: 	|-RVA: 0x16AAC30 Offset: 0x16AAC30 VA: 0x16AAC30
115997: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>..ctor
115998: 	|
115999: 	|-RVA: 0x16ABD1C Offset: 0x16ABD1C VA: 0x16ABD1C
---
116293: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.get_Count
116294: 	|
116295: 	|-RVA: 0x16990A8 Offset: 0x16990A8 VA: 0x16990A8
116296: 	|-ReadOnlyCollection<DeepReflection.PathStep>.get_Count
116297: 	|
116298: 	|-RVA: 0x169A198 Offset: 0x169A198 VA: 0x169A198
116299: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.get_Count
116300: 	|
116301: 	|-RVA: 0x169B278 Offset: 0x169B278 VA: 0x169B278
116302: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.get_Count
116303: 	|
116304: 	|-RVA: 0x169C26C Offset: 0x169C26C VA: 0x169C26C
116305: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.get_Count
116306: 	|
116307: 	|-RVA: 0x169D358 Offset: 0x169D358 VA: 0x169D358
116308: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.get_Count
116309: 	|
116310: 	|-RVA: 0x169E438 Offset: 0x169E438 VA: 0x169E438
116311: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.get_Count
116312: 	|
116313: 	|-RVA: 0x169F42C Offset: 0x169F42C VA: 0x169F42C
116314: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.get_Count
116315: 	|
116316: 	|-RVA: 0x16A050C Offset: 0x16A050C VA: 0x16A050C
116317: 	|-ReadOnlyCollection<ParticleSystem.Particle>.get_Count
116318: 	|
116319: 	|-RVA: 0x16A1628 Offset: 0x16A1628 VA: 0x16A1628
116320: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.get_Count
116321: 	|
116322: 	|-RVA: 0x16A26A0 Offset: 0x16A26A0 VA: 0x16A26A0
116323: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.get_Count
116324: 	|
116325: 	|-RVA: 0x16A3790 Offset: 0x16A3790 VA: 0x16A3790
116326: 	|-ReadOnlyCollection<ShadowUtility.Edge>.get_Count
116327: 	|
116328: 	|-RVA: 0x16A487C Offset: 0x16A487C VA: 0x16A487C
116329: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.get_Count
116330: 	|
116331: 	|-RVA: 0x16A5968 Offset: 0x16A5968 VA: 0x16A5968
116332: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.get_Count
116333: 	|
116334: 	|-RVA: 0x16A6A48 Offset: 0x16A6A48 VA: 0x16A6A48
116335: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.get_Count
116336: 	|
116337: 	|-RVA: 0x16A7B28 Offset: 0x16A7B28 VA: 0x16A7B28
116338: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.get_Count
116339: 	|
116340: 	|-RVA: 0x16A8B1C Offset: 0x16A8B1C VA: 0x16A8B1C
116341: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.get_Count
116342: 	|
116343: 	|-RVA: 0x16A9BFC Offset: 0x16A9BFC VA: 0x16A9BFC
116344: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.get_Count
116345: 	|
116346: 	|-RVA: 0x16AAC74 Offset: 0x16AAC74 VA: 0x16AAC74
116347: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.get_Count
116348: 	|
116349: 	|-RVA: 0x16ABD60 Offset: 0x16ABD60 VA: 0x16ABD60
---
116642: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.get_Item
116643: 	|
116644: 	|-RVA: 0x1699144 Offset: 0x1699144 VA: 0x1699144
116645: 	|-ReadOnlyCollection<DeepReflection.PathStep>.get_Item
116646: 	|
116647: 	|-RVA: 0x169A234 Offset: 0x169A234 VA: 0x169A234
116648: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.get_Item
116649: 	|
116650: 	|-RVA: 0x169B314 Offset: 0x169B314 VA: 0x169B314
116651: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.get_Item
116652: 	|
116653: 	|-RVA: 0x169C308 Offset: 0x169C308 VA: 0x169C308
116654: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.get_Item
116655: 	|
116656: 	|-RVA: 0x169D3F4 Offset: 0x169D3F4 VA: 0x169D3F4
116657: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.get_Item
116658: 	|
116659: 	|-RVA: 0x169E4D4 Offset: 0x169E4D4 VA: 0x169E4D4
116660: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.get_Item
116661: 	|
116662: 	|-RVA: 0x169F4C8 Offset: 0x169F4C8 VA: 0x169F4C8
116663: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.get_Item
116664: 	|
116665: 	|-RVA: 0x16A05A8 Offset: 0x16A05A8 VA: 0x16A05A8
116666: 	|-ReadOnlyCollection<ParticleSystem.Particle>.get_Item
116667: 	|
116668: 	|-RVA: 0x16A16C4 Offset: 0x16A16C4 VA: 0x16A16C4
116669: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.get_Item
116670: 	|
116671: 	|-RVA: 0x16A273C Offset: 0x16A273C VA: 0x16A273C
116672: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.get_Item
116673: 	|
116674: 	|-RVA: 0x16A382C Offset: 0x16A382C VA: 0x16A382C
116675: 	|-ReadOnlyCollection<ShadowUtility.Edge>.get_Item
116676: 	|
116677: 	|-RVA: 0x16A4918 Offset: 0x16A4918 VA: 0x16A4918
116678: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.get_Item
116679: 	|
116680: 	|-RVA: 0x16A5A04 Offset: 0x16A5A04 VA: 0x16A5A04
116681: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.get_Item
116682: 	|
116683: 	|-RVA: 0x16A6AE4 Offset: 0x16A6AE4 VA: 0x16A6AE4
116684: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.get_Item
116685: 	|
116686: 	|-RVA: 0x16A7BC4 Offset: 0x16A7BC4 VA: 0x16A7BC4
116687: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.get_Item
116688: 	|
116689: 	|-RVA: 0x16A8BB8 Offset: 0x16A8BB8 VA: 0x16A8BB8
116690: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.get_Item
116691: 	|
116692: 	|-RVA: 0x16A9C98 Offset: 0x16A9C98 VA: 0x16A9C98
116693: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.get_Item
116694: 	|
116695: 	|-RVA: 0x16AAD10 Offset: 0x16AAD10 VA: 0x16AAD10
116696: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.get_Item
116697: 	|
116698: 	|-RVA: 0x16ABDFC Offset: 0x16ABDFC VA: 0x16ABDFC
---
116983: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.Contains
116984: 	|
116985: 	|-RVA: 0x1699218 Offset: 0x1699218 VA: 0x1699218
116986: 	|-ReadOnlyCollection<DeepReflection.PathStep>.Contains
116987: 	|
116988: 	|-RVA: 0x169A304 Offset: 0x169A304 VA: 0x169A304
116989: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.Contains
116990: 	|
116991: 	|-RVA: 0x169B3C0 Offset: 0x169B3C0 VA: 0x169B3C0
116992: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.Contains
116993: 	|
116994: 	|-RVA: 0x169C3D8 Offset: 0x169C3D8 VA: 0x169C3D8
116995: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.Contains
116996: 	|
116997: 	|-RVA: 0x169D4C4 Offset: 0x169D4C4 VA: 0x169D4C4
116998: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.Contains
116999: 	|
117000: 	|-RVA: 0x169E588 Offset: 0x169E588 VA: 0x169E588
117001: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.Contains
117002: 	|
117003: 	|-RVA: 0x169F598 Offset: 0x169F598 VA: 0x169F598
117004: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.Contains
117005: 	|
117006: 	|-RVA: 0x16A0678 Offset: 0x16A0678 VA: 0x16A0678
117007: 	|-ReadOnlyCollection<ParticleSystem.Particle>.Contains
117008: 	|
117009: 	|-RVA: 0x16A178C Offset: 0x16A178C VA: 0x16A178C
117010: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.Contains
117011: 	|
117012: 	|-RVA: 0x16A2810 Offset: 0x16A2810 VA: 0x16A2810
117013: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.Contains
117014: 	|
117015: 	|-RVA: 0x16A38FC Offset: 0x16A38FC VA: 0x16A38FC
117016: 	|-ReadOnlyCollection<ShadowUtility.Edge>.Contains
117017: 	|
117018: 	|-RVA: 0x16A49E8 Offset: 0x16A49E8 VA: 0x16A49E8
117019: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.Contains
117020: 	|
117021: 	|-RVA: 0x16A5AD4 Offset: 0x16A5AD4 VA: 0x16A5AD4
117022: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.Contains
117023: 	|
117024: 	|-RVA: 0x16A6BB4 Offset: 0x16A6BB4 VA: 0x16A6BB4
117025: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.Contains
117026: 	|
117027: 	|-RVA: 0x16A7C70 Offset: 0x16A7C70 VA: 0x16A7C70
117028: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.Contains
117029: 	|
117030: 	|-RVA: 0x16A8C88 Offset: 0x16A8C88 VA: 0x16A8C88
117031: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.Contains
117032: 	|
117033: 	|-RVA: 0x16A9D60 Offset: 0x16A9D60 VA: 0x16A9D60
117034: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.Contains
117035: 	|
117036: 	|-RVA: 0x16AADE0 Offset: 0x16AADE0 VA: 0x16AADE0
117037: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.Contains
117038: 	|
117039: 	|-RVA: 0x16ABED0 Offset: 0x16ABED0 VA: 0x16ABED0
---
117325: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.CopyTo
117326: 	|
117327: 	|-RVA: 0x1699300 Offset: 0x1699300 VA: 0x1699300
117328: 	|-ReadOnlyCollection<DeepReflection.PathStep>.CopyTo
117329: 	|
117330: 	|-RVA: 0x169A3EC Offset: 0x169A3EC VA: 0x169A3EC
117331: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.CopyTo
117332: 	|
117333: 	|-RVA: 0x169B478 Offset: 0x169B478 VA: 0x169B478
117334: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.CopyTo
117335: 	|
117336: 	|-RVA: 0x169C4C0 Offset: 0x169C4C0 VA: 0x169C4C0
117337: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.CopyTo
117338: 	|
117339: 	|-RVA: 0x169D5AC Offset: 0x169D5AC VA: 0x169D5AC
117340: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.CopyTo
117341: 	|
117342: 	|-RVA: 0x169E63C Offset: 0x169E63C VA: 0x169E63C
117343: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.CopyTo
117344: 	|
117345: 	|-RVA: 0x169F680 Offset: 0x169F680 VA: 0x169F680
117346: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.CopyTo
117347: 	|
117348: 	|-RVA: 0x16A076C Offset: 0x16A076C VA: 0x16A076C
117349: 	|-ReadOnlyCollection<ParticleSystem.Particle>.CopyTo
117350: 	|
117351: 	|-RVA: 0x16A185C Offset: 0x16A185C VA: 0x16A185C
117352: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.CopyTo
117353: 	|
117354: 	|-RVA: 0x16A28F8 Offset: 0x16A28F8 VA: 0x16A28F8
117355: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.CopyTo
117356: 	|
117357: 	|-RVA: 0x16A39E4 Offset: 0x16A39E4 VA: 0x16A39E4
117358: 	|-ReadOnlyCollection<ShadowUtility.Edge>.CopyTo
117359: 	|
117360: 	|-RVA: 0x16A4AD0 Offset: 0x16A4AD0 VA: 0x16A4AD0
117361: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.CopyTo
117362: 	|
117363: 	|-RVA: 0x16A5BBC Offset: 0x16A5BBC VA: 0x16A5BBC
117364: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.CopyTo
117365: 	|
117366: 	|-RVA: 0x16A6C9C Offset: 0x16A6C9C VA: 0x16A6C9C
117367: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.CopyTo
117368: 	|
117369: 	|-RVA: 0x16A7D28 Offset: 0x16A7D28 VA: 0x16A7D28
117370: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.CopyTo
117371: 	|
117372: 	|-RVA: 0x16A8D70 Offset: 0x16A8D70 VA: 0x16A8D70
117373: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.CopyTo
117374: 	|
117375: 	|-RVA: 0x16A9E30 Offset: 0x16A9E30 VA: 0x16A9E30
117376: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.CopyTo
117377: 	|
117378: 	|-RVA: 0x16AAEC8 Offset: 0x16AAEC8 VA: 0x16AAEC8
117379: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.CopyTo
117380: 	|
117381: 	|-RVA: 0x16ABFB8 Offset: 0x16ABFB8 VA: 0x16ABFB8
---
117675: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.GetEnumerator
117676: 	|
117677: 	|-RVA: 0x16993B8 Offset: 0x16993B8 VA: 0x16993B8
117678: 	|-ReadOnlyCollection<DeepReflection.PathStep>.GetEnumerator
117679: 	|
117680: 	|-RVA: 0x169A4A4 Offset: 0x169A4A4 VA: 0x169A4A4
117681: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.GetEnumerator
117682: 	|
117683: 	|-RVA: 0x169B530 Offset: 0x169B530 VA: 0x169B530
117684: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.GetEnumerator
117685: 	|
117686: 	|-RVA: 0x169C578 Offset: 0x169C578 VA: 0x169C578
117687: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.GetEnumerator
117688: 	|
117689: 	|-RVA: 0x169D664 Offset: 0x169D664 VA: 0x169D664
117690: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.GetEnumerator
117691: 	|
117692: 	|-RVA: 0x169E6F4 Offset: 0x169E6F4 VA: 0x169E6F4
117693: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.GetEnumerator
117694: 	|
117695: 	|-RVA: 0x169F738 Offset: 0x169F738 VA: 0x169F738
117696: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.GetEnumerator
117697: 	|
117698: 	|-RVA: 0x16A0824 Offset: 0x16A0824 VA: 0x16A0824
117699: 	|-ReadOnlyCollection<ParticleSystem.Particle>.GetEnumerator
117700: 	|
117701: 	|-RVA: 0x16A1914 Offset: 0x16A1914 VA: 0x16A1914
117702: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.GetEnumerator
117703: 	|
117704: 	|-RVA: 0x16A29B0 Offset: 0x16A29B0 VA: 0x16A29B0
117705: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.GetEnumerator
117706: 	|
117707: 	|-RVA: 0x16A3A9C Offset: 0x16A3A9C VA: 0x16A3A9C
117708: 	|-ReadOnlyCollection<ShadowUtility.Edge>.GetEnumerator
117709: 	|
117710: 	|-RVA: 0x16A4B88 Offset: 0x16A4B88 VA: 0x16A4B88
117711: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.GetEnumerator
117712: 	|
117713: 	|-RVA: 0x16A5C74 Offset: 0x16A5C74 VA: 0x16A5C74
117714: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.GetEnumerator
117715: 	|
117716: 	|-RVA: 0x16A6D54 Offset: 0x16A6D54 VA: 0x16A6D54
117717: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.GetEnumerator
117718: 	|
117719: 	|-RVA: 0x16A7DE0 Offset: 0x16A7DE0 VA: 0x16A7DE0
117720: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.GetEnumerator
117721: 	|
117722: 	|-RVA: 0x16A8E28 Offset: 0x16A8E28 VA: 0x16A8E28
117723: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.GetEnumerator
117724: 	|
117725: 	|-RVA: 0x16A9EE8 Offset: 0x16A9EE8 VA: 0x16A9EE8
117726: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.GetEnumerator
117727: 	|
117728: 	|-RVA: 0x16AAF80 Offset: 0x16AAF80 VA: 0x16AAF80
117729: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.GetEnumerator
117730: 	|
117731: 	|-RVA: 0x16AC070 Offset: 0x16AC070 VA: 0x16AC070
---
118016: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.IndexOf
118017: 	|
118018: 	|-RVA: 0x1699454 Offset: 0x1699454 VA: 0x1699454
118019: 	|-ReadOnlyCollection<DeepReflection.PathStep>.IndexOf
118020: 	|
118021: 	|-RVA: 0x169A540 Offset: 0x169A540 VA: 0x169A540
118022: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.IndexOf
118023: 	|
118024: 	|-RVA: 0x169B5CC Offset: 0x169B5CC VA: 0x169B5CC
118025: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.IndexOf
118026: 	|
118027: 	|-RVA: 0x169C614 Offset: 0x169C614 VA: 0x169C614
118028: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.IndexOf
118029: 	|
118030: 	|-RVA: 0x169D700 Offset: 0x169D700 VA: 0x169D700
118031: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.IndexOf
118032: 	|
118033: 	|-RVA: 0x169E790 Offset: 0x169E790 VA: 0x169E790
118034: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.IndexOf
118035: 	|
118036: 	|-RVA: 0x169F7D4 Offset: 0x169F7D4 VA: 0x169F7D4
118037: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.IndexOf
118038: 	|
118039: 	|-RVA: 0x16A08C0 Offset: 0x16A08C0 VA: 0x16A08C0
118040: 	|-ReadOnlyCollection<ParticleSystem.Particle>.IndexOf
118041: 	|
118042: 	|-RVA: 0x16A19B0 Offset: 0x16A19B0 VA: 0x16A19B0
118043: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.IndexOf
118044: 	|
118045: 	|-RVA: 0x16A2A4C Offset: 0x16A2A4C VA: 0x16A2A4C
118046: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.IndexOf
118047: 	|
118048: 	|-RVA: 0x16A3B38 Offset: 0x16A3B38 VA: 0x16A3B38
118049: 	|-ReadOnlyCollection<ShadowUtility.Edge>.IndexOf
118050: 	|
118051: 	|-RVA: 0x16A4C24 Offset: 0x16A4C24 VA: 0x16A4C24
118052: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.IndexOf
118053: 	|
118054: 	|-RVA: 0x16A5D10 Offset: 0x16A5D10 VA: 0x16A5D10
118055: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.IndexOf
118056: 	|
118057: 	|-RVA: 0x16A6DF0 Offset: 0x16A6DF0 VA: 0x16A6DF0
118058: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.IndexOf
118059: 	|
118060: 	|-RVA: 0x16A7E7C Offset: 0x16A7E7C VA: 0x16A7E7C
118061: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.IndexOf
118062: 	|
118063: 	|-RVA: 0x16A8EC4 Offset: 0x16A8EC4 VA: 0x16A8EC4
118064: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.IndexOf
118065: 	|
118066: 	|-RVA: 0x16A9F84 Offset: 0x16A9F84 VA: 0x16A9F84
118067: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.IndexOf
118068: 	|
118069: 	|-RVA: 0x16AB01C Offset: 0x16AB01C VA: 0x16AB01C
118070: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.IndexOf
118071: 	|
118072: 	|-RVA: 0x16AC10C Offset: 0x16AC10C VA: 0x16AC10C
---
118357: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118358: 	|
118359: 	|-RVA: 0x1699538 Offset: 0x1699538 VA: 0x1699538
118360: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118361: 	|
118362: 	|-RVA: 0x169A624 Offset: 0x169A624 VA: 0x169A624
118363: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118364: 	|
118365: 	|-RVA: 0x169B684 Offset: 0x169B684 VA: 0x169B684
118366: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118367: 	|
118368: 	|-RVA: 0x169C6F8 Offset: 0x169C6F8 VA: 0x169C6F8
118369: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118370: 	|
118371: 	|-RVA: 0x169D7E4 Offset: 0x169D7E4 VA: 0x169D7E4
118372: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118373: 	|
118374: 	|-RVA: 0x169E844 Offset: 0x169E844 VA: 0x169E844
118375: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118376: 	|
118377: 	|-RVA: 0x169F8B8 Offset: 0x169F8B8 VA: 0x169F8B8
118378: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118379: 	|
118380: 	|-RVA: 0x16A09B0 Offset: 0x16A09B0 VA: 0x16A09B0
118381: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118382: 	|
118383: 	|-RVA: 0x16A1A7C Offset: 0x16A1A7C VA: 0x16A1A7C
118384: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118385: 	|
118386: 	|-RVA: 0x16A2B30 Offset: 0x16A2B30 VA: 0x16A2B30
118387: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118388: 	|
118389: 	|-RVA: 0x16A3C1C Offset: 0x16A3C1C VA: 0x16A3C1C
118390: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118391: 	|
118392: 	|-RVA: 0x16A4D08 Offset: 0x16A4D08 VA: 0x16A4D08
118393: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118394: 	|
118395: 	|-RVA: 0x16A5DF4 Offset: 0x16A5DF4 VA: 0x16A5DF4
118396: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118397: 	|
118398: 	|-RVA: 0x16A6ED4 Offset: 0x16A6ED4 VA: 0x16A6ED4
118399: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118400: 	|
118401: 	|-RVA: 0x16A7F34 Offset: 0x16A7F34 VA: 0x16A7F34
118402: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118403: 	|
118404: 	|-RVA: 0x16A8FA8 Offset: 0x16A8FA8 VA: 0x16A8FA8
118405: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118406: 	|
118407: 	|-RVA: 0x16AA050 Offset: 0x16AA050 VA: 0x16AA050
118408: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118409: 	|
118410: 	|-RVA: 0x16AB100 Offset: 0x16AB100 VA: 0x16AB100
118411: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.Generic.ICollection<T>.get_IsReadOnly
118412: 	|
118413: 	|-RVA: 0x16AC1F0 Offset: 0x16AC1F0 VA: 0x16AC1F0
---
118698: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.Generic.IList<T>.get_Item
118699: 	|
118700: 	|-RVA: 0x1699540 Offset: 0x1699540 VA: 0x1699540
118701: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.Generic.IList<T>.get_Item
118702: 	|
118703: 	|-RVA: 0x169A62C Offset: 0x169A62C VA: 0x169A62C
118704: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.Generic.IList<T>.get_Item
118705: 	|
118706: 	|-RVA: 0x169B68C Offset: 0x169B68C VA: 0x169B68C
118707: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.Generic.IList<T>.get_Item
118708: 	|
118709: 	|-RVA: 0x169C700 Offset: 0x169C700 VA: 0x169C700
118710: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.Generic.IList<T>.get_Item
118711: 	|
118712: 	|-RVA: 0x169D7EC Offset: 0x169D7EC VA: 0x169D7EC
118713: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.Generic.IList<T>.get_Item
118714: 	|
118715: 	|-RVA: 0x169E84C Offset: 0x169E84C VA: 0x169E84C
118716: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.Generic.IList<T>.get_Item
118717: 	|
118718: 	|-RVA: 0x169F8C0 Offset: 0x169F8C0 VA: 0x169F8C0
118719: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.Generic.IList<T>.get_Item
118720: 	|
118721: 	|-RVA: 0x16A09B8 Offset: 0x16A09B8 VA: 0x16A09B8
118722: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.Generic.IList<T>.get_Item
118723: 	|
118724: 	|-RVA: 0x16A1A84 Offset: 0x16A1A84 VA: 0x16A1A84
118725: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.Generic.IList<T>.get_Item
118726: 	|
118727: 	|-RVA: 0x16A2B38 Offset: 0x16A2B38 VA: 0x16A2B38
118728: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.Generic.IList<T>.get_Item
118729: 	|
118730: 	|-RVA: 0x16A3C24 Offset: 0x16A3C24 VA: 0x16A3C24
118731: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.Generic.IList<T>.get_Item
118732: 	|
118733: 	|-RVA: 0x16A4D10 Offset: 0x16A4D10 VA: 0x16A4D10
118734: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.Generic.IList<T>.get_Item
118735: 	|
118736: 	|-RVA: 0x16A5DFC Offset: 0x16A5DFC VA: 0x16A5DFC
118737: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.Generic.IList<T>.get_Item
118738: 	|
118739: 	|-RVA: 0x16A6EDC Offset: 0x16A6EDC VA: 0x16A6EDC
118740: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.Generic.IList<T>.get_Item
118741: 	|
118742: 	|-RVA: 0x16A7F3C Offset: 0x16A7F3C VA: 0x16A7F3C
118743: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.Generic.IList<T>.get_Item
118744: 	|
118745: 	|-RVA: 0x16A8FB0 Offset: 0x16A8FB0 VA: 0x16A8FB0
118746: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.Generic.IList<T>.get_Item
118747: 	|
118748: 	|-RVA: 0x16AA058 Offset: 0x16AA058 VA: 0x16AA058
118749: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.Generic.IList<T>.get_Item
118750: 	|
118751: 	|-RVA: 0x16AB108 Offset: 0x16AB108 VA: 0x16AB108
118752: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.Generic.IList<T>.get_Item
118753: 	|
118754: 	|-RVA: 0x16AC1F8 Offset: 0x16AC1F8 VA: 0x16AC1F8
---
119039: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.Generic.IList<T>.set_Item
119040: 	|
119041: 	|-RVA: 0x1699614 Offset: 0x1699614 VA: 0x1699614
119042: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.Generic.IList<T>.set_Item
119043: 	|
119044: 	|-RVA: 0x169A6FC Offset: 0x169A6FC VA: 0x169A6FC
119045: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.Generic.IList<T>.set_Item
119046: 	|
119047: 	|-RVA: 0x169B738 Offset: 0x169B738 VA: 0x169B738
119048: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.Generic.IList<T>.set_Item
119049: 	|
119050: 	|-RVA: 0x169C7D0 Offset: 0x169C7D0 VA: 0x169C7D0
119051: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.Generic.IList<T>.set_Item
119052: 	|
119053: 	|-RVA: 0x169D8BC Offset: 0x169D8BC VA: 0x169D8BC
119054: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.Generic.IList<T>.set_Item
119055: 	|
119056: 	|-RVA: 0x169E900 Offset: 0x169E900 VA: 0x169E900
119057: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.Generic.IList<T>.set_Item
119058: 	|
119059: 	|-RVA: 0x169F990 Offset: 0x169F990 VA: 0x169F990
119060: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.Generic.IList<T>.set_Item
119061: 	|
119062: 	|-RVA: 0x16A0A88 Offset: 0x16A0A88 VA: 0x16A0A88
119063: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.Generic.IList<T>.set_Item
119064: 	|
119065: 	|-RVA: 0x16A1B4C Offset: 0x16A1B4C VA: 0x16A1B4C
119066: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.Generic.IList<T>.set_Item
119067: 	|
119068: 	|-RVA: 0x16A2C0C Offset: 0x16A2C0C VA: 0x16A2C0C
119069: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.Generic.IList<T>.set_Item
119070: 	|
119071: 	|-RVA: 0x16A3CF4 Offset: 0x16A3CF4 VA: 0x16A3CF4
119072: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.Generic.IList<T>.set_Item
119073: 	|
119074: 	|-RVA: 0x16A4DE0 Offset: 0x16A4DE0 VA: 0x16A4DE0
119075: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.Generic.IList<T>.set_Item
119076: 	|
119077: 	|-RVA: 0x16A5ECC Offset: 0x16A5ECC VA: 0x16A5ECC
119078: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.Generic.IList<T>.set_Item
119079: 	|
119080: 	|-RVA: 0x16A6FAC Offset: 0x16A6FAC VA: 0x16A6FAC
119081: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.Generic.IList<T>.set_Item
119082: 	|
119083: 	|-RVA: 0x16A7FE8 Offset: 0x16A7FE8 VA: 0x16A7FE8
119084: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.Generic.IList<T>.set_Item
119085: 	|
119086: 	|-RVA: 0x16A9080 Offset: 0x16A9080 VA: 0x16A9080
119087: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.Generic.IList<T>.set_Item
119088: 	|
119089: 	|-RVA: 0x16AA120 Offset: 0x16AA120 VA: 0x16AA120
119090: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.Generic.IList<T>.set_Item
119091: 	|
119092: 	|-RVA: 0x16AB1D8 Offset: 0x16AB1D8 VA: 0x16AB1D8
119093: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.Generic.IList<T>.set_Item
119094: 	|
119095: 	|-RVA: 0x16AC2CC Offset: 0x16AC2CC VA: 0x16AC2CC
---
119380: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.Generic.ICollection<T>.Add
119381: 	|
119382: 	|-RVA: 0x1699620 Offset: 0x1699620 VA: 0x1699620
119383: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.Generic.ICollection<T>.Add
119384: 	|
119385: 	|-RVA: 0x169A708 Offset: 0x169A708 VA: 0x169A708
119386: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.Generic.ICollection<T>.Add
119387: 	|
119388: 	|-RVA: 0x169B744 Offset: 0x169B744 VA: 0x169B744
119389: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.Generic.ICollection<T>.Add
119390: 	|
119391: 	|-RVA: 0x169C7DC Offset: 0x169C7DC VA: 0x169C7DC
119392: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.Generic.ICollection<T>.Add
119393: 	|
119394: 	|-RVA: 0x169D8C8 Offset: 0x169D8C8 VA: 0x169D8C8
119395: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.Generic.ICollection<T>.Add
119396: 	|
119397: 	|-RVA: 0x169E90C Offset: 0x169E90C VA: 0x169E90C
119398: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.Generic.ICollection<T>.Add
119399: 	|
119400: 	|-RVA: 0x169F99C Offset: 0x169F99C VA: 0x169F99C
119401: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.Generic.ICollection<T>.Add
119402: 	|
119403: 	|-RVA: 0x16A0A94 Offset: 0x16A0A94 VA: 0x16A0A94
119404: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.Generic.ICollection<T>.Add
119405: 	|
119406: 	|-RVA: 0x16A1B58 Offset: 0x16A1B58 VA: 0x16A1B58
119407: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.Generic.ICollection<T>.Add
119408: 	|
119409: 	|-RVA: 0x16A2C18 Offset: 0x16A2C18 VA: 0x16A2C18
119410: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.Generic.ICollection<T>.Add
119411: 	|
119412: 	|-RVA: 0x16A3D00 Offset: 0x16A3D00 VA: 0x16A3D00
119413: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.Generic.ICollection<T>.Add
119414: 	|
119415: 	|-RVA: 0x16A4DEC Offset: 0x16A4DEC VA: 0x16A4DEC
119416: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.Generic.ICollection<T>.Add
119417: 	|
119418: 	|-RVA: 0x16A5ED8 Offset: 0x16A5ED8 VA: 0x16A5ED8
119419: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.Generic.ICollection<T>.Add
119420: 	|
119421: 	|-RVA: 0x16A6FB8 Offset: 0x16A6FB8 VA: 0x16A6FB8
119422: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.Generic.ICollection<T>.Add
119423: 	|
119424: 	|-RVA: 0x16A7FF4 Offset: 0x16A7FF4 VA: 0x16A7FF4
119425: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.Generic.ICollection<T>.Add
119426: 	|
119427: 	|-RVA: 0x16A908C Offset: 0x16A908C VA: 0x16A908C
119428: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.Generic.ICollection<T>.Add
119429: 	|
119430: 	|-RVA: 0x16AA12C Offset: 0x16AA12C VA: 0x16AA12C
119431: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.Generic.ICollection<T>.Add
119432: 	|
119433: 	|-RVA: 0x16AB1E4 Offset: 0x16AB1E4 VA: 0x16AB1E4
119434: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.Generic.ICollection<T>.Add
119435: 	|
119436: 	|-RVA: 0x16AC2D8 Offset: 0x16AC2D8 VA: 0x16AC2D8
---
119721: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.Generic.ICollection<T>.Clear
119722: 	|
119723: 	|-RVA: 0x169962C Offset: 0x169962C VA: 0x169962C
119724: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.Generic.ICollection<T>.Clear
119725: 	|
119726: 	|-RVA: 0x169A714 Offset: 0x169A714 VA: 0x169A714
119727: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.Generic.ICollection<T>.Clear
119728: 	|
119729: 	|-RVA: 0x169B750 Offset: 0x169B750 VA: 0x169B750
119730: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.Generic.ICollection<T>.Clear
119731: 	|
119732: 	|-RVA: 0x169C7E8 Offset: 0x169C7E8 VA: 0x169C7E8
119733: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.Generic.ICollection<T>.Clear
119734: 	|
119735: 	|-RVA: 0x169D8D4 Offset: 0x169D8D4 VA: 0x169D8D4
119736: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.Generic.ICollection<T>.Clear
119737: 	|
119738: 	|-RVA: 0x169E918 Offset: 0x169E918 VA: 0x169E918
119739: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.Generic.ICollection<T>.Clear
119740: 	|
119741: 	|-RVA: 0x169F9A8 Offset: 0x169F9A8 VA: 0x169F9A8
119742: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.Generic.ICollection<T>.Clear
119743: 	|
119744: 	|-RVA: 0x16A0AA0 Offset: 0x16A0AA0 VA: 0x16A0AA0
119745: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.Generic.ICollection<T>.Clear
119746: 	|
119747: 	|-RVA: 0x16A1B64 Offset: 0x16A1B64 VA: 0x16A1B64
119748: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.Generic.ICollection<T>.Clear
119749: 	|
119750: 	|-RVA: 0x16A2C24 Offset: 0x16A2C24 VA: 0x16A2C24
119751: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.Generic.ICollection<T>.Clear
119752: 	|
119753: 	|-RVA: 0x16A3D0C Offset: 0x16A3D0C VA: 0x16A3D0C
119754: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.Generic.ICollection<T>.Clear
119755: 	|
119756: 	|-RVA: 0x16A4DF8 Offset: 0x16A4DF8 VA: 0x16A4DF8
119757: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.Generic.ICollection<T>.Clear
119758: 	|
119759: 	|-RVA: 0x16A5EE4 Offset: 0x16A5EE4 VA: 0x16A5EE4
119760: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.Generic.ICollection<T>.Clear
119761: 	|
119762: 	|-RVA: 0x16A6FC4 Offset: 0x16A6FC4 VA: 0x16A6FC4
119763: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.Generic.ICollection<T>.Clear
119764: 	|
119765: 	|-RVA: 0x16A8000 Offset: 0x16A8000 VA: 0x16A8000
119766: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.Generic.ICollection<T>.Clear
119767: 	|
119768: 	|-RVA: 0x16A9098 Offset: 0x16A9098 VA: 0x16A9098
119769: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.Generic.ICollection<T>.Clear
119770: 	|
119771: 	|-RVA: 0x16AA138 Offset: 0x16AA138 VA: 0x16AA138
119772: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.Generic.ICollection<T>.Clear
119773: 	|
119774: 	|-RVA: 0x16AB1F0 Offset: 0x16AB1F0 VA: 0x16AB1F0
119775: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.Generic.ICollection<T>.Clear
119776: 	|
119777: 	|-RVA: 0x16AC2E4 Offset: 0x16AC2E4 VA: 0x16AC2E4
---
120062: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.Generic.IList<T>.Insert
120063: 	|
120064: 	|-RVA: 0x1699638 Offset: 0x1699638 VA: 0x1699638
120065: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.Generic.IList<T>.Insert
120066: 	|
120067: 	|-RVA: 0x169A720 Offset: 0x169A720 VA: 0x169A720
120068: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.Generic.IList<T>.Insert
120069: 	|
120070: 	|-RVA: 0x169B75C Offset: 0x169B75C VA: 0x169B75C
120071: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.Generic.IList<T>.Insert
120072: 	|
120073: 	|-RVA: 0x169C7F4 Offset: 0x169C7F4 VA: 0x169C7F4
120074: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.Generic.IList<T>.Insert
120075: 	|
120076: 	|-RVA: 0x169D8E0 Offset: 0x169D8E0 VA: 0x169D8E0
120077: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.Generic.IList<T>.Insert
120078: 	|
120079: 	|-RVA: 0x169E924 Offset: 0x169E924 VA: 0x169E924
120080: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.Generic.IList<T>.Insert
120081: 	|
120082: 	|-RVA: 0x169F9B4 Offset: 0x169F9B4 VA: 0x169F9B4
120083: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.Generic.IList<T>.Insert
120084: 	|
120085: 	|-RVA: 0x16A0AAC Offset: 0x16A0AAC VA: 0x16A0AAC
120086: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.Generic.IList<T>.Insert
120087: 	|
120088: 	|-RVA: 0x16A1B70 Offset: 0x16A1B70 VA: 0x16A1B70
120089: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.Generic.IList<T>.Insert
120090: 	|
120091: 	|-RVA: 0x16A2C30 Offset: 0x16A2C30 VA: 0x16A2C30
120092: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.Generic.IList<T>.Insert
120093: 	|
120094: 	|-RVA: 0x16A3D18 Offset: 0x16A3D18 VA: 0x16A3D18
120095: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.Generic.IList<T>.Insert
120096: 	|
120097: 	|-RVA: 0x16A4E04 Offset: 0x16A4E04 VA: 0x16A4E04
120098: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.Generic.IList<T>.Insert
120099: 	|
120100: 	|-RVA: 0x16A5EF0 Offset: 0x16A5EF0 VA: 0x16A5EF0
120101: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.Generic.IList<T>.Insert
120102: 	|
120103: 	|-RVA: 0x16A6FD0 Offset: 0x16A6FD0 VA: 0x16A6FD0
120104: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.Generic.IList<T>.Insert
120105: 	|
120106: 	|-RVA: 0x16A800C Offset: 0x16A800C VA: 0x16A800C
120107: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.Generic.IList<T>.Insert
120108: 	|
120109: 	|-RVA: 0x16A90A4 Offset: 0x16A90A4 VA: 0x16A90A4
120110: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.Generic.IList<T>.Insert
120111: 	|
120112: 	|-RVA: 0x16AA144 Offset: 0x16AA144 VA: 0x16AA144
120113: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.Generic.IList<T>.Insert
120114: 	|
120115: 	|-RVA: 0x16AB1FC Offset: 0x16AB1FC VA: 0x16AB1FC
120116: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.Generic.IList<T>.Insert
120117: 	|
120118: 	|-RVA: 0x16AC2F0 Offset: 0x16AC2F0 VA: 0x16AC2F0
---
120403: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.Generic.ICollection<T>.Remove
120404: 	|
120405: 	|-RVA: 0x1699644 Offset: 0x1699644 VA: 0x1699644
120406: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.Generic.ICollection<T>.Remove
120407: 	|
120408: 	|-RVA: 0x169A72C Offset: 0x169A72C VA: 0x169A72C
120409: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.Generic.ICollection<T>.Remove
120410: 	|
120411: 	|-RVA: 0x169B768 Offset: 0x169B768 VA: 0x169B768
120412: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.Generic.ICollection<T>.Remove
120413: 	|
120414: 	|-RVA: 0x169C800 Offset: 0x169C800 VA: 0x169C800
120415: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.Generic.ICollection<T>.Remove
120416: 	|
120417: 	|-RVA: 0x169D8EC Offset: 0x169D8EC VA: 0x169D8EC
120418: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.Generic.ICollection<T>.Remove
120419: 	|
120420: 	|-RVA: 0x169E930 Offset: 0x169E930 VA: 0x169E930
120421: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.Generic.ICollection<T>.Remove
120422: 	|
120423: 	|-RVA: 0x169F9C0 Offset: 0x169F9C0 VA: 0x169F9C0
120424: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.Generic.ICollection<T>.Remove
120425: 	|
120426: 	|-RVA: 0x16A0AB8 Offset: 0x16A0AB8 VA: 0x16A0AB8
120427: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.Generic.ICollection<T>.Remove
120428: 	|
120429: 	|-RVA: 0x16A1B7C Offset: 0x16A1B7C VA: 0x16A1B7C
120430: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.Generic.ICollection<T>.Remove
120431: 	|
120432: 	|-RVA: 0x16A2C3C Offset: 0x16A2C3C VA: 0x16A2C3C
120433: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.Generic.ICollection<T>.Remove
120434: 	|
120435: 	|-RVA: 0x16A3D24 Offset: 0x16A3D24 VA: 0x16A3D24
120436: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.Generic.ICollection<T>.Remove
120437: 	|
120438: 	|-RVA: 0x16A4E10 Offset: 0x16A4E10 VA: 0x16A4E10
120439: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.Generic.ICollection<T>.Remove
120440: 	|
120441: 	|-RVA: 0x16A5EFC Offset: 0x16A5EFC VA: 0x16A5EFC
120442: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.Generic.ICollection<T>.Remove
120443: 	|
120444: 	|-RVA: 0x16A6FDC Offset: 0x16A6FDC VA: 0x16A6FDC
120445: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.Generic.ICollection<T>.Remove
120446: 	|
120447: 	|-RVA: 0x16A8018 Offset: 0x16A8018 VA: 0x16A8018
120448: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.Generic.ICollection<T>.Remove
120449: 	|
120450: 	|-RVA: 0x16A90B0 Offset: 0x16A90B0 VA: 0x16A90B0
120451: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.Generic.ICollection<T>.Remove
120452: 	|
120453: 	|-RVA: 0x16AA150 Offset: 0x16AA150 VA: 0x16AA150
120454: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.Generic.ICollection<T>.Remove
120455: 	|
120456: 	|-RVA: 0x16AB208 Offset: 0x16AB208 VA: 0x16AB208
120457: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.Generic.ICollection<T>.Remove
120458: 	|
120459: 	|-RVA: 0x16AC2FC Offset: 0x16AC2FC VA: 0x16AC2FC
---
120744: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.Generic.IList<T>.RemoveAt
120745: 	|
120746: 	|-RVA: 0x1699664 Offset: 0x1699664 VA: 0x1699664
120747: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.Generic.IList<T>.RemoveAt
120748: 	|
120749: 	|-RVA: 0x169A74C Offset: 0x169A74C VA: 0x169A74C
120750: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.Generic.IList<T>.RemoveAt
120751: 	|
120752: 	|-RVA: 0x169B788 Offset: 0x169B788 VA: 0x169B788
120753: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.Generic.IList<T>.RemoveAt
120754: 	|
120755: 	|-RVA: 0x169C820 Offset: 0x169C820 VA: 0x169C820
120756: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.Generic.IList<T>.RemoveAt
120757: 	|
120758: 	|-RVA: 0x169D90C Offset: 0x169D90C VA: 0x169D90C
120759: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.Generic.IList<T>.RemoveAt
120760: 	|
120761: 	|-RVA: 0x169E950 Offset: 0x169E950 VA: 0x169E950
120762: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.Generic.IList<T>.RemoveAt
120763: 	|
120764: 	|-RVA: 0x169F9E0 Offset: 0x169F9E0 VA: 0x169F9E0
120765: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.Generic.IList<T>.RemoveAt
120766: 	|
120767: 	|-RVA: 0x16A0AD8 Offset: 0x16A0AD8 VA: 0x16A0AD8
120768: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.Generic.IList<T>.RemoveAt
120769: 	|
120770: 	|-RVA: 0x16A1B9C Offset: 0x16A1B9C VA: 0x16A1B9C
120771: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.Generic.IList<T>.RemoveAt
120772: 	|
120773: 	|-RVA: 0x16A2C5C Offset: 0x16A2C5C VA: 0x16A2C5C
120774: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.Generic.IList<T>.RemoveAt
120775: 	|
120776: 	|-RVA: 0x16A3D44 Offset: 0x16A3D44 VA: 0x16A3D44
120777: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.Generic.IList<T>.RemoveAt
120778: 	|
120779: 	|-RVA: 0x16A4E30 Offset: 0x16A4E30 VA: 0x16A4E30
120780: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.Generic.IList<T>.RemoveAt
120781: 	|
120782: 	|-RVA: 0x16A5F1C Offset: 0x16A5F1C VA: 0x16A5F1C
120783: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.Generic.IList<T>.RemoveAt
120784: 	|
120785: 	|-RVA: 0x16A6FFC Offset: 0x16A6FFC VA: 0x16A6FFC
120786: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.Generic.IList<T>.RemoveAt
120787: 	|
120788: 	|-RVA: 0x16A8038 Offset: 0x16A8038 VA: 0x16A8038
120789: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.Generic.IList<T>.RemoveAt
120790: 	|
120791: 	|-RVA: 0x16A90D0 Offset: 0x16A90D0 VA: 0x16A90D0
120792: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.Generic.IList<T>.RemoveAt
120793: 	|
120794: 	|-RVA: 0x16AA170 Offset: 0x16AA170 VA: 0x16AA170
120795: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.Generic.IList<T>.RemoveAt
120796: 	|
120797: 	|-RVA: 0x16AB228 Offset: 0x16AB228 VA: 0x16AB228
120798: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.Generic.IList<T>.RemoveAt
120799: 	|
120800: 	|-RVA: 0x16AC31C Offset: 0x16AC31C VA: 0x16AC31C
---
121085: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.IEnumerable.GetEnumerator
121086: 	|
121087: 	|-RVA: 0x1699670 Offset: 0x1699670 VA: 0x1699670
121088: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.IEnumerable.GetEnumerator
121089: 	|
121090: 	|-RVA: 0x169A758 Offset: 0x169A758 VA: 0x169A758
121091: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.IEnumerable.GetEnumerator
121092: 	|
121093: 	|-RVA: 0x169B794 Offset: 0x169B794 VA: 0x169B794
121094: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.IEnumerable.GetEnumerator
121095: 	|
121096: 	|-RVA: 0x169C82C Offset: 0x169C82C VA: 0x169C82C
121097: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.IEnumerable.GetEnumerator
121098: 	|
121099: 	|-RVA: 0x169D918 Offset: 0x169D918 VA: 0x169D918
121100: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.IEnumerable.GetEnumerator
121101: 	|
121102: 	|-RVA: 0x169E95C Offset: 0x169E95C VA: 0x169E95C
121103: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.IEnumerable.GetEnumerator
121104: 	|
121105: 	|-RVA: 0x169F9EC Offset: 0x169F9EC VA: 0x169F9EC
121106: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.IEnumerable.GetEnumerator
121107: 	|
121108: 	|-RVA: 0x16A0AE4 Offset: 0x16A0AE4 VA: 0x16A0AE4
121109: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.IEnumerable.GetEnumerator
121110: 	|
121111: 	|-RVA: 0x16A1BA8 Offset: 0x16A1BA8 VA: 0x16A1BA8
121112: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.IEnumerable.GetEnumerator
121113: 	|
121114: 	|-RVA: 0x16A2C68 Offset: 0x16A2C68 VA: 0x16A2C68
121115: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.IEnumerable.GetEnumerator
121116: 	|
121117: 	|-RVA: 0x16A3D50 Offset: 0x16A3D50 VA: 0x16A3D50
121118: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.IEnumerable.GetEnumerator
121119: 	|
121120: 	|-RVA: 0x16A4E3C Offset: 0x16A4E3C VA: 0x16A4E3C
121121: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.IEnumerable.GetEnumerator
121122: 	|
121123: 	|-RVA: 0x16A5F28 Offset: 0x16A5F28 VA: 0x16A5F28
121124: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.IEnumerable.GetEnumerator
121125: 	|
121126: 	|-RVA: 0x16A7008 Offset: 0x16A7008 VA: 0x16A7008
121127: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.IEnumerable.GetEnumerator
121128: 	|
121129: 	|-RVA: 0x16A8044 Offset: 0x16A8044 VA: 0x16A8044
121130: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.IEnumerable.GetEnumerator
121131: 	|
121132: 	|-RVA: 0x16A90DC Offset: 0x16A90DC VA: 0x16A90DC
121133: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.IEnumerable.GetEnumerator
121134: 	|
121135: 	|-RVA: 0x16AA17C Offset: 0x16AA17C VA: 0x16AA17C
121136: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.IEnumerable.GetEnumerator
121137: 	|
121138: 	|-RVA: 0x16AB234 Offset: 0x16AB234 VA: 0x16AB234
121139: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.IEnumerable.GetEnumerator
121140: 	|
121141: 	|-RVA: 0x16AC328 Offset: 0x16AC328 VA: 0x16AC328
---
121426: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.ICollection.get_IsSynchronized
121427: 	|
121428: 	|-RVA: 0x169971C Offset: 0x169971C VA: 0x169971C
121429: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.ICollection.get_IsSynchronized
121430: 	|
121431: 	|-RVA: 0x169A804 Offset: 0x169A804 VA: 0x169A804
121432: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.ICollection.get_IsSynchronized
121433: 	|
121434: 	|-RVA: 0x169B840 Offset: 0x169B840 VA: 0x169B840
121435: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.ICollection.get_IsSynchronized
121436: 	|
121437: 	|-RVA: 0x169C8D8 Offset: 0x169C8D8 VA: 0x169C8D8
121438: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.ICollection.get_IsSynchronized
121439: 	|
121440: 	|-RVA: 0x169D9C4 Offset: 0x169D9C4 VA: 0x169D9C4
121441: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.ICollection.get_IsSynchronized
121442: 	|
121443: 	|-RVA: 0x169EA08 Offset: 0x169EA08 VA: 0x169EA08
121444: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.ICollection.get_IsSynchronized
121445: 	|
121446: 	|-RVA: 0x169FA98 Offset: 0x169FA98 VA: 0x169FA98
121447: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.ICollection.get_IsSynchronized
121448: 	|
121449: 	|-RVA: 0x16A0B90 Offset: 0x16A0B90 VA: 0x16A0B90
121450: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.ICollection.get_IsSynchronized
121451: 	|
121452: 	|-RVA: 0x16A1C54 Offset: 0x16A1C54 VA: 0x16A1C54
121453: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.ICollection.get_IsSynchronized
121454: 	|
121455: 	|-RVA: 0x16A2D14 Offset: 0x16A2D14 VA: 0x16A2D14
121456: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.ICollection.get_IsSynchronized
121457: 	|
121458: 	|-RVA: 0x16A3DFC Offset: 0x16A3DFC VA: 0x16A3DFC
121459: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.ICollection.get_IsSynchronized
121460: 	|
121461: 	|-RVA: 0x16A4EE8 Offset: 0x16A4EE8 VA: 0x16A4EE8
121462: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.ICollection.get_IsSynchronized
121463: 	|
121464: 	|-RVA: 0x16A5FD4 Offset: 0x16A5FD4 VA: 0x16A5FD4
121465: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.ICollection.get_IsSynchronized
121466: 	|
121467: 	|-RVA: 0x16A70B4 Offset: 0x16A70B4 VA: 0x16A70B4
121468: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.ICollection.get_IsSynchronized
121469: 	|
121470: 	|-RVA: 0x16A80F0 Offset: 0x16A80F0 VA: 0x16A80F0
121471: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.ICollection.get_IsSynchronized
121472: 	|
121473: 	|-RVA: 0x16A9188 Offset: 0x16A9188 VA: 0x16A9188
121474: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.ICollection.get_IsSynchronized
121475: 	|
121476: 	|-RVA: 0x16AA228 Offset: 0x16AA228 VA: 0x16AA228
121477: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.ICollection.get_IsSynchronized
121478: 	|
121479: 	|-RVA: 0x16AB2E0 Offset: 0x16AB2E0 VA: 0x16AB2E0
121480: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.ICollection.get_IsSynchronized
121481: 	|
121482: 	|-RVA: 0x16AC3D4 Offset: 0x16AC3D4 VA: 0x16AC3D4
---
121767: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.ICollection.get_SyncRoot
121768: 	|
121769: 	|-RVA: 0x1699724 Offset: 0x1699724 VA: 0x1699724
121770: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.ICollection.get_SyncRoot
121771: 	|
121772: 	|-RVA: 0x169A80C Offset: 0x169A80C VA: 0x169A80C
121773: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.ICollection.get_SyncRoot
121774: 	|
121775: 	|-RVA: 0x169B848 Offset: 0x169B848 VA: 0x169B848
121776: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.ICollection.get_SyncRoot
121777: 	|
121778: 	|-RVA: 0x169C8E0 Offset: 0x169C8E0 VA: 0x169C8E0
121779: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.ICollection.get_SyncRoot
121780: 	|
121781: 	|-RVA: 0x169D9CC Offset: 0x169D9CC VA: 0x169D9CC
121782: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.ICollection.get_SyncRoot
121783: 	|
121784: 	|-RVA: 0x169EA10 Offset: 0x169EA10 VA: 0x169EA10
121785: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.ICollection.get_SyncRoot
121786: 	|
121787: 	|-RVA: 0x169FAA0 Offset: 0x169FAA0 VA: 0x169FAA0
121788: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.ICollection.get_SyncRoot
121789: 	|
121790: 	|-RVA: 0x16A0B98 Offset: 0x16A0B98 VA: 0x16A0B98
121791: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.ICollection.get_SyncRoot
121792: 	|
121793: 	|-RVA: 0x16A1C5C Offset: 0x16A1C5C VA: 0x16A1C5C
121794: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.ICollection.get_SyncRoot
121795: 	|
121796: 	|-RVA: 0x16A2D1C Offset: 0x16A2D1C VA: 0x16A2D1C
121797: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.ICollection.get_SyncRoot
121798: 	|
121799: 	|-RVA: 0x16A3E04 Offset: 0x16A3E04 VA: 0x16A3E04
121800: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.ICollection.get_SyncRoot
121801: 	|
121802: 	|-RVA: 0x16A4EF0 Offset: 0x16A4EF0 VA: 0x16A4EF0
121803: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.ICollection.get_SyncRoot
121804: 	|
121805: 	|-RVA: 0x16A5FDC Offset: 0x16A5FDC VA: 0x16A5FDC
121806: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.ICollection.get_SyncRoot
121807: 	|
121808: 	|-RVA: 0x16A70BC Offset: 0x16A70BC VA: 0x16A70BC
121809: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.ICollection.get_SyncRoot
121810: 	|
121811: 	|-RVA: 0x16A80F8 Offset: 0x16A80F8 VA: 0x16A80F8
121812: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.ICollection.get_SyncRoot
121813: 	|
121814: 	|-RVA: 0x16A9190 Offset: 0x16A9190 VA: 0x16A9190
121815: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.ICollection.get_SyncRoot
121816: 	|
121817: 	|-RVA: 0x16AA230 Offset: 0x16AA230 VA: 0x16AA230
121818: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.ICollection.get_SyncRoot
121819: 	|
121820: 	|-RVA: 0x16AB2E8 Offset: 0x16AB2E8 VA: 0x16AB2E8
121821: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.ICollection.get_SyncRoot
121822: 	|
121823: 	|-RVA: 0x16AC3DC Offset: 0x16AC3DC VA: 0x16AC3DC
---
122108: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.ICollection.CopyTo
122109: 	|
122110: 	|-RVA: 0x1699838 Offset: 0x1699838 VA: 0x1699838
122111: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.ICollection.CopyTo
122112: 	|
122113: 	|-RVA: 0x169A920 Offset: 0x169A920 VA: 0x169A920
122114: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.ICollection.CopyTo
122115: 	|
122116: 	|-RVA: 0x169B95C Offset: 0x169B95C VA: 0x169B95C
122117: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.ICollection.CopyTo
122118: 	|
122119: 	|-RVA: 0x169C9F4 Offset: 0x169C9F4 VA: 0x169C9F4
122120: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.ICollection.CopyTo
122121: 	|
122122: 	|-RVA: 0x169DAE0 Offset: 0x169DAE0 VA: 0x169DAE0
122123: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.ICollection.CopyTo
122124: 	|
122125: 	|-RVA: 0x169EB24 Offset: 0x169EB24 VA: 0x169EB24
122126: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.ICollection.CopyTo
122127: 	|
122128: 	|-RVA: 0x169FBB4 Offset: 0x169FBB4 VA: 0x169FBB4
122129: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.ICollection.CopyTo
122130: 	|
122131: 	|-RVA: 0x16A0CAC Offset: 0x16A0CAC VA: 0x16A0CAC
122132: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.ICollection.CopyTo
122133: 	|
122134: 	|-RVA: 0x16A1D70 Offset: 0x16A1D70 VA: 0x16A1D70
122135: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.ICollection.CopyTo
122136: 	|
122137: 	|-RVA: 0x16A2E30 Offset: 0x16A2E30 VA: 0x16A2E30
122138: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.ICollection.CopyTo
122139: 	|
122140: 	|-RVA: 0x16A3F18 Offset: 0x16A3F18 VA: 0x16A3F18
122141: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.ICollection.CopyTo
122142: 	|
122143: 	|-RVA: 0x16A5004 Offset: 0x16A5004 VA: 0x16A5004
122144: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.ICollection.CopyTo
122145: 	|
122146: 	|-RVA: 0x16A60F0 Offset: 0x16A60F0 VA: 0x16A60F0
122147: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.ICollection.CopyTo
122148: 	|
122149: 	|-RVA: 0x16A71D0 Offset: 0x16A71D0 VA: 0x16A71D0
122150: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.ICollection.CopyTo
122151: 	|
122152: 	|-RVA: 0x16A820C Offset: 0x16A820C VA: 0x16A820C
122153: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.ICollection.CopyTo
122154: 	|
122155: 	|-RVA: 0x16A92A4 Offset: 0x16A92A4 VA: 0x16A92A4
122156: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.ICollection.CopyTo
122157: 	|
122158: 	|-RVA: 0x16AA344 Offset: 0x16AA344 VA: 0x16AA344
122159: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.ICollection.CopyTo
122160: 	|
122161: 	|-RVA: 0x16AB3FC Offset: 0x16AB3FC VA: 0x16AB3FC
122162: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.ICollection.CopyTo
122163: 	|
122164: 	|-RVA: 0x16AC4F0 Offset: 0x16AC4F0 VA: 0x16AC4F0
---
122449: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.IList.get_IsFixedSize
122450: 	|
122451: 	|-RVA: 0x1699D58 Offset: 0x1699D58 VA: 0x1699D58
122452: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.IList.get_IsFixedSize
122453: 	|
122454: 	|-RVA: 0x169AE40 Offset: 0x169AE40 VA: 0x169AE40
122455: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.IList.get_IsFixedSize
122456: 	|
122457: 	|-RVA: 0x169BE60 Offset: 0x169BE60 VA: 0x169BE60
122458: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.IList.get_IsFixedSize
122459: 	|
122460: 	|-RVA: 0x169CF18 Offset: 0x169CF18 VA: 0x169CF18
122461: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.IList.get_IsFixedSize
122462: 	|
122463: 	|-RVA: 0x169E000 Offset: 0x169E000 VA: 0x169E000
122464: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.IList.get_IsFixedSize
122465: 	|
122466: 	|-RVA: 0x169F028 Offset: 0x169F028 VA: 0x169F028
122467: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.IList.get_IsFixedSize
122468: 	|
122469: 	|-RVA: 0x16A00D4 Offset: 0x16A00D4 VA: 0x16A00D4
122470: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.IList.get_IsFixedSize
122471: 	|
122472: 	|-RVA: 0x16A11DC Offset: 0x16A11DC VA: 0x16A11DC
122473: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.IList.get_IsFixedSize
122474: 	|
122475: 	|-RVA: 0x16A2284 Offset: 0x16A2284 VA: 0x16A2284
122476: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.IList.get_IsFixedSize
122477: 	|
122478: 	|-RVA: 0x16A3350 Offset: 0x16A3350 VA: 0x16A3350
122479: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.IList.get_IsFixedSize
122480: 	|
122481: 	|-RVA: 0x16A443C Offset: 0x16A443C VA: 0x16A443C
122482: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.IList.get_IsFixedSize
122483: 	|
122484: 	|-RVA: 0x16A5528 Offset: 0x16A5528 VA: 0x16A5528
122485: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.IList.get_IsFixedSize
122486: 	|
122487: 	|-RVA: 0x16A6610 Offset: 0x16A6610 VA: 0x16A6610
122488: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.IList.get_IsFixedSize
122489: 	|
122490: 	|-RVA: 0x16A76F0 Offset: 0x16A76F0 VA: 0x16A76F0
122491: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.IList.get_IsFixedSize
122492: 	|
122493: 	|-RVA: 0x16A8710 Offset: 0x16A8710 VA: 0x16A8710
122494: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.IList.get_IsFixedSize
122495: 	|
122496: 	|-RVA: 0x16A97C4 Offset: 0x16A97C4 VA: 0x16A97C4
122497: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.IList.get_IsFixedSize
122498: 	|
122499: 	|-RVA: 0x16AA858 Offset: 0x16AA858 VA: 0x16AA858
122500: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.IList.get_IsFixedSize
122501: 	|
122502: 	|-RVA: 0x16AB920 Offset: 0x16AB920 VA: 0x16AB920
122503: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.IList.get_IsFixedSize
122504: 	|
122505: 	|-RVA: 0x16ACA14 Offset: 0x16ACA14 VA: 0x16ACA14
---
122790: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.IList.get_IsReadOnly
122791: 	|
122792: 	|-RVA: 0x1699D60 Offset: 0x1699D60 VA: 0x1699D60
122793: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.IList.get_IsReadOnly
122794: 	|
122795: 	|-RVA: 0x169AE48 Offset: 0x169AE48 VA: 0x169AE48
122796: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.IList.get_IsReadOnly
122797: 	|
122798: 	|-RVA: 0x169BE68 Offset: 0x169BE68 VA: 0x169BE68
122799: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.IList.get_IsReadOnly
122800: 	|
122801: 	|-RVA: 0x169CF20 Offset: 0x169CF20 VA: 0x169CF20
122802: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.IList.get_IsReadOnly
122803: 	|
122804: 	|-RVA: 0x169E008 Offset: 0x169E008 VA: 0x169E008
122805: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.IList.get_IsReadOnly
122806: 	|
122807: 	|-RVA: 0x169F030 Offset: 0x169F030 VA: 0x169F030
122808: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.IList.get_IsReadOnly
122809: 	|
122810: 	|-RVA: 0x16A00DC Offset: 0x16A00DC VA: 0x16A00DC
122811: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.IList.get_IsReadOnly
122812: 	|
122813: 	|-RVA: 0x16A11E4 Offset: 0x16A11E4 VA: 0x16A11E4
122814: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.IList.get_IsReadOnly
122815: 	|
122816: 	|-RVA: 0x16A228C Offset: 0x16A228C VA: 0x16A228C
122817: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.IList.get_IsReadOnly
122818: 	|
122819: 	|-RVA: 0x16A3358 Offset: 0x16A3358 VA: 0x16A3358
122820: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.IList.get_IsReadOnly
122821: 	|
122822: 	|-RVA: 0x16A4444 Offset: 0x16A4444 VA: 0x16A4444
122823: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.IList.get_IsReadOnly
122824: 	|
122825: 	|-RVA: 0x16A5530 Offset: 0x16A5530 VA: 0x16A5530
122826: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.IList.get_IsReadOnly
122827: 	|
122828: 	|-RVA: 0x16A6618 Offset: 0x16A6618 VA: 0x16A6618
122829: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.IList.get_IsReadOnly
122830: 	|
122831: 	|-RVA: 0x16A76F8 Offset: 0x16A76F8 VA: 0x16A76F8
122832: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.IList.get_IsReadOnly
122833: 	|
122834: 	|-RVA: 0x16A8718 Offset: 0x16A8718 VA: 0x16A8718
122835: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.IList.get_IsReadOnly
122836: 	|
122837: 	|-RVA: 0x16A97CC Offset: 0x16A97CC VA: 0x16A97CC
122838: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.IList.get_IsReadOnly
122839: 	|
122840: 	|-RVA: 0x16AA860 Offset: 0x16AA860 VA: 0x16AA860
122841: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.IList.get_IsReadOnly
122842: 	|
122843: 	|-RVA: 0x16AB928 Offset: 0x16AB928 VA: 0x16AB928
122844: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.IList.get_IsReadOnly
122845: 	|
122846: 	|-RVA: 0x16ACA1C Offset: 0x16ACA1C VA: 0x16ACA1C
---
123131: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.IList.get_Item
123132: 	|
123133: 	|-RVA: 0x1699D68 Offset: 0x1699D68 VA: 0x1699D68
123134: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.IList.get_Item
123135: 	|
123136: 	|-RVA: 0x169AE50 Offset: 0x169AE50 VA: 0x169AE50
123137: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.IList.get_Item
123138: 	|
123139: 	|-RVA: 0x169BE70 Offset: 0x169BE70 VA: 0x169BE70
123140: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.IList.get_Item
123141: 	|
123142: 	|-RVA: 0x169CF28 Offset: 0x169CF28 VA: 0x169CF28
123143: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.IList.get_Item
123144: 	|
123145: 	|-RVA: 0x169E010 Offset: 0x169E010 VA: 0x169E010
123146: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.IList.get_Item
123147: 	|
123148: 	|-RVA: 0x169F038 Offset: 0x169F038 VA: 0x169F038
123149: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.IList.get_Item
123150: 	|
123151: 	|-RVA: 0x16A00E4 Offset: 0x16A00E4 VA: 0x16A00E4
123152: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.IList.get_Item
123153: 	|
123154: 	|-RVA: 0x16A11EC Offset: 0x16A11EC VA: 0x16A11EC
123155: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.IList.get_Item
123156: 	|
123157: 	|-RVA: 0x16A2294 Offset: 0x16A2294 VA: 0x16A2294
123158: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.IList.get_Item
123159: 	|
123160: 	|-RVA: 0x16A3360 Offset: 0x16A3360 VA: 0x16A3360
123161: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.IList.get_Item
123162: 	|
123163: 	|-RVA: 0x16A444C Offset: 0x16A444C VA: 0x16A444C
123164: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.IList.get_Item
123165: 	|
123166: 	|-RVA: 0x16A5538 Offset: 0x16A5538 VA: 0x16A5538
123167: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.IList.get_Item
123168: 	|
123169: 	|-RVA: 0x16A6620 Offset: 0x16A6620 VA: 0x16A6620
123170: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.IList.get_Item
123171: 	|
123172: 	|-RVA: 0x16A7700 Offset: 0x16A7700 VA: 0x16A7700
123173: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.IList.get_Item
123174: 	|
123175: 	|-RVA: 0x16A8720 Offset: 0x16A8720 VA: 0x16A8720
123176: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.IList.get_Item
123177: 	|
123178: 	|-RVA: 0x16A97D4 Offset: 0x16A97D4 VA: 0x16A97D4
123179: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.IList.get_Item
123180: 	|
123181: 	|-RVA: 0x16AA868 Offset: 0x16AA868 VA: 0x16AA868
123182: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.IList.get_Item
123183: 	|
123184: 	|-RVA: 0x16AB930 Offset: 0x16AB930 VA: 0x16AB930
123185: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.IList.get_Item
123186: 	|
123187: 	|-RVA: 0x16ACA24 Offset: 0x16ACA24 VA: 0x16ACA24
---
123472: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.IList.set_Item
123473: 	|
123474: 	|-RVA: 0x1699E6C Offset: 0x1699E6C VA: 0x1699E6C
123475: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.IList.set_Item
123476: 	|
123477: 	|-RVA: 0x169AF54 Offset: 0x169AF54 VA: 0x169AF54
123478: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.IList.set_Item
123479: 	|
123480: 	|-RVA: 0x169BF58 Offset: 0x169BF58 VA: 0x169BF58
123481: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.IList.set_Item
123482: 	|
123483: 	|-RVA: 0x169D030 Offset: 0x169D030 VA: 0x169D030
123484: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.IList.set_Item
123485: 	|
123486: 	|-RVA: 0x169E114 Offset: 0x169E114 VA: 0x169E114
123487: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.IList.set_Item
123488: 	|
123489: 	|-RVA: 0x169F120 Offset: 0x169F120 VA: 0x169F120
123490: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.IList.set_Item
123491: 	|
123492: 	|-RVA: 0x16A01E8 Offset: 0x16A01E8 VA: 0x16A01E8
123493: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.IList.set_Item
123494: 	|
123495: 	|-RVA: 0x16A12FC Offset: 0x16A12FC VA: 0x16A12FC
123496: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.IList.set_Item
123497: 	|
123498: 	|-RVA: 0x16A238C Offset: 0x16A238C VA: 0x16A238C
123499: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.IList.set_Item
123500: 	|
123501: 	|-RVA: 0x16A3464 Offset: 0x16A3464 VA: 0x16A3464
123502: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.IList.set_Item
123503: 	|
123504: 	|-RVA: 0x16A4554 Offset: 0x16A4554 VA: 0x16A4554
123505: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.IList.set_Item
123506: 	|
123507: 	|-RVA: 0x16A5640 Offset: 0x16A5640 VA: 0x16A5640
123508: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.IList.set_Item
123509: 	|
123510: 	|-RVA: 0x16A6724 Offset: 0x16A6724 VA: 0x16A6724
123511: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.IList.set_Item
123512: 	|
123513: 	|-RVA: 0x16A7804 Offset: 0x16A7804 VA: 0x16A7804
123514: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.IList.set_Item
123515: 	|
123516: 	|-RVA: 0x16A8808 Offset: 0x16A8808 VA: 0x16A8808
123517: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.IList.set_Item
123518: 	|
123519: 	|-RVA: 0x16A98D8 Offset: 0x16A98D8 VA: 0x16A98D8
123520: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.IList.set_Item
123521: 	|
123522: 	|-RVA: 0x16AA960 Offset: 0x16AA960 VA: 0x16AA960
123523: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.IList.set_Item
123524: 	|
123525: 	|-RVA: 0x16ABA38 Offset: 0x16ABA38 VA: 0x16ABA38
123526: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.IList.set_Item
123527: 	|
123528: 	|-RVA: 0x16ACB2C Offset: 0x16ACB2C VA: 0x16ACB2C
---
123813: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.IList.Add
123814: 	|
123815: 	|-RVA: 0x1699E78 Offset: 0x1699E78 VA: 0x1699E78
123816: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.IList.Add
123817: 	|
123818: 	|-RVA: 0x169AF60 Offset: 0x169AF60 VA: 0x169AF60
123819: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.IList.Add
123820: 	|
123821: 	|-RVA: 0x169BF64 Offset: 0x169BF64 VA: 0x169BF64
123822: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.IList.Add
123823: 	|
123824: 	|-RVA: 0x169D03C Offset: 0x169D03C VA: 0x169D03C
123825: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.IList.Add
123826: 	|
123827: 	|-RVA: 0x169E120 Offset: 0x169E120 VA: 0x169E120
123828: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.IList.Add
123829: 	|
123830: 	|-RVA: 0x169F12C Offset: 0x169F12C VA: 0x169F12C
123831: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.IList.Add
123832: 	|
123833: 	|-RVA: 0x16A01F4 Offset: 0x16A01F4 VA: 0x16A01F4
123834: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.IList.Add
123835: 	|
123836: 	|-RVA: 0x16A1308 Offset: 0x16A1308 VA: 0x16A1308
123837: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.IList.Add
123838: 	|
123839: 	|-RVA: 0x16A2398 Offset: 0x16A2398 VA: 0x16A2398
123840: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.IList.Add
123841: 	|
123842: 	|-RVA: 0x16A3470 Offset: 0x16A3470 VA: 0x16A3470
123843: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.IList.Add
123844: 	|
123845: 	|-RVA: 0x16A4560 Offset: 0x16A4560 VA: 0x16A4560
123846: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.IList.Add
123847: 	|
123848: 	|-RVA: 0x16A564C Offset: 0x16A564C VA: 0x16A564C
123849: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.IList.Add
123850: 	|
123851: 	|-RVA: 0x16A6730 Offset: 0x16A6730 VA: 0x16A6730
123852: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.IList.Add
123853: 	|
123854: 	|-RVA: 0x16A7810 Offset: 0x16A7810 VA: 0x16A7810
123855: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.IList.Add
123856: 	|
123857: 	|-RVA: 0x16A8814 Offset: 0x16A8814 VA: 0x16A8814
123858: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.IList.Add
123859: 	|
123860: 	|-RVA: 0x16A98E4 Offset: 0x16A98E4 VA: 0x16A98E4
123861: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.IList.Add
123862: 	|
123863: 	|-RVA: 0x16AA96C Offset: 0x16AA96C VA: 0x16AA96C
123864: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.IList.Add
123865: 	|
123866: 	|-RVA: 0x16ABA44 Offset: 0x16ABA44 VA: 0x16ABA44
123867: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.IList.Add
123868: 	|
123869: 	|-RVA: 0x16ACB38 Offset: 0x16ACB38 VA: 0x16ACB38
---
124154: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.IList.Clear
124155: 	|
124156: 	|-RVA: 0x1699E98 Offset: 0x1699E98 VA: 0x1699E98
124157: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.IList.Clear
124158: 	|
124159: 	|-RVA: 0x169AF80 Offset: 0x169AF80 VA: 0x169AF80
124160: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.IList.Clear
124161: 	|
124162: 	|-RVA: 0x169BF84 Offset: 0x169BF84 VA: 0x169BF84
124163: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.IList.Clear
124164: 	|
124165: 	|-RVA: 0x169D05C Offset: 0x169D05C VA: 0x169D05C
124166: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.IList.Clear
124167: 	|
124168: 	|-RVA: 0x169E140 Offset: 0x169E140 VA: 0x169E140
124169: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.IList.Clear
124170: 	|
124171: 	|-RVA: 0x169F14C Offset: 0x169F14C VA: 0x169F14C
124172: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.IList.Clear
124173: 	|
124174: 	|-RVA: 0x16A0214 Offset: 0x16A0214 VA: 0x16A0214
124175: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.IList.Clear
124176: 	|
124177: 	|-RVA: 0x16A1328 Offset: 0x16A1328 VA: 0x16A1328
124178: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.IList.Clear
124179: 	|
124180: 	|-RVA: 0x16A23B8 Offset: 0x16A23B8 VA: 0x16A23B8
124181: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.IList.Clear
124182: 	|
124183: 	|-RVA: 0x16A3490 Offset: 0x16A3490 VA: 0x16A3490
124184: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.IList.Clear
124185: 	|
124186: 	|-RVA: 0x16A4580 Offset: 0x16A4580 VA: 0x16A4580
124187: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.IList.Clear
124188: 	|
124189: 	|-RVA: 0x16A566C Offset: 0x16A566C VA: 0x16A566C
124190: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.IList.Clear
124191: 	|
124192: 	|-RVA: 0x16A6750 Offset: 0x16A6750 VA: 0x16A6750
124193: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.IList.Clear
124194: 	|
124195: 	|-RVA: 0x16A7830 Offset: 0x16A7830 VA: 0x16A7830
124196: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.IList.Clear
124197: 	|
124198: 	|-RVA: 0x16A8834 Offset: 0x16A8834 VA: 0x16A8834
124199: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.IList.Clear
124200: 	|
124201: 	|-RVA: 0x16A9904 Offset: 0x16A9904 VA: 0x16A9904
124202: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.IList.Clear
124203: 	|
124204: 	|-RVA: 0x16AA98C Offset: 0x16AA98C VA: 0x16AA98C
124205: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.IList.Clear
124206: 	|
124207: 	|-RVA: 0x16ABA64 Offset: 0x16ABA64 VA: 0x16ABA64
124208: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.IList.Clear
124209: 	|
124210: 	|-RVA: 0x16ACB58 Offset: 0x16ACB58 VA: 0x16ACB58
---
124495: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.IsCompatibleObject
124496: 	|
124497: 	|-RVA: 0x1699EA4 Offset: 0x1699EA4 VA: 0x1699EA4
124498: 	|-ReadOnlyCollection<DeepReflection.PathStep>.IsCompatibleObject
124499: 	|
124500: 	|-RVA: 0x169AF8C Offset: 0x169AF8C VA: 0x169AF8C
124501: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.IsCompatibleObject
124502: 	|
124503: 	|-RVA: 0x169BF90 Offset: 0x169BF90 VA: 0x169BF90
124504: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.IsCompatibleObject
124505: 	|
124506: 	|-RVA: 0x169D068 Offset: 0x169D068 VA: 0x169D068
124507: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.IsCompatibleObject
124508: 	|
124509: 	|-RVA: 0x169E14C Offset: 0x169E14C VA: 0x169E14C
124510: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.IsCompatibleObject
124511: 	|
124512: 	|-RVA: 0x169F158 Offset: 0x169F158 VA: 0x169F158
124513: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.IsCompatibleObject
124514: 	|
124515: 	|-RVA: 0x16A0220 Offset: 0x16A0220 VA: 0x16A0220
124516: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.IsCompatibleObject
124517: 	|
124518: 	|-RVA: 0x16A1334 Offset: 0x16A1334 VA: 0x16A1334
124519: 	|-ReadOnlyCollection<ParticleSystem.Particle>.IsCompatibleObject
124520: 	|
124521: 	|-RVA: 0x16A23C4 Offset: 0x16A23C4 VA: 0x16A23C4
124522: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.IsCompatibleObject
124523: 	|
124524: 	|-RVA: 0x16A349C Offset: 0x16A349C VA: 0x16A349C
124525: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.IsCompatibleObject
124526: 	|
124527: 	|-RVA: 0x16A458C Offset: 0x16A458C VA: 0x16A458C
124528: 	|-ReadOnlyCollection<ShadowUtility.Edge>.IsCompatibleObject
124529: 	|
124530: 	|-RVA: 0x16A5678 Offset: 0x16A5678 VA: 0x16A5678
124531: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.IsCompatibleObject
124532: 	|
124533: 	|-RVA: 0x16A675C Offset: 0x16A675C VA: 0x16A675C
124534: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.IsCompatibleObject
124535: 	|
124536: 	|-RVA: 0x16A783C Offset: 0x16A783C VA: 0x16A783C
124537: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.IsCompatibleObject
124538: 	|
124539: 	|-RVA: 0x16A8840 Offset: 0x16A8840 VA: 0x16A8840
124540: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.IsCompatibleObject
124541: 	|
124542: 	|-RVA: 0x16A9910 Offset: 0x16A9910 VA: 0x16A9910
124543: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.IsCompatibleObject
124544: 	|
124545: 	|-RVA: 0x16AA998 Offset: 0x16AA998 VA: 0x16AA998
124546: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.IsCompatibleObject
124547: 	|
124548: 	|-RVA: 0x16ABA70 Offset: 0x16ABA70 VA: 0x16ABA70
124549: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.IsCompatibleObject
124550: 	|
124551: 	|-RVA: 0x16ACB64 Offset: 0x16ACB64 VA: 0x16ACB64
---
124836: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.IList.Contains
124837: 	|
124838: 	|-RVA: 0x1699F74 Offset: 0x1699F74 VA: 0x1699F74
124839: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.IList.Contains
124840: 	|
124841: 	|-RVA: 0x169B054 Offset: 0x169B054 VA: 0x169B054
124842: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.IList.Contains
124843: 	|
124844: 	|-RVA: 0x169C054 Offset: 0x169C054 VA: 0x169C054
124845: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.IList.Contains
124846: 	|
124847: 	|-RVA: 0x169D134 Offset: 0x169D134 VA: 0x169D134
124848: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.IList.Contains
124849: 	|
124850: 	|-RVA: 0x169E214 Offset: 0x169E214 VA: 0x169E214
124851: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.IList.Contains
124852: 	|
124853: 	|-RVA: 0x169F214 Offset: 0x169F214 VA: 0x169F214
124854: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.IList.Contains
124855: 	|
124856: 	|-RVA: 0x16A02E8 Offset: 0x16A02E8 VA: 0x16A02E8
124857: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.IList.Contains
124858: 	|
124859: 	|-RVA: 0x16A1404 Offset: 0x16A1404 VA: 0x16A1404
124860: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.IList.Contains
124861: 	|
124862: 	|-RVA: 0x16A248C Offset: 0x16A248C VA: 0x16A248C
124863: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.IList.Contains
124864: 	|
124865: 	|-RVA: 0x16A356C Offset: 0x16A356C VA: 0x16A356C
124866: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.IList.Contains
124867: 	|
124868: 	|-RVA: 0x16A4658 Offset: 0x16A4658 VA: 0x16A4658
124869: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.IList.Contains
124870: 	|
124871: 	|-RVA: 0x16A5744 Offset: 0x16A5744 VA: 0x16A5744
124872: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.IList.Contains
124873: 	|
124874: 	|-RVA: 0x16A6824 Offset: 0x16A6824 VA: 0x16A6824
124875: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.IList.Contains
124876: 	|
124877: 	|-RVA: 0x16A7904 Offset: 0x16A7904 VA: 0x16A7904
124878: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.IList.Contains
124879: 	|
124880: 	|-RVA: 0x16A8904 Offset: 0x16A8904 VA: 0x16A8904
124881: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.IList.Contains
124882: 	|
124883: 	|-RVA: 0x16A99D8 Offset: 0x16A99D8 VA: 0x16A99D8
124884: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.IList.Contains
124885: 	|
124886: 	|-RVA: 0x16AAA60 Offset: 0x16AAA60 VA: 0x16AAA60
124887: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.IList.Contains
124888: 	|
124889: 	|-RVA: 0x16ABB3C Offset: 0x16ABB3C VA: 0x16ABB3C
124890: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.IList.Contains
124891: 	|
124892: 	|-RVA: 0x16ACC34 Offset: 0x16ACC34 VA: 0x16ACC34
---
125177: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.IList.IndexOf
125178: 	|
125179: 	|-RVA: 0x169A054 Offset: 0x169A054 VA: 0x169A054
125180: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.IList.IndexOf
125181: 	|
125182: 	|-RVA: 0x169B134 Offset: 0x169B134 VA: 0x169B134
125183: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.IList.IndexOf
125184: 	|
125185: 	|-RVA: 0x169C12C Offset: 0x169C12C VA: 0x169C12C
125186: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.IList.IndexOf
125187: 	|
125188: 	|-RVA: 0x169D214 Offset: 0x169D214 VA: 0x169D214
125189: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.IList.IndexOf
125190: 	|
125191: 	|-RVA: 0x169E2F4 Offset: 0x169E2F4 VA: 0x169E2F4
125192: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.IList.IndexOf
125193: 	|
125194: 	|-RVA: 0x169F2EC Offset: 0x169F2EC VA: 0x169F2EC
125195: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.IList.IndexOf
125196: 	|
125197: 	|-RVA: 0x16A03C8 Offset: 0x16A03C8 VA: 0x16A03C8
125198: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.IList.IndexOf
125199: 	|
125200: 	|-RVA: 0x16A14E4 Offset: 0x16A14E4 VA: 0x16A14E4
125201: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.IList.IndexOf
125202: 	|
125203: 	|-RVA: 0x16A2564 Offset: 0x16A2564 VA: 0x16A2564
125204: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.IList.IndexOf
125205: 	|
125206: 	|-RVA: 0x16A364C Offset: 0x16A364C VA: 0x16A364C
125207: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.IList.IndexOf
125208: 	|
125209: 	|-RVA: 0x16A4738 Offset: 0x16A4738 VA: 0x16A4738
125210: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.IList.IndexOf
125211: 	|
125212: 	|-RVA: 0x16A5824 Offset: 0x16A5824 VA: 0x16A5824
125213: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.IList.IndexOf
125214: 	|
125215: 	|-RVA: 0x16A6904 Offset: 0x16A6904 VA: 0x16A6904
125216: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.IList.IndexOf
125217: 	|
125218: 	|-RVA: 0x16A79E4 Offset: 0x16A79E4 VA: 0x16A79E4
125219: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.IList.IndexOf
125220: 	|
125221: 	|-RVA: 0x16A89DC Offset: 0x16A89DC VA: 0x16A89DC
125222: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.IList.IndexOf
125223: 	|
125224: 	|-RVA: 0x16A9AB8 Offset: 0x16A9AB8 VA: 0x16A9AB8
125225: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.IList.IndexOf
125226: 	|
125227: 	|-RVA: 0x16AAB38 Offset: 0x16AAB38 VA: 0x16AAB38
125228: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.IList.IndexOf
125229: 	|
125230: 	|-RVA: 0x16ABC1C Offset: 0x16ABC1C VA: 0x16ABC1C
125231: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.IList.IndexOf
125232: 	|
125233: 	|-RVA: 0x16ACD14 Offset: 0x16ACD14 VA: 0x16ACD14
---
125518: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.IList.Insert
125519: 	|
125520: 	|-RVA: 0x169A130 Offset: 0x169A130 VA: 0x169A130
125521: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.IList.Insert
125522: 	|
125523: 	|-RVA: 0x169B210 Offset: 0x169B210 VA: 0x169B210
125524: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.IList.Insert
125525: 	|
125526: 	|-RVA: 0x169C204 Offset: 0x169C204 VA: 0x169C204
125527: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.IList.Insert
125528: 	|
125529: 	|-RVA: 0x169D2F0 Offset: 0x169D2F0 VA: 0x169D2F0
125530: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.IList.Insert
125531: 	|
125532: 	|-RVA: 0x169E3D0 Offset: 0x169E3D0 VA: 0x169E3D0
125533: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.IList.Insert
125534: 	|
125535: 	|-RVA: 0x169F3C4 Offset: 0x169F3C4 VA: 0x169F3C4
125536: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.IList.Insert
125537: 	|
125538: 	|-RVA: 0x16A04A4 Offset: 0x16A04A4 VA: 0x16A04A4
125539: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.IList.Insert
125540: 	|
125541: 	|-RVA: 0x16A15C0 Offset: 0x16A15C0 VA: 0x16A15C0
125542: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.IList.Insert
125543: 	|
125544: 	|-RVA: 0x16A2638 Offset: 0x16A2638 VA: 0x16A2638
125545: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.IList.Insert
125546: 	|
125547: 	|-RVA: 0x16A3728 Offset: 0x16A3728 VA: 0x16A3728
125548: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.IList.Insert
125549: 	|
125550: 	|-RVA: 0x16A4814 Offset: 0x16A4814 VA: 0x16A4814
125551: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.IList.Insert
125552: 	|
125553: 	|-RVA: 0x16A5900 Offset: 0x16A5900 VA: 0x16A5900
125554: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.IList.Insert
125555: 	|
125556: 	|-RVA: 0x16A69E0 Offset: 0x16A69E0 VA: 0x16A69E0
125557: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.IList.Insert
125558: 	|
125559: 	|-RVA: 0x16A7AC0 Offset: 0x16A7AC0 VA: 0x16A7AC0
125560: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.IList.Insert
125561: 	|
125562: 	|-RVA: 0x16A8AB4 Offset: 0x16A8AB4 VA: 0x16A8AB4
125563: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.IList.Insert
125564: 	|
125565: 	|-RVA: 0x16A9B94 Offset: 0x16A9B94 VA: 0x16A9B94
125566: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.IList.Insert
125567: 	|
125568: 	|-RVA: 0x16AAC0C Offset: 0x16AAC0C VA: 0x16AAC0C
125569: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.IList.Insert
125570: 	|
125571: 	|-RVA: 0x16ABCF8 Offset: 0x16ABCF8 VA: 0x16ABCF8
125572: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.IList.Insert
125573: 	|
125574: 	|-RVA: 0x16ACDF0 Offset: 0x16ACDF0 VA: 0x16ACDF0
---
125859: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.IList.Remove
125860: 	|
125861: 	|-RVA: 0x169A13C Offset: 0x169A13C VA: 0x169A13C
125862: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.IList.Remove
125863: 	|
125864: 	|-RVA: 0x169B21C Offset: 0x169B21C VA: 0x169B21C
125865: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.IList.Remove
125866: 	|
125867: 	|-RVA: 0x169C210 Offset: 0x169C210 VA: 0x169C210
125868: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.IList.Remove
125869: 	|
125870: 	|-RVA: 0x169D2FC Offset: 0x169D2FC VA: 0x169D2FC
125871: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.IList.Remove
125872: 	|
125873: 	|-RVA: 0x169E3DC Offset: 0x169E3DC VA: 0x169E3DC
125874: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.IList.Remove
125875: 	|
125876: 	|-RVA: 0x169F3D0 Offset: 0x169F3D0 VA: 0x169F3D0
125877: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.IList.Remove
125878: 	|
125879: 	|-RVA: 0x16A04B0 Offset: 0x16A04B0 VA: 0x16A04B0
125880: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.IList.Remove
125881: 	|
125882: 	|-RVA: 0x16A15CC Offset: 0x16A15CC VA: 0x16A15CC
125883: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.IList.Remove
125884: 	|
125885: 	|-RVA: 0x16A2644 Offset: 0x16A2644 VA: 0x16A2644
125886: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.IList.Remove
125887: 	|
125888: 	|-RVA: 0x16A3734 Offset: 0x16A3734 VA: 0x16A3734
125889: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.IList.Remove
125890: 	|
125891: 	|-RVA: 0x16A4820 Offset: 0x16A4820 VA: 0x16A4820
125892: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.IList.Remove
125893: 	|
125894: 	|-RVA: 0x16A590C Offset: 0x16A590C VA: 0x16A590C
125895: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.IList.Remove
125896: 	|
125897: 	|-RVA: 0x16A69EC Offset: 0x16A69EC VA: 0x16A69EC
125898: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.IList.Remove
125899: 	|
125900: 	|-RVA: 0x16A7ACC Offset: 0x16A7ACC VA: 0x16A7ACC
125901: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.IList.Remove
125902: 	|
125903: 	|-RVA: 0x16A8AC0 Offset: 0x16A8AC0 VA: 0x16A8AC0
125904: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.IList.Remove
125905: 	|
125906: 	|-RVA: 0x16A9BA0 Offset: 0x16A9BA0 VA: 0x16A9BA0
125907: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.IList.Remove
125908: 	|
125909: 	|-RVA: 0x16AAC18 Offset: 0x16AAC18 VA: 0x16AAC18
125910: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.IList.Remove
125911: 	|
125912: 	|-RVA: 0x16ABD04 Offset: 0x16ABD04 VA: 0x16ABD04
125913: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.IList.Remove
125914: 	|
125915: 	|-RVA: 0x16ACDFC Offset: 0x16ACDFC VA: 0x16ACDFC
---
126200: 	|-ReadOnlyCollection<CurveMeshBuilder.CurveSegment2D>.System.Collections.IList.RemoveAt
126201: 	|
126202: 	|-RVA: 0x169A148 Offset: 0x169A148 VA: 0x169A148
126203: 	|-ReadOnlyCollection<DeepReflection.PathStep>.System.Collections.IList.RemoveAt
126204: 	|
126205: 	|-RVA: 0x169B228 Offset: 0x169B228 VA: 0x169B228
126206: 	|-ReadOnlyCollection<FormatterLocator.FormatterInfo>.System.Collections.IList.RemoveAt
126207: 	|
126208: 	|-RVA: 0x169C21C Offset: 0x169C21C VA: 0x169C21C
126209: 	|-ReadOnlyCollection<FormatterLocator.FormatterLocatorInfo>.System.Collections.IList.RemoveAt
126210: 	|
126211: 	|-RVA: 0x169D308 Offset: 0x169D308 VA: 0x169D308
126212: 	|-ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>.System.Collections.IList.RemoveAt
126213: 	|
126214: 	|-RVA: 0x169E3E8 Offset: 0x169E3E8 VA: 0x169E3E8
126215: 	|-ReadOnlyCollection<GameClientLog.LogInfo>.System.Collections.IList.RemoveAt
126216: 	|
126217: 	|-RVA: 0x169F3DC Offset: 0x169F3DC VA: 0x169F3DC
126218: 	|-ReadOnlyCollection<LodDisUpdater.LodCheckResult>.System.Collections.IList.RemoveAt
126219: 	|
126220: 	|-RVA: 0x16A04BC Offset: 0x16A04BC VA: 0x16A04BC
126221: 	|-ReadOnlyCollection<LookAtController.LookLimitedData>.System.Collections.IList.RemoveAt
126222: 	|
126223: 	|-RVA: 0x16A15D8 Offset: 0x16A15D8 VA: 0x16A15D8
126224: 	|-ReadOnlyCollection<ParticleSystem.Particle>.System.Collections.IList.RemoveAt
126225: 	|
126226: 	|-RVA: 0x16A2650 Offset: 0x16A2650 VA: 0x16A2650
126227: 	|-ReadOnlyCollection<RenderGraphDebugData.PassDebugData>.System.Collections.IList.RemoveAt
126228: 	|
126229: 	|-RVA: 0x16A3740 Offset: 0x16A3740 VA: 0x16A3740
126230: 	|-ReadOnlyCollection<RenderGraphDebugData.ResourceDebugData>.System.Collections.IList.RemoveAt
126231: 	|
126232: 	|-RVA: 0x16A482C Offset: 0x16A482C VA: 0x16A482C
126233: 	|-ReadOnlyCollection<ShadowUtility.Edge>.System.Collections.IList.RemoveAt
126234: 	|
126235: 	|-RVA: 0x16A5918 Offset: 0x16A5918 VA: 0x16A5918
126236: 	|-ReadOnlyCollection<TexturePacker_JsonArray.Frame>.System.Collections.IList.RemoveAt
126237: 	|
126238: 	|-RVA: 0x16A69F8 Offset: 0x16A69F8 VA: 0x16A69F8
126239: 	|-ReadOnlyCollection<TimeNotificationBehaviour.NotificationEntry>.System.Collections.IList.RemoveAt
126240: 	|
126241: 	|-RVA: 0x16A7AD8 Offset: 0x16A7AD8 VA: 0x16A7AD8
126242: 	|-ReadOnlyCollection<UnitySynchronizationContext.WorkRequest>.System.Collections.IList.RemoveAt
126243: 	|
126244: 	|-RVA: 0x16A8ACC Offset: 0x16A8ACC VA: 0x16A8ACC
126245: 	|-ReadOnlyCollection<XmlSchemaObjectTable.XmlSchemaObjectEntry>.System.Collections.IList.RemoveAt
126246: 	|
126247: 	|-RVA: 0x16A9BAC Offset: 0x16A9BAC VA: 0x16A9BAC
126248: 	|-ReadOnlyCollection<AutoExposureRenderer.Renderer.BufferData>.System.Collections.IList.RemoveAt
126249: 	|
126250: 	|-RVA: 0x16AAC24 Offset: 0x16AAC24 VA: 0x16AAC24
126251: 	|-ReadOnlyCollection<InstructionList.DebugView.InstructionView>.System.Collections.IList.RemoveAt
126252: 	|
126253: 	|-RVA: 0x16ABD10 Offset: 0x16ABD10 VA: 0x16ABD10
126254: 	|-ReadOnlyCollection<TargetPositionCache.CacheCurve.Item>.System.Collections.IList.RemoveAt
126255: 	|
126256: 	|-RVA: 0x16ACE08 Offset: 0x16ACE08 VA: 0x16ACE08
---
129612: 	|-ArraySortHelper<DeepReflection.PathStep>.Sort
129613: 	|
129614: 	|-RVA: 0x1DC9CC4 Offset: 0x1DC9CC4 VA: 0x1DC9CC4
129615: 	|-ArraySortHelper<DeferredTiler.PrePunctualLight>.Sort
129616: 	|
129617: 	|-RVA: 0x1DCB4A0 Offset: 0x1DCB4A0 VA: 0x1DCB4A0
129618: 	|-ArraySortHelper<FormatterLocator.FormatterInfo>.Sort
129619: 	|
129620: 	|-RVA: 0x1DCCE04 Offset: 0x1DCCE04 VA: 0x1DCCE04
129621: 	|-ArraySortHelper<FormatterLocator.FormatterLocatorInfo>.Sort
129622: 	|
129623: 	|-RVA: 0x1DCE524 Offset: 0x1DCE524 VA: 0x1DCE524
129624: 	|-ArraySortHelper<GOEEntityMoveToSync.MoveSyncPacket>.Sort
129625: 	|
129626: 	|-RVA: 0x1DCFEC0 Offset: 0x1DCFEC0 VA: 0x1DCFEC0
129627: 	|-ArraySortHelper<GameClientLog.LogInfo>.Sort
129628: 	|
129629: 	|-RVA: 0x1DD1824 Offset: 0x1DD1824 VA: 0x1DD1824
129630: 	|-ArraySortHelper<LodDisUpdater.LodCheckResult>.Sort
129631: 	|
129632: 	|-RVA: 0x1DD2F00 Offset: 0x1DD2F00 VA: 0x1DD2F00
129633: 	|-ArraySortHelper<LookAtController.LookLimitedData>.Sort
129634: 	|
129635: 	|-RVA: 0x1DD4864 Offset: 0x1DD4864 VA: 0x1DD4864
129636: 	|-ArraySortHelper<ParticleSystem.Particle>.Sort
129637: 	|
129638: 	|-RVA: 0x1DD6250 Offset: 0x1DD6250 VA: 0x1DD6250
129639: 	|-ArraySortHelper<RenderGraphDebugData.PassDebugData>.Sort
129640: 	|
129641: 	|-RVA: 0x1FB24C4 Offset: 0x1FB24C4 VA: 0x1FB24C4
129642: 	|-ArraySortHelper<RenderGraphDebugData.ResourceDebugData>.Sort
129643: 	|
129644: 	|-RVA: 0x1FB3E48 Offset: 0x1FB3E48 VA: 0x1FB3E48
129645: 	|-ArraySortHelper<ShadowUtility.Edge>.Sort
129646: 	|
129647: 	|-RVA: 0x1FB57F8 Offset: 0x1FB57F8 VA: 0x1FB57F8
129648: 	|-ArraySortHelper<TexturePacker_JsonArray.Frame>.Sort
129649: 	|
129650: 	|-RVA: 0x1FB7194 Offset: 0x1FB7194 VA: 0x1FB7194
129651: 	|-ArraySortHelper<TimeNotificationBehaviour.NotificationEntry>.Sort
129652: 	|
129653: 	|-RVA: 0x1FB8AF8 Offset: 0x1FB8AF8 VA: 0x1FB8AF8
129654: 	|-ArraySortHelper<UnitySynchronizationContext.WorkRequest>.Sort
129655: 	|
129656: 	|-RVA: 0x1FBA45C Offset: 0x1FBA45C VA: 0x1FBA45C
129657: 	|-ArraySortHelper<XmlSchemaObjectTable.XmlSchemaObjectEntry>.Sort
129658: 	|
129659: 	|-RVA: 0x1FBBB7C Offset: 0x1FBBB7C VA: 0x1FBBB7C
129660: 	|-ArraySortHelper<AutoExposureRenderer.Renderer.BufferData>.Sort
129661: 	|
129662: 	|-RVA: 0x1FBD4E0 Offset: 0x1FBD4E0 VA: 0x1FBD4E0
129663: 	|-ArraySortHelper<InstructionList.DebugView.InstructionView>.Sort
129664: 	|
129665: 	|-RVA: 0x1FBECBC Offset: 0x1FBECBC VA: 0x1FBECBC
129666: 	|-ArraySortHelper<TargetPositionCache.CacheCurve.Item>.Sort
129667: 	|
129668: 	|-RVA: 0x1FC066C Offset: 0x1FC066C VA: 0x1FC066C
---
129953: 	|-ArraySortHelper<DeepReflection.PathStep>.BinarySearch
129954: 	|
129955: 	|-RVA: 0x1DC9FD0 Offset: 0x1DC9FD0 VA: 0x1DC9FD0
129956: 	|-ArraySortHelper<DeferredTiler.PrePunctualLight>.BinarySearch
129957: 	|
129958: 	|-RVA: 0x1DCB7AC Offset: 0x1DCB7AC VA: 0x1DCB7AC
129959: 	|-ArraySortHelper<FormatterLocator.FormatterInfo>.BinarySearch
129960: 	|
129961: 	|-RVA: 0x1DCD110 Offset: 0x1DCD110 VA: 0x1DCD110
129962: 	|-ArraySortHelper<FormatterLocator.FormatterLocatorInfo>.BinarySearch
129963: 	|
129964: 	|-RVA: 0x1DCE830 Offset: 0x1DCE830 VA: 0x1DCE830
129965: 	|-ArraySortHelper<GOEEntityMoveToSync.MoveSyncPacket>.BinarySearch
129966: 	|
129967: 	|-RVA: 0x1DD01CC Offset: 0x1DD01CC VA: 0x1DD01CC
129968: 	|-ArraySortHelper<GameClientLog.LogInfo>.BinarySearch
129969: 	|
129970: 	|-RVA: 0x1DD1B30 Offset: 0x1DD1B30 VA: 0x1DD1B30
129971: 	|-ArraySortHelper<LodDisUpdater.LodCheckResult>.BinarySearch
129972: 	|
129973: 	|-RVA: 0x1DD320C Offset: 0x1DD320C VA: 0x1DD320C
129974: 	|-ArraySortHelper<LookAtController.LookLimitedData>.BinarySearch
129975: 	|
129976: 	|-RVA: 0x1DD4B70 Offset: 0x1DD4B70 VA: 0x1DD4B70
129977: 	|-ArraySortHelper<ParticleSystem.Particle>.BinarySearch
129978: 	|
129979: 	|-RVA: 0x1DD655C Offset: 0x1DD655C VA: 0x1DD655C
129980: 	|-ArraySortHelper<RenderGraphDebugData.PassDebugData>.BinarySearch
129981: 	|
129982: 	|-RVA: 0x1FB27D0 Offset: 0x1FB27D0 VA: 0x1FB27D0
129983: 	|-ArraySortHelper<RenderGraphDebugData.ResourceDebugData>.BinarySearch
129984: 	|
129985: 	|-RVA: 0x1FB4154 Offset: 0x1FB4154 VA: 0x1FB4154
129986: 	|-ArraySortHelper<ShadowUtility.Edge>.BinarySearch
129987: 	|
129988: 	|-RVA: 0x1FB5B04 Offset: 0x1FB5B04 VA: 0x1FB5B04
129989: 	|-ArraySortHelper<TexturePacker_JsonArray.Frame>.BinarySearch
129990: 	|
129991: 	|-RVA: 0x1FB74A0 Offset: 0x1FB74A0 VA: 0x1FB74A0
129992: 	|-ArraySortHelper<TimeNotificationBehaviour.NotificationEntry>.BinarySearch
129993: 	|
129994: 	|-RVA: 0x1FB8E04 Offset: 0x1FB8E04 VA: 0x1FB8E04
129995: 	|-ArraySortHelper<UnitySynchronizationContext.WorkRequest>.BinarySearch
129996: 	|
129997: 	|-RVA: 0x1FBA768 Offset: 0x1FBA768 VA: 0x1FBA768
129998: 	|-ArraySortHelper<XmlSchemaObjectTable.XmlSchemaObjectEntry>.BinarySearch
129999: 	|
130000: 	|-RVA: 0x1FBBE88 Offset: 0x1FBBE88 VA: 0x1FBBE88
130001: 	|-ArraySortHelper<AutoExposureRenderer.Renderer.BufferData>.BinarySearch
130002: 	|
130003: 	|-RVA: 0x1FBD7EC Offset: 0x1FBD7EC VA: 0x1FBD7EC
130004: 	|-ArraySortHelper<InstructionList.DebugView.InstructionView>.BinarySearch
130005: 	|
130006: 	|-RVA: 0x1FBEFC8 Offset: 0x1FBEFC8 VA: 0x1FBEFC8
130007: 	|-ArraySortHelper<TargetPositionCache.CacheCurve.Item>.BinarySearch
130008: 	|
130009: 	|-RVA: 0x1FC0978 Offset: 0x1FC0978 VA: 0x1FC0978
---
130294: 	|-ArraySortHelper<DeepReflection.PathStep>.Sort
130295: 	|
130296: 	|-RVA: 0x1DCA194 Offset: 0x1DCA194 VA: 0x1DCA194
130297: 	|-ArraySortHelper<DeferredTiler.PrePunctualLight>.Sort
130298: 	|
130299: 	|-RVA: 0x1DCB980 Offset: 0x1DCB980 VA: 0x1DCB980
130300: 	|-ArraySortHelper<FormatterLocator.FormatterInfo>.Sort
130301: 	|
130302: 	|-RVA: 0x1DCD2CC Offset: 0x1DCD2CC VA: 0x1DCD2CC
130303: 	|-ArraySortHelper<FormatterLocator.FormatterLocatorInfo>.Sort
130304: 	|
130305: 	|-RVA: 0x1DCEA04 Offset: 0x1DCEA04 VA: 0x1DCEA04
130306: 	|-ArraySortHelper<GOEEntityMoveToSync.MoveSyncPacket>.Sort
130307: 	|
130308: 	|-RVA: 0x1DD03A0 Offset: 0x1DD03A0 VA: 0x1DD03A0
130309: 	|-ArraySortHelper<GameClientLog.LogInfo>.Sort
130310: 	|
130311: 	|-RVA: 0x1DD1CDC Offset: 0x1DD1CDC VA: 0x1DD1CDC
130312: 	|-ArraySortHelper<LodDisUpdater.LodCheckResult>.Sort
130313: 	|
130314: 	|-RVA: 0x1DD33E0 Offset: 0x1DD33E0 VA: 0x1DD33E0
130315: 	|-ArraySortHelper<LookAtController.LookLimitedData>.Sort
130316: 	|
130317: 	|-RVA: 0x1DD4D4C Offset: 0x1DD4D4C VA: 0x1DD4D4C
130318: 	|-ArraySortHelper<ParticleSystem.Particle>.Sort
130319: 	|
130320: 	|-RVA: 0x1DD6720 Offset: 0x1DD6720 VA: 0x1DD6720
130321: 	|-ArraySortHelper<RenderGraphDebugData.PassDebugData>.Sort
130322: 	|
130323: 	|-RVA: 0x1FB29A4 Offset: 0x1FB29A4 VA: 0x1FB29A4
130324: 	|-ArraySortHelper<RenderGraphDebugData.ResourceDebugData>.Sort
130325: 	|
130326: 	|-RVA: 0x1FB4328 Offset: 0x1FB4328 VA: 0x1FB4328
130327: 	|-ArraySortHelper<ShadowUtility.Edge>.Sort
130328: 	|
130329: 	|-RVA: 0x1FB5CD8 Offset: 0x1FB5CD8 VA: 0x1FB5CD8
130330: 	|-ArraySortHelper<TexturePacker_JsonArray.Frame>.Sort
130331: 	|
130332: 	|-RVA: 0x1FB7674 Offset: 0x1FB7674 VA: 0x1FB7674
130333: 	|-ArraySortHelper<TimeNotificationBehaviour.NotificationEntry>.Sort
130334: 	|
130335: 	|-RVA: 0x1FB8FD8 Offset: 0x1FB8FD8 VA: 0x1FB8FD8
130336: 	|-ArraySortHelper<UnitySynchronizationContext.WorkRequest>.Sort
130337: 	|
130338: 	|-RVA: 0x1FBA924 Offset: 0x1FBA924 VA: 0x1FBA924
130339: 	|-ArraySortHelper<XmlSchemaObjectTable.XmlSchemaObjectEntry>.Sort
130340: 	|
130341: 	|-RVA: 0x1FBC05C Offset: 0x1FBC05C VA: 0x1FBC05C
130342: 	|-ArraySortHelper<AutoExposureRenderer.Renderer.BufferData>.Sort
130343: 	|
130344: 	|-RVA: 0x1FBD9B0 Offset: 0x1FBD9B0 VA: 0x1FBD9B0
130345: 	|-ArraySortHelper<InstructionList.DebugView.InstructionView>.Sort
130346: 	|
130347: 	|-RVA: 0x1FBF19C Offset: 0x1FBF19C VA: 0x1FBF19C
130348: 	|-ArraySortHelper<TargetPositionCache.CacheCurve.Item>.Sort
130349: 	|
130350: 	|-RVA: 0x1FC0B4C Offset: 0x1FC0B4C VA: 0x1FC0B4C
---
130635: 	|-ArraySortHelper<DeepReflection.PathStep>.InternalBinarySearch
130636: 	|
130637: 	|-RVA: 0x1DCA328 Offset: 0x1DCA328 VA: 0x1DCA328
130638: 	|-ArraySortHelper<DeferredTiler.PrePunctualLight>.InternalBinarySearch
130639: 	|
130640: 	|-RVA: 0x1DCBB14 Offset: 0x1DCBB14 VA: 0x1DCBB14
130641: 	|-ArraySortHelper<FormatterLocator.FormatterInfo>.InternalBinarySearch
130642: 	|
130643: 	|-RVA: 0x1DCD460 Offset: 0x1DCD460 VA: 0x1DCD460
130644: 	|-ArraySortHelper<FormatterLocator.FormatterLocatorInfo>.InternalBinarySearch
130645: 	|
130646: 	|-RVA: 0x1DCEB98 Offset: 0x1DCEB98 VA: 0x1DCEB98
130647: 	|-ArraySortHelper<GOEEntityMoveToSync.MoveSyncPacket>.InternalBinarySearch
130648: 	|
130649: 	|-RVA: 0x1DD0534 Offset: 0x1DD0534 VA: 0x1DD0534
130650: 	|-ArraySortHelper<GameClientLog.LogInfo>.InternalBinarySearch
130651: 	|
130652: 	|-RVA: 0x1DD1E70 Offset: 0x1DD1E70 VA: 0x1DD1E70
130653: 	|-ArraySortHelper<LodDisUpdater.LodCheckResult>.InternalBinarySearch
130654: 	|
130655: 	|-RVA: 0x1DD3574 Offset: 0x1DD3574 VA: 0x1DD3574
130656: 	|-ArraySortHelper<LookAtController.LookLimitedData>.InternalBinarySearch
130657: 	|
130658: 	|-RVA: 0x1DD4EE0 Offset: 0x1DD4EE0 VA: 0x1DD4EE0
130659: 	|-ArraySortHelper<ParticleSystem.Particle>.InternalBinarySearch
130660: 	|
130661: 	|-RVA: 0x1DD68B4 Offset: 0x1DD68B4 VA: 0x1DD68B4
130662: 	|-ArraySortHelper<RenderGraphDebugData.PassDebugData>.InternalBinarySearch
130663: 	|
130664: 	|-RVA: 0x1FB2B38 Offset: 0x1FB2B38 VA: 0x1FB2B38
130665: 	|-ArraySortHelper<RenderGraphDebugData.ResourceDebugData>.InternalBinarySearch
130666: 	|
130667: 	|-RVA: 0x1FB44BC Offset: 0x1FB44BC VA: 0x1FB44BC
130668: 	|-ArraySortHelper<ShadowUtility.Edge>.InternalBinarySearch
130669: 	|
130670: 	|-RVA: 0x1FB5E6C Offset: 0x1FB5E6C VA: 0x1FB5E6C
130671: 	|-ArraySortHelper<TexturePacker_JsonArray.Frame>.InternalBinarySearch
130672: 	|
130673: 	|-RVA: 0x1FB7808 Offset: 0x1FB7808 VA: 0x1FB7808
130674: 	|-ArraySortHelper<TimeNotificationBehaviour.NotificationEntry>.InternalBinarySearch
130675: 	|
130676: 	|-RVA: 0x1FB916C Offset: 0x1FB916C VA: 0x1FB916C
130677: 	|-ArraySortHelper<UnitySynchronizationContext.WorkRequest>.InternalBinarySearch
130678: 	|
130679: 	|-RVA: 0x1FBAAB8 Offset: 0x1FBAAB8 VA: 0x1FBAAB8
130680: 	|-ArraySortHelper<XmlSchemaObjectTable.XmlSchemaObjectEntry>.InternalBinarySearch
130681: 	|
130682: 	|-RVA: 0x1FBC1F0 Offset: 0x1FBC1F0 VA: 0x1FBC1F0
130683: 	|-ArraySortHelper<AutoExposureRenderer.Renderer.BufferData>.InternalBinarySearch
130684: 	|
130685: 	|-RVA: 0x1FBDB44 Offset: 0x1FBDB44 VA: 0x1FBDB44
130686: 	|-ArraySortHelper<InstructionList.DebugView.InstructionView>.InternalBinarySearch
130687: 	|
130688: 	|-RVA: 0x1FBF330 Offset: 0x1FBF330 VA: 0x1FBF330
130689: 	|-ArraySortHelper<TargetPositionCache.CacheCurve.Item>.InternalBinarySearch
130690: 	|
130691: 	|-RVA: 0x1FC0CE0 Offset: 0x1FC0CE0 VA: 0x1FC0CE0
---
130976: 	|-ArraySortHelper<DeepReflection.PathStep>.SwapIfGreater
130977: 	|
130978: 	|-RVA: 0x1DCA4B0 Offset: 0x1DCA4B0 VA: 0x1DCA4B0
130979: 	|-ArraySortHelper<DeferredTiler.PrePunctualLight>.SwapIfGreater
130980: 	|
130981: 	|-RVA: 0x1DCBCCC Offset: 0x1DCBCCC VA: 0x1DCBCCC
130982: 	|-ArraySortHelper<FormatterLocator.FormatterInfo>.SwapIfGreater
130983: 	|
130984: 	|-RVA: 0x1DCD5C8 Offset: 0x1DCD5C8 VA: 0x1DCD5C8
130985: 	|-ArraySortHelper<FormatterLocator.FormatterLocatorInfo>.SwapIfGreater
130986: 	|
130987: 	|-RVA: 0x1DCED50 Offset: 0x1DCED50 VA: 0x1DCED50
130988: 	|-ArraySortHelper<GOEEntityMoveToSync.MoveSyncPacket>.SwapIfGreater
130989: 	|
130990: 	|-RVA: 0x1DD06EC Offset: 0x1DD06EC VA: 0x1DD06EC
130991: 	|-ArraySortHelper<GameClientLog.LogInfo>.SwapIfGreater
130992: 	|
130993: 	|-RVA: 0x1DD1FBC Offset: 0x1DD1FBC VA: 0x1DD1FBC
130994: 	|-ArraySortHelper<LodDisUpdater.LodCheckResult>.SwapIfGreater
130995: 	|
130996: 	|-RVA: 0x1DD372C Offset: 0x1DD372C VA: 0x1DD372C
130997: 	|-ArraySortHelper<LookAtController.LookLimitedData>.SwapIfGreater
130998: 	|
130999: 	|-RVA: 0x1DD509C Offset: 0x1DD509C VA: 0x1DD509C
131000: 	|-ArraySortHelper<ParticleSystem.Particle>.SwapIfGreater
131001: 	|
131002: 	|-RVA: 0x1DD6A3C Offset: 0x1DD6A3C VA: 0x1DD6A3C
131003: 	|-ArraySortHelper<RenderGraphDebugData.PassDebugData>.SwapIfGreater
131004: 	|
131005: 	|-RVA: 0x1FB2CF0 Offset: 0x1FB2CF0 VA: 0x1FB2CF0
131006: 	|-ArraySortHelper<RenderGraphDebugData.ResourceDebugData>.SwapIfGreater
131007: 	|
131008: 	|-RVA: 0x1FB4678 Offset: 0x1FB4678 VA: 0x1FB4678
131009: 	|-ArraySortHelper<ShadowUtility.Edge>.SwapIfGreater
131010: 	|
131011: 	|-RVA: 0x1FB6024 Offset: 0x1FB6024 VA: 0x1FB6024
131012: 	|-ArraySortHelper<TexturePacker_JsonArray.Frame>.SwapIfGreater
131013: 	|
131014: 	|-RVA: 0x1FB79C0 Offset: 0x1FB79C0 VA: 0x1FB79C0
131015: 	|-ArraySortHelper<TimeNotificationBehaviour.NotificationEntry>.SwapIfGreater
131016: 	|
131017: 	|-RVA: 0x1FB9324 Offset: 0x1FB9324 VA: 0x1FB9324
131018: 	|-ArraySortHelper<UnitySynchronizationContext.WorkRequest>.SwapIfGreater
131019: 	|
131020: 	|-RVA: 0x1FBAC20 Offset: 0x1FBAC20 VA: 0x1FBAC20
131021: 	|-ArraySortHelper<XmlSchemaObjectTable.XmlSchemaObjectEntry>.SwapIfGreater
131022: 	|
131023: 	|-RVA: 0x1FBC3A8 Offset: 0x1FBC3A8 VA: 0x1FBC3A8
131024: 	|-ArraySortHelper<AutoExposureRenderer.Renderer.BufferData>.SwapIfGreater
131025: 	|
131026: 	|-RVA: 0x1FBDCCC Offset: 0x1FBDCCC VA: 0x1FBDCCC
131027: 	|-ArraySortHelper<InstructionList.DebugView.InstructionView>.SwapIfGreater
131028: 	|
131029: 	|-RVA: 0x1FBF4EC Offset: 0x1FBF4EC VA: 0x1FBF4EC
131030: 	|-ArraySortHelper<TargetPositionCache.CacheCurve.Item>.SwapIfGreater
131031: 	|
131032: 	|-RVA: 0x1FC0E98 Offset: 0x1FC0E98 VA: 0x1FC0E98
---

## Focused movement-related declarations

2030: 
2031: // Namespace: Mono.Security.Cryptography
2032: internal class ARC4Managed : RC4, ICryptoTransform, IDisposable // TypeDefIndex: 62
2033: {
2034: 	// Fields
2035: 	private byte[] key; // 0x48
2036: 	private byte[] state; // 0x50
2037: 	private byte x; // 0x58
2038: 	private byte y; // 0x59
2039: 	private bool m_disposed; // 0x5A
2040: 
2041: 	// Properties
2042: 	public override byte[] Key { get; set; }
2043: 	public bool CanTransformMultipleBlocks { get; }
2044: 	public int InputBlockSize { get; }
2045: 	public int OutputBlockSize { get; }
2046: 
2047: 	// Methods
2048: 
2049: 	// RVA: 0x16F8D94 Offset: 0x16F8D94 VA: 0x16F8D94
2050: 	public void .ctor() { }
2051: 
2052: 	// RVA: 0x16F8E24 Offset: 0x16F8E24 VA: 0x16F8E24 Slot: 1
2053: 	protected override void Finalize() { }
2054: 
2055: 	// RVA: 0x16F8E98 Offset: 0x16F8E98 VA: 0x16F8E98 Slot: 5
2056: 	protected override void Dispose(bool disposing) { }
2057: 
2058: 	// RVA: 0x16F9068 Offset: 0x16F9068 VA: 0x16F9068 Slot: 11
2059: 	public override byte[] get_Key() { }
2060: 
2061: 	// RVA: 0x16F9108 Offset: 0x16F9108 VA: 0x16F9108 Slot: 12
---
2568: 
2569: // Namespace: Mono.Security.Cryptography
2570: internal abstract class SymmetricTransform : ICryptoTransform, IDisposable // TypeDefIndex: 77
2571: {
2572: 	// Fields
2573: 	protected SymmetricAlgorithm algo; // 0x10
2574: 	protected bool encrypt; // 0x18
2575: 	protected int BlockSizeByte; // 0x1C
2576: 	protected byte[] temp; // 0x20
2577: 	protected byte[] temp2; // 0x28
2578: 	private byte[] workBuff; // 0x30
2579: 	private byte[] workout; // 0x38
2580: 	protected PaddingMode padmode; // 0x40
2581: 	protected int FeedBackByte; // 0x44
2582: 	private bool m_disposed; // 0x48
2583: 	protected bool lastBlock; // 0x49
2584: 	private RandomNumberGenerator _rng; // 0x50
2585: 
2586: 	// Properties
2587: 	public virtual bool CanTransformMultipleBlocks { get; }
2588: 	public virtual int InputBlockSize { get; }
2589: 	public virtual int OutputBlockSize { get; }
2590: 	private bool KeepLastBlock { get; }
2591: 
2592: 	// Methods
2593: 
2594: 	// RVA: 0x1F3F598 Offset: 0x1F3F598 VA: 0x1F3F598
2595: 	public void .ctor(SymmetricAlgorithm symmAlgo, bool encryption, byte[] rgbIV) { }
2596: 
2597: 	// RVA: 0x1F3F870 Offset: 0x1F3F870 VA: 0x1F3F870 Slot: 1
2598: 	protected override void Finalize() { }
2599: 
---
95067: 
95068: // Namespace: 
95069: internal sealed class CommonAcl.RemoveAcesCallback<T> : MulticastDelegate // TypeDefIndex: 979
95070: {
95071: 	// Methods
95072: 
95073: 	// RVA: -1 Offset: -1
95074: 	public void .ctor(object object, IntPtr method) { }
95075: 	/* GenericInstMethod :
95076: 	|
95077: 	|-RVA: 0x16B3658 Offset: 0x16B3658 VA: 0x16B3658
95078: 	|-CommonAcl.RemoveAcesCallback<GenericAce>..ctor
95079: 	|-CommonAcl.RemoveAcesCallback<object>..ctor
95080: 	*/
95081: 
95082: 	// RVA: -1 Offset: -1 Slot: 13
95083: 	public virtual bool Invoke(T ace) { }
95084: 	/* GenericInstMethod :
95085: 	|
95086: 	|-RVA: 0x16B3668 Offset: 0x16B3668 VA: 0x16B3668
95087: 	|-CommonAcl.RemoveAcesCallback<object>.Invoke
95088: 	*/
95089: 
95090: 	// RVA: -1 Offset: -1 Slot: 14
95091: 	public virtual IAsyncResult BeginInvoke(T ace, AsyncCallback callback, object object) { }
95092: 	/* GenericInstMethod :
95093: 	|
95094: 	|-RVA: 0x16B39E8 Offset: 0x16B39E8 VA: 0x16B39E8
95095: 	|-CommonAcl.RemoveAcesCallback<object>.BeginInvoke
95096: 	*/
95097: 
95098: 	// RVA: -1 Offset: -1 Slot: 15
---
97872: // Namespace: System.Security.Cryptography
97873: [ComVisibleAttribute] // RVA: 0x96C1B8 Offset: 0x96C1B8 VA: 0x96C1B8
97874: public abstract class HashAlgorithm : IDisposable, ICryptoTransform // TypeDefIndex: 1064
97875: {
97876: 	// Fields
97877: 	protected int HashSizeValue; // 0x10
97878: 	protected internal byte[] HashValue; // 0x18
97879: 	protected int State; // 0x20
97880: 	private bool m_bDisposed; // 0x24
97881: 
97882: 	// Properties
97883: 	public virtual int HashSize { get; }
97884: 	public virtual byte[] Hash { get; }
97885: 	public virtual int InputBlockSize { get; }
97886: 	public virtual int OutputBlockSize { get; }
97887: 	public virtual bool CanTransformMultipleBlocks { get; }
97888: 
97889: 	// Methods
97890: 
97891: 	// RVA: 0x15A9364 Offset: 0x15A9364 VA: 0x15A9364
97892: 	protected void .ctor() { }
97893: 
97894: 	// RVA: 0x15A936C Offset: 0x15A936C VA: 0x15A936C Slot: 10
97895: 	public virtual int get_HashSize() { }
97896: 
97897: 	// RVA: 0x15A9374 Offset: 0x15A9374 VA: 0x15A9374 Slot: 11
97898: 	public virtual byte[] get_Hash() { }
97899: 
97900: 	// RVA: 0x15A9488 Offset: 0x15A9488 VA: 0x15A9488
97901: 	public byte[] ComputeHash(Stream inputStream) { }
97902: 
97903: 	// RVA: 0x15A8270 Offset: 0x15A8270 VA: 0x15A8270
---
98396: // Namespace: System.Security.Cryptography
98397: [Serializable]
98398: internal enum RijndaelManagedTransformMode // TypeDefIndex: 1082
98399: {
98400: 	// Fields
98401: 	public int value__; // 0x0
98402: 	public const RijndaelManagedTransformMode Encrypt = 0;
98403: 	public const RijndaelManagedTransformMode Decrypt = 1;
98404: }
98405: 
98406: // Namespace: System.Security.Cryptography
98407: [ComVisibleAttribute] // RVA: 0x96C30C Offset: 0x96C30C VA: 0x96C30C
98408: public sealed class RijndaelManagedTransform : ICryptoTransform, IDisposable // TypeDefIndex: 1083
98409: {
98410: 	// Fields
98411: 	private CipherMode m_cipherMode; // 0x10
98412: 	private PaddingMode m_paddingValue; // 0x14
98413: 	private RijndaelManagedTransformMode m_transformMode; // 0x18
98414: 	private int m_blockSizeBits; // 0x1C
98415: 	private int m_blockSizeBytes; // 0x20
98416: 	private int m_inputBlockSize; // 0x24
98417: 	private int m_outputBlockSize; // 0x28
98418: 	private int[] m_encryptKeyExpansion; // 0x30
98419: 	private int[] m_decryptKeyExpansion; // 0x38
98420: 	private int m_Nr; // 0x40
98421: 	private int m_Nb; // 0x44
98422: 	private int m_Nk; // 0x48
98423: 	private int[] m_encryptindex; // 0x50
98424: 	private int[] m_decryptindex; // 0x58
98425: 	private int[] m_IV; // 0x60
98426: 	private int[] m_lastBlockBuffer; // 0x68
98427: 	private byte[] m_depadBuffer; // 0x70
---
98406: // Namespace: System.Security.Cryptography
98407: [ComVisibleAttribute] // RVA: 0x96C30C Offset: 0x96C30C VA: 0x96C30C
98408: public sealed class RijndaelManagedTransform : ICryptoTransform, IDisposable // TypeDefIndex: 1083
98409: {
98410: 	// Fields
98411: 	private CipherMode m_cipherMode; // 0x10
98412: 	private PaddingMode m_paddingValue; // 0x14
98413: 	private RijndaelManagedTransformMode m_transformMode; // 0x18
98414: 	private int m_blockSizeBits; // 0x1C
98415: 	private int m_blockSizeBytes; // 0x20
98416: 	private int m_inputBlockSize; // 0x24
98417: 	private int m_outputBlockSize; // 0x28
98418: 	private int[] m_encryptKeyExpansion; // 0x30
98419: 	private int[] m_decryptKeyExpansion; // 0x38
98420: 	private int m_Nr; // 0x40
98421: 	private int m_Nb; // 0x44
98422: 	private int m_Nk; // 0x48
98423: 	private int[] m_encryptindex; // 0x50
98424: 	private int[] m_decryptindex; // 0x58
98425: 	private int[] m_IV; // 0x60
98426: 	private int[] m_lastBlockBuffer; // 0x68
98427: 	private byte[] m_depadBuffer; // 0x70
98428: 	private byte[] m_shiftRegister; // 0x78
98429: 	private static readonly byte[] s_Sbox; // 0x0
98430: 	private static readonly int[] s_Rcon; // 0x8
98431: 	private static readonly int[] s_T; // 0x10
98432: 	private static readonly int[] s_TF; // 0x18
98433: 	private static readonly int[] s_iT; // 0x20
98434: 	private static readonly int[] s_iTF; // 0x28
98435: 
98436: 	// Properties
98437: 	public int InputBlockSize { get; }
---
99306: 
99307: // Namespace: System.Security.Cryptography
99308: internal class DESTransform : SymmetricTransform // TypeDefIndex: 1109
99309: {
99310: 	// Fields
99311: 	internal static readonly int KEY_BIT_SIZE; // 0x0
99312: 	internal static readonly int KEY_BYTE_SIZE; // 0x4
99313: 	internal static readonly int BLOCK_BIT_SIZE; // 0x8
99314: 	internal static readonly int BLOCK_BYTE_SIZE; // 0xC
99315: 	private byte[] keySchedule; // 0x58
99316: 	private byte[] byteBuff; // 0x60
99317: 	private uint[] dwordBuff; // 0x68
99318: 	private static readonly uint[] spBoxes; // 0x10
99319: 	private static readonly byte[] PC1; // 0x18
99320: 	private static readonly byte[] leftRotTotal; // 0x20
99321: 	private static readonly byte[] PC2; // 0x28
99322: 	internal static readonly uint[] ipTab; // 0x30
99323: 	internal static readonly uint[] fpTab; // 0x38
99324: 
99325: 	// Methods
99326: 
99327: 	// RVA: 0x1EF19BC Offset: 0x1EF19BC VA: 0x1EF19BC
99328: 	internal void .ctor(SymmetricAlgorithm symmAlgo, bool encryption, byte[] key, byte[] iv) { }
99329: 
99330: 	// RVA: 0x1EF23B8 Offset: 0x1EF23B8 VA: 0x1EF23B8
99331: 	private uint CipherFunct(uint r, int n) { }
99332: 
99333: 	// RVA: 0x1EF25FC Offset: 0x1EF25FC VA: 0x1EF25FC
99334: 	internal static void Permutation(byte[] input, byte[] output, uint[] permTab, bool preSwap) { }
99335: 
99336: 	// RVA: 0x1EF2954 Offset: 0x1EF2954 VA: 0x1EF2954
99337: 	private static void BSwap(byte[] byteBuff) { }
---
99450: 
99451: // Namespace: System.Security.Cryptography
99452: internal class RC2Transform : SymmetricTransform // TypeDefIndex: 1112
99453: {
99454: 	// Fields
99455: 	private ushort R0; // 0x58
99456: 	private ushort R1; // 0x5A
99457: 	private ushort R2; // 0x5C
99458: 	private ushort R3; // 0x5E
99459: 	private ushort[] K; // 0x60
99460: 	private int j; // 0x68
99461: 	private static readonly byte[] pitable; // 0x0
99462: 
99463: 	// Methods
99464: 
99465: 	// RVA: 0x2082D3C Offset: 0x2082D3C VA: 0x2082D3C
99466: 	public void .ctor(RC2 rc2Algo, bool encryption, byte[] key, byte[] iv) { }
99467: 
99468: 	// RVA: 0x20835D0 Offset: 0x20835D0 VA: 0x20835D0 Slot: 15
99469: 	protected override void ECB(byte[] input, byte[] output) { }
99470: 
99471: 	// RVA: 0x2083F0C Offset: 0x2083F0C VA: 0x2083F0C
99472: 	private static void .cctor() { }
99473: }
99474: 
99475: // Namespace: System.Security.Cryptography
99476: public sealed class RNGCryptoServiceProvider : RandomNumberGenerator // TypeDefIndex: 1113
99477: {
99478: 	// Fields
99479: 	private static object _lock; // 0x0
99480: 	private IntPtr _handle; // 0x10
99481: 
---
99602: 
99603: // Namespace: System.Security.Cryptography
99604: internal class TripleDESTransform : SymmetricTransform // TypeDefIndex: 1118
99605: {
99606: 	// Fields
99607: 	private DESTransform E1; // 0x58
99608: 	private DESTransform D2; // 0x60
99609: 	private DESTransform E3; // 0x68
99610: 	private DESTransform D1; // 0x70
99611: 	private DESTransform E2; // 0x78
99612: 	private DESTransform D3; // 0x80
99613: 
99614: 	// Methods
99615: 
99616: 	// RVA: 0x1BBB154 Offset: 0x1BBB154 VA: 0x1BBB154
99617: 	public void .ctor(TripleDES algo, bool encryption, byte[] key, byte[] iv) { }
99618: 
99619: 	// RVA: 0x1BBB7C4 Offset: 0x1BBB7C4 VA: 0x1BBB7C4 Slot: 15
99620: 	protected override void ECB(byte[] input, byte[] output) { }
99621: 
99622: 	// RVA: 0x1BBB704 Offset: 0x1BBB704 VA: 0x1BBB704
99623: 	internal static byte[] GetStrongKey() { }
99624: }
99625: 
99626: // Namespace: System.Security.Cryptography.X509Certificates
99627: [FlagsAttribute] // RVA: 0x96C4EC Offset: 0x96C4EC VA: 0x96C4EC
99628: public enum X509KeyStorageFlags // TypeDefIndex: 1119
99629: {
99630: 	// Fields
99631: 	public int value__; // 0x0
99632: 	public const X509KeyStorageFlags DefaultKeySet = 0;
99633: 	public const X509KeyStorageFlags UserKeySet = 1;
---
102185: // Namespace: System.Runtime.Serialization.Formatters.Binary
102186: [Serializable]
102187: internal enum InternalObjectPositionE // TypeDefIndex: 1205
102188: {
102189: 	// Fields
102190: 	public int value__; // 0x0
102191: 	public const InternalObjectPositionE Empty = 0;
102192: 	public const InternalObjectPositionE Top = 1;
102193: 	public const InternalObjectPositionE Child = 2;
102194: 	public const InternalObjectPositionE Headers = 3;
102195: }
102196: 
102197: // Namespace: System.Runtime.Serialization.Formatters.Binary
102198: [Serializable]
102199: internal enum InternalArrayTypeE // TypeDefIndex: 1206
102200: {
102201: 	// Fields
102202: 	public int value__; // 0x0
102203: 	public const InternalArrayTypeE Empty = 0;
102204: 	public const InternalArrayTypeE Single = 1;
102205: 	public const InternalArrayTypeE Jagged = 2;
102206: 	public const InternalArrayTypeE Rectangular = 3;
102207: 	public const InternalArrayTypeE Base64 = 4;
102208: }
102209: 
102210: // Namespace: System.Runtime.Serialization.Formatters.Binary
102211: [Serializable]
102212: internal enum InternalMemberTypeE // TypeDefIndex: 1207
102213: {
102214: 	// Fields
102215: 	public int value__; // 0x0
102216: 	public const InternalMemberTypeE Empty = 0;
---
109094: 
109095: // Namespace: 
109096: internal sealed class AsyncMethodBuilderCore.MoveNextRunner // TypeDefIndex: 1390
109097: {
109098: 	// Fields
109099: 	private readonly ExecutionContext m_context; // 0x10
109100: 	internal IAsyncStateMachine m_stateMachine; // 0x18
109101: 	private static ContextCallback s_invokeMoveNext; // 0x0
109102: 
109103: 	// Methods
109104: 
109105: 	// RVA: 0x1E40E88 Offset: 0x1E40E88 VA: 0x1E40E88
109106: 	internal void .ctor(ExecutionContext context, IAsyncStateMachine stateMachine) { }
109107: 
109108: 	// RVA: 0x1E40EC0 Offset: 0x1E40EC0 VA: 0x1E40EC0
109109: 	internal void Run() { }
109110: 
109111: 	// RVA: 0x1E410C4 Offset: 0x1E410C4 VA: 0x1E410C4
109112: 	private static void InvokeMoveNext(object stateMachine) { }
109113: }
109114: 
109115: // Namespace: 
109116: private class AsyncMethodBuilderCore.ContinuationWrapper // TypeDefIndex: 1391
109117: {
109118: 	// Fields
109119: 	internal readonly Action m_continuation; // 0x10
109120: 	private readonly Action m_invokeAction; // 0x18
109121: 	internal readonly Task m_innerTask; // 0x20
109122: 
109123: 	// Methods
109124: 
109125: 	// RVA: 0x1E40E18 Offset: 0x1E40E18 VA: 0x1E40E18
---
202110: 
202111: // Namespace: MS.Internal.Xml.XPath
202112: internal class ForwardPositionQuery : CacheOutputQuery // TypeDefIndex: 1810
202113: {
202114: 	// Methods
202115: 
202116: 	// RVA: 0x149AAD4 Offset: 0x149AAD4 VA: 0x149AAD4
202117: 	public void .ctor(Query input) { }
202118: 
202119: 	// RVA: 0x149AADC Offset: 0x149AADC VA: 0x149AADC
202120: 	protected void .ctor(ForwardPositionQuery other) { }
202121: 
202122: 	// RVA: 0x149AAE4 Offset: 0x149AAE4 VA: 0x149AAE4 Slot: 14
202123: 	public override object Evaluate(XPathNodeIterator context) { }
202124: 
202125: 	// RVA: 0x149AB98 Offset: 0x149AB98 VA: 0x149AB98 Slot: 6
202126: 	public override XPathNodeIterator Clone() { }
202127: }
202128: 
202129: // Namespace: 
202130: public enum Function.FunctionType // TypeDefIndex: 1811
202131: {
202132: 	// Fields
202133: 	public int value__; // 0x0
202134: 	public const Function.FunctionType FuncLast = 0;
202135: 	public const Function.FunctionType FuncPosition = 1;
202136: 	public const Function.FunctionType FuncCount = 2;
202137: 	public const Function.FunctionType FuncID = 3;
202138: 	public const Function.FunctionType FuncLocalName = 4;
202139: 	public const Function.FunctionType FuncNameSpaceUri = 5;
202140: 	public const Function.FunctionType FuncName = 6;
202141: 	public const Function.FunctionType FuncString = 7;
---
203068: 
203069: // Namespace: MS.Internal.Xml.XPath
203070: internal sealed class ReversePositionQuery : ForwardPositionQuery // TypeDefIndex: 1839
203071: {
203072: 	// Properties
203073: 	public override int CurrentPosition { get; }
203074: 	public override QueryProps Properties { get; }
203075: 
203076: 	// Methods
203077: 
203078: 	// RVA: 0xDAA798 Offset: 0xDAA798 VA: 0xDAA798
203079: 	public void .ctor(Query input) { }
203080: 
203081: 	// RVA: 0xDADAEC Offset: 0xDADAEC VA: 0xDADAEC
203082: 	private void .ctor(ReversePositionQuery other) { }
203083: 
203084: 	// RVA: 0xDADAF4 Offset: 0xDADAF4 VA: 0xDADAF4 Slot: 6
203085: 	public override XPathNodeIterator Clone() { }
203086: 
203087: 	// RVA: 0xDADB54 Offset: 0xDADB54 VA: 0xDADB54 Slot: 9
203088: 	public override int get_CurrentPosition() { }
203089: 
203090: 	// RVA: 0xDADBAC Offset: 0xDADBAC VA: 0xDADBAC Slot: 17
203091: 	public override QueryProps get_Properties() { }
203092: }
203093: 
203094: // Namespace: MS.Internal.Xml.XPath
203095: internal class Root : AstNode // TypeDefIndex: 1840
203096: {
203097: 	// Properties
203098: 	public override AstNode.AstType Type { get; }
203099: 	public override XPathResultType ReturnType { get; }
---
206248: 
206249: // Namespace: System.Xml
206250: internal sealed class OnRemoveWriter : MulticastDelegate // TypeDefIndex: 1913
206251: {
206252: 	// Methods
206253: 
206254: 	// RVA: 0x14AA424 Offset: 0x14AA424 VA: 0x14AA424
206255: 	public void .ctor(object object, IntPtr method) { }
206256: 
206257: 	// RVA: 0x14AA434 Offset: 0x14AA434 VA: 0x14AA434 Slot: 13
206258: 	public virtual void Invoke(XmlRawWriter writer) { }
206259: 
206260: 	// RVA: 0x14AA7A8 Offset: 0x14AA7A8 VA: 0x14AA7A8 Slot: 14
206261: 	public virtual IAsyncResult BeginInvoke(XmlRawWriter writer, AsyncCallback callback, object object) { }
206262: 
206263: 	// RVA: 0x14AA7CC Offset: 0x14AA7CC VA: 0x14AA7CC Slot: 15
206264: 	public virtual void EndInvoke(IAsyncResult result) { }
206265: }
206266: 
206267: // Namespace: System.Xml
206268: internal interface IValidationEventHandling // TypeDefIndex: 1914
206269: {
206270: 	// Properties
206271: 	public abstract object EventHandler { get; }
206272: 
206273: 	// Methods
206274: 
206275: 	// RVA: -1 Offset: -1 Slot: 0
206276: 	public abstract object get_EventHandler();
206277: 
206278: 	// RVA: -1 Offset: -1 Slot: 1
206279: 	public abstract void SendEvent(Exception exception, XmlSeverityType severity);
---
216045: 
216046: // Namespace: System.Xml
216047: internal class PositionInfo : IXmlLineInfo // TypeDefIndex: 2058
216048: {
216049: 	// Properties
216050: 	public virtual int LineNumber { get; }
216051: 	public virtual int LinePosition { get; }
216052: 
216053: 	// Methods
216054: 
216055: 	// RVA: 0xD9E89C Offset: 0xD9E89C VA: 0xD9E89C Slot: 7
216056: 	public virtual bool HasLineInfo() { }
216057: 
216058: 	// RVA: 0xD9E8A4 Offset: 0xD9E8A4 VA: 0xD9E8A4 Slot: 8
216059: 	public virtual int get_LineNumber() { }
216060: 
216061: 	// RVA: 0xD9E8AC Offset: 0xD9E8AC VA: 0xD9E8AC Slot: 9
216062: 	public virtual int get_LinePosition() { }
216063: 
216064: 	// RVA: 0xD9E8B4 Offset: 0xD9E8B4 VA: 0xD9E8B4
216065: 	public static PositionInfo GetPositionInfo(object o) { }
216066: 
216067: 	// RVA: 0xD9E994 Offset: 0xD9E994 VA: 0xD9E994
216068: 	public void .ctor() { }
216069: }
216070: 
216071: // Namespace: System.Xml
216072: internal class ReaderPositionInfo : PositionInfo // TypeDefIndex: 2059
216073: {
216074: 	// Fields
216075: 	private IXmlLineInfo lineInfo; // 0x10
216076: 
---
216070: 
216071: // Namespace: System.Xml
216072: internal class ReaderPositionInfo : PositionInfo // TypeDefIndex: 2059
216073: {
216074: 	// Fields
216075: 	private IXmlLineInfo lineInfo; // 0x10
216076: 
216077: 	// Properties
216078: 	public override int LineNumber { get; }
216079: 	public override int LinePosition { get; }
216080: 
216081: 	// Methods
216082: 
216083: 	// RVA: 0xD9E968 Offset: 0xD9E968 VA: 0xD9E968
216084: 	public void .ctor(IXmlLineInfo lineInfo) { }
216085: 
216086: 	// RVA: 0xDACFC8 Offset: 0xDACFC8 VA: 0xDACFC8 Slot: 7
216087: 	public override bool HasLineInfo() { }
216088: 
216089: 	// RVA: 0xDAD074 Offset: 0xDAD074 VA: 0xDAD074 Slot: 8
216090: 	public override int get_LineNumber() { }
216091: 
216092: 	// RVA: 0xDAD124 Offset: 0xDAD124 VA: 0xDAD124 Slot: 9
216093: 	public override int get_LinePosition() { }
216094: }
216095: 
216096: // Namespace: System.Xml
216097: public interface IXmlNamespaceResolver // TypeDefIndex: 2060
216098: {
216099: 	// Methods
216100: 
216101: 	// RVA: -1 Offset: -1 Slot: 0
---
222640: 
222641: // Namespace: System.Xml.Schema
222642: internal struct Position // TypeDefIndex: 2231
222643: {
222644: 	// Fields
222645: 	public int symbol; // 0x0
222646: 	public object particle; // 0x8
222647: 
222648: 	// Methods
222649: 
222650: 	// RVA: 0xD9E890 Offset: 0xD9E890 VA: 0xD9E890
222651: 	public void .ctor(int symbol, object particle) { }
222652: }
222653: 
222654: // Namespace: System.Xml.Schema
222655: [DefaultMemberAttribute] // RVA: 0x9CC954 Offset: 0x9CC954 VA: 0x9CC954
222656: internal class Positions // TypeDefIndex: 2232
222657: {
222658: 	// Fields
222659: 	private ArrayList positions; // 0x10
222660: 
222661: 	// Properties
222662: 	public Position Item { get; }
222663: 	public int Count { get; }
222664: 
222665: 	// Methods
222666: 
222667: 	// RVA: 0xD9CA6C Offset: 0xD9CA6C VA: 0xD9CA6C
222668: 	public int Add(int symbol, object particle) { }
222669: 
222670: 	// RVA: 0xD9E54C Offset: 0xD9E54C VA: 0xD9E54C
222671: 	public Position get_Item(int pos) { }
---
222654: // Namespace: System.Xml.Schema
222655: [DefaultMemberAttribute] // RVA: 0x9CC954 Offset: 0x9CC954 VA: 0x9CC954
222656: internal class Positions // TypeDefIndex: 2232
222657: {
222658: 	// Fields
222659: 	private ArrayList positions; // 0x10
222660: 
222661: 	// Properties
222662: 	public Position Item { get; }
222663: 	public int Count { get; }
222664: 
222665: 	// Methods
222666: 
222667: 	// RVA: 0xD9CA6C Offset: 0xD9CA6C VA: 0xD9CA6C
222668: 	public int Add(int symbol, object particle) { }
222669: 
222670: 	// RVA: 0xD9E54C Offset: 0xD9E54C VA: 0xD9E54C
222671: 	public Position get_Item(int pos) { }
222672: 
222673: 	// RVA: 0xD9D7B0 Offset: 0xD9D7B0 VA: 0xD9D7B0
222674: 	public int get_Count() { }
222675: 
222676: 	// RVA: 0xD9C7C0 Offset: 0xD9C7C0 VA: 0xD9C7C0
222677: 	public void .ctor() { }
222678: }
222679: 
222680: // Namespace: System.Xml.Schema
222681: internal abstract class SyntaxTreeNode // TypeDefIndex: 2233
222682: {
222683: 	// Properties
222684: 	public abstract bool IsNullable { get; }
222685: 	public virtual bool IsRangeNode { get; }
---
223172: 
223173: // Namespace: System.Xml.Schema
223174: internal struct RangePositionInfo // TypeDefIndex: 2248
223175: {
223176: 	// Fields
223177: 	public BitSet curpos; // 0x0
223178: 	public Decimal[] rangeCounters; // 0x8
223179: }
223180: 
223181: // Namespace: System.Xml.Schema
223182: internal sealed class RangeContentValidator : ContentValidator // TypeDefIndex: 2249
223183: {
223184: 	// Fields
223185: 	private BitSet firstpos; // 0x18
223186: 	private BitSet[] followpos; // 0x20
223187: 	private BitSet positionsWithRangeTerminals; // 0x28
223188: 	private SymbolsDictionary symbols; // 0x30
223189: 	private Positions positions; // 0x38
223190: 	private int minMaxNodesCount; // 0x40
223191: 	private int endMarkerPos; // 0x44
223192: 
223193: 	// Methods
223194: 
223195: 	// RVA: 0xD9DE1C Offset: 0xD9DE1C VA: 0xD9DE1C
223196: 	internal void .ctor(BitSet firstpos, BitSet[] followpos, SymbolsDictionary symbols, Positions positions, int endMarkerPos, XmlSchemaContentType contentType, bool isEmptiable, BitSet positionsWithRangeTerminals, int minmaxNodesCount) { }
223197: 
223198: 	// RVA: 0xDABED8 Offset: 0xDABED8 VA: 0xDABED8 Slot: 5
223199: 	public override void InitValidation(ValidationState context) { }
223200: 
223201: 	// RVA: 0xDAC030 Offset: 0xDAC030 VA: 0xDAC030 Slot: 6
223202: 	public override object ValidateElement(XmlQualifiedName name, ValidationState context, out int errorCode) { }
223203: 
---
267584: 
267585: // Namespace: System.Security.Cryptography
267586: internal class AesTransform : SymmetricTransform // TypeDefIndex: 3318
267587: {
267588: 	// Fields
267589: 	private uint[] expandedKey; // 0x58
267590: 	private int Nk; // 0x60
267591: 	private int Nr; // 0x64
267592: 	private static readonly uint[] Rcon; // 0x0
267593: 	private static readonly byte[] SBox; // 0x8
267594: 	private static readonly byte[] iSBox; // 0x10
267595: 	private static readonly uint[] T0; // 0x18
267596: 	private static readonly uint[] T1; // 0x20
267597: 	private static readonly uint[] T2; // 0x28
267598: 	private static readonly uint[] T3; // 0x30
267599: 	private static readonly uint[] iT0; // 0x38
267600: 	private static readonly uint[] iT1; // 0x40
267601: 	private static readonly uint[] iT2; // 0x48
267602: 	private static readonly uint[] iT3; // 0x50
267603: 
267604: 	// Methods
267605: 
267606: 	// RVA: 0x1B60FB0 Offset: 0x1B60FB0 VA: 0x1B60FB0
267607: 	public void .ctor(Aes algo, bool encryption, byte[] key, byte[] iv) { }
267608: 
267609: 	// RVA: 0x1B62180 Offset: 0x1B62180 VA: 0x1B62180 Slot: 15
267610: 	protected override void ECB(byte[] input, byte[] output) { }
267611: 
267612: 	// RVA: 0x1B620A8 Offset: 0x1B620A8 VA: 0x1B620A8
267613: 	private uint SubByte(uint a) { }
267614: 
267615: 	// RVA: 0x1B62194 Offset: 0x1B62194 VA: 0x1B62194
---
320309: // Namespace: UnityEngine
320310: [FlagsAttribute] // RVA: 0x9215D4 Offset: 0x9215D4 VA: 0x9215D4
320311: public enum DrivenTransformProperties // TypeDefIndex: 4347
320312: {
320313: 	// Fields
320314: 	public int value__; // 0x0
320315: 	public const DrivenTransformProperties None = 0;
320316: 	public const DrivenTransformProperties All = -1;
320317: 	public const DrivenTransformProperties AnchoredPositionX = 2;
320318: 	public const DrivenTransformProperties AnchoredPositionY = 4;
320319: 	public const DrivenTransformProperties AnchoredPositionZ = 8;
320320: 	public const DrivenTransformProperties Rotation = 16;
320321: 	public const DrivenTransformProperties ScaleX = 32;
320322: 	public const DrivenTransformProperties ScaleY = 64;
320323: 	public const DrivenTransformProperties ScaleZ = 128;
320324: 	public const DrivenTransformProperties AnchorMinX = 256;
320325: 	public const DrivenTransformProperties AnchorMinY = 512;
320326: 	public const DrivenTransformProperties AnchorMaxX = 1024;
320327: 	public const DrivenTransformProperties AnchorMaxY = 2048;
320328: 	public const DrivenTransformProperties SizeDeltaX = 4096;
320329: 	public const DrivenTransformProperties SizeDeltaY = 8192;
320330: 	public const DrivenTransformProperties PivotX = 16384;
320331: 	public const DrivenTransformProperties PivotY = 32768;
320332: 	public const DrivenTransformProperties AnchoredPosition = 6;
320333: 	public const DrivenTransformProperties AnchoredPosition3D = 14;
320334: 	public const DrivenTransformProperties Scale = 224;
320335: 	public const DrivenTransformProperties AnchorMin = 768;
320336: 	public const DrivenTransformProperties AnchorMax = 3072;
320337: 	public const DrivenTransformProperties Anchors = 3840;
320338: 	public const DrivenTransformProperties SizeDelta = 12288;
320339: 	public const DrivenTransformProperties Pivot = 49152;
320340: }
---
320341: 
320342: // Namespace: UnityEngine
320343: public struct DrivenRectTransformTracker // TypeDefIndex: 4348
320344: {
320345: 	// Methods
320346: 
320347: 	// RVA: 0x15DDE8C Offset: 0x15DDE8C VA: 0x15DDE8C
320348: 	public void Add(Object driver, RectTransform rectTransform, DrivenTransformProperties drivenProperties) { }
320349: 
320350: 	// RVA: 0x15DDE90 Offset: 0x15DDE90 VA: 0x15DDE90
320351: 	public void Clear() { }
320352: }
320353: 
320354: // Namespace: 
320355: public enum RectTransform.Edge // TypeDefIndex: 4349
320356: {
320357: 	// Fields
320358: 	public int value__; // 0x0
320359: 	public const RectTransform.Edge Left = 0;
320360: 	public const RectTransform.Edge Right = 1;
320361: 	public const RectTransform.Edge Top = 2;
320362: 	public const RectTransform.Edge Bottom = 3;
320363: }
320364: 
320365: // Namespace: 
320366: public enum RectTransform.Axis // TypeDefIndex: 4350
320367: {
320368: 	// Fields
320369: 	public int value__; // 0x0
320370: 	public const RectTransform.Axis Horizontal = 0;
320371: 	public const RectTransform.Axis Vertical = 1;
320372: }
---
320353: 
320354: // Namespace: 
320355: public enum RectTransform.Edge // TypeDefIndex: 4349
320356: {
320357: 	// Fields
320358: 	public int value__; // 0x0
320359: 	public const RectTransform.Edge Left = 0;
320360: 	public const RectTransform.Edge Right = 1;
320361: 	public const RectTransform.Edge Top = 2;
320362: 	public const RectTransform.Edge Bottom = 3;
320363: }
320364: 
320365: // Namespace: 
320366: public enum RectTransform.Axis // TypeDefIndex: 4350
320367: {
320368: 	// Fields
320369: 	public int value__; // 0x0
320370: 	public const RectTransform.Axis Horizontal = 0;
320371: 	public const RectTransform.Axis Vertical = 1;
320372: }
320373: 
320374: // Namespace: 
320375: public sealed class RectTransform.ReapplyDrivenProperties : MulticastDelegate // TypeDefIndex: 4351
320376: {
320377: 	// Methods
320378: 
320379: 	// RVA: 0x243B970 Offset: 0x243B970 VA: 0x243B970
320380: 	public void .ctor(object object, IntPtr method) { }
320381: 
320382: 	// RVA: 0x243B980 Offset: 0x243B980 VA: 0x243B980 Slot: 13
320383: 	public virtual void Invoke(RectTransform driven) { }
320384: 
---
320364: 
320365: // Namespace: 
320366: public enum RectTransform.Axis // TypeDefIndex: 4350
320367: {
320368: 	// Fields
320369: 	public int value__; // 0x0
320370: 	public const RectTransform.Axis Horizontal = 0;
320371: 	public const RectTransform.Axis Vertical = 1;
320372: }
320373: 
320374: // Namespace: 
320375: public sealed class RectTransform.ReapplyDrivenProperties : MulticastDelegate // TypeDefIndex: 4351
320376: {
320377: 	// Methods
320378: 
320379: 	// RVA: 0x243B970 Offset: 0x243B970 VA: 0x243B970
320380: 	public void .ctor(object object, IntPtr method) { }
320381: 
320382: 	// RVA: 0x243B980 Offset: 0x243B980 VA: 0x243B980 Slot: 13
320383: 	public virtual void Invoke(RectTransform driven) { }
320384: 
320385: 	// RVA: 0x243BCF4 Offset: 0x243BCF4 VA: 0x243BCF4 Slot: 14
320386: 	public virtual IAsyncResult BeginInvoke(RectTransform driven, AsyncCallback callback, object object) { }
320387: 
320388: 	// RVA: 0x243BD18 Offset: 0x243BD18 VA: 0x243BD18 Slot: 15
320389: 	public virtual void EndInvoke(IAsyncResult result) { }
320390: }
320391: 
320392: // Namespace: UnityEngine
320393: [NativeClassAttribute] // RVA: 0x9215E4 Offset: 0x9215E4 VA: 0x9215E4
320394: [NativeHeaderAttribute] // RVA: 0x9215E4 Offset: 0x9215E4 VA: 0x9215E4
320395: public sealed class RectTransform : Transform // TypeDefIndex: 4352
---
320373: 
320374: // Namespace: 
320375: public sealed class RectTransform.ReapplyDrivenProperties : MulticastDelegate // TypeDefIndex: 4351
320376: {
320377: 	// Methods
320378: 
320379: 	// RVA: 0x243B970 Offset: 0x243B970 VA: 0x243B970
320380: 	public void .ctor(object object, IntPtr method) { }
320381: 
320382: 	// RVA: 0x243B980 Offset: 0x243B980 VA: 0x243B980 Slot: 13
320383: 	public virtual void Invoke(RectTransform driven) { }
320384: 
320385: 	// RVA: 0x243BCF4 Offset: 0x243BCF4 VA: 0x243BCF4 Slot: 14
320386: 	public virtual IAsyncResult BeginInvoke(RectTransform driven, AsyncCallback callback, object object) { }
320387: 
320388: 	// RVA: 0x243BD18 Offset: 0x243BD18 VA: 0x243BD18 Slot: 15
320389: 	public virtual void EndInvoke(IAsyncResult result) { }
320390: }
320391: 
320392: // Namespace: UnityEngine
320393: [NativeClassAttribute] // RVA: 0x9215E4 Offset: 0x9215E4 VA: 0x9215E4
320394: [NativeHeaderAttribute] // RVA: 0x9215E4 Offset: 0x9215E4 VA: 0x9215E4
320395: public sealed class RectTransform : Transform // TypeDefIndex: 4352
320396: {
320397: 	// Fields
320398: 	[DebuggerBrowsableAttribute] // RVA: 0x925DB4 Offset: 0x925DB4 VA: 0x925DB4
320399: 	[CompilerGeneratedAttribute] // RVA: 0x925DB4 Offset: 0x925DB4 VA: 0x925DB4
320400: 	private static RectTransform.ReapplyDrivenProperties reapplyDrivenProperties; // 0x0
320401: 
320402: 	// Properties
320403: 	public Rect rect { get; }
320404: 	public Vector2 anchorMin { get; set; }
---
320393: [NativeClassAttribute] // RVA: 0x9215E4 Offset: 0x9215E4 VA: 0x9215E4
320394: [NativeHeaderAttribute] // RVA: 0x9215E4 Offset: 0x9215E4 VA: 0x9215E4
320395: public sealed class RectTransform : Transform // TypeDefIndex: 4352
320396: {
320397: 	// Fields
320398: 	[DebuggerBrowsableAttribute] // RVA: 0x925DB4 Offset: 0x925DB4 VA: 0x925DB4
320399: 	[CompilerGeneratedAttribute] // RVA: 0x925DB4 Offset: 0x925DB4 VA: 0x925DB4
320400: 	private static RectTransform.ReapplyDrivenProperties reapplyDrivenProperties; // 0x0
320401: 
320402: 	// Properties
320403: 	public Rect rect { get; }
320404: 	public Vector2 anchorMin { get; set; }
320405: 	public Vector2 anchorMax { get; set; }
320406: 	public Vector2 anchoredPosition { get; set; }
320407: 	public Vector2 sizeDelta { get; set; }
320408: 	public Vector2 pivot { get; set; }
320409: 	public Vector3 anchoredPosition3D { get; set; }
320410: 	public Vector2 offsetMin { get; set; }
320411: 	public Vector2 offsetMax { get; set; }
320412: 	internal Object drivenByObject { get; set; }
320413: 	internal DrivenTransformProperties drivenProperties { get; set; }
320414: 
320415: 	// Methods
320416: 
320417: 	[CompilerGeneratedAttribute] // RVA: 0x935418 Offset: 0x935418 VA: 0x935418
320418: 	// RVA: 0x118CFFC Offset: 0x118CFFC VA: 0x118CFFC
320419: 	public static void add_reapplyDrivenProperties(RectTransform.ReapplyDrivenProperties value) { }
320420: 
320421: 	[CompilerGeneratedAttribute] // RVA: 0x935428 Offset: 0x935428 VA: 0x935428
320422: 	// RVA: 0x118D0B8 Offset: 0x118D0B8 VA: 0x118D0B8
320423: 	public static void remove_reapplyDrivenProperties(RectTransform.ReapplyDrivenProperties value) { }
320424: 
---
320563: 
320564: // Namespace: 
320565: private class Transform.Enumerator : IEnumerator // TypeDefIndex: 4354
320566: {
320567: 	// Fields
320568: 	private Transform outer; // 0x10
320569: 	private int currentIndex; // 0x18
320570: 
320571: 	// Properties
320572: 	public object Current { get; }
320573: 
320574: 	// Methods
320575: 
320576: 	// RVA: 0x243C0A8 Offset: 0x243C0A8 VA: 0x243C0A8
320577: 	internal void .ctor(Transform outer) { }
320578: 
320579: 	// RVA: 0x243C0DC Offset: 0x243C0DC VA: 0x243C0DC Slot: 5
320580: 	public object get_Current() { }
320581: 
320582: 	// RVA: 0x243C100 Offset: 0x243C100 VA: 0x243C100 Slot: 4
320583: 	public bool MoveNext() { }
320584: 
320585: 	// RVA: 0x243C144 Offset: 0x243C144 VA: 0x243C144 Slot: 6
320586: 	public void Reset() { }
320587: }
320588: 
320589: // Namespace: UnityEngine
320590: [NativeHeaderAttribute] // RVA: 0x921644 Offset: 0x921644 VA: 0x921644
320591: [RequiredByNativeCodeAttribute] // RVA: 0x921644 Offset: 0x921644 VA: 0x921644
320592: [NativeHeaderAttribute] // RVA: 0x921644 Offset: 0x921644 VA: 0x921644
320593: [NativeHeaderAttribute] // RVA: 0x921644 Offset: 0x921644 VA: 0x921644
320594: public class Transform : Component, IEnumerable // TypeDefIndex: 4355
---
320592: [NativeHeaderAttribute] // RVA: 0x921644 Offset: 0x921644 VA: 0x921644
320593: [NativeHeaderAttribute] // RVA: 0x921644 Offset: 0x921644 VA: 0x921644
320594: public class Transform : Component, IEnumerable // TypeDefIndex: 4355
320595: {
320596: 	// Properties
320597: 	public Vector3 position { get; set; }
320598: 	public Vector3 localPosition { get; set; }
320599: 	public Vector3 eulerAngles { get; set; }
320600: 	public Vector3 localEulerAngles { get; set; }
320601: 	public Vector3 right { get; set; }
320602: 	public Vector3 up { get; set; }
320603: 	public Vector3 forward { get; set; }
320604: 	public Quaternion rotation { get; set; }
320605: 	public Quaternion localRotation { get; set; }
320606: 	[NativeConditionalAttribute] // RVA: 0x93F864 Offset: 0x93F864 VA: 0x93F864
320607: 	internal RotationOrder rotationOrder { get; set; }
320608: 	public Vector3 localScale { get; set; }
320609: 	public Transform parent { get; set; }
320610: 	internal Transform parentInternal { get; set; }
320611: 	public Matrix4x4 worldToLocalMatrix { get; }
320612: 	public Matrix4x4 localToWorldMatrix { get; }
320613: 	public Transform root { get; }
320614: 	public int childCount { get; }
320615: 	public Vector3 lossyScale { get; }
320616: 	[NativePropertyAttribute] // RVA: 0x93F89C Offset: 0x93F89C VA: 0x93F89C
320617: 	public bool hasChanged { get; set; }
320618: 	public int hierarchyCapacity { get; set; }
320619: 	public int hierarchyCount { get; }
320620: 
320621: 	// Methods
320622: 
320623: 	// RVA: 0x158A368 Offset: 0x158A368 VA: 0x158A368
---
323772: 
323773: // Namespace: UnityEngine.Scripting.APIUpdating
323774: internal struct MovedFromAttributeData // TypeDefIndex: 4407
323775: {
323776: 	// Fields
323777: 	public string className; // 0x0
323778: 	public string nameSpace; // 0x8
323779: 	public string assembly; // 0x10
323780: 	public bool classHasChanged; // 0x18
323781: 	public bool nameSpaceHasChanged; // 0x19
323782: 	public bool assemblyHasChanged; // 0x1A
323783: 	public bool autoUdpateAPI; // 0x1B
323784: 
323785: 	// Methods
323786: 
323787: 	// RVA: 0x117D808 Offset: 0x117D808 VA: 0x117D808
323788: 	public void Set(bool autoUpdateAPI, string sourceNamespace, string sourceAssembly, string sourceClassName) { }
323789: }
323790: 
323791: // Namespace: UnityEngine.Scripting.APIUpdating
323792: [AttributeUsageAttribute] // RVA: 0x921E34 Offset: 0x921E34 VA: 0x921E34
323793: public class MovedFromAttribute : Attribute // TypeDefIndex: 4408
323794: {
323795: 	// Fields
323796: 	internal MovedFromAttributeData data; // 0x10
323797: 
323798: 	// Methods
323799: 
323800: 	// RVA: 0x117D790 Offset: 0x117D790 VA: 0x117D790
323801: 	public void .ctor(bool autoUpdateAPI, string sourceNamespace, string sourceAssembly, string sourceClassName) { }
323802: 
323803: 	// RVA: 0x117D840 Offset: 0x117D840 VA: 0x117D840
---
323791: // Namespace: UnityEngine.Scripting.APIUpdating
323792: [AttributeUsageAttribute] // RVA: 0x921E34 Offset: 0x921E34 VA: 0x921E34
323793: public class MovedFromAttribute : Attribute // TypeDefIndex: 4408
323794: {
323795: 	// Fields
323796: 	internal MovedFromAttributeData data; // 0x10
323797: 
323798: 	// Methods
323799: 
323800: 	// RVA: 0x117D790 Offset: 0x117D790 VA: 0x117D790
323801: 	public void .ctor(bool autoUpdateAPI, string sourceNamespace, string sourceAssembly, string sourceClassName) { }
323802: 
323803: 	// RVA: 0x117D840 Offset: 0x117D840 VA: 0x117D840
323804: 	public void .ctor(string sourceNamespace) { }
323805: }
323806: 
323807: // Namespace: 
323808: internal enum Scene.LoadingState // TypeDefIndex: 4409
323809: {
323810: 	// Fields
323811: 	public int value__; // 0x0
323812: 	public const Scene.LoadingState NotLoaded = 0;
323813: 	public const Scene.LoadingState Loading = 1;
323814: 	public const Scene.LoadingState Loaded = 2;
323815: 	public const Scene.LoadingState Unloading = 3;
323816: }
323817: 
323818: // Namespace: UnityEngine.SceneManagement
323819: [NativeHeaderAttribute] // RVA: 0x921E48 Offset: 0x921E48 VA: 0x921E48
323820: [Serializable]
323821: public struct Scene // TypeDefIndex: 4410
323822: {
---
324530: // Namespace: 
324531: [RequiredByNativeCodeAttribute] // RVA: 0x922264 Offset: 0x922264 VA: 0x922264
324532: public struct EarlyUpdate.UpdateCanvasRectTransform // TypeDefIndex: 4450
324533: {}
324534: 
324535: // Namespace: 
324536: [RequiredByNativeCodeAttribute] // RVA: 0x922274 Offset: 0x922274 VA: 0x922274
324537: public struct EarlyUpdate.UpdateInputManager // TypeDefIndex: 4451
324538: {}
324539: 
324540: // Namespace: 
324541: [RequiredByNativeCodeAttribute] // RVA: 0x922284 Offset: 0x922284 VA: 0x922284
324542: public struct EarlyUpdate.ProcessRemoteInput // TypeDefIndex: 4452
324543: {}
324544: 
324545: // Namespace: 
324546: [RequiredByNativeCodeAttribute] // RVA: 0x922294 Offset: 0x922294 VA: 0x922294
324547: public struct EarlyUpdate.XRUpdate // TypeDefIndex: 4453
324548: {}
324549: 
324550: // Namespace: 
324551: [RequiredByNativeCodeAttribute] // RVA: 0x9222A4 Offset: 0x9222A4 VA: 0x9222A4
324552: public struct EarlyUpdate.ScriptRunDelayedStartupFrame // TypeDefIndex: 4454
324553: {}
324554: 
324555: // Namespace: 
324556: [RequiredByNativeCodeAttribute] // RVA: 0x9222B4 Offset: 0x9222B4 VA: 0x9222B4
324557: public struct EarlyUpdate.UpdateKinect // TypeDefIndex: 4455
324558: {}
324559: 
324560: // Namespace: 
324561: [RequiredByNativeCodeAttribute] // RVA: 0x9222C4 Offset: 0x9222C4 VA: 0x9222C4
---
324570: // Namespace: 
324571: [RequiredByNativeCodeAttribute] // RVA: 0x9222E4 Offset: 0x9222E4 VA: 0x9222E4
324572: public struct EarlyUpdate.PhysicsResetInterpolatedTransformPosition // TypeDefIndex: 4458
324573: {}
324574: 
324575: // Namespace: 
324576: [RequiredByNativeCodeAttribute] // RVA: 0x9222F4 Offset: 0x9222F4 VA: 0x9222F4
324577: public struct EarlyUpdate.SpriteAtlasManagerUpdate // TypeDefIndex: 4459
324578: {}
324579: 
324580: // Namespace: 
324581: [RequiredByNativeCodeAttribute] // RVA: 0x922304 Offset: 0x922304 VA: 0x922304
324582: [ObsoleteAttribute] // RVA: 0x922304 Offset: 0x922304 VA: 0x922304
324583: public struct EarlyUpdate.TangoUpdate // TypeDefIndex: 4460
324584: {}
324585: 
324586: // Namespace: 
324587: [RequiredByNativeCodeAttribute] // RVA: 0x922354 Offset: 0x922354 VA: 0x922354
324588: public struct EarlyUpdate.ARCoreUpdate // TypeDefIndex: 4461
324589: {}
324590: 
324591: // Namespace: 
324592: [RequiredByNativeCodeAttribute] // RVA: 0x922364 Offset: 0x922364 VA: 0x922364
324593: public struct EarlyUpdate.PerformanceAnalyticsUpdate // TypeDefIndex: 4462
324594: {}
324595: 
324596: // Namespace: UnityEngine.PlayerLoop
324597: [MovedFromAttribute] // RVA: 0x9220E8 Offset: 0x9220E8 VA: 0x9220E8
324598: [RequiredByNativeCodeAttribute] // RVA: 0x9220E8 Offset: 0x9220E8 VA: 0x9220E8
324599: public struct EarlyUpdate // TypeDefIndex: 4463
324600: {}
324601: 
---
324831: // Namespace: 
324832: [RequiredByNativeCodeAttribute] // RVA: 0x922780 Offset: 0x922780 VA: 0x922780
324833: public struct PostLateUpdate.UpdateRectTransform // TypeDefIndex: 4509
324834: {}
324835: 
324836: // Namespace: 
324837: [RequiredByNativeCodeAttribute] // RVA: 0x922790 Offset: 0x922790 VA: 0x922790
324838: public struct PostLateUpdate.UpdateCanvasRectTransform // TypeDefIndex: 4510
324839: {}
324840: 
324841: // Namespace: 
324842: [RequiredByNativeCodeAttribute] // RVA: 0x9227A0 Offset: 0x9227A0 VA: 0x9227A0
324843: public struct PostLateUpdate.PlayerUpdateCanvases // TypeDefIndex: 4511
324844: {}
324845: 
324846: // Namespace: 
324847: [RequiredByNativeCodeAttribute] // RVA: 0x9227B0 Offset: 0x9227B0 VA: 0x9227B0
324848: public struct PostLateUpdate.UpdateAudio // TypeDefIndex: 4512
324849: {}
324850: 
324851: // Namespace: 
324852: [RequiredByNativeCodeAttribute] // RVA: 0x9227C0 Offset: 0x9227C0 VA: 0x9227C0
324853: public struct PostLateUpdate.UpdateVideo // TypeDefIndex: 4513
324854: {}
324855: 
324856: // Namespace: 
324857: [RequiredByNativeCodeAttribute] // RVA: 0x9227D0 Offset: 0x9227D0 VA: 0x9227D0
324858: public struct PostLateUpdate.DirectorLateUpdate // TypeDefIndex: 4514
324859: {}
324860: 
324861: // Namespace: 
324862: [RequiredByNativeCodeAttribute] // RVA: 0x9227E0 Offset: 0x9227E0 VA: 0x9227E0
---
324836: // Namespace: 
324837: [RequiredByNativeCodeAttribute] // RVA: 0x922790 Offset: 0x922790 VA: 0x922790
324838: public struct PostLateUpdate.UpdateCanvasRectTransform // TypeDefIndex: 4510
324839: {}
324840: 
324841: // Namespace: 
324842: [RequiredByNativeCodeAttribute] // RVA: 0x9227A0 Offset: 0x9227A0 VA: 0x9227A0
324843: public struct PostLateUpdate.PlayerUpdateCanvases // TypeDefIndex: 4511
324844: {}
324845: 
324846: // Namespace: 
324847: [RequiredByNativeCodeAttribute] // RVA: 0x9227B0 Offset: 0x9227B0 VA: 0x9227B0
324848: public struct PostLateUpdate.UpdateAudio // TypeDefIndex: 4512
324849: {}
324850: 
324851: // Namespace: 
324852: [RequiredByNativeCodeAttribute] // RVA: 0x9227C0 Offset: 0x9227C0 VA: 0x9227C0
324853: public struct PostLateUpdate.UpdateVideo // TypeDefIndex: 4513
324854: {}
324855: 
324856: // Namespace: 
324857: [RequiredByNativeCodeAttribute] // RVA: 0x9227D0 Offset: 0x9227D0 VA: 0x9227D0
324858: public struct PostLateUpdate.DirectorLateUpdate // TypeDefIndex: 4514
324859: {}
324860: 
324861: // Namespace: 
324862: [RequiredByNativeCodeAttribute] // RVA: 0x9227E0 Offset: 0x9227E0 VA: 0x9227E0
324863: public struct PostLateUpdate.ScriptRunDelayedDynamicFrameRate // TypeDefIndex: 4515
324864: {}
324865: 
324866: // Namespace: 
324867: [RequiredByNativeCodeAttribute] // RVA: 0x9227F0 Offset: 0x9227F0 VA: 0x9227F0
---
331369: 
331370: // Namespace: UnityEngine
331371: public enum IMECompositionMode // TypeDefIndex: 4743
331372: {
331373: 	// Fields
331374: 	public int value__; // 0x0
331375: 	public const IMECompositionMode Auto = 0;
331376: 	public const IMECompositionMode On = 1;
331377: 	public const IMECompositionMode Off = 2;
331378: }
331379: 
331380: // Namespace: UnityEngine
331381: public enum TouchType // TypeDefIndex: 4744
331382: {
331383: 	// Fields
331384: 	public int value__; // 0x0
331385: 	public const TouchType Direct = 0;
331386: 	public const TouchType Indirect = 1;
331387: 	public const TouchType Stylus = 2;
331388: }
331389: 
331390: // Namespace: UnityEngine
331391: [NativeHeaderAttribute] // RVA: 0xA0357C Offset: 0xA0357C VA: 0xA0357C
331392: public struct Touch // TypeDefIndex: 4745
331393: {
331394: 	// Fields
331395: 	private int m_FingerId; // 0x0
331396: 	private Vector2 m_Position; // 0x4
331397: 	private Vector2 m_RawPosition; // 0xC
331398: 	private Vector2 m_PositionDelta; // 0x14
331399: 	private float m_TimeDelta; // 0x1C
331400: 	private int m_TapCount; // 0x20
---
335749: [StaticAccessorAttribute] // RVA: 0x9D6684 Offset: 0x9D6684 VA: 0x9D6684
335750: [RequiredByNativeCodeAttribute] // RVA: 0x9D6684 Offset: 0x9D6684 VA: 0x9D6684
335751: internal struct AnimationRemoveScalePlayable : IPlayable, IEquatable<AnimationRemoveScalePlayable> // TypeDefIndex: 4834
335752: {
335753: 	// Fields
335754: 	private PlayableHandle m_Handle; // 0x0
335755: 	private static readonly AnimationRemoveScalePlayable m_NullPlayable; // 0x0
335756: 
335757: 	// Methods
335758: 
335759: 	// RVA: 0x253335C Offset: 0x253335C VA: 0x253335C
335760: 	public static AnimationRemoveScalePlayable Create(PlayableGraph graph, int inputCount) { }
335761: 
335762: 	// RVA: 0x2533400 Offset: 0x2533400 VA: 0x2533400
335763: 	private static PlayableHandle CreateHandle(PlayableGraph graph, int inputCount) { }
335764: 
335765: 	// RVA: 0x2533500 Offset: 0x2533500 VA: 0x2533500
335766: 	internal void .ctor(PlayableHandle handle) { }
335767: 
335768: 	// RVA: 0x2533658 Offset: 0x2533658 VA: 0x2533658 Slot: 4
335769: 	public PlayableHandle GetHandle() { }
335770: 
335771: 	// RVA: 0x2533664 Offset: 0x2533664 VA: 0x2533664
335772: 	public static Playable op_Implicit(AnimationRemoveScalePlayable playable) { }
335773: 
335774: 	// RVA: 0x2533698 Offset: 0x2533698 VA: 0x2533698 Slot: 5
335775: 	public bool Equals(AnimationRemoveScalePlayable other) { }
335776: 
335777: 	[NativeThrowsAttribute] // RVA: 0x9D8644 Offset: 0x9D8644 VA: 0x9D8644
335778: 	// RVA: 0x25335C0 Offset: 0x25335C0 VA: 0x25335C0
335779: 	private static bool CreateHandleInternal(PlayableGraph graph, ref PlayableHandle handle) { }
335780: 
---
337573: 
337574: // Namespace: UnityEngine
337575: public enum ImagePosition // TypeDefIndex: 4860
337576: {
337577: 	// Fields
337578: 	public int value__; // 0x0
337579: 	public const ImagePosition ImageLeft = 0;
337580: 	public const ImagePosition ImageAbove = 1;
337581: 	public const ImagePosition ImageOnly = 2;
337582: 	public const ImagePosition TextOnly = 3;
337583: }
337584: 
337585: // Namespace: UnityEngine
337586: public enum TextClipping // TypeDefIndex: 4861
337587: {
337588: 	// Fields
337589: 	public int value__; // 0x0
337590: 	public const TextClipping Overflow = 0;
337591: 	public const TextClipping Clip = 1;
337592: }
337593: 
337594: // Namespace: UnityEngine
337595: [AttributeUsageAttribute] // RVA: 0x9E21D0 Offset: 0x9E21D0 VA: 0x9E21D0
337596: public class GUITargetAttribute : Attribute // TypeDefIndex: 4862
337597: {
337598: 	// Fields
337599: 	internal int displayMask; // 0x10
337600: 
337601: 	// Methods
337602: 
337603: 	[RequiredByNativeCodeAttribute] // RVA: 0x9E34E4 Offset: 0x9E34E4 VA: 0x9E34E4
337604: 	// RVA: 0x25284D4 Offset: 0x25284D4 VA: 0x25284D4
---
341196: [NativeHeaderAttribute] // RVA: 0xA08B9C Offset: 0xA08B9C VA: 0xA08B9C
341197: [StaticAccessorAttribute] // RVA: 0xA08B9C Offset: 0xA08B9C VA: 0xA08B9C
341198: public sealed class RectTransformUtility // TypeDefIndex: 4920
341199: {
341200: 	// Fields
341201: 	private static readonly Vector3[] s_Corners; // 0x0
341202: 
341203: 	// Methods
341204: 
341205: 	// RVA: 0x25B826C Offset: 0x25B826C VA: 0x25B826C
341206: 	public static Vector2 PixelAdjustPoint(Vector2 point, Transform elementTransform, Canvas canvas) { }
341207: 
341208: 	// RVA: 0x25B8384 Offset: 0x25B8384 VA: 0x25B8384
341209: 	public static Rect PixelAdjustRect(RectTransform rectTransform, Canvas canvas) { }
341210: 
341211: 	// RVA: 0x25B8488 Offset: 0x25B8488 VA: 0x25B8488
341212: 	private static bool PointInRectangle(Vector2 screenPoint, RectTransform rect, Camera cam, Vector4 offset) { }
341213: 
341214: 	// RVA: 0x25B85A4 Offset: 0x25B85A4 VA: 0x25B85A4
341215: 	private void .ctor() { }
341216: 
341217: 	// RVA: 0x25B85AC Offset: 0x25B85AC VA: 0x25B85AC
341218: 	public static bool RectangleContainsScreenPoint(RectTransform rect, Vector2 screenPoint) { }
341219: 
341220: 	// RVA: 0x25B8628 Offset: 0x25B8628 VA: 0x25B8628
341221: 	public static bool RectangleContainsScreenPoint(RectTransform rect, Vector2 screenPoint, Camera cam) { }
341222: 
341223: 	// RVA: 0x25B86E8 Offset: 0x25B86E8 VA: 0x25B86E8
341224: 	public static bool RectangleContainsScreenPoint(RectTransform rect, Vector2 screenPoint, Camera cam, Vector4 offset) { }
341225: 
341226: 	// RVA: 0x25B87A0 Offset: 0x25B87A0 VA: 0x25B87A0
341227: 	public static bool ScreenPointToWorldPointInRectangle(RectTransform rect, Vector2 screenPoint, Camera cam, out Vector3 worldPoint) { }
---
341652: 
341653: // Namespace: UnityEngine
341654: public enum AudioVelocityUpdateMode // TypeDefIndex: 4935
341655: {
341656: 	// Fields
341657: 	public int value__; // 0x0
341658: 	public const AudioVelocityUpdateMode Auto = 0;
341659: 	public const AudioVelocityUpdateMode Fixed = 1;
341660: 	public const AudioVelocityUpdateMode Dynamic = 2;
341661: }
341662: 
341663: // Namespace: UnityEngine
341664: public enum FFTWindow // TypeDefIndex: 4936
341665: {
341666: 	// Fields
341667: 	public int value__; // 0x0
341668: 	public const FFTWindow Rectangular = 0;
341669: 	public const FFTWindow Triangle = 1;
341670: 	public const FFTWindow Hamming = 2;
341671: 	public const FFTWindow Hanning = 3;
341672: 	public const FFTWindow Blackman = 4;
341673: 	public const FFTWindow BlackmanHarris = 5;
341674: }
341675: 
341676: // Namespace: UnityEngine
341677: public enum AudioRolloffMode // TypeDefIndex: 4937
341678: {
341679: 	// Fields
341680: 	public int value__; // 0x0
341681: 	public const AudioRolloffMode Logarithmic = 0;
341682: 	public const AudioRolloffMode Linear = 1;
341683: 	public const AudioRolloffMode Custom = 2;
---
341816: 
341817: // Namespace: 
341818: public sealed class AudioClip.PCMSetPositionCallback : MulticastDelegate // TypeDefIndex: 4943
341819: {
341820: 	// Methods
341821: 
341822: 	// RVA: 0x25A0F5C Offset: 0x25A0F5C VA: 0x25A0F5C
341823: 	public void .ctor(object object, IntPtr method) { }
341824: 
341825: 	// RVA: 0x259D348 Offset: 0x259D348 VA: 0x259D348 Slot: 13
341826: 	public virtual void Invoke(int position) { }
341827: 
341828: 	// RVA: 0x25A0F6C Offset: 0x25A0F6C VA: 0x25A0F6C Slot: 14
341829: 	public virtual IAsyncResult BeginInvoke(int position, AsyncCallback callback, object object) { }
341830: 
341831: 	// RVA: 0x25A0FF4 Offset: 0x25A0FF4 VA: 0x25A0FF4 Slot: 15
341832: 	public virtual void EndInvoke(IAsyncResult result) { }
341833: }
341834: 
341835: // Namespace: UnityEngine
341836: [NativeHeaderAttribute] // RVA: 0x9F1B70 Offset: 0x9F1B70 VA: 0x9F1B70
341837: [StaticAccessorAttribute] // RVA: 0x9F1B70 Offset: 0x9F1B70 VA: 0x9F1B70
341838: public sealed class AudioClip : Object // TypeDefIndex: 4944
341839: {
341840: 	// Fields
341841: 	[CompilerGeneratedAttribute] // RVA: 0x9F2168 Offset: 0x9F2168 VA: 0x9F2168
341842: 	[DebuggerBrowsableAttribute] // RVA: 0x9F2168 Offset: 0x9F2168 VA: 0x9F2168
341843: 	private AudioClip.PCMReaderCallback m_PCMReaderCallback; // 0x18
341844: 	[DebuggerBrowsableAttribute] // RVA: 0x9F21A4 Offset: 0x9F21A4 VA: 0x9F21A4
341845: 	[CompilerGeneratedAttribute] // RVA: 0x9F21A4 Offset: 0x9F21A4 VA: 0x9F21A4
341846: 	private AudioClip.PCMSetPositionCallback m_PCMSetPositionCallback; // 0x20
341847: 
---
347359: 
347360: // Namespace: 
347361: public enum ScrollRect.MovementType // TypeDefIndex: 5065
347362: {
347363: 	// Fields
347364: 	public int value__; // 0x0
347365: 	public const ScrollRect.MovementType Unrestricted = 0;
347366: 	public const ScrollRect.MovementType Elastic = 1;
347367: 	public const ScrollRect.MovementType Clamped = 2;
347368: }
347369: 
347370: // Namespace: 
347371: public enum ScrollRect.ScrollbarVisibility // TypeDefIndex: 5066
347372: {
347373: 	// Fields
347374: 	public int value__; // 0x0
347375: 	public const ScrollRect.ScrollbarVisibility Permanent = 0;
347376: 	public const ScrollRect.ScrollbarVisibility AutoHide = 1;
347377: 	public const ScrollRect.ScrollbarVisibility AutoHideAndExpandViewport = 2;
347378: }
347379: 
347380: // Namespace: 
347381: [Serializable]
347382: public class ScrollRect.ScrollRectEvent : UnityEvent<Vector2> // TypeDefIndex: 5067
347383: {
347384: 	// Methods
347385: 
347386: 	// RVA: 0x22AD68C Offset: 0x22AD68C VA: 0x22AD68C
347387: 	public void .ctor() { }
347388: }
347389: 
347390: // Namespace: UnityEngine.UI
---
348036: [SelectionBaseAttribute] // RVA: 0x9D2088 Offset: 0x9D2088 VA: 0x9D2088
348037: [DisallowMultipleComponent] // RVA: 0x9D2088 Offset: 0x9D2088 VA: 0x9D2088
348038: public class Selectable : UIBehaviour, IMoveHandler, IEventSystemHandler, IPointerDownHandler, IPointerUpHandler, IPointerEnterHandler, IPointerExitHandler, ISelectHandler, IDeselectHandler // TypeDefIndex: 5076
348039: {
348040: 	// Fields
348041: 	protected static Selectable[] s_Selectables; // 0x0
348042: 	protected static int s_SelectableCount; // 0x8
348043: 	private bool m_EnableCalled; // 0x18
348044: 	[SerializeField] // RVA: 0x9D3F00 Offset: 0x9D3F00 VA: 0x9D3F00
348045: 	[FormerlySerializedAsAttribute] // RVA: 0x9D3F00 Offset: 0x9D3F00 VA: 0x9D3F00
348046: 	private Navigation m_Navigation; // 0x20
348047: 	[SerializeField] // RVA: 0x9D3F4C Offset: 0x9D3F4C VA: 0x9D3F4C
348048: 	[FormerlySerializedAsAttribute] // RVA: 0x9D3F4C Offset: 0x9D3F4C VA: 0x9D3F4C
348049: 	private Selectable.Transition m_Transition; // 0x48
348050: 	[SerializeField] // RVA: 0x9D3F98 Offset: 0x9D3F98 VA: 0x9D3F98
348051: 	[FormerlySerializedAsAttribute] // RVA: 0x9D3F98 Offset: 0x9D3F98 VA: 0x9D3F98
348052: 	private ColorBlock m_Colors; // 0x4C
348053: 	[SerializeField] // RVA: 0x9D3FE4 Offset: 0x9D3FE4 VA: 0x9D3FE4
348054: 	[FormerlySerializedAsAttribute] // RVA: 0x9D3FE4 Offset: 0x9D3FE4 VA: 0x9D3FE4
348055: 	private SpriteState m_SpriteState; // 0xA8
348056: 	[FormerlySerializedAsAttribute] // RVA: 0x9D4030 Offset: 0x9D4030 VA: 0x9D4030
348057: 	[SerializeField] // RVA: 0x9D4030 Offset: 0x9D4030 VA: 0x9D4030
348058: 	private AnimationTriggers m_AnimationTriggers; // 0xC8
348059: 	[TooltipAttribute] // RVA: 0x9D407C Offset: 0x9D407C VA: 0x9D407C
348060: 	[SerializeField] // RVA: 0x9D407C Offset: 0x9D407C VA: 0x9D407C
348061: 	private bool m_Interactable; // 0xD0
348062: 	[FormerlySerializedAsAttribute] // RVA: 0x9D40C8 Offset: 0x9D40C8 VA: 0x9D40C8
348063: 	[FormerlySerializedAsAttribute] // RVA: 0x9D40C8 Offset: 0x9D40C8 VA: 0x9D40C8
348064: 	[SerializeField] // RVA: 0x9D40C8 Offset: 0x9D40C8 VA: 0x9D40C8
348065: 	private Graphic m_TargetGraphic; // 0xD8
348066: 	private bool m_GroupsAllowInteraction; // 0xE0
348067: 	protected int m_CurrentIndex; // 0xE4
---
349557: // Namespace: UnityEngine.UI
349558: [AddComponentMenu] // RVA: 0x9D23DC Offset: 0x9D23DC VA: 0x9D23DC
349559: public class PositionAsUV1 : BaseMeshEffect // TypeDefIndex: 5106
349560: {
349561: 	// Methods
349562: 
349563: 	// RVA: 0x1D47E28 Offset: 0x1D47E28 VA: 0x1D47E28
349564: 	protected void .ctor() { }
349565: 
349566: 	// RVA: 0x1D47E30 Offset: 0x1D47E30 VA: 0x1D47E30 Slot: 20
349567: 	public override void ModifyMesh(VertexHelper vh) { }
349568: }
349569: 
349570: // Namespace: UnityEngine.UI
349571: [AddComponentMenu] // RVA: 0x9D2418 Offset: 0x9D2418 VA: 0x9D2418
349572: public class Shadow : BaseMeshEffect // TypeDefIndex: 5107
349573: {
349574: 	// Fields
349575: 	[SerializeField] // RVA: 0x9D4380 Offset: 0x9D4380 VA: 0x9D4380
349576: 	private Color m_EffectColor; // 0x20
349577: 	[SerializeField] // RVA: 0x9D4390 Offset: 0x9D4390 VA: 0x9D4390
349578: 	private Vector2 m_EffectDistance; // 0x30
349579: 	[SerializeField] // RVA: 0x9D43A0 Offset: 0x9D43A0 VA: 0x9D43A0
349580: 	private bool m_UseGraphicAlpha; // 0x38
349581: 	private const float kMaxEffectDistance = 600;
349582: 
349583: 	// Properties
349584: 	public Color effectColor { get; set; }
349585: 	public Vector2 effectDistance { get; set; }
349586: 	public bool useGraphicAlpha { get; set; }
349587: 
349588: 	// Methods
---
350813: // Namespace: UnityEngine.EventSystems
350814: [AddComponentMenu] // RVA: 0x9D24F8 Offset: 0x9D24F8 VA: 0x9D24F8
350815: public class EventTrigger : MonoBehaviour, IPointerEnterHandler, IEventSystemHandler, IPointerExitHandler, IPointerDownHandler, IPointerUpHandler, IPointerClickHandler, IInitializePotentialDragHandler, IBeginDragHandler, IDragHandler, IEndDragHandler, IDropHandler, IScrollHandler, IUpdateSelectedHandler, ISelectHandler, IDeselectHandler, IMoveHandler, ISubmitHandler, ICancelHandler // TypeDefIndex: 5145
350816: {
350817: 	// Fields
350818: 	[SerializeField] // RVA: 0x9D457C Offset: 0x9D457C VA: 0x9D457C
350819: 	[FormerlySerializedAsAttribute] // RVA: 0x9D457C Offset: 0x9D457C VA: 0x9D457C
350820: 	private List<EventTrigger.Entry> m_Delegates; // 0x18
350821: 
350822: 	// Properties
350823: 	[EditorBrowsableAttribute] // RVA: 0x9D5378 Offset: 0x9D5378 VA: 0x9D5378
350824: 	[ObsoleteAttribute] // RVA: 0x9D5378 Offset: 0x9D5378 VA: 0x9D5378
350825: 	public List<EventTrigger.Entry> delegates { get; set; }
350826: 	public List<EventTrigger.Entry> triggers { get; set; }
350827: 
350828: 	// Methods
350829: 
350830: 	// RVA: 0x14D58F4 Offset: 0x14D58F4 VA: 0x14D58F4
350831: 	public List<EventTrigger.Entry> get_delegates() { }
350832: 
350833: 	// RVA: 0x14D5974 Offset: 0x14D5974 VA: 0x14D5974
350834: 	public void set_delegates(List<EventTrigger.Entry> value) { }
350835: 
350836: 	// RVA: 0x14D597C Offset: 0x14D597C VA: 0x14D597C
350837: 	protected void .ctor() { }
350838: 
350839: 	// RVA: 0x14D58F8 Offset: 0x14D58F8 VA: 0x14D58F8
350840: 	public List<EventTrigger.Entry> get_triggers() { }
350841: 
350842: 	// RVA: 0x14D5984 Offset: 0x14D5984 VA: 0x14D5984
350843: 	public void set_triggers(List<EventTrigger.Entry> value) { }
350844: 
---
351749: 
351750: // Namespace: UnityEngine.EventSystems
351751: public enum MoveDirection // TypeDefIndex: 5159
351752: {
351753: 	// Fields
351754: 	public int value__; // 0x0
351755: 	public const MoveDirection Left = 0;
351756: 	public const MoveDirection Up = 1;
351757: 	public const MoveDirection Right = 2;
351758: 	public const MoveDirection Down = 3;
351759: 	public const MoveDirection None = 4;
351760: }
351761: 
351762: // Namespace: UnityEngine.EventSystems
351763: public struct RaycastResult // TypeDefIndex: 5160
351764: {
351765: 	// Fields
351766: 	private GameObject m_GameObject; // 0x0
351767: 	public BaseRaycaster module; // 0x8
351768: 	public float distance; // 0x10
351769: 	public float index; // 0x14
351770: 	public int depth; // 0x18
351771: 	public int sortingLayer; // 0x1C
351772: 	public int sortingOrder; // 0x20
351773: 	public Vector3 worldPosition; // 0x24
351774: 	public Vector3 worldNormal; // 0x30
351775: 	public Vector2 screenPosition; // 0x3C
351776: 	public int displayIndex; // 0x44
351777: 
351778: 	// Properties
351779: 	public GameObject gameObject { get; set; }
351780: 	public bool isValid { get; }
---
358131: 
358132: // Namespace: UnityEngine.Rendering
358133: public class MousePositionDebug // TypeDefIndex: 5321
358134: {
358135: 	// Fields
358136: 	private static MousePositionDebug s_Instance; // 0x0
358137: 
358138: 	// Properties
358139: 	public static MousePositionDebug instance { get; }
358140: 
358141: 	// Methods
358142: 
358143: 	// RVA: 0x13C79F0 Offset: 0x13C79F0 VA: 0x13C79F0
358144: 	public static MousePositionDebug get_instance() { }
358145: 
358146: 	// RVA: 0x13C7AB8 Offset: 0x13C7AB8 VA: 0x13C7AB8
358147: 	public void Build() { }
358148: 
358149: 	// RVA: 0x13C7ABC Offset: 0x13C7ABC VA: 0x13C7ABC
358150: 	public void Cleanup() { }
358151: 
358152: 	// RVA: 0x13C7AC0 Offset: 0x13C7AC0 VA: 0x13C7AC0
358153: 	public Vector2 GetMousePosition(float ScreenHeight, bool sceneView) { }
358154: 
358155: 	// RVA: 0x13C7AC8 Offset: 0x13C7AC8 VA: 0x13C7AC8
358156: 	private Vector2 GetInputMousePosition() { }
358157: 
358158: 	// RVA: 0x13C7AD0 Offset: 0x13C7AD0 VA: 0x13C7AD0
358159: 	public Vector2 GetMouseClickPosition(float ScreenHeight) { }
358160: 
358161: 	// RVA: 0x13C7AB0 Offset: 0x13C7AB0 VA: 0x13C7AB0
358162: 	public void .ctor() { }
---
366905: 
366906: // Namespace: 
366907: public struct ParticleSystem.VelocityOverLifetimeModule // TypeDefIndex: 5528
366908: {
366909: 	// Fields
366910: 	internal ParticleSystem m_ParticleSystem; // 0x0
366911: 
366912: 	// Methods
366913: 
366914: 	// RVA: 0x256B548 Offset: 0x256B548 VA: 0x256B548
366915: 	internal void .ctor(ParticleSystem particleSystem) { }
366916: }
366917: 
366918: // Namespace: 
366919: public struct ParticleSystem.LimitVelocityOverLifetimeModule // TypeDefIndex: 5529
366920: {
366921: 	// Fields
366922: 	internal ParticleSystem m_ParticleSystem; // 0x0
366923: 
366924: 	// Methods
366925: 
366926: 	// RVA: 0x256B554 Offset: 0x256B554 VA: 0x256B554
366927: 	internal void .ctor(ParticleSystem particleSystem) { }
366928: }
366929: 
366930: // Namespace: 
366931: public struct ParticleSystem.InheritVelocityModule // TypeDefIndex: 5530
366932: {
366933: 	// Fields
366934: 	internal ParticleSystem m_ParticleSystem; // 0x0
366935: 
366936: 	// Methods
---
366917: 
366918: // Namespace: 
366919: public struct ParticleSystem.LimitVelocityOverLifetimeModule // TypeDefIndex: 5529
366920: {
366921: 	// Fields
366922: 	internal ParticleSystem m_ParticleSystem; // 0x0
366923: 
366924: 	// Methods
366925: 
366926: 	// RVA: 0x256B554 Offset: 0x256B554 VA: 0x256B554
366927: 	internal void .ctor(ParticleSystem particleSystem) { }
366928: }
366929: 
366930: // Namespace: 
366931: public struct ParticleSystem.InheritVelocityModule // TypeDefIndex: 5530
366932: {
366933: 	// Fields
366934: 	internal ParticleSystem m_ParticleSystem; // 0x0
366935: 
366936: 	// Methods
366937: 
366938: 	// RVA: 0x256B560 Offset: 0x256B560 VA: 0x256B560
366939: 	internal void .ctor(ParticleSystem particleSystem) { }
366940: }
366941: 
366942: // Namespace: 
366943: public struct ParticleSystem.LifetimeByEmitterSpeedModule // TypeDefIndex: 5531
366944: {
366945: 	// Fields
366946: 	internal ParticleSystem m_ParticleSystem; // 0x0
366947: 
366948: 	// Methods
---
366929: 
366930: // Namespace: 
366931: public struct ParticleSystem.InheritVelocityModule // TypeDefIndex: 5530
366932: {
366933: 	// Fields
366934: 	internal ParticleSystem m_ParticleSystem; // 0x0
366935: 
366936: 	// Methods
366937: 
366938: 	// RVA: 0x256B560 Offset: 0x256B560 VA: 0x256B560
366939: 	internal void .ctor(ParticleSystem particleSystem) { }
366940: }
366941: 
366942: // Namespace: 
366943: public struct ParticleSystem.LifetimeByEmitterSpeedModule // TypeDefIndex: 5531
366944: {
366945: 	// Fields
366946: 	internal ParticleSystem m_ParticleSystem; // 0x0
366947: 
366948: 	// Methods
366949: 
366950: 	// RVA: 0x256B56C Offset: 0x256B56C VA: 0x256B56C
366951: 	internal void .ctor(ParticleSystem particleSystem) { }
366952: }
366953: 
366954: // Namespace: 
366955: public struct ParticleSystem.ForceOverLifetimeModule // TypeDefIndex: 5532
366956: {
366957: 	// Fields
366958: 	internal ParticleSystem m_ParticleSystem; // 0x0
366959: 
366960: 	// Methods
---
374632: // Namespace: Sirenix.OdinInspector
374633: [AttributeUsageAttribute] // RVA: 0xA01CAC Offset: 0xA01CAC VA: 0xA01CAC
374634: public sealed class SceneObjectsOnlyAttribute : Attribute // TypeDefIndex: 5825
374635: {
374636: 	// Methods
374637: 
374638: 	// RVA: 0x257CFA4 Offset: 0x257CFA4 VA: 0x257CFA4
374639: 	public void .ctor() { }
374640: }
374641: 
374642: // Namespace: Sirenix.OdinInspector
374643: [AttributeUsageAttribute] // RVA: 0xA01CE4 Offset: 0xA01CE4 VA: 0xA01CE4
374644: public class ValueDropdownAttribute : Attribute // TypeDefIndex: 5826
374645: {
374646: 	// Fields
374647: 	public string MemberName; // 0x10
374648: 	public int NumberOfItemsBeforeEnablingSearch; // 0x18
374649: 	public bool IsUniqueList; // 0x1C
374650: 	public bool DrawDropdownForListElements; // 0x1D
374651: 	public bool DisableListAddButtonBehaviour; // 0x1E
374652: 	public bool ExcludeExistingValuesInList; // 0x1F
374653: 	public bool ExpandAllMenuItems; // 0x20
374654: 	public bool AppendNextDrawer; // 0x21
374655: 	public bool DisableGUIInAppendedDrawer; // 0x22
374656: 	public bool DoubleClickToConfirm; // 0x23
374657: 	public bool FlattenTreeView; // 0x24
374658: 	public int DropdownWidth; // 0x28
374659: 	public int DropdownHeight; // 0x2C
374660: 	public string DropdownTitle; // 0x30
374661: 	public bool SortDropdownItems; // 0x38
374662: 	public bool HideChildProperties; // 0x39
374663: 
---
415857: // Namespace: 
415858: [DocumentationSortingAttribute] // RVA: 0x9A3A8C Offset: 0x9A3A8C VA: 0x9A3A8C
415859: public enum CinemachineTargetGroup.PositionMode // TypeDefIndex: 6721
415860: {
415861: 	// Fields
415862: 	public int value__; // 0x0
415863: 	public const CinemachineTargetGroup.PositionMode GroupCenter = 0;
415864: 	public const CinemachineTargetGroup.PositionMode GroupAverage = 1;
415865: }
415866: 
415867: // Namespace: 
415868: [DocumentationSortingAttribute] // RVA: 0x9A3AA0 Offset: 0x9A3AA0 VA: 0x9A3AA0
415869: public enum CinemachineTargetGroup.RotationMode // TypeDefIndex: 6722
415870: {
415871: 	// Fields
415872: 	public int value__; // 0x0
415873: 	public const CinemachineTargetGroup.RotationMode Manual = 0;
415874: 	public const CinemachineTargetGroup.RotationMode GroupAverage = 1;
415875: }
415876: 
415877: // Namespace: 
415878: public enum CinemachineTargetGroup.UpdateMethod // TypeDefIndex: 6723
415879: {
415880: 	// Fields
415881: 	public int value__; // 0x0
415882: 	public const CinemachineTargetGroup.UpdateMethod Update = 0;
415883: 	public const CinemachineTargetGroup.UpdateMethod FixedUpdate = 1;
415884: 	public const CinemachineTargetGroup.UpdateMethod LateUpdate = 2;
415885: }
415886: 
415887: // Namespace: Cinemachine
415888: [DocumentationSortingAttribute] // RVA: 0x9A39D4 Offset: 0x9A39D4 VA: 0x9A39D4
---
418685: 
418686: // Namespace: 
418687: public enum CinemachinePathBase.PositionUnits // TypeDefIndex: 6781
418688: {
418689: 	// Fields
418690: 	public int value__; // 0x0
418691: 	public const CinemachinePathBase.PositionUnits PathUnits = 0;
418692: 	public const CinemachinePathBase.PositionUnits Distance = 1;
418693: 	public const CinemachinePathBase.PositionUnits Normalized = 2;
418694: }
418695: 
418696: // Namespace: Cinemachine
418697: public abstract class CinemachinePathBase : MonoBehaviour // TypeDefIndex: 6782
418698: {
418699: 	// Fields
418700: 	[RangeAttribute] // RVA: 0x9A9954 Offset: 0x9A9954 VA: 0x9A9954
418701: 	[TooltipAttribute] // RVA: 0x9A9954 Offset: 0x9A9954 VA: 0x9A9954
418702: 	public int m_Resolution; // 0x18
418703: 	[TooltipAttribute] // RVA: 0x9A99AC Offset: 0x9A99AC VA: 0x9A99AC
418704: 	public CinemachinePathBase.Appearance m_Appearance; // 0x20
418705: 	private float[] m_DistanceToPos; // 0x28
418706: 	private float[] m_PosToDistance; // 0x30
418707: 	private int m_CachedSampleSteps; // 0x38
418708: 	private float m_PathLength; // 0x3C
418709: 	private float m_cachedPosStepSize; // 0x40
418710: 	private float m_cachedDistanceStepSize; // 0x44
418711: 
418712: 	// Properties
418713: 	public abstract float MinPos { get; }
418714: 	public abstract float MaxPos { get; }
418715: 	public abstract bool Looped { get; }
418716: 	public abstract int DistanceCacheSampleStepsPerSegment { get; }
---
419357: [DocumentationSortingAttribute] // RVA: 0x9A41FC Offset: 0x9A41FC VA: 0x9A41FC
419358: [Serializable]
419359: public struct NoiseSettings.TransformNoiseParams // TypeDefIndex: 6802
419360: {
419361: 	// Fields
419362: 	[TooltipAttribute] // RVA: 0x9AA008 Offset: 0x9AA008 VA: 0x9AA008
419363: 	public NoiseSettings.NoiseParams X; // 0x0
419364: 	[TooltipAttribute] // RVA: 0x9AA040 Offset: 0x9AA040 VA: 0x9AA040
419365: 	public NoiseSettings.NoiseParams Y; // 0xC
419366: 	[TooltipAttribute] // RVA: 0x9AA078 Offset: 0x9AA078 VA: 0x9AA078
419367: 	public NoiseSettings.NoiseParams Z; // 0x18
419368: 
419369: 	// Methods
419370: 
419371: 	// RVA: 0x25C883C Offset: 0x25C883C VA: 0x25C883C
419372: 	public Vector3 GetValueAt(float time, Vector3 timeOffsets) { }
419373: }
419374: 
419375: // Namespace: Cinemachine
419376: [DocumentationSortingAttribute] // RVA: 0x9A4198 Offset: 0x9A4198 VA: 0x9A4198
419377: [HelpURLAttribute] // RVA: 0x9A4198 Offset: 0x9A4198 VA: 0x9A4198
419378: public sealed class NoiseSettings : SignalSourceAsset // TypeDefIndex: 6803
419379: {
419380: 	// Fields
419381: 	[TooltipAttribute] // RVA: 0x9A9EA0 Offset: 0x9A9EA0 VA: 0x9A9EA0
419382: 	[FormerlySerializedAsAttribute] // RVA: 0x9A9EA0 Offset: 0x9A9EA0 VA: 0x9A9EA0
419383: 	public NoiseSettings.TransformNoiseParams[] PositionNoise; // 0x18
419384: 	[TooltipAttribute] // RVA: 0x9A9F00 Offset: 0x9A9F00 VA: 0x9A9F00
419385: 	[FormerlySerializedAsAttribute] // RVA: 0x9A9F00 Offset: 0x9A9F00 VA: 0x9A9F00
419386: 	public NoiseSettings.TransformNoiseParams[] OrientationNoise; // 0x20
419387: 
419388: 	// Properties
---
419473: 
419474: // Namespace: 
419475: public enum TargetPositionCache.Mode // TypeDefIndex: 6807
419476: {
419477: 	// Fields
419478: 	public int value__; // 0x0
419479: 	public const TargetPositionCache.Mode Disabled = 0;
419480: 	public const TargetPositionCache.Mode Record = 1;
419481: 	public const TargetPositionCache.Mode Playback = 2;
419482: }
419483: 
419484: // Namespace: 
419485: public struct TargetPositionCache.CacheCurve.Item // TypeDefIndex: 6808
419486: {
419487: 	// Fields
419488: 	public Vector3 Pos; // 0x0
419489: 	public Quaternion Rot; // 0xC
419490: 
419491: 	// Properties
419492: 	public static TargetPositionCache.CacheCurve.Item Empty { get; }
419493: 
419494: 	// Methods
419495: 
419496: 	// RVA: 0x25C8BC4 Offset: 0x25C8BC4 VA: 0x25C8BC4
419497: 	public static TargetPositionCache.CacheCurve.Item Lerp(TargetPositionCache.CacheCurve.Item a, TargetPositionCache.CacheCurve.Item b, float t) { }
419498: 
419499: 	// RVA: 0x25C8E00 Offset: 0x25C8E00 VA: 0x25C8E00
419500: 	public static TargetPositionCache.CacheCurve.Item get_Empty() { }
419501: }
419502: 
419503: // Namespace: 
419504: private class TargetPositionCache.CacheCurve // TypeDefIndex: 6809
---
419483: 
419484: // Namespace: 
419485: public struct TargetPositionCache.CacheCurve.Item // TypeDefIndex: 6808
419486: {
419487: 	// Fields
419488: 	public Vector3 Pos; // 0x0
419489: 	public Quaternion Rot; // 0xC
419490: 
419491: 	// Properties
419492: 	public static TargetPositionCache.CacheCurve.Item Empty { get; }
419493: 
419494: 	// Methods
419495: 
419496: 	// RVA: 0x25C8BC4 Offset: 0x25C8BC4 VA: 0x25C8BC4
419497: 	public static TargetPositionCache.CacheCurve.Item Lerp(TargetPositionCache.CacheCurve.Item a, TargetPositionCache.CacheCurve.Item b, float t) { }
419498: 
419499: 	// RVA: 0x25C8E00 Offset: 0x25C8E00 VA: 0x25C8E00
419500: 	public static TargetPositionCache.CacheCurve.Item get_Empty() { }
419501: }
419502: 
419503: // Namespace: 
419504: private class TargetPositionCache.CacheCurve // TypeDefIndex: 6809
419505: {
419506: 	// Fields
419507: 	public float StartTime; // 0x10
419508: 	public float StepSize; // 0x14
419509: 	private List<TargetPositionCache.CacheCurve.Item> m_Cache; // 0x18
419510: 
419511: 	// Properties
419512: 	public int Count { get; }
419513: 
419514: 	// Methods
---
419502: 
419503: // Namespace: 
419504: private class TargetPositionCache.CacheCurve // TypeDefIndex: 6809
419505: {
419506: 	// Fields
419507: 	public float StartTime; // 0x10
419508: 	public float StepSize; // 0x14
419509: 	private List<TargetPositionCache.CacheCurve.Item> m_Cache; // 0x18
419510: 
419511: 	// Properties
419512: 	public int Count { get; }
419513: 
419514: 	// Methods
419515: 
419516: 	// RVA: 0x25C88B8 Offset: 0x25C88B8 VA: 0x25C88B8
419517: 	public int get_Count() { }
419518: 
419519: 	// RVA: 0x25C8904 Offset: 0x25C8904 VA: 0x25C8904
419520: 	public void .ctor(float startTime, float endTime, float stepSize) { }
419521: 
419522: 	// RVA: 0x25C89D0 Offset: 0x25C89D0 VA: 0x25C89D0
419523: 	public void Add(TargetPositionCache.CacheCurve.Item item) { }
419524: 
419525: 	// RVA: 0x25C8A60 Offset: 0x25C8A60 VA: 0x25C8A60
419526: 	public void AddUntil(TargetPositionCache.CacheCurve.Item item, float time, bool isCut) { }
419527: 
419528: 	// RVA: 0x25C8C48 Offset: 0x25C8C48 VA: 0x25C8C48
419529: 	public TargetPositionCache.CacheCurve.Item Evaluate(float time) { }
419530: }
419531: 
419532: // Namespace: 
419533: private struct TargetPositionCache.CacheEntry.RecordingItem // TypeDefIndex: 6810
---
419531: 
419532: // Namespace: 
419533: private struct TargetPositionCache.CacheEntry.RecordingItem // TypeDefIndex: 6810
419534: {
419535: 	// Fields
419536: 	public float Time; // 0x0
419537: 	public bool IsCut; // 0x4
419538: 	public TargetPositionCache.CacheCurve.Item Item; // 0x8
419539: }
419540: 
419541: // Namespace: 
419542: private class TargetPositionCache.CacheEntry // TypeDefIndex: 6811
419543: {
419544: 	// Fields
419545: 	public TargetPositionCache.CacheCurve Curve; // 0x10
419546: 	private List<TargetPositionCache.CacheEntry.RecordingItem> RawItems; // 0x18
419547: 
419548: 	// Methods
419549: 
419550: 	// RVA: 0x25C8E34 Offset: 0x25C8E34 VA: 0x25C8E34
419551: 	public void AddRawItem(float time, bool isCut, Transform target) { }
419552: 
419553: 	// RVA: 0x25C90B0 Offset: 0x25C90B0 VA: 0x25C90B0
419554: 	public void CreateCurves() { }
419555: 
419556: 	// RVA: 0x25C935C Offset: 0x25C935C VA: 0x25C935C
419557: 	public void .ctor() { }
419558: }
419559: 
419560: // Namespace: 
419561: public struct TargetPositionCache.TimeRange // TypeDefIndex: 6812
419562: {
---
419540: 
419541: // Namespace: 
419542: private class TargetPositionCache.CacheEntry // TypeDefIndex: 6811
419543: {
419544: 	// Fields
419545: 	public TargetPositionCache.CacheCurve Curve; // 0x10
419546: 	private List<TargetPositionCache.CacheEntry.RecordingItem> RawItems; // 0x18
419547: 
419548: 	// Methods
419549: 
419550: 	// RVA: 0x25C8E34 Offset: 0x25C8E34 VA: 0x25C8E34
419551: 	public void AddRawItem(float time, bool isCut, Transform target) { }
419552: 
419553: 	// RVA: 0x25C90B0 Offset: 0x25C90B0 VA: 0x25C90B0
419554: 	public void CreateCurves() { }
419555: 
419556: 	// RVA: 0x25C935C Offset: 0x25C935C VA: 0x25C935C
419557: 	public void .ctor() { }
419558: }
419559: 
419560: // Namespace: 
419561: public struct TargetPositionCache.TimeRange // TypeDefIndex: 6812
419562: {
419563: 	// Fields
419564: 	public float Start; // 0x0
419565: 	public float End; // 0x4
419566: 
419567: 	// Properties
419568: 	public bool IsEmpty { get; }
419569: 	public static TargetPositionCache.TimeRange Empty { get; }
419570: 
419571: 	// Methods
---
419559: 
419560: // Namespace: 
419561: public struct TargetPositionCache.TimeRange // TypeDefIndex: 6812
419562: {
419563: 	// Fields
419564: 	public float Start; // 0x0
419565: 	public float End; // 0x4
419566: 
419567: 	// Properties
419568: 	public bool IsEmpty { get; }
419569: 	public static TargetPositionCache.TimeRange Empty { get; }
419570: 
419571: 	// Methods
419572: 
419573: 	// RVA: 0x25C93D4 Offset: 0x25C93D4 VA: 0x25C93D4
419574: 	public bool get_IsEmpty() { }
419575: 
419576: 	// RVA: 0x25C93E4 Offset: 0x25C93E4 VA: 0x25C93E4
419577: 	public bool Contains(float time) { }
419578: 
419579: 	// RVA: 0x25C9408 Offset: 0x25C9408 VA: 0x25C9408
419580: 	public static TargetPositionCache.TimeRange get_Empty() { }
419581: 
419582: 	// RVA: 0x25C941C Offset: 0x25C941C VA: 0x25C941C
419583: 	public void Include(float time) { }
419584: }
419585: 
419586: // Namespace: Cinemachine
419587: internal class TargetPositionCache // TypeDefIndex: 6813
419588: {
419589: 	// Fields
419590: 	[CompilerGeneratedAttribute] // RVA: 0x9AA0B0 Offset: 0x9AA0B0 VA: 0x9AA0B0
---
419585: 
419586: // Namespace: Cinemachine
419587: internal class TargetPositionCache // TypeDefIndex: 6813
419588: {
419589: 	// Fields
419590: 	[CompilerGeneratedAttribute] // RVA: 0x9AA0B0 Offset: 0x9AA0B0 VA: 0x9AA0B0
419591: 	private static bool <UseCache>k__BackingField; // 0x0
419592: 	public const float CacheStepSize = 0.016666668;
419593: 	private static TargetPositionCache.Mode m_CacheMode; // 0x4
419594: 	[CompilerGeneratedAttribute] // RVA: 0x9AA0C0 Offset: 0x9AA0C0 VA: 0x9AA0C0
419595: 	private static float <CurrentTime>k__BackingField; // 0x8
419596: 	[CompilerGeneratedAttribute] // RVA: 0x9AA0D0 Offset: 0x9AA0D0 VA: 0x9AA0D0
419597: 	private static int <CurrentFrame>k__BackingField; // 0xC
419598: 	[CompilerGeneratedAttribute] // RVA: 0x9AA0E0 Offset: 0x9AA0E0 VA: 0x9AA0E0
419599: 	private static bool <IsCameraCut>k__BackingField; // 0x10
419600: 	private static Dictionary<Transform, TargetPositionCache.CacheEntry> m_Cache; // 0x18
419601: 	private static TargetPositionCache.TimeRange m_CacheTimeRange; // 0x20
419602: 	private const float kWraparoundSlush = 0.1;
419603: 
419604: 	// Properties
419605: 	public static bool UseCache { get; set; }
419606: 	public static TargetPositionCache.Mode CacheMode { get; set; }
419607: 	public static bool IsRecording { get; }
419608: 	public static bool CurrentPlaybackTimeValid { get; }
419609: 	public static bool IsEmpty { get; }
419610: 	public static float CurrentTime { get; set; }
419611: 	public static int CurrentFrame { get; set; }
419612: 	public static bool IsCameraCut { get; set; }
419613: 	public static TargetPositionCache.TimeRange CacheTimeRange { get; }
419614: 	public static bool HasHurrentTime { get; }
419615: 
419616: 	// Methods
---
420845: 
420846: // Namespace: Cinemachine.Utility
420847: public class PositionPredictor // TypeDefIndex: 6850
420848: {
420849: 	// Fields
420850: 	private Vector3 m_Velocity; // 0x10
420851: 	private Vector3 m_SmoothDampVelocity; // 0x1C
420852: 	private Vector3 m_Pos; // 0x28
420853: 	private bool m_HavePos; // 0x34
420854: 	[CompilerGeneratedAttribute] // RVA: 0x9AB12C Offset: 0x9AB12C VA: 0x9AB12C
420855: 	private float <Smoothing>k__BackingField; // 0x38
420856: 
420857: 	// Properties
420858: 	public float Smoothing { get; set; }
420859: 
420860: 	// Methods
420861: 
420862: 	[CompilerGeneratedAttribute] // RVA: 0x9ABD3C Offset: 0x9ABD3C VA: 0x9ABD3C
420863: 	// RVA: 0x185B640 Offset: 0x185B640 VA: 0x185B640
420864: 	public float get_Smoothing() { }
420865: 
420866: 	[CompilerGeneratedAttribute] // RVA: 0x9ABD4C Offset: 0x9ABD4C VA: 0x9ABD4C
420867: 	// RVA: 0x185B648 Offset: 0x185B648 VA: 0x185B648
420868: 	public void set_Smoothing(float value) { }
420869: 
420870: 	// RVA: 0x185B650 Offset: 0x185B650 VA: 0x185B650
420871: 	public bool IsEmpty() { }
420872: 
420873: 	// RVA: 0x185B660 Offset: 0x185B660 VA: 0x185B660
420874: 	public void ApplyTransformDelta(Vector3 positionDelta) { }
420875: 
420876: 	// RVA: 0x185B680 Offset: 0x185B680 VA: 0x185B680
---
422041: [NullableAttribute] // RVA: 0x983294 Offset: 0x983294 VA: 0x983294
422042: [NullableContextAttribute] // RVA: 0x983294 Offset: 0x983294 VA: 0x983294
422043: internal struct JsonPosition // TypeDefIndex: 6902
422044: {
422045: 	// Fields
422046: 	private static readonly char[] SpecialCharacters; // 0x0
422047: 	internal JsonContainerType Type; // 0x0
422048: 	internal int Position; // 0x4
422049: 	[NullableAttribute] // RVA: 0x9859F8 Offset: 0x9859F8 VA: 0x9859F8
422050: 	internal string PropertyName; // 0x8
422051: 	internal bool HasIndex; // 0x10
422052: 
422053: 	// Methods
422054: 
422055: 	// RVA: 0x138DFF8 Offset: 0x138DFF8 VA: 0x138DFF8
422056: 	public void .ctor(JsonContainerType type) { }
422057: 
422058: 	// RVA: 0x138E090 Offset: 0x138E090 VA: 0x138E090
422059: 	internal int CalculateLength() { }
422060: 
422061: 	[NullableContextAttribute] // RVA: 0x989054 Offset: 0x989054 VA: 0x989054
422062: 	// RVA: 0x138E130 Offset: 0x138E130 VA: 0x138E130
422063: 	internal void WriteTo(StringBuilder sb, ref StringWriter writer, ref char[] buffer) { }
422064: 
422065: 	// RVA: 0x138E080 Offset: 0x138E080 VA: 0x138E080
422066: 	internal static bool TypeHasIndex(JsonContainerType type) { }
422067: 
422068: 	// RVA: 0x138E360 Offset: 0x138E360 VA: 0x138E360
422069: 	internal static string BuildPath(List<JsonPosition> positions, Nullable<JsonPosition> currentPosition) { }
422070: 
422071: 	// RVA: 0x138E600 Offset: 0x138E600 VA: 0x138E600
422072: 	internal static string FormatMessage(IJsonLineInfo lineInfo, string path, string message) { }
---
434536: 
434537: // Namespace: XXE
434538: public struct LodCommonTransformParam // TypeDefIndex: 7183
434539: {
434540: 	// Fields
434541: 	public Transform parent; // 0x0
434542: 	public Vector3 pos; // 0x8
434543: 	public Quaternion rotation; // 0x14
434544: 	public Vector3 scale; // 0x24
434545: }
434546: 
434547: // Namespace: 
434548: public class IEffectLodGroup.Flag // TypeDefIndex: 7184
434549: {
434550: 	// Fields
434551: 	public const uint IsLoop = 1;
434552: 	public const uint FixedRotation = 4;
434553: 
434554: 	// Methods
434555: 
434556: 	// RVA: 0x255FAF0 Offset: 0x255FAF0 VA: 0x255FAF0
434557: 	public void .ctor() { }
434558: }
434559: 
434560: // Namespace: 
434561: public struct IEffectLodGroup.Param // TypeDefIndex: 7185
434562: {
434563: 	// Fields
434564: 	public string pathBase; // 0x0
434565: 	public uint flag; // 0x8
434566: 	public int layer; // 0xC
434567: 	public float speed; // 0x10
---
461538: // Namespace: 
461539: [CompilerGeneratedAttribute] // RVA: 0x9E5A1C Offset: 0x9E5A1C VA: 0x9E5A1C
461540: private sealed class DOTweenComponent.<WaitForPosition>d__18 : IEnumerator<object>, IDisposable, IEnumerator // TypeDefIndex: 7964
461541: {
461542: 	// Fields
461543: 	private int <>1__state; // 0x10
461544: 	private object <>2__current; // 0x18
461545: 	public Tween t; // 0x20
461546: 	public float position; // 0x28
461547: 
461548: 	// Properties
461549: 	private object System.Collections.Generic.IEnumerator<System.Object>.Current { get; }
461550: 	private object System.Collections.IEnumerator.Current { get; }
461551: 
461552: 	// Methods
461553: 
461554: 	[DebuggerHiddenAttribute] // RVA: 0x9E691C Offset: 0x9E691C VA: 0x9E691C
461555: 	// RVA: 0x22DD4FC Offset: 0x22DD4FC VA: 0x22DD4FC
461556: 	public void .ctor(int <>1__state) { }
461557: 
461558: 	[DebuggerHiddenAttribute] // RVA: 0x9E692C Offset: 0x9E692C VA: 0x9E692C
461559: 	// RVA: 0x22DD528 Offset: 0x22DD528 VA: 0x22DD528 Slot: 5
461560: 	private void System.IDisposable.Dispose() { }
461561: 
461562: 	// RVA: 0x22DD52C Offset: 0x22DD52C VA: 0x22DD52C Slot: 6
461563: 	private bool MoveNext() { }
461564: 
461565: 	[DebuggerHiddenAttribute] // RVA: 0x9E693C Offset: 0x9E693C VA: 0x9E693C
461566: 	// RVA: 0x22DD598 Offset: 0x22DD598 VA: 0x22DD598 Slot: 4
461567: 	private object System.Collections.Generic.IEnumerator<System.Object>.get_Current() { }
461568: 
461569: 	[DebuggerHiddenAttribute] // RVA: 0x9E694C Offset: 0x9E694C VA: 0x9E694C
---
463228: 
463229: // Namespace: ICSharpCode.SharpZipLib.Encryption
463230: internal class PkzipClassicEncryptCryptoTransform : PkzipClassicCryptoBase, ICryptoTransform, IDisposable // TypeDefIndex: 8003
463231: {
463232: 	// Properties
463233: 	public int InputBlockSize { get; }
463234: 	public int OutputBlockSize { get; }
463235: 	public bool CanTransformMultipleBlocks { get; }
463236: 
463237: 	// Methods
463238: 
463239: 	// RVA: 0x253EFF8 Offset: 0x253EFF8 VA: 0x253EFF8
463240: 	internal void .ctor(byte[] keyBlock) { }
463241: 
463242: 	// RVA: 0x253F028 Offset: 0x253F028 VA: 0x253F028 Slot: 8
463243: 	public byte[] TransformFinalBlock(byte[] inputBuffer, int inputOffset, int inputCount) { }
463244: 
463245: 	// RVA: 0x253F0B8 Offset: 0x253F0B8 VA: 0x253F0B8 Slot: 7
463246: 	public int TransformBlock(byte[] inputBuffer, int inputOffset, int inputCount, byte[] outputBuffer, int outputOffset) { }
463247: 
463248: 	// RVA: 0x253F194 Offset: 0x253F194 VA: 0x253F194 Slot: 4
463249: 	public int get_InputBlockSize() { }
463250: 
463251: 	// RVA: 0x253F19C Offset: 0x253F19C VA: 0x253F19C Slot: 5
463252: 	public int get_OutputBlockSize() { }
463253: 
463254: 	// RVA: 0x253F1A4 Offset: 0x253F1A4 VA: 0x253F1A4 Slot: 6
463255: 	public bool get_CanTransformMultipleBlocks() { }
463256: 
463257: 	// RVA: 0x253F1AC Offset: 0x253F1AC VA: 0x253F1AC Slot: 9
463258: 	public void Dispose() { }
463259: }
---
463260: 
463261: // Namespace: ICSharpCode.SharpZipLib.Encryption
463262: internal class PkzipClassicDecryptCryptoTransform : PkzipClassicCryptoBase, ICryptoTransform, IDisposable // TypeDefIndex: 8004
463263: {
463264: 	// Properties
463265: 	public int InputBlockSize { get; }
463266: 	public int OutputBlockSize { get; }
463267: 	public bool CanTransformMultipleBlocks { get; }
463268: 
463269: 	// Methods
463270: 
463271: 	// RVA: 0x253EE44 Offset: 0x253EE44 VA: 0x253EE44
463272: 	internal void .ctor(byte[] keyBlock) { }
463273: 
463274: 	// RVA: 0x253EE74 Offset: 0x253EE74 VA: 0x253EE74 Slot: 8
463275: 	public byte[] TransformFinalBlock(byte[] inputBuffer, int inputOffset, int inputCount) { }
463276: 
463277: 	// RVA: 0x253EF04 Offset: 0x253EF04 VA: 0x253EF04 Slot: 7
463278: 	public int TransformBlock(byte[] inputBuffer, int inputOffset, int inputCount, byte[] outputBuffer, int outputOffset) { }
463279: 
463280: 	// RVA: 0x253EFDC Offset: 0x253EFDC VA: 0x253EFDC Slot: 4
463281: 	public int get_InputBlockSize() { }
463282: 
463283: 	// RVA: 0x253EFE4 Offset: 0x253EFE4 VA: 0x253EFE4 Slot: 5
463284: 	public int get_OutputBlockSize() { }
463285: 
463286: 	// RVA: 0x253EFEC Offset: 0x253EFEC VA: 0x253EFEC Slot: 6
463287: 	public bool get_CanTransformMultipleBlocks() { }
463288: 
463289: 	// RVA: 0x253EFF4 Offset: 0x253EFF4 VA: 0x253EFF4 Slot: 9
463290: 	public void Dispose() { }
463291: }
---
479058: 
479059: // Namespace: SpOctree
479060: public class Position // TypeDefIndex: 8394
479061: {
479062: 	// Fields
479063: 	public static readonly Position Default; // 0x0
479064: 	[CompilerGeneratedAttribute] // RVA: 0x99A140 Offset: 0x99A140 VA: 0x99A140
479065: 	private int <X>k__BackingField; // 0x10
479066: 	[CompilerGeneratedAttribute] // RVA: 0x99A150 Offset: 0x99A150 VA: 0x99A150
479067: 	private int <Y>k__BackingField; // 0x14
479068: 	[CompilerGeneratedAttribute] // RVA: 0x99A160 Offset: 0x99A160 VA: 0x99A160
479069: 	private int <Z>k__BackingField; // 0x18
479070: 
479071: 	// Properties
479072: 	public int X { get; set; }
479073: 	public int Y { get; set; }
479074: 	public int Z { get; set; }
479075: 
479076: 	// Methods
479077: 
479078: 	[CompilerGeneratedAttribute] // RVA: 0x99C77C Offset: 0x99C77C VA: 0x99C77C
479079: 	// RVA: 0x15901C0 Offset: 0x15901C0 VA: 0x15901C0
479080: 	public int get_X() { }
479081: 
479082: 	[CompilerGeneratedAttribute] // RVA: 0x99C78C Offset: 0x99C78C VA: 0x99C78C
479083: 	// RVA: 0x15901C8 Offset: 0x15901C8 VA: 0x15901C8
479084: 	public void set_X(int value) { }
479085: 
479086: 	[CompilerGeneratedAttribute] // RVA: 0x99C79C Offset: 0x99C79C VA: 0x99C79C
479087: 	// RVA: 0x15901D0 Offset: 0x15901D0 VA: 0x15901D0
479088: 	public int get_Y() { }
479089: 
---
483151: 
483152: // Namespace: 
483153: public class MakeupEffect.MakeUpDataTransform : MakeupEffect.MakeUpDataBase // TypeDefIndex: 8477
483154: {
483155: 	// Fields
483156: 	public Rect centerPosLimit; // 0x38
483157: 	public float scaleMin; // 0x48
483158: 	public bool enableRotate; // 0x4C
483159: 	public float posXPercent; // 0x50
483160: 	public float posYPercent; // 0x54
483161: 	public float rotatePercent; // 0x58
483162: 	public float scalePercent; // 0x5C
483163: 
483164: 	// Methods
483165: 
483166: 	// RVA: 0x182F8C0 Offset: 0x182F8C0 VA: 0x182F8C0
483167: 	public void .ctor() { }
483168: }
483169: 
483170: // Namespace: 
483171: public class MakeupEffect.SparkleData // TypeDefIndex: 8478
483172: {
483173: 	// Fields
483174: 	public Texture2D mask; // 0x10
483175: 	public float channelR; // 0x18
483176: 	public float channelG; // 0x1C
483177: 	public float channelB; // 0x20
483178: 	public float faceTattoo; // 0x24
483179: 	public Texture2D tex; // 0x28
483180: 	public float tilling; // 0x30
483181: 	public Color color; // 0x34
483182: 	public float smoothness; // 0x44
---
489467: [ObfuscationAttribute] // RVA: 0x999688 Offset: 0x999688 VA: 0x999688
489468: [DisplayNameAttribute] // RVA: 0x999688 Offset: 0x999688 VA: 0x999688
489469: internal class GOEActMove : GOEActComponent // TypeDefIndex: 8582
489470: {
489471: 	// Fields
489472: 	private GOEEntityMoveToDirect mMoveCtrl; // 0x48
489473: 	private float m_Speed; // 0x50
489474: 	private float m_MoveTime; // 0x54
489475: 	private float m_Angle; // 0x58
489476: 	private int memoizedSerializedSize; // 0x5C
489477: 
489478: 	// Properties
489479: 	public override ActType ActType { get; }
489480: 	[DisplayNameAttribute] // RVA: 0x9A0374 Offset: 0x9A0374 VA: 0x9A0374
489481: 	public float Speed { get; set; }
489482: 	[DisplayNameAttribute] // RVA: 0x9A03AC Offset: 0x9A03AC VA: 0x9A03AC
489483: 	public float MoveTime { get; set; }
489484: 	[DisplayNameAttribute] // RVA: 0x9A03E4 Offset: 0x9A03E4 VA: 0x9A03E4
489485: 	public float Angle { get; set; }
489486: 	[JsonFieldAttribute] // RVA: 0x9A041C Offset: 0x9A041C VA: 0x9A041C
489487: 	public bool IsInitialized { get; }
489488: 	[JsonFieldAttribute] // RVA: 0x9A0430 Offset: 0x9A0430 VA: 0x9A0430
489489: 	public int SerializedSize { get; }
489490: 
489491: 	// Methods
489492: 
489493: 	// RVA: 0x1E52FF4 Offset: 0x1E52FF4 VA: 0x1E52FF4 Slot: 13
489494: 	public override ActType get_ActType() { }
489495: 
489496: 	// RVA: 0x1E52FFC Offset: 0x1E52FFC VA: 0x1E52FFC
489497: 	public float get_Speed() { }
489498: 
---
489553: [ObfuscationAttribute] // RVA: 0x9996F4 Offset: 0x9996F4 VA: 0x9996F4
489554: [ActTypeNameAttribute] // RVA: 0x9996F4 Offset: 0x9996F4 VA: 0x9996F4
489555: internal class GOEActMoveStep : GOEActComponent // TypeDefIndex: 8583
489556: {
489557: 	// Fields
489558: 	private float m_MoveTime; // 0x48
489559: 	private float m_MoveSpeed; // 0x4C
489560: 	private float m_MotionInvalidRange; // 0x50
489561: 	private bool m_IsLeftMove; // 0x54
489562: 	private bool m_IsWriteDir; // 0x55
489563: 	private bool m_IsReadDir; // 0x56
489564: 	private bool m_IsEnableStartCamera; // 0x57
489565: 	private bool m_IsEnableEndCamera; // 0x58
489566: 	private bool m_IsStartMove; // 0x59
489567: 	private Vector3 m_TargetPos; // 0x5C
489568: 	private Vector3 m_TargetDir; // 0x68
489569: 	private float m_MoveTimer; // 0x74
489570: 	private Vector3 m_InitPos; // 0x78
489571: 	private const float MOVE_SYNC_DELTA = 0.25;
489572: 	private float m_SyncTimer; // 0x84
489573: 	private int memoizedSerializedSize; // 0x88
489574: 
489575: 	// Properties
489576: 	public override ActType ActType { get; }
489577: 	[DisplayNameAttribute] // RVA: 0x9A0444 Offset: 0x9A0444 VA: 0x9A0444
489578: 	public float MoveTime { get; set; }
489579: 	[DisplayNameAttribute] // RVA: 0x9A047C Offset: 0x9A047C VA: 0x9A047C
489580: 	public float MoveSpeed { get; set; }
489581: 	[DisplayNameAttribute] // RVA: 0x9A04B4 Offset: 0x9A04B4 VA: 0x9A04B4
489582: 	public float MotionInvalidRange { get; set; }
489583: 	[DisplayNameAttribute] // RVA: 0x9A04EC Offset: 0x9A04EC VA: 0x9A04EC
489584: 	public bool IsLeftMove { get; set; }
---
491754: 
491755: // Namespace: GOEngine.Implement
491756: internal class GOEEntityEffectMove : GOEEntityComponent // TypeDefIndex: 8603
491757: {
491758: 	// Fields
491759: 	private EffectHandle mEffectHandle; // 0x28
491760: 	private float mCurTime; // 0x38
491761: 	internal string EffectName; // 0x40
491762: 	internal int Layer; // 0x48
491763: 	internal float Duration; // 0x4C
491764: 	internal float DestroyDelay; // 0x50
491765: 	internal Vector3 StartPos; // 0x54
491766: 	internal Vector3 MidPos; // 0x60
491767: 	internal Vector3 EndPos; // 0x6C
491768: 	private Vector3 mTempPos1; // 0x78
491769: 	private Vector3 mTempPos2; // 0x84
491770: 	private Vector3 mTempPos3; // 0x90
491771: 	internal Transform TargetTrans; // 0xA0
491772: 
491773: 	// Properties
491774: 	internal EffectHandle EffectHandle { get; }
491775: 
491776: 	// Methods
491777: 
491778: 	// RVA: 0x1D8884C Offset: 0x1D8884C VA: 0x1D8884C
491779: 	internal EffectHandle get_EffectHandle() { }
491780: 
491781: 	// RVA: 0x1D88858 Offset: 0x1D88858 VA: 0x1D88858
491782: 	internal void StartMove(GOEEntityAct entityAct, float timeScale = 1, bool rtMode = False) { }
491783: 
491784: 	// RVA: 0x1D889E8 Offset: 0x1D889E8 VA: 0x1D889E8
491785: 	private void ClearTrail(GameObject gameObject) { }
---
491811: 
491812: // Namespace: GOEngine.Implement
491813: internal class GOEEntityFollowTransform : GOEEntityComponent // TypeDefIndex: 8604
491814: {
491815: 	// Fields
491816: 	private float curTime; // 0x24
491817: 	[CompilerGeneratedAttribute] // RVA: 0x99B768 Offset: 0x99B768 VA: 0x99B768
491818: 	private float <MaxTime>k__BackingField; // 0x28
491819: 	[CompilerGeneratedAttribute] // RVA: 0x99B778 Offset: 0x99B778 VA: 0x99B778
491820: 	private Transform <Target>k__BackingField; // 0x30
491821: 
491822: 	// Properties
491823: 	internal float MaxTime { get; set; }
491824: 	internal Transform Target { get; set; }
491825: 
491826: 	// Methods
491827: 
491828: 	[CompilerGeneratedAttribute] // RVA: 0x99D534 Offset: 0x99D534 VA: 0x99D534
491829: 	// RVA: 0x1D891B8 Offset: 0x1D891B8 VA: 0x1D891B8
491830: 	internal float get_MaxTime() { }
491831: 
491832: 	[CompilerGeneratedAttribute] // RVA: 0x99D544 Offset: 0x99D544 VA: 0x99D544
491833: 	// RVA: 0x1D891C0 Offset: 0x1D891C0 VA: 0x1D891C0
491834: 	internal void set_MaxTime(float value) { }
491835: 
491836: 	[CompilerGeneratedAttribute] // RVA: 0x99D554 Offset: 0x99D554 VA: 0x99D554
491837: 	// RVA: 0x1D891C8 Offset: 0x1D891C8 VA: 0x1D891C8
491838: 	internal Transform get_Target() { }
491839: 
491840: 	[CompilerGeneratedAttribute] // RVA: 0x99D564 Offset: 0x99D564 VA: 0x99D564
491841: 	// RVA: 0x1D891D0 Offset: 0x1D891D0 VA: 0x1D891D0
491842: 	internal void set_Target(Transform value) { }
---
492094: 
492095: // Namespace: GOEngine.Implement
492096: public class GOEEntityJumpPoint : GOEEntityComponent, IGOEMoveComponent // TypeDefIndex: 8608
492097: {
492098: 	// Fields
492099: 	private List<AnimationCurve> mXCurves; // 0x28
492100: 	private List<AnimationCurve> mYCurves; // 0x30
492101: 	private List<AnimationCurve> mZCurves; // 0x38
492102: 	private float mPastTime; // 0x40
492103: 	private List<float> mTimes; // 0x48
492104: 	private int mCurJumpIndex; // 0x50
492105: 	private int mCurJumpPointSN; // 0x54
492106: 	private Action mOnLandAct; // 0x58
492107: 	private Action<int, int> mJumpPointIndexAct; // 0x60
492108: 	private Vector3 mTargetPos; // 0x68
492109: 	private Vector3 mTargetDirection; // 0x74
492110: 	private float mToards; // 0x80
492111: 	private Vector3 mMoveDirection; // 0x84
492112: 	private Vector3 mFaceDirection; // 0x90
492113: 
492114: 	// Properties
492115: 	public int JumpPointSN { get; }
492116: 	public Vector3 MoveDirection { get; set; }
492117: 	public Vector3 FaceDirection { get; set; }
492118: 	public GOEActorEntity MoveProxyActor { get; }
492119: 
492120: 	// Methods
492121: 
492122: 	// RVA: 0x1D8AFC0 Offset: 0x1D8AFC0 VA: 0x1D8AFC0
492123: 	public void .ctor() { }
492124: 
492125: 	// RVA: 0x1D8B03C Offset: 0x1D8B03C VA: 0x1D8B03C
---
492251: 
492252: // Namespace: 
492253: private enum GOEEntityMoveTo.EMoveInputMode // TypeDefIndex: 8610
492254: {
492255: 	// Fields
492256: 	public int value__; // 0x0
492257: 	public const GOEEntityMoveTo.EMoveInputMode None = 0;
492258: 	public const GOEEntityMoveTo.EMoveInputMode PathFinding = 1;
492259: 	public const GOEEntityMoveTo.EMoveInputMode RockMove = 2;
492260: 	public const GOEEntityMoveTo.EMoveInputMode SteepSurface = 3;
492261: }
492262: 
492263: // Namespace: GOEngine.Implement
492264: public class GOEEntityMoveTo : GOEEntityComponent, IGOEMoveComponent // TypeDefIndex: 8611
492265: {
492266: 	// Fields
492267: 	private GOEEntityMoveTo.EMoveInputMode mMoveInputMode; // 0x24
492268: 	private Vector3 mSteepNormal; // 0x28
492269: 	private Vector3 mSlideVelocity; // 0x34
492270: 	private readonly RaycastHit[] mGroundHits; // 0x40
492271: 	private const float GroundCheckDistance = 0.2;
492272: 	private const float InitialSlideSpeed = 3;
492273: 	private const float SlideGravityScale = 1;
492274: 	private const float MaxSlideSpeed = 12;
492275: 	private const float SlideDrag = 0.5;
492276: 	private float mCurDistance; // 0x48
492277: 	private bool mOvershoot; // 0x4C
492278: 	private int mCurnodeIndex; // 0x50
492279: 	private Vector3 mInitActorPos; // 0x54
492280: 	private List<Vector3> mPath; // 0x60
492281: 	private Vector3 mCurrentMoveTarget; // 0x68
492282: 	private Vector3 mMoveTarget; // 0x74
---
492262: 
492263: // Namespace: GOEngine.Implement
492264: public class GOEEntityMoveTo : GOEEntityComponent, IGOEMoveComponent // TypeDefIndex: 8611
492265: {
492266: 	// Fields
492267: 	private GOEEntityMoveTo.EMoveInputMode mMoveInputMode; // 0x24
492268: 	private Vector3 mSteepNormal; // 0x28
492269: 	private Vector3 mSlideVelocity; // 0x34
492270: 	private readonly RaycastHit[] mGroundHits; // 0x40
492271: 	private const float GroundCheckDistance = 0.2;
492272: 	private const float InitialSlideSpeed = 3;
492273: 	private const float SlideGravityScale = 1;
492274: 	private const float MaxSlideSpeed = 12;
492275: 	private const float SlideDrag = 0.5;
492276: 	private float mCurDistance; // 0x48
492277: 	private bool mOvershoot; // 0x4C
492278: 	private int mCurnodeIndex; // 0x50
492279: 	private Vector3 mInitActorPos; // 0x54
492280: 	private List<Vector3> mPath; // 0x60
492281: 	private Vector3 mCurrentMoveTarget; // 0x68
492282: 	private Vector3 mMoveTarget; // 0x74
492283: 	private static readonly float ARRIVAL_TOLERANCE; // 0x0
492284: 	private Vector3 mRockDir; // 0x80
492285: 	private bool mIsReachTarget; // 0x8C
492286: 	private bool mIsArriveTarget; // 0x8D
492287: 	private float mDistanceToTarget; // 0x90
492288: 	private float mReachDistance; // 0x94
492289: 	private const float _arriveTargetOffset = 0.1;
492290: 	private float mStraightForceSpeed; // 0x98
492291: 	private float mSpeedRatio; // 0x9C
492292: 	private float mSpeedRatioTime; // 0xA0
492293: 	private Vector3 mMoveDirection; // 0xA4
---
492520: 
492521: // Namespace: GOEngine.Implement
492522: internal class GOEEntityMoveToDirect : GOEEntityComponent // TypeDefIndex: 8612
492523: {
492524: 	// Fields
492525: 	private float mTime; // 0x24
492526: 	private float mCurTime; // 0x28
492527: 	private Vector3 mStartPos; // 0x2C
492528: 	private Vector3 mEndPos; // 0x38
492529: 
492530: 	// Methods
492531: 
492532: 	// RVA: 0x1D8F8C4 Offset: 0x1D8F8C4 VA: 0x1D8F8C4
492533: 	internal void Pause() { }
492534: 
492535: 	// RVA: 0x1D8F8D0 Offset: 0x1D8F8D0 VA: 0x1D8F8D0
492536: 	internal void Restart() { }
492537: 
492538: 	// RVA: 0x1D8F8DC Offset: 0x1D8F8DC VA: 0x1D8F8DC Slot: 5
492539: 	internal override void Update() { }
492540: 
492541: 	// RVA: 0x1D8FB3C Offset: 0x1D8FB3C VA: 0x1D8FB3C
492542: 	public void StartMove(Vector3 startPos, Vector3 endPos, float time) { }
492543: 
492544: 	// RVA: 0x1D8FB58 Offset: 0x1D8FB58 VA: 0x1D8FB58 Slot: 8
492545: 	internal override void OnDestroy() { }
492546: 
492547: 	// RVA: 0x1D8FB88 Offset: 0x1D8FB88 VA: 0x1D8FB88
492548: 	public void .ctor() { }
492549: }
492550: 
492551: // Namespace: 
---
492550: 
492551: // Namespace: 
492552: private struct GOEEntityMoveToSync.MoveSyncPacket : IComparable<GOEEntityMoveToSync.MoveSyncPacket>, IEquatable<GOEEntityMoveToSync.MoveSyncPacket> // TypeDefIndex: 8613
492553: {
492554: 	// Fields
492555: 	public readonly Vector3 Pos; // 0x0
492556: 	public readonly Vector3 Velocity; // 0xC
492557: 	public readonly Vector3 FaceDir; // 0x18
492558: 	public readonly int MoveType; // 0x24
492559: 	public readonly double Timestamp; // 0x28
492560: 	public readonly bool IsStop; // 0x30
492561: 	public readonly int PathId; // 0x34
492562: 	public readonly int Id; // 0x38
492563: 	private static int NextId; // 0x0
492564: 	public static readonly GOEEntityMoveToSync.MoveSyncPacket Null; // 0x8
492565: 
492566: 	// Methods
492567: 
492568: 	// RVA: 0x182D74C Offset: 0x182D74C VA: 0x182D74C
492569: 	public void .ctor(Vector3 pos, Vector3 velocity, Vector3 faceDir, int moveType, double timestamp, bool isStop, int pathId) { }
492570: 
492571: 	// RVA: 0x182D84C Offset: 0x182D84C VA: 0x182D84C
492572: 	private void .ctor(double timestamp) { }
492573: 
492574: 	// RVA: 0x182D870 Offset: 0x182D870 VA: 0x182D870 Slot: 4
492575: 	public int CompareTo(GOEEntityMoveToSync.MoveSyncPacket other) { }
492576: 
492577: 	// RVA: 0x182D8D0 Offset: 0x182D8D0 VA: 0x182D8D0 Slot: 5
492578: 	public bool Equals(GOEEntityMoveToSync.MoveSyncPacket other) { }
492579: 
492580: 	// RVA: 0x182D8E4 Offset: 0x182D8E4 VA: 0x182D8E4 Slot: 0
492581: 	public override bool Equals(object obj) { }
---
492598: 
492599: // Namespace: 
492600: private class GOEEntityMoveToSync.MoveSyncPacketBuffer // TypeDefIndex: 8614
492601: {
492602: 	// Fields
492603: 	private SortedSet<GOEEntityMoveToSync.MoveSyncPacket> mQueue; // 0x10
492604: 
492605: 	// Properties
492606: 	public int Count { get; }
492607: 
492608: 	// Methods
492609: 
492610: 	// RVA: 0x182DA48 Offset: 0x182DA48 VA: 0x182DA48
492611: 	public void Enqueue(GOEEntityMoveToSync.MoveSyncPacket item) { }
492612: 
492613: 	// RVA: 0x182DAD8 Offset: 0x182DAD8 VA: 0x182DAD8
492614: 	public bool TryPeekFirst(out GOEEntityMoveToSync.MoveSyncPacket item) { }
492615: 
492616: 	// RVA: 0x182DBE4 Offset: 0x182DBE4 VA: 0x182DBE4
492617: 	public bool TryGetFloor(double timestamp, out GOEEntityMoveToSync.MoveSyncPacket item) { }
492618: 
492619: 	// RVA: 0x182DE30 Offset: 0x182DE30 VA: 0x182DE30
492620: 	public bool TryPeekLast(out GOEEntityMoveToSync.MoveSyncPacket item) { }
492621: 
492622: 	// RVA: 0x182DF3C Offset: 0x182DF3C VA: 0x182DF3C
492623: 	public bool TryDequeue(out GOEEntityMoveToSync.MoveSyncPacket item) { }
492624: 
492625: 	// RVA: 0x182DFE8 Offset: 0x182DFE8 VA: 0x182DFE8
492626: 	public void Clear() { }
492627: 
492628: 	// RVA: 0x182E00C Offset: 0x182E00C VA: 0x182E00C
492629: 	public int get_Count() { }
---
492634: 
492635: // Namespace: GOEngine.Implement
492636: public class GOEEntityMoveToSync : GOEEntityComponent // TypeDefIndex: 8615
492637: {
492638: 	// Fields
492639: 	private bool mIsMoving; // 0x21
492640: 	private bool mIsJumpAction; // 0x22
492641: 	private bool mIsYuKong; // 0x23
492642: 	private bool mIsMoveAirborne; // 0x24
492643: 	private int mAirborneSeq; // 0x28
492644: 	private Vector3 mLogicPos; // 0x2C
492645: 	private double mLastUpdateLogicPosTime; // 0x38
492646: 	private double mLastUpdateRenderPosTime; // 0x40
492647: 	private double mLastDequeuePacketTime; // 0x48
492648: 	private double mLastDequeueMovePacketTime; // 0x50
492649: 	private double mLastPacketTimestamp; // 0x58
492650: 	private double mPlaybackSpeed; // 0x60
492651: 	private Nullable<Vector3> mFaceDirection; // 0x68
492652: 	private float mCorrectionTime; // 0x78
492653: 	private float mCorrectionDuration; // 0x7C
492654: 	private Vector3 mCorrectionTarget; // 0x80
492655: 	private Action mOnCorrectionFinished; // 0x90
492656: 	private GOEEntityMoveToSync.MoveSyncPacket mPacket; // 0x98
492657: 	private Nullable<float> mVerticalVelocity; // 0xD8
492658: 	private Action mNextFrameAction; // 0xE0
492659: 	private GOEEntityMoveToSync.MoveSyncPacketBuffer mBuffer; // 0xE8
492660: 	private double mNetworkDelayCompensation; // 0xF0
492661: 	private float mStopDistanceTolerance; // 0xF8
492662: 	private float mStopHightTolerance; // 0xFC
492663: 	private const float StopDistanceToleranceMin = 0.25;
492664: 	private const float StopDistanceToleranceMax = 1.25;
492665: 	private const float StopHeightToleranceMin = 0.05;
---
492883: 
492884: // Namespace: GOEngine.Implement
492885: public class GOEEntityQingGong : GOEEntityComponent, IGOEMoveComponent // TypeDefIndex: 8618
492886: {
492887: 	// Fields
492888: 	private static readonly float SYNC_TIME; // 0x0
492889: 	private static readonly float SYNC_DIR_TIME; // 0x4
492890: 	private static readonly float STICK_TIME; // 0x8
492891: 	private QingGongInfo mCurQingGongInfo; // 0x28
492892: 	private QingGongInfo mNextQingGongInfo; // 0x30
492893: 	private Vector3 mHMoveDir; // 0x38
492894: 	private Vector3 mFaceDir; // 0x44
492895: 	private float mCurHMoveSpeed; // 0x50
492896: 	private float mCurVMoveSpeed; // 0x54
492897: 	private float mQingGongTimer; // 0x58
492898: 	private float mQingGongDuration; // 0x5C
492899: 	private GOEEntityQingGong.QingGongStatus mCurStatus; // 0x60
492900: 	private Tuple<float, float> mHMoveSpeedTime; // 0x68
492901: 	private Tuple<float, float> mGravityTime; // 0x70
492902: 	private float mGravity; // 0x78
492903: 	private float mDefaultGravity; // 0x7C
492904: 	private Action<float> mFinishAct; // 0x80
492905: 	private Action<int> mOnQingGong; // 0x88
492906: 	private float mMaxVSpeed; // 0x90
492907: 	private float mPlayNextSFTime; // 0x94
492908: 	private Vector3 mPrePos; // 0x98
492909: 	private float mStickTime; // 0xA4
492910: 	private float mSyncPosTimer; // 0xA8
492911: 	private float mLastSyncDirTime; // 0xAC
492912: 	private const float FALL_OFFSET = 1;
492913: 	private float mSimulateHMoveSpeed; // 0xB0
492914: 	private float mSimulateHMoveSpeedLimit; // 0xB4
---
493021: 
493022: // Namespace: GOEngine.Implement
493023: public class GOEEntityQingGongSync : GOEEntityComponent, IGOEMoveComponent // TypeDefIndex: 8619
493024: {
493025: 	// Fields
493026: 	private static readonly float MAX_SYNC_INTERVAL; // 0x0
493027: 	private static readonly float SYNC_TIME_DELTA; // 0x4
493028: 	private static readonly float LAND_DISTANCE; // 0x8
493029: 	private QingGongInfo mCurQingGongInfo; // 0x28
493030: 	private Vector3 mTargetPos; // 0x30
493031: 	private Action<float> mFinishAct; // 0x40
493032: 	private bool mIsStartSync; // 0x48
493033: 	private float mLastSyncTime; // 0x4C
493034: 	private float mSyncDelta; // 0x50
493035: 	private Vector3 mHMoveDir; // 0x54
493036: 	private Vector3 mFaceDir; // 0x60
493037: 	private float mLandSpeed; // 0x6C
493038: 	private bool mIsLanding; // 0x70
493039: 	private float mSyncPosTimer; // 0x74
493040: 
493041: 	// Properties
493042: 	public bool IsQingGong { get; }
493043: 	public Vector3 MoveDirection { get; set; }
493044: 	public Vector3 FaceDirection { get; set; }
493045: 	public GOEActorEntity MoveProxyActor { get; }
493046: 	internal GOEActorEntity mActor { get; }
493047: 
493048: 	// Methods
493049: 
493050: 	// RVA: 0x17D4D50 Offset: 0x17D4D50 VA: 0x17D4D50
493051: 	public void .ctor() { }
493052: 
---
493098: 
493099: // Namespace: GOEngine.Implement
493100: internal class GOEEntityRotateTo : GOEEntityComponent, IGOEMoveComponent // TypeDefIndex: 8620
493101: {
493102: 	// Fields
493103: 	private static readonly float SYNC_DIR_DELTA; // 0x0
493104: 	private Vector3 mLastSendDir; // 0x24
493105: 	private float mSyncTimer; // 0x30
493106: 	private float mRotateSpeed; // 0x34
493107: 	private Vector3 mTargetDir; // 0x38
493108: 	private bool mIsRotate; // 0x44
493109: 	private float mRotateTimer; // 0x48
493110: 	private Vector3 mMoveDir; // 0x4C
493111: 	private Vector3 mFaceDir; // 0x58
493112: 
493113: 	// Properties
493114: 	public Vector3 MoveDirection { get; set; }
493115: 	public Vector3 FaceDirection { get; set; }
493116: 	public GOEActorEntity MoveProxyActor { get; }
493117: 	private Vector3 CurDir { get; }
493118: 
493119: 	// Methods
493120: 
493121: 	// RVA: 0x17D58AC Offset: 0x17D58AC VA: 0x17D58AC Slot: 14
493122: 	public Vector3 get_MoveDirection() { }
493123: 
493124: 	// RVA: 0x17D58B8 Offset: 0x17D58B8 VA: 0x17D58B8
493125: 	public void set_MoveDirection(Vector3 value) { }
493126: 
493127: 	// RVA: 0x17D58C8 Offset: 0x17D58C8 VA: 0x17D58C8 Slot: 15
493128: 	public Vector3 get_FaceDirection() { }
493129: 
---
510084: 
510085: // Namespace: System.Net.Http.Headers
510086: public class ContentDispositionHeaderValue : ICloneable // TypeDefIndex: 8976
510087: {
510088: 	// Fields
510089: 	private string dispositionType; // 0x10
510090: 	private List<NameValueHeaderValue> parameters; // 0x18
510091: 
510092: 	// Properties
510093: 	public ICollection<NameValueHeaderValue> Parameters { get; }
510094: 
510095: 	// Methods
510096: 
510097: 	// RVA: 0x12A589C Offset: 0x12A589C VA: 0x12A589C
510098: 	private void .ctor() { }
510099: 
510100: 	// RVA: 0x12A58A4 Offset: 0x12A58A4 VA: 0x12A58A4
510101: 	protected void .ctor(ContentDispositionHeaderValue source) { }
510102: 
510103: 	// RVA: 0x12A5AE0 Offset: 0x12A5AE0 VA: 0x12A5AE0
510104: 	public ICollection<NameValueHeaderValue> get_Parameters() { }
510105: 
510106: 	// RVA: 0x12A5B9C Offset: 0x12A5B9C VA: 0x12A5B9C Slot: 4
510107: 	private object System.ICloneable.Clone() { }
510108: 
510109: 	// RVA: 0x12A5BF8 Offset: 0x12A5BF8 VA: 0x12A5BF8 Slot: 0
510110: 	public override bool Equals(object obj) { }
510111: 
510112: 	// RVA: 0x12A5CD0 Offset: 0x12A5CD0 VA: 0x12A5CD0 Slot: 2
510113: 	public override int GetHashCode() { }
510114: 
510115: 	// RVA: 0x12A5D50 Offset: 0x12A5D50 VA: 0x12A5D50 Slot: 3
---
512740: 
512741: // Namespace: 
512742: public enum TMP_Compatibility.AnchorPositions // TypeDefIndex: 9044
512743: {
512744: 	// Fields
512745: 	public int value__; // 0x0
512746: 	public const TMP_Compatibility.AnchorPositions TopLeft = 0;
512747: 	public const TMP_Compatibility.AnchorPositions Top = 1;
512748: 	public const TMP_Compatibility.AnchorPositions TopRight = 2;
512749: 	public const TMP_Compatibility.AnchorPositions Left = 3;
512750: 	public const TMP_Compatibility.AnchorPositions Center = 4;
512751: 	public const TMP_Compatibility.AnchorPositions Right = 5;
512752: 	public const TMP_Compatibility.AnchorPositions BottomLeft = 6;
512753: 	public const TMP_Compatibility.AnchorPositions Bottom = 7;
512754: 	public const TMP_Compatibility.AnchorPositions BottomRight = 8;
512755: 	public const TMP_Compatibility.AnchorPositions BaseLine = 9;
512756: 	public const TMP_Compatibility.AnchorPositions None = 10;
512757: }
512758: 
512759: // Namespace: TMPro
512760: public static class TMP_Compatibility // TypeDefIndex: 9045
512761: {
512762: 	// Methods
512763: 
512764: 	// RVA: 0x105FE84 Offset: 0x105FE84 VA: 0x105FE84
512765: 	public static TextAlignmentOptions ConvertTextAlignmentEnumValues(TextAlignmentOptions oldValue) { }
512766: }
512767: 
512768: // Namespace: TMPro
512769: internal interface ITweenValue // TypeDefIndex: 9046
512770: {
512771: 	// Properties
---
519944: 
519945: // Namespace: TMPro
519946: public enum CaretPosition // TypeDefIndex: 9163
519947: {
519948: 	// Fields
519949: 	public int value__; // 0x0
519950: 	public const CaretPosition None = 0;
519951: 	public const CaretPosition Left = 1;
519952: 	public const CaretPosition Right = 2;
519953: }
519954: 
519955: // Namespace: TMPro
519956: public struct CaretInfo // TypeDefIndex: 9164
519957: {
519958: 	// Fields
519959: 	public int index; // 0x0
519960: 	public CaretPosition position; // 0x4
519961: 
519962: 	// Methods
519963: 
519964: 	// RVA: 0x105A728 Offset: 0x105A728 VA: 0x105A728
519965: 	public void .ctor(int index, CaretPosition position) { }
519966: }
519967: 
519968: // Namespace: 
519969: private struct TMP_TextUtilities.LineSegment // TypeDefIndex: 9165
519970: {
519971: 	// Fields
519972: 	public Vector3 Point1; // 0x0
519973: 	public Vector3 Point2; // 0xC
519974: 
519975: 	// Methods
---
520194: 
520195: // Namespace: TMPro
520196: public enum Compute_DistanceTransform_EventTypes // TypeDefIndex: 9169
520197: {
520198: 	// Fields
520199: 	public int value__; // 0x0
520200: 	public const Compute_DistanceTransform_EventTypes Processing = 0;
520201: 	public const Compute_DistanceTransform_EventTypes Completed = 1;
520202: }
520203: 
520204: // Namespace: TMPro
520205: public static class TMPro_EventManager // TypeDefIndex: 9170
520206: {
520207: 	// Fields
520208: 	public static readonly FastAction<object, Compute_DT_EventArgs> COMPUTE_DT_EVENT; // 0x0
520209: 	public static readonly FastAction<bool, Material> MATERIAL_PROPERTY_EVENT; // 0x8
520210: 	public static readonly FastAction<bool, Object> FONT_PROPERTY_EVENT; // 0x10
520211: 	public static readonly FastAction<bool, Object> SPRITE_ASSET_PROPERTY_EVENT; // 0x18
520212: 	public static readonly FastAction<bool, Object> TEXTMESHPRO_PROPERTY_EVENT; // 0x20
520213: 	public static readonly FastAction<GameObject, Material, Material> DRAG_AND_DROP_MATERIAL_EVENT; // 0x28
520214: 	public static readonly FastAction<bool> TEXT_STYLE_PROPERTY_EVENT; // 0x30
520215: 	public static readonly FastAction<Object> COLOR_GRADIENT_PROPERTY_EVENT; // 0x38
520216: 	public static readonly FastAction TMP_SETTINGS_PROPERTY_EVENT; // 0x40
520217: 	public static readonly FastAction RESOURCE_LOAD_EVENT; // 0x48
520218: 	public static readonly FastAction<bool, Object> TEXTMESHPRO_UGUI_PROPERTY_EVENT; // 0x50
520219: 	public static readonly FastAction<Object> TEXT_CHANGED_EVENT; // 0x58
520220: 
520221: 	// Methods
520222: 
520223: 	// RVA: 0x1118064 Offset: 0x1118064 VA: 0x1118064
520224: 	public static void ON_MATERIAL_PROPERTY_CHANGED(bool isChanged, Material mat) { }
520225: 
---
529918: // Namespace: 
529919: [Serializable]
529920: public class CharMakeUpTest.MakeUpDataTransform : CharMakeUpTest.MakeUpDataBase // TypeDefIndex: 9442
529921: {
529922: 	// Fields
529923: 	public Rect centerPosLimit; // 0x38
529924: 	[RangeAttribute] // RVA: 0x95D6E0 Offset: 0x95D6E0 VA: 0x95D6E0
529925: 	public float scaleMin; // 0x48
529926: 	[RangeAttribute] // RVA: 0x95D6FC Offset: 0x95D6FC VA: 0x95D6FC
529927: 	public float posXPercent; // 0x4C
529928: 	[RangeAttribute] // RVA: 0x95D714 Offset: 0x95D714 VA: 0x95D714
529929: 	public float posYPercent; // 0x50
529930: 	[RangeAttribute] // RVA: 0x95D72C Offset: 0x95D72C VA: 0x95D72C
529931: 	public float rotatePercent; // 0x54
529932: 	[RangeAttribute] // RVA: 0x95D744 Offset: 0x95D744 VA: 0x95D744
529933: 	public float scalePercent; // 0x58
529934: 
529935: 	// Methods
529936: 
529937: 	// RVA: 0xEE7BB8 Offset: 0xEE7BB8 VA: 0xEE7BB8
529938: 	public void .ctor() { }
529939: }
529940: 
529941: // Namespace: 
529942: [Serializable]
529943: public class CharMakeUpTest.SparkleData // TypeDefIndex: 9443
529944: {
529945: 	// Fields
529946: 	public Texture2D mask; // 0x10
529947: 	[RangeAttribute] // RVA: 0x95D75C Offset: 0x95D75C VA: 0x95D75C
529948: 	public float channelR; // 0x18
529949: 	[RangeAttribute] // RVA: 0x95D774 Offset: 0x95D774 VA: 0x95D774
---
530564: 
530565: // Namespace: 
530566: public struct IActorLODGroup.LodActorTransformParam // TypeDefIndex: 9464
530567: {
530568: 	// Fields
530569: 	public IEntity entity; // 0x0
530570: }
530571: 
530572: // Namespace: 
530573: public struct IActorLODGroup.Param // TypeDefIndex: 9465
530574: {
530575: 	// Fields
530576: 	public string pathBase; // 0x0
530577: 	public uint flag; // 0x8
530578: 	public Vector4 lodDistance; // 0xC
530579: 	public int lodCount; // 0x1C
530580: 	public int minLod; // 0x20
530581: 	public float lodBias; // 0x24
530582: 	public IActorLODGroup.LodActorTransformParam transform; // 0x28
530583: }
530584: 
530585: // Namespace: 
530586: public interface IActorLODGroup // TypeDefIndex: 9466
530587: {
530588: 	// Methods
530589: 
530590: 	// RVA: -1 Offset: -1 Slot: 0
530591: 	public abstract bool Init(ref IActorLODGroup.Param param);
530592: 
530593: 	// RVA: -1 Offset: -1 Slot: 1
530594: 	public abstract void Destory();
530595: 
---
534556: 
534557: // Namespace: 
534558: public sealed class EasyJoystick.JoystickMoveStartHandler : MulticastDelegate // TypeDefIndex: 9590
534559: {
534560: 	// Methods
534561: 
534562: 	// RVA: 0xEEA8E0 Offset: 0xEEA8E0 VA: 0xEEA8E0
534563: 	public void .ctor(object object, IntPtr method) { }
534564: 
534565: 	// RVA: 0xEEA8F0 Offset: 0xEEA8F0 VA: 0xEEA8F0 Slot: 13
534566: 	public virtual void Invoke(MovingJoystick move) { }
534567: 
534568: 	// RVA: 0xEEAC64 Offset: 0xEEAC64 VA: 0xEEAC64 Slot: 14
534569: 	public virtual IAsyncResult BeginInvoke(MovingJoystick move, AsyncCallback callback, object object) { }
534570: 
534571: 	// RVA: 0xEEAC88 Offset: 0xEEAC88 VA: 0xEEAC88 Slot: 15
534572: 	public virtual void EndInvoke(IAsyncResult result) { }
534573: }
534574: 
534575: // Namespace: 
534576: public sealed class EasyJoystick.JoystickMoveHandler : MulticastDelegate // TypeDefIndex: 9591
534577: {
534578: 	// Methods
534579: 
534580: 	// RVA: 0xEEA52C Offset: 0xEEA52C VA: 0xEEA52C
534581: 	public void .ctor(object object, IntPtr method) { }
534582: 
534583: 	// RVA: 0xEEA53C Offset: 0xEEA53C VA: 0xEEA53C Slot: 13
534584: 	public virtual void Invoke(MovingJoystick move) { }
534585: 
534586: 	// RVA: 0xEEA8B0 Offset: 0xEEA8B0 VA: 0xEEA8B0 Slot: 14
534587: 	public virtual IAsyncResult BeginInvoke(MovingJoystick move, AsyncCallback callback, object object) { }
---
534574: 
534575: // Namespace: 
534576: public sealed class EasyJoystick.JoystickMoveHandler : MulticastDelegate // TypeDefIndex: 9591
534577: {
534578: 	// Methods
534579: 
534580: 	// RVA: 0xEEA52C Offset: 0xEEA52C VA: 0xEEA52C
534581: 	public void .ctor(object object, IntPtr method) { }
534582: 
534583: 	// RVA: 0xEEA53C Offset: 0xEEA53C VA: 0xEEA53C Slot: 13
534584: 	public virtual void Invoke(MovingJoystick move) { }
534585: 
534586: 	// RVA: 0xEEA8B0 Offset: 0xEEA8B0 VA: 0xEEA8B0 Slot: 14
534587: 	public virtual IAsyncResult BeginInvoke(MovingJoystick move, AsyncCallback callback, object object) { }
534588: 
534589: 	// RVA: 0xEEA8D4 Offset: 0xEEA8D4 VA: 0xEEA8D4 Slot: 15
534590: 	public virtual void EndInvoke(IAsyncResult result) { }
534591: }
534592: 
534593: // Namespace: 
534594: public sealed class EasyJoystick.JoystickMoveEndHandler : MulticastDelegate // TypeDefIndex: 9592
534595: {
534596: 	// Methods
534597: 
534598: 	// RVA: 0xEEA178 Offset: 0xEEA178 VA: 0xEEA178
534599: 	public void .ctor(object object, IntPtr method) { }
534600: 
534601: 	// RVA: 0xEEA188 Offset: 0xEEA188 VA: 0xEEA188 Slot: 13
534602: 	public virtual void Invoke(MovingJoystick move) { }
534603: 
534604: 	// RVA: 0xEEA4FC Offset: 0xEEA4FC VA: 0xEEA4FC Slot: 14
534605: 	public virtual IAsyncResult BeginInvoke(MovingJoystick move, AsyncCallback callback, object object) { }
---
534592: 
534593: // Namespace: 
534594: public sealed class EasyJoystick.JoystickMoveEndHandler : MulticastDelegate // TypeDefIndex: 9592
534595: {
534596: 	// Methods
534597: 
534598: 	// RVA: 0xEEA178 Offset: 0xEEA178 VA: 0xEEA178
534599: 	public void .ctor(object object, IntPtr method) { }
534600: 
534601: 	// RVA: 0xEEA188 Offset: 0xEEA188 VA: 0xEEA188 Slot: 13
534602: 	public virtual void Invoke(MovingJoystick move) { }
534603: 
534604: 	// RVA: 0xEEA4FC Offset: 0xEEA4FC VA: 0xEEA4FC Slot: 14
534605: 	public virtual IAsyncResult BeginInvoke(MovingJoystick move, AsyncCallback callback, object object) { }
534606: 
534607: 	// RVA: 0xEEA520 Offset: 0xEEA520 VA: 0xEEA520 Slot: 15
534608: 	public virtual void EndInvoke(IAsyncResult result) { }
534609: }
534610: 
534611: // Namespace: 
534612: public sealed class EasyJoystick.JoystickTouchStartHandler : MulticastDelegate // TypeDefIndex: 9593
534613: {
534614: 	// Methods
534615: 
534616: 	// RVA: 0xEEB048 Offset: 0xEEB048 VA: 0xEEB048
534617: 	public void .ctor(object object, IntPtr method) { }
534618: 
534619: 	// RVA: 0xEEB058 Offset: 0xEEB058 VA: 0xEEB058 Slot: 13
534620: 	public virtual void Invoke(MovingJoystick move) { }
534621: 
534622: 	// RVA: 0xEEB3CC Offset: 0xEEB3CC VA: 0xEEB3CC Slot: 14
534623: 	public virtual IAsyncResult BeginInvoke(MovingJoystick move, AsyncCallback callback, object object) { }
---
535958: // Namespace: 
535959: [Serializable]
535960: public class ETCDPad.OnMoveStartHandler : UnityEvent // TypeDefIndex: 9631
535961: {
535962: 	// Methods
535963: 
535964: 	// RVA: 0xEE8C9C Offset: 0xEE8C9C VA: 0xEE8C9C
535965: 	public void .ctor() { }
535966: }
535967: 
535968: // Namespace: 
535969: [Serializable]
535970: public class ETCDPad.OnMoveHandler : UnityEvent<Vector2> // TypeDefIndex: 9632
535971: {
535972: 	// Methods
535973: 
535974: 	// RVA: 0xEE8C04 Offset: 0xEE8C04 VA: 0xEE8C04
535975: 	public void .ctor() { }
535976: }
535977: 
535978: // Namespace: 
535979: [Serializable]
535980: public class ETCDPad.OnMoveSpeedHandler : UnityEvent<Vector2> // TypeDefIndex: 9633
535981: {
535982: 	// Methods
535983: 
535984: 	// RVA: 0xEE8C50 Offset: 0xEE8C50 VA: 0xEE8C50
535985: 	public void .ctor() { }
535986: }
535987: 
535988: // Namespace: 
535989: [Serializable]
---
535968: // Namespace: 
535969: [Serializable]
535970: public class ETCDPad.OnMoveHandler : UnityEvent<Vector2> // TypeDefIndex: 9632
535971: {
535972: 	// Methods
535973: 
535974: 	// RVA: 0xEE8C04 Offset: 0xEE8C04 VA: 0xEE8C04
535975: 	public void .ctor() { }
535976: }
535977: 
535978: // Namespace: 
535979: [Serializable]
535980: public class ETCDPad.OnMoveSpeedHandler : UnityEvent<Vector2> // TypeDefIndex: 9633
535981: {
535982: 	// Methods
535983: 
535984: 	// RVA: 0xEE8C50 Offset: 0xEE8C50 VA: 0xEE8C50
535985: 	public void .ctor() { }
535986: }
535987: 
535988: // Namespace: 
535989: [Serializable]
535990: public class ETCDPad.OnMoveEndHandler : UnityEvent // TypeDefIndex: 9634
535991: {
535992: 	// Methods
535993: 
535994: 	// RVA: 0xEE8BFC Offset: 0xEE8BFC VA: 0xEE8BFC
535995: 	public void .ctor() { }
535996: }
535997: 
535998: // Namespace: 
535999: [Serializable]
---
535978: // Namespace: 
535979: [Serializable]
535980: public class ETCDPad.OnMoveSpeedHandler : UnityEvent<Vector2> // TypeDefIndex: 9633
535981: {
535982: 	// Methods
535983: 
535984: 	// RVA: 0xEE8C50 Offset: 0xEE8C50 VA: 0xEE8C50
535985: 	public void .ctor() { }
535986: }
535987: 
535988: // Namespace: 
535989: [Serializable]
535990: public class ETCDPad.OnMoveEndHandler : UnityEvent // TypeDefIndex: 9634
535991: {
535992: 	// Methods
535993: 
535994: 	// RVA: 0xEE8BFC Offset: 0xEE8BFC VA: 0xEE8BFC
535995: 	public void .ctor() { }
535996: }
535997: 
535998: // Namespace: 
535999: [Serializable]
536000: public class ETCDPad.OnTouchStartHandler : UnityEvent // TypeDefIndex: 9635
536001: {
536002: 	// Methods
536003: 
536004: 	// RVA: 0xEE8CC4 Offset: 0xEE8CC4 VA: 0xEE8CC4
536005: 	public void .ctor() { }
536006: }
536007: 
536008: // Namespace: 
536009: [Serializable]
---
535988: // Namespace: 
535989: [Serializable]
535990: public class ETCDPad.OnMoveEndHandler : UnityEvent // TypeDefIndex: 9634
535991: {
535992: 	// Methods
535993: 
535994: 	// RVA: 0xEE8BFC Offset: 0xEE8BFC VA: 0xEE8BFC
535995: 	public void .ctor() { }
535996: }
535997: 
535998: // Namespace: 
535999: [Serializable]
536000: public class ETCDPad.OnTouchStartHandler : UnityEvent // TypeDefIndex: 9635
536001: {
536002: 	// Methods
536003: 
536004: 	// RVA: 0xEE8CC4 Offset: 0xEE8CC4 VA: 0xEE8CC4
536005: 	public void .ctor() { }
536006: }
536007: 
536008: // Namespace: 
536009: [Serializable]
536010: public class ETCDPad.OnTouchUPHandler : UnityEvent // TypeDefIndex: 9636
536011: {
536012: 	// Methods
536013: 
536014: 	// RVA: 0xEE8CCC Offset: 0xEE8CCC VA: 0xEE8CCC
536015: 	public void .ctor() { }
536016: }
536017: 
536018: // Namespace: 
536019: [Serializable]
---
536396: // Namespace: 
536397: [Serializable]
536398: public class ETCJoystick.OnMoveStartHandler : UnityEvent<Vector2> // TypeDefIndex: 9647
536399: {
536400: 	// Methods
536401: 
536402: 	// RVA: 0xEE8D94 Offset: 0xEE8D94 VA: 0xEE8D94
536403: 	public void .ctor() { }
536404: }
536405: 
536406: // Namespace: 
536407: [Serializable]
536408: public class ETCJoystick.OnMoveSpeedHandler : UnityEvent<Vector2> // TypeDefIndex: 9648
536409: {
536410: 	// Methods
536411: 
536412: 	// RVA: 0xEE8D48 Offset: 0xEE8D48 VA: 0xEE8D48
536413: 	public void .ctor() { }
536414: }
536415: 
536416: // Namespace: 
536417: [Serializable]
536418: public class ETCJoystick.OnMoveHandler : UnityEvent<Vector2> // TypeDefIndex: 9649
536419: {
536420: 	// Methods
536421: 
536422: 	// RVA: 0xEE8CFC Offset: 0xEE8CFC VA: 0xEE8CFC
536423: 	public void .ctor() { }
536424: }
536425: 
536426: // Namespace: 
536427: [Serializable]
---
536406: // Namespace: 
536407: [Serializable]
536408: public class ETCJoystick.OnMoveSpeedHandler : UnityEvent<Vector2> // TypeDefIndex: 9648
536409: {
536410: 	// Methods
536411: 
536412: 	// RVA: 0xEE8D48 Offset: 0xEE8D48 VA: 0xEE8D48
536413: 	public void .ctor() { }
536414: }
536415: 
536416: // Namespace: 
536417: [Serializable]
536418: public class ETCJoystick.OnMoveHandler : UnityEvent<Vector2> // TypeDefIndex: 9649
536419: {
536420: 	// Methods
536421: 
536422: 	// RVA: 0xEE8CFC Offset: 0xEE8CFC VA: 0xEE8CFC
536423: 	public void .ctor() { }
536424: }
536425: 
536426: // Namespace: 
536427: [Serializable]
536428: public class ETCJoystick.OnMoveEndHandler : UnityEvent // TypeDefIndex: 9650
536429: {
536430: 	// Methods
536431: 
536432: 	// RVA: 0xEE8CF4 Offset: 0xEE8CF4 VA: 0xEE8CF4
536433: 	public void .ctor() { }
536434: }
536435: 
536436: // Namespace: 
536437: [Serializable]
---
536416: // Namespace: 
536417: [Serializable]
536418: public class ETCJoystick.OnMoveHandler : UnityEvent<Vector2> // TypeDefIndex: 9649
536419: {
536420: 	// Methods
536421: 
536422: 	// RVA: 0xEE8CFC Offset: 0xEE8CFC VA: 0xEE8CFC
536423: 	public void .ctor() { }
536424: }
536425: 
536426: // Namespace: 
536427: [Serializable]
536428: public class ETCJoystick.OnMoveEndHandler : UnityEvent // TypeDefIndex: 9650
536429: {
536430: 	// Methods
536431: 
536432: 	// RVA: 0xEE8CF4 Offset: 0xEE8CF4 VA: 0xEE8CF4
536433: 	public void .ctor() { }
536434: }
536435: 
536436: // Namespace: 
536437: [Serializable]
536438: public class ETCJoystick.OnTouchStartHandler : UnityEvent // TypeDefIndex: 9651
536439: {
536440: 	// Methods
536441: 
536442: 	// RVA: 0xEE8E00 Offset: 0xEE8E00 VA: 0xEE8E00
536443: 	public void .ctor() { }
536444: }
536445: 
536446: // Namespace: 
536447: [Serializable]
---
536426: // Namespace: 
536427: [Serializable]
536428: public class ETCJoystick.OnMoveEndHandler : UnityEvent // TypeDefIndex: 9650
536429: {
536430: 	// Methods
536431: 
536432: 	// RVA: 0xEE8CF4 Offset: 0xEE8CF4 VA: 0xEE8CF4
536433: 	public void .ctor() { }
536434: }
536435: 
536436: // Namespace: 
536437: [Serializable]
536438: public class ETCJoystick.OnTouchStartHandler : UnityEvent // TypeDefIndex: 9651
536439: {
536440: 	// Methods
536441: 
536442: 	// RVA: 0xEE8E00 Offset: 0xEE8E00 VA: 0xEE8E00
536443: 	public void .ctor() { }
536444: }
536445: 
536446: // Namespace: 
536447: [Serializable]
536448: public class ETCJoystick.OnTouchUpHandler : UnityEvent<bool, bool> // TypeDefIndex: 9652
536449: {
536450: 	// Methods
536451: 
536452: 	// RVA: 0xEE8E08 Offset: 0xEE8E08 VA: 0xEE8E08
536453: 	public void .ctor() { }
536454: }
536455: 
536456: // Namespace: 
536457: [Serializable]
---
536771: // Namespace: 
536772: [Serializable]
536773: public class ETCTouchPad.OnMoveStartHandler : UnityEvent // TypeDefIndex: 9666
536774: {
536775: 	// Methods
536776: 
536777: 	// RVA: 0xEE8F14 Offset: 0xEE8F14 VA: 0xEE8F14
536778: 	public void .ctor() { }
536779: }
536780: 
536781: // Namespace: 
536782: [Serializable]
536783: public class ETCTouchPad.OnMoveHandler : UnityEvent<Vector2> // TypeDefIndex: 9667
536784: {
536785: 	// Methods
536786: 
536787: 	// RVA: 0xEE8E7C Offset: 0xEE8E7C VA: 0xEE8E7C
536788: 	public void .ctor() { }
536789: }
536790: 
536791: // Namespace: 
536792: [Serializable]
536793: public class ETCTouchPad.OnMoveSpeedHandler : UnityEvent<Vector2> // TypeDefIndex: 9668
536794: {
536795: 	// Methods
536796: 
536797: 	// RVA: 0xEE8EC8 Offset: 0xEE8EC8 VA: 0xEE8EC8
536798: 	public void .ctor() { }
536799: }
536800: 
536801: // Namespace: 
536802: [Serializable]
---
536781: // Namespace: 
536782: [Serializable]
536783: public class ETCTouchPad.OnMoveHandler : UnityEvent<Vector2> // TypeDefIndex: 9667
536784: {
536785: 	// Methods
536786: 
536787: 	// RVA: 0xEE8E7C Offset: 0xEE8E7C VA: 0xEE8E7C
536788: 	public void .ctor() { }
536789: }
536790: 
536791: // Namespace: 
536792: [Serializable]
536793: public class ETCTouchPad.OnMoveSpeedHandler : UnityEvent<Vector2> // TypeDefIndex: 9668
536794: {
536795: 	// Methods
536796: 
536797: 	// RVA: 0xEE8EC8 Offset: 0xEE8EC8 VA: 0xEE8EC8
536798: 	public void .ctor() { }
536799: }
536800: 
536801: // Namespace: 
536802: [Serializable]
536803: public class ETCTouchPad.OnMoveEndHandler : UnityEvent // TypeDefIndex: 9669
536804: {
536805: 	// Methods
536806: 
536807: 	// RVA: 0xEE8E74 Offset: 0xEE8E74 VA: 0xEE8E74
536808: 	public void .ctor() { }
536809: }
536810: 
536811: // Namespace: 
536812: [Serializable]
---
536791: // Namespace: 
536792: [Serializable]
536793: public class ETCTouchPad.OnMoveSpeedHandler : UnityEvent<Vector2> // TypeDefIndex: 9668
536794: {
536795: 	// Methods
536796: 
536797: 	// RVA: 0xEE8EC8 Offset: 0xEE8EC8 VA: 0xEE8EC8
536798: 	public void .ctor() { }
536799: }
536800: 
536801: // Namespace: 
536802: [Serializable]
536803: public class ETCTouchPad.OnMoveEndHandler : UnityEvent // TypeDefIndex: 9669
536804: {
536805: 	// Methods
536806: 
536807: 	// RVA: 0xEE8E74 Offset: 0xEE8E74 VA: 0xEE8E74
536808: 	public void .ctor() { }
536809: }
536810: 
536811: // Namespace: 
536812: [Serializable]
536813: public class ETCTouchPad.OnTouchStartHandler : UnityEvent // TypeDefIndex: 9670
536814: {
536815: 	// Methods
536816: 
536817: 	// RVA: 0xEE8F3C Offset: 0xEE8F3C VA: 0xEE8F3C
536818: 	public void .ctor() { }
536819: }
536820: 
536821: // Namespace: 
536822: [Serializable]
---
536801: // Namespace: 
536802: [Serializable]
536803: public class ETCTouchPad.OnMoveEndHandler : UnityEvent // TypeDefIndex: 9669
536804: {
536805: 	// Methods
536806: 
536807: 	// RVA: 0xEE8E74 Offset: 0xEE8E74 VA: 0xEE8E74
536808: 	public void .ctor() { }
536809: }
536810: 
536811: // Namespace: 
536812: [Serializable]
536813: public class ETCTouchPad.OnTouchStartHandler : UnityEvent // TypeDefIndex: 9670
536814: {
536815: 	// Methods
536816: 
536817: 	// RVA: 0xEE8F3C Offset: 0xEE8F3C VA: 0xEE8F3C
536818: 	public void .ctor() { }
536819: }
536820: 
536821: // Namespace: 
536822: [Serializable]
536823: public class ETCTouchPad.OnTouchUPHandler : UnityEvent // TypeDefIndex: 9671
536824: {
536825: 	// Methods
536826: 
536827: 	// RVA: 0xEE8F44 Offset: 0xEE8F44 VA: 0xEE8F44
536828: 	public void .ctor() { }
536829: }
536830: 
536831: // Namespace: 
536832: [Serializable]
---
546965: 
546966: // Namespace: 
546967: public sealed class Joystick.JoystickMoveEventHandler : MulticastDelegate // TypeDefIndex: 9907
546968: {
546969: 	// Methods
546970: 
546971: 	// RVA: 0xEFC4B0 Offset: 0xEFC4B0 VA: 0xEFC4B0
546972: 	public void .ctor(object object, IntPtr method) { }
546973: 
546974: 	// RVA: 0xEFC4C0 Offset: 0xEFC4C0 VA: 0xEFC4C0 Slot: 13
546975: 	public virtual void Invoke(float degree, Vector2 axis, Vector2 value) { }
546976: 
546977: 	// RVA: 0xEFC754 Offset: 0xEFC754 VA: 0xEFC754 Slot: 14
546978: 	public virtual IAsyncResult BeginInvoke(float degree, Vector2 axis, Vector2 value, AsyncCallback callback, object object) { }
546979: 
546980: 	// RVA: 0xEFC820 Offset: 0xEFC820 VA: 0xEFC820 Slot: 15
546981: 	public virtual void EndInvoke(IAsyncResult result) { }
546982: }
546983: 
546984: // Namespace: Utils
546985: public class Joystick // TypeDefIndex: 9908
546986: {
546987: 	// Fields
546988: 	public GameObject RootGameObject; // 0x10
546989: 	private ETCJoystick mJoystick; // 0x18
546990: 	public Action OnJoystickMoveStart; // 0x20
546991: 	public Action<Vector2> OnJoystickMove; // 0x28
546992: 	public Action OnJoystickMoveEnd; // 0x30
546993: 	public Action OnJoystickTouchStart; // 0x38
546994: 	public Action<bool, bool> OnJoystickTouchUp; // 0x40
546995: 	[CompilerGeneratedAttribute] // RVA: 0x95EC6C Offset: 0x95EC6C VA: 0x95EC6C
546996: 	private string <Name>k__BackingField; // 0x48
---
553109: 
553110: // Namespace: Jint.Parser
553111: public struct Position // TypeDefIndex: 10028
553112: {
553113: 	// Fields
553114: 	public int Line; // 0x0
553115: 	public int Column; // 0x4
553116: }
553117: 
553118: // Namespace: Jint.Parser
553119: public struct State // TypeDefIndex: 10029
553120: {
553121: 	// Fields
553122: 	public int LastCommentStart; // 0x0
553123: 	public bool AllowIn; // 0x4
553124: 	public HashSet<string> LabelSet; // 0x8
553125: 	public bool InFunctionBody; // 0x10
553126: 	public bool InIteration; // 0x11
553127: 	public bool InSwitch; // 0x12
553128: 	public Stack<int> MarkerStack; // 0x18
553129: }
553130: 
553131: // Namespace: Jint.Parser
553132: public enum Tokens // TypeDefIndex: 10030
553133: {
553134: 	// Fields
553135: 	public int value__; // 0x0
553136: 	public const Tokens BooleanLiteral = 1;
553137: 	public const Tokens EOF = 2;
553138: 	public const Tokens Identifier = 3;
553139: 	public const Tokens Keyword = 4;
553140: 	public const Tokens NullLiteral = 5;
---
558652: 
558653: // Namespace: GOGUI
558654: public class AutoPosition : MonoBehaviour, ILayoutController, ILayoutGroup // TypeDefIndex: 10193
558655: {
558656: 	// Fields
558657: 	private RectTransform _rectTransform; // 0x18
558658: 	private RectTransform targetRectTransform; // 0x20
558659: 	private Camera _uiCamera; // 0x28
558660: 	[TooltipAttribute] // RVA: 0x95F6D0 Offset: 0x95F6D0 VA: 0x95F6D0
558661: 	public bool NotShowOnLeft; // 0x30
558662: 	public bool NotShowOnRight; // 0x31
558663: 	public bool NotShowOnTop; // 0x32
558664: 	public bool NotShowOnBottom; // 0x33
558665: 	[CompilerGeneratedAttribute] // RVA: 0x95F708 Offset: 0x95F708 VA: 0x95F708
558666: 	private bool <IsOpenAuto>k__BackingField; // 0x34
558667: 
558668: 	// Properties
558669: 	public GameObject target { set; }
558670: 	private RectTransform rectTransform { get; }
558671: 	private Camera uiCamera { get; }
558672: 	public bool IsOpenAuto { get; set; }
558673: 
558674: 	// Methods
558675: 
558676: 	// RVA: 0x10ED0D0 Offset: 0x10ED0D0 VA: 0x10ED0D0
558677: 	public void set_target(GameObject value) { }
558678: 
558679: 	// RVA: 0x10ED180 Offset: 0x10ED180 VA: 0x10ED180
558680: 	private RectTransform get_rectTransform() { }
558681: 
558682: 	// RVA: 0x10ED220 Offset: 0x10ED220 VA: 0x10ED220
558683: 	private Camera get_uiCamera() { }
---
561508: // Namespace: GOGUI
561509: [AddComponentMenu] // RVA: 0x95B3DC Offset: 0x95B3DC VA: 0x95B3DC
561510: public class TweenPosition : UITweener // TypeDefIndex: 10257
561511: {
561512: 	// Fields
561513: 	public Vector3 from; // 0x70
561514: 	public Vector3 to; // 0x7C
561515: 	public bool relativeMove; // 0x88
561516: 	private Vector3 originalPos; // 0x8C
561517: 	[HideInInspector] // RVA: 0x95FCE0 Offset: 0x95FCE0 VA: 0x95FCE0
561518: 	public bool worldSpace; // 0x98
561519: 	public bool notUGUI; // 0x99
561520: 	private RectTransform mRectTransform; // 0xA0
561521: 
561522: 	// Properties
561523: 	public RectTransform cachedTransform { get; }
561524: 	public Vector3 value { get; set; }
561525: 
561526: 	// Methods
561527: 
561528: 	// RVA: 0xFBB8F8 Offset: 0xFBB8F8 VA: 0xFBB8F8
561529: 	public RectTransform get_cachedTransform() { }
561530: 
561531: 	// RVA: 0xFBBA28 Offset: 0xFBBA28 VA: 0xFBBA28
561532: 	public Vector3 get_value() { }
561533: 
561534: 	// RVA: 0xFBBA88 Offset: 0xFBBA88 VA: 0xFBBA88
561535: 	public void set_value(Vector3 value) { }
561536: 
561537: 	// RVA: 0xFBBB2C Offset: 0xFBBB2C VA: 0xFBBB2C
561538: 	private void Awake() { }
561539: 
---
561797: // Namespace: GOGUI
561798: [AddComponentMenu] // RVA: 0x95B610 Offset: 0x95B610 VA: 0x95B610
561799: public class TweenTransform : UITweener // TypeDefIndex: 10263
561800: {
561801: 	// Fields
561802: 	public Transform from; // 0x70
561803: 	public Transform to; // 0x78
561804: 	public bool parentWhenFinished; // 0x80
561805: 	private Transform mTrans; // 0x88
561806: 	private Vector3 mPos; // 0x90
561807: 	private Quaternion mRot; // 0x9C
561808: 	private Vector3 mScale; // 0xAC
561809: 
561810: 	// Methods
561811: 
561812: 	// RVA: 0xFBCD98 Offset: 0xFBCD98 VA: 0xFBCD98 Slot: 5
561813: 	protected override void OnUpdate(float factor, bool isFinished) { }
561814: 
561815: 	// RVA: 0xFBD12C Offset: 0xFBD12C VA: 0xFBD12C
561816: 	public static TweenTransform Begin(GameObject go, float duration, Transform to) { }
561817: 
561818: 	// RVA: 0xFBD138 Offset: 0xFBD138 VA: 0xFBD138
561819: 	private static TweenTransform Begin(GameObject go, float duration, Transform from, Transform to) { }
561820: 
561821: 	// RVA: 0xFBD1E8 Offset: 0xFBD1E8 VA: 0xFBD1E8
561822: 	public void .ctor() { }
561823: }
561824: 
561825: // Namespace: GOGUI
561826: [RequireComponent] // RVA: 0x95B648 Offset: 0x95B648 VA: 0x95B648
561827: [AddComponentMenu] // RVA: 0x95B648 Offset: 0x95B648 VA: 0x95B648
561828: public class TweenVolume : UITweener // TypeDefIndex: 10264
---
566334: 
566335: // Namespace: FMOD
566336: public sealed class DSP_SETPOSITIONCALLBACK : MulticastDelegate // TypeDefIndex: 10363
566337: {
566338: 	// Methods
566339: 
566340: 	// RVA: 0x148685C Offset: 0x148685C VA: 0x148685C
566341: 	public void .ctor(object object, IntPtr method) { }
566342: 
566343: 	// RVA: 0x148686C Offset: 0x148686C VA: 0x148686C Slot: 13
566344: 	public virtual RESULT Invoke(ref DSP_STATE dsp_state, uint pos) { }
566345: 
566346: 	// RVA: 0x1486AC8 Offset: 0x1486AC8 VA: 0x1486AC8 Slot: 14
566347: 	public virtual IAsyncResult BeginInvoke(ref DSP_STATE dsp_state, uint pos, AsyncCallback callback, object object) { }
566348: 
566349: 	// RVA: 0x1486B84 Offset: 0x1486B84 VA: 0x1486B84 Slot: 15
566350: 	public virtual RESULT EndInvoke(ref DSP_STATE dsp_state, IAsyncResult result) { }
566351: }
566352: 
566353: // Namespace: FMOD
566354: public sealed class DSP_READCALLBACK : MulticastDelegate // TypeDefIndex: 10364
566355: {
566356: 	// Methods
566357: 
566358: 	// RVA: 0x1484B8C Offset: 0x1484B8C VA: 0x1484B8C
566359: 	public void .ctor(object object, IntPtr method) { }
566360: 
566361: 	// RVA: 0x1484B9C Offset: 0x1484B9C VA: 0x1484B9C Slot: 13
566362: 	public virtual RESULT Invoke(ref DSP_STATE dsp_state, IntPtr inbuffer, IntPtr outbuffer, uint length, int inchannels, ref int outchannels) { }
566363: 
566364: 	// RVA: 0x1484E44 Offset: 0x1484E44 VA: 0x1484E44 Slot: 14
566365: 	public virtual IAsyncResult BeginInvoke(ref DSP_STATE dsp_state, IntPtr inbuffer, IntPtr outbuffer, uint length, int inchannels, ref int outchannels, AsyncCallback callback, object object) { }
---
570910: [AddComponentMenu] // RVA: 0x95BC5C Offset: 0x95BC5C VA: 0x95BC5C
570911: [DocumentationSortingAttribute] // RVA: 0x95BC5C Offset: 0x95BC5C VA: 0x95BC5C
570912: public class CinemachineFreedomMove : CinemachineComponentBase // TypeDefIndex: 10552
570913: {
570914: 	// Fields
570915: 	public Vector3 m_Offset; // 0x50
570916: 	[TooltipAttribute] // RVA: 0x960168 Offset: 0x960168 VA: 0x960168
570917: 	public float m_CameraDistance; // 0x5C
570918: 	public float m_MinCameraDistance; // 0x60
570919: 	public float m_MaxCameraDistance; // 0x64
570920: 	public float m_CameraDistanceSpeed; // 0x68
570921: 	[TooltipAttribute] // RVA: 0x9601A0 Offset: 0x9601A0 VA: 0x9601A0
570922: 	public float m_MinimumDistance; // 0x6C
570923: 	[TooltipAttribute] // RVA: 0x9601D8 Offset: 0x9601D8 VA: 0x9601D8
570924: 	public float m_MaximumDistance; // 0x70
570925: 	private const float kMinimumCameraDistance = 0.01;
570926: 	private Vector3 m_PreviousCameraPosition; // 0x74
570927: 	private PositionPredictor m_Predictor; // 0x80
570928: 	[CompilerGeneratedAttribute] // RVA: 0x960210 Offset: 0x960210 VA: 0x960210
570929: 	private Vector3 <TrackedPoint>k__BackingField; // 0x88
570930: 	[CompilerGeneratedAttribute] // RVA: 0x960220 Offset: 0x960220 VA: 0x960220
570931: 	private bool <InheritingPosition>k__BackingField; // 0x94
570932: 	private Quaternion m_prevRotation; // 0x98
570933: 	private float m_preDistance; // 0xA8
570934: 	private Vector3 m_preOffset; // 0xAC
570935: 	private AxisState.IInputAxisProvider InputAxisProvider; // 0xB8
570936: 
570937: 	// Properties
570938: 	public override bool IsValid { get; }
570939: 	public override CinemachineCore.Stage Stage { get; }
570940: 	public override bool BodyAppliesAfterAim { get; }
570941: 	private Vector3 TrackedPoint { get; set; }
---
575757: 
575758: // Namespace: GOEGame
575759: public enum InputMoveType // TypeDefIndex: 10655
575760: {
575761: 	// Fields
575762: 	public int value__; // 0x0
575763: 	public const InputMoveType Normal = 1;
575764: 	public const InputMoveType RideRace = 2;
575765: }
575766: 
575767: // Namespace: GOEGame
575768: public class MainHeroMod : GOEModule // TypeDefIndex: 10656
575769: {
575770: 	// Fields
575771: 	private static MainHeroMod _inst; // 0x0
575772: 	[CompilerGeneratedAttribute] // RVA: 0x960500 Offset: 0x960500 VA: 0x960500
575773: 	private int <Level>k__BackingField; // 0x18
575774: 	[CompilerGeneratedAttribute] // RVA: 0x960510 Offset: 0x960510 VA: 0x960510
575775: 	private string <Name>k__BackingField; // 0x20
575776: 	[CompilerGeneratedAttribute] // RVA: 0x960520 Offset: 0x960520 VA: 0x960520
575777: 	private long <HumanID>k__BackingField; // 0x28
575778: 	[CompilerGeneratedAttribute] // RVA: 0x960530 Offset: 0x960530 VA: 0x960530
575779: 	private int <CharacterSn>k__BackingField; // 0x30
575780: 	[CompilerGeneratedAttribute] // RVA: 0x960540 Offset: 0x960540 VA: 0x960540
575781: 	private int <ModelSn>k__BackingField; // 0x34
575782: 	[CompilerGeneratedAttribute] // RVA: 0x960550 Offset: 0x960550 VA: 0x960550
575783: 	private int <ProfessionSn>k__BackingField; // 0x38
575784: 	[CompilerGeneratedAttribute] // RVA: 0x960560 Offset: 0x960560 VA: 0x960560
575785: 	private int <ClassSn>k__BackingField; // 0x3C
575786: 	[CompilerGeneratedAttribute] // RVA: 0x960570 Offset: 0x960570 VA: 0x960570
575787: 	private int <WorldLevel>k__BackingField; // 0x40
575788: 	[CompilerGeneratedAttribute] // RVA: 0x960580 Offset: 0x960580 VA: 0x960580
---
578759: 
578760: // Namespace: GOEGame
578761: public class TransformData // TypeDefIndex: 10702
578762: {
578763: 	// Fields
578764: 	public Vector3 Pos; // 0x10
578765: 	public Vector3 Euler; // 0x1C
578766: 	public Vector3 Scale; // 0x28
578767: 
578768: 	// Methods
578769: 
578770: 	// RVA: 0xFB8998 Offset: 0xFB8998 VA: 0xFB8998
578771: 	public void .ctor() { }
578772: }
578773: 
578774: // Namespace: GOEGame
578775: public class ILGOEQualityMgr // TypeDefIndex: 10703
578776: {
578777: 	// Fields
578778: 	private const string FIRST_ENTER_GAME_KEY = "FirstEnterGame";
578779: 	private static ILGOEQualityMgr m_Instance; // 0x0
578780: 	private int m_SystemMemorySize; // 0x10
578781: 	private int m_GraphicsMemorySize; // 0x14
578782: 	private bool m_SupportsAstc; // 0x18
578783: 	private bool m_DirectGraphicAPI; // 0x19
578784: 	private string m_CurSceneName; // 0x20
578785: 	private QualityType m_LastLevel; // 0x28
578786: 	private readonly float SHADOW_DISTANCE; // 0x2C
578787: 	private readonly float SHADOW_HQ_DISTANCE; // 0x30
578788: 	private readonly float SHADOW_FS_DISTANCE; // 0x34
578789: 	private float m_CurShadowDistance; // 0x38
578790: 	private float m_LastShadowDistacePercentage; // 0x3C
---
585745: // Namespace: 
585746: [CompilerGeneratedAttribute] // RVA: 0xA23A30 Offset: 0xA23A30 VA: 0xA23A30
585747: private sealed class DebugLogPopup.<MoveToPosAnimation>d__24 : IEnumerator<object>, IEnumerator, IDisposable // TypeDefIndex: 10921
585748: {
585749: 	// Fields
585750: 	private int <>1__state; // 0x10
585751: 	private object <>2__current; // 0x18
585752: 	public DebugLogPopup <>4__this; // 0x20
585753: 	public Vector3 targetPos; // 0x28
585754: 	private float <modifier>5__2; // 0x34
585755: 	private Vector3 <initialPos>5__3; // 0x38
585756: 
585757: 	// Properties
585758: 	private object System.Collections.Generic.IEnumerator<System.Object>.Current { get; }
585759: 	private object System.Collections.IEnumerator.Current { get; }
585760: 
585761: 	// Methods
585762: 
585763: 	[DebuggerHiddenAttribute] // RVA: 0xA24194 Offset: 0xA24194 VA: 0xA24194
585764: 	// RVA: 0x2446994 Offset: 0x2446994 VA: 0x2446994
585765: 	public void .ctor(int <>1__state) { }
585766: 
585767: 	[DebuggerHiddenAttribute] // RVA: 0xA241A4 Offset: 0xA241A4 VA: 0xA241A4
585768: 	// RVA: 0x244709C Offset: 0x244709C VA: 0x244709C Slot: 5
585769: 	private void System.IDisposable.Dispose() { }
585770: 
585771: 	// RVA: 0x24470A0 Offset: 0x24470A0 VA: 0x24470A0 Slot: 6
585772: 	private bool MoveNext() { }
585773: 
585774: 	[DebuggerHiddenAttribute] // RVA: 0xA241B4 Offset: 0xA241B4 VA: 0xA241B4
585775: 	// RVA: 0x24471B0 Offset: 0x24471B0 VA: 0x24471B0 Slot: 4
585776: 	private object System.Collections.Generic.IEnumerator<System.Object>.get_Current() { }
---
586994: 
586995: // Namespace: UnityEngine.U2D.Animation
586996: public struct PositionVertex // TypeDefIndex: 10959
586997: {
586998: 	// Fields
586999: 	public Vector3 position; // 0x0
587000: }
587001: 
587002: // Namespace: UnityEngine.U2D.Animation
587003: public struct PositionTangentVertex // TypeDefIndex: 10960
587004: {
587005: 	// Fields
587006: 	public Vector3 position; // 0x0
587007: 	public Vector4 tangent; // 0xC
587008: }
587009: 
587010: // Namespace: UnityEngine.U2D.Animation
587011: [DisallowMultipleComponent] // RVA: 0xA1B404 Offset: 0xA1B404 VA: 0xA1B404
587012: [DefaultExecutionOrder] // RVA: 0xA1B404 Offset: 0xA1B404 VA: 0xA1B404
587013: [ExecuteInEditMode] // RVA: 0xA1B404 Offset: 0xA1B404 VA: 0xA1B404
587014: [MovedFromAttribute] // RVA: 0xA1B404 Offset: 0xA1B404 VA: 0xA1B404
587015: [HelpURLAttribute] // RVA: 0xA1B404 Offset: 0xA1B404 VA: 0xA1B404
587016: [PreserveAttribute] // RVA: 0xA1B404 Offset: 0xA1B404 VA: 0xA1B404
587017: [RequireComponent] // RVA: 0xA1B404 Offset: 0xA1B404 VA: 0xA1B404
587018: [AddComponentMenu] // RVA: 0xA1B404 Offset: 0xA1B404 VA: 0xA1B404
587019: public sealed class SpriteSkin : MonoBehaviour, ISerializationCallbackReceiver // TypeDefIndex: 10961
587020: {
587021: 	// Fields
587022: 	[SerializeField] // RVA: 0xA1B6CC Offset: 0xA1B6CC VA: 0xA1B6CC
587023: 	private Transform m_RootBone; // 0x18
587024: 	[SerializeField] // RVA: 0xA1B6DC Offset: 0xA1B6DC VA: 0xA1B6DC
587025: 	private Transform[] m_BoneTransforms; // 0x20
---
587001: 
587002: // Namespace: UnityEngine.U2D.Animation
587003: public struct PositionTangentVertex // TypeDefIndex: 10960
587004: {
587005: 	// Fields
587006: 	public Vector3 position; // 0x0
587007: 	public Vector4 tangent; // 0xC
587008: }
587009: 
587010: // Namespace: UnityEngine.U2D.Animation
587011: [DisallowMultipleComponent] // RVA: 0xA1B404 Offset: 0xA1B404 VA: 0xA1B404
587012: [DefaultExecutionOrder] // RVA: 0xA1B404 Offset: 0xA1B404 VA: 0xA1B404
587013: [ExecuteInEditMode] // RVA: 0xA1B404 Offset: 0xA1B404 VA: 0xA1B404
587014: [MovedFromAttribute] // RVA: 0xA1B404 Offset: 0xA1B404 VA: 0xA1B404
587015: [HelpURLAttribute] // RVA: 0xA1B404 Offset: 0xA1B404 VA: 0xA1B404
587016: [PreserveAttribute] // RVA: 0xA1B404 Offset: 0xA1B404 VA: 0xA1B404
587017: [RequireComponent] // RVA: 0xA1B404 Offset: 0xA1B404 VA: 0xA1B404
587018: [AddComponentMenu] // RVA: 0xA1B404 Offset: 0xA1B404 VA: 0xA1B404
587019: public sealed class SpriteSkin : MonoBehaviour, ISerializationCallbackReceiver // TypeDefIndex: 10961
587020: {
587021: 	// Fields
587022: 	[SerializeField] // RVA: 0xA1B6CC Offset: 0xA1B6CC VA: 0xA1B6CC
587023: 	private Transform m_RootBone; // 0x18
587024: 	[SerializeField] // RVA: 0xA1B6DC Offset: 0xA1B6DC VA: 0xA1B6DC
587025: 	private Transform[] m_BoneTransforms; // 0x20
587026: 	[SerializeField] // RVA: 0xA1B6EC Offset: 0xA1B6EC VA: 0xA1B6EC
587027: 	private Bounds m_Bounds; // 0x28
587028: 	[SerializeField] // RVA: 0xA1B6FC Offset: 0xA1B6FC VA: 0xA1B6FC
587029: 	private bool m_UseBatching; // 0x40
587030: 	[SerializeField] // RVA: 0xA1B70C Offset: 0xA1B70C VA: 0xA1B70C
587031: 	private bool m_AlwaysUpdate; // 0x41
587032: 	private NativeByteArray m_DeformedVertices; // 0x48
---

Focused type declarations: 115

## Focused script.json movement methods

- System.ThrowHelper$$IfNullAndNullsAreIllegalThenThrow<GOEEntityMoveToSync.MoveSyncPacket> | Address=14095676 | Signature=void System_ThrowHelper__IfNullAndNullsAreIllegalThenThrow_GOEEntityMoveToSync_MoveSyncPacket_ (Il2CppObject* value, int32_t argName, const MethodInfo_D7153C* method);
- System.Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=13472552 | Signature=void System_Array_InternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Array_InternalEnumerator_T__o __this, System_Array_o* array, const MethodInfo_CD9328* method);
- System.Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$Dispose | Address=13472568 | Signature=void System_Array_InternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___Dispose (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD9338* method);
- System.Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$MoveNext | Address=13472572 | Signature=bool System_Array_InternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD933C* method);
- System.Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$get_Current | Address=13472668 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Array_InternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___get_Current (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD939C* method);
- System.Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEnumerator.Reset | Address=13472996 | Signature=void System_Array_InternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEnumerator_Reset (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD94E4* method);
- System.Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEnumerator.get_Current | Address=13473008 | Signature=Il2CppObject* System_Array_InternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEnumerator_get_Current (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD94F0* method);
- System.Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$Dispose | Address=12476636 | Signature=void System_Array_EmptyInternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___Dispose (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE60DC* method);
- System.Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$MoveNext | Address=12476640 | Signature=bool System_Array_EmptyInternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE60E0* method);
- System.Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$get_Current | Address=12476648 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Array_EmptyInternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___get_Current (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE60E8* method);
- System.Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEnumerator.get_Current | Address=12476732 | Signature=Il2CppObject* System_Array_EmptyInternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEnumerator_get_Current (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE613C* method);
- System.Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEnumerator.Reset | Address=12476872 | Signature=void System_Array_EmptyInternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEnumerator_Reset (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE61C8* method);
- System.Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=12476876 | Signature=void System_Array_EmptyInternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE61CC* method);
- System.Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$.cctor | Address=12476900 | Signature=void System_Array_EmptyInternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket____cctor (const MethodInfo_BE61E4* method);
- System.Array$$BinarySearch<GOEEntityMoveToSync.MoveSyncPacket> | Address=30919136 | Signature=int32_t System_Array__BinarySearch_GOEEntityMoveToSync_MoveSyncPacket_ (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t index, int32_t length, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, System_Collections_Generic_IComparer_T__o* comparer, const MethodInfo_1D7C9E0* method);
- System.Array$$IndexOf<GOEEntityMoveToSync.MoveSyncPacket> | Address=13143360 | Signature=int32_t System_Array__IndexOf_GOEEntityMoveToSync_MoveSyncPacket_ (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, int32_t startIndex, int32_t count, const MethodInfo_C88D40* method);
- System.Array$$LastIndexOf<GOEEntityMoveToSync.MoveSyncPacket> | Address=14796664 | Signature=int32_t System_Array__LastIndexOf_GOEEntityMoveToSync_MoveSyncPacket_ (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, int32_t startIndex, int32_t count, const MethodInfo_E1C778* method);
- System.Array$$Reverse<GOEEntityMoveToSync.MoveSyncPacket> | Address=22997948 | Signature=void System_Array__Reverse_GOEEntityMoveToSync_MoveSyncPacket_ (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t index, int32_t length, const MethodInfo_15EEBBC* method);
- System.Array$$Sort<GOEEntityMoveToSync.MoveSyncPacket> | Address=12977776 | Signature=void System_Array__Sort_GOEEntityMoveToSync_MoveSyncPacket_ (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t index, int32_t length, System_Collections_Generic_IComparer_T__o* comparer, const MethodInfo_C60670* method);
- System.Array$$InternalArray__IEnumerable_GetEnumerator<GOEEntityMoveToSync.MoveSyncPacket> | Address=12751472 | Signature=System_Collections_Generic_IEnumerator_T__o* System_Array__InternalArray__IEnumerable_GetEnumerator_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, const MethodInfo_C29270* method);
- System.Array$$InternalArray__ICollection_Add<GOEEntityMoveToSync.MoveSyncPacket> | Address=13194372 | Signature=void System_Array__InternalArray__ICollection_Add_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_C95484* method);
- System.Array$$InternalArray__ICollection_Remove<GOEEntityMoveToSync.MoveSyncPacket> | Address=12647372 | Signature=bool System_Array__InternalArray__ICollection_Remove_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_C0FBCC* method);
- System.Array$$InternalArray__ICollection_Contains<GOEEntityMoveToSync.MoveSyncPacket> | Address=12545392 | Signature=bool System_Array__InternalArray__ICollection_Contains_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_BF6D70* method);
- System.Array$$InternalArray__ICollection_CopyTo<GOEEntityMoveToSync.MoveSyncPacket> | Address=12609128 | Signature=void System_Array__InternalArray__ICollection_CopyTo_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t arrayIndex, const MethodInfo_C06668* method);
- System.Array$$InternalArray__IReadOnlyList_get_Item<GOEEntityMoveToSync.MoveSyncPacket> | Address=12837448 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Array__InternalArray__IReadOnlyList_get_Item_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, int32_t index, const MethodInfo_C3E248* method);
- System.Array$$InternalArray__Insert<GOEEntityMoveToSync.MoveSyncPacket> | Address=13498336 | Signature=void System_Array__InternalArray__Insert_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, int32_t index, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_CDF7E0* method);
- System.Array$$InternalArray__IndexOf<GOEEntityMoveToSync.MoveSyncPacket> | Address=16572860 | Signature=int32_t System_Array__InternalArray__IndexOf_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_FCE1BC* method);
- System.Array$$InternalArray__get_Item<GOEEntityMoveToSync.MoveSyncPacket> | Address=13573752 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Array__InternalArray__get_Item_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, int32_t index, const MethodInfo_CF1E78* method);
- System.Array$$InternalArray__set_Item<GOEEntityMoveToSync.MoveSyncPacket> | Address=14742848 | Signature=void System_Array__InternalArray__set_Item_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, int32_t index, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_E0F540* method);
- System.Array$$IndexOfImpl<GOEEntityMoveToSync.MoveSyncPacket> | Address=13159972 | Signature=int32_t System_Array__IndexOfImpl_GOEEntityMoveToSync_MoveSyncPacket_ (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, int32_t startIndex, int32_t count, const MethodInfo_C8CE24* method);
- System.Array$$LastIndexOfImpl<GOEEntityMoveToSync.MoveSyncPacket> | Address=22944588 | Signature=int32_t System_Array__LastIndexOfImpl_GOEEntityMoveToSync_MoveSyncPacket_ (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, int32_t startIndex, int32_t count, const MethodInfo_15E1B4C* method);
- System.Array$$UnsafeLoad<GOEEntityMoveToSync.MoveSyncPacket> | Address=12991192 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Array__UnsafeLoad_GOEEntityMoveToSync_MoveSyncPacket_ (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t index, const MethodInfo_C63AD8* method);
- System.Action<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=24516696 | Signature=void System_Action_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Action_T__o* __this, Il2CppObject* object, intptr_t method, const MethodInfo_1761858* method);
- System.Action<GOEEntityMoveToSync.MoveSyncPacket>$$Invoke | Address=24516712 | Signature=void System_Action_GOEEntityMoveToSync_MoveSyncPacket___Invoke (System_Action_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o obj, const MethodInfo_1761868* method);
- System.Action<GOEEntityMoveToSync.MoveSyncPacket>$$BeginInvoke | Address=24517484 | Signature=System_IAsyncResult_o* System_Action_GOEEntityMoveToSync_MoveSyncPacket___BeginInvoke (System_Action_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o obj, System_AsyncCallback_o* callback, Il2CppObject* object, const MethodInfo_1761B6C* method);
- System.Action<GOEEntityMoveToSync.MoveSyncPacket>$$EndInvoke | Address=24517628 | Signature=void System_Action_GOEEntityMoveToSync_MoveSyncPacket___EndInvoke (System_Action_T__o* __this, System_IAsyncResult_o* result, const MethodInfo_1761BFC* method);
- System.Comparison<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=32493112 | Signature=void System_Comparison_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Comparison_T__o* __this, Il2CppObject* object, intptr_t method, const MethodInfo_1EFCE38* method);
- System.Comparison<GOEEntityMoveToSync.MoveSyncPacket>$$Invoke | Address=32493128 | Signature=int32_t System_Comparison_GOEEntityMoveToSync_MoveSyncPacket___Invoke (System_Comparison_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o x, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o y, const MethodInfo_1EFCE48* method);
- System.Comparison<GOEEntityMoveToSync.MoveSyncPacket>$$BeginInvoke | Address=32494132 | Signature=System_IAsyncResult_o* System_Comparison_GOEEntityMoveToSync_MoveSyncPacket___BeginInvoke (System_Comparison_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o x, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o y, System_AsyncCallback_o* callback, Il2CppObject* object, const MethodInfo_1EFD234* method);
- System.Comparison<GOEEntityMoveToSync.MoveSyncPacket>$$EndInvoke | Address=32494300 | Signature=int32_t System_Comparison_GOEEntityMoveToSync_MoveSyncPacket___EndInvoke (System_Comparison_T__o* __this, System_IAsyncResult_o* result, const MethodInfo_1EFD2DC* method);
- System.Predicate<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=23276664 | Signature=void System_Predicate_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Predicate_T__o* __this, Il2CppObject* object, intptr_t method, const MethodInfo_1632C78* method);
- System.Predicate<GOEEntityMoveToSync.MoveSyncPacket>$$Invoke | Address=23276680 | Signature=bool System_Predicate_GOEEntityMoveToSync_MoveSyncPacket___Invoke (System_Predicate_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o obj, const MethodInfo_1632C88* method);
- System.Predicate<GOEEntityMoveToSync.MoveSyncPacket>$$BeginInvoke | Address=23277464 | Signature=System_IAsyncResult_o* System_Predicate_GOEEntityMoveToSync_MoveSyncPacket___BeginInvoke (System_Predicate_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o obj, System_AsyncCallback_o* callback, Il2CppObject* object, const MethodInfo_1632F98* method);
- System.Predicate<GOEEntityMoveToSync.MoveSyncPacket>$$EndInvoke | Address=23277608 | Signature=bool System_Predicate_GOEEntityMoveToSync_MoveSyncPacket___EndInvoke (System_Predicate_T__o* __this, System_IAsyncResult_o* result, const MethodInfo_1633028* method);
- System.IO.FileInfo$$MoveTo | Address=20076876 | Signature=void System_IO_FileInfo__MoveTo (System_IO_FileInfo_o* __this, System_String_o* destFileName, const MethodInfo* method);
- System.IO.DirectoryInfo$$MoveTo | Address=28302404 | Signature=void System_IO_DirectoryInfo__MoveTo (System_IO_DirectoryInfo_o* __this, System_String_o* destDirName, const MethodInfo* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=23708200 | Signature=void System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, System_Collections_Generic_IList_T__o* list, const MethodInfo_169C228* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$get_Count | Address=23708268 | Signature=int32_t System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___get_Count (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, const MethodInfo_169C26C* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$get_Item | Address=23708424 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___get_Item (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, int32_t index, const MethodInfo_169C308* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$Contains | Address=23708632 | Signature=bool System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___Contains (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, const MethodInfo_169C3D8* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$CopyTo | Address=23708864 | Signature=void System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___CopyTo (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t index, const MethodInfo_169C4C0* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$GetEnumerator | Address=23709048 | Signature=System_Collections_Generic_IEnumerator_T__o* System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___GetEnumerator (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, const MethodInfo_169C578* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$IndexOf | Address=23709204 | Signature=int32_t System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___IndexOf (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, const MethodInfo_169C614* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.Generic.ICollection<T>.get_IsReadOnly | Address=23709432 | Signature=bool System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_Generic_ICollection_T__get_IsReadOnly (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, const MethodInfo_169C6F8* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.Generic.IList<T>.get_Item | Address=23709440 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_Generic_IList_T__get_Item (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, int32_t index, const MethodInfo_169C700* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.Generic.IList<T>.set_Item | Address=23709648 | Signature=void System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_Generic_IList_T__set_Item (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, int32_t index, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, const MethodInfo_169C7D0* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.Generic.ICollection<T>.Add | Address=23709660 | Signature=void System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_Generic_ICollection_T__Add (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, const MethodInfo_169C7DC* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.Generic.ICollection<T>.Clear | Address=23709672 | Signature=void System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_Generic_ICollection_T__Clear (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, const MethodInfo_169C7E8* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.Generic.IList<T>.Insert | Address=23709684 | Signature=void System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_Generic_IList_T__Insert (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, int32_t index, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, const MethodInfo_169C7F4* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.Generic.ICollection<T>.Remove | Address=23709696 | Signature=bool System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_Generic_ICollection_T__Remove (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, const MethodInfo_169C800* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.Generic.IList<T>.RemoveAt | Address=23709728 | Signature=void System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_Generic_IList_T__RemoveAt (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, int32_t index, const MethodInfo_169C820* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEnumerable.GetEnumerator | Address=23709740 | Signature=System_Collections_IEnumerator_o* System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEnumerable_GetEnumerator (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, const MethodInfo_169C82C* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.ICollection.get_IsSynchronized | Address=23709912 | Signature=bool System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_ICollection_get_IsSynchronized (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, const MethodInfo_169C8D8* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.ICollection.get_SyncRoot | Address=23709920 | Signature=Il2CppObject* System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_ICollection_get_SyncRoot (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, const MethodInfo_169C8E0* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.ICollection.CopyTo | Address=23710196 | Signature=void System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_ICollection_CopyTo (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, System_Array_o* array, int32_t index, const MethodInfo_169C9F4* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.get_IsFixedSize | Address=23711512 | Signature=bool System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_get_IsFixedSize (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, const MethodInfo_169CF18* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.get_IsReadOnly | Address=23711520 | Signature=bool System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_get_IsReadOnly (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, const MethodInfo_169CF20* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.get_Item | Address=23711528 | Signature=Il2CppObject* System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_get_Item (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, int32_t index, const MethodInfo_169CF28* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.set_Item | Address=23711792 | Signature=void System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_set_Item (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, int32_t index, Il2CppObject* value, const MethodInfo_169D030* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.Add | Address=23711804 | Signature=int32_t System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_Add (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, Il2CppObject* value, const MethodInfo_169D03C* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.Clear | Address=23711836 | Signature=void System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_Clear (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, const MethodInfo_169D05C* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$IsCompatibleObject | Address=23711848 | Signature=bool System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___IsCompatibleObject (Il2CppObject* value, const MethodInfo_169D068* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.Contains | Address=23712052 | Signature=bool System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_Contains (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, Il2CppObject* value, const MethodInfo_169D134* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.IndexOf | Address=23712276 | Signature=int32_t System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_IndexOf (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, Il2CppObject* value, const MethodInfo_169D214* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.Insert | Address=23712496 | Signature=void System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_Insert (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, int32_t index, Il2CppObject* value, const MethodInfo_169D2F0* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.Remove | Address=23712508 | Signature=void System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_Remove (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, Il2CppObject* value, const MethodInfo_169D2FC* method);
- System.Collections.ObjectModel.ReadOnlyCollection<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.RemoveAt | Address=23712520 | Signature=void System_Collections_ObjectModel_ReadOnlyCollection_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_RemoveAt (System_Collections_ObjectModel_ReadOnlyCollection_T__o* __this, int32_t index, const MethodInfo_169D308* method);
- System.Collections.Generic.ArraySortHelper<GOEEntityMoveToSync.MoveSyncPacket>$$Sort | Address=31253796 | Signature=void System_Collections_Generic_ArraySortHelper_GOEEntityMoveToSync_MoveSyncPacket___Sort (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* keys, int32_t index, int32_t length, System_Collections_Generic_IComparer_T__o* comparer, const MethodInfo_1DCE524* method);
- System.Collections.Generic.ArraySortHelper<GOEEntityMoveToSync.MoveSyncPacket>$$BinarySearch | Address=31254576 | Signature=int32_t System_Collections_Generic_ArraySortHelper_GOEEntityMoveToSync_MoveSyncPacket___BinarySearch (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t index, int32_t length, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, System_Collections_Generic_IComparer_T__o* comparer, const MethodInfo_1DCE830* method);
- System.Collections.Generic.ArraySortHelper<GOEEntityMoveToSync.MoveSyncPacket>$$Sort | Address=31255044 | Signature=void System_Collections_Generic_ArraySortHelper_GOEEntityMoveToSync_MoveSyncPacket___Sort (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* keys, int32_t index, int32_t length, System_Comparison_T__o* comparer, const MethodInfo_1DCEA04* method);
- System.Collections.Generic.ArraySortHelper<GOEEntityMoveToSync.MoveSyncPacket>$$InternalBinarySearch | Address=31255448 | Signature=int32_t System_Collections_Generic_ArraySortHelper_GOEEntityMoveToSync_MoveSyncPacket___InternalBinarySearch (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t index, int32_t length, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, System_Collections_Generic_IComparer_T__o* comparer, const MethodInfo_1DCEB98* method);
- System.Collections.Generic.ArraySortHelper<GOEEntityMoveToSync.MoveSyncPacket>$$SwapIfGreater | Address=31255888 | Signature=void System_Collections_Generic_ArraySortHelper_GOEEntityMoveToSync_MoveSyncPacket___SwapIfGreater (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* keys, System_Comparison_T__o* comparer, int32_t a, int32_t b, const MethodInfo_1DCED50* method);
- System.Collections.Generic.ArraySortHelper<GOEEntityMoveToSync.MoveSyncPacket>$$Swap | Address=31256308 | Signature=void System_Collections_Generic_ArraySortHelper_GOEEntityMoveToSync_MoveSyncPacket___Swap (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* a, int32_t i, int32_t j, const MethodInfo_1DCEEF4* method);
- System.Collections.Generic.ArraySortHelper<GOEEntityMoveToSync.MoveSyncPacket>$$IntrospectiveSort | Address=31256492 | Signature=void System_Collections_Generic_ArraySortHelper_GOEEntityMoveToSync_MoveSyncPacket___IntrospectiveSort (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* keys, int32_t left, int32_t length, System_Comparison_T__o* comparer, const MethodInfo_1DCEFAC* method);
- System.Collections.Generic.ArraySortHelper<GOEEntityMoveToSync.MoveSyncPacket>$$IntroSort | Address=31256732 | Signature=void System_Collections_Generic_ArraySortHelper_GOEEntityMoveToSync_MoveSyncPacket___IntroSort (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* keys, int32_t lo, int32_t hi, int32_t depthLimit, System_Comparison_T__o* comparer, const MethodInfo_1DCF09C* method);
- System.Collections.Generic.ArraySortHelper<GOEEntityMoveToSync.MoveSyncPacket>$$PickPivotAndPartition | Address=31257644 | Signature=int32_t System_Collections_Generic_ArraySortHelper_GOEEntityMoveToSync_MoveSyncPacket___PickPivotAndPartition (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* keys, int32_t lo, int32_t hi, System_Comparison_T__o* comparer, const MethodInfo_1DCF42C* method);
- System.Collections.Generic.ArraySortHelper<GOEEntityMoveToSync.MoveSyncPacket>$$Heapsort | Address=31258688 | Signature=void System_Collections_Generic_ArraySortHelper_GOEEntityMoveToSync_MoveSyncPacket___Heapsort (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* keys, int32_t lo, int32_t hi, System_Comparison_T__o* comparer, const MethodInfo_1DCF840* method);
- System.Collections.Generic.ArraySortHelper<GOEEntityMoveToSync.MoveSyncPacket>$$DownHeap | Address=31259092 | Signature=void System_Collections_Generic_ArraySortHelper_GOEEntityMoveToSync_MoveSyncPacket___DownHeap (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* keys, int32_t i, int32_t n, int32_t lo, System_Comparison_T__o* comparer, const MethodInfo_1DCF9D4* method);
- System.Collections.Generic.ArraySortHelper<GOEEntityMoveToSync.MoveSyncPacket>$$InsertionSort | Address=31259820 | Signature=void System_Collections_Generic_ArraySortHelper_GOEEntityMoveToSync_MoveSyncPacket___InsertionSort (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* keys, int32_t lo, int32_t hi, System_Comparison_T__o* comparer, const MethodInfo_1DCFCAC* method);
- System.Collections.Generic.Comparer<GOEEntityMoveToSync.MoveSyncPacket>$$get_Default | Address=27038416 | Signature=System_Collections_Generic_Comparer_T__o* System_Collections_Generic_Comparer_GOEEntityMoveToSync_MoveSyncPacket___get_Default (const MethodInfo_19C92D0* method);
- System.Collections.Generic.Comparer<GOEEntityMoveToSync.MoveSyncPacket>$$CreateComparer | Address=27038644 | Signature=System_Collections_Generic_Comparer_T__o* System_Collections_Generic_Comparer_GOEEntityMoveToSync_MoveSyncPacket___CreateComparer (const MethodInfo_19C93B4* method);
- System.Collections.Generic.Comparer<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IComparer.Compare | Address=27039716 | Signature=int32_t System_Collections_Generic_Comparer_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IComparer_Compare (System_Collections_Generic_Comparer_T__o* __this, Il2CppObject* x, Il2CppObject* y, const MethodInfo_19C97E4* method);
- System.Collections.Generic.Comparer<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=27040144 | Signature=void System_Collections_Generic_Comparer_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_Comparer_T__o* __this, const MethodInfo_19C9990* method);
- System.Collections.Generic.GenericComparer<GOEEntityMoveToSync.MoveSyncPacket>$$Compare | Address=29517356 | Signature=int32_t System_Collections_Generic_GenericComparer_GOEEntityMoveToSync_MoveSyncPacket___Compare (System_Collections_Generic_GenericComparer_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o x, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o y, const MethodInfo_1C2662C* method);
- System.Collections.Generic.GenericComparer<GOEEntityMoveToSync.MoveSyncPacket>$$Equals | Address=29517412 | Signature=bool System_Collections_Generic_GenericComparer_GOEEntityMoveToSync_MoveSyncPacket___Equals (System_Collections_Generic_GenericComparer_T__o* __this, Il2CppObject* obj, const MethodInfo_1C26664* method);
- System.Collections.Generic.GenericComparer<GOEEntityMoveToSync.MoveSyncPacket>$$GetHashCode | Address=29517488 | Signature=int32_t System_Collections_Generic_GenericComparer_GOEEntityMoveToSync_MoveSyncPacket___GetHashCode (System_Collections_Generic_GenericComparer_T__o* __this, const MethodInfo_1C266B0* method);
- System.Collections.Generic.GenericComparer<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=29517552 | Signature=void System_Collections_Generic_GenericComparer_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_GenericComparer_T__o* __this, const MethodInfo_1C266F0* method);
- System.Collections.Generic.ObjectComparer<GOEEntityMoveToSync.MoveSyncPacket>$$Compare | Address=18070144 | Signature=int32_t System_Collections_Generic_ObjectComparer_GOEEntityMoveToSync_MoveSyncPacket___Compare (System_Collections_Generic_ObjectComparer_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o x, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o y, const MethodInfo_113BA80* method);
- System.Collections.Generic.ObjectComparer<GOEEntityMoveToSync.MoveSyncPacket>$$Equals | Address=18070416 | Signature=bool System_Collections_Generic_ObjectComparer_GOEEntityMoveToSync_MoveSyncPacket___Equals (System_Collections_Generic_ObjectComparer_T__o* __this, Il2CppObject* obj, const MethodInfo_113BB90* method);
- System.Collections.Generic.ObjectComparer<GOEEntityMoveToSync.MoveSyncPacket>$$GetHashCode | Address=18070492 | Signature=int32_t System_Collections_Generic_ObjectComparer_GOEEntityMoveToSync_MoveSyncPacket___GetHashCode (System_Collections_Generic_ObjectComparer_T__o* __this, const MethodInfo_113BBDC* method);
- System.Collections.Generic.ObjectComparer<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=18070556 | Signature=void System_Collections_Generic_ObjectComparer_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_ObjectComparer_T__o* __this, const MethodInfo_113BC1C* method);
- System.Collections.Generic.EqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$get_Default | Address=34308344 | Signature=System_Collections_Generic_EqualityComparer_T__o* System_Collections_Generic_EqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___get_Default (const MethodInfo_20B80F8* method);
- System.Collections.Generic.EqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$CreateComparer | Address=34308572 | Signature=System_Collections_Generic_EqualityComparer_T__o* System_Collections_Generic_EqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___CreateComparer (const MethodInfo_20B81DC* method);
- System.Collections.Generic.EqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$IndexOf | Address=34310328 | Signature=int32_t System_Collections_Generic_EqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___IndexOf (System_Collections_Generic_EqualityComparer_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, int32_t startIndex, int32_t count, const MethodInfo_20B88B8* method);
- System.Collections.Generic.EqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$LastIndexOf | Address=34310580 | Signature=int32_t System_Collections_Generic_EqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___LastIndexOf (System_Collections_Generic_EqualityComparer_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, int32_t startIndex, int32_t count, const MethodInfo_20B89B4* method);
- System.Collections.Generic.EqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEqualityComparer.GetHashCode | Address=34310820 | Signature=int32_t System_Collections_Generic_EqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEqualityComparer_GetHashCode (System_Collections_Generic_EqualityComparer_T__o* __this, Il2CppObject* obj, const MethodInfo_20B8AA4* method);
- System.Collections.Generic.EqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEqualityComparer.Equals | Address=34311068 | Signature=bool System_Collections_Generic_EqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEqualityComparer_Equals (System_Collections_Generic_EqualityComparer_T__o* __this, Il2CppObject* x, Il2CppObject* y, const MethodInfo_20B8B9C* method);
- System.Collections.Generic.EqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=34311500 | Signature=void System_Collections_Generic_EqualityComparer_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_EqualityComparer_T__o* __this, const MethodInfo_20B8D4C* method);
- System.Collections.Generic.GenericEqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$Equals | Address=29544464 | Signature=bool System_Collections_Generic_GenericEqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___Equals (System_Collections_Generic_GenericEqualityComparer_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o x, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o y, const MethodInfo_1C2D010* method);
- System.Collections.Generic.GenericEqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$GetHashCode | Address=29544524 | Signature=int32_t System_Collections_Generic_GenericEqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___GetHashCode (System_Collections_Generic_GenericEqualityComparer_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o obj, const MethodInfo_1C2D04C* method);
- System.Collections.Generic.GenericEqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$IndexOf | Address=29544536 | Signature=int32_t System_Collections_Generic_GenericEqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___IndexOf (System_Collections_Generic_GenericEqualityComparer_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, int32_t startIndex, int32_t count, const MethodInfo_1C2D058* method);
- System.Collections.Generic.GenericEqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$LastIndexOf | Address=29544712 | Signature=int32_t System_Collections_Generic_GenericEqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___LastIndexOf (System_Collections_Generic_GenericEqualityComparer_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, int32_t startIndex, int32_t count, const MethodInfo_1C2D108* method);
- System.Collections.Generic.GenericEqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$Equals | Address=29544876 | Signature=bool System_Collections_Generic_GenericEqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___Equals (System_Collections_Generic_GenericEqualityComparer_T__o* __this, Il2CppObject* obj, const MethodInfo_1C2D1AC* method);
- System.Collections.Generic.GenericEqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$GetHashCode | Address=29544952 | Signature=int32_t System_Collections_Generic_GenericEqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___GetHashCode (System_Collections_Generic_GenericEqualityComparer_T__o* __this, const MethodInfo_1C2D1F8* method);
- System.Collections.Generic.GenericEqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=29545016 | Signature=void System_Collections_Generic_GenericEqualityComparer_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_GenericEqualityComparer_T__o* __this, const MethodInfo_1C2D238* method);
- System.Collections.Generic.ObjectEqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$Equals | Address=35511220 | Signature=bool System_Collections_Generic_ObjectEqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___Equals (System_Collections_Generic_ObjectEqualityComparer_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o x, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o y, const MethodInfo_21DDBB4* method);
- System.Collections.Generic.ObjectEqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$GetHashCode | Address=35511332 | Signature=int32_t System_Collections_Generic_ObjectEqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___GetHashCode (System_Collections_Generic_ObjectEqualityComparer_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o obj, const MethodInfo_21DDC24* method);
- System.Collections.Generic.ObjectEqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$IndexOf | Address=35511344 | Signature=int32_t System_Collections_Generic_ObjectEqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___IndexOf (System_Collections_Generic_ObjectEqualityComparer_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, int32_t startIndex, int32_t count, const MethodInfo_21DDC30* method);
- System.Collections.Generic.ObjectEqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$LastIndexOf | Address=35511584 | Signature=int32_t System_Collections_Generic_ObjectEqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___LastIndexOf (System_Collections_Generic_ObjectEqualityComparer_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, int32_t startIndex, int32_t count, const MethodInfo_21DDD20* method);
- System.Collections.Generic.ObjectEqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$Equals | Address=35511812 | Signature=bool System_Collections_Generic_ObjectEqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___Equals (System_Collections_Generic_ObjectEqualityComparer_T__o* __this, Il2CppObject* obj, const MethodInfo_21DDE04* method);
- System.Collections.Generic.ObjectEqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$GetHashCode | Address=35511888 | Signature=int32_t System_Collections_Generic_ObjectEqualityComparer_GOEEntityMoveToSync_MoveSyncPacket___GetHashCode (System_Collections_Generic_ObjectEqualityComparer_T__o* __this, const MethodInfo_21DDE50* method);
- System.Collections.Generic.ObjectEqualityComparer<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=35511952 | Signature=void System_Collections_Generic_ObjectEqualityComparer_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_ObjectEqualityComparer_T__o* __this, const MethodInfo_21DDE90* method);
- System.Collections.Generic.List.SynchronizedList<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=28436852 | Signature=void System_Collections_Generic_List_SynchronizedList_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_List_SynchronizedList_T__o* __this, System_Collections_Generic_List_T__o* list, const MethodInfo_1B1E974* method);
- System.Collections.Generic.List.SynchronizedList<GOEEntityMoveToSync.MoveSyncPacket>$$get_Count | Address=28437064 | Signature=int32_t System_Collections_Generic_List_SynchronizedList_GOEEntityMoveToSync_MoveSyncPacket___get_Count (System_Collections_Generic_List_SynchronizedList_T__o* __this, const MethodInfo_1B1EA48* method);
- System.Collections.Generic.List.SynchronizedList<GOEEntityMoveToSync.MoveSyncPacket>$$get_IsReadOnly | Address=28437308 | Signature=bool System_Collections_Generic_List_SynchronizedList_GOEEntityMoveToSync_MoveSyncPacket___get_IsReadOnly (System_Collections_Generic_List_SynchronizedList_T__o* __this, const MethodInfo_1B1EB3C* method);
- System.Collections.Generic.List.SynchronizedList<GOEEntityMoveToSync.MoveSyncPacket>$$Add | Address=28437468 | Signature=void System_Collections_Generic_List_SynchronizedList_GOEEntityMoveToSync_MoveSyncPacket___Add (System_Collections_Generic_List_SynchronizedList_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1B1EBDC* method);
- System.Collections.Generic.List.SynchronizedList<GOEEntityMoveToSync.MoveSyncPacket>$$Clear | Address=28437740 | Signature=void System_Collections_Generic_List_SynchronizedList_GOEEntityMoveToSync_MoveSyncPacket___Clear (System_Collections_Generic_List_SynchronizedList_T__o* __this, const MethodInfo_1B1ECEC* method);
- System.Collections.Generic.List.SynchronizedList<GOEEntityMoveToSync.MoveSyncPacket>$$Contains | Address=28437968 | Signature=bool System_Collections_Generic_List_SynchronizedList_GOEEntityMoveToSync_MoveSyncPacket___Contains (System_Collections_Generic_List_SynchronizedList_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1B1EDD0* method);
- System.Collections.Generic.List.SynchronizedList<GOEEntityMoveToSync.MoveSyncPacket>$$CopyTo | Address=28438256 | Signature=void System_Collections_Generic_List_SynchronizedList_GOEEntityMoveToSync_MoveSyncPacket___CopyTo (System_Collections_Generic_List_SynchronizedList_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t arrayIndex, const MethodInfo_1B1EEF0* method);
- System.Collections.Generic.List.SynchronizedList<GOEEntityMoveToSync.MoveSyncPacket>$$Remove | Address=28438508 | Signature=bool System_Collections_Generic_List_SynchronizedList_GOEEntityMoveToSync_MoveSyncPacket___Remove (System_Collections_Generic_List_SynchronizedList_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1B1EFEC* method);
- System.Collections.Generic.List.SynchronizedList<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEnumerable.GetEnumerator | Address=28438796 | Signature=System_Collections_IEnumerator_o* System_Collections_Generic_List_SynchronizedList_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEnumerable_GetEnumerator (System_Collections_Generic_List_SynchronizedList_T__o* __this, const MethodInfo_1B1F10C* method);
- System.Collections.Generic.List.SynchronizedList<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.Generic.IEnumerable<T>.GetEnumerator | Address=28439120 | Signature=System_Collections_Generic_IEnumerator_T__o* System_Collections_Generic_List_SynchronizedList_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_Generic_IEnumerable_T__GetEnumerator (System_Collections_Generic_List_SynchronizedList_T__o* __this, const MethodInfo_1B1F250* method);
- System.Collections.Generic.List.SynchronizedList<GOEEntityMoveToSync.MoveSyncPacket>$$get_Item | Address=28439468 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Collections_Generic_List_SynchronizedList_GOEEntityMoveToSync_MoveSyncPacket___get_Item (System_Collections_Generic_List_SynchronizedList_T__o* __this, int32_t index, const MethodInfo_1B1F3AC* method);
- System.Collections.Generic.List.SynchronizedList<GOEEntityMoveToSync.MoveSyncPacket>$$set_Item | Address=28439776 | Signature=void System_Collections_Generic_List_SynchronizedList_GOEEntityMoveToSync_MoveSyncPacket___set_Item (System_Collections_Generic_List_SynchronizedList_T__o* __this, int32_t index, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, const MethodInfo_1B1F4E0* method);
- System.Collections.Generic.List.SynchronizedList<GOEEntityMoveToSync.MoveSyncPacket>$$IndexOf | Address=28440064 | Signature=int32_t System_Collections_Generic_List_SynchronizedList_GOEEntityMoveToSync_MoveSyncPacket___IndexOf (System_Collections_Generic_List_SynchronizedList_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1B1F600* method);
- System.Collections.Generic.List.SynchronizedList<GOEEntityMoveToSync.MoveSyncPacket>$$Insert | Address=28440352 | Signature=void System_Collections_Generic_List_SynchronizedList_GOEEntityMoveToSync_MoveSyncPacket___Insert (System_Collections_Generic_List_SynchronizedList_T__o* __this, int32_t index, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1B1F720* method);
- System.Collections.Generic.List.SynchronizedList<GOEEntityMoveToSync.MoveSyncPacket>$$RemoveAt | Address=28440640 | Signature=void System_Collections_Generic_List_SynchronizedList_GOEEntityMoveToSync_MoveSyncPacket___RemoveAt (System_Collections_Generic_List_SynchronizedList_T__o* __this, int32_t index, const MethodInfo_1B1F840* method);
- System.Collections.Generic.List.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=16972596 | Signature=void System_Collections_Generic_List_Enumerator_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_List_Enumerator_T__o __this, System_Collections_Generic_List_T__o* list, const MethodInfo_102FB34* method);
- System.Collections.Generic.List.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$Dispose | Address=16972648 | Signature=void System_Collections_Generic_List_Enumerator_GOEEntityMoveToSync_MoveSyncPacket___Dispose (System_Collections_Generic_List_Enumerator_T__o __this, const MethodInfo_102FB68* method);
- System.Collections.Generic.List.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$MoveNext | Address=16972652 | Signature=bool System_Collections_Generic_List_Enumerator_GOEEntityMoveToSync_MoveSyncPacket___MoveNext (System_Collections_Generic_List_Enumerator_T__o __this, const MethodInfo_102FB6C* method);
- System.Collections.Generic.List.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$MoveNextRare | Address=16972820 | Signature=bool System_Collections_Generic_List_Enumerator_GOEEntityMoveToSync_MoveSyncPacket___MoveNextRare (System_Collections_Generic_List_Enumerator_T__o __this, const MethodInfo_102FC14* method);
- System.Collections.Generic.List.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$get_Current | Address=16972928 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Collections_Generic_List_Enumerator_GOEEntityMoveToSync_MoveSyncPacket___get_Current (System_Collections_Generic_List_Enumerator_T__o __this, const MethodInfo_102FC80* method);
- System.Collections.Generic.List.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEnumerator.get_Current | Address=16972948 | Signature=Il2CppObject* System_Collections_Generic_List_Enumerator_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEnumerator_get_Current (System_Collections_Generic_List_Enumerator_T__o __this, const MethodInfo_102FC94* method);
- System.Collections.Generic.List.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEnumerator.Reset | Address=16973136 | Signature=void System_Collections_Generic_List_Enumerator_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEnumerator_Reset (System_Collections_Generic_List_Enumerator_T__o __this, const MethodInfo_102FD50* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=37167700 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_List_T__o* __this, const MethodInfo_2372254* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=37167904 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_List_T__o* __this, int32_t capacity, const MethodInfo_2372320* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=37168192 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_List_T__o* __this, System_Collections_Generic_IEnumerable_T__o* collection, const MethodInfo_2372440* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$get_Capacity | Address=37169672 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___get_Capacity (System_Collections_Generic_List_T__o* __this, const MethodInfo_2372A08* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$set_Capacity | Address=37169700 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___set_Capacity (System_Collections_Generic_List_T__o* __this, int32_t value, const MethodInfo_2372A24* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$get_Count | Address=37170036 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___get_Count (System_Collections_Generic_List_T__o* __this, const MethodInfo_2372B74* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.get_IsFixedSize | Address=37170044 | Signature=bool System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_get_IsFixedSize (System_Collections_Generic_List_T__o* __this, const MethodInfo_2372B7C* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.Generic.ICollection<T>.get_IsReadOnly | Address=37170052 | Signature=bool System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_Generic_ICollection_T__get_IsReadOnly (System_Collections_Generic_List_T__o* __this, const MethodInfo_2372B84* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.get_IsReadOnly | Address=37170060 | Signature=bool System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_get_IsReadOnly (System_Collections_Generic_List_T__o* __this, const MethodInfo_2372B8C* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.ICollection.get_IsSynchronized | Address=37170068 | Signature=bool System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_ICollection_get_IsSynchronized (System_Collections_Generic_List_T__o* __this, const MethodInfo_2372B94* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.ICollection.get_SyncRoot | Address=37170076 | Signature=Il2CppObject* System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_ICollection_get_SyncRoot (System_Collections_Generic_List_T__o* __this, const MethodInfo_2372B9C* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$get_Item | Address=37170192 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___get_Item (System_Collections_Generic_List_T__o* __this, int32_t index, const MethodInfo_2372C10* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$set_Item | Address=37170284 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___set_Item (System_Collections_Generic_List_T__o* __this, int32_t index, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, const MethodInfo_2372C6C* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$IsCompatibleObject | Address=37170460 | Signature=bool System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___IsCompatibleObject (Il2CppObject* value, const MethodInfo_2372D1C* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.get_Item | Address=37170664 | Signature=Il2CppObject* System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_get_Item (System_Collections_Generic_List_T__o* __this, int32_t index, const MethodInfo_2372DE8* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.set_Item | Address=37170804 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_set_Item (System_Collections_Generic_List_T__o* __this, int32_t index, Il2CppObject* value, const MethodInfo_2372E74* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$Add | Address=37171240 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___Add (System_Collections_Generic_List_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_2373028* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.Add | Address=37171448 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_Add (System_Collections_Generic_List_T__o* __this, Il2CppObject* item, const MethodInfo_23730F8* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$AddRange | Address=37171908 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___AddRange (System_Collections_Generic_List_T__o* __this, System_Collections_Generic_IEnumerable_T__o* collection, const MethodInfo_23732C4* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$AsReadOnly | Address=37171956 | Signature=System_Collections_ObjectModel_ReadOnlyCollection_T__o* System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___AsReadOnly (System_Collections_Generic_List_T__o* __this, const MethodInfo_23732F4* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$BinarySearch | Address=37172064 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___BinarySearch (System_Collections_Generic_List_T__o* __this, int32_t index, int32_t count, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, System_Collections_Generic_IComparer_T__o* comparer, const MethodInfo_2373360* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$BinarySearch | Address=37172288 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___BinarySearch (System_Collections_Generic_List_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_2373440* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$BinarySearch | Address=37172444 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___BinarySearch (System_Collections_Generic_List_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, System_Collections_Generic_IComparer_T__o* comparer, const MethodInfo_23734DC* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$Clear | Address=37172604 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___Clear (System_Collections_Generic_List_T__o* __this, const MethodInfo_237357C* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$Contains | Address=37172676 | Signature=bool System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___Contains (System_Collections_Generic_List_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_23735C4* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.Contains | Address=37172952 | Signature=bool System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_Contains (System_Collections_Generic_List_T__o* __this, Il2CppObject* item, const MethodInfo_23736D8* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$CopyTo | Address=37173284 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___CopyTo (System_Collections_Generic_List_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, const MethodInfo_2373824* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.ICollection.CopyTo | Address=37173324 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_ICollection_CopyTo (System_Collections_Generic_List_T__o* __this, System_Array_o* array, int32_t arrayIndex, const MethodInfo_237384C* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$CopyTo | Address=37173564 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___CopyTo (System_Collections_Generic_List_T__o* __this, int32_t index, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t arrayIndex, int32_t count, const MethodInfo_237393C* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$CopyTo | Address=37173676 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___CopyTo (System_Collections_Generic_List_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t arrayIndex, const MethodInfo_23739AC* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$EnsureCapacity | Address=37173708 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___EnsureCapacity (System_Collections_Generic_List_T__o* __this, int32_t min, const MethodInfo_23739CC* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$Exists | Address=37173800 | Signature=bool System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___Exists (System_Collections_Generic_List_T__o* __this, System_Predicate_T__o* match, const MethodInfo_2373A28* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$Find | Address=37173852 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___Find (System_Collections_Generic_List_T__o* __this, System_Predicate_T__o* match, const MethodInfo_2373A5C* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$FindAll | Address=37174136 | Signature=System_Collections_Generic_List_T__o* System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___FindAll (System_Collections_Generic_List_T__o* __this, System_Predicate_T__o* match, const MethodInfo_2373B78* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$FindIndex | Address=37174524 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___FindIndex (System_Collections_Generic_List_T__o* __this, System_Predicate_T__o* match, const MethodInfo_2373CFC* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$FindIndex | Address=37174572 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___FindIndex (System_Collections_Generic_List_T__o* __this, int32_t startIndex, System_Predicate_T__o* match, const MethodInfo_2373D2C* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$FindIndex | Address=37174624 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___FindIndex (System_Collections_Generic_List_T__o* __this, int32_t startIndex, int32_t count, System_Predicate_T__o* match, const MethodInfo_2373D60* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$FindLast | Address=37174936 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___FindLast (System_Collections_Generic_List_T__o* __this, System_Predicate_T__o* match, const MethodInfo_2373E98* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$FindLastIndex | Address=37175204 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___FindLastIndex (System_Collections_Generic_List_T__o* __this, System_Predicate_T__o* match, const MethodInfo_2373FA4* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$FindLastIndex | Address=37175252 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___FindLastIndex (System_Collections_Generic_List_T__o* __this, int32_t startIndex, System_Predicate_T__o* match, const MethodInfo_2373FD4* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$FindLastIndex | Address=37175300 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___FindLastIndex (System_Collections_Generic_List_T__o* __this, int32_t startIndex, int32_t count, System_Predicate_T__o* match, const MethodInfo_2374004* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$ForEach | Address=37175624 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___ForEach (System_Collections_Generic_List_T__o* __this, System_Action_T__o* action, const MethodInfo_2374148* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$GetEnumerator | Address=37176024 | Signature=System_Collections_Generic_List_Enumerator_T__o System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___GetEnumerator (System_Collections_Generic_List_T__o* __this, const MethodInfo_23742D8* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.Generic.IEnumerable<T>.GetEnumerator | Address=37176132 | Signature=System_Collections_Generic_IEnumerator_T__o* System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_Generic_IEnumerable_T__GetEnumerator (System_Collections_Generic_List_T__o* __this, const MethodInfo_2374344* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEnumerable.GetEnumerator | Address=37176268 | Signature=System_Collections_IEnumerator_o* System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEnumerable_GetEnumerator (System_Collections_Generic_List_T__o* __this, const MethodInfo_23743CC* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$GetRange | Address=37176404 | Signature=System_Collections_Generic_List_T__o* System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___GetRange (System_Collections_Generic_List_T__o* __this, int32_t index, int32_t count, const MethodInfo_2374454* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$IndexOf | Address=37176644 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___IndexOf (System_Collections_Generic_List_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_2374544* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.IndexOf | Address=37176744 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_IndexOf (System_Collections_Generic_List_T__o* __this, Il2CppObject* item, const MethodInfo_23745A8* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$IndexOf | Address=37177072 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___IndexOf (System_Collections_Generic_List_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, int32_t index, const MethodInfo_23746F0* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$IndexOf | Address=37177232 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___IndexOf (System_Collections_Generic_List_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, int32_t index, int32_t count, const MethodInfo_2374790* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$Insert | Address=37177436 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___Insert (System_Collections_Generic_List_T__o* __this, int32_t index, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_237485C* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.Insert | Address=37177716 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_Insert (System_Collections_Generic_List_T__o* __this, int32_t index, Il2CppObject* item, const MethodInfo_2374974* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$InsertRange | Address=37178152 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___InsertRange (System_Collections_Generic_List_T__o* __this, int32_t index, System_Collections_Generic_IEnumerable_T__o* collection, const MethodInfo_2374B28* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$LastIndexOf | Address=37179508 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___LastIndexOf (System_Collections_Generic_List_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_2375074* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$LastIndexOf | Address=37179612 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___LastIndexOf (System_Collections_Generic_List_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, int32_t index, const MethodInfo_23750DC* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$LastIndexOf | Address=37179768 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___LastIndexOf (System_Collections_Generic_List_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, int32_t index, int32_t count, const MethodInfo_2375178* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$Remove | Address=37180076 | Signature=bool System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___Remove (System_Collections_Generic_List_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_23752AC* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IList.Remove | Address=37180228 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IList_Remove (System_Collections_Generic_List_T__o* __this, Il2CppObject* item, const MethodInfo_2375344* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$RemoveAll | Address=37180548 | Signature=int32_t System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___RemoveAll (System_Collections_Generic_List_T__o* __this, System_Predicate_T__o* match, const MethodInfo_2375484* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$RemoveAt | Address=37181100 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___RemoveAt (System_Collections_Generic_List_T__o* __this, int32_t index, const MethodInfo_23756AC* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$RemoveRange | Address=37181308 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___RemoveRange (System_Collections_Generic_List_T__o* __this, int32_t index, int32_t count, const MethodInfo_237577C* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$Reverse | Address=37181512 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___Reverse (System_Collections_Generic_List_T__o* __this, const MethodInfo_2375848* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$Reverse | Address=37181600 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___Reverse (System_Collections_Generic_List_T__o* __this, int32_t index, int32_t count, const MethodInfo_23758A0* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$Sort | Address=37181768 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___Sort (System_Collections_Generic_List_T__o* __this, const MethodInfo_2375948* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$Sort | Address=37181860 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___Sort (System_Collections_Generic_List_T__o* __this, System_Collections_Generic_IComparer_T__o* comparer, const MethodInfo_23759A4* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$Sort | Address=37181964 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___Sort (System_Collections_Generic_List_T__o* __this, int32_t index, int32_t count, System_Collections_Generic_IComparer_T__o* comparer, const MethodInfo_2375A0C* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$Sort | Address=37182148 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___Sort (System_Collections_Generic_List_T__o* __this, System_Comparison_T__o* comparison, const MethodInfo_2375AC4* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$ToArray | Address=37182260 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___ToArray (System_Collections_Generic_List_T__o* __this, const MethodInfo_2375B34* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$TrimExcess | Address=37182380 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___TrimExcess (System_Collections_Generic_List_T__o* __this, const MethodInfo_2375BAC* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$TrueForAll | Address=37182484 | Signature=bool System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___TrueForAll (System_Collections_Generic_List_T__o* __this, System_Predicate_T__o* match, const MethodInfo_2375C14* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$Synchronized | Address=37182720 | Signature=System_Collections_Generic_IList_T__o* System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket___Synchronized (System_Collections_Generic_List_T__o* list, const MethodInfo_2375D00* method);
- System.Collections.Generic.List<GOEEntityMoveToSync.MoveSyncPacket>$$.cctor | Address=37182904 | Signature=void System_Collections_Generic_List_GOEEntityMoveToSync_MoveSyncPacket____cctor (const MethodInfo_2375DB8* method);
- MS.Internal.Xml.XPath.DescendantOverDescendantQuery$$MoveToFirstChild | Address=18782252 | Signature=bool MS_Internal_Xml_XPath_DescendantOverDescendantQuery__MoveToFirstChild (MS_Internal_Xml_XPath_DescendantOverDescendantQuery_o* __this, const MethodInfo* method);
- MS.Internal.Xml.Cache.XPathDocumentNavigator$$MoveToFirstAttribute | Address=18634520 | Signature=bool MS_Internal_Xml_Cache_XPathDocumentNavigator__MoveToFirstAttribute (MS_Internal_Xml_Cache_XPathDocumentNavigator_o* __this, const MethodInfo* method);
- MS.Internal.Xml.Cache.XPathDocumentNavigator$$MoveToNextAttribute | Address=18634680 | Signature=bool MS_Internal_Xml_Cache_XPathDocumentNavigator__MoveToNextAttribute (MS_Internal_Xml_Cache_XPathDocumentNavigator_o* __this, const MethodInfo* method);
- MS.Internal.Xml.Cache.XPathDocumentNavigator$$MoveToAttribute | Address=18634832 | Signature=bool MS_Internal_Xml_Cache_XPathDocumentNavigator__MoveToAttribute (MS_Internal_Xml_Cache_XPathDocumentNavigator_o* __this, System_String_o* localName, System_String_o* namespaceURI, const MethodInfo* method);
- MS.Internal.Xml.Cache.XPathDocumentNavigator$$MoveToFirstNamespace | Address=18635360 | Signature=bool MS_Internal_Xml_Cache_XPathDocumentNavigator__MoveToFirstNamespace (MS_Internal_Xml_Cache_XPathDocumentNavigator_o* __this, int32_t namespaceScope, const MethodInfo* method);
- MS.Internal.Xml.Cache.XPathDocumentNavigator$$MoveToNextNamespace | Address=18636096 | Signature=bool MS_Internal_Xml_Cache_XPathDocumentNavigator__MoveToNextNamespace (MS_Internal_Xml_Cache_XPathDocumentNavigator_o* __this, int32_t scope, const MethodInfo* method);
- MS.Internal.Xml.Cache.XPathDocumentNavigator$$MoveToNext | Address=18636372 | Signature=bool MS_Internal_Xml_Cache_XPathDocumentNavigator__MoveToNext (MS_Internal_Xml_Cache_XPathDocumentNavigator_o* __this, const MethodInfo* method);
- MS.Internal.Xml.Cache.XPathDocumentNavigator$$MoveToFirstChild | Address=18636512 | Signature=bool MS_Internal_Xml_Cache_XPathDocumentNavigator__MoveToFirstChild (MS_Internal_Xml_Cache_XPathDocumentNavigator_o* __this, const MethodInfo* method);
- MS.Internal.Xml.Cache.XPathDocumentNavigator$$MoveToParent | Address=18636912 | Signature=bool MS_Internal_Xml_Cache_XPathDocumentNavigator__MoveToParent (MS_Internal_Xml_Cache_XPathDocumentNavigator_o* __this, const MethodInfo* method);
- MS.Internal.Xml.Cache.XPathDocumentNavigator$$MoveTo | Address=18637056 | Signature=bool MS_Internal_Xml_Cache_XPathDocumentNavigator__MoveTo (MS_Internal_Xml_Cache_XPathDocumentNavigator_o* __this, System_Xml_XPath_XPathNavigator_o* other, const MethodInfo* method);
- MS.Internal.Xml.Cache.XPathDocumentNavigator$$MoveToId | Address=18637212 | Signature=bool MS_Internal_Xml_Cache_XPathDocumentNavigator__MoveToId (MS_Internal_Xml_Cache_XPathDocumentNavigator_o* __this, System_String_o* id, const MethodInfo* method);
- MS.Internal.Xml.Cache.XPathDocumentNavigator$$MoveToRoot | Address=18637516 | Signature=void MS_Internal_Xml_Cache_XPathDocumentNavigator__MoveToRoot (MS_Internal_Xml_Cache_XPathDocumentNavigator_o* __this, const MethodInfo* method);
- MS.Internal.Xml.Cache.XPathDocumentNavigator$$MoveToChild | Address=18637668 | Signature=bool MS_Internal_Xml_Cache_XPathDocumentNavigator__MoveToChild (MS_Internal_Xml_Cache_XPathDocumentNavigator_o* __this, System_String_o* localName, System_String_o* namespaceURI, const MethodInfo* method);
- MS.Internal.Xml.Cache.XPathDocumentNavigator$$MoveToNext | Address=18638100 | Signature=bool MS_Internal_Xml_Cache_XPathDocumentNavigator__MoveToNext (MS_Internal_Xml_Cache_XPathDocumentNavigator_o* __this, System_String_o* localName, System_String_o* namespaceURI, const MethodInfo* method);
- MS.Internal.Xml.Cache.XPathDocumentNavigator$$MoveToChild | Address=18638448 | Signature=bool MS_Internal_Xml_Cache_XPathDocumentNavigator__MoveToChild (MS_Internal_Xml_Cache_XPathDocumentNavigator_o* __this, int32_t type, const MethodInfo* method);
- MS.Internal.Xml.Cache.XPathDocumentNavigator$$MoveToNext | Address=18638980 | Signature=bool MS_Internal_Xml_Cache_XPathDocumentNavigator__MoveToNext (MS_Internal_Xml_Cache_XPathDocumentNavigator_o* __this, int32_t type, const MethodInfo* method);
- MS.Internal.Xml.Cache.XPathDocumentNavigator$$MoveToFollowing | Address=18639300 | Signature=bool MS_Internal_Xml_Cache_XPathDocumentNavigator__MoveToFollowing (MS_Internal_Xml_Cache_XPathDocumentNavigator_o* __this, System_String_o* localName, System_String_o* namespaceURI, System_Xml_XPath_XPathNavigator_o* end, const MethodInfo* method);
- MS.Internal.Xml.Cache.XPathDocumentNavigator$$MoveToFollowing | Address=18640448 | Signature=bool MS_Internal_Xml_Cache_XPathDocumentNavigator__MoveToFollowing (MS_Internal_Xml_Cache_XPathDocumentNavigator_o* __this, int32_t type, System_Xml_XPath_XPathNavigator_o* end, const MethodInfo* method);
- System.Xml.XmlSqlBinaryReader$$MoveToAttribute | Address=29732608 | Signature=bool System_Xml_XmlSqlBinaryReader__MoveToAttribute (System_Xml_XmlSqlBinaryReader_o* __this, System_String_o* name, const MethodInfo* method);
- System.Xml.XmlSqlBinaryReader$$MoveToAttribute | Address=29733004 | Signature=void System_Xml_XmlSqlBinaryReader__MoveToAttribute (System_Xml_XmlSqlBinaryReader_o* __this, int32_t i, const MethodInfo* method);
- System.Xml.XmlSqlBinaryReader$$MoveToFirstAttribute | Address=29733184 | Signature=bool System_Xml_XmlSqlBinaryReader__MoveToFirstAttribute (System_Xml_XmlSqlBinaryReader_o* __this, const MethodInfo* method);
- System.Xml.XmlSqlBinaryReader$$MoveToNextAttribute | Address=29733308 | Signature=bool System_Xml_XmlSqlBinaryReader__MoveToNextAttribute (System_Xml_XmlSqlBinaryReader_o* __this, const MethodInfo* method);
- System.Xml.XmlSqlBinaryReader$$MoveToElement | Address=29733452 | Signature=bool System_Xml_XmlSqlBinaryReader__MoveToElement (System_Xml_XmlSqlBinaryReader_o* __this, const MethodInfo* method);
- System.Xml.ReadContentAsBinaryHelper$$MoveToNextContentNode | Address=14339800 | Signature=bool System_Xml_ReadContentAsBinaryHelper__MoveToNextContentNode (System_Xml_ReadContentAsBinaryHelper_o* __this, bool moveIfOnContentNode, const MethodInfo* method);
- System.Xml.XmlAsyncCheckReader$$MoveToAttribute | Address=19812224 | Signature=bool System_Xml_XmlAsyncCheckReader__MoveToAttribute (System_Xml_XmlAsyncCheckReader_o* __this, System_String_o* name, const MethodInfo* method);
- System.Xml.XmlAsyncCheckReader$$MoveToAttribute | Address=19812288 | Signature=void System_Xml_XmlAsyncCheckReader__MoveToAttribute (System_Xml_XmlAsyncCheckReader_o* __this, int32_t i, const MethodInfo* method);
- System.Xml.XmlAsyncCheckReader$$MoveToFirstAttribute | Address=19812352 | Signature=bool System_Xml_XmlAsyncCheckReader__MoveToFirstAttribute (System_Xml_XmlAsyncCheckReader_o* __this, const MethodInfo* method);
- System.Xml.XmlAsyncCheckReader$$MoveToNextAttribute | Address=19812408 | Signature=bool System_Xml_XmlAsyncCheckReader__MoveToNextAttribute (System_Xml_XmlAsyncCheckReader_o* __this, const MethodInfo* method);
- System.Xml.XmlAsyncCheckReader$$MoveToElement | Address=19812464 | Signature=bool System_Xml_XmlAsyncCheckReader__MoveToElement (System_Xml_XmlAsyncCheckReader_o* __this, const MethodInfo* method);
- System.Xml.XmlAsyncCheckReader$$MoveToContent | Address=19813288 | Signature=int32_t System_Xml_XmlAsyncCheckReader__MoveToContent (System_Xml_XmlAsyncCheckReader_o* __this, const MethodInfo* method);
- System.Xml.XmlReader$$MoveToAttribute | Address=14152020 | Signature=void System_Xml_XmlReader__MoveToAttribute (System_Xml_XmlReader_o* __this, int32_t i, const MethodInfo* method);
- System.Xml.XmlReader$$MoveToContent | Address=14153228 | Signature=int32_t System_Xml_XmlReader__MoveToContent (System_Xml_XmlReader_o* __this, const MethodInfo* method);
- System.Xml.XmlTextReader$$MoveToAttribute | Address=33155216 | Signature=bool System_Xml_XmlTextReader__MoveToAttribute (System_Xml_XmlTextReader_o* __this, System_String_o* name, const MethodInfo* method);
- System.Xml.XmlTextReader$$MoveToAttribute | Address=33155252 | Signature=void System_Xml_XmlTextReader__MoveToAttribute (System_Xml_XmlTextReader_o* __this, int32_t i, const MethodInfo* method);
- System.Xml.XmlTextReader$$MoveToFirstAttribute | Address=33155288 | Signature=bool System_Xml_XmlTextReader__MoveToFirstAttribute (System_Xml_XmlTextReader_o* __this, const MethodInfo* method);
- System.Xml.XmlTextReader$$MoveToNextAttribute | Address=33155324 | Signature=bool System_Xml_XmlTextReader__MoveToNextAttribute (System_Xml_XmlTextReader_o* __this, const MethodInfo* method);
- System.Xml.XmlTextReader$$MoveToElement | Address=33155360 | Signature=bool System_Xml_XmlTextReader__MoveToElement (System_Xml_XmlTextReader_o* __this, const MethodInfo* method);
- System.Xml.XmlTextReaderImpl$$MoveToAttribute | Address=33167468 | Signature=bool System_Xml_XmlTextReaderImpl__MoveToAttribute (System_Xml_XmlTextReaderImpl_o* __this, System_String_o* name, const MethodInfo* method);
- System.Xml.XmlTextReaderImpl$$MoveToAttribute | Address=33167884 | Signature=void System_Xml_XmlTextReaderImpl__MoveToAttribute (System_Xml_XmlTextReaderImpl_o* __this, int32_t i, const MethodInfo* method);
- System.Xml.XmlTextReaderImpl$$MoveToFirstAttribute | Address=33168096 | Signature=bool System_Xml_XmlTextReaderImpl__MoveToFirstAttribute (System_Xml_XmlTextReaderImpl_o* __this, const MethodInfo* method);
- System.Xml.XmlTextReaderImpl$$MoveToNextAttribute | Address=33168232 | Signature=bool System_Xml_XmlTextReaderImpl__MoveToNextAttribute (System_Xml_XmlTextReaderImpl_o* __this, const MethodInfo* method);
- System.Xml.XmlTextReaderImpl$$MoveToElement | Address=33168388 | Signature=bool System_Xml_XmlTextReaderImpl__MoveToElement (System_Xml_XmlTextReaderImpl_o* __this, const MethodInfo* method);
- System.Xml.XmlTextReaderImpl$$MoveToNextContentNode | Address=33220396 | Signature=bool System_Xml_XmlTextReaderImpl__MoveToNextContentNode (System_Xml_XmlTextReaderImpl_o* __this, bool moveIfOnContentNode, const MethodInfo* method);
- System.Xml.XmlValidatingReader$$MoveToAttribute | Address=25449160 | Signature=bool System_Xml_XmlValidatingReader__MoveToAttribute (System_Xml_XmlValidatingReader_o* __this, System_String_o* name, const MethodInfo* method);
- System.Xml.XmlValidatingReader$$MoveToFirstAttribute | Address=25449196 | Signature=bool System_Xml_XmlValidatingReader__MoveToFirstAttribute (System_Xml_XmlValidatingReader_o* __this, const MethodInfo* method);
- System.Xml.XmlValidatingReader$$MoveToNextAttribute | Address=25449232 | Signature=bool System_Xml_XmlValidatingReader__MoveToNextAttribute (System_Xml_XmlValidatingReader_o* __this, const MethodInfo* method);
- System.Xml.XmlValidatingReader$$MoveToElement | Address=25449268 | Signature=bool System_Xml_XmlValidatingReader__MoveToElement (System_Xml_XmlValidatingReader_o* __this, const MethodInfo* method);
- System.Xml.XmlValidatingReaderImpl$$MoveToAttribute | Address=25451968 | Signature=bool System_Xml_XmlValidatingReaderImpl__MoveToAttribute (System_Xml_XmlValidatingReaderImpl_o* __this, System_String_o* name, const MethodInfo* method);
- System.Xml.XmlValidatingReaderImpl$$MoveToAttribute | Address=25452044 | Signature=void System_Xml_XmlValidatingReaderImpl__MoveToAttribute (System_Xml_XmlValidatingReaderImpl_o* __this, int32_t i, const MethodInfo* method);
- System.Xml.XmlValidatingReaderImpl$$MoveToFirstAttribute | Address=25452104 | Signature=bool System_Xml_XmlValidatingReaderImpl__MoveToFirstAttribute (System_Xml_XmlValidatingReaderImpl_o* __this, const MethodInfo* method);
- System.Xml.XmlValidatingReaderImpl$$MoveToNextAttribute | Address=25452180 | Signature=bool System_Xml_XmlValidatingReaderImpl__MoveToNextAttribute (System_Xml_XmlValidatingReaderImpl_o* __this, const MethodInfo* method);
- System.Xml.XmlValidatingReaderImpl$$MoveToElement | Address=25452256 | Signature=bool System_Xml_XmlValidatingReaderImpl__MoveToElement (System_Xml_XmlValidatingReaderImpl_o* __this, const MethodInfo* method);
- System.Xml.XsdCachingReader$$MoveToAttribute | Address=21946212 | Signature=bool System_Xml_XsdCachingReader__MoveToAttribute (System_Xml_XsdCachingReader_o* __this, System_String_o* name, const MethodInfo* method);
- System.Xml.XsdCachingReader$$MoveToAttribute | Address=21946368 | Signature=void System_Xml_XsdCachingReader__MoveToAttribute (System_Xml_XsdCachingReader_o* __this, int32_t i, const MethodInfo* method);
- System.Xml.XsdCachingReader$$MoveToFirstAttribute | Address=21946532 | Signature=bool System_Xml_XsdCachingReader__MoveToFirstAttribute (System_Xml_XsdCachingReader_o* __this, const MethodInfo* method);
- System.Xml.XsdCachingReader$$MoveToNextAttribute | Address=21946612 | Signature=bool System_Xml_XsdCachingReader__MoveToNextAttribute (System_Xml_XsdCachingReader_o* __this, const MethodInfo* method);
- System.Xml.XsdCachingReader$$MoveToElement | Address=21946712 | Signature=bool System_Xml_XsdCachingReader__MoveToElement (System_Xml_XsdCachingReader_o* __this, const MethodInfo* method);
- System.Xml.XsdValidatingReader$$MoveToAttribute | Address=21967300 | Signature=bool System_Xml_XsdValidatingReader__MoveToAttribute (System_Xml_XsdValidatingReader_o* __this, System_String_o* name, const MethodInfo* method);
- System.Xml.XsdValidatingReader$$MoveToAttribute | Address=21967904 | Signature=void System_Xml_XsdValidatingReader__MoveToAttribute (System_Xml_XsdValidatingReader_o* __this, int32_t i, const MethodInfo* method);
- System.Xml.XsdValidatingReader$$MoveToFirstAttribute | Address=21968296 | Signature=bool System_Xml_XsdValidatingReader__MoveToFirstAttribute (System_Xml_XsdValidatingReader_o* __this, const MethodInfo* method);
- System.Xml.XsdValidatingReader$$MoveToNextAttribute | Address=21968616 | Signature=bool System_Xml_XsdValidatingReader__MoveToNextAttribute (System_Xml_XsdValidatingReader_o* __this, const MethodInfo* method);
- System.Xml.XsdValidatingReader$$MoveToElement | Address=21968940 | Signature=bool System_Xml_XsdValidatingReader__MoveToElement (System_Xml_XsdValidatingReader_o* __this, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToAttribute | Address=18787204 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToAttribute (System_Xml_DocumentXPathNavigator_o* __this, System_String_o* localName, System_String_o* namespaceURI, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToFirstAttribute | Address=18787600 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToFirstAttribute (System_Xml_DocumentXPathNavigator_o* __this, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToNextAttribute | Address=18787908 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToNextAttribute (System_Xml_DocumentXPathNavigator_o* __this, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToNamespace | Address=18788528 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToNamespace (System_Xml_DocumentXPathNavigator_o* __this, System_String_o* name, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToFirstNamespace | Address=18789036 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToFirstNamespace (System_Xml_DocumentXPathNavigator_o* __this, int32_t scope, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToFirstNamespaceLocal | Address=18789620 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToFirstNamespaceLocal (System_Xml_XmlAttributeCollection_o* attributes, int32_t* index, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToFirstNamespaceGlobal | Address=18789740 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToFirstNamespaceGlobal (System_Xml_XmlAttributeCollection_o** attributes, int32_t* index, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToNextNamespace | Address=18790396 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToNextNamespace (System_Xml_DocumentXPathNavigator_o* __this, int32_t scope, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToNextNamespaceLocal | Address=18791092 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToNextNamespaceLocal (System_Xml_XmlAttributeCollection_o* attributes, int32_t* index, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToNextNamespaceGlobal | Address=18790068 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToNextNamespaceGlobal (System_Xml_XmlAttributeCollection_o** attributes, int32_t* index, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToNext | Address=18791552 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToNext (System_Xml_DocumentXPathNavigator_o* __this, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToFirstChild | Address=18792188 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToFirstChild (System_Xml_DocumentXPathNavigator_o* __this, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToParent | Address=18792504 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToParent (System_Xml_DocumentXPathNavigator_o* __this, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToRoot | Address=18792732 | Signature=void System_Xml_DocumentXPathNavigator__MoveToRoot (System_Xml_DocumentXPathNavigator_o* __this, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveTo | Address=18792952 | Signature=bool System_Xml_DocumentXPathNavigator__MoveTo (System_Xml_DocumentXPathNavigator_o* __this, System_Xml_XPath_XPathNavigator_o* other, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToId | Address=18793116 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToId (System_Xml_DocumentXPathNavigator_o* __this, System_String_o* id, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToChild | Address=18793188 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToChild (System_Xml_DocumentXPathNavigator_o* __this, System_String_o* localName, System_String_o* namespaceUri, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToChild | Address=18793420 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToChild (System_Xml_DocumentXPathNavigator_o* __this, int32_t type, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToFollowing | Address=18793672 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToFollowing (System_Xml_DocumentXPathNavigator_o* __this, System_String_o* localName, System_String_o* namespaceUri, System_Xml_XPath_XPathNavigator_o* end, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToFollowing | Address=18794252 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToFollowing (System_Xml_DocumentXPathNavigator_o* __this, int32_t type, System_Xml_XPath_XPathNavigator_o* end, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToNext | Address=18794920 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToNext (System_Xml_DocumentXPathNavigator_o* __this, System_String_o* localName, System_String_o* namespaceUri, const MethodInfo* method);
- System.Xml.DocumentXPathNavigator$$MoveToNext | Address=18795112 | Signature=bool System_Xml_DocumentXPathNavigator__MoveToNext (System_Xml_DocumentXPathNavigator_o* __this, int32_t type, const MethodInfo* method);
- System.Xml.XmlNodeReaderNavigator$$MoveToAttribute | Address=31898264 | Signature=bool System_Xml_XmlNodeReaderNavigator__MoveToAttribute (System_Xml_XmlNodeReaderNavigator_o* __this, System_String_o* name, const MethodInfo* method);
- System.Xml.XmlNodeReaderNavigator$$MoveToAttributeFromElement | Address=31909128 | Signature=bool System_Xml_XmlNodeReaderNavigator__MoveToAttributeFromElement (System_Xml_XmlNodeReaderNavigator_o* __this, System_Xml_XmlElement_o* elem, System_String_o* name, System_String_o* ns, const MethodInfo* method);
- System.Xml.XmlNodeReaderNavigator$$MoveToAttribute | Address=31908780 | Signature=bool System_Xml_XmlNodeReaderNavigator__MoveToAttribute (System_Xml_XmlNodeReaderNavigator_o* __this, System_String_o* name, System_String_o* namespaceURI, const MethodInfo* method);
- System.Xml.XmlNodeReaderNavigator$$MoveToAttribute | Address=31899016 | Signature=void System_Xml_XmlNodeReaderNavigator__MoveToAttribute (System_Xml_XmlNodeReaderNavigator_o* __this, int32_t attributeIndex, const MethodInfo* method);
- System.Xml.XmlNodeReaderNavigator$$MoveToNextAttribute | Address=31900148 | Signature=bool System_Xml_XmlNodeReaderNavigator__MoveToNextAttribute (System_Xml_XmlNodeReaderNavigator_o* __this, int32_t* level, const MethodInfo* method);
- System.Xml.XmlNodeReaderNavigator$$MoveToParent | Address=31902272 | Signature=bool System_Xml_XmlNodeReaderNavigator__MoveToParent (System_Xml_XmlNodeReaderNavigator_o* __this, const MethodInfo* method);
- System.Xml.XmlNodeReaderNavigator$$MoveToFirstChild | Address=31901732 | Signature=bool System_Xml_XmlNodeReaderNavigator__MoveToFirstChild (System_Xml_XmlNodeReaderNavigator_o* __this, const MethodInfo* method);
- System.Xml.XmlNodeReaderNavigator$$MoveToNextSibling | Address=31909324 | Signature=bool System_Xml_XmlNodeReaderNavigator__MoveToNextSibling (System_Xml_XmlNodeReaderNavigator_o* __this, System_Xml_XmlNode_o* node, const MethodInfo* method);
- System.Xml.XmlNodeReaderNavigator$$MoveToNext | Address=31902196 | Signature=bool System_Xml_XmlNodeReaderNavigator__MoveToNext (System_Xml_XmlNodeReaderNavigator_o* __this, const MethodInfo* method);
- System.Xml.XmlNodeReaderNavigator$$MoveToElement | Address=31900840 | Signature=bool System_Xml_XmlNodeReaderNavigator__MoveToElement (System_Xml_XmlNodeReaderNavigator_o* __this, const MethodInfo* method);
- System.Xml.XmlNodeReader$$MoveToAttribute | Address=31897592 | Signature=bool System_Xml_XmlNodeReader__MoveToAttribute (System_Xml_XmlNodeReader_o* __this, System_String_o* name, const MethodInfo* method);
- System.Xml.XmlNodeReader$$MoveToAttribute | Address=31898524 | Signature=void System_Xml_XmlNodeReader__MoveToAttribute (System_Xml_XmlNodeReader_o* __this, int32_t attributeIndex, const MethodInfo* method);
- System.Xml.XmlNodeReader$$MoveToFirstAttribute | Address=31899496 | Signature=bool System_Xml_XmlNodeReader__MoveToFirstAttribute (System_Xml_XmlNodeReader_o* __this, const MethodInfo* method);
- System.Xml.XmlNodeReader$$MoveToNextAttribute | Address=31899720 | Signature=bool System_Xml_XmlNodeReader__MoveToNextAttribute (System_Xml_XmlNodeReader_o* __this, const MethodInfo* method);
- System.Xml.XmlNodeReader$$MoveToElement | Address=31900604 | Signature=bool System_Xml_XmlNodeReader__MoveToElement (System_Xml_XmlNodeReader_o* __this, const MethodInfo* method);
- System.Xml.XPath.XPathNavigator$$MoveToAttribute | Address=18654592 | Signature=bool System_Xml_XPath_XPathNavigator__MoveToAttribute (System_Xml_XPath_XPathNavigator_o* __this, System_String_o* localName, System_String_o* namespaceURI, const MethodInfo* method);
- System.Xml.XPath.XPathNavigator$$MoveToNamespace | Address=18654796 | Signature=bool System_Xml_XPath_XPathNavigator__MoveToNamespace (System_Xml_XPath_XPathNavigator_o* __this, System_String_o* name, const MethodInfo* method);
- System.Xml.XPath.XPathNavigator$$MoveToFirstNamespace | Address=18654960 | Signature=bool System_Xml_XPath_XPathNavigator__MoveToFirstNamespace (System_Xml_XPath_XPathNavigator_o* __this, const MethodInfo* method);
- System.Xml.XPath.XPathNavigator$$MoveToNextNamespace | Address=18654980 | Signature=bool System_Xml_XPath_XPathNavigator__MoveToNextNamespace (System_Xml_XPath_XPathNavigator_o* __this, const MethodInfo* method);
- System.Xml.XPath.XPathNavigator$$MoveToRoot | Address=18655000 | Signature=void System_Xml_XPath_XPathNavigator__MoveToRoot (System_Xml_XPath_XPathNavigator_o* __this, const MethodInfo* method);
- System.Xml.XPath.XPathNavigator$$MoveToChild | Address=18655052 | Signature=bool System_Xml_XPath_XPathNavigator__MoveToChild (System_Xml_XPath_XPathNavigator_o* __this, System_String_o* localName, System_String_o* namespaceURI, const MethodInfo* method);
- System.Xml.XPath.XPathNavigator$$MoveToChild | Address=18655284 | Signature=bool System_Xml_XPath_XPathNavigator__MoveToChild (System_Xml_XPath_XPathNavigator_o* __this, int32_t type, const MethodInfo* method);
- System.Xml.XPath.XPathNavigator$$MoveToFollowing | Address=18655656 | Signature=bool System_Xml_XPath_XPathNavigator__MoveToFollowing (System_Xml_XPath_XPathNavigator_o* __this, System_String_o* localName, System_String_o* namespaceURI, System_Xml_XPath_XPathNavigator_o* end, const MethodInfo* method);
- System.Xml.XPath.XPathNavigator$$MoveToFollowing | Address=18656116 | Signature=bool System_Xml_XPath_XPathNavigator__MoveToFollowing (System_Xml_XPath_XPathNavigator_o* __this, int32_t type, System_Xml_XPath_XPathNavigator_o* end, const MethodInfo* method);
- System.Xml.XPath.XPathNavigator$$MoveToNext | Address=18656572 | Signature=bool System_Xml_XPath_XPathNavigator__MoveToNext (System_Xml_XPath_XPathNavigator_o* __this, System_String_o* localName, System_String_o* namespaceURI, const MethodInfo* method);
- System.Xml.XPath.XPathNavigator$$MoveToNext | Address=18656820 | Signature=bool System_Xml_XPath_XPathNavigator__MoveToNext (System_Xml_XPath_XPathNavigator_o* __this, int32_t type, const MethodInfo* method);
- System.Xml.XPath.XPathNavigator$$MoveToNonDescendant | Address=18630460 | Signature=bool System_Xml_XPath_XPathNavigator__MoveToNonDescendant (System_Xml_XPath_XPathNavigator_o* __this, const MethodInfo* method);
- System.Xml.Schema.AxisElement$$MoveToParent | Address=14822180 | Signature=void System_Xml_Schema_AxisElement__MoveToParent (System_Xml_Schema_AxisElement_o* __this, int32_t depth, System_Xml_Schema_ForwardAxis_o* parent, const MethodInfo* method);
- System.Xml.Schema.AxisElement$$MoveToChild | Address=14822420 | Signature=bool System_Xml_Schema_AxisElement__MoveToChild (System_Xml_Schema_AxisElement_o* __this, System_String_o* name, System_String_o* URN, int32_t depth, System_Xml_Schema_ForwardAxis_o* parent, const MethodInfo* method);
- System.Xml.Schema.AxisStack$$MoveToParent | Address=14811620 | Signature=void System_Xml_Schema_AxisStack__MoveToParent (System_Xml_Schema_AxisStack_o* __this, System_String_o* name, System_String_o* URN, int32_t depth, const MethodInfo* method);
- System.Xml.Schema.AxisStack$$MoveToChild | Address=14811004 | Signature=bool System_Xml_Schema_AxisStack__MoveToChild (System_Xml_Schema_AxisStack_o* __this, System_String_o* name, System_String_o* URN, int32_t depth, const MethodInfo* method);
- System.Xml.Schema.AxisStack$$MoveToAttribute | Address=14812224 | Signature=bool System_Xml_Schema_AxisStack__MoveToAttribute (System_Xml_Schema_AxisStack_o* __this, System_String_o* name, System_String_o* URN, int32_t depth, const MethodInfo* method);
- System.Xml.Schema.ActiveAxis$$MoveToStartElement | Address=14810680 | Signature=bool System_Xml_Schema_ActiveAxis__MoveToStartElement (System_Xml_Schema_ActiveAxis_o* __this, System_String_o* localname, System_String_o* URN, const MethodInfo* method);
- System.Xml.Schema.ActiveAxis$$MoveToAttribute | Address=14811952 | Signature=bool System_Xml_Schema_ActiveAxis__MoveToAttribute (System_Xml_Schema_ActiveAxis_o* __this, System_String_o* localname, System_String_o* URN, const MethodInfo* method);
- System.Collections.Generic.SortedSet.TreeSubSet.<>c__DisplayClass9_0<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=20842316 | Signature=void System_Collections_Generic_SortedSet_TreeSubSet___c__DisplayClass9_0_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_SortedSet_TreeSubSet___c__DisplayClass9_0_T__o* __this, const MethodInfo_13E074C* method);
- System.Collections.Generic.SortedSet.TreeSubSet.<>c__DisplayClass9_0<GOEEntityMoveToSync.MoveSyncPacket>$$<Clear>b__0 | Address=20842340 | Signature=bool System_Collections_Generic_SortedSet_TreeSubSet___c__DisplayClass9_0_GOEEntityMoveToSync_MoveSyncPacket____Clear_b__0 (System_Collections_Generic_SortedSet_TreeSubSet___c__DisplayClass9_0_T__o* __this, System_Collections_Generic_SortedSet_Node_T__o* n, const MethodInfo_13E0764* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=30357964 | Signature=void System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, System_Collections_Generic_SortedSet_T__o* Underlying, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o Min, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o Max, bool lowerBoundActive, bool upperBoundActive, const MethodInfo_1CF39CC* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$AddIfNotPresent | Address=30358304 | Signature=bool System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket___AddIfNotPresent (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1CF3B20* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$Contains | Address=30358568 | Signature=bool System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket___Contains (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1CF3C28* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$DoRemove | Address=30358712 | Signature=bool System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket___DoRemove (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1CF3CB8* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$Clear | Address=30358932 | Signature=void System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket___Clear (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, const MethodInfo_1CF3D94* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$IsWithinRange | Address=30359476 | Signature=bool System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket___IsWithinRange (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1CF3FB4* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$get_MinInternal | Address=30360116 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket___get_MinInternal (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, const MethodInfo_1CF4234* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$get_MaxInternal | Address=30360644 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket___get_MaxInternal (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, const MethodInfo_1CF4444* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$InOrderTreeWalk | Address=30361172 | Signature=bool System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket___InOrderTreeWalk (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, System_Collections_Generic_TreeWalkPredicate_T__o* action, const MethodInfo_1CF4654* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$BreadthFirstTreeWalk | Address=30362520 | Signature=bool System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket___BreadthFirstTreeWalk (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, System_Collections_Generic_TreeWalkPredicate_T__o* action, const MethodInfo_1CF4B98* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$FindNode | Address=30363720 | Signature=System_Collections_Generic_SortedSet_Node_T__o* System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket___FindNode (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1CF5048* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$VersionCheck | Address=30363928 | Signature=void System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket___VersionCheck (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, const MethodInfo_1CF5118* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$VersionCheckImpl | Address=30363964 | Signature=void System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket___VersionCheckImpl (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, const MethodInfo_1CF513C* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$GetViewBetween | Address=30364260 | Signature=System_Collections_Generic_SortedSet_T__o* System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket___GetViewBetween (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o lowerValue, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o upperValue, const MethodInfo_1CF5264* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$System.Runtime.Serialization.ISerializable.GetObjectData | Address=30365160 | Signature=void System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket___System_Runtime_Serialization_ISerializable_GetObjectData (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, System_Runtime_Serialization_SerializationInfo_o* info, System_Runtime_Serialization_StreamingContext_o context, const MethodInfo_1CF55E8* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$GetObjectData | Address=30365192 | Signature=void System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket___GetObjectData (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, System_Runtime_Serialization_SerializationInfo_o* info, System_Runtime_Serialization_StreamingContext_o context, const MethodInfo_1CF5608* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$System.Runtime.Serialization.IDeserializationCallback.OnDeserialization | Address=30365256 | Signature=void System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket___System_Runtime_Serialization_IDeserializationCallback_OnDeserialization (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, Il2CppObject* sender, const MethodInfo_1CF5648* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$OnDeserialization | Address=30365320 | Signature=void System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket___OnDeserialization (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, Il2CppObject* sender, const MethodInfo_1CF5688* method);
- System.Collections.Generic.SortedSet.TreeSubSet<GOEEntityMoveToSync.MoveSyncPacket>$$<VersionCheckImpl>b__20_0 | Address=30365384 | Signature=bool System_Collections_Generic_SortedSet_TreeSubSet_GOEEntityMoveToSync_MoveSyncPacket____VersionCheckImpl_b__20_0 (System_Collections_Generic_SortedSet_TreeSubSet_T__o* __this, System_Collections_Generic_SortedSet_Node_T__o* n, const MethodInfo_1CF56C8* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=19169284 | Signature=void System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_SortedSet_Node_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, uint8_t color, const MethodInfo_1248004* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$IsNonNullRed | Address=19169448 | Signature=bool System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___IsNonNullRed (System_Collections_Generic_SortedSet_Node_T__o* node, const MethodInfo_12480A8* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$IsNullOrBlack | Address=19169580 | Signature=bool System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___IsNullOrBlack (System_Collections_Generic_SortedSet_Node_T__o* node, const MethodInfo_124812C* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$get_Item | Address=19169716 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___get_Item (System_Collections_Generic_SortedSet_Node_T__o* __this, const MethodInfo_12481B4* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$set_Item | Address=19169736 | Signature=void System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___set_Item (System_Collections_Generic_SortedSet_Node_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, const MethodInfo_12481C8* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$get_Left | Address=19169756 | Signature=System_Collections_Generic_SortedSet_Node_T__o* System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___get_Left (System_Collections_Generic_SortedSet_Node_T__o* __this, const MethodInfo_12481DC* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$set_Left | Address=19169764 | Signature=void System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___set_Left (System_Collections_Generic_SortedSet_Node_T__o* __this, System_Collections_Generic_SortedSet_Node_T__o* value, const MethodInfo_12481E4* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$get_Right | Address=19169772 | Signature=System_Collections_Generic_SortedSet_Node_T__o* System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___get_Right (System_Collections_Generic_SortedSet_Node_T__o* __this, const MethodInfo_12481EC* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$set_Right | Address=19169780 | Signature=void System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___set_Right (System_Collections_Generic_SortedSet_Node_T__o* __this, System_Collections_Generic_SortedSet_Node_T__o* value, const MethodInfo_12481F4* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$get_Color | Address=19169788 | Signature=uint8_t System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___get_Color (System_Collections_Generic_SortedSet_Node_T__o* __this, const MethodInfo_12481FC* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$set_Color | Address=19169796 | Signature=void System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___set_Color (System_Collections_Generic_SortedSet_Node_T__o* __this, uint8_t value, const MethodInfo_1248204* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$get_IsBlack | Address=19169804 | Signature=bool System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___get_IsBlack (System_Collections_Generic_SortedSet_Node_T__o* __this, const MethodInfo_124820C* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$get_IsRed | Address=19169856 | Signature=bool System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___get_IsRed (System_Collections_Generic_SortedSet_Node_T__o* __this, const MethodInfo_1248240* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$get_Is2Node | Address=19169912 | Signature=bool System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___get_Is2Node (System_Collections_Generic_SortedSet_Node_T__o* __this, const MethodInfo_1248278* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$get_Is4Node | Address=19170080 | Signature=bool System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___get_Is4Node (System_Collections_Generic_SortedSet_Node_T__o* __this, const MethodInfo_1248320* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$ColorBlack | Address=19170220 | Signature=void System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___ColorBlack (System_Collections_Generic_SortedSet_Node_T__o* __this, const MethodInfo_12483AC* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$ColorRed | Address=19170260 | Signature=void System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___ColorRed (System_Collections_Generic_SortedSet_Node_T__o* __this, const MethodInfo_12483D4* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$GetRotation | Address=19170300 | Signature=uint8_t System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___GetRotation (System_Collections_Generic_SortedSet_Node_T__o* __this, System_Collections_Generic_SortedSet_Node_T__o* current, System_Collections_Generic_SortedSet_Node_T__o* sibling, const MethodInfo_12483FC* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$GetSibling | Address=19170448 | Signature=System_Collections_Generic_SortedSet_Node_T__o* System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___GetSibling (System_Collections_Generic_SortedSet_Node_T__o* __this, System_Collections_Generic_SortedSet_Node_T__o* node, const MethodInfo_1248490* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$Split4Node | Address=19170556 | Signature=void System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___Split4Node (System_Collections_Generic_SortedSet_Node_T__o* __this, const MethodInfo_12484FC* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$Rotate | Address=19170708 | Signature=System_Collections_Generic_SortedSet_Node_T__o* System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___Rotate (System_Collections_Generic_SortedSet_Node_T__o* __this, uint8_t rotation, const MethodInfo_1248594* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$RotateLeft | Address=19171024 | Signature=System_Collections_Generic_SortedSet_Node_T__o* System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___RotateLeft (System_Collections_Generic_SortedSet_Node_T__o* __this, const MethodInfo_12486D0* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$RotateLeftRight | Address=19171180 | Signature=System_Collections_Generic_SortedSet_Node_T__o* System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___RotateLeftRight (System_Collections_Generic_SortedSet_Node_T__o* __this, const MethodInfo_124876C* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$RotateRight | Address=19171444 | Signature=System_Collections_Generic_SortedSet_Node_T__o* System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___RotateRight (System_Collections_Generic_SortedSet_Node_T__o* __this, const MethodInfo_1248874* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$RotateRightLeft | Address=19171600 | Signature=System_Collections_Generic_SortedSet_Node_T__o* System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___RotateRightLeft (System_Collections_Generic_SortedSet_Node_T__o* __this, const MethodInfo_1248910* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$Merge2Nodes | Address=19171864 | Signature=void System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___Merge2Nodes (System_Collections_Generic_SortedSet_Node_T__o* __this, const MethodInfo_1248A18* method);
- System.Collections.Generic.SortedSet.Node<GOEEntityMoveToSync.MoveSyncPacket>$$ReplaceChild | Address=19172016 | Signature=void System_Collections_Generic_SortedSet_Node_GOEEntityMoveToSync_MoveSyncPacket___ReplaceChild (System_Collections_Generic_SortedSet_Node_T__o* __this, System_Collections_Generic_SortedSet_Node_T__o* child, System_Collections_Generic_SortedSet_Node_T__o* newChild, const MethodInfo_1248AB0* method);
- System.Collections.Generic.SortedSet.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=16973224 | Signature=void System_Collections_Generic_SortedSet_Enumerator_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_SortedSet_Enumerator_T__o __this, System_Collections_Generic_SortedSet_T__o* set, const MethodInfo_102FDA8* method);
- System.Collections.Generic.SortedSet.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=16973304 | Signature=void System_Collections_Generic_SortedSet_Enumerator_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_SortedSet_Enumerator_T__o __this, System_Collections_Generic_SortedSet_T__o* set, bool reverse, const MethodInfo_102FDF8* method);
- System.Collections.Generic.SortedSet.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$System.Runtime.Serialization.ISerializable.GetObjectData | Address=16973744 | Signature=void System_Collections_Generic_SortedSet_Enumerator_GOEEntityMoveToSync_MoveSyncPacket___System_Runtime_Serialization_ISerializable_GetObjectData (System_Collections_Generic_SortedSet_Enumerator_T__o __this, System_Runtime_Serialization_SerializationInfo_o* info, System_Runtime_Serialization_StreamingContext_o context, const MethodInfo_102FFB0* method);
- System.Collections.Generic.SortedSet.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$System.Runtime.Serialization.IDeserializationCallback.OnDeserialization | Address=16973808 | Signature=void System_Collections_Generic_SortedSet_Enumerator_GOEEntityMoveToSync_MoveSyncPacket___System_Runtime_Serialization_IDeserializationCallback_OnDeserialization (System_Collections_Generic_SortedSet_Enumerator_T__o __this, Il2CppObject* sender, const MethodInfo_102FFF0* method);
- System.Collections.Generic.SortedSet.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$Initialize | Address=16973872 | Signature=void System_Collections_Generic_SortedSet_Enumerator_GOEEntityMoveToSync_MoveSyncPacket___Initialize (System_Collections_Generic_SortedSet_Enumerator_T__o __this, const MethodInfo_1030030* method);
- System.Collections.Generic.SortedSet.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$MoveNext | Address=16974592 | Signature=bool System_Collections_Generic_SortedSet_Enumerator_GOEEntityMoveToSync_MoveSyncPacket___MoveNext (System_Collections_Generic_SortedSet_Enumerator_T__o __this, const MethodInfo_1030300* method);
- System.Collections.Generic.SortedSet.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$Dispose | Address=16975724 | Signature=void System_Collections_Generic_SortedSet_Enumerator_GOEEntityMoveToSync_MoveSyncPacket___Dispose (System_Collections_Generic_SortedSet_Enumerator_T__o __this, const MethodInfo_103076C* method);
- System.Collections.Generic.SortedSet.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$get_Current | Address=16975728 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Collections_Generic_SortedSet_Enumerator_GOEEntityMoveToSync_MoveSyncPacket___get_Current (System_Collections_Generic_SortedSet_Enumerator_T__o __this, const MethodInfo_1030770* method);
- System.Collections.Generic.SortedSet.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEnumerator.get_Current | Address=16975900 | Signature=Il2CppObject* System_Collections_Generic_SortedSet_Enumerator_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEnumerator_get_Current (System_Collections_Generic_SortedSet_Enumerator_T__o __this, const MethodInfo_103081C* method);
- System.Collections.Generic.SortedSet.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$get_NotStartedOrEnded | Address=16976188 | Signature=bool System_Collections_Generic_SortedSet_Enumerator_GOEEntityMoveToSync_MoveSyncPacket___get_NotStartedOrEnded (System_Collections_Generic_SortedSet_Enumerator_T__o __this, const MethodInfo_103093C* method);
- System.Collections.Generic.SortedSet.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$Reset | Address=16976204 | Signature=void System_Collections_Generic_SortedSet_Enumerator_GOEEntityMoveToSync_MoveSyncPacket___Reset (System_Collections_Generic_SortedSet_Enumerator_T__o __this, const MethodInfo_103094C* method);
- System.Collections.Generic.SortedSet.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEnumerator.Reset | Address=16976464 | Signature=void System_Collections_Generic_SortedSet_Enumerator_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEnumerator_Reset (System_Collections_Generic_SortedSet_Enumerator_T__o __this, const MethodInfo_1030A50* method);
- System.Collections.Generic.SortedSet.Enumerator<GOEEntityMoveToSync.MoveSyncPacket>$$.cctor | Address=16976524 | Signature=void System_Collections_Generic_SortedSet_Enumerator_GOEEntityMoveToSync_MoveSyncPacket____cctor (const MethodInfo_1030A8C* method);
- System.Collections.Generic.SortedSet.<>c__DisplayClass52_0<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=20824452 | Signature=void System_Collections_Generic_SortedSet___c__DisplayClass52_0_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_SortedSet___c__DisplayClass52_0_T__o* __this, const MethodInfo_13DC184* method);
- System.Collections.Generic.SortedSet.<>c__DisplayClass52_0<GOEEntityMoveToSync.MoveSyncPacket>$$<CopyTo>b__0 | Address=20824476 | Signature=bool System_Collections_Generic_SortedSet___c__DisplayClass52_0_GOEEntityMoveToSync_MoveSyncPacket____CopyTo_b__0 (System_Collections_Generic_SortedSet___c__DisplayClass52_0_T__o* __this, System_Collections_Generic_SortedSet_Node_T__o* node, const MethodInfo_13DC19C* method);
- System.Collections.Generic.SortedSet.<>c__DisplayClass53_0<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=20824740 | Signature=void System_Collections_Generic_SortedSet___c__DisplayClass53_0_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_SortedSet___c__DisplayClass53_0_T__o* __this, const MethodInfo_13DC2A4* method);
- System.Collections.Generic.SortedSet.<>c__DisplayClass53_1<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=20825464 | Signature=void System_Collections_Generic_SortedSet___c__DisplayClass53_1_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_SortedSet___c__DisplayClass53_1_T__o* __this, const MethodInfo_13DC578* method);
- System.Collections.Generic.SortedSet.<>c__DisplayClass53_1<GOEEntityMoveToSync.MoveSyncPacket>$$<System.Collections.ICollection.CopyTo>b__0 | Address=20825488 | Signature=bool System_Collections_Generic_SortedSet___c__DisplayClass53_1_GOEEntityMoveToSync_MoveSyncPacket____System_Collections_ICollection_CopyTo_b__0 (System_Collections_Generic_SortedSet___c__DisplayClass53_1_T__o* __this, System_Collections_Generic_SortedSet_Node_T__o* node, const MethodInfo_13DC590* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=27970180 | Signature=void System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, const MethodInfo_1AACA84* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=27970252 | Signature=void System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, System_Collections_Generic_IComparer_T__o* comparer, const MethodInfo_1AACACC* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=27970344 | Signature=void System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, System_Runtime_Serialization_SerializationInfo_o* info, System_Runtime_Serialization_StreamingContext_o context, const MethodInfo_1AACB28* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$InOrderTreeWalk | Address=27970396 | Signature=bool System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___InOrderTreeWalk (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, System_Collections_Generic_TreeWalkPredicate_T__o* action, const MethodInfo_1AACB5C* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$BreadthFirstTreeWalk | Address=27970852 | Signature=bool System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___BreadthFirstTreeWalk (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, System_Collections_Generic_TreeWalkPredicate_T__o* action, const MethodInfo_1AACD24* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$get_Count | Address=27971264 | Signature=int32_t System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___get_Count (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, const MethodInfo_1AACEC0* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$get_Comparer | Address=27971320 | Signature=System_Collections_Generic_IComparer_T__o* System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___get_Comparer (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, const MethodInfo_1AACEF8* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.Generic.ICollection<T>.get_IsReadOnly | Address=27971328 | Signature=bool System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_Generic_ICollection_T__get_IsReadOnly (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, const MethodInfo_1AACF00* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.ICollection.get_IsSynchronized | Address=27971336 | Signature=bool System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_ICollection_get_IsSynchronized (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, const MethodInfo_1AACF08* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.ICollection.get_SyncRoot | Address=27971344 | Signature=Il2CppObject* System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_ICollection_get_SyncRoot (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, const MethodInfo_1AACF10* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$VersionCheck | Address=27971464 | Signature=void System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___VersionCheck (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, const MethodInfo_1AACF88* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$IsWithinRange | Address=27971468 | Signature=bool System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___IsWithinRange (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1AACF8C* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$Add | Address=27971476 | Signature=bool System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___Add (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1AACF94* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.Generic.ICollection<T>.Add | Address=27971564 | Signature=void System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_Generic_ICollection_T__Add (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1AACFEC* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$AddIfNotPresent | Address=27971656 | Signature=bool System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___AddIfNotPresent (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1AAD048* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$Remove | Address=27972660 | Signature=bool System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___Remove (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1AAD434* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$DoRemove | Address=27972748 | Signature=bool System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___DoRemove (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1AAD48C* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$Clear | Address=27973884 | Signature=void System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___Clear (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, const MethodInfo_1AAD8FC* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$Contains | Address=27973904 | Signature=bool System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___Contains (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1AAD910* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$CopyTo | Address=27973996 | Signature=void System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___CopyTo (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t index, const MethodInfo_1AAD96C* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$CopyTo | Address=27974104 | Signature=void System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___CopyTo (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t index, int32_t count, const MethodInfo_1AAD9D8* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.ICollection.CopyTo | Address=27974696 | Signature=void System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_ICollection_CopyTo (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, System_Array_o* array, int32_t index, const MethodInfo_1AADC28* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$GetEnumerator | Address=27975768 | Signature=System_Collections_Generic_SortedSet_Enumerator_T__o System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___GetEnumerator (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, const MethodInfo_1AAE058* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.Generic.IEnumerable<T>.GetEnumerator | Address=27975864 | Signature=System_Collections_Generic_IEnumerator_T__o* System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_Generic_IEnumerable_T__GetEnumerator (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, const MethodInfo_1AAE0B8* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEnumerable.GetEnumerator | Address=27976000 | Signature=System_Collections_IEnumerator_o* System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEnumerable_GetEnumerator (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, const MethodInfo_1AAE140* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$InsertionBalance | Address=27976136 | Signature=void System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___InsertionBalance (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, System_Collections_Generic_SortedSet_Node_T__o* current, System_Collections_Generic_SortedSet_Node_T__o** parent, System_Collections_Generic_SortedSet_Node_T__o* grandParent, System_Collections_Generic_SortedSet_Node_T__o* greatGrandParent, const MethodInfo_1AAE1C8* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$ReplaceChildOrRoot | Address=27976476 | Signature=void System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___ReplaceChildOrRoot (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, System_Collections_Generic_SortedSet_Node_T__o* parent, System_Collections_Generic_SortedSet_Node_T__o* child, System_Collections_Generic_SortedSet_Node_T__o* newChild, const MethodInfo_1AAE31C* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$ReplaceNode | Address=27976524 | Signature=void System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___ReplaceNode (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, System_Collections_Generic_SortedSet_Node_T__o* match, System_Collections_Generic_SortedSet_Node_T__o* parentOfMatch, System_Collections_Generic_SortedSet_Node_T__o* successor, System_Collections_Generic_SortedSet_Node_T__o* parentOfSuccessor, const MethodInfo_1AAE34C* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$FindNode | Address=27976964 | Signature=System_Collections_Generic_SortedSet_Node_T__o* System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___FindNode (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_1AAE504* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$FindRange | Address=27977364 | Signature=System_Collections_Generic_SortedSet_Node_T__o* System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___FindRange (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o from, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o to, bool lowerBoundActive, bool upperBoundActive, const MethodInfo_1AAE694* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$UpdateVersion | Address=27978072 | Signature=void System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___UpdateVersion (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, const MethodInfo_1AAE958* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$get_Min | Address=27978088 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___get_Min (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, const MethodInfo_1AAE968* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$get_MinInternal | Address=27978168 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___get_MinInternal (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, const MethodInfo_1AAE9B8* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$get_Max | Address=27978348 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___get_Max (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, const MethodInfo_1AAEA6C* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$get_MaxInternal | Address=27978428 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___get_MaxInternal (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, const MethodInfo_1AAEABC* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$GetViewBetween | Address=27978608 | Signature=System_Collections_Generic_SortedSet_T__o* System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___GetViewBetween (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o lowerValue, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o upperValue, const MethodInfo_1AAEB70* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$System.Runtime.Serialization.ISerializable.GetObjectData | Address=27979200 | Signature=void System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___System_Runtime_Serialization_ISerializable_GetObjectData (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, System_Runtime_Serialization_SerializationInfo_o* info, System_Runtime_Serialization_StreamingContext_o context, const MethodInfo_1AAEDC0* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$GetObjectData | Address=27979232 | Signature=void System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___GetObjectData (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, System_Runtime_Serialization_SerializationInfo_o* info, System_Runtime_Serialization_StreamingContext_o context, const MethodInfo_1AAEDE0* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$System.Runtime.Serialization.IDeserializationCallback.OnDeserialization | Address=27979796 | Signature=void System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___System_Runtime_Serialization_IDeserializationCallback_OnDeserialization (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, Il2CppObject* sender, const MethodInfo_1AAF014* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$OnDeserialization | Address=27979828 | Signature=void System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___OnDeserialization (System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket__o* __this, Il2CppObject* sender, const MethodInfo_1AAF034* method);
- System.Collections.Generic.SortedSet<GOEEntityMoveToSync.MoveSyncPacket>$$Log2 | Address=27980636 | Signature=int32_t System_Collections_Generic_SortedSet_GOEEntityMoveToSync_MoveSyncPacket___Log2 (int32_t value, const MethodInfo_1AAF35C* method);
- System.Collections.Generic.TreeWalkPredicate<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=30368384 | Signature=void System_Collections_Generic_TreeWalkPredicate_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Collections_Generic_TreeWalkPredicate_T__o* __this, Il2CppObject* object, intptr_t method, const MethodInfo_1CF6280* method);
- System.Collections.Generic.TreeWalkPredicate<GOEEntityMoveToSync.MoveSyncPacket>$$Invoke | Address=30368400 | Signature=bool System_Collections_Generic_TreeWalkPredicate_GOEEntityMoveToSync_MoveSyncPacket___Invoke (System_Collections_Generic_TreeWalkPredicate_T__o* __this, System_Collections_Generic_SortedSet_Node_T__o* node, const MethodInfo_1CF6290* method);
- System.Collections.Generic.TreeWalkPredicate<GOEEntityMoveToSync.MoveSyncPacket>$$BeginInvoke | Address=30369296 | Signature=System_IAsyncResult_o* System_Collections_Generic_TreeWalkPredicate_GOEEntityMoveToSync_MoveSyncPacket___BeginInvoke (System_Collections_Generic_TreeWalkPredicate_T__o* __this, System_Collections_Generic_SortedSet_Node_T__o* node, System_AsyncCallback_o* callback, Il2CppObject* object, const MethodInfo_1CF6610* method);
- System.Collections.Generic.TreeWalkPredicate<GOEEntityMoveToSync.MoveSyncPacket>$$EndInvoke | Address=30369332 | Signature=bool System_Collections_Generic_TreeWalkPredicate_GOEEntityMoveToSync_MoveSyncPacket___EndInvoke (System_Collections_Generic_TreeWalkPredicate_T__o* __this, System_IAsyncResult_o* result, const MethodInfo_1CF6634* method);
- UnityEngine.Vector3$$MoveTowards | Address=37962928 | Signature=UnityEngine_Vector3_o UnityEngine_Vector3__MoveTowards (UnityEngine_Vector3_o current, UnityEngine_Vector3_o target, float maxDistanceDelta, const MethodInfo* method);
- UnityEngine.Mathf$$MoveTowards | Address=27449652 | Signature=float UnityEngine_Mathf__MoveTowards (float current, float target, float maxDelta, const MethodInfo* method);
- UnityEngine.Mathf$$MoveTowardsAngle | Address=27449700 | Signature=float UnityEngine_Mathf__MoveTowardsAngle (float current, float target, float maxDelta, const MethodInfo* method);
- UnityEngine.Vector2$$MoveTowards | Address=37956064 | Signature=UnityEngine_Vector2_o UnityEngine_Vector2__MoveTowards (UnityEngine_Vector2_o current, UnityEngine_Vector2_o target, float maxDistanceDelta, const MethodInfo* method);
- UnityEngine.Vector4$$MoveTowards | Address=37971664 | Signature=UnityEngine_Vector4_o UnityEngine_Vector4__MoveTowards (UnityEngine_Vector4_o current, UnityEngine_Vector4_o target, float maxDistanceDelta, const MethodInfo* method);
- UnityEngine.TextEditor$$MoveToStartOfNextWord | Address=38988264 | Signature=void UnityEngine_TextEditor__MoveToStartOfNextWord (UnityEngine_TextEditor_o* __this, const MethodInfo* method);
- UnityEngine.TextEditor$$MoveToEndOfPreviousWord | Address=38988364 | Signature=void UnityEngine_TextEditor__MoveToEndOfPreviousWord (UnityEngine_TextEditor_o* __this, const MethodInfo* method);
- UnityEngine.UI.Scrollbar$$OnMove | Address=30735296 | Signature=void UnityEngine_UI_Scrollbar__OnMove (UnityEngine_UI_Scrollbar_o* __this, UnityEngine_EventSystems_AxisEventData_o* eventData, const MethodInfo* method);
- UnityEngine.UI.Selectable$$OnMove | Address=30735892 | Signature=void UnityEngine_UI_Selectable__OnMove (UnityEngine_UI_Selectable_o* __this, UnityEngine_EventSystems_AxisEventData_o* eventData, const MethodInfo* method);
- UnityEngine.UI.Slider$$OnMove | Address=30750792 | Signature=void UnityEngine_UI_Slider__OnMove (UnityEngine_UI_Slider_o* __this, UnityEngine_EventSystems_AxisEventData_o* eventData, const MethodInfo* method);
- UnityEngine.EventSystems.EventTrigger$$OnMove | Address=21846796 | Signature=void UnityEngine_EventSystems_EventTrigger__OnMove (UnityEngine_EventSystems_EventTrigger_o* __this, UnityEngine_EventSystems_AxisEventData_o* eventData, const MethodInfo* method);
- UnityEngine.EventSystems.StandaloneInputModule$$SendMoveEventToSelectedObject | Address=36316456 | Signature=bool UnityEngine_EventSystems_StandaloneInputModule__SendMoveEventToSelectedObject (UnityEngine_EventSystems_StandaloneInputModule_o* __this, const MethodInfo* method);
- Sirenix.Utilities.ColorExtensions$$MoveTowards | Address=34114544 | Signature=UnityEngine_Color_o Sirenix_Utilities_ColorExtensions__MoveTowards (UnityEngine_Color_o from, UnityEngine_Color_o to, float maxDelta, const MethodInfo* method);
- System.Data.DataSet$$MoveToElement | Address=24063004 | Signature=bool System_Data_DataSet__MoveToElement (System_Data_DataSet_o* __this, System_Xml_XmlReader_o* reader, int32_t depth, const MethodInfo* method);
- System.Data.DataSet$$MoveToElement | Address=24064220 | Signature=void System_Data_DataSet__MoveToElement (System_Xml_XmlReader_o* reader, const MethodInfo* method);
- System.Data.DataTable$$MoveToElement | Address=25289256 | Signature=bool System_Data_DataTable__MoveToElement (System_Data_DataTable_o* __this, System_Xml_XmlReader_o* reader, int32_t depth, const MethodInfo* method);
- System.Data.XmlIgnoreNamespaceReader$$MoveToFirstAttribute | Address=34673120 | Signature=bool System_Data_XmlIgnoreNamespaceReader__MoveToFirstAttribute (System_Data_XmlIgnoreNamespaceReader_o* __this, const MethodInfo* method);
- System.Data.XmlIgnoreNamespaceReader$$MoveToNextAttribute | Address=34673396 | Signature=bool System_Data_XmlIgnoreNamespaceReader__MoveToNextAttribute (System_Data_XmlIgnoreNamespaceReader_o* __this, const MethodInfo* method);
- System.Data.DataTextReader$$MoveToAttribute | Address=29235252 | Signature=bool System_Data_DataTextReader__MoveToAttribute (System_Data_DataTextReader_o* __this, System_String_o* name, const MethodInfo* method);
- System.Data.DataTextReader$$MoveToAttribute | Address=29235288 | Signature=void System_Data_DataTextReader__MoveToAttribute (System_Data_DataTextReader_o* __this, int32_t i, const MethodInfo* method);
- System.Data.DataTextReader$$MoveToFirstAttribute | Address=29235324 | Signature=bool System_Data_DataTextReader__MoveToFirstAttribute (System_Data_DataTextReader_o* __this, const MethodInfo* method);
- System.Data.DataTextReader$$MoveToNextAttribute | Address=29235360 | Signature=bool System_Data_DataTextReader__MoveToNextAttribute (System_Data_DataTextReader_o* __this, const MethodInfo* method);
- System.Data.DataTextReader$$MoveToElement | Address=29235396 | Signature=bool System_Data_DataTextReader__MoveToElement (System_Data_DataTextReader_o* __this, const MethodInfo* method);
- Cinemachine.CinemachineVirtualCameraBase$$MoveToTopOfPrioritySubqueue | Address=25529576 | Signature=void Cinemachine_CinemachineVirtualCameraBase__MoveToTopOfPrioritySubqueue (Cinemachine_CinemachineVirtualCameraBase_o* __this, const MethodInfo* method);
- Newtonsoft.Json.JsonReader$$ReadAndMoveToContent | Address=20528580 | Signature=bool Newtonsoft_Json_JsonReader__ReadAndMoveToContent (Newtonsoft_Json_JsonReader_o* __this, const MethodInfo* method);
- Newtonsoft.Json.JsonReader$$MoveToContent | Address=20528644 | Signature=bool Newtonsoft_Json_JsonReader__MoveToContent (Newtonsoft_Json_JsonReader_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEBaseComponent$$OnMoveProxyActorChanged | Address=23486164 | Signature=void GOEngine_Implement_GOEBaseComponent__OnMoveProxyActorChanged (GOEngine_Implement_GOEBaseComponent_o* __this, bool isProxy, GOEngine_Implement_GOEActorEntity_o* oldProxy, const MethodInfo* method);
- GOEngine.Implement.ComponentObject$$AddComponent<GOEEntityMoveTo> | Address=13032304 | Signature=GOEngine_Implement_GOEEntityMoveTo_o* GOEngine_Implement_ComponentObject__AddComponent_GOEEntityMoveTo_ (GOEngine_Implement_ComponentObject_o* __this, const MethodInfo_C6DB70* method);
- GOEngine.Implement.ComponentObject$$AddComponent<GOEEntityMoveToDirect> | Address=13032304 | Signature=GOEngine_Implement_GOEEntityMoveToDirect_o* GOEngine_Implement_ComponentObject__AddComponent_GOEEntityMoveToDirect_ (GOEngine_Implement_ComponentObject_o* __this, const MethodInfo_C6DB70* method);
- GOEngine.Implement.ComponentObject$$AddComponent<GOEEntityMoveToSync> | Address=13032304 | Signature=GOEngine_Implement_GOEEntityMoveToSync_o* GOEngine_Implement_ComponentObject__AddComponent_GOEEntityMoveToSync_ (GOEngine_Implement_ComponentObject_o* __this, const MethodInfo_C6DB70* method);
- GOEngine.Implement.ComponentObject$$GetComponent<GOEEntityMoveToDirect> | Address=13032440 | Signature=GOEngine_Implement_GOEEntityMoveToDirect_o* GOEngine_Implement_ComponentObject__GetComponent_GOEEntityMoveToDirect_ (GOEngine_Implement_ComponentObject_o* __this, const MethodInfo_C6DBF8* method);
- GOEngine.Implement.GOEActActorEffect$$OnMoveProxyActorChanged | Address=23147104 | Signature=void GOEngine_Implement_GOEActActorEffect__OnMoveProxyActorChanged (GOEngine_Implement_GOEActActorEffect_o* __this, bool isProxy, GOEngine_Implement_GOEActorEntity_o* oldProxy, const MethodInfo* method);
- GOEngine.Implement.GOEEntityAct$$OnMoveProxyActorChanged | Address=30948084 | Signature=void GOEngine_Implement_GOEEntityAct__OnMoveProxyActorChanged (GOEngine_Implement_GOEEntityAct_o* __this, bool isProxy, GOEngine_Implement_GOEActorEntity_o* oldProxy, const MethodInfo* method);
- GOEngine.Implement.GOEEntityJump$$OnMoveProxyActorChanged | Address=30973928 | Signature=void GOEngine_Implement_GOEEntityJump__OnMoveProxyActorChanged (GOEngine_Implement_GOEEntityJump_o* __this, bool isProxy, GOEngine_Implement_GOEActorEntity_o* oldProxy, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$get_EntityCC | Address=30983896 | Signature=GOEngine_Implement_GOEEntityCharacterController_o* GOEngine_Implement_GOEEntityMoveTo__get_EntityCC (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$get_MoveTimestamp | Address=30983996 | Signature=double GOEngine_Implement_GOEEntityMoveTo__get_MoveTimestamp (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$set_MoveDirection | Address=30984092 | Signature=void GOEngine_Implement_GOEEntityMoveTo__set_MoveDirection (GOEngine_Implement_GOEEntityMoveTo_o* __this, UnityEngine_Vector3_o value, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$get_MoveDirection | Address=30984188 | Signature=UnityEngine_Vector3_o GOEngine_Implement_GOEEntityMoveTo__get_MoveDirection (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$set_FaceDirection | Address=30984200 | Signature=void GOEngine_Implement_GOEEntityMoveTo__set_FaceDirection (GOEngine_Implement_GOEEntityMoveTo_o* __this, UnityEngine_Vector3_o value, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$get_FaceDirection | Address=30984216 | Signature=UnityEngine_Vector3_o GOEngine_Implement_GOEEntityMoveTo__get_FaceDirection (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$get_IsAirborne | Address=30984156 | Signature=bool GOEngine_Implement_GOEEntityMoveTo__get_IsAirborne (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$get_IsFalling | Address=30984228 | Signature=bool GOEngine_Implement_GOEEntityMoveTo__get_IsFalling (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$get_IsMoving | Address=30984260 | Signature=bool GOEngine_Implement_GOEEntityMoveTo__get_IsMoving (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$get_IsSteepSurface | Address=30984276 | Signature=bool GOEngine_Implement_GOEEntityMoveTo__get_IsSteepSurface (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$get_MoveProxyActor | Address=30983928 | Signature=GOEngine_Implement_GOEActorEntity_o* GOEngine_Implement_GOEEntityMoveTo__get_MoveProxyActor (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$.ctor | Address=30984292 | Signature=void GOEngine_Implement_GOEEntityMoveTo___ctor (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$SetMovePos | Address=30984648 | Signature=void GOEngine_Implement_GOEEntityMoveTo__SetMovePos (GOEngine_Implement_GOEEntityMoveTo_o* __this, UnityEngine_Vector3_o pos, bool isDirectSet, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$OnMoveProxyActorChanged | Address=30984756 | Signature=void GOEngine_Implement_GOEEntityMoveTo__OnMoveProxyActorChanged (GOEngine_Implement_GOEEntityMoveTo_o* __this, bool isProxy, GOEngine_Implement_GOEActorEntity_o* oldProxy, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$MoveDir | Address=30985584 | Signature=bool GOEngine_Implement_GOEEntityMoveTo__MoveDir (GOEngine_Implement_GOEEntityMoveTo_o* __this, UnityEngine_Vector2_o dir, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$SetMoveDirMoveTarget | Address=30986044 | Signature=void GOEngine_Implement_GOEEntityMoveTo__SetMoveDirMoveTarget (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$GetMoveDirByRadius | Address=30985880 | Signature=UnityEngine_Vector3_o GOEngine_Implement_GOEEntityMoveTo__GetMoveDirByRadius (GOEngine_Implement_GOEEntityMoveTo_o* __this, UnityEngine_Vector3_o rockDir, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$GetMoveDirByRadius | Address=30986556 | Signature=UnityEngine_Vector3_o GOEngine_Implement_GOEEntityMoveTo__GetMoveDirByRadius (GOEngine_Implement_GOEActorEntity_o* actor, float speed, UnityEngine_Vector3_o rockDir, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$UpdateSlide | Address=30986900 | Signature=void GOEngine_Implement_GOEEntityMoveTo__UpdateSlide (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$ClampVelocityByHorizontalSpeed | Address=30988848 | Signature=UnityEngine_Vector3_o GOEngine_Implement_GOEEntityMoveTo__ClampVelocityByHorizontalSpeed (UnityEngine_Vector3_o v, float maxHorizontalSpeed, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$CheckGroundSurface | Address=30987252 | Signature=bool GOEngine_Implement_GOEEntityMoveTo__CheckGroundSurface (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$UpdateSlopeSlide | Address=30988616 | Signature=void GOEngine_Implement_GOEEntityMoveTo__UpdateSlopeSlide (GOEngine_Implement_GOEEntityMoveTo_o* __this, float deltaTime, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$SetSpeedRatio | Address=30988972 | Signature=void GOEngine_Implement_GOEEntityMoveTo__SetSpeedRatio (GOEngine_Implement_GOEEntityMoveTo_o* __this, float ratio, float time, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$MoveTo | Address=30988980 | Signature=bool GOEngine_Implement_GOEEntityMoveTo__MoveTo (GOEngine_Implement_GOEEntityMoveTo_o* __this, UnityEngine_Vector3_o end, float reachDistance, float targetDis, bool isOpenRoad, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$MoveTo | Address=30990208 | Signature=bool GOEngine_Implement_GOEEntityMoveTo__MoveTo (GOEngine_Implement_GOEEntityMoveTo_o* __this, System_Collections_Generic_List_Vector3__o* path, System_Collections_Generic_List_Vector3__o* faceDir, float heightOffset, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$get_Path | Address=30990452 | Signature=System_Collections_Generic_List_Vector3__o* GOEngine_Implement_GOEEntityMoveTo__get_Path (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$EndMoveByNextMove | Address=30985088 | Signature=void GOEngine_Implement_GOEEntityMoveTo__EndMoveByNextMove (GOEngine_Implement_GOEEntityMoveTo_o* __this, bool resetAccDistance, bool isResetTargetDistance, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$CheckRideMoveTo | Address=30990968 | Signature=void GOEngine_Implement_GOEEntityMoveTo__CheckRideMoveTo (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$CheckFromTarget | Address=30989936 | Signature=bool GOEngine_Implement_GOEEntityMoveTo__CheckFromTarget (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$GetPathDistanceFromTarget | Address=30991716 | Signature=float GOEngine_Implement_GOEEntityMoveTo__GetPathDistanceFromTarget (GOEngine_Implement_GOEEntityMoveTo_o* __this, int32_t index, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$GetPathDistanceFromSource | Address=30991256 | Signature=float GOEngine_Implement_GOEEntityMoveTo__GetPathDistanceFromSource (GOEngine_Implement_GOEEntityMoveTo_o* __this, int32_t index, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$get_speed | Address=30986476 | Signature=float GOEngine_Implement_GOEEntityMoveTo__get_speed (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$MoveStraight | Address=30992044 | Signature=bool GOEngine_Implement_GOEEntityMoveTo__MoveStraight (GOEngine_Implement_GOEEntityMoveTo_o* __this, UnityEngine_Vector3_o end, float _speed, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$MoveStraightByTime | Address=30992260 | Signature=bool GOEngine_Implement_GOEEntityMoveTo__MoveStraightByTime (GOEngine_Implement_GOEEntityMoveTo_o* __this, UnityEngine_Vector3_o end, float time, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$Update | Address=30992424 | Signature=void GOEngine_Implement_GOEEntityMoveTo__Update (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$UpdateSpeedRatioTime | Address=30993524 | Signature=void GOEngine_Implement_GOEEntityMoveTo__UpdateSpeedRatioTime (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$CCPlaneMove | Address=30993616 | Signature=void GOEngine_Implement_GOEEntityMoveTo__CCPlaneMove (GOEngine_Implement_GOEEntityMoveTo_o* __this, UnityEngine_Vector3_o velocity, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$SetActorPos | Address=30993784 | Signature=void GOEngine_Implement_GOEEntityMoveTo__SetActorPos (GOEngine_Implement_GOEEntityMoveTo_o* __this, UnityEngine_Vector3_o v, bool judgeHeight, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$UpdateColliderMove | Address=30993004 | Signature=void GOEngine_Implement_GOEEntityMoveTo__UpdateColliderMove (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$Vector3Equals | Address=30989776 | Signature=bool GOEngine_Implement_GOEEntityMoveTo__Vector3Equals (GOEngine_Implement_GOEEntityMoveTo_o* __this, UnityEngine_Vector3_o a, UnityEngine_Vector3_o b, bool ignoreY, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$FixPathFirstNode | Address=30994040 | Signature=void GOEngine_Implement_GOEEntityMoveTo__FixPathFirstNode (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$UpdatePathNode | Address=30992628 | Signature=void GOEngine_Implement_GOEEntityMoveTo__UpdatePathNode (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$UpdatePathNodeTarget | Address=30994260 | Signature=void GOEngine_Implement_GOEEntityMoveTo__UpdatePathNodeTarget (GOEngine_Implement_GOEEntityMoveTo_o* __this, bool firstWalk, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$UpdateMoveDirection | Address=30994396 | Signature=void GOEngine_Implement_GOEEntityMoveTo__UpdateMoveDirection (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$GetRealSpeed | Address=30993952 | Signature=float GOEngine_Implement_GOEEntityMoveTo__GetRealSpeed (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$GetInAirRealSpeedDirection | Address=30986364 | Signature=UnityEngine_Vector3_o GOEngine_Implement_GOEEntityMoveTo__GetInAirRealSpeedDirection (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$IsEnterAirDirection | Address=30994720 | Signature=bool GOEngine_Implement_GOEEntityMoveTo__IsEnterAirDirection (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$UpdateForward | Address=30994648 | Signature=void GOEngine_Implement_GOEEntityMoveTo__UpdateForward (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$OtherUpdateForward | Address=30995044 | Signature=void GOEngine_Implement_GOEEntityMoveTo__OtherUpdateForward (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$CCUpdateForward | Address=30994860 | Signature=void GOEngine_Implement_GOEEntityMoveTo__CCUpdateForward (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$SetForward | Address=30994512 | Signature=void GOEngine_Implement_GOEEntityMoveTo__SetForward (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$BeginMove | Address=30985388 | Signature=void GOEngine_Implement_GOEEntityMoveTo__BeginMove (GOEngine_Implement_GOEEntityMoveTo_o* __this, int32_t moveInputMode, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$StopMove | Address=30988212 | Signature=void GOEngine_Implement_GOEEntityMoveTo__StopMove (GOEngine_Implement_GOEEntityMoveTo_o* __this, bool isManual, bool serverStop, bool isCheckGroundSurface, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$GetMoveType | Address=30990600 | Signature=int32_t GOEngine_Implement_GOEEntityMoveTo__GetMoveType (int32_t moveInputMode, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$FireMoveStop | Address=30990616 | Signature=void GOEngine_Implement_GOEEntityMoveTo__FireMoveStop (GOEngine_Implement_GOEEntityMoveTo_o* __this, UnityEngine_Vector3_o stopPos, UnityEngine_Vector3_o faceDir, int32_t moveType, double clientTime, bool reach, bool serverStop, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$TrySyncMoveInput | Address=30993092 | Signature=void GOEngine_Implement_GOEEntityMoveTo__TrySyncMoveInput (GOEngine_Implement_GOEEntityMoveTo_o* __this, bool forceSync, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$FireCharacterControllerMoveInput | Address=30995304 | Signature=void GOEngine_Implement_GOEEntityMoveTo__FireCharacterControllerMoveInput (GOEngine_Implement_GOEEntityMoveTo_o* __this, bool firstMove, UnityEngine_Vector3_o curPos, UnityEngine_Vector3_o velocity, UnityEngine_Vector3_o faceDir, int32_t moveType, double clientTime, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$OnCCMoveDone | Address=30995656 | Signature=void GOEngine_Implement_GOEEntityMoveTo__OnCCMoveDone (GOEngine_Implement_GOEEntityMoveTo_o* __this, UnityEngine_Vector3_o velocity, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$OnCCLand | Address=30995660 | Signature=void GOEngine_Implement_GOEEntityMoveTo__OnCCLand (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$TryBeginSurfaceMove | Address=30985824 | Signature=void GOEngine_Implement_GOEEntityMoveTo__TryBeginSurfaceMove (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$Start | Address=30995664 | Signature=void GOEngine_Implement_GOEEntityMoveTo__Start (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$OnDestroy | Address=30995980 | Signature=void GOEngine_Implement_GOEEntityMoveTo__OnDestroy (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$ResetMoveData | Address=30996324 | Signature=void GOEngine_Implement_GOEEntityMoveTo__ResetMoveData (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$ClearData | Address=30990460 | Signature=void GOEngine_Implement_GOEEntityMoveTo__ClearData (GOEngine_Implement_GOEEntityMoveTo_o* __this, bool isResetAccDistance, bool isResetTargetDistance, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$StopForward | Address=30989912 | Signature=void GOEngine_Implement_GOEEntityMoveTo__StopForward (GOEngine_Implement_GOEEntityMoveTo_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveTo$$.cctor | Address=30996592 | Signature=void GOEngine_Implement_GOEEntityMoveTo___cctor (const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToDirect$$Pause | Address=30996676 | Signature=void GOEngine_Implement_GOEEntityMoveToDirect__Pause (GOEngine_Implement_GOEEntityMoveToDirect_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToDirect$$Restart | Address=30996688 | Signature=void GOEngine_Implement_GOEEntityMoveToDirect__Restart (GOEngine_Implement_GOEEntityMoveToDirect_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToDirect$$Update | Address=30996700 | Signature=void GOEngine_Implement_GOEEntityMoveToDirect__Update (GOEngine_Implement_GOEEntityMoveToDirect_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToDirect$$StartMove | Address=30997308 | Signature=void GOEngine_Implement_GOEEntityMoveToDirect__StartMove (GOEngine_Implement_GOEEntityMoveToDirect_o* __this, UnityEngine_Vector3_o startPos, UnityEngine_Vector3_o endPos, float time, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToDirect$$OnDestroy | Address=30997336 | Signature=void GOEngine_Implement_GOEEntityMoveToDirect__OnDestroy (GOEngine_Implement_GOEEntityMoveToDirect_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToDirect$$.ctor | Address=30997384 | Signature=void GOEngine_Implement_GOEEntityMoveToDirect___ctor (GOEngine_Implement_GOEEntityMoveToDirect_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacket$$.ctor | Address=25352012 | Signature=void GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket___ctor (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o __this, UnityEngine_Vector3_o pos, UnityEngine_Vector3_o velocity, UnityEngine_Vector3_o faceDir, int32_t moveType, double timestamp, bool isStop, int32_t pathId, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacket$$.ctor | Address=25352268 | Signature=void GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket___ctor (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o __this, double timestamp, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacket$$CompareTo | Address=25352304 | Signature=int32_t GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket__CompareTo (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o other, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacket$$Equals | Address=25352400 | Signature=bool GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket__Equals (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o other, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacket$$Equals | Address=25352420 | Signature=bool GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket__Equals (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o __this, Il2CppObject* obj, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacket$$GetHashCode | Address=25352552 | Signature=int32_t GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket__GetHashCode (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacket$$op_Equality | Address=25352596 | Signature=bool GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket__op_Equality (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o left, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o right, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacket$$op_Inequality | Address=25352616 | Signature=bool GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket__op_Inequality (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o left, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o right, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacket$$CreateUpperBound | Address=25352736 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket__CreateUpperBound (double timestamp, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacket$$.cctor | Address=25352772 | Signature=void GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket___cctor (const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacketBuffer$$Enqueue | Address=25352776 | Signature=void GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacketBuffer__Enqueue (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacketBuffer_o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacketBuffer$$TryPeekFirst | Address=25352920 | Signature=bool GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacketBuffer__TryPeekFirst (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacketBuffer_o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o* item, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacketBuffer$$TryGetFloor | Address=25353188 | Signature=bool GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacketBuffer__TryGetFloor (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacketBuffer_o* __this, double timestamp, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o* item, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacketBuffer$$TryPeekLast | Address=25353776 | Signature=bool GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacketBuffer__TryPeekLast (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacketBuffer_o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o* item, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacketBuffer$$TryDequeue | Address=25354044 | Signature=bool GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacketBuffer__TryDequeue (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacketBuffer_o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o* item, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacketBuffer$$Clear | Address=25354216 | Signature=void GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacketBuffer__Clear (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacketBuffer_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacketBuffer$$get_Count | Address=25354252 | Signature=int32_t GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacketBuffer__get_Count (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacketBuffer_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync.MoveSyncPacketBuffer$$.ctor | Address=25354336 | Signature=void GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacketBuffer___ctor (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacketBuffer_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$get_MoveProxyActor | Address=30997392 | Signature=GOEngine_Implement_GOEActorEntity_o* GOEngine_Implement_GOEEntityMoveToSync__get_MoveProxyActor (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$get_IsMoving | Address=30997460 | Signature=bool GOEngine_Implement_GOEEntityMoveToSync__get_IsMoving (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$get_IsAirborne | Address=30997468 | Signature=bool GOEngine_Implement_GOEEntityMoveToSync__get_IsAirborne (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$get_IsFalling | Address=30997500 | Signature=bool GOEngine_Implement_GOEEntityMoveToSync__get_IsFalling (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$get_IsJump | Address=30997508 | Signature=bool GOEngine_Implement_GOEEntityMoveToSync__get_IsJump (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$get_IsYuKong | Address=30997516 | Signature=bool GOEngine_Implement_GOEEntityMoveToSync__get_IsYuKong (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$get_AirborneSeq | Address=30997524 | Signature=int32_t GOEngine_Implement_GOEEntityMoveToSync__get_AirborneSeq (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$get_FaceDirection | Address=30997532 | Signature=System_Nullable_Vector3__o GOEngine_Implement_GOEEntityMoveToSync__get_FaceDirection (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$ResetJumpData | Address=30997544 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__ResetJumpData (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$ResetCommonData | Address=30997560 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__ResetCommonData (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$ResetCorrectionData | Address=30997568 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__ResetCorrectionData (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$ResetMoveData | Address=30997628 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__ResetMoveData (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$ResetAll | Address=30997796 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__ResetAll (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$Update | Address=30997892 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__Update (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$HandleBufferLag | Address=30998868 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__HandleBufferLag (GOEngine_Implement_GOEEntityMoveToSync_o* __this, double now, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$InvokeNextFrameAction | Address=30998388 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__InvokeNextFrameAction (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$UpdateCorrection | Address=30998544 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__UpdateCorrection (GOEngine_Implement_GOEEntityMoveToSync_o* __this, double now, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$SetCorrectionTarget | Address=31001580 | Signature=bool GOEngine_Implement_GOEEntityMoveToSync__SetCorrectionTarget (GOEngine_Implement_GOEEntityMoveToSync_o* __this, UnityEngine_Vector3_o target, System_Action_o* onCorrectionFinished, float correctionDuration, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$UpdateActorPos | Address=31000020 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__UpdateActorPos (GOEngine_Implement_GOEEntityMoveToSync_o* __this, double now, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$GetStopHightTolerance | Address=31002716 | Signature=float GOEngine_Implement_GOEEntityMoveToSync__GetStopHightTolerance (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$CheckNearEnd | Address=31002776 | Signature=bool GOEngine_Implement_GOEEntityMoveToSync__CheckNearEnd (GOEngine_Implement_GOEEntityMoveToSync_o* __this, UnityEngine_Vector3_o curPos, UnityEngine_Vector3_o end, int32_t moveType, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$CheckNearEnd | Address=31002172 | Signature=bool GOEngine_Implement_GOEEntityMoveToSync__CheckNearEnd (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$LerpMove | Address=31003432 | Signature=UnityEngine_Vector3_o GOEngine_Implement_GOEEntityMoveToSync__LerpMove (GOEngine_Implement_GOEEntityMoveToSync_o* __this, UnityEngine_Vector3_o curPos, UnityEngine_Vector3_o target, float speed, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$LerpMove | Address=31001896 | Signature=UnityEngine_Vector3_o GOEngine_Implement_GOEEntityMoveToSync__LerpMove (GOEngine_Implement_GOEEntityMoveToSync_o* __this, UnityEngine_Vector3_o curPos, UnityEngine_Vector3_o target, float horizontalSpeed, float verticalSpeed, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$UpdateLogicPos | Address=30999664 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__UpdateLogicPos (GOEngine_Implement_GOEEntityMoveToSync_o* __this, double now, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$TryDequeuePacket | Address=30999296 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__TryDequeuePacket (GOEngine_Implement_GOEEntityMoveToSync_o* __this, double now, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$OnDequeueMovePacket | Address=31003528 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__OnDequeueMovePacket (GOEngine_Implement_GOEEntityMoveToSync_o* __this, double now, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o packet, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$FixAirborneOnStopMove | Address=31003832 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__FixAirborneOnStopMove (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$OnDequeueJumpPacket | Address=31003688 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__OnDequeueJumpPacket (GOEngine_Implement_GOEEntityMoveToSync_o* __this, double now, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o packet, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$OnJumpStop | Address=31004360 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__OnJumpStop (GOEngine_Implement_GOEEntityMoveToSync_o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o packet, double now, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$OnJumpAction | Address=31004148 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__OnJumpAction (GOEngine_Implement_GOEEntityMoveToSync_o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o packet, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$GetJumpVerticalVelocity | Address=31004572 | Signature=float GOEngine_Implement_GOEEntityMoveToSync__GetJumpVerticalVelocity (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$GetJumpVelocity | Address=31004460 | Signature=float GOEngine_Implement_GOEEntityMoveToSync__GetJumpVelocity (GOEngine_Implement_GOEEntityMoveToSync_o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o packet, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$UpdateJumpAction | Address=31000832 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__UpdateJumpAction (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$StopJump | Address=31004636 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__StopJump (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$StopMove | Address=31003028 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__StopMove (GOEngine_Implement_GOEEntityMoveToSync_o* __this, int32_t moveType, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$CalcNetworkDelayCompensation | Address=30998112 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__CalcNetworkDelayCompensation (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$get_RenderTimestamp | Address=30998436 | Signature=double GOEngine_Implement_GOEEntityMoveToSync__get_RenderTimestamp (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$SetFaceDirection | Address=31001736 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__SetFaceDirection (GOEngine_Implement_GOEEntityMoveToSync_o* __this, UnityEngine_Vector3_o dir, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$SetRenderPos | Address=31001400 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__SetRenderPos (GOEngine_Implement_GOEEntityMoveToSync_o* __this, UnityEngine_Vector3_o pos, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$FixActorPos | Address=31003440 | Signature=UnityEngine_Vector3_o GOEngine_Implement_GOEEntityMoveToSync__FixActorPos (GOEngine_Implement_GOEEntityMoveToSync_o* __this, UnityEngine_Vector3_o curPos, UnityEngine_Vector3_o newPos, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$FixActorPosY | Address=31003772 | Signature=UnityEngine_Vector3_o GOEngine_Implement_GOEEntityMoveToSync__FixActorPosY (GOEngine_Implement_GOEEntityMoveToSync_o* __this, UnityEngine_Vector3_o curPos, UnityEngine_Vector3_o newPos, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$FixActorPosXZByObstacle | Address=31002236 | Signature=UnityEngine_Vector3_o GOEngine_Implement_GOEEntityMoveToSync__FixActorPosXZByObstacle (GOEngine_Implement_GOEEntityMoveToSync_o* __this, UnityEngine_Vector3_o curPos, UnityEngine_Vector3_o newPos, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$FixUphillY | Address=31004652 | Signature=UnityEngine_Vector3_o GOEngine_Implement_GOEEntityMoveToSync__FixUphillY (GOEngine_Implement_GOEEntityMoveToSync_o* __this, UnityEngine_Vector3_o newPos, UnityEngine_Vector3_o curPos, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$FixDownhillY | Address=31004940 | Signature=UnityEngine_Vector3_o GOEngine_Implement_GOEEntityMoveToSync__FixDownhillY (GOEngine_Implement_GOEEntityMoveToSync_o* __this, UnityEngine_Vector3_o newPos, UnityEngine_Vector3_o curPos, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$Start | Address=31005164 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__Start (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$OnDestroy | Address=31005168 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__OnDestroy (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$OnSyncMove | Address=31005172 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__OnSyncMove (GOEngine_Implement_GOEEntityMoveToSync_o* __this, UnityEngine_Vector3_o pos, UnityEngine_Vector3_o velocity, UnityEngine_Vector3_o faceDir, int32_t moveType, double svrTime, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$OnSyncStop | Address=31005484 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__OnSyncStop (GOEngine_Implement_GOEEntityMoveToSync_o* __this, UnityEngine_Vector3_o stopPos, UnityEngine_Vector3_o faceDir, int32_t moveType, double clientTime, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$ImmediatelyStop | Address=31005816 | Signature=void GOEngine_Implement_GOEEntityMoveToSync__ImmediatelyStop (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$.ctor | Address=31005820 | Signature=void GOEngine_Implement_GOEEntityMoveToSync___ctor (GOEngine_Implement_GOEEntityMoveToSync_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEEntityMoveToSync$$.cctor | Address=31006056 | Signature=void GOEngine_Implement_GOEEntityMoveToSync___cctor (const MethodInfo* method);
- GOEngine.Implement.GOEEntityQingGongSync$$QingGongSyncMoveDir | Address=24991492 | Signature=void GOEngine_Implement_GOEEntityQingGongSync__QingGongSyncMoveDir (GOEngine_Implement_GOEEntityQingGongSync_o* __this, int32_t qinggongIndex, UnityEngine_Vector3_o pos, UnityEngine_Vector3_o dir, System_Action_int__o* OnQingGongAct, const MethodInfo* method);
- GOEngine.Implement.GOEEntityShadow$$OnMoveProxyActorChanged | Address=24994976 | Signature=void GOEngine_Implement_GOEEntityShadow__OnMoveProxyActorChanged (GOEngine_Implement_GOEEntityShadow_o* __this, bool isProxy, GOEngine_Implement_GOEActorEntity_o* oldProxy, const MethodInfo* method);
- GOEngine.Implement.GOEActorEntity$$MoveTo | Address=23463112 | Signature=bool GOEngine_Implement_GOEActorEntity__MoveTo (GOEngine_Implement_GOEActorEntity_o* __this, UnityEngine_Vector3_o pos, float reachDistance, float targetActDistance, bool isOpenRoad, const MethodInfo* method);
- GOEngine.Implement.GOEActorEntity$$MoveTo | Address=23463144 | Signature=bool GOEngine_Implement_GOEActorEntity__MoveTo (GOEngine_Implement_GOEActorEntity_o* __this, System_Collections_Generic_List_Vector3__o* path, System_Collections_Generic_List_Vector3__o* faceDir, float heightOffset, const MethodInfo* method);
- GOEngine.Implement.GOEActorEntity$$RemoteSimulatedMoveTo | Address=23463172 | Signature=bool GOEngine_Implement_GOEActorEntity__RemoteSimulatedMoveTo (GOEngine_Implement_GOEActorEntity_o* __this, UnityEngine_Vector3_o start, UnityEngine_Vector3_o target, const MethodInfo* method);
- GOEngine.Implement.GOEActorEntity$$MoveToDirection | Address=23463192 | Signature=bool GOEngine_Implement_GOEActorEntity__MoveToDirection (GOEngine_Implement_GOEActorEntity_o* __this, UnityEngine_Vector3_o moveDir, UnityEngine_Vector3_o faceDir, const MethodInfo* method);
- GOEngine.Implement.GOEActorEntity$$OnSyncMove | Address=23463976 | Signature=void GOEngine_Implement_GOEActorEntity__OnSyncMove (GOEngine_Implement_GOEActorEntity_o* __this, UnityEngine_Vector3_o pos, UnityEngine_Vector3_o velocity, UnityEngine_Vector3_o faceDir, int32_t moveType, double svrTime, const MethodInfo* method);
- GOEngine.Implement.GOEActorEntity$$get_OnMoveFromTargetDistance | Address=23465228 | Signature=System_Action_o* GOEngine_Implement_GOEActorEntity__get_OnMoveFromTargetDistance (GOEngine_Implement_GOEActorEntity_o* __this, const MethodInfo* method);
- GOEngine.Implement.GOEActorEntity$$set_OnMoveFromTargetDistance | Address=23465236 | Signature=void GOEngine_Implement_GOEActorEntity__set_OnMoveFromTargetDistance (GOEngine_Implement_GOEActorEntity_o* __this, System_Action_o* value, const MethodInfo* method);
- GOEngine.Implement.GOEActorEntity$$QingGongSyncMoveDir | Address=23466068 | Signature=void GOEngine_Implement_GOEActorEntity__QingGongSyncMoveDir (GOEngine_Implement_GOEActorEntity_o* __this, int32_t qinggongIndex, UnityEngine_Vector3_o pos, UnityEngine_Vector3_o dir, System_Action_int__o* OnQingGongAct, const MethodInfo* method);
- TMPro.TMP_InputField$$MoveToEndOfLine | Address=24758420 | Signature=void TMPro_TMP_InputField__MoveToEndOfLine (TMPro_TMP_InputField_o* __this, bool shift, bool ctrl, const MethodInfo* method);
- TMPro.TMP_InputField$$MoveToStartOfLine | Address=24758824 | Signature=void TMPro_TMP_InputField__MoveToStartOfLine (TMPro_TMP_InputField_o* __this, bool shift, bool ctrl, const MethodInfo* method);
- ETCDPad.OnMoveStartHandler$$.ctor | Address=15633564 | Signature=void ETCDPad_OnMoveStartHandler___ctor (ETCDPad_OnMoveStartHandler_o* __this, const MethodInfo* method);
- ETCDPad.OnMoveHandler$$.ctor | Address=15633412 | Signature=void ETCDPad_OnMoveHandler___ctor (ETCDPad_OnMoveHandler_o* __this, const MethodInfo* method);
- ETCDPad.OnMoveSpeedHandler$$.ctor | Address=15633488 | Signature=void ETCDPad_OnMoveSpeedHandler___ctor (ETCDPad_OnMoveSpeedHandler_o* __this, const MethodInfo* method);
- ETCDPad.OnMoveEndHandler$$.ctor | Address=15633404 | Signature=void ETCDPad_OnMoveEndHandler___ctor (ETCDPad_OnMoveEndHandler_o* __this, const MethodInfo* method);
- ETCJoystick.OnMoveStartHandler$$.ctor | Address=15633812 | Signature=void ETCJoystick_OnMoveStartHandler___ctor (ETCJoystick_OnMoveStartHandler_o* __this, const MethodInfo* method);
- ETCJoystick.OnMoveSpeedHandler$$.ctor | Address=15633736 | Signature=void ETCJoystick_OnMoveSpeedHandler___ctor (ETCJoystick_OnMoveSpeedHandler_o* __this, const MethodInfo* method);
- ETCJoystick.OnMoveHandler$$.ctor | Address=15633660 | Signature=void ETCJoystick_OnMoveHandler___ctor (ETCJoystick_OnMoveHandler_o* __this, const MethodInfo* method);
- ETCJoystick.OnMoveEndHandler$$.ctor | Address=15633652 | Signature=void ETCJoystick_OnMoveEndHandler___ctor (ETCJoystick_OnMoveEndHandler_o* __this, const MethodInfo* method);
- ETCTouchPad.OnMoveStartHandler$$.ctor | Address=15634196 | Signature=void ETCTouchPad_OnMoveStartHandler___ctor (ETCTouchPad_OnMoveStartHandler_o* __this, const MethodInfo* method);
- ETCTouchPad.OnMoveHandler$$.ctor | Address=15634044 | Signature=void ETCTouchPad_OnMoveHandler___ctor (ETCTouchPad_OnMoveHandler_o* __this, const MethodInfo* method);
- ETCTouchPad.OnMoveSpeedHandler$$.ctor | Address=15634120 | Signature=void ETCTouchPad_OnMoveSpeedHandler___ctor (ETCTouchPad_OnMoveSpeedHandler_o* __this, const MethodInfo* method);
- ETCTouchPad.OnMoveEndHandler$$.ctor | Address=15634036 | Signature=void ETCTouchPad_OnMoveEndHandler___ctor (ETCTouchPad_OnMoveEndHandler_o* __this, const MethodInfo* method);
- GOGUI.UILoopListView$$MoveToIndex | Address=15411956 | Signature=void GOGUI_UILoopListView__MoveToIndex (GOGUI_UILoopListView_o* __this, int32_t index, float offset, const MethodInfo* method);
- AIBT.AISmartAgent$$MoveToPos | Address=17680056 | Signature=int32_t AIBT_AISmartAgent__MoveToPos (AIBT_AISmartAgent_o* __this, System_Single_array* position, bool fightMove, const MethodInfo* method);
- AIBT.AISmartAgent$$MoveToTarget | Address=17680064 | Signature=int32_t AIBT_AISmartAgent__MoveToTarget (AIBT_AISmartAgent_o* __this, int64_t targetId, System_Single_array* angles, float offset, bool fightMove, const MethodInfo* method);
- IngameDebugConsole.DebugLogPopup.<MoveToPosAnimation>d__24$$.ctor | Address=38037908 | Signature=void IngameDebugConsole_DebugLogPopup__MoveToPosAnimation_d__24___ctor (IngameDebugConsole_DebugLogPopup__MoveToPosAnimation_d__24_o* __this, int32_t __1__state, const MethodInfo* method);
- IngameDebugConsole.DebugLogPopup.<MoveToPosAnimation>d__24$$System.IDisposable.Dispose | Address=38039708 | Signature=void IngameDebugConsole_DebugLogPopup__MoveToPosAnimation_d__24__System_IDisposable_Dispose (IngameDebugConsole_DebugLogPopup__MoveToPosAnimation_d__24_o* __this, const MethodInfo* method);
- IngameDebugConsole.DebugLogPopup.<MoveToPosAnimation>d__24$$MoveNext | Address=38039712 | Signature=bool IngameDebugConsole_DebugLogPopup__MoveToPosAnimation_d__24__MoveNext (IngameDebugConsole_DebugLogPopup__MoveToPosAnimation_d__24_o* __this, const MethodInfo* method);
- IngameDebugConsole.DebugLogPopup.<MoveToPosAnimation>d__24$$System.Collections.Generic.IEnumerator<System.Object>.get_Current | Address=38039984 | Signature=Il2CppObject* IngameDebugConsole_DebugLogPopup__MoveToPosAnimation_d__24__System_Collections_Generic_IEnumerator_System_Object__get_Current (IngameDebugConsole_DebugLogPopup__MoveToPosAnimation_d__24_o* __this, const MethodInfo* method);
- IngameDebugConsole.DebugLogPopup.<MoveToPosAnimation>d__24$$System.Collections.IEnumerator.Reset | Address=38039992 | Signature=void IngameDebugConsole_DebugLogPopup__MoveToPosAnimation_d__24__System_Collections_IEnumerator_Reset (IngameDebugConsole_DebugLogPopup__MoveToPosAnimation_d__24_o* __this, const MethodInfo* method);
- IngameDebugConsole.DebugLogPopup.<MoveToPosAnimation>d__24$$System.Collections.IEnumerator.get_Current | Address=38040056 | Signature=Il2CppObject* IngameDebugConsole_DebugLogPopup__MoveToPosAnimation_d__24__System_Collections_IEnumerator_get_Current (IngameDebugConsole_DebugLogPopup__MoveToPosAnimation_d__24_o* __this, const MethodInfo* method);
- IngameDebugConsole.DebugLogPopup$$MoveToPosAnimation | Address=38037764 | Signature=System_Collections_IEnumerator_o* IngameDebugConsole_DebugLogPopup__MoveToPosAnimation (IngameDebugConsole_DebugLogPopup_o* __this, UnityEngine_Vector3_o targetPos, const MethodInfo* method);

Focused methods emitted: 655


## All methods around movement/network send paths

- Mono.Runtime$$RemoveSignalHandlers | Address=29129840 | Signature=void Mono_Runtime__RemoveSignalHandlers (const MethodInfo* method);
- Mono.Security.X509.PKCS12$$RemoveCertificate | Address=26410728 | Signature=void Mono_Security_X509_PKCS12__RemoveCertificate (Mono_Security_X509_PKCS12_o* __this, Mono_Security_X509_X509Certificate_o* cert, const MethodInfo* method);
- Mono.Security.X509.PKCS12$$RemoveCertificate | Address=26412140 | Signature=void Mono_Security_X509_PKCS12__RemoveCertificate (Mono_Security_X509_PKCS12_o* __this, Mono_Security_X509_X509Certificate_o* cert, System_Collections_IDictionary_o* attrs, const MethodInfo* method);
- Mono.Security.X509.X509CertificateCollection.X509CertificateEnumerator$$System.Collections.IEnumerator.MoveNext | Address=37517416 | Signature=bool Mono_Security_X509_X509CertificateCollection_X509CertificateEnumerator__System_Collections_IEnumerator_MoveNext (Mono_Security_X509_X509CertificateCollection_X509CertificateEnumerator_o* __this, const MethodInfo* method);
- Mono.Security.X509.X509CertificateCollection.X509CertificateEnumerator$$MoveNext | Address=37517764 | Signature=bool Mono_Security_X509_X509CertificateCollection_X509CertificateEnumerator__MoveNext (Mono_Security_X509_X509CertificateCollection_X509CertificateEnumerator_o* __this, const MethodInfo* method);
- Mono.Security.Cryptography.KeyPairPersistence$$Remove | Address=22793868 | Signature=void Mono_Security_Cryptography_KeyPairPersistence__Remove (Mono_Security_Cryptography_KeyPairPersistence_o* __this, const MethodInfo* method);
- Mono.Security.Cryptography.PKCS8.PrivateKeyInfo$$RemoveLeadingZero | Address=21047028 | Signature=System_Byte_array* Mono_Security_Cryptography_PKCS8_PrivateKeyInfo__RemoveLeadingZero (System_Byte_array* bigInt, const MethodInfo* method);
- Mono.Security.Cryptography.RSAManaged$$remove_KeyGenerated | Address=17786168 | Signature=void Mono_Security_Cryptography_RSAManaged__remove_KeyGenerated (Mono_Security_Cryptography_RSAManaged_o* __this, Mono_Security_Cryptography_RSAManaged_KeyGeneratedEventHandler_o* value, const MethodInfo* method);
- Mono.Security.Cryptography.DSAManaged$$remove_KeyGenerated | Address=32461972 | Signature=void Mono_Security_Cryptography_DSAManaged__remove_KeyGenerated (Mono_Security_Cryptography_DSAManaged_o* __this, Mono_Security_Cryptography_DSAManaged_KeyGeneratedEventHandler_o* value, const MethodInfo* method);
- System.ThrowHelper$$IfNullAndNullsAreIllegalThenThrow<GOEEntityMoveToSync.MoveSyncPacket> | Address=14095676 | Signature=void System_ThrowHelper__IfNullAndNullsAreIllegalThenThrow_GOEEntityMoveToSync_MoveSyncPacket_ (Il2CppObject* value, int32_t argName, const MethodInfo_D7153C* method);
- System.Array.ArrayEnumerator$$MoveNext | Address=31665892 | Signature=bool System_Array_ArrayEnumerator__MoveNext (System_Array_ArrayEnumerator_o* __this, const MethodInfo* method);
- System.Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=13472552 | Signature=void System_Array_InternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Array_InternalEnumerator_T__o __this, System_Array_o* array, const MethodInfo_CD9328* method);
- System.Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$Dispose | Address=13472568 | Signature=void System_Array_InternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___Dispose (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD9338* method);
- System.Array.InternalEnumerator<ArraySegment<byte>>$$MoveNext | Address=12902924 | Signature=bool System_Array_InternalEnumerator_ArraySegment_byte____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C4E20C* method);
- System.Array.InternalEnumerator<IntervalTree.Entry<object>>$$MoveNext | Address=12903496 | Signature=bool System_Array_InternalEnumerator_IntervalTree_Entry_object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C4E448* method);
- System.Array.InternalEnumerator<XHashtable.XHashtableState.Entry<object>>$$MoveNext | Address=12904108 | Signature=bool System_Array_InternalEnumerator_XHashtable_XHashtableState_Entry_object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C4E6AC* method);
- System.Array.InternalEnumerator<Dictionary.Entry<KeyValuePair<object, object>, object>>$$MoveNext | Address=12904680 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_KeyValuePair_object__object___object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C4E8E8* method);
- System.Array.InternalEnumerator<Dictionary.Entry<ValueTuple<object, int>, object>>$$MoveNext | Address=12905280 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_ValueTuple_object__int___object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C4EB40* method);
- System.Array.InternalEnumerator<Dictionary.Entry<char, Nullable<ByteEnum>>>$$MoveNext | Address=12905880 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_char__Nullable_ByteEnum_____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C4ED98* method);
- System.Array.InternalEnumerator<Dictionary.Entry<char, char>>$$MoveNext | Address=12906448 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_char__char____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C4EFD0* method);
- System.Array.InternalEnumerator<Dictionary.Entry<char, int>>$$MoveNext | Address=12907016 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_char__int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C4F208* method);
- System.Array.InternalEnumerator<Dictionary.Entry<char, object>>$$MoveNext | Address=12907588 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_char__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C4F444* method);
- System.Array.InternalEnumerator<Dictionary.Entry<EffectHandle, object>>$$MoveNext | Address=12908200 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_EffectHandle__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C4F6A8* method);
- System.Array.InternalEnumerator<Dictionary.Entry<Guid, EventDescription>>$$MoveNext | Address=12908800 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_Guid__EventDescription____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C4F900* method);
- System.Array.InternalEnumerator<Dictionary.Entry<Guid, object>>$$MoveNext | Address=12909400 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_Guid__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C4FB58* method);
- System.Array.InternalEnumerator<Dictionary.Entry<int, bool>>$$MoveNext | Address=12910000 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_int__bool____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C4FDB0* method);
- System.Array.InternalEnumerator<Dictionary.Entry<int, byte>>$$MoveNext | Address=12910572 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_int__byte____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C4FFEC* method);
- System.Array.InternalEnumerator<Dictionary.Entry<int, char>>$$MoveNext | Address=12911144 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_int__char____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C50228* method);
- System.Array.InternalEnumerator<Dictionary.Entry<int, DateTime>>$$MoveNext | Address=12911716 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_int__DateTime____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C50464* method);
- System.Array.InternalEnumerator<Dictionary.Entry<int, int>>$$MoveNext | Address=12912328 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_int__int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C506C8* method);
- System.Array.InternalEnumerator<Dictionary.Entry<int, long>>$$MoveNext | Address=12912900 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_int__long____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C50904* method);
- System.Array.InternalEnumerator<Dictionary.Entry<int, object>>$$MoveNext | Address=12913512 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_int__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C50B68* method);
- System.Array.InternalEnumerator<Dictionary.Entry<int, float>>$$MoveNext | Address=12914124 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_int__float____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C50DCC* method);
- System.Array.InternalEnumerator<Dictionary.Entry<int, Vector3>>$$MoveNext | Address=12914696 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_int__Vector3____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C51008* method);
- System.Array.InternalEnumerator<Dictionary.Entry<int, TcpClient.MsgLogInfo>>$$MoveNext | Address=12915308 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_int__TcpClient_MsgLogInfo____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5126C* method);
- System.Array.InternalEnumerator<Dictionary.Entry<Int32Enum, bool>>$$MoveNext | Address=12915924 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_Int32Enum__bool____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C514D4* method);
- System.Array.InternalEnumerator<Dictionary.Entry<Int32Enum, int>>$$MoveNext | Address=12916496 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_Int32Enum__int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C51710* method);
- System.Array.InternalEnumerator<Dictionary.Entry<Int32Enum, long>>$$MoveNext | Address=12917068 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_Int32Enum__long____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5194C* method);
- System.Array.InternalEnumerator<Dictionary.Entry<Int32Enum, object>>$$MoveNext | Address=12917680 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_Int32Enum__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C51BB0* method);
- System.Array.InternalEnumerator<Dictionary.Entry<long, KeyValuePair<float, float>>>$$MoveNext | Address=12918292 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_long__KeyValuePair_float__float_____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C51E14* method);
- System.Array.InternalEnumerator<Dictionary.Entry<long, byte>>$$MoveNext | Address=12918904 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_long__byte____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C52078* method);
- System.Array.InternalEnumerator<Dictionary.Entry<long, DateTime>>$$MoveNext | Address=12919516 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_long__DateTime____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C522DC* method);
- System.Array.InternalEnumerator<Dictionary.Entry<long, int>>$$MoveNext | Address=12920128 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_long__int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C52540* method);
- System.Array.InternalEnumerator<Dictionary.Entry<long, long>>$$MoveNext | Address=12920740 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_long__long____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C527A4* method);
- System.Array.InternalEnumerator<Dictionary.Entry<long, object>>$$MoveNext | Address=12921352 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_long__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C52A08* method);
- System.Array.InternalEnumerator<Dictionary.Entry<Int64Enum, object>>$$MoveNext | Address=12921964 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_Int64Enum__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C52C6C* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, ArrayMetadata>>$$MoveNext | Address=12922576 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__ArrayMetadata____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C52ED0* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, bool>>$$MoveNext | Address=12923176 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__bool____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C53128* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, byte>>$$MoveNext | Address=12923788 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__byte____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5338C* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, Decimal>>$$MoveNext | Address=12924400 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__Decimal____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C535F0* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, EventInstance>>$$MoveNext | Address=12925000 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__EventInstance____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C53848* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, int>>$$MoveNext | Address=12925612 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C53AAC* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, Int32Enum>>$$MoveNext | Address=12926224 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__Int32Enum____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C53D10* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, long>>$$MoveNext | Address=12926836 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__long____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C53F74* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, object>>$$MoveNext | Address=12927448 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C541D8* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, ObjectMetadata>>$$MoveNext | Address=12928060 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__ObjectMetadata____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5443C* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, Playable>>$$MoveNext | Address=12928680 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__Playable____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C546A8* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, PropertyMetadata>>$$MoveNext | Address=12929280 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__PropertyMetadata____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C54900* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, ResourceLocator>>$$MoveNext | Address=12929900 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__ResourceLocator____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C54B6C* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, float>>$$MoveNext | Address=12930500 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__float____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C54DC4* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, uint>>$$MoveNext | Address=12931112 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__uint____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C55028* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, Vector3>>$$MoveNext | Address=12931724 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__Vector3____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5528C* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, XPathNodeRef>>$$MoveNext | Address=12932324 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__XPathNodeRef____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C554E4* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, myPropInfo>>$$MoveNext | Address=12932924 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__myPropInfo____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5573C* method);
- System.Array.InternalEnumerator<Dictionary.Entry<object, RuntimeManager.LoadedBank>>$$MoveNext | Address=12933540 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_object__RuntimeManager_LoadedBank____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C559A4* method);
- System.Array.InternalEnumerator<Dictionary.Entry<float, object>>$$MoveNext | Address=12934140 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_float__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C55BFC* method);
- System.Array.InternalEnumerator<Dictionary.Entry<uint, int>>$$MoveNext | Address=12934752 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_uint__int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C55E60* method);
- System.Array.InternalEnumerator<Dictionary.Entry<uint, object>>$$MoveNext | Address=12935324 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_uint__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5609C* method);
- System.Array.InternalEnumerator<Dictionary.Entry<XPathNodeRef, XPathNodeRef>>$$MoveNext | Address=12935936 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_XPathNodeRef__XPathNodeRef____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C56300* method);
- System.Array.InternalEnumerator<Dictionary.Entry<ExtensionRegistry.ExtensionIntPair, object>>$$MoveNext | Address=12936556 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_ExtensionRegistry_ExtensionIntPair__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5656C* method);
- System.Array.InternalEnumerator<Dictionary.Entry<SpriteLibrary.StringAndHash, object>>$$MoveNext | Address=12937156 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_SpriteLibrary_StringAndHash__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C567C4* method);
- System.Array.InternalEnumerator<Dictionary.Entry<TerrainUtility.TerrainMap.TileCoord, object>>$$MoveNext | Address=12937756 | Signature=bool System_Array_InternalEnumerator_Dictionary_Entry_TerrainUtility_TerrainMap_TileCoord__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C56A1C* method);
- System.Array.InternalEnumerator<KeyValuePair<KeyValuePair<object, object>, object>>$$MoveNext | Address=12938368 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_KeyValuePair_object__object___object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C56C80* method);
- System.Array.InternalEnumerator<KeyValuePair<StructMultiKey<object, object>, object>>$$MoveNext | Address=12938980 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_StructMultiKey_object__object___object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C56EE4* method);
- System.Array.InternalEnumerator<KeyValuePair<ValueTuple<object, int>, object>>$$MoveNext | Address=12939592 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_ValueTuple_object__int___object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C57148* method);
- System.Array.InternalEnumerator<KeyValuePair<char, Nullable<ByteEnum>>>$$MoveNext | Address=12940204 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_char__Nullable_ByteEnum_____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C573AC* method);
- System.Array.InternalEnumerator<KeyValuePair<char, char>>$$MoveNext | Address=12940760 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_char__char____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C575D8* method);
- System.Array.InternalEnumerator<KeyValuePair<char, int>>$$MoveNext | Address=12941316 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_char__int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C57804* method);
- System.Array.InternalEnumerator<KeyValuePair<char, object>>$$MoveNext | Address=12941880 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_char__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C57A38* method);
- System.Array.InternalEnumerator<KeyValuePair<DateTime, int>>$$MoveNext | Address=12942452 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_DateTime__int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C57C74* method);
- System.Array.InternalEnumerator<KeyValuePair<DateTime, object>>$$MoveNext | Address=12943024 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_DateTime__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C57EB0* method);
- System.Array.InternalEnumerator<KeyValuePair<EffectHandle, object>>$$MoveNext | Address=12943596 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_EffectHandle__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C580EC* method);
- System.Array.InternalEnumerator<KeyValuePair<Guid, EventDescription>>$$MoveNext | Address=12944208 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_Guid__EventDescription____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C58350* method);
- System.Array.InternalEnumerator<KeyValuePair<Guid, object>>$$MoveNext | Address=12944820 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_Guid__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C585B4* method);
- System.Array.InternalEnumerator<KeyValuePair<int, bool>>$$MoveNext | Address=12945432 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_int__bool____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C58818* method);
- System.Array.InternalEnumerator<KeyValuePair<int, byte>>$$MoveNext | Address=12945996 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_int__byte____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C58A4C* method);
- System.Array.InternalEnumerator<KeyValuePair<int, char>>$$MoveNext | Address=12946560 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_int__char____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C58C80* method);
- System.Array.InternalEnumerator<KeyValuePair<int, DateTime>>$$MoveNext | Address=12947124 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_int__DateTime____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C58EB4* method);
- System.Array.InternalEnumerator<KeyValuePair<int, int>>$$MoveNext | Address=12947696 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_int__int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C590F0* method);
- System.Array.InternalEnumerator<KeyValuePair<int, long>>$$MoveNext | Address=12948260 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_int__long____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C59324* method);
- System.Array.InternalEnumerator<KeyValuePair<int, object>>$$MoveNext | Address=12948832 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_int__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C59560* method);
- System.Array.InternalEnumerator<KeyValuePair<int, float>>$$MoveNext | Address=12949404 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_int__float____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5979C* method);
- System.Array.InternalEnumerator<KeyValuePair<int, Vector3>>$$MoveNext | Address=12949968 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_int__Vector3____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C599D0* method);
- System.Array.InternalEnumerator<KeyValuePair<int, TcpClient.MsgLogInfo>>$$MoveNext | Address=12950540 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_int__TcpClient_MsgLogInfo____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C59C0C* method);
- System.Array.InternalEnumerator<KeyValuePair<Int32Enum, bool>>$$MoveNext | Address=12951160 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_Int32Enum__bool____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C59E78* method);
- System.Array.InternalEnumerator<KeyValuePair<Int32Enum, int>>$$MoveNext | Address=12951724 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_Int32Enum__int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5A0AC* method);
- System.Array.InternalEnumerator<KeyValuePair<Int32Enum, long>>$$MoveNext | Address=12952288 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_Int32Enum__long____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5A2E0* method);
- System.Array.InternalEnumerator<KeyValuePair<Int32Enum, object>>$$MoveNext | Address=12952860 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_Int32Enum__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5A51C* method);
- System.Array.InternalEnumerator<KeyValuePair<long, KeyValuePair<float, float>>>$$MoveNext | Address=12953432 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_long__KeyValuePair_float__float_____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5A758* method);
- System.Array.InternalEnumerator<KeyValuePair<long, byte>>$$MoveNext | Address=12954004 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_long__byte____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5A994* method);
- System.Array.InternalEnumerator<KeyValuePair<long, DateTime>>$$MoveNext | Address=12954576 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_long__DateTime____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5ABD0* method);
- System.Array.InternalEnumerator<KeyValuePair<long, int>>$$MoveNext | Address=12955148 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_long__int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5AE0C* method);
- System.Array.InternalEnumerator<KeyValuePair<long, long>>$$MoveNext | Address=12955720 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_long__long____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5B048* method);
- System.Array.InternalEnumerator<KeyValuePair<long, object>>$$MoveNext | Address=12956292 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_long__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5B284* method);
- System.Array.InternalEnumerator<KeyValuePair<Int64Enum, object>>$$MoveNext | Address=12956864 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_Int64Enum__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5B4C0* method);
- System.Array.InternalEnumerator<KeyValuePair<object, ArrayMetadata>>$$MoveNext | Address=12957436 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__ArrayMetadata____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5B6FC* method);
- System.Array.InternalEnumerator<KeyValuePair<object, bool>>$$MoveNext | Address=12958048 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__bool____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5B960* method);
- System.Array.InternalEnumerator<KeyValuePair<object, byte>>$$MoveNext | Address=12958620 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__byte____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5BB9C* method);
- System.Array.InternalEnumerator<KeyValuePair<object, Decimal>>$$MoveNext | Address=12959192 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__Decimal____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5BDD8* method);
- System.Array.InternalEnumerator<KeyValuePair<object, EventInstance>>$$MoveNext | Address=12959804 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__EventInstance____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5C03C* method);
- System.Array.InternalEnumerator<KeyValuePair<object, int>>$$MoveNext | Address=12960376 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5C278* method);
- System.Array.InternalEnumerator<KeyValuePair<object, Int32Enum>>$$MoveNext | Address=12960948 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__Int32Enum____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5C4B4* method);
- System.Array.InternalEnumerator<KeyValuePair<object, long>>$$MoveNext | Address=12961520 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__long____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5C6F0* method);
- System.Array.InternalEnumerator<KeyValuePair<object, object>>$$MoveNext | Address=12962092 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5C92C* method);
- System.Array.InternalEnumerator<KeyValuePair<object, ObjectMetadata>>$$MoveNext | Address=12962664 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__ObjectMetadata____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5CB68* method);
- System.Array.InternalEnumerator<KeyValuePair<object, Playable>>$$MoveNext | Address=12963264 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__Playable____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5CDC0* method);
- System.Array.InternalEnumerator<KeyValuePair<object, PropertyMetadata>>$$MoveNext | Address=12963876 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__PropertyMetadata____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5D024* method);
- System.Array.InternalEnumerator<KeyValuePair<object, ResourceLocator>>$$MoveNext | Address=12964476 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__ResourceLocator____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5D27C* method);
- System.Array.InternalEnumerator<KeyValuePair<object, float>>$$MoveNext | Address=12965088 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__float____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5D4E0* method);
- System.Array.InternalEnumerator<KeyValuePair<object, uint>>$$MoveNext | Address=12965660 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__uint____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5D71C* method);
- System.Array.InternalEnumerator<KeyValuePair<object, Vector3>>$$MoveNext | Address=12966232 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__Vector3____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5D958* method);
- System.Array.InternalEnumerator<KeyValuePair<object, XPathNodeRef>>$$MoveNext | Address=12966844 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__XPathNodeRef____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5DBBC* method);
- System.Array.InternalEnumerator<KeyValuePair<object, myPropInfo>>$$MoveNext | Address=12967456 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__myPropInfo____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5DE20* method);
- System.Array.InternalEnumerator<KeyValuePair<object, RuntimeManager.LoadedBank>>$$MoveNext | Address=12968072 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_object__RuntimeManager_LoadedBank____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5E088* method);
- System.Array.InternalEnumerator<KeyValuePair<float, int>>$$MoveNext | Address=12968684 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_float__int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5E2EC* method);
- System.Array.InternalEnumerator<KeyValuePair<float, object>>$$MoveNext | Address=12969248 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_float__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5E520* method);
- System.Array.InternalEnumerator<KeyValuePair<float, float>>$$MoveNext | Address=12969820 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_float__float____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5E75C* method);
- System.Array.InternalEnumerator<KeyValuePair<uint, int>>$$MoveNext | Address=12970384 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_uint__int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5E990* method);
- System.Array.InternalEnumerator<KeyValuePair<uint, object>>$$MoveNext | Address=12970948 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_uint__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5EBC4* method);
- System.Array.InternalEnumerator<KeyValuePair<XPathNodeRef, XPathNodeRef>>$$MoveNext | Address=12971520 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_XPathNodeRef__XPathNodeRef____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_C5EE00* method);
- System.Array.InternalEnumerator<KeyValuePair<ExtensionRegistry.ExtensionIntPair, object>>$$MoveNext | Address=13811812 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_ExtensionRegistry_ExtensionIntPair__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2C064* method);
- System.Array.InternalEnumerator<KeyValuePair<SpriteLibrary.StringAndHash, object>>$$MoveNext | Address=13812424 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_SpriteLibrary_StringAndHash__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2C2C8* method);
- System.Array.InternalEnumerator<KeyValuePair<TerrainUtility.TerrainMap.TileCoord, object>>$$MoveNext | Address=13813036 | Signature=bool System_Array_InternalEnumerator_KeyValuePair_TerrainUtility_TerrainMap_TileCoord__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2C52C* method);
- System.Array.InternalEnumerator<NativeArray<PreTile>>$$MoveNext | Address=13813608 | Signature=bool System_Array_InternalEnumerator_NativeArray_PreTile____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2C768* method);
- System.Array.InternalEnumerator<RBTree.Node<int>>$$MoveNext | Address=13814180 | Signature=bool System_Array_InternalEnumerator_RBTree_Node_int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2C9A4* method);
- System.Array.InternalEnumerator<RBTree.Node<object>>$$MoveNext | Address=13814780 | Signature=bool System_Array_InternalEnumerator_RBTree_Node_object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2CBFC* method);
- System.Array.InternalEnumerator<Nullable<ByteEnum>>$$MoveNext | Address=13815400 | Signature=bool System_Array_InternalEnumerator_Nullable_ByteEnum____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2CE68* method);
- System.Array.InternalEnumerator<Nullable<Decimal>>$$MoveNext | Address=13815956 | Signature=bool System_Array_InternalEnumerator_Nullable_Decimal____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2D094* method);
- System.Array.InternalEnumerator<Nullable<double>>$$MoveNext | Address=13816572 | Signature=bool System_Array_InternalEnumerator_Nullable_double____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2D2FC* method);
- System.Array.InternalEnumerator<Nullable<int>>$$MoveNext | Address=13817144 | Signature=bool System_Array_InternalEnumerator_Nullable_int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2D538* method);
- System.Array.InternalEnumerator<Nullable<long>>$$MoveNext | Address=13817708 | Signature=bool System_Array_InternalEnumerator_Nullable_long____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2D76C* method);
- System.Array.InternalEnumerator<Nullable<float>>$$MoveNext | Address=13818280 | Signature=bool System_Array_InternalEnumerator_Nullable_float____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2D9A8* method);
- System.Array.InternalEnumerator<Offset<FlatOctNode>>$$MoveNext | Address=13818844 | Signature=bool System_Array_InternalEnumerator_Offset_FlatOctNode____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2DBDC* method);
- System.Array.InternalEnumerator<RenderGraphResourcePool.ResourceLogInfo<object>>$$MoveNext | Address=13819400 | Signature=bool System_Array_InternalEnumerator_RenderGraphResourcePool_ResourceLogInfo_object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2DE08* method);
- System.Array.InternalEnumerator<HashSet.Slot<char>>$$MoveNext | Address=13819972 | Signature=bool System_Array_InternalEnumerator_HashSet_Slot_char____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2E044* method);
- System.Array.InternalEnumerator<Set.Slot<char>>$$MoveNext | Address=13820540 | Signature=bool System_Array_InternalEnumerator_Set_Slot_char____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2E27C* method);
- System.Array.InternalEnumerator<HashSet.Slot<int>>$$MoveNext | Address=13821108 | Signature=bool System_Array_InternalEnumerator_HashSet_Slot_int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2E4B4* method);
- System.Array.InternalEnumerator<HashSet.Slot<long>>$$MoveNext | Address=13821676 | Signature=bool System_Array_InternalEnumerator_HashSet_Slot_long____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2E6EC* method);
- System.Array.InternalEnumerator<HashSet.Slot<object>>$$MoveNext | Address=13822248 | Signature=bool System_Array_InternalEnumerator_HashSet_Slot_object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2E928* method);
- System.Array.InternalEnumerator<Set.Slot<object>>$$MoveNext | Address=13822820 | Signature=bool System_Array_InternalEnumerator_Set_Slot_object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2EB64* method);
- System.Array.InternalEnumerator<ConcurrentQueue.Segment.Slot<object>>$$MoveNext | Address=13823432 | Signature=bool System_Array_InternalEnumerator_ConcurrentQueue_Segment_Slot_object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2EDC8* method);
- System.Array.InternalEnumerator<HashSet.Slot<uint>>$$MoveNext | Address=13824004 | Signature=bool System_Array_InternalEnumerator_HashSet_Slot_uint____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2F004* method);
- System.Array.InternalEnumerator<ConcurrentQueue.Segment.Slot<D.LogInfo>>$$MoveNext | Address=13824572 | Signature=bool System_Array_InternalEnumerator_ConcurrentQueue_Segment_Slot_D_LogInfo____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2F23C* method);
- System.Array.InternalEnumerator<HashSet.Slot<TimelineHelper.EffectData>>$$MoveNext | Address=13825184 | Signature=bool System_Array_InternalEnumerator_HashSet_Slot_TimelineHelper_EffectData____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2F4A0* method);
- System.Array.InternalEnumerator<StructMultiKey<object, object>>$$MoveNext | Address=13825796 | Signature=bool System_Array_InternalEnumerator_StructMultiKey_object__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2F704* method);
- System.Array.InternalEnumerator<TMP_TextProcessingStack<Color32>>$$MoveNext | Address=13826368 | Signature=bool System_Array_InternalEnumerator_TMP_TextProcessingStack_Color32____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2F940* method);
- System.Array.InternalEnumerator<TMP_TextProcessingStack<HighlightState>>$$MoveNext | Address=13826968 | Signature=bool System_Array_InternalEnumerator_TMP_TextProcessingStack_HighlightState____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2FB98* method);
- System.Array.InternalEnumerator<TMP_TextProcessingStack<int>>$$MoveNext | Address=13827584 | Signature=bool System_Array_InternalEnumerator_TMP_TextProcessingStack_int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D2FE00* method);
- System.Array.InternalEnumerator<TMP_TextProcessingStack<Int32Enum>>$$MoveNext | Address=13828184 | Signature=bool System_Array_InternalEnumerator_TMP_TextProcessingStack_Int32Enum____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D30058* method);
- System.Array.InternalEnumerator<TMP_TextProcessingStack<MaterialReference>>$$MoveNext | Address=13828784 | Signature=bool System_Array_InternalEnumerator_TMP_TextProcessingStack_MaterialReference____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D302B0* method);
- System.Array.InternalEnumerator<TMP_TextProcessingStack<object>>$$MoveNext | Address=13829400 | Signature=bool System_Array_InternalEnumerator_TMP_TextProcessingStack_object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D30518* method);
- System.Array.InternalEnumerator<TMP_TextProcessingStack<float>>$$MoveNext | Address=13830020 | Signature=bool System_Array_InternalEnumerator_TMP_TextProcessingStack_float____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D30784* method);
- System.Array.InternalEnumerator<TMP_TextProcessingStack<WordWrapState>>$$MoveNext | Address=13830620 | Signature=bool System_Array_InternalEnumerator_TMP_TextProcessingStack_WordWrapState____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D309DC* method);
- System.Array.InternalEnumerator<ValueDropdownItem<object>>$$MoveNext | Address=13831236 | Signature=bool System_Array_InternalEnumerator_ValueDropdownItem_object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D30C44* method);
- System.Array.InternalEnumerator<ValueTuple<int, object>>$$MoveNext | Address=13831808 | Signature=bool System_Array_InternalEnumerator_ValueTuple_int__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D30E80* method);
- System.Array.InternalEnumerator<ValueTuple<object, ValueTuple<object, int>>>$$MoveNext | Address=13832380 | Signature=bool System_Array_InternalEnumerator_ValueTuple_object__ValueTuple_object__int_____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D310BC* method);
- System.Array.InternalEnumerator<ValueTuple<object, int>>$$MoveNext | Address=13832992 | Signature=bool System_Array_InternalEnumerator_ValueTuple_object__int____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D31320* method);
- System.Array.InternalEnumerator<ValueTuple<object, object>>$$MoveNext | Address=13833564 | Signature=bool System_Array_InternalEnumerator_ValueTuple_object__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3155C* method);
- System.Array.InternalEnumerator<ValueTuple<object, object, object>>$$MoveNext | Address=13834136 | Signature=bool System_Array_InternalEnumerator_ValueTuple_object__object__object____MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D31798* method);
- System.Array.InternalEnumerator<ATTRIBUTES_3D>$$MoveNext | Address=13834748 | Signature=bool System_Array_InternalEnumerator_ATTRIBUTES_3D___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D319FC* method);
- System.Array.InternalEnumerator<AccelerationEvent>$$MoveNext | Address=13835364 | Signature=bool System_Array_InternalEnumerator_AccelerationEvent___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D31C64* method);
- System.Array.InternalEnumerator<AnimatorClipInfo>$$MoveNext | Address=13835940 | Signature=bool System_Array_InternalEnumerator_AnimatorClipInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D31EA4* method);
- System.Array.InternalEnumerator<ArrayMetadata>$$MoveNext | Address=13836504 | Signature=bool System_Array_InternalEnumerator_ArrayMetadata___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D320D8* method);
- System.Array.InternalEnumerator<Bank>$$MoveNext | Address=13837076 | Signature=bool System_Array_InternalEnumerator_Bank___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D32314* method);
- System.Array.InternalEnumerator<BatchVisibility>$$MoveNext | Address=13837640 | Signature=bool System_Array_InternalEnumerator_BatchVisibility___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D32548* method);
- System.Array.InternalEnumerator<BigInteger>$$MoveNext | Address=13838208 | Signature=bool System_Array_InternalEnumerator_BigInteger___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D32780* method);
- System.Array.InternalEnumerator<BindBoneData>$$MoveNext | Address=13838780 | Signature=bool System_Array_InternalEnumerator_BindBoneData___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D329BC* method);
- System.Array.InternalEnumerator<BoneWeight>$$MoveNext | Address=13839396 | Signature=bool System_Array_InternalEnumerator_BoneWeight___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D32C24* method);
- System.Array.InternalEnumerator<BoneWeight1>$$MoveNext | Address=13839996 | Signature=bool System_Array_InternalEnumerator_BoneWeight1___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D32E7C* method);
- System.Array.InternalEnumerator<bool>$$MoveNext | Address=13840560 | Signature=bool System_Array_InternalEnumerator_bool___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D330B0* method);
- System.Array.InternalEnumerator<Bus>$$MoveNext | Address=13841128 | Signature=bool System_Array_InternalEnumerator_Bus___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D332E8* method);
- System.Array.InternalEnumerator<byte>$$MoveNext | Address=13841692 | Signature=bool System_Array_InternalEnumerator_byte___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3351C* method);
- System.Array.InternalEnumerator<ByteEnum>$$MoveNext | Address=13842256 | Signature=bool System_Array_InternalEnumerator_ByteEnum___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D33750* method);
- System.Array.InternalEnumerator<CancellationToken>$$MoveNext | Address=13842820 | Signature=bool System_Array_InternalEnumerator_CancellationToken___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D33984* method);
- System.Array.InternalEnumerator<CancellationTokenRegistration>$$MoveNext | Address=13843384 | Signature=bool System_Array_InternalEnumerator_CancellationTokenRegistration___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D33BB8* method);
- System.Array.InternalEnumerator<char>$$MoveNext | Address=13843996 | Signature=bool System_Array_InternalEnumerator_char___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D33E1C* method);
- System.Array.InternalEnumerator<CharInfo>$$MoveNext | Address=13844560 | Signature=bool System_Array_InternalEnumerator_CharInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D34050* method);
- System.Array.InternalEnumerator<CharacterInfo>$$MoveNext | Address=13845116 | Signature=bool System_Array_InternalEnumerator_CharacterInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3427C* method);
- System.Array.InternalEnumerator<Color>$$MoveNext | Address=13845756 | Signature=bool System_Array_InternalEnumerator_Color___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D344FC* method);
- System.Array.InternalEnumerator<Color32>$$MoveNext | Address=13846332 | Signature=bool System_Array_InternalEnumerator_Color32___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3473C* method);
- System.Array.InternalEnumerator<ColorBlock>$$MoveNext | Address=13846888 | Signature=bool System_Array_InternalEnumerator_ColorBlock___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D34968* method);
- System.Array.InternalEnumerator<CombineInstance>$$MoveNext | Address=13847504 | Signature=bool System_Array_InternalEnumerator_CombineInstance___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D34BD0* method);
- System.Array.InternalEnumerator<ContactPoint>$$MoveNext | Address=13848120 | Signature=bool System_Array_InternalEnumerator_ContactPoint___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D34E38* method);
- System.Array.InternalEnumerator<ContactPoint2D>$$MoveNext | Address=13848744 | Signature=bool System_Array_InternalEnumerator_ContactPoint2D___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D350A8* method);
- System.Array.InternalEnumerator<ContourVertex>$$MoveNext | Address=13849380 | Signature=bool System_Array_InternalEnumerator_ContourVertex___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D35324* method);
- System.Array.InternalEnumerator<ControlPoint>$$MoveNext | Address=13849992 | Signature=bool System_Array_InternalEnumerator_ControlPoint___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D35588* method);
- System.Array.InternalEnumerator<ControlTexBlockInfo>$$MoveNext | Address=13850604 | Signature=bool System_Array_InternalEnumerator_ControlTexBlockInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D357EC* method);
- System.Array.InternalEnumerator<ControlTexPixelInfo>$$MoveNext | Address=13851168 | Signature=bool System_Array_InternalEnumerator_ControlTexPixelInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D35A20* method);
- System.Array.InternalEnumerator<CustomAttributeNamedArgument>$$MoveNext | Address=13851736 | Signature=bool System_Array_InternalEnumerator_CustomAttributeNamedArgument___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D35C58* method);
- System.Array.InternalEnumerator<CustomAttributeTypedArgument>$$MoveNext | Address=13852348 | Signature=bool System_Array_InternalEnumerator_CustomAttributeTypedArgument___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D35EBC* method);
- System.Array.InternalEnumerator<CustomLightmapInfo>$$MoveNext | Address=13852920 | Signature=bool System_Array_InternalEnumerator_CustomLightmapInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D360F8* method);
- System.Array.InternalEnumerator<CustomTerrainBlockData>$$MoveNext | Address=13853520 | Signature=bool System_Array_InternalEnumerator_CustomTerrainBlockData___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D36350* method);
- System.Array.InternalEnumerator<CustomTerrainGrassAreasData>$$MoveNext | Address=13854136 | Signature=bool System_Array_InternalEnumerator_CustomTerrainGrassAreasData___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D365B8* method);
- System.Array.InternalEnumerator<CustomTerrainGrassTypes>$$MoveNext | Address=13854752 | Signature=bool System_Array_InternalEnumerator_CustomTerrainGrassTypes___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D36820* method);
- System.Array.InternalEnumerator<CustomTerrainMaskAreasInfoData>$$MoveNext | Address=13855372 | Signature=bool System_Array_InternalEnumerator_CustomTerrainMaskAreasInfoData___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D36A8C* method);
- System.Array.InternalEnumerator<CustomTerrainMaskAreasLayersData>$$MoveNext | Address=13855988 | Signature=bool System_Array_InternalEnumerator_CustomTerrainMaskAreasLayersData___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D36CF4* method);
- System.Array.InternalEnumerator<DVector3>$$MoveNext | Address=13856604 | Signature=bool System_Array_InternalEnumerator_DVector3___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D36F5C* method);
- System.Array.InternalEnumerator<DateTime>$$MoveNext | Address=13857220 | Signature=bool System_Array_InternalEnumerator_DateTime___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D371C4* method);
- System.Array.InternalEnumerator<DateTimeOffset>$$MoveNext | Address=13857784 | Signature=bool System_Array_InternalEnumerator_DateTimeOffset___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D373F8* method);
- System.Array.InternalEnumerator<Decimal>$$MoveNext | Address=13858356 | Signature=bool System_Array_InternalEnumerator_Decimal___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D37634* method);
- System.Array.InternalEnumerator<DeferredTiler>$$MoveNext | Address=13858928 | Signature=bool System_Array_InternalEnumerator_DeferredTiler___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D37870* method);
- System.Array.InternalEnumerator<DiagnosticSwitch>$$MoveNext | Address=13859544 | Signature=bool System_Array_InternalEnumerator_DiagnosticSwitch___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D37AD8* method);
- System.Array.InternalEnumerator<DictionaryEntry>$$MoveNext | Address=13860160 | Signature=bool System_Array_InternalEnumerator_DictionaryEntry___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D37D40* method);
- System.Array.InternalEnumerator<double>$$MoveNext | Address=13860732 | Signature=bool System_Array_InternalEnumerator_double___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D37F7C* method);
- System.Array.InternalEnumerator<EffectHandle>$$MoveNext | Address=13861296 | Signature=bool System_Array_InternalEnumerator_EffectHandle___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D381B0* method);
- System.Array.InternalEnumerator<Ephemeron>$$MoveNext | Address=13861868 | Signature=bool System_Array_InternalEnumerator_Ephemeron___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D383EC* method);
- System.Array.InternalEnumerator<EventDescription>$$MoveNext | Address=13862440 | Signature=bool System_Array_InternalEnumerator_EventDescription___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D38628* method);
- System.Array.InternalEnumerator<EventInstance>$$MoveNext | Address=13863004 | Signature=bool System_Array_InternalEnumerator_EventInstance___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3885C* method);
- System.Array.InternalEnumerator<GCHandle>$$MoveNext | Address=13863568 | Signature=bool System_Array_InternalEnumerator_GCHandle___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D38A90* method);
- System.Array.InternalEnumerator<GOEBundleInfo>$$MoveNext | Address=13864124 | Signature=bool System_Array_InternalEnumerator_GOEBundleInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D38CBC* method);
- System.Array.InternalEnumerator<GlyphMarshallingStruct>$$MoveNext | Address=13864744 | Signature=bool System_Array_InternalEnumerator_GlyphMarshallingStruct___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D38F28* method);
- System.Array.InternalEnumerator<GlyphPairAdjustmentRecord>$$MoveNext | Address=13865360 | Signature=bool System_Array_InternalEnumerator_GlyphPairAdjustmentRecord___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D39190* method);
- System.Array.InternalEnumerator<GlyphRect>$$MoveNext | Address=13865976 | Signature=bool System_Array_InternalEnumerator_GlyphRect___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D393F8* method);
- System.Array.InternalEnumerator<GradientAlphaKey>$$MoveNext | Address=13866548 | Signature=bool System_Array_InternalEnumerator_GradientAlphaKey___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D39634* method);
- System.Array.InternalEnumerator<GradientColorKey>$$MoveNext | Address=13867112 | Signature=bool System_Array_InternalEnumerator_GradientColorKey___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D39868* method);
- System.Array.InternalEnumerator<Guid>$$MoveNext | Address=13867728 | Signature=bool System_Array_InternalEnumerator_Guid___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D39AD0* method);
- System.Array.InternalEnumerator<HeaderVariantInfo>$$MoveNext | Address=13868300 | Signature=bool System_Array_InternalEnumerator_HeaderVariantInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D39D0C* method);
- System.Array.InternalEnumerator<HighlightState>$$MoveNext | Address=13868872 | Signature=bool System_Array_InternalEnumerator_HighlightState___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D39F48* method);
- System.Array.InternalEnumerator<HumanBone>$$MoveNext | Address=13869488 | Signature=bool System_Array_InternalEnumerator_HumanBone___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3A1B0* method);
- System.Array.InternalEnumerator<IndexField>$$MoveNext | Address=13870104 | Signature=bool System_Array_InternalEnumerator_IndexField___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3A418* method);
- System.Array.InternalEnumerator<short>$$MoveNext | Address=13870676 | Signature=bool System_Array_InternalEnumerator_short___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3A654* method);
- System.Array.InternalEnumerator<int>$$MoveNext | Address=13871240 | Signature=bool System_Array_InternalEnumerator_int___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3A888* method);
- System.Array.InternalEnumerator<Int32Enum>$$MoveNext | Address=13871804 | Signature=bool System_Array_InternalEnumerator_Int32Enum___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3AABC* method);
- System.Array.InternalEnumerator<long>$$MoveNext | Address=13872368 | Signature=bool System_Array_InternalEnumerator_long___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3ACF0* method);
- System.Array.InternalEnumerator<Int64Enum>$$MoveNext | Address=13872932 | Signature=bool System_Array_InternalEnumerator_Int64Enum___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3AF24* method);
- System.Array.InternalEnumerator<IntPtr>$$MoveNext | Address=13873496 | Signature=bool System_Array_InternalEnumerator_IntPtr___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3B158* method);
- System.Array.InternalEnumerator<InternalCodePageDataItem>$$MoveNext | Address=13874060 | Signature=bool System_Array_InternalEnumerator_InternalCodePageDataItem___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3B38C* method);
- System.Array.InternalEnumerator<InternalEncodingDataItem>$$MoveNext | Address=13874632 | Signature=bool System_Array_InternalEnumerator_InternalEncodingDataItem___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3B5C8* method);
- System.Array.InternalEnumerator<InterpretedFrameInfo>$$MoveNext | Address=13875204 | Signature=bool System_Array_InternalEnumerator_InterpretedFrameInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3B804* method);
- System.Array.InternalEnumerator<IntervalTreeNode>$$MoveNext | Address=13875776 | Signature=bool System_Array_InternalEnumerator_IntervalTreeNode___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3BA40* method);
- System.Array.InternalEnumerator<ItemDesc>$$MoveNext | Address=13876388 | Signature=bool System_Array_InternalEnumerator_ItemDesc___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3BCA4* method);
- System.Array.InternalEnumerator<ItemTypeDesc>$$MoveNext | Address=13876960 | Signature=bool System_Array_InternalEnumerator_ItemTypeDesc___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3BEE0* method);
- System.Array.InternalEnumerator<JobHandle>$$MoveNext | Address=13877572 | Signature=bool System_Array_InternalEnumerator_JobHandle___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3C144* method);
- System.Array.InternalEnumerator<JsonPosition>$$MoveNext | Address=13878144 | Signature=bool System_Array_InternalEnumerator_JsonPosition___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3C380* method);
- System.Array.InternalEnumerator<Keyframe>$$MoveNext | Address=13878756 | Signature=bool System_Array_InternalEnumerator_Keyframe___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3C5E4* method);
- System.Array.InternalEnumerator<LayerMask>$$MoveNext | Address=13879372 | Signature=bool System_Array_InternalEnumerator_LayerMask___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3C84C* method);
- System.Array.InternalEnumerator<Light2DBlendStyle>$$MoveNext | Address=13879928 | Signature=bool System_Array_InternalEnumerator_Light2DBlendStyle___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3CA78* method);
- System.Array.InternalEnumerator<LightDataGI>$$MoveNext | Address=13880544 | Signature=bool System_Array_InternalEnumerator_LightDataGI___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3CCE0* method);
- System.Array.InternalEnumerator<LocalDefinition>$$MoveNext | Address=13881160 | Signature=bool System_Array_InternalEnumerator_LocalDefinition___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3CF48* method);
- System.Array.InternalEnumerator<MaterialReference>$$MoveNext | Address=13881732 | Signature=bool System_Array_InternalEnumerator_MaterialReference___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3D184* method);
- System.Array.InternalEnumerator<Matrix4x4>$$MoveNext | Address=13882368 | Signature=bool System_Array_InternalEnumerator_Matrix4x4___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3D400* method);
- System.Array.InternalEnumerator<Navigation>$$MoveNext | Address=13882984 | Signature=bool System_Array_InternalEnumerator_Navigation___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3D668* method);
- System.Array.InternalEnumerator<NodeInfo>$$MoveNext | Address=13883604 | Signature=bool System_Array_InternalEnumerator_NodeInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3D8D4* method);
- System.Array.InternalEnumerator<object>$$MoveNext | Address=13884204 | Signature=bool System_Array_InternalEnumerator_object___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3DB2C* method);
- System.Array.InternalEnumerator<ObjectMetadata>$$MoveNext | Address=13884692 | Signature=bool System_Array_InternalEnumerator_ObjectMetadata___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3DD14* method);
- System.Array.InternalEnumerator<PARAMETER_DESCRIPTION>$$MoveNext | Address=13885304 | Signature=bool System_Array_InternalEnumerator_PARAMETER_DESCRIPTION___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3DF78* method);
- System.Array.InternalEnumerator<PARAMETER_ID>$$MoveNext | Address=13885924 | Signature=bool System_Array_InternalEnumerator_PARAMETER_ID___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3E1E4* method);
- System.Array.InternalEnumerator<PSStartSize>$$MoveNext | Address=13886488 | Signature=bool System_Array_InternalEnumerator_PSStartSize___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3E418* method);
- System.Array.InternalEnumerator<ParameterModifier>$$MoveNext | Address=13887060 | Signature=bool System_Array_InternalEnumerator_ParameterModifier___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3E654* method);
- System.Array.InternalEnumerator<Plane>$$MoveNext | Address=13887624 | Signature=bool System_Array_InternalEnumerator_Plane___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3E888* method);
- System.Array.InternalEnumerator<Playable>$$MoveNext | Address=13888200 | Signature=bool System_Array_InternalEnumerator_Playable___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3EAC8* method);
- System.Array.InternalEnumerator<PlayableBinding>$$MoveNext | Address=13888772 | Signature=bool System_Array_InternalEnumerator_PlayableBinding___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3ED04* method);
- System.Array.InternalEnumerator<PlayerLoopSystem>$$MoveNext | Address=13889372 | Signature=bool System_Array_InternalEnumerator_PlayerLoopSystem___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3EF5C* method);
- System.Array.InternalEnumerator<PositionTangentVertex>$$MoveNext | Address=13889992 | Signature=bool System_Array_InternalEnumerator_PositionTangentVertex___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3F1C8* method);
- System.Array.InternalEnumerator<PositionVertex>$$MoveNext | Address=13890608 | Signature=bool System_Array_InternalEnumerator_PositionVertex___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3F430* method);
- System.Array.InternalEnumerator<PreTile>$$MoveNext | Address=13891184 | Signature=bool System_Array_InternalEnumerator_PreTile___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3F670* method);
- System.Array.InternalEnumerator<PropertyMetadata>$$MoveNext | Address=13891800 | Signature=bool System_Array_InternalEnumerator_PropertyMetadata___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3F8D8* method);
- System.Array.InternalEnumerator<QDataEffect>$$MoveNext | Address=13892412 | Signature=bool System_Array_InternalEnumerator_QDataEffect___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3FB3C* method);
- System.Array.InternalEnumerator<QDataGrass>$$MoveNext | Address=13892980 | Signature=bool System_Array_InternalEnumerator_QDataGrass___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3FD74* method);
- System.Array.InternalEnumerator<QDataPostEffect>$$MoveNext | Address=13893544 | Signature=bool System_Array_InternalEnumerator_QDataPostEffect___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D3FFA8* method);
- System.Array.InternalEnumerator<QDataRenderQuality>$$MoveNext | Address=13894108 | Signature=bool System_Array_InternalEnumerator_QDataRenderQuality___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D401DC* method);
- System.Array.InternalEnumerator<QDataResolution>$$MoveNext | Address=13894664 | Signature=bool System_Array_InternalEnumerator_QDataResolution___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D40408* method);
- System.Array.InternalEnumerator<QDataScene>$$MoveNext | Address=13895236 | Signature=bool System_Array_InternalEnumerator_QDataScene___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D40644* method);
- System.Array.InternalEnumerator<QDataShadow>$$MoveNext | Address=13895808 | Signature=bool System_Array_InternalEnumerator_QDataShadow___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D40880* method);
- System.Array.InternalEnumerator<QDataTexture>$$MoveNext | Address=13896420 | Signature=bool System_Array_InternalEnumerator_QDataTexture___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D40AE4* method);
- System.Array.InternalEnumerator<Quaternion>$$MoveNext | Address=13896992 | Signature=bool System_Array_InternalEnumerator_Quaternion___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D40D20* method);
- System.Array.InternalEnumerator<QueuedDebugLogEntry>$$MoveNext | Address=13897568 | Signature=bool System_Array_InternalEnumerator_QueuedDebugLogEntry___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D40F60* method);
- System.Array.InternalEnumerator<RangePositionInfo>$$MoveNext | Address=13898180 | Signature=bool System_Array_InternalEnumerator_RangePositionInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D411C4* method);
- System.Array.InternalEnumerator<RaycastHit>$$MoveNext | Address=13898752 | Signature=bool System_Array_InternalEnumerator_RaycastHit___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D41400* method);
- System.Array.InternalEnumerator<RaycastHit2D>$$MoveNext | Address=13899368 | Signature=bool System_Array_InternalEnumerator_RaycastHit2D___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D41668* method);
- System.Array.InternalEnumerator<RaycastResult>$$MoveNext | Address=13899992 | Signature=bool System_Array_InternalEnumerator_RaycastResult___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_D418D8* method);
- System.Array.InternalEnumerator<Rect>$$MoveNext | Address=13406408 | Signature=bool System_Array_InternalEnumerator_Rect___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CC90C8* method);
- System.Array.InternalEnumerator<ReferencePoolInfo>$$MoveNext | Address=13406984 | Signature=bool System_Array_InternalEnumerator_ReferencePoolInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CC9308* method);
- System.Array.InternalEnumerator<ReflectionProbeBlendInfo>$$MoveNext | Address=13407584 | Signature=bool System_Array_InternalEnumerator_ReflectionProbeBlendInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CC9560* method);
- System.Array.InternalEnumerator<RenderBuffer>$$MoveNext | Address=13408156 | Signature=bool System_Array_InternalEnumerator_RenderBuffer___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CC979C* method);
- System.Array.InternalEnumerator<RenderStateBlock>$$MoveNext | Address=13408728 | Signature=bool System_Array_InternalEnumerator_RenderStateBlock___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CC99D8* method);
- System.Array.InternalEnumerator<RenderTargetHandle>$$MoveNext | Address=13409344 | Signature=bool System_Array_InternalEnumerator_RenderTargetHandle___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CC9C40* method);
- System.Array.InternalEnumerator<RenderTargetIdentifier>$$MoveNext | Address=13409960 | Signature=bool System_Array_InternalEnumerator_RenderTargetIdentifier___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CC9EA8* method);
- System.Array.InternalEnumerator<RendererListHandle>$$MoveNext | Address=13410580 | Signature=bool System_Array_InternalEnumerator_RendererListHandle___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCA114* method);
- System.Array.InternalEnumerator<Resolution>$$MoveNext | Address=13411144 | Signature=bool System_Array_InternalEnumerator_Resolution___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCA348* method);
- System.Array.InternalEnumerator<ResourceHandle>$$MoveNext | Address=13411712 | Signature=bool System_Array_InternalEnumerator_ResourceHandle___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCA580* method);
- System.Array.InternalEnumerator<ResourceLocator>$$MoveNext | Address=13412276 | Signature=bool System_Array_InternalEnumerator_ResourceLocator___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCA7B4* method);
- System.Array.InternalEnumerator<RichTextTagAttribute>$$MoveNext | Address=13412848 | Signature=bool System_Array_InternalEnumerator_RichTextTagAttribute___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCA9F0* method);
- System.Array.InternalEnumerator<RuntimeLabel>$$MoveNext | Address=13413460 | Signature=bool System_Array_InternalEnumerator_RuntimeLabel___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCAC54* method);
- System.Array.InternalEnumerator<RuntimeTypeHandle>$$MoveNext | Address=13414028 | Signature=bool System_Array_InternalEnumerator_RuntimeTypeHandle___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCAE8C* method);
- System.Array.InternalEnumerator<sbyte>$$MoveNext | Address=13414592 | Signature=bool System_Array_InternalEnumerator_sbyte___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCB0C0* method);
- System.Array.InternalEnumerator<SQLiteTypeNames>$$MoveNext | Address=13415156 | Signature=bool System_Array_InternalEnumerator_SQLiteTypeNames___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCB2F4* method);
- System.Array.InternalEnumerator<Scene>$$MoveNext | Address=13415728 | Signature=bool System_Array_InternalEnumerator_Scene___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCB530* method);
- System.Array.InternalEnumerator<SerializationNode>$$MoveNext | Address=13416284 | Signature=bool System_Array_InternalEnumerator_SerializationNode___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCB75C* method);
- System.Array.InternalEnumerator<ShaderKeyword>$$MoveNext | Address=13416896 | Signature=bool System_Array_InternalEnumerator_ShaderKeyword___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCB9C0* method);
- System.Array.InternalEnumerator<ShaderTagId>$$MoveNext | Address=13417452 | Signature=bool System_Array_InternalEnumerator_ShaderTagId___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCBBEC* method);
- System.Array.InternalEnumerator<ShadowSliceData>$$MoveNext | Address=13418008 | Signature=bool System_Array_InternalEnumerator_ShadowSliceData___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCBE18* method);
- System.Array.InternalEnumerator<float>$$MoveNext | Address=13418624 | Signature=bool System_Array_InternalEnumerator_float___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCC080* method);
- System.Array.InternalEnumerator<SkeletonBone>$$MoveNext | Address=13419188 | Signature=bool System_Array_InternalEnumerator_SkeletonBone___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCC2B4* method);
- System.Array.InternalEnumerator<SortingLayer>$$MoveNext | Address=13419824 | Signature=bool System_Array_InternalEnumerator_SortingLayer___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCC530* method);
- System.Array.InternalEnumerator<SphericalHarmonicsL2>$$MoveNext | Address=13420380 | Signature=bool System_Array_InternalEnumerator_SphericalHarmonicsL2___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCC75C* method);
- System.Array.InternalEnumerator<SpriteBone>$$MoveNext | Address=13420996 | Signature=bool System_Array_InternalEnumerator_SpriteBone___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCC9C4* method);
- System.Array.InternalEnumerator<SpriteState>$$MoveNext | Address=13421612 | Signature=bool System_Array_InternalEnumerator_SpriteState___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCCC2C* method);
- System.Array.InternalEnumerator<SqlBinary>$$MoveNext | Address=13422212 | Signature=bool System_Array_InternalEnumerator_SqlBinary___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCCE84* method);
- System.Array.InternalEnumerator<SqlBoolean>$$MoveNext | Address=13422776 | Signature=bool System_Array_InternalEnumerator_SqlBoolean___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCD0B8* method);
- System.Array.InternalEnumerator<SqlByte>$$MoveNext | Address=13423332 | Signature=bool System_Array_InternalEnumerator_SqlByte___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCD2E4* method);
- System.Array.InternalEnumerator<SqlDateTime>$$MoveNext | Address=13423888 | Signature=bool System_Array_InternalEnumerator_SqlDateTime___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCD510* method);
- System.Array.InternalEnumerator<SqlDecimal>$$MoveNext | Address=13424456 | Signature=bool System_Array_InternalEnumerator_SqlDecimal___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCD748* method);
- System.Array.InternalEnumerator<SqlDouble>$$MoveNext | Address=13425072 | Signature=bool System_Array_InternalEnumerator_SqlDouble___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCD9B0* method);
- System.Array.InternalEnumerator<SqlGuid>$$MoveNext | Address=13425644 | Signature=bool System_Array_InternalEnumerator_SqlGuid___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCDBEC* method);
- System.Array.InternalEnumerator<SqlInt16>$$MoveNext | Address=13426208 | Signature=bool System_Array_InternalEnumerator_SqlInt16___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCDE20* method);
- System.Array.InternalEnumerator<SqlInt32>$$MoveNext | Address=13426764 | Signature=bool System_Array_InternalEnumerator_SqlInt32___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCE04C* method);
- System.Array.InternalEnumerator<SqlInt64>$$MoveNext | Address=13427328 | Signature=bool System_Array_InternalEnumerator_SqlInt64___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCE280* method);
- System.Array.InternalEnumerator<SqlMoney>$$MoveNext | Address=13427900 | Signature=bool System_Array_InternalEnumerator_SqlMoney___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCE4BC* method);
- System.Array.InternalEnumerator<SqlSingle>$$MoveNext | Address=13428472 | Signature=bool System_Array_InternalEnumerator_SqlSingle___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCE6F8* method);
- System.Array.InternalEnumerator<SqlString>$$MoveNext | Address=13429036 | Signature=bool System_Array_InternalEnumerator_SqlString___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCE92C* method);
- System.Array.InternalEnumerator<SubMeshDescriptor>$$MoveNext | Address=13429636 | Signature=bool System_Array_InternalEnumerator_SubMeshDescriptor___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCEB84* method);
- System.Array.InternalEnumerator<TMP_CharacterInfo>$$MoveNext | Address=13430252 | Signature=bool System_Array_InternalEnumerator_TMP_CharacterInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCEDEC* method);
- System.Array.InternalEnumerator<TMP_FontWeightPair>$$MoveNext | Address=13430868 | Signature=bool System_Array_InternalEnumerator_TMP_FontWeightPair___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCF054* method);
- System.Array.InternalEnumerator<TMP_LineInfo>$$MoveNext | Address=13431440 | Signature=bool System_Array_InternalEnumerator_TMP_LineInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCF290* method);
- System.Array.InternalEnumerator<TMP_LinkInfo>$$MoveNext | Address=13432056 | Signature=bool System_Array_InternalEnumerator_TMP_LinkInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCF4F8* method);
- System.Array.InternalEnumerator<TMP_MeshInfo>$$MoveNext | Address=13432676 | Signature=bool System_Array_InternalEnumerator_TMP_MeshInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCF764* method);
- System.Array.InternalEnumerator<TMP_PageInfo>$$MoveNext | Address=13433292 | Signature=bool System_Array_InternalEnumerator_TMP_PageInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCF9CC* method);
- System.Array.InternalEnumerator<TMP_WordInfo>$$MoveNext | Address=13433908 | Signature=bool System_Array_InternalEnumerator_TMP_WordInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCFC34* method);
- System.Array.InternalEnumerator<TextureHandle>$$MoveNext | Address=13434520 | Signature=bool System_Array_InternalEnumerator_TextureHandle___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CCFE98* method);
- System.Array.InternalEnumerator<TimeSpan>$$MoveNext | Address=13435084 | Signature=bool System_Array_InternalEnumerator_TimeSpan___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD00CC* method);
- System.Array.InternalEnumerator<Touch>$$MoveNext | Address=13435648 | Signature=bool System_Array_InternalEnumerator_Touch___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD0300* method);
- System.Array.InternalEnumerator<UICharInfo>$$MoveNext | Address=13436264 | Signature=bool System_Array_InternalEnumerator_UICharInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD0568* method);
- System.Array.InternalEnumerator<UILineInfo>$$MoveNext | Address=13436840 | Signature=bool System_Array_InternalEnumerator_UILineInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD07A8* method);
- System.Array.InternalEnumerator<UIVertex>$$MoveNext | Address=13437412 | Signature=bool System_Array_InternalEnumerator_UIVertex___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD09E4* method);
- System.Array.InternalEnumerator<ushort>$$MoveNext | Address=13438028 | Signature=bool System_Array_InternalEnumerator_ushort___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD0C4C* method);
- System.Array.InternalEnumerator<UInt16Enum>$$MoveNext | Address=13438592 | Signature=bool System_Array_InternalEnumerator_UInt16Enum___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD0E80* method);
- System.Array.InternalEnumerator<uint>$$MoveNext | Address=13439156 | Signature=bool System_Array_InternalEnumerator_uint___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD10B4* method);
- System.Array.InternalEnumerator<UInt32Enum>$$MoveNext | Address=13439720 | Signature=bool System_Array_InternalEnumerator_UInt32Enum___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD12E8* method);
- System.Array.InternalEnumerator<ulong>$$MoveNext | Address=13440284 | Signature=bool System_Array_InternalEnumerator_ulong___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD151C* method);
- System.Array.InternalEnumerator<VCA>$$MoveNext | Address=13440848 | Signature=bool System_Array_InternalEnumerator_VCA___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD1750* method);
- System.Array.InternalEnumerator<VECTOR>$$MoveNext | Address=13441412 | Signature=bool System_Array_InternalEnumerator_VECTOR___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD1984* method);
- System.Array.InternalEnumerator<Vector2>$$MoveNext | Address=13441988 | Signature=bool System_Array_InternalEnumerator_Vector2___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD1BC4* method);
- System.Array.InternalEnumerator<Vector2Int>$$MoveNext | Address=13442552 | Signature=bool System_Array_InternalEnumerator_Vector2Int___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD1DF8* method);
- System.Array.InternalEnumerator<Vector3>$$MoveNext | Address=13443116 | Signature=bool System_Array_InternalEnumerator_Vector3___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD202C* method);
- System.Array.InternalEnumerator<Vector3D>$$MoveNext | Address=13443692 | Signature=bool System_Array_InternalEnumerator_Vector3D___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD226C* method);
- System.Array.InternalEnumerator<Vector4>$$MoveNext | Address=13444292 | Signature=bool System_Array_InternalEnumerator_Vector4___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD24C4* method);
- System.Array.InternalEnumerator<VertexAttributeDescriptor>$$MoveNext | Address=13444868 | Signature=bool System_Array_InternalEnumerator_VertexAttributeDescriptor___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD2704* method);
- System.Array.InternalEnumerator<VisibleLight>$$MoveNext | Address=13445440 | Signature=bool System_Array_InternalEnumerator_VisibleLight___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD2940* method);
- System.Array.InternalEnumerator<Win32_IP_ADAPTER_ADDRESSES>$$MoveNext | Address=13446056 | Signature=bool System_Array_InternalEnumerator_Win32_IP_ADAPTER_ADDRESSES___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD2BA8* method);
- System.Array.InternalEnumerator<WordWrapState>$$MoveNext | Address=13446672 | Signature=bool System_Array_InternalEnumerator_WordWrapState___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD2E10* method);
- System.Array.InternalEnumerator<X509ChainStatus>$$MoveNext | Address=13447288 | Signature=bool System_Array_InternalEnumerator_X509ChainStatus___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD3078* method);
- System.Array.InternalEnumerator<XPathNode>$$MoveNext | Address=13447860 | Signature=bool System_Array_InternalEnumerator_XPathNode___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD32B4* method);
- System.Array.InternalEnumerator<XPathNodeRef>$$MoveNext | Address=13448460 | Signature=bool System_Array_InternalEnumerator_XPathNodeRef___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD350C* method);
- System.Array.InternalEnumerator<XRView>$$MoveNext | Address=13449032 | Signature=bool System_Array_InternalEnumerator_XRView___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD3748* method);
- System.Array.InternalEnumerator<float3>$$MoveNext | Address=13449648 | Signature=bool System_Array_InternalEnumerator_float3___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD39B0* method);
- System.Array.InternalEnumerator<float4>$$MoveNext | Address=13450224 | Signature=bool System_Array_InternalEnumerator_float4___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD3BF0* method);
- System.Array.InternalEnumerator<float4x4>$$MoveNext | Address=13450800 | Signature=bool System_Array_InternalEnumerator_float4x4___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD3E30* method);
- System.Array.InternalEnumerator<jvalue>$$MoveNext | Address=13451416 | Signature=bool System_Array_InternalEnumerator_jvalue___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD4098* method);
- System.Array.InternalEnumerator<myPropInfo>$$MoveNext | Address=13451980 | Signature=bool System_Array_InternalEnumerator_myPropInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD42CC* method);
- System.Array.InternalEnumerator<uint4>$$MoveNext | Address=13452596 | Signature=bool System_Array_InternalEnumerator_uint4___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD4534* method);
- System.Array.InternalEnumerator<AnimationOutputWeightProcessor.WeightInfo>$$MoveNext | Address=13453168 | Signature=bool System_Array_InternalEnumerator_AnimationOutputWeightProcessor_WeightInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD4770* method);
- System.Array.InternalEnumerator<AssetRecordManager.RecordData>$$MoveNext | Address=13453788 | Signature=bool System_Array_InternalEnumerator_AssetRecordManager_RecordData___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD49DC* method);
- System.Array.InternalEnumerator<AttributeCollection.AttributeEntry>$$MoveNext | Address=13454360 | Signature=bool System_Array_InternalEnumerator_AttributeCollection_AttributeEntry___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD4C18* method);
- System.Array.InternalEnumerator<AutoExposureRenderer.RendererData>$$MoveNext | Address=13454932 | Signature=bool System_Array_InternalEnumerator_AutoExposureRenderer_RendererData___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD4E54* method);
- System.Array.InternalEnumerator<BeforeRenderHelper.OrderBlock>$$MoveNext | Address=13455504 | Signature=bool System_Array_InternalEnumerator_BeforeRenderHelper_OrderBlock___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD5090* method);
- System.Array.InternalEnumerator<Camera.RenderRequest>$$MoveNext | Address=13456076 | Signature=bool System_Array_InternalEnumerator_Camera_RenderRequest___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD52CC* method);
- System.Array.InternalEnumerator<CameraState.CustomBlendable>$$MoveNext | Address=13456688 | Signature=bool System_Array_InternalEnumerator_CameraState_CustomBlendable___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD5530* method);
- System.Array.InternalEnumerator<CharMakeUpCtrl.MakeUpData>$$MoveNext | Address=13457260 | Signature=bool System_Array_InternalEnumerator_CharMakeUpCtrl_MakeUpData___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD576C* method);
- System.Array.InternalEnumerator<CharMakeUpCtrl.MakeUpTypePropIDs>$$MoveNext | Address=13457876 | Signature=bool System_Array_InternalEnumerator_CharMakeUpCtrl_MakeUpTypePropIDs___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD59D4* method);
- System.Array.InternalEnumerator<CinemachineBlendListCamera.Instruction>$$MoveNext | Address=13458488 | Signature=bool System_Array_InternalEnumerator_CinemachineBlendListCamera_Instruction___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD5C38* method);
- System.Array.InternalEnumerator<CinemachineBlenderSettings.CustomBlend>$$MoveNext | Address=13459088 | Signature=bool System_Array_InternalEnumerator_CinemachineBlenderSettings_CustomBlend___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD5E90* method);
- System.Array.InternalEnumerator<CinemachineClearShot.Pair>$$MoveNext | Address=13459688 | Signature=bool System_Array_InternalEnumerator_CinemachineClearShot_Pair___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD60E8* method);
- System.Array.InternalEnumerator<CinemachineFreeLook.Orbit>$$MoveNext | Address=13460252 | Signature=bool System_Array_InternalEnumerator_CinemachineFreeLook_Orbit___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD631C* method);
- System.Array.InternalEnumerator<CinemachinePath.Waypoint>$$MoveNext | Address=13460816 | Signature=bool System_Array_InternalEnumerator_CinemachinePath_Waypoint___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD6550* method);
- System.Array.InternalEnumerator<CinemachineSmoothPath.Waypoint>$$MoveNext | Address=13461432 | Signature=bool System_Array_InternalEnumerator_CinemachineSmoothPath_Waypoint___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD67B8* method);
- System.Array.InternalEnumerator<CinemachineStateDrivenCamera.HashPair>$$MoveNext | Address=13462008 | Signature=bool System_Array_InternalEnumerator_CinemachineStateDrivenCamera_HashPair___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD69F8* method);
- System.Array.InternalEnumerator<CinemachineStateDrivenCamera.Instruction>$$MoveNext | Address=13462572 | Signature=bool System_Array_InternalEnumerator_CinemachineStateDrivenCamera_Instruction___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD6C2C* method);
- System.Array.InternalEnumerator<CinemachineStateDrivenCamera.ParentHash>$$MoveNext | Address=13463184 | Signature=bool System_Array_InternalEnumerator_CinemachineStateDrivenCamera_ParentHash___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD6E90* method);
- System.Array.InternalEnumerator<CinemachineTargetGroup.Target>$$MoveNext | Address=13463748 | Signature=bool System_Array_InternalEnumerator_CinemachineTargetGroup_Target___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD70C4* method);
- System.Array.InternalEnumerator<CodePointIndexer.TableRange>$$MoveNext | Address=13464320 | Signature=bool System_Array_InternalEnumerator_CodePointIndexer_TableRange___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD7300* method);
- System.Array.InternalEnumerator<CookieTokenizer.RecognizedAttribute>$$MoveNext | Address=13464936 | Signature=bool System_Array_InternalEnumerator_CookieTokenizer_RecognizedAttribute___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD7568* method);
- System.Array.InternalEnumerator<CurveMeshBuilder.CurveSegment2D>$$MoveNext | Address=13465508 | Signature=bool System_Array_InternalEnumerator_CurveMeshBuilder_CurveSegment2D___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD77A4* method);
- System.Array.InternalEnumerator<D.LogInfo>$$MoveNext | Address=13466084 | Signature=bool System_Array_InternalEnumerator_D_LogInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD79E4* method);
- System.Array.InternalEnumerator<DataError.ColumnError>$$MoveNext | Address=13466656 | Signature=bool System_Array_InternalEnumerator_DataError_ColumnError___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD7C20* method);
- System.Array.InternalEnumerator<DeepReflection.PathStep>$$MoveNext | Address=13467228 | Signature=bool System_Array_InternalEnumerator_DeepReflection_PathStep___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD7E5C* method);
- System.Array.InternalEnumerator<DeferredLights.DrawCall>$$MoveNext | Address=13467848 | Signature=bool System_Array_InternalEnumerator_DeferredLights_DrawCall___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD80C8* method);
- System.Array.InternalEnumerator<DeferredShaderData.ComputeBufferInfo>$$MoveNext | Address=13468464 | Signature=bool System_Array_InternalEnumerator_DeferredShaderData_ComputeBufferInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD8330* method);
- System.Array.InternalEnumerator<DeferredTiler.PrePunctualLight>$$MoveNext | Address=13469028 | Signature=bool System_Array_InternalEnumerator_DeferredTiler_PrePunctualLight___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD8564* method);
- System.Array.InternalEnumerator<ExpressionParser.ReservedWords>$$MoveNext | Address=13469628 | Signature=bool System_Array_InternalEnumerator_ExpressionParser_ReservedWords___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD87BC* method);
- System.Array.InternalEnumerator<ExtensionRegistry.ExtensionIntPair>$$MoveNext | Address=13470200 | Signature=bool System_Array_InternalEnumerator_ExtensionRegistry_ExtensionIntPair___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD89F8* method);
- System.Array.InternalEnumerator<FastDepthOfFieldRenderer.LayerDef>$$MoveNext | Address=13470772 | Signature=bool System_Array_InternalEnumerator_FastDepthOfFieldRenderer_LayerDef___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD8C34* method);
- System.Array.InternalEnumerator<FormatterLocator.FormatterInfo>$$MoveNext | Address=13471388 | Signature=bool System_Array_InternalEnumerator_FormatterLocator_FormatterInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD8E9C* method);
- System.Array.InternalEnumerator<FormatterLocator.FormatterLocatorInfo>$$MoveNext | Address=13472000 | Signature=bool System_Array_InternalEnumerator_FormatterLocator_FormatterLocatorInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD9100* method);
- System.Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$MoveNext | Address=13472572 | Signature=bool System_Array_InternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD933C* method);
- System.Array.InternalEnumerator<GameClientLog.LogInfo>$$MoveNext | Address=13473188 | Signature=bool System_Array_InternalEnumerator_GameClientLog_LogInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD95A4* method);
- System.Array.InternalEnumerator<Hashtable.bucket>$$MoveNext | Address=13473800 | Signature=bool System_Array_InternalEnumerator_Hashtable_bucket___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD9808* method);
- System.Array.InternalEnumerator<HeadingTracker.Item>$$MoveNext | Address=13474412 | Signature=bool System_Array_InternalEnumerator_HeadingTracker_Item___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD9A6C* method);
- System.Array.InternalEnumerator<LightUtility.ParametricLightMeshVertex>$$MoveNext | Address=13475028 | Signature=bool System_Array_InternalEnumerator_LightUtility_ParametricLightMeshVertex___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD9CD4* method);
- System.Array.InternalEnumerator<LightUtility.SpriteLightMeshVertex>$$MoveNext | Address=13475644 | Signature=bool System_Array_InternalEnumerator_LightUtility_SpriteLightMeshVertex___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD9F3C* method);
- System.Array.InternalEnumerator<LodDisUpdater.HandleData>$$MoveNext | Address=13476268 | Signature=bool System_Array_InternalEnumerator_LodDisUpdater_HandleData___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDA1AC* method);
- System.Array.InternalEnumerator<LodDisUpdater.Lod>$$MoveNext | Address=13476840 | Signature=bool System_Array_InternalEnumerator_LodDisUpdater_Lod___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDA3E8* method);
- System.Array.InternalEnumerator<LodDisUpdater.LodCheckResult>$$MoveNext | Address=13477452 | Signature=bool System_Array_InternalEnumerator_LodDisUpdater_LodCheckResult___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDA64C* method);
- System.Array.InternalEnumerator<LodGroupBase.LodLevel>$$MoveNext | Address=13478008 | Signature=bool System_Array_InternalEnumerator_LodGroupBase_LodLevel___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDA878* method);
- System.Array.InternalEnumerator<LodGroupBase.LodObj>$$MoveNext | Address=13478628 | Signature=bool System_Array_InternalEnumerator_LodGroupBase_LodObj___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDAAE4* method);
- System.Array.InternalEnumerator<LookAtController.LookLimitedData>$$MoveNext | Address=13479240 | Signature=bool System_Array_InternalEnumerator_LookAtController_LookLimitedData___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDAD48* method);
- System.Array.InternalEnumerator<NoiseSettings.TransformNoiseParams>$$MoveNext | Address=13479852 | Signature=bool System_Array_InternalEnumerator_NoiseSettings_TransformNoiseParams___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDAFAC* method);
- System.Array.InternalEnumerator<OptData3D8Bit.LayerBuf>$$MoveNext | Address=13480476 | Signature=bool System_Array_InternalEnumerator_OptData3D8Bit_LayerBuf___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDB21C* method);
- System.Array.InternalEnumerator<ParameterizedStrings.FormatParam>$$MoveNext | Address=13481076 | Signature=bool System_Array_InternalEnumerator_ParameterizedStrings_FormatParam___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDB474* method);
- System.Array.InternalEnumerator<ParticleSystem.Particle>$$MoveNext | Address=13481648 | Signature=bool System_Array_InternalEnumerator_ParticleSystem_Particle___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDB6B0* method);
- System.Array.InternalEnumerator<RegexCharClass.LowerCaseMapping>$$MoveNext | Address=13482264 | Signature=bool System_Array_InternalEnumerator_RegexCharClass_LowerCaseMapping___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDB918* method);
- System.Array.InternalEnumerator<RenderGraph.CompiledPassInfo>$$MoveNext | Address=13482832 | Signature=bool System_Array_InternalEnumerator_RenderGraph_CompiledPassInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDBB50* method);
- System.Array.InternalEnumerator<RenderGraph.CompiledResourceInfo>$$MoveNext | Address=13483448 | Signature=bool System_Array_InternalEnumerator_RenderGraph_CompiledResourceInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDBDB8* method);
- System.Array.InternalEnumerator<RenderGraphDebugData.PassDebugData>$$MoveNext | Address=13484060 | Signature=bool System_Array_InternalEnumerator_RenderGraphDebugData_PassDebugData___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDC01C* method);
- System.Array.InternalEnumerator<RenderGraphDebugData.ResourceDebugData>$$MoveNext | Address=13484660 | Signature=bool System_Array_InternalEnumerator_RenderGraphDebugData_ResourceDebugData___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDC274* method);
- System.Array.InternalEnumerator<RenderGraphResourceRegistry.RendererListResource>$$MoveNext | Address=13485280 | Signature=bool System_Array_InternalEnumerator_RenderGraphResourceRegistry_RendererListResource___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDC4E0* method);
- System.Array.InternalEnumerator<RuntimeManager.LoadedBank>$$MoveNext | Address=13485896 | Signature=bool System_Array_InternalEnumerator_RuntimeManager_LoadedBank___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDC748* method);
- System.Array.InternalEnumerator<SendMouseEvents.HitInfo>$$MoveNext | Address=13486468 | Signature=bool System_Array_InternalEnumerator_SendMouseEvents_HitInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDC984* method);
- System.Array.InternalEnumerator<SequenceNode.SequenceConstructPosContext>$$MoveNext | Address=13487040 | Signature=bool System_Array_InternalEnumerator_SequenceNode_SequenceConstructPosContext___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDCBC0* method);
- System.Array.InternalEnumerator<ShaderInput.LightData>$$MoveNext | Address=13487660 | Signature=bool System_Array_InternalEnumerator_ShaderInput_LightData___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDCE2C* method);
- System.Array.InternalEnumerator<ShaderInput.ShadowData>$$MoveNext | Address=13488276 | Signature=bool System_Array_InternalEnumerator_ShaderInput_ShadowData___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDD094* method);
- System.Array.InternalEnumerator<ShadowUtility.Edge>$$MoveNext | Address=13488892 | Signature=bool System_Array_InternalEnumerator_ShadowUtility_Edge___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDD2FC* method);
- System.Array.InternalEnumerator<Socket.WSABUF>$$MoveNext | Address=13489508 | Signature=bool System_Array_InternalEnumerator_Socket_WSABUF___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDD564* method);
- System.Array.InternalEnumerator<SpriteLibrary.StringAndHash>$$MoveNext | Address=13490080 | Signature=bool System_Array_InternalEnumerator_SpriteLibrary_StringAndHash___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDD7A0* method);
- System.Array.InternalEnumerator<TMP_Text.UnicodeChar>$$MoveNext | Address=13490652 | Signature=bool System_Array_InternalEnumerator_TMP_Text_UnicodeChar___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDD9DC* method);
- System.Array.InternalEnumerator<TcpClient.MsgLogInfo>$$MoveNext | Address=13491220 | Signature=bool System_Array_InternalEnumerator_TcpClient_MsgLogInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDDC14* method);
- System.Array.InternalEnumerator<TexturePacker_JsonArray.Frame>$$MoveNext | Address=13491820 | Signature=bool System_Array_InternalEnumerator_TexturePacker_JsonArray_Frame___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDDE6C* method);
- System.Array.InternalEnumerator<TimeNotificationBehaviour.NotificationEntry>$$MoveNext | Address=13492436 | Signature=bool System_Array_InternalEnumerator_TimeNotificationBehaviour_NotificationEntry___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDE0D4* method);
- System.Array.InternalEnumerator<TimeSpanParse.TimeSpanToken>$$MoveNext | Address=13493048 | Signature=bool System_Array_InternalEnumerator_TimeSpanParse_TimeSpanToken___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDE338* method);
- System.Array.InternalEnumerator<TimelineHelper.EffectData>$$MoveNext | Address=13493660 | Signature=bool System_Array_InternalEnumerator_TimelineHelper_EffectData___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDE59C* method);
- System.Array.InternalEnumerator<UmAlQuraCalendar.DateMapping>$$MoveNext | Address=13494232 | Signature=bool System_Array_InternalEnumerator_UmAlQuraCalendar_DateMapping___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDE7D8* method);
- System.Array.InternalEnumerator<UnitySynchronizationContext.WorkRequest>$$MoveNext | Address=13494804 | Signature=bool System_Array_InternalEnumerator_UnitySynchronizationContext_WorkRequest___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CDEA14* method);
- System.Array.InternalEnumerator<Uri.UriScheme>$$MoveNext | Address=20146736 | Signature=bool System_Array_InternalEnumerator_Uri_UriScheme___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_1336A30* method);
- System.Array.InternalEnumerator<XmlEventCache.XmlEvent>$$MoveNext | Address=20147348 | Signature=bool System_Array_InternalEnumerator_XmlEventCache_XmlEvent___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_1336C94* method);
- System.Array.InternalEnumerator<XmlNamespaceManager.NamespaceDeclaration>$$MoveNext | Address=20147968 | Signature=bool System_Array_InternalEnumerator_XmlNamespaceManager_NamespaceDeclaration___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_1336F00* method);
- System.Array.InternalEnumerator<XmlNodeReaderNavigator.VirtualAttribute>$$MoveNext | Address=20148580 | Signature=bool System_Array_InternalEnumerator_XmlNodeReaderNavigator_VirtualAttribute___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_1337164* method);
- System.Array.InternalEnumerator<XmlSchemaObjectTable.XmlSchemaObjectEntry>$$MoveNext | Address=20149152 | Signature=bool System_Array_InternalEnumerator_XmlSchemaObjectTable_XmlSchemaObjectEntry___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_13373A0* method);
- System.Array.InternalEnumerator<XmlSqlBinaryReader.AttrInfo>$$MoveNext | Address=20149724 | Signature=bool System_Array_InternalEnumerator_XmlSqlBinaryReader_AttrInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_13375DC* method);
- System.Array.InternalEnumerator<XmlSqlBinaryReader.ElemInfo>$$MoveNext | Address=20150340 | Signature=bool System_Array_InternalEnumerator_XmlSqlBinaryReader_ElemInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_1337844* method);
- System.Array.InternalEnumerator<XmlSqlBinaryReader.QName>$$MoveNext | Address=20150956 | Signature=bool System_Array_InternalEnumerator_XmlSqlBinaryReader_QName___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_1337AAC* method);
- System.Array.InternalEnumerator<XmlTextReaderImpl.ParsingState>$$MoveNext | Address=20151568 | Signature=bool System_Array_InternalEnumerator_XmlTextReaderImpl_ParsingState___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_1337D10* method);
- System.Array.InternalEnumerator<XmlTextWriter.Namespace>$$MoveNext | Address=20152184 | Signature=bool System_Array_InternalEnumerator_XmlTextWriter_Namespace___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_1337F78* method);
- System.Array.InternalEnumerator<XmlTextWriter.TagInfo>$$MoveNext | Address=20152796 | Signature=bool System_Array_InternalEnumerator_XmlTextWriter_TagInfo___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_13381DC* method);
- System.Array.InternalEnumerator<XmlWellFormedWriter.AttrName>$$MoveNext | Address=20153432 | Signature=bool System_Array_InternalEnumerator_XmlWellFormedWriter_AttrName___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_1338458* method);
- System.Array.InternalEnumerator<XmlWellFormedWriter.ElementScope>$$MoveNext | Address=20154032 | Signature=bool System_Array_InternalEnumerator_XmlWellFormedWriter_ElementScope___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_13386B0* method);
- System.Array.InternalEnumerator<XmlWellFormedWriter.Namespace>$$MoveNext | Address=20154648 | Signature=bool System_Array_InternalEnumerator_XmlWellFormedWriter_Namespace___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_1338918* method);
- System.Array.InternalEnumerator<AutoExposureRenderer.Renderer.BufferData>$$MoveNext | Address=20155260 | Signature=bool System_Array_InternalEnumerator_AutoExposureRenderer_Renderer_BufferData___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_1338B7C* method);
- System.Array.InternalEnumerator<BindingRestrictions.TestBuilder.AndNode>$$MoveNext | Address=20155872 | Signature=bool System_Array_InternalEnumerator_BindingRestrictions_TestBuilder_AndNode___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_1338DE0* method);
- System.Array.InternalEnumerator<FacetsChecker.FacetsCompiler.Map>$$MoveNext | Address=20156444 | Signature=bool System_Array_InternalEnumerator_FacetsChecker_FacetsCompiler_Map___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_133901C* method);
- System.Array.InternalEnumerator<InstructionList.DebugView.InstructionView>$$MoveNext | Address=20157016 | Signature=bool System_Array_InternalEnumerator_InstructionList_DebugView_InstructionView___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_1339258* method);
- System.Array.InternalEnumerator<TargetPositionCache.CacheCurve.Item>$$MoveNext | Address=20157616 | Signature=bool System_Array_InternalEnumerator_TargetPositionCache_CacheCurve_Item___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_13394B0* method);
- System.Array.InternalEnumerator<TargetPositionCache.CacheEntry.RecordingItem>$$MoveNext | Address=20158232 | Signature=bool System_Array_InternalEnumerator_TargetPositionCache_CacheEntry_RecordingItem___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_1339718* method);
- System.Array.InternalEnumerator<TerrainUtility.TerrainMap.TileCoord>$$MoveNext | Address=20158856 | Signature=bool System_Array_InternalEnumerator_TerrainUtility_TerrainMap_TileCoord___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_1339988* method);
- System.Array.InternalEnumerator<UniversalRenderPipeline.UICameraCtrl.Data>$$MoveNext | Address=20159420 | Signature=bool System_Array_InternalEnumerator_UniversalRenderPipeline_UICameraCtrl_Data___MoveNext (System_Array_InternalEnumerator_T__o __this, const MethodInfo_1339BBC* method);
- System.Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$get_Current | Address=13472668 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Array_InternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___get_Current (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD939C* method);
- System.Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEnumerator.Reset | Address=13472996 | Signature=void System_Array_InternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEnumerator_Reset (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD94E4* method);
- System.Array.InternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEnumerator.get_Current | Address=13473008 | Signature=Il2CppObject* System_Array_InternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEnumerator_get_Current (System_Array_InternalEnumerator_T__o __this, const MethodInfo_CD94F0* method);
- System.Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$Dispose | Address=12476636 | Signature=void System_Array_EmptyInternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___Dispose (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE60DC* method);
- System.Array.EmptyInternalEnumerator<ArraySegment<byte>>$$MoveNext | Address=19389496 | Signature=bool System_Array_EmptyInternalEnumerator_ArraySegment_byte____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127DC38* method);
- System.Array.EmptyInternalEnumerator<IntervalTree.Entry<object>>$$MoveNext | Address=19389944 | Signature=bool System_Array_EmptyInternalEnumerator_IntervalTree_Entry_object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127DDF8* method);
- System.Array.EmptyInternalEnumerator<XHashtable.XHashtableState.Entry<object>>$$MoveNext | Address=19390420 | Signature=bool System_Array_EmptyInternalEnumerator_XHashtable_XHashtableState_Entry_object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127DFD4* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<KeyValuePair<object, object>, object>>$$MoveNext | Address=19390868 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_KeyValuePair_object__object___object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127E194* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<ValueTuple<object, int>, object>>$$MoveNext | Address=19391332 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_ValueTuple_object__int___object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127E364* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<char, Nullable<ByteEnum>>>$$MoveNext | Address=19391796 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_char__Nullable_ByteEnum_____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127E534* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<char, char>>$$MoveNext | Address=19392248 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_char__char____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127E6F8* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<char, int>>$$MoveNext | Address=19392700 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_char__int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127E8BC* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<char, object>>$$MoveNext | Address=19393148 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_char__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127EA7C* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<EffectHandle, object>>$$MoveNext | Address=19393624 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_EffectHandle__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127EC58* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<Guid, EventDescription>>$$MoveNext | Address=19394088 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_Guid__EventDescription____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127EE28* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<Guid, object>>$$MoveNext | Address=19394552 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_Guid__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127EFF8* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<int, bool>>$$MoveNext | Address=19395016 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_int__bool____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127F1C8* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<int, byte>>$$MoveNext | Address=19395464 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_int__byte____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127F388* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<int, char>>$$MoveNext | Address=19395912 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_int__char____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127F548* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<int, DateTime>>$$MoveNext | Address=19396360 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_int__DateTime____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127F708* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<int, int>>$$MoveNext | Address=19396836 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_int__int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127F8E4* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<int, long>>$$MoveNext | Address=19397284 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_int__long____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127FAA4* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<int, object>>$$MoveNext | Address=19397760 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_int__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127FC80* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<int, float>>$$MoveNext | Address=19398236 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_int__float____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_127FE5C* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<int, Vector3>>$$MoveNext | Address=19398684 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_int__Vector3____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_128001C* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<int, TcpClient.MsgLogInfo>>$$MoveNext | Address=19399160 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_int__TcpClient_MsgLogInfo____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_12801F8* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<Int32Enum, bool>>$$MoveNext | Address=19399640 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_Int32Enum__bool____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_12803D8* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<Int32Enum, int>>$$MoveNext | Address=19400088 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_Int32Enum__int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1280598* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<Int32Enum, long>>$$MoveNext | Address=19400536 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_Int32Enum__long____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1280758* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<Int32Enum, object>>$$MoveNext | Address=19401012 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_Int32Enum__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1280934* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<long, KeyValuePair<float, float>>>$$MoveNext | Address=19401488 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_long__KeyValuePair_float__float_____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1280B10* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<long, byte>>$$MoveNext | Address=19401964 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_long__byte____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1280CEC* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<long, DateTime>>$$MoveNext | Address=19402440 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_long__DateTime____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1280EC8* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<long, int>>$$MoveNext | Address=19402916 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_long__int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_12810A4* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<long, long>>$$MoveNext | Address=19403392 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_long__long____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1281280* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<long, object>>$$MoveNext | Address=19403868 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_long__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_128145C* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<Int64Enum, object>>$$MoveNext | Address=19404344 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_Int64Enum__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1281638* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, ArrayMetadata>>$$MoveNext | Address=19404820 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__ArrayMetadata____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1281814* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, bool>>$$MoveNext | Address=19405284 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__bool____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_12819E4* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, byte>>$$MoveNext | Address=19405760 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__byte____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1281BC0* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, Decimal>>$$MoveNext | Address=19406236 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__Decimal____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1281D9C* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, EventInstance>>$$MoveNext | Address=19406700 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__EventInstance____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1281F6C* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, int>>$$MoveNext | Address=19407176 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1282148* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, Int32Enum>>$$MoveNext | Address=19407652 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__Int32Enum____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1282324* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, long>>$$MoveNext | Address=19408128 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__long____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1282500* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, object>>$$MoveNext | Address=19408604 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_12826DC* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, ObjectMetadata>>$$MoveNext | Address=19409080 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__ObjectMetadata____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_12828B8* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, Playable>>$$MoveNext | Address=19409556 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__Playable____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1282A94* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, PropertyMetadata>>$$MoveNext | Address=19410020 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__PropertyMetadata____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1282C64* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, ResourceLocator>>$$MoveNext | Address=19410496 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__ResourceLocator____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1282E40* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, float>>$$MoveNext | Address=19410960 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__float____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1283010* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, uint>>$$MoveNext | Address=19411436 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__uint____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_12831EC* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, Vector3>>$$MoveNext | Address=19411912 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__Vector3____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_12833C8* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, XPathNodeRef>>$$MoveNext | Address=19412376 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__XPathNodeRef____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1283598* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, myPropInfo>>$$MoveNext | Address=19412840 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__myPropInfo____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1283768* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<object, RuntimeManager.LoadedBank>>$$MoveNext | Address=19413320 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_object__RuntimeManager_LoadedBank____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1283948* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<float, object>>$$MoveNext | Address=19413784 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_float__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1283B18* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<uint, int>>$$MoveNext | Address=19414260 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_uint__int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1283CF4* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<uint, object>>$$MoveNext | Address=19414708 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_uint__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1283EB4* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<XPathNodeRef, XPathNodeRef>>$$MoveNext | Address=19415184 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_XPathNodeRef__XPathNodeRef____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1284090* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<ExtensionRegistry.ExtensionIntPair, object>>$$MoveNext | Address=19415660 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_ExtensionRegistry_ExtensionIntPair__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_128426C* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<SpriteLibrary.StringAndHash, object>>$$MoveNext | Address=19416124 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_SpriteLibrary_StringAndHash__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_128443C* method);
- System.Array.EmptyInternalEnumerator<Dictionary.Entry<TerrainUtility.TerrainMap.TileCoord, object>>$$MoveNext | Address=19416588 | Signature=bool System_Array_EmptyInternalEnumerator_Dictionary_Entry_TerrainUtility_TerrainMap_TileCoord__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_128460C* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<KeyValuePair<object, object>, object>>$$MoveNext | Address=19417064 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_KeyValuePair_object__object___object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_12847E8* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<StructMultiKey<object, object>, object>>$$MoveNext | Address=19417540 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_StructMultiKey_object__object___object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_12849C4* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<ValueTuple<object, int>, object>>$$MoveNext | Address=19418016 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_ValueTuple_object__int___object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1284BA0* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<char, Nullable<ByteEnum>>>$$MoveNext | Address=19418492 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_char__Nullable_ByteEnum_____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1284D7C* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<char, char>>$$MoveNext | Address=19418932 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_char__char____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_1284F34* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<char, int>>$$MoveNext | Address=19419372 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_char__int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_12850EC* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<char, object>>$$MoveNext | Address=12332076 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_char__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC2C2C* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<DateTime, int>>$$MoveNext | Address=12332524 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_DateTime__int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC2DEC* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<DateTime, object>>$$MoveNext | Address=12332972 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_DateTime__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC2FAC* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<EffectHandle, object>>$$MoveNext | Address=12333420 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_EffectHandle__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC316C* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<Guid, EventDescription>>$$MoveNext | Address=12333896 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_Guid__EventDescription____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC3348* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<Guid, object>>$$MoveNext | Address=12334372 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_Guid__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC3524* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<int, bool>>$$MoveNext | Address=12334848 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_int__bool____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC3700* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<int, byte>>$$MoveNext | Address=12335288 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_int__byte____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC38B8* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<int, char>>$$MoveNext | Address=12335728 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_int__char____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC3A70* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<int, DateTime>>$$MoveNext | Address=12336168 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_int__DateTime____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC3C28* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<int, int>>$$MoveNext | Address=12336616 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_int__int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC3DE8* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<int, long>>$$MoveNext | Address=12337056 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_int__long____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC3FA0* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<int, object>>$$MoveNext | Address=12337504 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_int__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC4160* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<int, float>>$$MoveNext | Address=12337952 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_int__float____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC4320* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<int, Vector3>>$$MoveNext | Address=12338392 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_int__Vector3____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC44D8* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<int, TcpClient.MsgLogInfo>>$$MoveNext | Address=12338840 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_int__TcpClient_MsgLogInfo____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC4698* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<Int32Enum, bool>>$$MoveNext | Address=12339316 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_Int32Enum__bool____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC4874* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<Int32Enum, int>>$$MoveNext | Address=12339756 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_Int32Enum__int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC4A2C* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<Int32Enum, long>>$$MoveNext | Address=12340196 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_Int32Enum__long____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC4BE4* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<Int32Enum, object>>$$MoveNext | Address=12340644 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_Int32Enum__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC4DA4* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<long, KeyValuePair<float, float>>>$$MoveNext | Address=12341092 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_long__KeyValuePair_float__float_____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC4F64* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<long, byte>>$$MoveNext | Address=12341540 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_long__byte____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC5124* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<long, DateTime>>$$MoveNext | Address=12341988 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_long__DateTime____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC52E4* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<long, int>>$$MoveNext | Address=12342436 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_long__int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC54A4* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<long, long>>$$MoveNext | Address=12342884 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_long__long____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC5664* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<long, object>>$$MoveNext | Address=12343332 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_long__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC5824* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<Int64Enum, object>>$$MoveNext | Address=12343780 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_Int64Enum__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC59E4* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, ArrayMetadata>>$$MoveNext | Address=12344228 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__ArrayMetadata____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC5BA4* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, bool>>$$MoveNext | Address=12344704 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__bool____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC5D80* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, byte>>$$MoveNext | Address=12345152 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__byte____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC5F40* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, Decimal>>$$MoveNext | Address=12345600 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__Decimal____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC6100* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, EventInstance>>$$MoveNext | Address=12346076 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__EventInstance____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC62DC* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, int>>$$MoveNext | Address=12346524 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC649C* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, Int32Enum>>$$MoveNext | Address=12346972 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__Int32Enum____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC665C* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, long>>$$MoveNext | Address=12347420 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__long____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC681C* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, object>>$$MoveNext | Address=12347868 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC69DC* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, ObjectMetadata>>$$MoveNext | Address=12348316 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__ObjectMetadata____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC6B9C* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, Playable>>$$MoveNext | Address=12348780 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__Playable____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC6D6C* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, PropertyMetadata>>$$MoveNext | Address=12349256 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__PropertyMetadata____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC6F48* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, ResourceLocator>>$$MoveNext | Address=12349720 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__ResourceLocator____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC7118* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, float>>$$MoveNext | Address=12350196 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__float____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC72F4* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, uint>>$$MoveNext | Address=12350644 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__uint____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC74B4* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, Vector3>>$$MoveNext | Address=12351092 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__Vector3____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC7674* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, XPathNodeRef>>$$MoveNext | Address=12351568 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__XPathNodeRef____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC7850* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, myPropInfo>>$$MoveNext | Address=12352044 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__myPropInfo____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC7A2C* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<object, RuntimeManager.LoadedBank>>$$MoveNext | Address=12352524 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_object__RuntimeManager_LoadedBank____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC7C0C* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<float, int>>$$MoveNext | Address=12353000 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_float__int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC7DE8* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<float, object>>$$MoveNext | Address=12353440 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_float__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC7FA0* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<float, float>>$$MoveNext | Address=12353888 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_float__float____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC8160* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<uint, int>>$$MoveNext | Address=12354328 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_uint__int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC8318* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<uint, object>>$$MoveNext | Address=12354768 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_uint__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC84D0* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<XPathNodeRef, XPathNodeRef>>$$MoveNext | Address=12355216 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_XPathNodeRef__XPathNodeRef____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC8690* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<ExtensionRegistry.ExtensionIntPair, object>>$$MoveNext | Address=12355680 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_ExtensionRegistry_ExtensionIntPair__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC8860* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<SpriteLibrary.StringAndHash, object>>$$MoveNext | Address=12356156 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_SpriteLibrary_StringAndHash__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC8A3C* method);
- System.Array.EmptyInternalEnumerator<KeyValuePair<TerrainUtility.TerrainMap.TileCoord, object>>$$MoveNext | Address=12356632 | Signature=bool System_Array_EmptyInternalEnumerator_KeyValuePair_TerrainUtility_TerrainMap_TileCoord__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC8C18* method);
- System.Array.EmptyInternalEnumerator<NativeArray<PreTile>>$$MoveNext | Address=12357080 | Signature=bool System_Array_EmptyInternalEnumerator_NativeArray_PreTile____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC8DD8* method);
- System.Array.EmptyInternalEnumerator<RBTree.Node<int>>$$MoveNext | Address=12357528 | Signature=bool System_Array_EmptyInternalEnumerator_RBTree_Node_int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC8F98* method);
- System.Array.EmptyInternalEnumerator<RBTree.Node<object>>$$MoveNext | Address=12357992 | Signature=bool System_Array_EmptyInternalEnumerator_RBTree_Node_object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC9168* method);
- System.Array.EmptyInternalEnumerator<Nullable<ByteEnum>>$$MoveNext | Address=12358468 | Signature=bool System_Array_EmptyInternalEnumerator_Nullable_ByteEnum____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC9344* method);
- System.Array.EmptyInternalEnumerator<Nullable<Decimal>>$$MoveNext | Address=12358908 | Signature=bool System_Array_EmptyInternalEnumerator_Nullable_Decimal____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC94FC* method);
- System.Array.EmptyInternalEnumerator<Nullable<double>>$$MoveNext | Address=12359388 | Signature=bool System_Array_EmptyInternalEnumerator_Nullable_double____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC96DC* method);
- System.Array.EmptyInternalEnumerator<Nullable<int>>$$MoveNext | Address=12359836 | Signature=bool System_Array_EmptyInternalEnumerator_Nullable_int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC989C* method);
- System.Array.EmptyInternalEnumerator<Nullable<long>>$$MoveNext | Address=12360276 | Signature=bool System_Array_EmptyInternalEnumerator_Nullable_long____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC9A54* method);
- System.Array.EmptyInternalEnumerator<Nullable<float>>$$MoveNext | Address=12360724 | Signature=bool System_Array_EmptyInternalEnumerator_Nullable_float____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC9C14* method);
- System.Array.EmptyInternalEnumerator<Offset<FlatOctNode>>$$MoveNext | Address=12361164 | Signature=bool System_Array_EmptyInternalEnumerator_Offset_FlatOctNode____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC9DCC* method);
- System.Array.EmptyInternalEnumerator<RenderGraphResourcePool.ResourceLogInfo<object>>$$MoveNext | Address=12361604 | Signature=bool System_Array_EmptyInternalEnumerator_RenderGraphResourcePool_ResourceLogInfo_object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BC9F84* method);
- System.Array.EmptyInternalEnumerator<HashSet.Slot<char>>$$MoveNext | Address=12362052 | Signature=bool System_Array_EmptyInternalEnumerator_HashSet_Slot_char____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCA144* method);
- System.Array.EmptyInternalEnumerator<Set.Slot<char>>$$MoveNext | Address=12362504 | Signature=bool System_Array_EmptyInternalEnumerator_Set_Slot_char____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCA308* method);
- System.Array.EmptyInternalEnumerator<HashSet.Slot<int>>$$MoveNext | Address=12362956 | Signature=bool System_Array_EmptyInternalEnumerator_HashSet_Slot_int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCA4CC* method);
- System.Array.EmptyInternalEnumerator<HashSet.Slot<long>>$$MoveNext | Address=12363408 | Signature=bool System_Array_EmptyInternalEnumerator_HashSet_Slot_long____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCA690* method);
- System.Array.EmptyInternalEnumerator<HashSet.Slot<object>>$$MoveNext | Address=12363856 | Signature=bool System_Array_EmptyInternalEnumerator_HashSet_Slot_object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCA850* method);
- System.Array.EmptyInternalEnumerator<Set.Slot<object>>$$MoveNext | Address=12364304 | Signature=bool System_Array_EmptyInternalEnumerator_Set_Slot_object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCAA10* method);
- System.Array.EmptyInternalEnumerator<ConcurrentQueue.Segment.Slot<object>>$$MoveNext | Address=12364780 | Signature=bool System_Array_EmptyInternalEnumerator_ConcurrentQueue_Segment_Slot_object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCABEC* method);
- System.Array.EmptyInternalEnumerator<HashSet.Slot<uint>>$$MoveNext | Address=12365228 | Signature=bool System_Array_EmptyInternalEnumerator_HashSet_Slot_uint____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCADAC* method);
- System.Array.EmptyInternalEnumerator<ConcurrentQueue.Segment.Slot<D.LogInfo>>$$MoveNext | Address=12365680 | Signature=bool System_Array_EmptyInternalEnumerator_ConcurrentQueue_Segment_Slot_D_LogInfo____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCAF70* method);
- System.Array.EmptyInternalEnumerator<HashSet.Slot<TimelineHelper.EffectData>>$$MoveNext | Address=12366156 | Signature=bool System_Array_EmptyInternalEnumerator_HashSet_Slot_TimelineHelper_EffectData____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCB14C* method);
- System.Array.EmptyInternalEnumerator<StructMultiKey<object, object>>$$MoveNext | Address=12366632 | Signature=bool System_Array_EmptyInternalEnumerator_StructMultiKey_object__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCB328* method);
- System.Array.EmptyInternalEnumerator<TMP_TextProcessingStack<Color32>>$$MoveNext | Address=12367080 | Signature=bool System_Array_EmptyInternalEnumerator_TMP_TextProcessingStack_Color32____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCB4E8* method);
- System.Array.EmptyInternalEnumerator<TMP_TextProcessingStack<HighlightState>>$$MoveNext | Address=12367544 | Signature=bool System_Array_EmptyInternalEnumerator_TMP_TextProcessingStack_HighlightState____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCB6B8* method);
- System.Array.EmptyInternalEnumerator<TMP_TextProcessingStack<int>>$$MoveNext | Address=12368024 | Signature=bool System_Array_EmptyInternalEnumerator_TMP_TextProcessingStack_int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCB898* method);
- System.Array.EmptyInternalEnumerator<TMP_TextProcessingStack<Int32Enum>>$$MoveNext | Address=12368488 | Signature=bool System_Array_EmptyInternalEnumerator_TMP_TextProcessingStack_Int32Enum____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCBA68* method);
- System.Array.EmptyInternalEnumerator<TMP_TextProcessingStack<MaterialReference>>$$MoveNext | Address=12368952 | Signature=bool System_Array_EmptyInternalEnumerator_TMP_TextProcessingStack_MaterialReference____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCBC38* method);
- System.Array.EmptyInternalEnumerator<TMP_TextProcessingStack<object>>$$MoveNext | Address=12369432 | Signature=bool System_Array_EmptyInternalEnumerator_TMP_TextProcessingStack_object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCBE18* method);
- System.Array.EmptyInternalEnumerator<TMP_TextProcessingStack<float>>$$MoveNext | Address=12369908 | Signature=bool System_Array_EmptyInternalEnumerator_TMP_TextProcessingStack_float____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCBFF4* method);
- System.Array.EmptyInternalEnumerator<TMP_TextProcessingStack<WordWrapState>>$$MoveNext | Address=12370372 | Signature=bool System_Array_EmptyInternalEnumerator_TMP_TextProcessingStack_WordWrapState____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCC1C4* method);
- System.Array.EmptyInternalEnumerator<ValueDropdownItem<object>>$$MoveNext | Address=12370852 | Signature=bool System_Array_EmptyInternalEnumerator_ValueDropdownItem_object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCC3A4* method);
- System.Array.EmptyInternalEnumerator<ValueTuple<int, object>>$$MoveNext | Address=12371300 | Signature=bool System_Array_EmptyInternalEnumerator_ValueTuple_int__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCC564* method);
- System.Array.EmptyInternalEnumerator<ValueTuple<object, ValueTuple<object, int>>>$$MoveNext | Address=12371748 | Signature=bool System_Array_EmptyInternalEnumerator_ValueTuple_object__ValueTuple_object__int_____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCC724* method);
- System.Array.EmptyInternalEnumerator<ValueTuple<object, int>>$$MoveNext | Address=12372224 | Signature=bool System_Array_EmptyInternalEnumerator_ValueTuple_object__int____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCC900* method);
- System.Array.EmptyInternalEnumerator<ValueTuple<object, object>>$$MoveNext | Address=12372672 | Signature=bool System_Array_EmptyInternalEnumerator_ValueTuple_object__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCCAC0* method);
- System.Array.EmptyInternalEnumerator<ValueTuple<object, object, object>>$$MoveNext | Address=12373120 | Signature=bool System_Array_EmptyInternalEnumerator_ValueTuple_object__object__object____MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCCC80* method);
- System.Array.EmptyInternalEnumerator<ATTRIBUTES_3D>$$MoveNext | Address=12373596 | Signature=bool System_Array_EmptyInternalEnumerator_ATTRIBUTES_3D___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCCE5C* method);
- System.Array.EmptyInternalEnumerator<AccelerationEvent>$$MoveNext | Address=12374076 | Signature=bool System_Array_EmptyInternalEnumerator_AccelerationEvent___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCD03C* method);
- System.Array.EmptyInternalEnumerator<AnimatorClipInfo>$$MoveNext | Address=12374528 | Signature=bool System_Array_EmptyInternalEnumerator_AnimatorClipInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCD200* method);
- System.Array.EmptyInternalEnumerator<ArrayMetadata>$$MoveNext | Address=12374968 | Signature=bool System_Array_EmptyInternalEnumerator_ArrayMetadata___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCD3B8* method);
- System.Array.EmptyInternalEnumerator<Bank>$$MoveNext | Address=12375416 | Signature=bool System_Array_EmptyInternalEnumerator_Bank___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCD578* method);
- System.Array.EmptyInternalEnumerator<BatchVisibility>$$MoveNext | Address=12375856 | Signature=bool System_Array_EmptyInternalEnumerator_BatchVisibility___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCD730* method);
- System.Array.EmptyInternalEnumerator<BigInteger>$$MoveNext | Address=12376308 | Signature=bool System_Array_EmptyInternalEnumerator_BigInteger___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCD8F4* method);
- System.Array.EmptyInternalEnumerator<BindBoneData>$$MoveNext | Address=12376756 | Signature=bool System_Array_EmptyInternalEnumerator_BindBoneData___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCDAB4* method);
- System.Array.EmptyInternalEnumerator<BoneWeight>$$MoveNext | Address=12377236 | Signature=bool System_Array_EmptyInternalEnumerator_BoneWeight___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCDC94* method);
- System.Array.EmptyInternalEnumerator<BoneWeight1>$$MoveNext | Address=12377700 | Signature=bool System_Array_EmptyInternalEnumerator_BoneWeight1___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCDE64* method);
- System.Array.EmptyInternalEnumerator<bool>$$MoveNext | Address=12378140 | Signature=bool System_Array_EmptyInternalEnumerator_bool___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCE01C* method);
- System.Array.EmptyInternalEnumerator<Bus>$$MoveNext | Address=12378584 | Signature=bool System_Array_EmptyInternalEnumerator_Bus___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCE1D8* method);
- System.Array.EmptyInternalEnumerator<byte>$$MoveNext | Address=12379024 | Signature=bool System_Array_EmptyInternalEnumerator_byte___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCE390* method);
- System.Array.EmptyInternalEnumerator<ByteEnum>$$MoveNext | Address=12379464 | Signature=bool System_Array_EmptyInternalEnumerator_ByteEnum___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCE548* method);
- System.Array.EmptyInternalEnumerator<CancellationToken>$$MoveNext | Address=12379904 | Signature=bool System_Array_EmptyInternalEnumerator_CancellationToken___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCE700* method);
- System.Array.EmptyInternalEnumerator<CancellationTokenRegistration>$$MoveNext | Address=12380344 | Signature=bool System_Array_EmptyInternalEnumerator_CancellationTokenRegistration___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCE8B8* method);
- System.Array.EmptyInternalEnumerator<char>$$MoveNext | Address=12380820 | Signature=bool System_Array_EmptyInternalEnumerator_char___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCEA94* method);
- System.Array.EmptyInternalEnumerator<CharInfo>$$MoveNext | Address=12381260 | Signature=bool System_Array_EmptyInternalEnumerator_CharInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCEC4C* method);
- System.Array.EmptyInternalEnumerator<CharacterInfo>$$MoveNext | Address=12381700 | Signature=bool System_Array_EmptyInternalEnumerator_CharacterInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCEE04* method);
- System.Array.EmptyInternalEnumerator<Color>$$MoveNext | Address=12382196 | Signature=bool System_Array_EmptyInternalEnumerator_Color___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCEFF4* method);
- System.Array.EmptyInternalEnumerator<Color32>$$MoveNext | Address=12382648 | Signature=bool System_Array_EmptyInternalEnumerator_Color32___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCF1B8* method);
- System.Array.EmptyInternalEnumerator<ColorBlock>$$MoveNext | Address=12383088 | Signature=bool System_Array_EmptyInternalEnumerator_ColorBlock___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCF370* method);
- System.Array.EmptyInternalEnumerator<CombineInstance>$$MoveNext | Address=12383568 | Signature=bool System_Array_EmptyInternalEnumerator_CombineInstance___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCF550* method);
- System.Array.EmptyInternalEnumerator<ContactPoint>$$MoveNext | Address=12384048 | Signature=bool System_Array_EmptyInternalEnumerator_ContactPoint___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCF730* method);
- System.Array.EmptyInternalEnumerator<ContactPoint2D>$$MoveNext | Address=12384528 | Signature=bool System_Array_EmptyInternalEnumerator_ContactPoint2D___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCF910* method);
- System.Array.EmptyInternalEnumerator<ContourVertex>$$MoveNext | Address=12385020 | Signature=bool System_Array_EmptyInternalEnumerator_ContourVertex___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCFAFC* method);
- System.Array.EmptyInternalEnumerator<ControlPoint>$$MoveNext | Address=12385496 | Signature=bool System_Array_EmptyInternalEnumerator_ControlPoint___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCFCD8* method);
- System.Array.EmptyInternalEnumerator<ControlTexBlockInfo>$$MoveNext | Address=12385972 | Signature=bool System_Array_EmptyInternalEnumerator_ControlTexBlockInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BCFEB4* method);
- System.Array.EmptyInternalEnumerator<ControlTexPixelInfo>$$MoveNext | Address=12386412 | Signature=bool System_Array_EmptyInternalEnumerator_ControlTexPixelInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD006C* method);
- System.Array.EmptyInternalEnumerator<CustomAttributeNamedArgument>$$MoveNext | Address=12386864 | Signature=bool System_Array_EmptyInternalEnumerator_CustomAttributeNamedArgument___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD0230* method);
- System.Array.EmptyInternalEnumerator<CustomAttributeTypedArgument>$$MoveNext | Address=12387340 | Signature=bool System_Array_EmptyInternalEnumerator_CustomAttributeTypedArgument___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD040C* method);
- System.Array.EmptyInternalEnumerator<CustomLightmapInfo>$$MoveNext | Address=12387788 | Signature=bool System_Array_EmptyInternalEnumerator_CustomLightmapInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD05CC* method);
- System.Array.EmptyInternalEnumerator<CustomTerrainBlockData>$$MoveNext | Address=12388252 | Signature=bool System_Array_EmptyInternalEnumerator_CustomTerrainBlockData___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD079C* method);
- System.Array.EmptyInternalEnumerator<CustomTerrainGrassAreasData>$$MoveNext | Address=12388732 | Signature=bool System_Array_EmptyInternalEnumerator_CustomTerrainGrassAreasData___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD097C* method);
- System.Array.EmptyInternalEnumerator<CustomTerrainGrassTypes>$$MoveNext | Address=12389212 | Signature=bool System_Array_EmptyInternalEnumerator_CustomTerrainGrassTypes___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD0B5C* method);
- System.Array.EmptyInternalEnumerator<CustomTerrainMaskAreasInfoData>$$MoveNext | Address=12389688 | Signature=bool System_Array_EmptyInternalEnumerator_CustomTerrainMaskAreasInfoData___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD0D38* method);
- System.Array.EmptyInternalEnumerator<CustomTerrainMaskAreasLayersData>$$MoveNext | Address=12390168 | Signature=bool System_Array_EmptyInternalEnumerator_CustomTerrainMaskAreasLayersData___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD0F18* method);
- System.Array.EmptyInternalEnumerator<DVector3>$$MoveNext | Address=12390648 | Signature=bool System_Array_EmptyInternalEnumerator_DVector3___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD10F8* method);
- System.Array.EmptyInternalEnumerator<DateTime>$$MoveNext | Address=12391128 | Signature=bool System_Array_EmptyInternalEnumerator_DateTime___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD12D8* method);
- System.Array.EmptyInternalEnumerator<DateTimeOffset>$$MoveNext | Address=12391568 | Signature=bool System_Array_EmptyInternalEnumerator_DateTimeOffset___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD1490* method);
- System.Array.EmptyInternalEnumerator<Decimal>$$MoveNext | Address=12392016 | Signature=bool System_Array_EmptyInternalEnumerator_Decimal___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD1650* method);
- System.Array.EmptyInternalEnumerator<DeferredTiler>$$MoveNext | Address=12392464 | Signature=bool System_Array_EmptyInternalEnumerator_DeferredTiler___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD1810* method);
- System.Array.EmptyInternalEnumerator<DiagnosticSwitch>$$MoveNext | Address=12392944 | Signature=bool System_Array_EmptyInternalEnumerator_DiagnosticSwitch___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD19F0* method);
- System.Array.EmptyInternalEnumerator<DictionaryEntry>$$MoveNext | Address=12393424 | Signature=bool System_Array_EmptyInternalEnumerator_DictionaryEntry___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD1BD0* method);
- System.Array.EmptyInternalEnumerator<double>$$MoveNext | Address=12393872 | Signature=bool System_Array_EmptyInternalEnumerator_double___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD1D90* method);
- System.Array.EmptyInternalEnumerator<EffectHandle>$$MoveNext | Address=12394312 | Signature=bool System_Array_EmptyInternalEnumerator_EffectHandle___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD1F48* method);
- System.Array.EmptyInternalEnumerator<Ephemeron>$$MoveNext | Address=12394760 | Signature=bool System_Array_EmptyInternalEnumerator_Ephemeron___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD2108* method);
- System.Array.EmptyInternalEnumerator<EventDescription>$$MoveNext | Address=12395208 | Signature=bool System_Array_EmptyInternalEnumerator_EventDescription___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD22C8* method);
- System.Array.EmptyInternalEnumerator<EventInstance>$$MoveNext | Address=12395648 | Signature=bool System_Array_EmptyInternalEnumerator_EventInstance___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD2480* method);
- System.Array.EmptyInternalEnumerator<GCHandle>$$MoveNext | Address=12396088 | Signature=bool System_Array_EmptyInternalEnumerator_GCHandle___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD2638* method);
- System.Array.EmptyInternalEnumerator<GOEBundleInfo>$$MoveNext | Address=12396528 | Signature=bool System_Array_EmptyInternalEnumerator_GOEBundleInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD27F0* method);
- System.Array.EmptyInternalEnumerator<GlyphMarshallingStruct>$$MoveNext | Address=12397004 | Signature=bool System_Array_EmptyInternalEnumerator_GlyphMarshallingStruct___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD29CC* method);
- System.Array.EmptyInternalEnumerator<GlyphPairAdjustmentRecord>$$MoveNext | Address=12397484 | Signature=bool System_Array_EmptyInternalEnumerator_GlyphPairAdjustmentRecord___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD2BAC* method);
- System.Array.EmptyInternalEnumerator<GlyphRect>$$MoveNext | Address=12397964 | Signature=bool System_Array_EmptyInternalEnumerator_GlyphRect___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD2D8C* method);
- System.Array.EmptyInternalEnumerator<GradientAlphaKey>$$MoveNext | Address=12398412 | Signature=bool System_Array_EmptyInternalEnumerator_GradientAlphaKey___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD2F4C* method);
- System.Array.EmptyInternalEnumerator<GradientColorKey>$$MoveNext | Address=12398852 | Signature=bool System_Array_EmptyInternalEnumerator_GradientColorKey___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD3104* method);
- System.Array.EmptyInternalEnumerator<Guid>$$MoveNext | Address=12399332 | Signature=bool System_Array_EmptyInternalEnumerator_Guid___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD32E4* method);
- System.Array.EmptyInternalEnumerator<HeaderVariantInfo>$$MoveNext | Address=12399780 | Signature=bool System_Array_EmptyInternalEnumerator_HeaderVariantInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD34A4* method);
- System.Array.EmptyInternalEnumerator<HighlightState>$$MoveNext | Address=12400228 | Signature=bool System_Array_EmptyInternalEnumerator_HighlightState___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD3664* method);
- System.Array.EmptyInternalEnumerator<HumanBone>$$MoveNext | Address=12400708 | Signature=bool System_Array_EmptyInternalEnumerator_HumanBone___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD3844* method);
- System.Array.EmptyInternalEnumerator<IndexField>$$MoveNext | Address=12401188 | Signature=bool System_Array_EmptyInternalEnumerator_IndexField___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD3A24* method);
- System.Array.EmptyInternalEnumerator<short>$$MoveNext | Address=12401636 | Signature=bool System_Array_EmptyInternalEnumerator_short___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD3BE4* method);
- System.Array.EmptyInternalEnumerator<int>$$MoveNext | Address=12402076 | Signature=bool System_Array_EmptyInternalEnumerator_int___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD3D9C* method);
- System.Array.EmptyInternalEnumerator<Int32Enum>$$MoveNext | Address=12402516 | Signature=bool System_Array_EmptyInternalEnumerator_Int32Enum___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD3F54* method);
- System.Array.EmptyInternalEnumerator<long>$$MoveNext | Address=12402956 | Signature=bool System_Array_EmptyInternalEnumerator_long___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD410C* method);
- System.Array.EmptyInternalEnumerator<Int64Enum>$$MoveNext | Address=12403396 | Signature=bool System_Array_EmptyInternalEnumerator_Int64Enum___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD42C4* method);
- System.Array.EmptyInternalEnumerator<IntPtr>$$MoveNext | Address=12403836 | Signature=bool System_Array_EmptyInternalEnumerator_IntPtr___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD447C* method);
- System.Array.EmptyInternalEnumerator<InternalCodePageDataItem>$$MoveNext | Address=12404276 | Signature=bool System_Array_EmptyInternalEnumerator_InternalCodePageDataItem___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD4634* method);
- System.Array.EmptyInternalEnumerator<InternalEncodingDataItem>$$MoveNext | Address=12404724 | Signature=bool System_Array_EmptyInternalEnumerator_InternalEncodingDataItem___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD47F4* method);
- System.Array.EmptyInternalEnumerator<InterpretedFrameInfo>$$MoveNext | Address=12405172 | Signature=bool System_Array_EmptyInternalEnumerator_InterpretedFrameInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD49B4* method);
- System.Array.EmptyInternalEnumerator<IntervalTreeNode>$$MoveNext | Address=12405620 | Signature=bool System_Array_EmptyInternalEnumerator_IntervalTreeNode___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD4B74* method);
- System.Array.EmptyInternalEnumerator<ItemDesc>$$MoveNext | Address=12406096 | Signature=bool System_Array_EmptyInternalEnumerator_ItemDesc___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD4D50* method);
- System.Array.EmptyInternalEnumerator<ItemTypeDesc>$$MoveNext | Address=12406544 | Signature=bool System_Array_EmptyInternalEnumerator_ItemTypeDesc___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD4F10* method);
- System.Array.EmptyInternalEnumerator<JobHandle>$$MoveNext | Address=12407020 | Signature=bool System_Array_EmptyInternalEnumerator_JobHandle___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD50EC* method);
- System.Array.EmptyInternalEnumerator<JsonPosition>$$MoveNext | Address=12407468 | Signature=bool System_Array_EmptyInternalEnumerator_JsonPosition___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD52AC* method);
- System.Array.EmptyInternalEnumerator<Keyframe>$$MoveNext | Address=12407944 | Signature=bool System_Array_EmptyInternalEnumerator_Keyframe___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD5488* method);
- System.Array.EmptyInternalEnumerator<LayerMask>$$MoveNext | Address=12408424 | Signature=bool System_Array_EmptyInternalEnumerator_LayerMask___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD5668* method);
- System.Array.EmptyInternalEnumerator<Light2DBlendStyle>$$MoveNext | Address=12408864 | Signature=bool System_Array_EmptyInternalEnumerator_Light2DBlendStyle___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD5820* method);
- System.Array.EmptyInternalEnumerator<LightDataGI>$$MoveNext | Address=12409344 | Signature=bool System_Array_EmptyInternalEnumerator_LightDataGI___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD5A00* method);
- System.Array.EmptyInternalEnumerator<LocalDefinition>$$MoveNext | Address=12409824 | Signature=bool System_Array_EmptyInternalEnumerator_LocalDefinition___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD5BE0* method);
- System.Array.EmptyInternalEnumerator<MaterialReference>$$MoveNext | Address=12410272 | Signature=bool System_Array_EmptyInternalEnumerator_MaterialReference___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD5DA0* method);
- System.Array.EmptyInternalEnumerator<Matrix4x4>$$MoveNext | Address=12410764 | Signature=bool System_Array_EmptyInternalEnumerator_Matrix4x4___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD5F8C* method);
- System.Array.EmptyInternalEnumerator<Navigation>$$MoveNext | Address=12411244 | Signature=bool System_Array_EmptyInternalEnumerator_Navigation___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD616C* method);
- System.Array.EmptyInternalEnumerator<NodeInfo>$$MoveNext | Address=12411720 | Signature=bool System_Array_EmptyInternalEnumerator_NodeInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD6348* method);
- System.Array.EmptyInternalEnumerator<object>$$MoveNext | Address=12412184 | Signature=bool System_Array_EmptyInternalEnumerator_object___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD6518* method);
- System.Array.EmptyInternalEnumerator<ObjectMetadata>$$MoveNext | Address=12412560 | Signature=bool System_Array_EmptyInternalEnumerator_ObjectMetadata___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD6690* method);
- System.Array.EmptyInternalEnumerator<PARAMETER_DESCRIPTION>$$MoveNext | Address=12413036 | Signature=bool System_Array_EmptyInternalEnumerator_PARAMETER_DESCRIPTION___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD686C* method);
- System.Array.EmptyInternalEnumerator<PARAMETER_ID>$$MoveNext | Address=12413512 | Signature=bool System_Array_EmptyInternalEnumerator_PARAMETER_ID___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD6A48* method);
- System.Array.EmptyInternalEnumerator<PSStartSize>$$MoveNext | Address=12413952 | Signature=bool System_Array_EmptyInternalEnumerator_PSStartSize___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD6C00* method);
- System.Array.EmptyInternalEnumerator<ParameterModifier>$$MoveNext | Address=12414400 | Signature=bool System_Array_EmptyInternalEnumerator_ParameterModifier___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD6DC0* method);
- System.Array.EmptyInternalEnumerator<Plane>$$MoveNext | Address=12414840 | Signature=bool System_Array_EmptyInternalEnumerator_Plane___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD6F78* method);
- System.Array.EmptyInternalEnumerator<Playable>$$MoveNext | Address=12415292 | Signature=bool System_Array_EmptyInternalEnumerator_Playable___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD713C* method);
- System.Array.EmptyInternalEnumerator<PlayableBinding>$$MoveNext | Address=12415740 | Signature=bool System_Array_EmptyInternalEnumerator_PlayableBinding___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD72FC* method);
- System.Array.EmptyInternalEnumerator<PlayerLoopSystem>$$MoveNext | Address=12416204 | Signature=bool System_Array_EmptyInternalEnumerator_PlayerLoopSystem___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD74CC* method);
- System.Array.EmptyInternalEnumerator<PositionTangentVertex>$$MoveNext | Address=12416680 | Signature=bool System_Array_EmptyInternalEnumerator_PositionTangentVertex___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD76A8* method);
- System.Array.EmptyInternalEnumerator<PositionVertex>$$MoveNext | Address=12417160 | Signature=bool System_Array_EmptyInternalEnumerator_PositionVertex___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD7888* method);
- System.Array.EmptyInternalEnumerator<PreTile>$$MoveNext | Address=12417612 | Signature=bool System_Array_EmptyInternalEnumerator_PreTile___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD7A4C* method);
- System.Array.EmptyInternalEnumerator<PropertyMetadata>$$MoveNext | Address=12418092 | Signature=bool System_Array_EmptyInternalEnumerator_PropertyMetadata___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD7C2C* method);
- System.Array.EmptyInternalEnumerator<QDataEffect>$$MoveNext | Address=12418568 | Signature=bool System_Array_EmptyInternalEnumerator_QDataEffect___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD7E08* method);
- System.Array.EmptyInternalEnumerator<QDataGrass>$$MoveNext | Address=12419020 | Signature=bool System_Array_EmptyInternalEnumerator_QDataGrass___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD7FCC* method);
- System.Array.EmptyInternalEnumerator<QDataPostEffect>$$MoveNext | Address=12419460 | Signature=bool System_Array_EmptyInternalEnumerator_QDataPostEffect___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD8184* method);
- System.Array.EmptyInternalEnumerator<QDataRenderQuality>$$MoveNext | Address=12419900 | Signature=bool System_Array_EmptyInternalEnumerator_QDataRenderQuality___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD833C* method);
- System.Array.EmptyInternalEnumerator<QDataResolution>$$MoveNext | Address=12420340 | Signature=bool System_Array_EmptyInternalEnumerator_QDataResolution___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD84F4* method);
- System.Array.EmptyInternalEnumerator<QDataScene>$$MoveNext | Address=12420788 | Signature=bool System_Array_EmptyInternalEnumerator_QDataScene___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD86B4* method);
- System.Array.EmptyInternalEnumerator<QDataShadow>$$MoveNext | Address=12421236 | Signature=bool System_Array_EmptyInternalEnumerator_QDataShadow___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD8874* method);
- System.Array.EmptyInternalEnumerator<QDataTexture>$$MoveNext | Address=12421712 | Signature=bool System_Array_EmptyInternalEnumerator_QDataTexture___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD8A50* method);
- System.Array.EmptyInternalEnumerator<Quaternion>$$MoveNext | Address=12422160 | Signature=bool System_Array_EmptyInternalEnumerator_Quaternion___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD8C10* method);
- System.Array.EmptyInternalEnumerator<QueuedDebugLogEntry>$$MoveNext | Address=12422612 | Signature=bool System_Array_EmptyInternalEnumerator_QueuedDebugLogEntry___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD8DD4* method);
- System.Array.EmptyInternalEnumerator<RangePositionInfo>$$MoveNext | Address=12423088 | Signature=bool System_Array_EmptyInternalEnumerator_RangePositionInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD8FB0* method);
- System.Array.EmptyInternalEnumerator<RaycastHit>$$MoveNext | Address=12423536 | Signature=bool System_Array_EmptyInternalEnumerator_RaycastHit___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD9170* method);
- System.Array.EmptyInternalEnumerator<RaycastHit2D>$$MoveNext | Address=12424016 | Signature=bool System_Array_EmptyInternalEnumerator_RaycastHit2D___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD9350* method);
- System.Array.EmptyInternalEnumerator<RaycastResult>$$MoveNext | Address=12424496 | Signature=bool System_Array_EmptyInternalEnumerator_RaycastResult___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD9530* method);
- System.Array.EmptyInternalEnumerator<Rect>$$MoveNext | Address=12424976 | Signature=bool System_Array_EmptyInternalEnumerator_Rect___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD9710* method);
- System.Array.EmptyInternalEnumerator<ReferencePoolInfo>$$MoveNext | Address=12425428 | Signature=bool System_Array_EmptyInternalEnumerator_ReferencePoolInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD98D4* method);
- System.Array.EmptyInternalEnumerator<ReflectionProbeBlendInfo>$$MoveNext | Address=12425892 | Signature=bool System_Array_EmptyInternalEnumerator_ReflectionProbeBlendInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD9AA4* method);
- System.Array.EmptyInternalEnumerator<RenderBuffer>$$MoveNext | Address=12426340 | Signature=bool System_Array_EmptyInternalEnumerator_RenderBuffer___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD9C64* method);
- System.Array.EmptyInternalEnumerator<RenderStateBlock>$$MoveNext | Address=12426788 | Signature=bool System_Array_EmptyInternalEnumerator_RenderStateBlock___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BD9E24* method);
- System.Array.EmptyInternalEnumerator<RenderTargetHandle>$$MoveNext | Address=12427268 | Signature=bool System_Array_EmptyInternalEnumerator_RenderTargetHandle___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDA004* method);
- System.Array.EmptyInternalEnumerator<RenderTargetIdentifier>$$MoveNext | Address=12427748 | Signature=bool System_Array_EmptyInternalEnumerator_RenderTargetIdentifier___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDA1E4* method);
- System.Array.EmptyInternalEnumerator<RendererListHandle>$$MoveNext | Address=12428224 | Signature=bool System_Array_EmptyInternalEnumerator_RendererListHandle___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDA3C0* method);
- System.Array.EmptyInternalEnumerator<Resolution>$$MoveNext | Address=12428664 | Signature=bool System_Array_EmptyInternalEnumerator_Resolution___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDA578* method);
- System.Array.EmptyInternalEnumerator<ResourceHandle>$$MoveNext | Address=12429116 | Signature=bool System_Array_EmptyInternalEnumerator_ResourceHandle___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDA73C* method);
- System.Array.EmptyInternalEnumerator<ResourceLocator>$$MoveNext | Address=12429556 | Signature=bool System_Array_EmptyInternalEnumerator_ResourceLocator___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDA8F4* method);
- System.Array.EmptyInternalEnumerator<RichTextTagAttribute>$$MoveNext | Address=12430004 | Signature=bool System_Array_EmptyInternalEnumerator_RichTextTagAttribute___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDAAB4* method);
- System.Array.EmptyInternalEnumerator<RuntimeLabel>$$MoveNext | Address=12430480 | Signature=bool System_Array_EmptyInternalEnumerator_RuntimeLabel___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDAC90* method);
- System.Array.EmptyInternalEnumerator<RuntimeTypeHandle>$$MoveNext | Address=12430932 | Signature=bool System_Array_EmptyInternalEnumerator_RuntimeTypeHandle___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDAE54* method);
- System.Array.EmptyInternalEnumerator<sbyte>$$MoveNext | Address=12431372 | Signature=bool System_Array_EmptyInternalEnumerator_sbyte___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDB00C* method);
- System.Array.EmptyInternalEnumerator<SQLiteTypeNames>$$MoveNext | Address=12431812 | Signature=bool System_Array_EmptyInternalEnumerator_SQLiteTypeNames___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDB1C4* method);
- System.Array.EmptyInternalEnumerator<Scene>$$MoveNext | Address=12432260 | Signature=bool System_Array_EmptyInternalEnumerator_Scene___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDB384* method);
- System.Array.EmptyInternalEnumerator<SerializationNode>$$MoveNext | Address=12432700 | Signature=bool System_Array_EmptyInternalEnumerator_SerializationNode___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDB53C* method);
- System.Array.EmptyInternalEnumerator<ShaderKeyword>$$MoveNext | Address=12433176 | Signature=bool System_Array_EmptyInternalEnumerator_ShaderKeyword___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDB718* method);
- System.Array.EmptyInternalEnumerator<ShaderTagId>$$MoveNext | Address=12433616 | Signature=bool System_Array_EmptyInternalEnumerator_ShaderTagId___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDB8D0* method);
- System.Array.EmptyInternalEnumerator<ShadowSliceData>$$MoveNext | Address=12434056 | Signature=bool System_Array_EmptyInternalEnumerator_ShadowSliceData___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDBA88* method);
- System.Array.EmptyInternalEnumerator<float>$$MoveNext | Address=12434536 | Signature=bool System_Array_EmptyInternalEnumerator_float___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDBC68* method);
- System.Array.EmptyInternalEnumerator<SkeletonBone>$$MoveNext | Address=12434976 | Signature=bool System_Array_EmptyInternalEnumerator_SkeletonBone___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDBE20* method);
- System.Array.EmptyInternalEnumerator<SortingLayer>$$MoveNext | Address=12435468 | Signature=bool System_Array_EmptyInternalEnumerator_SortingLayer___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDC00C* method);
- System.Array.EmptyInternalEnumerator<SphericalHarmonicsL2>$$MoveNext | Address=12435908 | Signature=bool System_Array_EmptyInternalEnumerator_SphericalHarmonicsL2___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDC1C4* method);
- System.Array.EmptyInternalEnumerator<SpriteBone>$$MoveNext | Address=12436388 | Signature=bool System_Array_EmptyInternalEnumerator_SpriteBone___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDC3A4* method);
- System.Array.EmptyInternalEnumerator<SpriteState>$$MoveNext | Address=12436868 | Signature=bool System_Array_EmptyInternalEnumerator_SpriteState___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDC584* method);
- System.Array.EmptyInternalEnumerator<SqlBinary>$$MoveNext | Address=12437332 | Signature=bool System_Array_EmptyInternalEnumerator_SqlBinary___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDC754* method);
- System.Array.EmptyInternalEnumerator<SqlBoolean>$$MoveNext | Address=12437772 | Signature=bool System_Array_EmptyInternalEnumerator_SqlBoolean___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDC90C* method);
- System.Array.EmptyInternalEnumerator<SqlByte>$$MoveNext | Address=12438212 | Signature=bool System_Array_EmptyInternalEnumerator_SqlByte___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDCAC4* method);
- System.Array.EmptyInternalEnumerator<SqlDateTime>$$MoveNext | Address=12438652 | Signature=bool System_Array_EmptyInternalEnumerator_SqlDateTime___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDCC7C* method);
- System.Array.EmptyInternalEnumerator<SqlDecimal>$$MoveNext | Address=12439104 | Signature=bool System_Array_EmptyInternalEnumerator_SqlDecimal___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDCE40* method);
- System.Array.EmptyInternalEnumerator<SqlDouble>$$MoveNext | Address=12439584 | Signature=bool System_Array_EmptyInternalEnumerator_SqlDouble___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDD020* method);
- System.Array.EmptyInternalEnumerator<SqlGuid>$$MoveNext | Address=12440032 | Signature=bool System_Array_EmptyInternalEnumerator_SqlGuid___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDD1E0* method);
- System.Array.EmptyInternalEnumerator<SqlInt16>$$MoveNext | Address=12440472 | Signature=bool System_Array_EmptyInternalEnumerator_SqlInt16___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDD398* method);
- System.Array.EmptyInternalEnumerator<SqlInt32>$$MoveNext | Address=12440912 | Signature=bool System_Array_EmptyInternalEnumerator_SqlInt32___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDD550* method);
- System.Array.EmptyInternalEnumerator<SqlInt64>$$MoveNext | Address=12441352 | Signature=bool System_Array_EmptyInternalEnumerator_SqlInt64___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDD708* method);
- System.Array.EmptyInternalEnumerator<SqlMoney>$$MoveNext | Address=12441800 | Signature=bool System_Array_EmptyInternalEnumerator_SqlMoney___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDD8C8* method);
- System.Array.EmptyInternalEnumerator<SqlSingle>$$MoveNext | Address=12442248 | Signature=bool System_Array_EmptyInternalEnumerator_SqlSingle___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDDA88* method);
- System.Array.EmptyInternalEnumerator<SqlString>$$MoveNext | Address=12442688 | Signature=bool System_Array_EmptyInternalEnumerator_SqlString___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDDC40* method);
- System.Array.EmptyInternalEnumerator<SubMeshDescriptor>$$MoveNext | Address=12443152 | Signature=bool System_Array_EmptyInternalEnumerator_SubMeshDescriptor___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDDE10* method);
- System.Array.EmptyInternalEnumerator<TMP_CharacterInfo>$$MoveNext | Address=12443632 | Signature=bool System_Array_EmptyInternalEnumerator_TMP_CharacterInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDDFF0* method);
- System.Array.EmptyInternalEnumerator<TMP_FontWeightPair>$$MoveNext | Address=12444112 | Signature=bool System_Array_EmptyInternalEnumerator_TMP_FontWeightPair___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDE1D0* method);
- System.Array.EmptyInternalEnumerator<TMP_LineInfo>$$MoveNext | Address=12444560 | Signature=bool System_Array_EmptyInternalEnumerator_TMP_LineInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDE390* method);
- System.Array.EmptyInternalEnumerator<TMP_LinkInfo>$$MoveNext | Address=12445040 | Signature=bool System_Array_EmptyInternalEnumerator_TMP_LinkInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDE570* method);
- System.Array.EmptyInternalEnumerator<TMP_MeshInfo>$$MoveNext | Address=12445516 | Signature=bool System_Array_EmptyInternalEnumerator_TMP_MeshInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDE74C* method);
- System.Array.EmptyInternalEnumerator<TMP_PageInfo>$$MoveNext | Address=12445996 | Signature=bool System_Array_EmptyInternalEnumerator_TMP_PageInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDE92C* method);
- System.Array.EmptyInternalEnumerator<TMP_WordInfo>$$MoveNext | Address=12446476 | Signature=bool System_Array_EmptyInternalEnumerator_TMP_WordInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDEB0C* method);
- System.Array.EmptyInternalEnumerator<TextureHandle>$$MoveNext | Address=12446952 | Signature=bool System_Array_EmptyInternalEnumerator_TextureHandle___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDECE8* method);
- System.Array.EmptyInternalEnumerator<TimeSpan>$$MoveNext | Address=12447392 | Signature=bool System_Array_EmptyInternalEnumerator_TimeSpan___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDEEA0* method);
- System.Array.EmptyInternalEnumerator<Touch>$$MoveNext | Address=12447832 | Signature=bool System_Array_EmptyInternalEnumerator_Touch___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDF058* method);
- System.Array.EmptyInternalEnumerator<UICharInfo>$$MoveNext | Address=12448312 | Signature=bool System_Array_EmptyInternalEnumerator_UICharInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDF238* method);
- System.Array.EmptyInternalEnumerator<UILineInfo>$$MoveNext | Address=12448764 | Signature=bool System_Array_EmptyInternalEnumerator_UILineInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDF3FC* method);
- System.Array.EmptyInternalEnumerator<UIVertex>$$MoveNext | Address=12449212 | Signature=bool System_Array_EmptyInternalEnumerator_UIVertex___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDF5BC* method);
- System.Array.EmptyInternalEnumerator<ushort>$$MoveNext | Address=12449692 | Signature=bool System_Array_EmptyInternalEnumerator_ushort___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDF79C* method);
- System.Array.EmptyInternalEnumerator<UInt16Enum>$$MoveNext | Address=12450132 | Signature=bool System_Array_EmptyInternalEnumerator_UInt16Enum___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDF954* method);
- System.Array.EmptyInternalEnumerator<uint>$$MoveNext | Address=12450572 | Signature=bool System_Array_EmptyInternalEnumerator_uint___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDFB0C* method);
- System.Array.EmptyInternalEnumerator<UInt32Enum>$$MoveNext | Address=12451012 | Signature=bool System_Array_EmptyInternalEnumerator_UInt32Enum___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDFCC4* method);
- System.Array.EmptyInternalEnumerator<ulong>$$MoveNext | Address=12451452 | Signature=bool System_Array_EmptyInternalEnumerator_ulong___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BDFE7C* method);
- System.Array.EmptyInternalEnumerator<VCA>$$MoveNext | Address=12451892 | Signature=bool System_Array_EmptyInternalEnumerator_VCA___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE0034* method);
- System.Array.EmptyInternalEnumerator<VECTOR>$$MoveNext | Address=12452332 | Signature=bool System_Array_EmptyInternalEnumerator_VECTOR___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE01EC* method);
- System.Array.EmptyInternalEnumerator<Vector2>$$MoveNext | Address=12452784 | Signature=bool System_Array_EmptyInternalEnumerator_Vector2___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE03B0* method);
- System.Array.EmptyInternalEnumerator<Vector2Int>$$MoveNext | Address=12453224 | Signature=bool System_Array_EmptyInternalEnumerator_Vector2Int___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE0568* method);
- System.Array.EmptyInternalEnumerator<Vector3>$$MoveNext | Address=12453664 | Signature=bool System_Array_EmptyInternalEnumerator_Vector3___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE0720* method);
- System.Array.EmptyInternalEnumerator<Vector3D>$$MoveNext | Address=12454116 | Signature=bool System_Array_EmptyInternalEnumerator_Vector3D___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE08E4* method);
- System.Array.EmptyInternalEnumerator<Vector4>$$MoveNext | Address=12454580 | Signature=bool System_Array_EmptyInternalEnumerator_Vector4___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE0AB4* method);
- System.Array.EmptyInternalEnumerator<VertexAttributeDescriptor>$$MoveNext | Address=12455032 | Signature=bool System_Array_EmptyInternalEnumerator_VertexAttributeDescriptor___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE0C78* method);
- System.Array.EmptyInternalEnumerator<VisibleLight>$$MoveNext | Address=12455480 | Signature=bool System_Array_EmptyInternalEnumerator_VisibleLight___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE0E38* method);
- System.Array.EmptyInternalEnumerator<Win32_IP_ADAPTER_ADDRESSES>$$MoveNext | Address=12455960 | Signature=bool System_Array_EmptyInternalEnumerator_Win32_IP_ADAPTER_ADDRESSES___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE1018* method);
- System.Array.EmptyInternalEnumerator<WordWrapState>$$MoveNext | Address=12456440 | Signature=bool System_Array_EmptyInternalEnumerator_WordWrapState___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE11F8* method);
- System.Array.EmptyInternalEnumerator<X509ChainStatus>$$MoveNext | Address=12456920 | Signature=bool System_Array_EmptyInternalEnumerator_X509ChainStatus___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE13D8* method);
- System.Array.EmptyInternalEnumerator<XPathNode>$$MoveNext | Address=12457368 | Signature=bool System_Array_EmptyInternalEnumerator_XPathNode___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE1598* method);
- System.Array.EmptyInternalEnumerator<XPathNodeRef>$$MoveNext | Address=12457832 | Signature=bool System_Array_EmptyInternalEnumerator_XPathNodeRef___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE1768* method);
- System.Array.EmptyInternalEnumerator<XRView>$$MoveNext | Address=12458280 | Signature=bool System_Array_EmptyInternalEnumerator_XRView___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE1928* method);
- System.Array.EmptyInternalEnumerator<float3>$$MoveNext | Address=12458760 | Signature=bool System_Array_EmptyInternalEnumerator_float3___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE1B08* method);
- System.Array.EmptyInternalEnumerator<float4>$$MoveNext | Address=12459212 | Signature=bool System_Array_EmptyInternalEnumerator_float4___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE1CCC* method);
- System.Array.EmptyInternalEnumerator<float4x4>$$MoveNext | Address=12459664 | Signature=bool System_Array_EmptyInternalEnumerator_float4x4___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE1E90* method);
- System.Array.EmptyInternalEnumerator<jvalue>$$MoveNext | Address=12460144 | Signature=bool System_Array_EmptyInternalEnumerator_jvalue___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE2070* method);
- System.Array.EmptyInternalEnumerator<myPropInfo>$$MoveNext | Address=12460584 | Signature=bool System_Array_EmptyInternalEnumerator_myPropInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE2228* method);
- System.Array.EmptyInternalEnumerator<uint4>$$MoveNext | Address=12461064 | Signature=bool System_Array_EmptyInternalEnumerator_uint4___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE2408* method);
- System.Array.EmptyInternalEnumerator<AnimationOutputWeightProcessor.WeightInfo>$$MoveNext | Address=12461512 | Signature=bool System_Array_EmptyInternalEnumerator_AnimationOutputWeightProcessor_WeightInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE25C8* method);
- System.Array.EmptyInternalEnumerator<AssetRecordManager.RecordData>$$MoveNext | Address=12461988 | Signature=bool System_Array_EmptyInternalEnumerator_AssetRecordManager_RecordData___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE27A4* method);
- System.Array.EmptyInternalEnumerator<AttributeCollection.AttributeEntry>$$MoveNext | Address=12462436 | Signature=bool System_Array_EmptyInternalEnumerator_AttributeCollection_AttributeEntry___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE2964* method);
- System.Array.EmptyInternalEnumerator<AutoExposureRenderer.RendererData>$$MoveNext | Address=12462884 | Signature=bool System_Array_EmptyInternalEnumerator_AutoExposureRenderer_RendererData___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE2B24* method);
- System.Array.EmptyInternalEnumerator<BeforeRenderHelper.OrderBlock>$$MoveNext | Address=12463332 | Signature=bool System_Array_EmptyInternalEnumerator_BeforeRenderHelper_OrderBlock___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE2CE4* method);
- System.Array.EmptyInternalEnumerator<Camera.RenderRequest>$$MoveNext | Address=12463780 | Signature=bool System_Array_EmptyInternalEnumerator_Camera_RenderRequest___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE2EA4* method);
- System.Array.EmptyInternalEnumerator<CameraState.CustomBlendable>$$MoveNext | Address=12464256 | Signature=bool System_Array_EmptyInternalEnumerator_CameraState_CustomBlendable___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE3080* method);
- System.Array.EmptyInternalEnumerator<CharMakeUpCtrl.MakeUpData>$$MoveNext | Address=12464704 | Signature=bool System_Array_EmptyInternalEnumerator_CharMakeUpCtrl_MakeUpData___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE3240* method);
- System.Array.EmptyInternalEnumerator<CharMakeUpCtrl.MakeUpTypePropIDs>$$MoveNext | Address=12465184 | Signature=bool System_Array_EmptyInternalEnumerator_CharMakeUpCtrl_MakeUpTypePropIDs___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE3420* method);
- System.Array.EmptyInternalEnumerator<CinemachineBlendListCamera.Instruction>$$MoveNext | Address=12465660 | Signature=bool System_Array_EmptyInternalEnumerator_CinemachineBlendListCamera_Instruction___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE35FC* method);
- System.Array.EmptyInternalEnumerator<CinemachineBlenderSettings.CustomBlend>$$MoveNext | Address=12466124 | Signature=bool System_Array_EmptyInternalEnumerator_CinemachineBlenderSettings_CustomBlend___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE37CC* method);
- System.Array.EmptyInternalEnumerator<CinemachineClearShot.Pair>$$MoveNext | Address=12466588 | Signature=bool System_Array_EmptyInternalEnumerator_CinemachineClearShot_Pair___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE399C* method);
- System.Array.EmptyInternalEnumerator<CinemachineFreeLook.Orbit>$$MoveNext | Address=12467028 | Signature=bool System_Array_EmptyInternalEnumerator_CinemachineFreeLook_Orbit___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE3B54* method);
- System.Array.EmptyInternalEnumerator<CinemachinePath.Waypoint>$$MoveNext | Address=12467468 | Signature=bool System_Array_EmptyInternalEnumerator_CinemachinePath_Waypoint___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE3D0C* method);
- System.Array.EmptyInternalEnumerator<CinemachineSmoothPath.Waypoint>$$MoveNext | Address=12467948 | Signature=bool System_Array_EmptyInternalEnumerator_CinemachineSmoothPath_Waypoint___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE3EEC* method);
- System.Array.EmptyInternalEnumerator<CinemachineStateDrivenCamera.HashPair>$$MoveNext | Address=12468400 | Signature=bool System_Array_EmptyInternalEnumerator_CinemachineStateDrivenCamera_HashPair___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE40B0* method);
- System.Array.EmptyInternalEnumerator<CinemachineStateDrivenCamera.Instruction>$$MoveNext | Address=12468840 | Signature=bool System_Array_EmptyInternalEnumerator_CinemachineStateDrivenCamera_Instruction___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE4268* method);
- System.Array.EmptyInternalEnumerator<CinemachineStateDrivenCamera.ParentHash>$$MoveNext | Address=12469316 | Signature=bool System_Array_EmptyInternalEnumerator_CinemachineStateDrivenCamera_ParentHash___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE4444* method);
- System.Array.EmptyInternalEnumerator<CinemachineTargetGroup.Target>$$MoveNext | Address=12469756 | Signature=bool System_Array_EmptyInternalEnumerator_CinemachineTargetGroup_Target___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE45FC* method);
- System.Array.EmptyInternalEnumerator<CodePointIndexer.TableRange>$$MoveNext | Address=12470204 | Signature=bool System_Array_EmptyInternalEnumerator_CodePointIndexer_TableRange___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE47BC* method);
- System.Array.EmptyInternalEnumerator<CookieTokenizer.RecognizedAttribute>$$MoveNext | Address=12470684 | Signature=bool System_Array_EmptyInternalEnumerator_CookieTokenizer_RecognizedAttribute___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE499C* method);
- System.Array.EmptyInternalEnumerator<CurveMeshBuilder.CurveSegment2D>$$MoveNext | Address=12471132 | Signature=bool System_Array_EmptyInternalEnumerator_CurveMeshBuilder_CurveSegment2D___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE4B5C* method);
- System.Array.EmptyInternalEnumerator<D.LogInfo>$$MoveNext | Address=12471584 | Signature=bool System_Array_EmptyInternalEnumerator_D_LogInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE4D20* method);
- System.Array.EmptyInternalEnumerator<DataError.ColumnError>$$MoveNext | Address=12472032 | Signature=bool System_Array_EmptyInternalEnumerator_DataError_ColumnError___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE4EE0* method);
- System.Array.EmptyInternalEnumerator<DeepReflection.PathStep>$$MoveNext | Address=12472480 | Signature=bool System_Array_EmptyInternalEnumerator_DeepReflection_PathStep___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE50A0* method);
- System.Array.EmptyInternalEnumerator<DeferredLights.DrawCall>$$MoveNext | Address=12472956 | Signature=bool System_Array_EmptyInternalEnumerator_DeferredLights_DrawCall___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE527C* method);
- System.Array.EmptyInternalEnumerator<DeferredShaderData.ComputeBufferInfo>$$MoveNext | Address=12473436 | Signature=bool System_Array_EmptyInternalEnumerator_DeferredShaderData_ComputeBufferInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE545C* method);
- System.Array.EmptyInternalEnumerator<DeferredTiler.PrePunctualLight>$$MoveNext | Address=12473876 | Signature=bool System_Array_EmptyInternalEnumerator_DeferredTiler_PrePunctualLight___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE5614* method);
- System.Array.EmptyInternalEnumerator<ExpressionParser.ReservedWords>$$MoveNext | Address=12474340 | Signature=bool System_Array_EmptyInternalEnumerator_ExpressionParser_ReservedWords___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE57E4* method);
- System.Array.EmptyInternalEnumerator<ExtensionRegistry.ExtensionIntPair>$$MoveNext | Address=12474788 | Signature=bool System_Array_EmptyInternalEnumerator_ExtensionRegistry_ExtensionIntPair___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE59A4* method);
- System.Array.EmptyInternalEnumerator<FastDepthOfFieldRenderer.LayerDef>$$MoveNext | Address=12475236 | Signature=bool System_Array_EmptyInternalEnumerator_FastDepthOfFieldRenderer_LayerDef___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE5B64* method);
- System.Array.EmptyInternalEnumerator<FormatterLocator.FormatterInfo>$$MoveNext | Address=12475716 | Signature=bool System_Array_EmptyInternalEnumerator_FormatterLocator_FormatterInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE5D44* method);
- System.Array.EmptyInternalEnumerator<FormatterLocator.FormatterLocatorInfo>$$MoveNext | Address=12476192 | Signature=bool System_Array_EmptyInternalEnumerator_FormatterLocator_FormatterLocatorInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE5F20* method);
- System.Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$MoveNext | Address=12476640 | Signature=bool System_Array_EmptyInternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE60E0* method);
- System.Array.EmptyInternalEnumerator<GameClientLog.LogInfo>$$MoveNext | Address=12477120 | Signature=bool System_Array_EmptyInternalEnumerator_GameClientLog_LogInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE62C0* method);
- System.Array.EmptyInternalEnumerator<Hashtable.bucket>$$MoveNext | Address=12477596 | Signature=bool System_Array_EmptyInternalEnumerator_Hashtable_bucket___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE649C* method);
- System.Array.EmptyInternalEnumerator<HeadingTracker.Item>$$MoveNext | Address=12478072 | Signature=bool System_Array_EmptyInternalEnumerator_HeadingTracker_Item___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE6678* method);
- System.Array.EmptyInternalEnumerator<LightUtility.ParametricLightMeshVertex>$$MoveNext | Address=12478552 | Signature=bool System_Array_EmptyInternalEnumerator_LightUtility_ParametricLightMeshVertex___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE6858* method);
- System.Array.EmptyInternalEnumerator<LightUtility.SpriteLightMeshVertex>$$MoveNext | Address=12479032 | Signature=bool System_Array_EmptyInternalEnumerator_LightUtility_SpriteLightMeshVertex___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE6A38* method);
- System.Array.EmptyInternalEnumerator<LodDisUpdater.HandleData>$$MoveNext | Address=12479512 | Signature=bool System_Array_EmptyInternalEnumerator_LodDisUpdater_HandleData___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE6C18* method);
- System.Array.EmptyInternalEnumerator<LodDisUpdater.Lod>$$MoveNext | Address=12479960 | Signature=bool System_Array_EmptyInternalEnumerator_LodDisUpdater_Lod___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE6DD8* method);
- System.Array.EmptyInternalEnumerator<LodDisUpdater.LodCheckResult>$$MoveNext | Address=12480436 | Signature=bool System_Array_EmptyInternalEnumerator_LodDisUpdater_LodCheckResult___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE6FB4* method);
- System.Array.EmptyInternalEnumerator<LodGroupBase.LodLevel>$$MoveNext | Address=12480876 | Signature=bool System_Array_EmptyInternalEnumerator_LodGroupBase_LodLevel___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE716C* method);
- System.Array.EmptyInternalEnumerator<LodGroupBase.LodObj>$$MoveNext | Address=12481352 | Signature=bool System_Array_EmptyInternalEnumerator_LodGroupBase_LodObj___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE7348* method);
- System.Array.EmptyInternalEnumerator<LookAtController.LookLimitedData>$$MoveNext | Address=12481828 | Signature=bool System_Array_EmptyInternalEnumerator_LookAtController_LookLimitedData___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE7524* method);
- System.Array.EmptyInternalEnumerator<NoiseSettings.TransformNoiseParams>$$MoveNext | Address=12482304 | Signature=bool System_Array_EmptyInternalEnumerator_NoiseSettings_TransformNoiseParams___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE7700* method);
- System.Array.EmptyInternalEnumerator<OptData3D8Bit.LayerBuf>$$MoveNext | Address=12482784 | Signature=bool System_Array_EmptyInternalEnumerator_OptData3D8Bit_LayerBuf___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE78E0* method);
- System.Array.EmptyInternalEnumerator<ParameterizedStrings.FormatParam>$$MoveNext | Address=12483248 | Signature=bool System_Array_EmptyInternalEnumerator_ParameterizedStrings_FormatParam___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE7AB0* method);
- System.Array.EmptyInternalEnumerator<ParticleSystem.Particle>$$MoveNext | Address=12483696 | Signature=bool System_Array_EmptyInternalEnumerator_ParticleSystem_Particle___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE7C70* method);
- System.Array.EmptyInternalEnumerator<RegexCharClass.LowerCaseMapping>$$MoveNext | Address=12484176 | Signature=bool System_Array_EmptyInternalEnumerator_RegexCharClass_LowerCaseMapping___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE7E50* method);
- System.Array.EmptyInternalEnumerator<RenderGraph.CompiledPassInfo>$$MoveNext | Address=12484628 | Signature=bool System_Array_EmptyInternalEnumerator_RenderGraph_CompiledPassInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE8014* method);
- System.Array.EmptyInternalEnumerator<RenderGraph.CompiledResourceInfo>$$MoveNext | Address=12485108 | Signature=bool System_Array_EmptyInternalEnumerator_RenderGraph_CompiledResourceInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE81F4* method);
- System.Array.EmptyInternalEnumerator<RenderGraphDebugData.PassDebugData>$$MoveNext | Address=12485584 | Signature=bool System_Array_EmptyInternalEnumerator_RenderGraphDebugData_PassDebugData___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE83D0* method);
- System.Array.EmptyInternalEnumerator<RenderGraphDebugData.ResourceDebugData>$$MoveNext | Address=12486048 | Signature=bool System_Array_EmptyInternalEnumerator_RenderGraphDebugData_ResourceDebugData___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE85A0* method);
- System.Array.EmptyInternalEnumerator<RenderGraphResourceRegistry.RendererListResource>$$MoveNext | Address=12486524 | Signature=bool System_Array_EmptyInternalEnumerator_RenderGraphResourceRegistry_RendererListResource___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE877C* method);
- System.Array.EmptyInternalEnumerator<RuntimeManager.LoadedBank>$$MoveNext | Address=12487004 | Signature=bool System_Array_EmptyInternalEnumerator_RuntimeManager_LoadedBank___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE895C* method);
- System.Array.EmptyInternalEnumerator<SendMouseEvents.HitInfo>$$MoveNext | Address=12487452 | Signature=bool System_Array_EmptyInternalEnumerator_SendMouseEvents_HitInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE8B1C* method);
- System.Array.EmptyInternalEnumerator<SequenceNode.SequenceConstructPosContext>$$MoveNext | Address=12487900 | Signature=bool System_Array_EmptyInternalEnumerator_SequenceNode_SequenceConstructPosContext___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE8CDC* method);
- System.Array.EmptyInternalEnumerator<ShaderInput.LightData>$$MoveNext | Address=12488376 | Signature=bool System_Array_EmptyInternalEnumerator_ShaderInput_LightData___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE8EB8* method);
- System.Array.EmptyInternalEnumerator<ShaderInput.ShadowData>$$MoveNext | Address=12488856 | Signature=bool System_Array_EmptyInternalEnumerator_ShaderInput_ShadowData___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE9098* method);
- System.Array.EmptyInternalEnumerator<ShadowUtility.Edge>$$MoveNext | Address=12489336 | Signature=bool System_Array_EmptyInternalEnumerator_ShadowUtility_Edge___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE9278* method);
- System.Array.EmptyInternalEnumerator<Socket.WSABUF>$$MoveNext | Address=12489816 | Signature=bool System_Array_EmptyInternalEnumerator_Socket_WSABUF___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE9458* method);
- System.Array.EmptyInternalEnumerator<SpriteLibrary.StringAndHash>$$MoveNext | Address=12490264 | Signature=bool System_Array_EmptyInternalEnumerator_SpriteLibrary_StringAndHash___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE9618* method);
- System.Array.EmptyInternalEnumerator<TMP_Text.UnicodeChar>$$MoveNext | Address=12490712 | Signature=bool System_Array_EmptyInternalEnumerator_TMP_Text_UnicodeChar___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE97D8* method);
- System.Array.EmptyInternalEnumerator<TcpClient.MsgLogInfo>$$MoveNext | Address=12491164 | Signature=bool System_Array_EmptyInternalEnumerator_TcpClient_MsgLogInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE999C* method);
- System.Array.EmptyInternalEnumerator<TexturePacker_JsonArray.Frame>$$MoveNext | Address=12491628 | Signature=bool System_Array_EmptyInternalEnumerator_TexturePacker_JsonArray_Frame___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE9B6C* method);
- System.Array.EmptyInternalEnumerator<TimeNotificationBehaviour.NotificationEntry>$$MoveNext | Address=12492108 | Signature=bool System_Array_EmptyInternalEnumerator_TimeNotificationBehaviour_NotificationEntry___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE9D4C* method);
- System.Array.EmptyInternalEnumerator<TimeSpanParse.TimeSpanToken>$$MoveNext | Address=12492584 | Signature=bool System_Array_EmptyInternalEnumerator_TimeSpanParse_TimeSpanToken___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE9F28* method);
- System.Array.EmptyInternalEnumerator<TimelineHelper.EffectData>$$MoveNext | Address=12493060 | Signature=bool System_Array_EmptyInternalEnumerator_TimelineHelper_EffectData___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEA104* method);
- System.Array.EmptyInternalEnumerator<UmAlQuraCalendar.DateMapping>$$MoveNext | Address=12493508 | Signature=bool System_Array_EmptyInternalEnumerator_UmAlQuraCalendar_DateMapping___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEA2C4* method);
- System.Array.EmptyInternalEnumerator<UnitySynchronizationContext.WorkRequest>$$MoveNext | Address=12493956 | Signature=bool System_Array_EmptyInternalEnumerator_UnitySynchronizationContext_WorkRequest___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEA484* method);
- System.Array.EmptyInternalEnumerator<Uri.UriScheme>$$MoveNext | Address=12494432 | Signature=bool System_Array_EmptyInternalEnumerator_Uri_UriScheme___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEA660* method);
- System.Array.EmptyInternalEnumerator<XmlEventCache.XmlEvent>$$MoveNext | Address=12494908 | Signature=bool System_Array_EmptyInternalEnumerator_XmlEventCache_XmlEvent___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEA83C* method);
- System.Array.EmptyInternalEnumerator<XmlNamespaceManager.NamespaceDeclaration>$$MoveNext | Address=12495384 | Signature=bool System_Array_EmptyInternalEnumerator_XmlNamespaceManager_NamespaceDeclaration___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEAA18* method);
- System.Array.EmptyInternalEnumerator<XmlNodeReaderNavigator.VirtualAttribute>$$MoveNext | Address=12495860 | Signature=bool System_Array_EmptyInternalEnumerator_XmlNodeReaderNavigator_VirtualAttribute___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEABF4* method);
- System.Array.EmptyInternalEnumerator<XmlSchemaObjectTable.XmlSchemaObjectEntry>$$MoveNext | Address=12496308 | Signature=bool System_Array_EmptyInternalEnumerator_XmlSchemaObjectTable_XmlSchemaObjectEntry___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEADB4* method);
- System.Array.EmptyInternalEnumerator<XmlSqlBinaryReader.AttrInfo>$$MoveNext | Address=12496756 | Signature=bool System_Array_EmptyInternalEnumerator_XmlSqlBinaryReader_AttrInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEAF74* method);
- System.Array.EmptyInternalEnumerator<XmlSqlBinaryReader.ElemInfo>$$MoveNext | Address=12497236 | Signature=bool System_Array_EmptyInternalEnumerator_XmlSqlBinaryReader_ElemInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEB154* method);
- System.Array.EmptyInternalEnumerator<XmlSqlBinaryReader.QName>$$MoveNext | Address=12497716 | Signature=bool System_Array_EmptyInternalEnumerator_XmlSqlBinaryReader_QName___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEB334* method);
- System.Array.EmptyInternalEnumerator<XmlTextReaderImpl.ParsingState>$$MoveNext | Address=12498192 | Signature=bool System_Array_EmptyInternalEnumerator_XmlTextReaderImpl_ParsingState___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEB510* method);
- System.Array.EmptyInternalEnumerator<XmlTextWriter.Namespace>$$MoveNext | Address=12498672 | Signature=bool System_Array_EmptyInternalEnumerator_XmlTextWriter_Namespace___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEB6F0* method);
- System.Array.EmptyInternalEnumerator<XmlTextWriter.TagInfo>$$MoveNext | Address=12499148 | Signature=bool System_Array_EmptyInternalEnumerator_XmlTextWriter_TagInfo___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEB8CC* method);
- System.Array.EmptyInternalEnumerator<XmlWellFormedWriter.AttrName>$$MoveNext | Address=12499640 | Signature=bool System_Array_EmptyInternalEnumerator_XmlWellFormedWriter_AttrName___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEBAB8* method);
- System.Array.EmptyInternalEnumerator<XmlWellFormedWriter.ElementScope>$$MoveNext | Address=12500104 | Signature=bool System_Array_EmptyInternalEnumerator_XmlWellFormedWriter_ElementScope___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEBC88* method);
- System.Array.EmptyInternalEnumerator<XmlWellFormedWriter.Namespace>$$MoveNext | Address=12500584 | Signature=bool System_Array_EmptyInternalEnumerator_XmlWellFormedWriter_Namespace___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEBE68* method);
- System.Array.EmptyInternalEnumerator<AutoExposureRenderer.Renderer.BufferData>$$MoveNext | Address=12501060 | Signature=bool System_Array_EmptyInternalEnumerator_AutoExposureRenderer_Renderer_BufferData___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEC044* method);
- System.Array.EmptyInternalEnumerator<BindingRestrictions.TestBuilder.AndNode>$$MoveNext | Address=12501536 | Signature=bool System_Array_EmptyInternalEnumerator_BindingRestrictions_TestBuilder_AndNode___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEC220* method);
- System.Array.EmptyInternalEnumerator<FacetsChecker.FacetsCompiler.Map>$$MoveNext | Address=12501984 | Signature=bool System_Array_EmptyInternalEnumerator_FacetsChecker_FacetsCompiler_Map___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEC3E0* method);
- System.Array.EmptyInternalEnumerator<InstructionList.DebugView.InstructionView>$$MoveNext | Address=12502432 | Signature=bool System_Array_EmptyInternalEnumerator_InstructionList_DebugView_InstructionView___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEC5A0* method);
- System.Array.EmptyInternalEnumerator<TargetPositionCache.CacheCurve.Item>$$MoveNext | Address=12502896 | Signature=bool System_Array_EmptyInternalEnumerator_TargetPositionCache_CacheCurve_Item___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEC770* method);
- System.Array.EmptyInternalEnumerator<TargetPositionCache.CacheEntry.RecordingItem>$$MoveNext | Address=12503376 | Signature=bool System_Array_EmptyInternalEnumerator_TargetPositionCache_CacheEntry_RecordingItem___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BEC950* method);
- System.Array.EmptyInternalEnumerator<TerrainUtility.TerrainMap.TileCoord>$$MoveNext | Address=12503856 | Signature=bool System_Array_EmptyInternalEnumerator_TerrainUtility_TerrainMap_TileCoord___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BECB30* method);
- System.Array.EmptyInternalEnumerator<UniversalRenderPipeline.UICameraCtrl.Data>$$MoveNext | Address=12504296 | Signature=bool System_Array_EmptyInternalEnumerator_UniversalRenderPipeline_UICameraCtrl_Data___MoveNext (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BECCE8* method);
- System.Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$get_Current | Address=12476648 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Array_EmptyInternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___get_Current (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE60E8* method);
- System.Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEnumerator.get_Current | Address=12476732 | Signature=Il2CppObject* System_Array_EmptyInternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEnumerator_get_Current (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE613C* method);
- System.Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$System.Collections.IEnumerator.Reset | Address=12476872 | Signature=void System_Array_EmptyInternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket___System_Collections_IEnumerator_Reset (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE61C8* method);
- System.Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=12476876 | Signature=void System_Array_EmptyInternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Array_EmptyInternalEnumerator_T__o* __this, const MethodInfo_BE61CC* method);
- System.Array.EmptyInternalEnumerator<GOEEntityMoveToSync.MoveSyncPacket>$$.cctor | Address=12476900 | Signature=void System_Array_EmptyInternalEnumerator_GOEEntityMoveToSync_MoveSyncPacket____cctor (const MethodInfo_BE61E4* method);
- System.Array$$System.Collections.IList.Remove | Address=24149960 | Signature=void System_Array__System_Collections_IList_Remove (System_Array_o* __this, Il2CppObject* value, const MethodInfo* method);
- System.Array$$System.Collections.IList.RemoveAt | Address=24150044 | Signature=void System_Array__System_Collections_IList_RemoveAt (System_Array_o* __this, int32_t index, const MethodInfo* method);
- System.Array$$BinarySearch<GOEEntityMoveToSync.MoveSyncPacket> | Address=30919136 | Signature=int32_t System_Array__BinarySearch_GOEEntityMoveToSync_MoveSyncPacket_ (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t index, int32_t length, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, System_Collections_Generic_IComparer_T__o* comparer, const MethodInfo_1D7C9E0* method);
- System.Array$$IndexOf<GOEEntityMoveToSync.MoveSyncPacket> | Address=13143360 | Signature=int32_t System_Array__IndexOf_GOEEntityMoveToSync_MoveSyncPacket_ (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, int32_t startIndex, int32_t count, const MethodInfo_C88D40* method);
- System.Array$$LastIndexOf<GOEEntityMoveToSync.MoveSyncPacket> | Address=14796664 | Signature=int32_t System_Array__LastIndexOf_GOEEntityMoveToSync_MoveSyncPacket_ (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, int32_t startIndex, int32_t count, const MethodInfo_E1C778* method);
- System.Array$$Reverse<GOEEntityMoveToSync.MoveSyncPacket> | Address=22997948 | Signature=void System_Array__Reverse_GOEEntityMoveToSync_MoveSyncPacket_ (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t index, int32_t length, const MethodInfo_15EEBBC* method);
- System.Array$$Sort<GOEEntityMoveToSync.MoveSyncPacket> | Address=12977776 | Signature=void System_Array__Sort_GOEEntityMoveToSync_MoveSyncPacket_ (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t index, int32_t length, System_Collections_Generic_IComparer_T__o* comparer, const MethodInfo_C60670* method);
- System.Array$$InternalArray__IEnumerable_GetEnumerator<GOEEntityMoveToSync.MoveSyncPacket> | Address=12751472 | Signature=System_Collections_Generic_IEnumerator_T__o* System_Array__InternalArray__IEnumerable_GetEnumerator_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, const MethodInfo_C29270* method);
- System.Array$$InternalArray__ICollection_Add<GOEEntityMoveToSync.MoveSyncPacket> | Address=13194372 | Signature=void System_Array__InternalArray__ICollection_Add_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_C95484* method);
- System.Array$$InternalArray__ICollection_Remove<ArraySegment<byte>> | Address=12615368 | Signature=bool System_Array__InternalArray__ICollection_Remove_ArraySegment_byte__ (System_Array_o* __this, System_ArraySegment_byte__o item, const MethodInfo_C07EC8* method);
- System.Array$$InternalArray__ICollection_Remove<IntervalTree.Entry<object>> | Address=12615452 | Signature=bool System_Array__InternalArray__ICollection_Remove_IntervalTree_Entry_object__ (System_Array_o* __this, UnityEngine_Timeline_IntervalTree_Entry_object__o item, const MethodInfo_C07F1C* method);
- System.Array$$InternalArray__ICollection_Remove<XHashtable.XHashtableState.Entry<object>> | Address=12615536 | Signature=bool System_Array__InternalArray__ICollection_Remove_XHashtable_XHashtableState_Entry_object__ (System_Array_o* __this, System_Xml_Linq_XHashtable_XHashtableState_Entry_object__o item, const MethodInfo_C07F70* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<KeyValuePair<object, object>, object>> | Address=12615620 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_KeyValuePair_object__object___object__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_KeyValuePair_object__object___object__o item, const MethodInfo_C07FC4* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<ValueTuple<object, int>, object>> | Address=12615704 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_ValueTuple_object__int___object__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_ValueTuple_object__int___object__o item, const MethodInfo_C08018* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<char, Nullable<ByteEnum>>> | Address=12615788 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_char__Nullable_ByteEnum___ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_char__Nullable_ByteEnum___o item, const MethodInfo_C0806C* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<char, char>> | Address=12615872 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_char__char__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_char__char__o item, const MethodInfo_C080C0* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<char, int>> | Address=12615956 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_char__int__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_char__int__o item, const MethodInfo_C08114* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<char, object>> | Address=12616040 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_char__object__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_char__object__o item, const MethodInfo_C08168* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<EffectHandle, object>> | Address=12616124 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_EffectHandle__object__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_EffectHandle__object__o item, const MethodInfo_C081BC* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<Guid, EventDescription>> | Address=12616208 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_Guid__EventDescription__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_Guid__EventDescription__o item, const MethodInfo_C08210* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<Guid, object>> | Address=12616292 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_Guid__object__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_Guid__object__o item, const MethodInfo_C08264* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<int, bool>> | Address=12616376 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_int__bool__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_int__bool__o item, const MethodInfo_C082B8* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<int, byte>> | Address=12616460 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_int__byte__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_int__byte__o item, const MethodInfo_C0830C* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<int, char>> | Address=12616544 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_int__char__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_int__char__o item, const MethodInfo_C08360* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<int, DateTime>> | Address=12616628 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_int__DateTime__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_int__DateTime__o item, const MethodInfo_C083B4* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<int, int>> | Address=12616712 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_int__int__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_int__int__o item, const MethodInfo_C08408* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<int, long>> | Address=12616796 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_int__long__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_int__long__o item, const MethodInfo_C0845C* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<int, object>> | Address=12616880 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_int__object__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_int__object__o item, const MethodInfo_C084B0* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<int, float>> | Address=12616964 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_int__float__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_int__float__o item, const MethodInfo_C08504* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<int, Vector3>> | Address=12617048 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_int__Vector3__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_int__Vector3__o item, const MethodInfo_C08558* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<int, TcpClient.MsgLogInfo>> | Address=12617132 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_int__TcpClient_MsgLogInfo__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_int__TcpClient_MsgLogInfo__o item, const MethodInfo_C085AC* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<Int32Enum, bool>> | Address=12617216 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_Int32Enum__bool__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_Int32Enum__bool__o item, const MethodInfo_C08600* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<Int32Enum, int>> | Address=12617300 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_Int32Enum__int__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_Int32Enum__int__o item, const MethodInfo_C08654* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<Int32Enum, long>> | Address=12617384 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_Int32Enum__long__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_Int32Enum__long__o item, const MethodInfo_C086A8* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<Int32Enum, object>> | Address=12617468 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_Int32Enum__object__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_Int32Enum__object__o item, const MethodInfo_C086FC* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<long, KeyValuePair<float, float>>> | Address=12617552 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_long__KeyValuePair_float__float___ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_long__KeyValuePair_float__float___o item, const MethodInfo_C08750* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<long, byte>> | Address=12617636 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_long__byte__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_long__byte__o item, const MethodInfo_C087A4* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<long, DateTime>> | Address=12617720 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_long__DateTime__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_long__DateTime__o item, const MethodInfo_C087F8* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<long, int>> | Address=12617804 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_long__int__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_long__int__o item, const MethodInfo_C0884C* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<long, long>> | Address=12617888 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_long__long__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_long__long__o item, const MethodInfo_C088A0* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<long, object>> | Address=12617972 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_long__object__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_long__object__o item, const MethodInfo_C088F4* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<Int64Enum, object>> | Address=12618056 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_Int64Enum__object__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_Int64Enum__object__o item, const MethodInfo_C08948* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, ArrayMetadata>> | Address=12618140 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__ArrayMetadata__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__ArrayMetadata__o item, const MethodInfo_C0899C* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, bool>> | Address=12618224 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__bool__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__bool__o item, const MethodInfo_C089F0* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, byte>> | Address=12618308 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__byte__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__byte__o item, const MethodInfo_C08A44* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, Decimal>> | Address=12618392 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__Decimal__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__Decimal__o item, const MethodInfo_C08A98* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, EventInstance>> | Address=12618476 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__EventInstance__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__EventInstance__o item, const MethodInfo_C08AEC* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, int>> | Address=12618560 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__int__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__int__o item, const MethodInfo_C08B40* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, Int32Enum>> | Address=12618644 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__Int32Enum__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__Int32Enum__o item, const MethodInfo_C08B94* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, long>> | Address=12618728 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__long__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__long__o item, const MethodInfo_C08BE8* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, object>> | Address=12618812 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__object__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__object__o item, const MethodInfo_C08C3C* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, ObjectMetadata>> | Address=12618896 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__ObjectMetadata__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__ObjectMetadata__o item, const MethodInfo_C08C90* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, Playable>> | Address=12618980 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__Playable__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__Playable__o item, const MethodInfo_C08CE4* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, PropertyMetadata>> | Address=12619064 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__PropertyMetadata__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__PropertyMetadata__o item, const MethodInfo_C08D38* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, ResourceLocator>> | Address=12619148 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__ResourceLocator__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__ResourceLocator__o item, const MethodInfo_C08D8C* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, float>> | Address=12619232 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__float__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__float__o item, const MethodInfo_C08DE0* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, uint>> | Address=12619316 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__uint__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__uint__o item, const MethodInfo_C08E34* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, Vector3>> | Address=12619400 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__Vector3__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__Vector3__o item, const MethodInfo_C08E88* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, XPathNodeRef>> | Address=12619484 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__XPathNodeRef__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__XPathNodeRef__o item, const MethodInfo_C08EDC* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, myPropInfo>> | Address=12619568 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__myPropInfo__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__myPropInfo__o item, const MethodInfo_C08F30* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<object, RuntimeManager.LoadedBank>> | Address=12619652 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_object__RuntimeManager_LoadedBank__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_object__RuntimeManager_LoadedBank__o item, const MethodInfo_C08F84* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<float, object>> | Address=12619736 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_float__object__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_float__object__o item, const MethodInfo_C08FD8* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<uint, int>> | Address=12619820 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_uint__int__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_uint__int__o item, const MethodInfo_C0902C* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<uint, object>> | Address=12619904 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_uint__object__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_uint__object__o item, const MethodInfo_C09080* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<XPathNodeRef, XPathNodeRef>> | Address=12619988 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_XPathNodeRef__XPathNodeRef__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_XPathNodeRef__XPathNodeRef__o item, const MethodInfo_C090D4* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<ExtensionRegistry.ExtensionIntPair, object>> | Address=12620072 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_ExtensionRegistry_ExtensionIntPair__object__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_ExtensionRegistry_ExtensionIntPair__object__o item, const MethodInfo_C09128* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<SpriteLibrary.StringAndHash, object>> | Address=12620156 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_SpriteLibrary_StringAndHash__object__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_SpriteLibrary_StringAndHash__object__o item, const MethodInfo_C0917C* method);
- System.Array$$InternalArray__ICollection_Remove<Dictionary.Entry<TerrainUtility.TerrainMap.TileCoord, object>> | Address=12620240 | Signature=bool System_Array__InternalArray__ICollection_Remove_Dictionary_Entry_TerrainUtility_TerrainMap_TileCoord__object__ (System_Array_o* __this, System_Collections_Generic_Dictionary_Entry_TerrainUtility_TerrainMap_TileCoord__object__o item, const MethodInfo_C091D0* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<KeyValuePair<object, object>, object>> | Address=12620324 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_KeyValuePair_object__object___object__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_KeyValuePair_object__object___object__o item, const MethodInfo_C09224* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<StructMultiKey<object, object>, object>> | Address=12620408 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_StructMultiKey_object__object___object__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_StructMultiKey_object__object___object__o item, const MethodInfo_C09278* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<ValueTuple<object, int>, object>> | Address=12620492 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_ValueTuple_object__int___object__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_ValueTuple_object__int___object__o item, const MethodInfo_C092CC* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<char, Nullable<ByteEnum>>> | Address=12620576 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_char__Nullable_ByteEnum___ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_char__Nullable_ByteEnum___o item, const MethodInfo_C09320* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<char, char>> | Address=12620660 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_char__char__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_char__char__o item, const MethodInfo_C09374* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<char, int>> | Address=12620744 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_char__int__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_char__int__o item, const MethodInfo_C093C8* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<char, object>> | Address=12620828 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_char__object__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_char__object__o item, const MethodInfo_C0941C* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<DateTime, int>> | Address=12620912 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_DateTime__int__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_DateTime__int__o item, const MethodInfo_C09470* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<DateTime, object>> | Address=12620996 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_DateTime__object__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_DateTime__object__o item, const MethodInfo_C094C4* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<EffectHandle, object>> | Address=12621080 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_EffectHandle__object__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_EffectHandle__object__o item, const MethodInfo_C09518* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<Guid, EventDescription>> | Address=12621164 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_Guid__EventDescription__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_Guid__EventDescription__o item, const MethodInfo_C0956C* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<Guid, object>> | Address=12621248 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_Guid__object__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_Guid__object__o item, const MethodInfo_C095C0* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<int, bool>> | Address=12621332 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_int__bool__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_int__bool__o item, const MethodInfo_C09614* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<int, byte>> | Address=12621416 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_int__byte__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_int__byte__o item, const MethodInfo_C09668* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<int, char>> | Address=12621500 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_int__char__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_int__char__o item, const MethodInfo_C096BC* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<int, DateTime>> | Address=12621584 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_int__DateTime__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_int__DateTime__o item, const MethodInfo_C09710* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<int, int>> | Address=12621668 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_int__int__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_int__int__o item, const MethodInfo_C09764* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<int, long>> | Address=12621752 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_int__long__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_int__long__o item, const MethodInfo_C097B8* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<int, object>> | Address=12621836 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_int__object__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_int__object__o item, const MethodInfo_C0980C* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<int, float>> | Address=12621920 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_int__float__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_int__float__o item, const MethodInfo_C09860* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<int, Vector3>> | Address=12622004 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_int__Vector3__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_int__Vector3__o item, const MethodInfo_C098B4* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<int, TcpClient.MsgLogInfo>> | Address=12622088 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_int__TcpClient_MsgLogInfo__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_int__TcpClient_MsgLogInfo__o item, const MethodInfo_C09908* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<Int32Enum, bool>> | Address=12622172 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_Int32Enum__bool__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_Int32Enum__bool__o item, const MethodInfo_C0995C* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<Int32Enum, int>> | Address=12622256 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_Int32Enum__int__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_Int32Enum__int__o item, const MethodInfo_C099B0* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<Int32Enum, long>> | Address=12622340 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_Int32Enum__long__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_Int32Enum__long__o item, const MethodInfo_C09A04* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<Int32Enum, object>> | Address=12622424 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_Int32Enum__object__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_Int32Enum__object__o item, const MethodInfo_C09A58* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<long, KeyValuePair<float, float>>> | Address=12622508 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_long__KeyValuePair_float__float___ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_long__KeyValuePair_float__float___o item, const MethodInfo_C09AAC* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<long, byte>> | Address=12622592 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_long__byte__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_long__byte__o item, const MethodInfo_C09B00* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<long, DateTime>> | Address=12622676 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_long__DateTime__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_long__DateTime__o item, const MethodInfo_C09B54* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<long, int>> | Address=12622760 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_long__int__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_long__int__o item, const MethodInfo_C09BA8* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<long, long>> | Address=12622844 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_long__long__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_long__long__o item, const MethodInfo_C09BFC* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<long, object>> | Address=12622928 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_long__object__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_long__object__o item, const MethodInfo_C09C50* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<Int64Enum, object>> | Address=12623012 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_Int64Enum__object__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_Int64Enum__object__o item, const MethodInfo_C09CA4* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, ArrayMetadata>> | Address=12623096 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__ArrayMetadata__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__ArrayMetadata__o item, const MethodInfo_C09CF8* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, bool>> | Address=12623180 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__bool__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__bool__o item, const MethodInfo_C09D4C* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, byte>> | Address=12623264 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__byte__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__byte__o item, const MethodInfo_C09DA0* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, Decimal>> | Address=12623348 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__Decimal__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__Decimal__o item, const MethodInfo_C09DF4* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, EventInstance>> | Address=12623432 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__EventInstance__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__EventInstance__o item, const MethodInfo_C09E48* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, int>> | Address=12623516 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__int__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__int__o item, const MethodInfo_C09E9C* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, Int32Enum>> | Address=12623600 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__Int32Enum__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__Int32Enum__o item, const MethodInfo_C09EF0* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, long>> | Address=12623684 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__long__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__long__o item, const MethodInfo_C09F44* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, object>> | Address=12623768 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__object__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__object__o item, const MethodInfo_C09F98* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, ObjectMetadata>> | Address=12623852 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__ObjectMetadata__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__ObjectMetadata__o item, const MethodInfo_C09FEC* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, Playable>> | Address=12623936 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__Playable__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__Playable__o item, const MethodInfo_C0A040* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, PropertyMetadata>> | Address=12624020 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__PropertyMetadata__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__PropertyMetadata__o item, const MethodInfo_C0A094* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, ResourceLocator>> | Address=12624104 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__ResourceLocator__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__ResourceLocator__o item, const MethodInfo_C0A0E8* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, float>> | Address=12624188 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__float__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__float__o item, const MethodInfo_C0A13C* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, uint>> | Address=12624272 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__uint__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__uint__o item, const MethodInfo_C0A190* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, Vector3>> | Address=12624356 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__Vector3__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__Vector3__o item, const MethodInfo_C0A1E4* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, XPathNodeRef>> | Address=12624440 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__XPathNodeRef__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__XPathNodeRef__o item, const MethodInfo_C0A238* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, myPropInfo>> | Address=12624524 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__myPropInfo__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__myPropInfo__o item, const MethodInfo_C0A28C* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<object, RuntimeManager.LoadedBank>> | Address=12624608 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_object__RuntimeManager_LoadedBank__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_object__RuntimeManager_LoadedBank__o item, const MethodInfo_C0A2E0* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<float, int>> | Address=12624692 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_float__int__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_float__int__o item, const MethodInfo_C0A334* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<float, object>> | Address=12624776 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_float__object__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_float__object__o item, const MethodInfo_C0A388* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<float, float>> | Address=12624860 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_float__float__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_float__float__o item, const MethodInfo_C0A3DC* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<uint, int>> | Address=12624944 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_uint__int__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_uint__int__o item, const MethodInfo_C0A430* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<uint, object>> | Address=12625028 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_uint__object__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_uint__object__o item, const MethodInfo_C0A484* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<XPathNodeRef, XPathNodeRef>> | Address=12625112 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_XPathNodeRef__XPathNodeRef__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_XPathNodeRef__XPathNodeRef__o item, const MethodInfo_C0A4D8* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<ExtensionRegistry.ExtensionIntPair, object>> | Address=12625196 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_ExtensionRegistry_ExtensionIntPair__object__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_ExtensionRegistry_ExtensionIntPair__object__o item, const MethodInfo_C0A52C* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<SpriteLibrary.StringAndHash, object>> | Address=12625280 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_SpriteLibrary_StringAndHash__object__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_SpriteLibrary_StringAndHash__object__o item, const MethodInfo_C0A580* method);
- System.Array$$InternalArray__ICollection_Remove<KeyValuePair<TerrainUtility.TerrainMap.TileCoord, object>> | Address=12625364 | Signature=bool System_Array__InternalArray__ICollection_Remove_KeyValuePair_TerrainUtility_TerrainMap_TileCoord__object__ (System_Array_o* __this, System_Collections_Generic_KeyValuePair_TerrainUtility_TerrainMap_TileCoord__object__o item, const MethodInfo_C0A5D4* method);
- System.Array$$InternalArray__ICollection_Remove<NativeArray<PreTile>> | Address=12625448 | Signature=bool System_Array__InternalArray__ICollection_Remove_NativeArray_PreTile__ (System_Array_o* __this, Unity_Collections_NativeArray_PreTile__o item, const MethodInfo_C0A628* method);
- System.Array$$InternalArray__ICollection_Remove<RBTree.Node<int>> | Address=12625532 | Signature=bool System_Array__InternalArray__ICollection_Remove_RBTree_Node_int__ (System_Array_o* __this, System_Data_RBTree_Node_int__o item, const MethodInfo_C0A67C* method);
- System.Array$$InternalArray__ICollection_Remove<RBTree.Node<object>> | Address=12625616 | Signature=bool System_Array__InternalArray__ICollection_Remove_RBTree_Node_object__ (System_Array_o* __this, System_Data_RBTree_Node_object__o item, const MethodInfo_C0A6D0* method);
- System.Array$$InternalArray__ICollection_Remove<Nullable<ByteEnum>> | Address=12625700 | Signature=bool System_Array__InternalArray__ICollection_Remove_Nullable_ByteEnum__ (System_Array_o* __this, System_Nullable_ByteEnum__o item, const MethodInfo_C0A724* method);
- System.Array$$InternalArray__ICollection_Remove<Nullable<Decimal>> | Address=12625784 | Signature=bool System_Array__InternalArray__ICollection_Remove_Nullable_Decimal__ (System_Array_o* __this, System_Nullable_Decimal__o item, const MethodInfo_C0A778* method);
- System.Array$$InternalArray__ICollection_Remove<Nullable<double>> | Address=12625868 | Signature=bool System_Array__InternalArray__ICollection_Remove_Nullable_double__ (System_Array_o* __this, System_Nullable_double__o item, const MethodInfo_C0A7CC* method);
- System.Array$$InternalArray__ICollection_Remove<Nullable<int>> | Address=12625952 | Signature=bool System_Array__InternalArray__ICollection_Remove_Nullable_int__ (System_Array_o* __this, System_Nullable_int__o item, const MethodInfo_C0A820* method);
- System.Array$$InternalArray__ICollection_Remove<Nullable<long>> | Address=12626036 | Signature=bool System_Array__InternalArray__ICollection_Remove_Nullable_long__ (System_Array_o* __this, System_Nullable_long__o item, const MethodInfo_C0A874* method);
- System.Array$$InternalArray__ICollection_Remove<Nullable<float>> | Address=12626120 | Signature=bool System_Array__InternalArray__ICollection_Remove_Nullable_float__ (System_Array_o* __this, System_Nullable_float__o item, const MethodInfo_C0A8C8* method);
- System.Array$$InternalArray__ICollection_Remove<Offset<FlatOctNode>> | Address=12626204 | Signature=bool System_Array__InternalArray__ICollection_Remove_Offset_FlatOctNode__ (System_Array_o* __this, FlatBuffers_Offset_FlatOctNode__o item, const MethodInfo_C0A91C* method);
- System.Array$$InternalArray__ICollection_Remove<RenderGraphResourcePool.ResourceLogInfo<object>> | Address=12626288 | Signature=bool System_Array__InternalArray__ICollection_Remove_RenderGraphResourcePool_ResourceLogInfo_object__ (System_Array_o* __this, UnityEngine_Experimental_Rendering_RenderGraphModule_RenderGraphResourcePool_ResourceLogInfo_object__o item, const MethodInfo_C0A970* method);
- System.Array$$InternalArray__ICollection_Remove<HashSet.Slot<char>> | Address=12626372 | Signature=bool System_Array__InternalArray__ICollection_Remove_HashSet_Slot_char__ (System_Array_o* __this, System_Collections_Generic_HashSet_Slot_char__o item, const MethodInfo_C0A9C4* method);
- System.Array$$InternalArray__ICollection_Remove<Set.Slot<char>> | Address=12626456 | Signature=bool System_Array__InternalArray__ICollection_Remove_Set_Slot_char__ (System_Array_o* __this, System_Linq_Set_Slot_char__o item, const MethodInfo_C0AA18* method);
- System.Array$$InternalArray__ICollection_Remove<HashSet.Slot<int>> | Address=12626540 | Signature=bool System_Array__InternalArray__ICollection_Remove_HashSet_Slot_int__ (System_Array_o* __this, System_Collections_Generic_HashSet_Slot_int__o item, const MethodInfo_C0AA6C* method);
- System.Array$$InternalArray__ICollection_Remove<HashSet.Slot<long>> | Address=12626624 | Signature=bool System_Array__InternalArray__ICollection_Remove_HashSet_Slot_long__ (System_Array_o* __this, System_Collections_Generic_HashSet_Slot_long__o item, const MethodInfo_C0AAC0* method);
- System.Array$$InternalArray__ICollection_Remove<HashSet.Slot<object>> | Address=12626708 | Signature=bool System_Array__InternalArray__ICollection_Remove_HashSet_Slot_object__ (System_Array_o* __this, System_Collections_Generic_HashSet_Slot_object__o item, const MethodInfo_C0AB14* method);
- System.Array$$InternalArray__ICollection_Remove<Set.Slot<object>> | Address=12626792 | Signature=bool System_Array__InternalArray__ICollection_Remove_Set_Slot_object__ (System_Array_o* __this, System_Linq_Set_Slot_object__o item, const MethodInfo_C0AB68* method);
- System.Array$$InternalArray__ICollection_Remove<ConcurrentQueue.Segment.Slot<object>> | Address=12626876 | Signature=bool System_Array__InternalArray__ICollection_Remove_ConcurrentQueue_Segment_Slot_object__ (System_Array_o* __this, System_Collections_Concurrent_ConcurrentQueue_Segment_Slot_object__o item, const MethodInfo_C0ABBC* method);
- System.Array$$InternalArray__ICollection_Remove<HashSet.Slot<uint>> | Address=12626960 | Signature=bool System_Array__InternalArray__ICollection_Remove_HashSet_Slot_uint__ (System_Array_o* __this, System_Collections_Generic_HashSet_Slot_uint__o item, const MethodInfo_C0AC10* method);
- System.Array$$InternalArray__ICollection_Remove<ConcurrentQueue.Segment.Slot<D.LogInfo>> | Address=12627044 | Signature=bool System_Array__InternalArray__ICollection_Remove_ConcurrentQueue_Segment_Slot_D_LogInfo__ (System_Array_o* __this, System_Collections_Concurrent_ConcurrentQueue_Segment_Slot_D_LogInfo__o item, const MethodInfo_C0AC64* method);
- System.Array$$InternalArray__ICollection_Remove<HashSet.Slot<TimelineHelper.EffectData>> | Address=12627128 | Signature=bool System_Array__InternalArray__ICollection_Remove_HashSet_Slot_TimelineHelper_EffectData__ (System_Array_o* __this, System_Collections_Generic_HashSet_Slot_TimelineHelper_EffectData__o item, const MethodInfo_C0ACB8* method);
- System.Array$$InternalArray__ICollection_Remove<StructMultiKey<object, object>> | Address=12627212 | Signature=bool System_Array__InternalArray__ICollection_Remove_StructMultiKey_object__object__ (System_Array_o* __this, Newtonsoft_Json_Utilities_StructMultiKey_object__object__o item, const MethodInfo_C0AD0C* method);
- System.Array$$InternalArray__ICollection_Remove<TMP_TextProcessingStack<Color32>> | Address=12627296 | Signature=bool System_Array__InternalArray__ICollection_Remove_TMP_TextProcessingStack_Color32__ (System_Array_o* __this, TMPro_TMP_TextProcessingStack_Color32__o item, const MethodInfo_C0AD60* method);
- System.Array$$InternalArray__ICollection_Remove<TMP_TextProcessingStack<HighlightState>> | Address=12627380 | Signature=bool System_Array__InternalArray__ICollection_Remove_TMP_TextProcessingStack_HighlightState__ (System_Array_o* __this, TMPro_TMP_TextProcessingStack_HighlightState__o item, const MethodInfo_C0ADB4* method);
- System.Array$$InternalArray__ICollection_Remove<TMP_TextProcessingStack<int>> | Address=12627464 | Signature=bool System_Array__InternalArray__ICollection_Remove_TMP_TextProcessingStack_int__ (System_Array_o* __this, TMPro_TMP_TextProcessingStack_int__o item, const MethodInfo_C0AE08* method);
- System.Array$$InternalArray__ICollection_Remove<TMP_TextProcessingStack<Int32Enum>> | Address=12627548 | Signature=bool System_Array__InternalArray__ICollection_Remove_TMP_TextProcessingStack_Int32Enum__ (System_Array_o* __this, TMPro_TMP_TextProcessingStack_Int32Enum__o item, const MethodInfo_C0AE5C* method);
- System.Array$$InternalArray__ICollection_Remove<TMP_TextProcessingStack<MaterialReference>> | Address=12627632 | Signature=bool System_Array__InternalArray__ICollection_Remove_TMP_TextProcessingStack_MaterialReference__ (System_Array_o* __this, TMPro_TMP_TextProcessingStack_MaterialReference__o item, const MethodInfo_C0AEB0* method);
- System.Array$$InternalArray__ICollection_Remove<TMP_TextProcessingStack<object>> | Address=12627716 | Signature=bool System_Array__InternalArray__ICollection_Remove_TMP_TextProcessingStack_object__ (System_Array_o* __this, TMPro_TMP_TextProcessingStack_object__o item, const MethodInfo_C0AF04* method);
- System.Array$$InternalArray__ICollection_Remove<TMP_TextProcessingStack<float>> | Address=12627800 | Signature=bool System_Array__InternalArray__ICollection_Remove_TMP_TextProcessingStack_float__ (System_Array_o* __this, TMPro_TMP_TextProcessingStack_float__o item, const MethodInfo_C0AF58* method);
- System.Array$$InternalArray__ICollection_Remove<TMP_TextProcessingStack<WordWrapState>> | Address=12627884 | Signature=bool System_Array__InternalArray__ICollection_Remove_TMP_TextProcessingStack_WordWrapState__ (System_Array_o* __this, TMPro_TMP_TextProcessingStack_WordWrapState__o item, const MethodInfo_C0AFAC* method);
- System.Array$$InternalArray__ICollection_Remove<ValueDropdownItem<object>> | Address=12627968 | Signature=bool System_Array__InternalArray__ICollection_Remove_ValueDropdownItem_object__ (System_Array_o* __this, Sirenix_OdinInspector_ValueDropdownItem_object__o item, const MethodInfo_C0B000* method);
- System.Array$$InternalArray__ICollection_Remove<ValueTuple<int, object>> | Address=12628052 | Signature=bool System_Array__InternalArray__ICollection_Remove_ValueTuple_int__object__ (System_Array_o* __this, System_ValueTuple_int__object__o item, const MethodInfo_C0B054* method);
- System.Array$$InternalArray__ICollection_Remove<ValueTuple<object, ValueTuple<object, int>>> | Address=12628136 | Signature=bool System_Array__InternalArray__ICollection_Remove_ValueTuple_object__ValueTuple_object__int___ (System_Array_o* __this, System_ValueTuple_object__ValueTuple_object__int___o item, const MethodInfo_C0B0A8* method);
- System.Array$$InternalArray__ICollection_Remove<ValueTuple<object, int>> | Address=12628220 | Signature=bool System_Array__InternalArray__ICollection_Remove_ValueTuple_object__int__ (System_Array_o* __this, System_ValueTuple_object__int__o item, const MethodInfo_C0B0FC* method);
- System.Array$$InternalArray__ICollection_Remove<ValueTuple<object, object>> | Address=12628304 | Signature=bool System_Array__InternalArray__ICollection_Remove_ValueTuple_object__object__ (System_Array_o* __this, System_ValueTuple_object__object__o item, const MethodInfo_C0B150* method);
- System.Array$$InternalArray__ICollection_Remove<ValueTuple<object, object, object>> | Address=12628388 | Signature=bool System_Array__InternalArray__ICollection_Remove_ValueTuple_object__object__object__ (System_Array_o* __this, System_ValueTuple_object__object__object__o item, const MethodInfo_C0B1A4* method);
- System.Array$$InternalArray__ICollection_Remove<ATTRIBUTES_3D> | Address=12628472 | Signature=bool System_Array__InternalArray__ICollection_Remove_ATTRIBUTES_3D_ (System_Array_o* __this, FMOD_ATTRIBUTES_3D_o item, const MethodInfo_C0B1F8* method);
- System.Array$$InternalArray__ICollection_Remove<AccelerationEvent> | Address=12628556 | Signature=bool System_Array__InternalArray__ICollection_Remove_AccelerationEvent_ (System_Array_o* __this, UnityEngine_AccelerationEvent_o item, const MethodInfo_C0B24C* method);
- System.Array$$InternalArray__ICollection_Remove<AnimatorClipInfo> | Address=12628640 | Signature=bool System_Array__InternalArray__ICollection_Remove_AnimatorClipInfo_ (System_Array_o* __this, UnityEngine_AnimatorClipInfo_o item, const MethodInfo_C0B2A0* method);
- System.Array$$InternalArray__ICollection_Remove<ArrayMetadata> | Address=12628724 | Signature=bool System_Array__InternalArray__ICollection_Remove_ArrayMetadata_ (System_Array_o* __this, LitJson_ArrayMetadata_o item, const MethodInfo_C0B2F4* method);
- System.Array$$InternalArray__ICollection_Remove<Bank> | Address=12628808 | Signature=bool System_Array__InternalArray__ICollection_Remove_Bank_ (System_Array_o* __this, FMOD_Studio_Bank_o item, const MethodInfo_C0B348* method);
- System.Array$$InternalArray__ICollection_Remove<BatchVisibility> | Address=12628892 | Signature=bool System_Array__InternalArray__ICollection_Remove_BatchVisibility_ (System_Array_o* __this, UnityEngine_Rendering_BatchVisibility_o item, const MethodInfo_C0B39C* method);
- System.Array$$InternalArray__ICollection_Remove<BigInteger> | Address=12628976 | Signature=bool System_Array__InternalArray__ICollection_Remove_BigInteger_ (System_Array_o* __this, System_Numerics_BigInteger_o item, const MethodInfo_C0B3F0* method);
- System.Array$$InternalArray__ICollection_Remove<BindBoneData> | Address=12629060 | Signature=bool System_Array__InternalArray__ICollection_Remove_BindBoneData_ (System_Array_o* __this, GOEngine_BindBoneData_o item, const MethodInfo_C0B444* method);
- System.Array$$InternalArray__ICollection_Remove<BoneWeight> | Address=12629144 | Signature=bool System_Array__InternalArray__ICollection_Remove_BoneWeight_ (System_Array_o* __this, UnityEngine_BoneWeight_o item, const MethodInfo_C0B498* method);
- System.Array$$InternalArray__ICollection_Remove<BoneWeight1> | Address=12629228 | Signature=bool System_Array__InternalArray__ICollection_Remove_BoneWeight1_ (System_Array_o* __this, UnityEngine_BoneWeight1_o item, const MethodInfo_C0B4EC* method);
- System.Array$$InternalArray__ICollection_Remove<bool> | Address=12629312 | Signature=bool System_Array__InternalArray__ICollection_Remove_bool_ (System_Array_o* __this, bool item, const MethodInfo_C0B540* method);
- System.Array$$InternalArray__ICollection_Remove<Bus> | Address=12629396 | Signature=bool System_Array__InternalArray__ICollection_Remove_Bus_ (System_Array_o* __this, FMOD_Studio_Bus_o item, const MethodInfo_C0B594* method);
- System.Array$$InternalArray__ICollection_Remove<byte> | Address=12629480 | Signature=bool System_Array__InternalArray__ICollection_Remove_byte_ (System_Array_o* __this, uint8_t item, const MethodInfo_C0B5E8* method);
- System.Array$$InternalArray__ICollection_Remove<ByteEnum> | Address=12629564 | Signature=bool System_Array__InternalArray__ICollection_Remove_ByteEnum_ (System_Array_o* __this, uint8_t item, const MethodInfo_C0B63C* method);
- System.Array$$InternalArray__ICollection_Remove<CancellationToken> | Address=12629648 | Signature=bool System_Array__InternalArray__ICollection_Remove_CancellationToken_ (System_Array_o* __this, System_Threading_CancellationToken_o item, const MethodInfo_C0B690* method);
- System.Array$$InternalArray__ICollection_Remove<CancellationTokenRegistration> | Address=12629732 | Signature=bool System_Array__InternalArray__ICollection_Remove_CancellationTokenRegistration_ (System_Array_o* __this, System_Threading_CancellationTokenRegistration_o item, const MethodInfo_C0B6E4* method);
- System.Array$$InternalArray__ICollection_Remove<char> | Address=12629816 | Signature=bool System_Array__InternalArray__ICollection_Remove_char_ (System_Array_o* __this, uint16_t item, const MethodInfo_C0B738* method);
- System.Array$$InternalArray__ICollection_Remove<CharInfo> | Address=12629900 | Signature=bool System_Array__InternalArray__ICollection_Remove_CharInfo_ (System_Array_o* __this, System_CharInfo_o item, const MethodInfo_C0B78C* method);
- System.Array$$InternalArray__ICollection_Remove<CharacterInfo> | Address=12629984 | Signature=bool System_Array__InternalArray__ICollection_Remove_CharacterInfo_ (System_Array_o* __this, UnityEngine_CharacterInfo_o item, const MethodInfo_C0B7E0* method);
- System.Array$$InternalArray__ICollection_Remove<Color> | Address=12630068 | Signature=bool System_Array__InternalArray__ICollection_Remove_Color_ (System_Array_o* __this, UnityEngine_Color_o item, const MethodInfo_C0B834* method);
- System.Array$$InternalArray__ICollection_Remove<Color32> | Address=12630152 | Signature=bool System_Array__InternalArray__ICollection_Remove_Color32_ (System_Array_o* __this, UnityEngine_Color32_o item, const MethodInfo_C0B888* method);
- System.Array$$InternalArray__ICollection_Remove<ColorBlock> | Address=12630236 | Signature=bool System_Array__InternalArray__ICollection_Remove_ColorBlock_ (System_Array_o* __this, UnityEngine_UI_ColorBlock_o item, const MethodInfo_C0B8DC* method);
- System.Array$$InternalArray__ICollection_Remove<CombineInstance> | Address=12630320 | Signature=bool System_Array__InternalArray__ICollection_Remove_CombineInstance_ (System_Array_o* __this, UnityEngine_CombineInstance_o item, const MethodInfo_C0B930* method);
- System.Array$$InternalArray__ICollection_Remove<ContactPoint> | Address=12630404 | Signature=bool System_Array__InternalArray__ICollection_Remove_ContactPoint_ (System_Array_o* __this, UnityEngine_ContactPoint_o item, const MethodInfo_C0B984* method);
- System.Array$$InternalArray__ICollection_Remove<ContactPoint2D> | Address=12630488 | Signature=bool System_Array__InternalArray__ICollection_Remove_ContactPoint2D_ (System_Array_o* __this, UnityEngine_ContactPoint2D_o item, const MethodInfo_C0B9D8* method);
- System.Array$$InternalArray__ICollection_Remove<ContourVertex> | Address=12630572 | Signature=bool System_Array__InternalArray__ICollection_Remove_ContourVertex_ (System_Array_o* __this, UnityEngine_Experimental_Rendering_Universal_LibTessDotNet_ContourVertex_o item, const MethodInfo_C0BA2C* method);
- System.Array$$InternalArray__ICollection_Remove<ControlPoint> | Address=12630656 | Signature=bool System_Array__InternalArray__ICollection_Remove_ControlPoint_ (System_Array_o* __this, DG_Tweening_Plugins_Core_PathCore_ControlPoint_o item, const MethodInfo_C0BA80* method);
- System.Array$$InternalArray__ICollection_Remove<ControlTexBlockInfo> | Address=12630740 | Signature=bool System_Array__InternalArray__ICollection_Remove_ControlTexBlockInfo_ (System_Array_o* __this, ControlTexBlockInfo_o item, const MethodInfo_C0BAD4* method);
- System.Array$$InternalArray__ICollection_Remove<ControlTexPixelInfo> | Address=12630824 | Signature=bool System_Array__InternalArray__ICollection_Remove_ControlTexPixelInfo_ (System_Array_o* __this, ControlTexPixelInfo_o item, const MethodInfo_C0BB28* method);
- System.Array$$InternalArray__ICollection_Remove<CustomAttributeNamedArgument> | Address=12630908 | Signature=bool System_Array__InternalArray__ICollection_Remove_CustomAttributeNamedArgument_ (System_Array_o* __this, System_Reflection_CustomAttributeNamedArgument_o item, const MethodInfo_C0BB7C* method);
- System.Array$$InternalArray__ICollection_Remove<CustomAttributeTypedArgument> | Address=12630992 | Signature=bool System_Array__InternalArray__ICollection_Remove_CustomAttributeTypedArgument_ (System_Array_o* __this, System_Reflection_CustomAttributeTypedArgument_o item, const MethodInfo_C0BBD0* method);
- System.Array$$InternalArray__ICollection_Remove<CustomLightmapInfo> | Address=12631076 | Signature=bool System_Array__InternalArray__ICollection_Remove_CustomLightmapInfo_ (System_Array_o* __this, CLOD_CustomLightmapInfo_o item, const MethodInfo_C0BC24* method);
- System.Array$$InternalArray__ICollection_Remove<CustomTerrainBlockData> | Address=12631160 | Signature=bool System_Array__InternalArray__ICollection_Remove_CustomTerrainBlockData_ (System_Array_o* __this, CustomTerrainBlockData_o item, const MethodInfo_C0BC78* method);
- System.Array$$InternalArray__ICollection_Remove<CustomTerrainGrassAreasData> | Address=12631244 | Signature=bool System_Array__InternalArray__ICollection_Remove_CustomTerrainGrassAreasData_ (System_Array_o* __this, CustomTerrainGrassAreasData_o item, const MethodInfo_C0BCCC* method);
- System.Array$$InternalArray__ICollection_Remove<CustomTerrainGrassTypes> | Address=12631328 | Signature=bool System_Array__InternalArray__ICollection_Remove_CustomTerrainGrassTypes_ (System_Array_o* __this, CustomTerrainGrassTypes_o item, const MethodInfo_C0BD20* method);
- System.Array$$InternalArray__ICollection_Remove<CustomTerrainMaskAreasInfoData> | Address=12631412 | Signature=bool System_Array__InternalArray__ICollection_Remove_CustomTerrainMaskAreasInfoData_ (System_Array_o* __this, CustomTerrainMaskAreasInfoData_o item, const MethodInfo_C0BD74* method);
- System.Array$$InternalArray__ICollection_Remove<CustomTerrainMaskAreasLayersData> | Address=12631496 | Signature=bool System_Array__InternalArray__ICollection_Remove_CustomTerrainMaskAreasLayersData_ (System_Array_o* __this, CustomTerrainMaskAreasLayersData_o item, const MethodInfo_C0BDC8* method);
- System.Array$$InternalArray__ICollection_Remove<DVector3> | Address=12631580 | Signature=bool System_Array__InternalArray__ICollection_Remove_DVector3_ (System_Array_o* __this, GOEGame_Message_DVector3_o item, const MethodInfo_C0BE1C* method);
- System.Array$$InternalArray__ICollection_Remove<DateTime> | Address=12631664 | Signature=bool System_Array__InternalArray__ICollection_Remove_DateTime_ (System_Array_o* __this, System_DateTime_o item, const MethodInfo_C0BE70* method);
- System.Array$$InternalArray__ICollection_Remove<DateTimeOffset> | Address=12631748 | Signature=bool System_Array__InternalArray__ICollection_Remove_DateTimeOffset_ (System_Array_o* __this, System_DateTimeOffset_o item, const MethodInfo_C0BEC4* method);
- System.Array$$InternalArray__ICollection_Remove<Decimal> | Address=12631832 | Signature=bool System_Array__InternalArray__ICollection_Remove_Decimal_ (System_Array_o* __this, System_Decimal_o item, const MethodInfo_C0BF18* method);
- System.Array$$InternalArray__ICollection_Remove<DeferredTiler> | Address=12631916 | Signature=bool System_Array__InternalArray__ICollection_Remove_DeferredTiler_ (System_Array_o* __this, UnityEngine_Rendering_Universal_Internal_DeferredTiler_o item, const MethodInfo_C0BF6C* method);
- System.Array$$InternalArray__ICollection_Remove<DiagnosticSwitch> | Address=12632000 | Signature=bool System_Array__InternalArray__ICollection_Remove_DiagnosticSwitch_ (System_Array_o* __this, UnityEngine_DiagnosticSwitch_o item, const MethodInfo_C0BFC0* method);
- System.Array$$InternalArray__ICollection_Remove<DictionaryEntry> | Address=12632084 | Signature=bool System_Array__InternalArray__ICollection_Remove_DictionaryEntry_ (System_Array_o* __this, System_Collections_DictionaryEntry_o item, const MethodInfo_C0C014* method);
- System.Array$$InternalArray__ICollection_Remove<double> | Address=12632168 | Signature=bool System_Array__InternalArray__ICollection_Remove_double_ (System_Array_o* __this, double item, const MethodInfo_C0C068* method);
- System.Array$$InternalArray__ICollection_Remove<EffectHandle> | Address=12632252 | Signature=bool System_Array__InternalArray__ICollection_Remove_EffectHandle_ (System_Array_o* __this, XXE_EffectHandle_o item, const MethodInfo_C0C0BC* method);
- System.Array$$InternalArray__ICollection_Remove<Ephemeron> | Address=12632336 | Signature=bool System_Array__InternalArray__ICollection_Remove_Ephemeron_ (System_Array_o* __this, System_Runtime_CompilerServices_Ephemeron_o item, const MethodInfo_C0C110* method);
- System.Array$$InternalArray__ICollection_Remove<EventDescription> | Address=12632420 | Signature=bool System_Array__InternalArray__ICollection_Remove_EventDescription_ (System_Array_o* __this, FMOD_Studio_EventDescription_o item, const MethodInfo_C0C164* method);
- System.Array$$InternalArray__ICollection_Remove<EventInstance> | Address=12632504 | Signature=bool System_Array__InternalArray__ICollection_Remove_EventInstance_ (System_Array_o* __this, FMOD_Studio_EventInstance_o item, const MethodInfo_C0C1B8* method);
- System.Array$$InternalArray__ICollection_Remove<GCHandle> | Address=12632588 | Signature=bool System_Array__InternalArray__ICollection_Remove_GCHandle_ (System_Array_o* __this, System_Runtime_InteropServices_GCHandle_o item, const MethodInfo_C0C20C* method);
- System.Array$$InternalArray__ICollection_Remove<GOEBundleInfo> | Address=12632672 | Signature=bool System_Array__InternalArray__ICollection_Remove_GOEBundleInfo_ (System_Array_o* __this, GOEngine_Implement_GOEBundleInfo_o item, const MethodInfo_C0C260* method);
- System.Array$$InternalArray__ICollection_Remove<GlyphMarshallingStruct> | Address=12632756 | Signature=bool System_Array__InternalArray__ICollection_Remove_GlyphMarshallingStruct_ (System_Array_o* __this, UnityEngine_TextCore_LowLevel_GlyphMarshallingStruct_o item, const MethodInfo_C0C2B4* method);
- System.Array$$InternalArray__ICollection_Remove<GlyphPairAdjustmentRecord> | Address=12632840 | Signature=bool System_Array__InternalArray__ICollection_Remove_GlyphPairAdjustmentRecord_ (System_Array_o* __this, UnityEngine_TextCore_LowLevel_GlyphPairAdjustmentRecord_o item, const MethodInfo_C0C308* method);
- System.Array$$InternalArray__ICollection_Remove<GlyphRect> | Address=12632924 | Signature=bool System_Array__InternalArray__ICollection_Remove_GlyphRect_ (System_Array_o* __this, UnityEngine_TextCore_GlyphRect_o item, const MethodInfo_C0C35C* method);
- System.Array$$InternalArray__ICollection_Remove<GradientAlphaKey> | Address=12633008 | Signature=bool System_Array__InternalArray__ICollection_Remove_GradientAlphaKey_ (System_Array_o* __this, UnityEngine_GradientAlphaKey_o item, const MethodInfo_C0C3B0* method);
- System.Array$$InternalArray__ICollection_Remove<GradientColorKey> | Address=12633092 | Signature=bool System_Array__InternalArray__ICollection_Remove_GradientColorKey_ (System_Array_o* __this, UnityEngine_GradientColorKey_o item, const MethodInfo_C0C404* method);
- System.Array$$InternalArray__ICollection_Remove<Guid> | Address=12633176 | Signature=bool System_Array__InternalArray__ICollection_Remove_Guid_ (System_Array_o* __this, System_Guid_o item, const MethodInfo_C0C458* method);
- System.Array$$InternalArray__ICollection_Remove<HeaderVariantInfo> | Address=12633260 | Signature=bool System_Array__InternalArray__ICollection_Remove_HeaderVariantInfo_ (System_Array_o* __this, System_Net_HeaderVariantInfo_o item, const MethodInfo_C0C4AC* method);
- System.Array$$InternalArray__ICollection_Remove<HighlightState> | Address=12633344 | Signature=bool System_Array__InternalArray__ICollection_Remove_HighlightState_ (System_Array_o* __this, TMPro_HighlightState_o item, const MethodInfo_C0C500* method);
- System.Array$$InternalArray__ICollection_Remove<HumanBone> | Address=12633428 | Signature=bool System_Array__InternalArray__ICollection_Remove_HumanBone_ (System_Array_o* __this, UnityEngine_HumanBone_o item, const MethodInfo_C0C554* method);
- System.Array$$InternalArray__ICollection_Remove<IndexField> | Address=12633512 | Signature=bool System_Array__InternalArray__ICollection_Remove_IndexField_ (System_Array_o* __this, System_Data_IndexField_o item, const MethodInfo_C0C5A8* method);
- System.Array$$InternalArray__ICollection_Remove<short> | Address=12633596 | Signature=bool System_Array__InternalArray__ICollection_Remove_short_ (System_Array_o* __this, int16_t item, const MethodInfo_C0C5FC* method);
- System.Array$$InternalArray__ICollection_Remove<int> | Address=12633680 | Signature=bool System_Array__InternalArray__ICollection_Remove_int_ (System_Array_o* __this, int32_t item, const MethodInfo_C0C650* method);
- System.Array$$InternalArray__ICollection_Remove<Int32Enum> | Address=12633764 | Signature=bool System_Array__InternalArray__ICollection_Remove_Int32Enum_ (System_Array_o* __this, int32_t item, const MethodInfo_C0C6A4* method);
- System.Array$$InternalArray__ICollection_Remove<long> | Address=12633848 | Signature=bool System_Array__InternalArray__ICollection_Remove_long_ (System_Array_o* __this, int64_t item, const MethodInfo_C0C6F8* method);
- System.Array$$InternalArray__ICollection_Remove<Int64Enum> | Address=12633932 | Signature=bool System_Array__InternalArray__ICollection_Remove_Int64Enum_ (System_Array_o* __this, int64_t item, const MethodInfo_C0C74C* method);
- System.Array$$InternalArray__ICollection_Remove<IntPtr> | Address=12634016 | Signature=bool System_Array__InternalArray__ICollection_Remove_IntPtr_ (System_Array_o* __this, intptr_t item, const MethodInfo_C0C7A0* method);
- System.Array$$InternalArray__ICollection_Remove<InternalCodePageDataItem> | Address=12634100 | Signature=bool System_Array__InternalArray__ICollection_Remove_InternalCodePageDataItem_ (System_Array_o* __this, System_Globalization_InternalCodePageDataItem_o item, const MethodInfo_C0C7F4* method);
- System.Array$$InternalArray__ICollection_Remove<InternalEncodingDataItem> | Address=12634184 | Signature=bool System_Array__InternalArray__ICollection_Remove_InternalEncodingDataItem_ (System_Array_o* __this, System_Globalization_InternalEncodingDataItem_o item, const MethodInfo_C0C848* method);
- System.Array$$InternalArray__ICollection_Remove<InterpretedFrameInfo> | Address=12634268 | Signature=bool System_Array__InternalArray__ICollection_Remove_InterpretedFrameInfo_ (System_Array_o* __this, System_Linq_Expressions_Interpreter_InterpretedFrameInfo_o item, const MethodInfo_C0C89C* method);
- System.Array$$InternalArray__ICollection_Remove<IntervalTreeNode> | Address=12634352 | Signature=bool System_Array__InternalArray__ICollection_Remove_IntervalTreeNode_ (System_Array_o* __this, UnityEngine_Timeline_IntervalTreeNode_o item, const MethodInfo_C0C8F0* method);
- System.Array$$InternalArray__ICollection_Remove<ItemDesc> | Address=12634436 | Signature=bool System_Array__InternalArray__ICollection_Remove_ItemDesc_ (System_Array_o* __this, XXE_Quality_ItemDesc_o item, const MethodInfo_C0C944* method);
- System.Array$$InternalArray__ICollection_Remove<ItemTypeDesc> | Address=12634520 | Signature=bool System_Array__InternalArray__ICollection_Remove_ItemTypeDesc_ (System_Array_o* __this, XXE_Quality_ItemTypeDesc_o item, const MethodInfo_C0C998* method);
- System.Array$$InternalArray__ICollection_Remove<JobHandle> | Address=12634604 | Signature=bool System_Array__InternalArray__ICollection_Remove_JobHandle_ (System_Array_o* __this, Unity_Jobs_JobHandle_o item, const MethodInfo_C0C9EC* method);
- System.Array$$InternalArray__ICollection_Remove<JsonPosition> | Address=12634688 | Signature=bool System_Array__InternalArray__ICollection_Remove_JsonPosition_ (System_Array_o* __this, Newtonsoft_Json_JsonPosition_o item, const MethodInfo_C0CA40* method);
- System.Array$$InternalArray__ICollection_Remove<Keyframe> | Address=12634772 | Signature=bool System_Array__InternalArray__ICollection_Remove_Keyframe_ (System_Array_o* __this, UnityEngine_Keyframe_o item, const MethodInfo_C0CA94* method);
- System.Array$$InternalArray__ICollection_Remove<LayerMask> | Address=12634856 | Signature=bool System_Array__InternalArray__ICollection_Remove_LayerMask_ (System_Array_o* __this, UnityEngine_LayerMask_o item, const MethodInfo_C0CAE8* method);
- System.Array$$InternalArray__ICollection_Remove<Light2DBlendStyle> | Address=12634940 | Signature=bool System_Array__InternalArray__ICollection_Remove_Light2DBlendStyle_ (System_Array_o* __this, UnityEngine_Experimental_Rendering_Universal_Light2DBlendStyle_o item, const MethodInfo_C0CB3C* method);
- System.Array$$InternalArray__ICollection_Remove<LightDataGI> | Address=12635024 | Signature=bool System_Array__InternalArray__ICollection_Remove_LightDataGI_ (System_Array_o* __this, UnityEngine_Experimental_GlobalIllumination_LightDataGI_o item, const MethodInfo_C0CB90* method);
- System.Array$$InternalArray__ICollection_Remove<LocalDefinition> | Address=12635108 | Signature=bool System_Array__InternalArray__ICollection_Remove_LocalDefinition_ (System_Array_o* __this, System_Linq_Expressions_Interpreter_LocalDefinition_o item, const MethodInfo_C0CBE4* method);
- System.Array$$InternalArray__ICollection_Remove<MaterialReference> | Address=12635192 | Signature=bool System_Array__InternalArray__ICollection_Remove_MaterialReference_ (System_Array_o* __this, TMPro_MaterialReference_o item, const MethodInfo_C0CC38* method);
- System.Array$$InternalArray__ICollection_Remove<Matrix4x4> | Address=12635276 | Signature=bool System_Array__InternalArray__ICollection_Remove_Matrix4x4_ (System_Array_o* __this, UnityEngine_Matrix4x4_o item, const MethodInfo_C0CC8C* method);
- System.Array$$InternalArray__ICollection_Remove<Navigation> | Address=12635360 | Signature=bool System_Array__InternalArray__ICollection_Remove_Navigation_ (System_Array_o* __this, UnityEngine_UI_Navigation_o item, const MethodInfo_C0CCE0* method);
- System.Array$$InternalArray__ICollection_Remove<NodeInfo> | Address=12635444 | Signature=bool System_Array__InternalArray__ICollection_Remove_NodeInfo_ (System_Array_o* __this, Sirenix_Serialization_NodeInfo_o item, const MethodInfo_C0CD34* method);
- System.Array$$InternalArray__ICollection_Remove<object> | Address=12635528 | Signature=bool System_Array__InternalArray__ICollection_Remove_object_ (System_Array_o* __this, Il2CppObject* item, const MethodInfo_C0CD88* method);
- System.Array$$InternalArray__ICollection_Remove<ObjectMetadata> | Address=12635612 | Signature=bool System_Array__InternalArray__ICollection_Remove_ObjectMetadata_ (System_Array_o* __this, LitJson_ObjectMetadata_o item, const MethodInfo_C0CDDC* method);
- System.Array$$InternalArray__ICollection_Remove<PARAMETER_DESCRIPTION> | Address=12635696 | Signature=bool System_Array__InternalArray__ICollection_Remove_PARAMETER_DESCRIPTION_ (System_Array_o* __this, FMOD_Studio_PARAMETER_DESCRIPTION_o item, const MethodInfo_C0CE30* method);
- System.Array$$InternalArray__ICollection_Remove<PARAMETER_ID> | Address=12635780 | Signature=bool System_Array__InternalArray__ICollection_Remove_PARAMETER_ID_ (System_Array_o* __this, FMOD_Studio_PARAMETER_ID_o item, const MethodInfo_C0CE84* method);
- System.Array$$InternalArray__ICollection_Remove<PSStartSize> | Address=12635864 | Signature=bool System_Array__InternalArray__ICollection_Remove_PSStartSize_ (System_Array_o* __this, CLOD_PSStartSize_o item, const MethodInfo_C0CED8* method);
- System.Array$$InternalArray__ICollection_Remove<ParameterModifier> | Address=12635948 | Signature=bool System_Array__InternalArray__ICollection_Remove_ParameterModifier_ (System_Array_o* __this, System_Reflection_ParameterModifier_o item, const MethodInfo_C0CF2C* method);
- System.Array$$InternalArray__ICollection_Remove<Plane> | Address=12636032 | Signature=bool System_Array__InternalArray__ICollection_Remove_Plane_ (System_Array_o* __this, UnityEngine_Plane_o item, const MethodInfo_C0CF80* method);
- System.Array$$InternalArray__ICollection_Remove<Playable> | Address=12636116 | Signature=bool System_Array__InternalArray__ICollection_Remove_Playable_ (System_Array_o* __this, UnityEngine_Playables_Playable_o item, const MethodInfo_C0CFD4* method);
- System.Array$$InternalArray__ICollection_Remove<PlayableBinding> | Address=12636200 | Signature=bool System_Array__InternalArray__ICollection_Remove_PlayableBinding_ (System_Array_o* __this, UnityEngine_Playables_PlayableBinding_o item, const MethodInfo_C0D028* method);
- System.Array$$InternalArray__ICollection_Remove<PlayerLoopSystem> | Address=12636284 | Signature=bool System_Array__InternalArray__ICollection_Remove_PlayerLoopSystem_ (System_Array_o* __this, UnityEngine_LowLevel_PlayerLoopSystem_o item, const MethodInfo_C0D07C* method);
- System.Array$$InternalArray__ICollection_Remove<PositionTangentVertex> | Address=12636368 | Signature=bool System_Array__InternalArray__ICollection_Remove_PositionTangentVertex_ (System_Array_o* __this, UnityEngine_U2D_Animation_PositionTangentVertex_o item, const MethodInfo_C0D0D0* method);
- System.Array$$InternalArray__ICollection_Remove<PositionVertex> | Address=12636452 | Signature=bool System_Array__InternalArray__ICollection_Remove_PositionVertex_ (System_Array_o* __this, UnityEngine_U2D_Animation_PositionVertex_o item, const MethodInfo_C0D124* method);
- System.Array$$InternalArray__ICollection_Remove<PreTile> | Address=12636536 | Signature=bool System_Array__InternalArray__ICollection_Remove_PreTile_ (System_Array_o* __this, UnityEngine_Rendering_Universal_PreTile_o item, const MethodInfo_C0D178* method);
- System.Array$$InternalArray__ICollection_Remove<PropertyMetadata> | Address=12636620 | Signature=bool System_Array__InternalArray__ICollection_Remove_PropertyMetadata_ (System_Array_o* __this, LitJson_PropertyMetadata_o item, const MethodInfo_C0D1CC* method);
- System.Array$$InternalArray__ICollection_Remove<QDataEffect> | Address=12636704 | Signature=bool System_Array__InternalArray__ICollection_Remove_QDataEffect_ (System_Array_o* __this, XXE_Quality_QDataEffect_o item, const MethodInfo_C0D220* method);
- System.Array$$InternalArray__ICollection_Remove<QDataGrass> | Address=12636788 | Signature=bool System_Array__InternalArray__ICollection_Remove_QDataGrass_ (System_Array_o* __this, XXE_Quality_QDataGrass_o item, const MethodInfo_C0D274* method);
- System.Array$$InternalArray__ICollection_Remove<QDataPostEffect> | Address=12636872 | Signature=bool System_Array__InternalArray__ICollection_Remove_QDataPostEffect_ (System_Array_o* __this, XXE_Quality_QDataPostEffect_o item, const MethodInfo_C0D2C8* method);
- System.Array$$InternalArray__ICollection_Remove<QDataRenderQuality> | Address=12636956 | Signature=bool System_Array__InternalArray__ICollection_Remove_QDataRenderQuality_ (System_Array_o* __this, XXE_Quality_QDataRenderQuality_o item, const MethodInfo_C0D31C* method);
- System.Array$$InternalArray__ICollection_Remove<QDataResolution> | Address=12637040 | Signature=bool System_Array__InternalArray__ICollection_Remove_QDataResolution_ (System_Array_o* __this, XXE_Quality_QDataResolution_o item, const MethodInfo_C0D370* method);
- System.Array$$InternalArray__ICollection_Remove<QDataScene> | Address=12637124 | Signature=bool System_Array__InternalArray__ICollection_Remove_QDataScene_ (System_Array_o* __this, XXE_Quality_QDataScene_o item, const MethodInfo_C0D3C4* method);
- System.Array$$InternalArray__ICollection_Remove<QDataShadow> | Address=12637208 | Signature=bool System_Array__InternalArray__ICollection_Remove_QDataShadow_ (System_Array_o* __this, XXE_Quality_QDataShadow_o item, const MethodInfo_C0D418* method);
- System.Array$$InternalArray__ICollection_Remove<QDataTexture> | Address=12637292 | Signature=bool System_Array__InternalArray__ICollection_Remove_QDataTexture_ (System_Array_o* __this, XXE_Quality_QDataTexture_o item, const MethodInfo_C0D46C* method);
- System.Array$$InternalArray__ICollection_Remove<Quaternion> | Address=12637376 | Signature=bool System_Array__InternalArray__ICollection_Remove_Quaternion_ (System_Array_o* __this, UnityEngine_Quaternion_o item, const MethodInfo_C0D4C0* method);
- System.Array$$InternalArray__ICollection_Remove<QueuedDebugLogEntry> | Address=12637460 | Signature=bool System_Array__InternalArray__ICollection_Remove_QueuedDebugLogEntry_ (System_Array_o* __this, IngameDebugConsole_QueuedDebugLogEntry_o item, const MethodInfo_C0D514* method);
- System.Array$$InternalArray__ICollection_Remove<RangePositionInfo> | Address=12637544 | Signature=bool System_Array__InternalArray__ICollection_Remove_RangePositionInfo_ (System_Array_o* __this, System_Xml_Schema_RangePositionInfo_o item, const MethodInfo_C0D568* method);
- System.Array$$InternalArray__ICollection_Remove<RaycastHit> | Address=12637628 | Signature=bool System_Array__InternalArray__ICollection_Remove_RaycastHit_ (System_Array_o* __this, UnityEngine_RaycastHit_o item, const MethodInfo_C0D5BC* method);
- System.Array$$InternalArray__ICollection_Remove<RaycastHit2D> | Address=12637712 | Signature=bool System_Array__InternalArray__ICollection_Remove_RaycastHit2D_ (System_Array_o* __this, UnityEngine_RaycastHit2D_o item, const MethodInfo_C0D610* method);
- System.Array$$InternalArray__ICollection_Remove<RaycastResult> | Address=12637796 | Signature=bool System_Array__InternalArray__ICollection_Remove_RaycastResult_ (System_Array_o* __this, UnityEngine_EventSystems_RaycastResult_o item, const MethodInfo_C0D664* method);
- System.Array$$InternalArray__ICollection_Remove<Rect> | Address=12637880 | Signature=bool System_Array__InternalArray__ICollection_Remove_Rect_ (System_Array_o* __this, UnityEngine_Rect_o item, const MethodInfo_C0D6B8* method);
- System.Array$$InternalArray__ICollection_Remove<ReferencePoolInfo> | Address=12637964 | Signature=bool System_Array__InternalArray__ICollection_Remove_ReferencePoolInfo_ (System_Array_o* __this, ReferencePoolInfo_o item, const MethodInfo_C0D70C* method);
- System.Array$$InternalArray__ICollection_Remove<ReflectionProbeBlendInfo> | Address=12638048 | Signature=bool System_Array__InternalArray__ICollection_Remove_ReflectionProbeBlendInfo_ (System_Array_o* __this, UnityEngine_Rendering_ReflectionProbeBlendInfo_o item, const MethodInfo_C0D760* method);
- System.Array$$InternalArray__ICollection_Remove<RenderBuffer> | Address=12638132 | Signature=bool System_Array__InternalArray__ICollection_Remove_RenderBuffer_ (System_Array_o* __this, UnityEngine_RenderBuffer_o item, const MethodInfo_C0D7B4* method);
- System.Array$$InternalArray__ICollection_Remove<RenderStateBlock> | Address=12638216 | Signature=bool System_Array__InternalArray__ICollection_Remove_RenderStateBlock_ (System_Array_o* __this, UnityEngine_Rendering_RenderStateBlock_o item, const MethodInfo_C0D808* method);
- System.Array$$InternalArray__ICollection_Remove<RenderTargetHandle> | Address=12638300 | Signature=bool System_Array__InternalArray__ICollection_Remove_RenderTargetHandle_ (System_Array_o* __this, UnityEngine_Rendering_Universal_RenderTargetHandle_o item, const MethodInfo_C0D85C* method);
- System.Array$$InternalArray__ICollection_Remove<RenderTargetIdentifier> | Address=12638384 | Signature=bool System_Array__InternalArray__ICollection_Remove_RenderTargetIdentifier_ (System_Array_o* __this, UnityEngine_Rendering_RenderTargetIdentifier_o item, const MethodInfo_C0D8B0* method);
- System.Array$$InternalArray__ICollection_Remove<RendererListHandle> | Address=12638468 | Signature=bool System_Array__InternalArray__ICollection_Remove_RendererListHandle_ (System_Array_o* __this, UnityEngine_Experimental_Rendering_RenderGraphModule_RendererListHandle_o item, const MethodInfo_C0D904* method);
- System.Array$$InternalArray__ICollection_Remove<Resolution> | Address=12638552 | Signature=bool System_Array__InternalArray__ICollection_Remove_Resolution_ (System_Array_o* __this, UnityEngine_Resolution_o item, const MethodInfo_C0D958* method);
- System.Array$$InternalArray__ICollection_Remove<ResourceHandle> | Address=12638636 | Signature=bool System_Array__InternalArray__ICollection_Remove_ResourceHandle_ (System_Array_o* __this, UnityEngine_Experimental_Rendering_RenderGraphModule_ResourceHandle_o item, const MethodInfo_C0D9AC* method);
- System.Array$$InternalArray__ICollection_Remove<ResourceLocator> | Address=12638720 | Signature=bool System_Array__InternalArray__ICollection_Remove_ResourceLocator_ (System_Array_o* __this, System_Resources_ResourceLocator_o item, const MethodInfo_C0DA00* method);
- System.Array$$InternalArray__ICollection_Remove<RichTextTagAttribute> | Address=12638804 | Signature=bool System_Array__InternalArray__ICollection_Remove_RichTextTagAttribute_ (System_Array_o* __this, TMPro_RichTextTagAttribute_o item, const MethodInfo_C0DA54* method);
- System.Array$$InternalArray__ICollection_Remove<RuntimeLabel> | Address=12638888 | Signature=bool System_Array__InternalArray__ICollection_Remove_RuntimeLabel_ (System_Array_o* __this, System_Linq_Expressions_Interpreter_RuntimeLabel_o item, const MethodInfo_C0DAA8* method);
- System.Array$$InternalArray__ICollection_Remove<RuntimeTypeHandle> | Address=12638972 | Signature=bool System_Array__InternalArray__ICollection_Remove_RuntimeTypeHandle_ (System_Array_o* __this, System_RuntimeTypeHandle_o item, const MethodInfo_C0DAFC* method);
- System.Array$$InternalArray__ICollection_Remove<sbyte> | Address=12639056 | Signature=bool System_Array__InternalArray__ICollection_Remove_sbyte_ (System_Array_o* __this, int8_t item, const MethodInfo_C0DB50* method);
- System.Array$$InternalArray__ICollection_Remove<SQLiteTypeNames> | Address=12639140 | Signature=bool System_Array__InternalArray__ICollection_Remove_SQLiteTypeNames_ (System_Array_o* __this, Mono_Data_Sqlite_SQLiteTypeNames_o item, const MethodInfo_C0DBA4* method);
- System.Array$$InternalArray__ICollection_Remove<Scene> | Address=12639224 | Signature=bool System_Array__InternalArray__ICollection_Remove_Scene_ (System_Array_o* __this, UnityEngine_SceneManagement_Scene_o item, const MethodInfo_C0DBF8* method);
- System.Array$$InternalArray__ICollection_Remove<SerializationNode> | Address=12639308 | Signature=bool System_Array__InternalArray__ICollection_Remove_SerializationNode_ (System_Array_o* __this, Sirenix_Serialization_SerializationNode_o item, const MethodInfo_C0DC4C* method);
- System.Array$$InternalArray__ICollection_Remove<ShaderKeyword> | Address=12639392 | Signature=bool System_Array__InternalArray__ICollection_Remove_ShaderKeyword_ (System_Array_o* __this, UnityEngine_Rendering_ShaderKeyword_o item, const MethodInfo_C0DCA0* method);
- System.Array$$InternalArray__ICollection_Remove<ShaderTagId> | Address=12639476 | Signature=bool System_Array__InternalArray__ICollection_Remove_ShaderTagId_ (System_Array_o* __this, UnityEngine_Rendering_ShaderTagId_o item, const MethodInfo_C0DCF4* method);
- System.Array$$InternalArray__ICollection_Remove<ShadowSliceData> | Address=12639560 | Signature=bool System_Array__InternalArray__ICollection_Remove_ShadowSliceData_ (System_Array_o* __this, UnityEngine_Rendering_Universal_ShadowSliceData_o item, const MethodInfo_C0DD48* method);
- System.Array$$InternalArray__ICollection_Remove<float> | Address=12639644 | Signature=bool System_Array__InternalArray__ICollection_Remove_float_ (System_Array_o* __this, float item, const MethodInfo_C0DD9C* method);
- System.Array$$InternalArray__ICollection_Remove<SkeletonBone> | Address=12639728 | Signature=bool System_Array__InternalArray__ICollection_Remove_SkeletonBone_ (System_Array_o* __this, UnityEngine_SkeletonBone_o item, const MethodInfo_C0DDF0* method);
- System.Array$$InternalArray__ICollection_Remove<SortingLayer> | Address=12639812 | Signature=bool System_Array__InternalArray__ICollection_Remove_SortingLayer_ (System_Array_o* __this, UnityEngine_SortingLayer_o item, const MethodInfo_C0DE44* method);
- System.Array$$InternalArray__ICollection_Remove<SphericalHarmonicsL2> | Address=12639896 | Signature=bool System_Array__InternalArray__ICollection_Remove_SphericalHarmonicsL2_ (System_Array_o* __this, UnityEngine_Rendering_SphericalHarmonicsL2_o item, const MethodInfo_C0DE98* method);
- System.Array$$InternalArray__ICollection_Remove<SpriteBone> | Address=12639980 | Signature=bool System_Array__InternalArray__ICollection_Remove_SpriteBone_ (System_Array_o* __this, UnityEngine_U2D_SpriteBone_o item, const MethodInfo_C0DEEC* method);
- System.Array$$InternalArray__ICollection_Remove<SpriteState> | Address=12640064 | Signature=bool System_Array__InternalArray__ICollection_Remove_SpriteState_ (System_Array_o* __this, UnityEngine_UI_SpriteState_o item, const MethodInfo_C0DF40* method);
- System.Array$$InternalArray__ICollection_Remove<SqlBinary> | Address=12640148 | Signature=bool System_Array__InternalArray__ICollection_Remove_SqlBinary_ (System_Array_o* __this, System_Data_SqlTypes_SqlBinary_o item, const MethodInfo_C0DF94* method);
- System.Array$$InternalArray__ICollection_Remove<SqlBoolean> | Address=12640232 | Signature=bool System_Array__InternalArray__ICollection_Remove_SqlBoolean_ (System_Array_o* __this, System_Data_SqlTypes_SqlBoolean_o item, const MethodInfo_C0DFE8* method);
- System.Array$$InternalArray__ICollection_Remove<SqlByte> | Address=12640316 | Signature=bool System_Array__InternalArray__ICollection_Remove_SqlByte_ (System_Array_o* __this, System_Data_SqlTypes_SqlByte_o item, const MethodInfo_C0E03C* method);
- System.Array$$InternalArray__ICollection_Remove<SqlDateTime> | Address=12640400 | Signature=bool System_Array__InternalArray__ICollection_Remove_SqlDateTime_ (System_Array_o* __this, System_Data_SqlTypes_SqlDateTime_o item, const MethodInfo_C0E090* method);
- System.Array$$InternalArray__ICollection_Remove<SqlDecimal> | Address=12640484 | Signature=bool System_Array__InternalArray__ICollection_Remove_SqlDecimal_ (System_Array_o* __this, System_Data_SqlTypes_SqlDecimal_o item, const MethodInfo_C0E0E4* method);
- System.Array$$InternalArray__ICollection_Remove<SqlDouble> | Address=12640568 | Signature=bool System_Array__InternalArray__ICollection_Remove_SqlDouble_ (System_Array_o* __this, System_Data_SqlTypes_SqlDouble_o item, const MethodInfo_C0E138* method);
- System.Array$$InternalArray__ICollection_Remove<SqlGuid> | Address=12640652 | Signature=bool System_Array__InternalArray__ICollection_Remove_SqlGuid_ (System_Array_o* __this, System_Data_SqlTypes_SqlGuid_o item, const MethodInfo_C0E18C* method);
- System.Array$$InternalArray__ICollection_Remove<SqlInt16> | Address=12640736 | Signature=bool System_Array__InternalArray__ICollection_Remove_SqlInt16_ (System_Array_o* __this, System_Data_SqlTypes_SqlInt16_o item, const MethodInfo_C0E1E0* method);
- System.Array$$InternalArray__ICollection_Remove<SqlInt32> | Address=12640820 | Signature=bool System_Array__InternalArray__ICollection_Remove_SqlInt32_ (System_Array_o* __this, System_Data_SqlTypes_SqlInt32_o item, const MethodInfo_C0E234* method);
- System.Array$$InternalArray__ICollection_Remove<SqlInt64> | Address=12640904 | Signature=bool System_Array__InternalArray__ICollection_Remove_SqlInt64_ (System_Array_o* __this, System_Data_SqlTypes_SqlInt64_o item, const MethodInfo_C0E288* method);
- System.Array$$InternalArray__ICollection_Remove<SqlMoney> | Address=12640988 | Signature=bool System_Array__InternalArray__ICollection_Remove_SqlMoney_ (System_Array_o* __this, System_Data_SqlTypes_SqlMoney_o item, const MethodInfo_C0E2DC* method);
- System.Array$$InternalArray__ICollection_Remove<SqlSingle> | Address=12641072 | Signature=bool System_Array__InternalArray__ICollection_Remove_SqlSingle_ (System_Array_o* __this, System_Data_SqlTypes_SqlSingle_o item, const MethodInfo_C0E330* method);
- System.Array$$InternalArray__ICollection_Remove<SqlString> | Address=12641156 | Signature=bool System_Array__InternalArray__ICollection_Remove_SqlString_ (System_Array_o* __this, System_Data_SqlTypes_SqlString_o item, const MethodInfo_C0E384* method);
- System.Array$$InternalArray__ICollection_Remove<SubMeshDescriptor> | Address=12641240 | Signature=bool System_Array__InternalArray__ICollection_Remove_SubMeshDescriptor_ (System_Array_o* __this, UnityEngine_Rendering_SubMeshDescriptor_o item, const MethodInfo_C0E3D8* method);
- System.Array$$InternalArray__ICollection_Remove<TMP_CharacterInfo> | Address=12641324 | Signature=bool System_Array__InternalArray__ICollection_Remove_TMP_CharacterInfo_ (System_Array_o* __this, TMPro_TMP_CharacterInfo_o item, const MethodInfo_C0E42C* method);
- System.Array$$InternalArray__ICollection_Remove<TMP_FontWeightPair> | Address=12641408 | Signature=bool System_Array__InternalArray__ICollection_Remove_TMP_FontWeightPair_ (System_Array_o* __this, TMPro_TMP_FontWeightPair_o item, const MethodInfo_C0E480* method);
- System.Array$$InternalArray__ICollection_Remove<TMP_LineInfo> | Address=12641492 | Signature=bool System_Array__InternalArray__ICollection_Remove_TMP_LineInfo_ (System_Array_o* __this, TMPro_TMP_LineInfo_o item, const MethodInfo_C0E4D4* method);
- System.Array$$InternalArray__ICollection_Remove<TMP_LinkInfo> | Address=12641576 | Signature=bool System_Array__InternalArray__ICollection_Remove_TMP_LinkInfo_ (System_Array_o* __this, TMPro_TMP_LinkInfo_o item, const MethodInfo_C0E528* method);
- System.Array$$InternalArray__ICollection_Remove<TMP_MeshInfo> | Address=12641660 | Signature=bool System_Array__InternalArray__ICollection_Remove_TMP_MeshInfo_ (System_Array_o* __this, TMPro_TMP_MeshInfo_o item, const MethodInfo_C0E57C* method);
- System.Array$$InternalArray__ICollection_Remove<TMP_PageInfo> | Address=12641744 | Signature=bool System_Array__InternalArray__ICollection_Remove_TMP_PageInfo_ (System_Array_o* __this, TMPro_TMP_PageInfo_o item, const MethodInfo_C0E5D0* method);
- System.Array$$InternalArray__ICollection_Remove<TMP_WordInfo> | Address=12641828 | Signature=bool System_Array__InternalArray__ICollection_Remove_TMP_WordInfo_ (System_Array_o* __this, TMPro_TMP_WordInfo_o item, const MethodInfo_C0E624* method);
- System.Array$$InternalArray__ICollection_Remove<TextureHandle> | Address=12641912 | Signature=bool System_Array__InternalArray__ICollection_Remove_TextureHandle_ (System_Array_o* __this, UnityEngine_Experimental_Rendering_RenderGraphModule_TextureHandle_o item, const MethodInfo_C0E678* method);
- System.Array$$InternalArray__ICollection_Remove<TimeSpan> | Address=12641996 | Signature=bool System_Array__InternalArray__ICollection_Remove_TimeSpan_ (System_Array_o* __this, System_TimeSpan_o item, const MethodInfo_C0E6CC* method);
- System.Array$$InternalArray__ICollection_Remove<Touch> | Address=12642080 | Signature=bool System_Array__InternalArray__ICollection_Remove_Touch_ (System_Array_o* __this, UnityEngine_Touch_o item, const MethodInfo_C0E720* method);
- System.Array$$InternalArray__ICollection_Remove<UICharInfo> | Address=12642164 | Signature=bool System_Array__InternalArray__ICollection_Remove_UICharInfo_ (System_Array_o* __this, UnityEngine_UICharInfo_o item, const MethodInfo_C0E774* method);
- System.Array$$InternalArray__ICollection_Remove<UILineInfo> | Address=12642248 | Signature=bool System_Array__InternalArray__ICollection_Remove_UILineInfo_ (System_Array_o* __this, UnityEngine_UILineInfo_o item, const MethodInfo_C0E7C8* method);
- System.Array$$InternalArray__ICollection_Remove<UIVertex> | Address=12642332 | Signature=bool System_Array__InternalArray__ICollection_Remove_UIVertex_ (System_Array_o* __this, UnityEngine_UIVertex_o item, const MethodInfo_C0E81C* method);
- System.Array$$InternalArray__ICollection_Remove<ushort> | Address=12642416 | Signature=bool System_Array__InternalArray__ICollection_Remove_ushort_ (System_Array_o* __this, uint16_t item, const MethodInfo_C0E870* method);
- System.Array$$InternalArray__ICollection_Remove<UInt16Enum> | Address=12642500 | Signature=bool System_Array__InternalArray__ICollection_Remove_UInt16Enum_ (System_Array_o* __this, uint16_t item, const MethodInfo_C0E8C4* method);
- System.Array$$InternalArray__ICollection_Remove<uint> | Address=12642584 | Signature=bool System_Array__InternalArray__ICollection_Remove_uint_ (System_Array_o* __this, uint32_t item, const MethodInfo_C0E918* method);
- System.Array$$InternalArray__ICollection_Remove<UInt32Enum> | Address=12642668 | Signature=bool System_Array__InternalArray__ICollection_Remove_UInt32Enum_ (System_Array_o* __this, uint32_t item, const MethodInfo_C0E96C* method);
- System.Array$$InternalArray__ICollection_Remove<ulong> | Address=12642752 | Signature=bool System_Array__InternalArray__ICollection_Remove_ulong_ (System_Array_o* __this, uint64_t item, const MethodInfo_C0E9C0* method);
- System.Array$$InternalArray__ICollection_Remove<VCA> | Address=12642836 | Signature=bool System_Array__InternalArray__ICollection_Remove_VCA_ (System_Array_o* __this, FMOD_Studio_VCA_o item, const MethodInfo_C0EA14* method);
- System.Array$$InternalArray__ICollection_Remove<VECTOR> | Address=12642920 | Signature=bool System_Array__InternalArray__ICollection_Remove_VECTOR_ (System_Array_o* __this, FMOD_VECTOR_o item, const MethodInfo_C0EA68* method);
- System.Array$$InternalArray__ICollection_Remove<Vector2> | Address=12643004 | Signature=bool System_Array__InternalArray__ICollection_Remove_Vector2_ (System_Array_o* __this, UnityEngine_Vector2_o item, const MethodInfo_C0EABC* method);
- System.Array$$InternalArray__ICollection_Remove<Vector2Int> | Address=12643088 | Signature=bool System_Array__InternalArray__ICollection_Remove_Vector2Int_ (System_Array_o* __this, UnityEngine_Vector2Int_o item, const MethodInfo_C0EB10* method);
- System.Array$$InternalArray__ICollection_Remove<Vector3> | Address=12643172 | Signature=bool System_Array__InternalArray__ICollection_Remove_Vector3_ (System_Array_o* __this, UnityEngine_Vector3_o item, const MethodInfo_C0EB64* method);
- System.Array$$InternalArray__ICollection_Remove<Vector3D> | Address=12643256 | Signature=bool System_Array__InternalArray__ICollection_Remove_Vector3D_ (System_Array_o* __this, HostingServer_Vector3D_o item, const MethodInfo_C0EBB8* method);
- System.Array$$InternalArray__ICollection_Remove<Vector4> | Address=12643340 | Signature=bool System_Array__InternalArray__ICollection_Remove_Vector4_ (System_Array_o* __this, UnityEngine_Vector4_o item, const MethodInfo_C0EC0C* method);
- System.Array$$InternalArray__ICollection_Remove<VertexAttributeDescriptor> | Address=12643424 | Signature=bool System_Array__InternalArray__ICollection_Remove_VertexAttributeDescriptor_ (System_Array_o* __this, UnityEngine_Rendering_VertexAttributeDescriptor_o item, const MethodInfo_C0EC60* method);
- System.Array$$InternalArray__ICollection_Remove<VisibleLight> | Address=12643508 | Signature=bool System_Array__InternalArray__ICollection_Remove_VisibleLight_ (System_Array_o* __this, UnityEngine_Rendering_VisibleLight_o item, const MethodInfo_C0ECB4* method);
- System.Array$$InternalArray__ICollection_Remove<Win32_IP_ADAPTER_ADDRESSES> | Address=12643592 | Signature=bool System_Array__InternalArray__ICollection_Remove_Win32_IP_ADAPTER_ADDRESSES_ (System_Array_o* __this, System_Net_NetworkInformation_Win32_IP_ADAPTER_ADDRESSES_o item, const MethodInfo_C0ED08* method);
- System.Array$$InternalArray__ICollection_Remove<WordWrapState> | Address=12643676 | Signature=bool System_Array__InternalArray__ICollection_Remove_WordWrapState_ (System_Array_o* __this, TMPro_WordWrapState_o item, const MethodInfo_C0ED5C* method);
- System.Array$$InternalArray__ICollection_Remove<X509ChainStatus> | Address=12643760 | Signature=bool System_Array__InternalArray__ICollection_Remove_X509ChainStatus_ (System_Array_o* __this, System_Security_Cryptography_X509Certificates_X509ChainStatus_o item, const MethodInfo_C0EDB0* method);
- System.Array$$InternalArray__ICollection_Remove<XPathNode> | Address=12643844 | Signature=bool System_Array__InternalArray__ICollection_Remove_XPathNode_ (System_Array_o* __this, MS_Internal_Xml_Cache_XPathNode_o item, const MethodInfo_C0EE04* method);
- System.Array$$InternalArray__ICollection_Remove<XPathNodeRef> | Address=12643928 | Signature=bool System_Array__InternalArray__ICollection_Remove_XPathNodeRef_ (System_Array_o* __this, MS_Internal_Xml_Cache_XPathNodeRef_o item, const MethodInfo_C0EE58* method);
- System.Array$$InternalArray__ICollection_Remove<XRView> | Address=12644012 | Signature=bool System_Array__InternalArray__ICollection_Remove_XRView_ (System_Array_o* __this, UnityEngine_Rendering_Universal_XRView_o item, const MethodInfo_C0EEAC* method);
- System.Array$$InternalArray__ICollection_Remove<float3> | Address=12644096 | Signature=bool System_Array__InternalArray__ICollection_Remove_float3_ (System_Array_o* __this, Unity_Mathematics_float3_o item, const MethodInfo_C0EF00* method);
- System.Array$$InternalArray__ICollection_Remove<float4> | Address=12644180 | Signature=bool System_Array__InternalArray__ICollection_Remove_float4_ (System_Array_o* __this, Unity_Mathematics_float4_o item, const MethodInfo_C0EF54* method);
- System.Array$$InternalArray__ICollection_Remove<float4x4> | Address=12644264 | Signature=bool System_Array__InternalArray__ICollection_Remove_float4x4_ (System_Array_o* __this, Unity_Mathematics_float4x4_o item, const MethodInfo_C0EFA8* method);
- System.Array$$InternalArray__ICollection_Remove<jvalue> | Address=12644348 | Signature=bool System_Array__InternalArray__ICollection_Remove_jvalue_ (System_Array_o* __this, UnityEngine_jvalue_o item, const MethodInfo_C0EFFC* method);
- System.Array$$InternalArray__ICollection_Remove<myPropInfo> | Address=12644432 | Signature=bool System_Array__InternalArray__ICollection_Remove_myPropInfo_ (System_Array_o* __this, fastJSON_myPropInfo_o item, const MethodInfo_C0F050* method);
- System.Array$$InternalArray__ICollection_Remove<uint4> | Address=12644516 | Signature=bool System_Array__InternalArray__ICollection_Remove_uint4_ (System_Array_o* __this, Unity_Mathematics_uint4_o item, const MethodInfo_C0F0A4* method);
- System.Array$$InternalArray__ICollection_Remove<AnimationOutputWeightProcessor.WeightInfo> | Address=12644600 | Signature=bool System_Array__InternalArray__ICollection_Remove_AnimationOutputWeightProcessor_WeightInfo_ (System_Array_o* __this, UnityEngine_Timeline_AnimationOutputWeightProcessor_WeightInfo_o item, const MethodInfo_C0F0F8* method);
- System.Array$$InternalArray__ICollection_Remove<AssetRecordManager.RecordData> | Address=12644684 | Signature=bool System_Array__InternalArray__ICollection_Remove_AssetRecordManager_RecordData_ (System_Array_o* __this, GOEngine_Implement_AssetRecordManager_RecordData_o item, const MethodInfo_C0F14C* method);
- System.Array$$InternalArray__ICollection_Remove<AttributeCollection.AttributeEntry> | Address=12644768 | Signature=bool System_Array__InternalArray__ICollection_Remove_AttributeCollection_AttributeEntry_ (System_Array_o* __this, System_ComponentModel_AttributeCollection_AttributeEntry_o item, const MethodInfo_C0F1A0* method);
- System.Array$$InternalArray__ICollection_Remove<AutoExposureRenderer.RendererData> | Address=12644852 | Signature=bool System_Array__InternalArray__ICollection_Remove_AutoExposureRenderer_RendererData_ (System_Array_o* __this, UnityEngine_Rendering_Universal_AutoExposureRenderer_RendererData_o item, const MethodInfo_C0F1F4* method);
- System.Array$$InternalArray__ICollection_Remove<BeforeRenderHelper.OrderBlock> | Address=12644936 | Signature=bool System_Array__InternalArray__ICollection_Remove_BeforeRenderHelper_OrderBlock_ (System_Array_o* __this, UnityEngine_BeforeRenderHelper_OrderBlock_o item, const MethodInfo_C0F248* method);
- System.Array$$InternalArray__ICollection_Remove<Camera.RenderRequest> | Address=12645020 | Signature=bool System_Array__InternalArray__ICollection_Remove_Camera_RenderRequest_ (System_Array_o* __this, UnityEngine_Camera_RenderRequest_o item, const MethodInfo_C0F29C* method);
- System.Array$$InternalArray__ICollection_Remove<CameraState.CustomBlendable> | Address=12645104 | Signature=bool System_Array__InternalArray__ICollection_Remove_CameraState_CustomBlendable_ (System_Array_o* __this, Cinemachine_CameraState_CustomBlendable_o item, const MethodInfo_C0F2F0* method);
- System.Array$$InternalArray__ICollection_Remove<CharMakeUpCtrl.MakeUpData> | Address=12645188 | Signature=bool System_Array__InternalArray__ICollection_Remove_CharMakeUpCtrl_MakeUpData_ (System_Array_o* __this, CharMakeUpCtrl_MakeUpData_o item, const MethodInfo_C0F344* method);
- System.Array$$InternalArray__ICollection_Remove<CharMakeUpCtrl.MakeUpTypePropIDs> | Address=12645272 | Signature=bool System_Array__InternalArray__ICollection_Remove_CharMakeUpCtrl_MakeUpTypePropIDs_ (System_Array_o* __this, CharMakeUpCtrl_MakeUpTypePropIDs_o item, const MethodInfo_C0F398* method);
- System.Array$$InternalArray__ICollection_Remove<CinemachineBlendListCamera.Instruction> | Address=12645356 | Signature=bool System_Array__InternalArray__ICollection_Remove_CinemachineBlendListCamera_Instruction_ (System_Array_o* __this, Cinemachine_CinemachineBlendListCamera_Instruction_o item, const MethodInfo_C0F3EC* method);
- System.Array$$InternalArray__ICollection_Remove<CinemachineBlenderSettings.CustomBlend> | Address=12645440 | Signature=bool System_Array__InternalArray__ICollection_Remove_CinemachineBlenderSettings_CustomBlend_ (System_Array_o* __this, Cinemachine_CinemachineBlenderSettings_CustomBlend_o item, const MethodInfo_C0F440* method);
- System.Array$$InternalArray__ICollection_Remove<CinemachineClearShot.Pair> | Address=12645524 | Signature=bool System_Array__InternalArray__ICollection_Remove_CinemachineClearShot_Pair_ (System_Array_o* __this, Cinemachine_CinemachineClearShot_Pair_o item, const MethodInfo_C0F494* method);
- System.Array$$InternalArray__ICollection_Remove<CinemachineFreeLook.Orbit> | Address=12645608 | Signature=bool System_Array__InternalArray__ICollection_Remove_CinemachineFreeLook_Orbit_ (System_Array_o* __this, Cinemachine_CinemachineFreeLook_Orbit_o item, const MethodInfo_C0F4E8* method);
- System.Array$$InternalArray__ICollection_Remove<CinemachinePath.Waypoint> | Address=12645692 | Signature=bool System_Array__InternalArray__ICollection_Remove_CinemachinePath_Waypoint_ (System_Array_o* __this, Cinemachine_CinemachinePath_Waypoint_o item, const MethodInfo_C0F53C* method);
- System.Array$$InternalArray__ICollection_Remove<CinemachineSmoothPath.Waypoint> | Address=12645776 | Signature=bool System_Array__InternalArray__ICollection_Remove_CinemachineSmoothPath_Waypoint_ (System_Array_o* __this, Cinemachine_CinemachineSmoothPath_Waypoint_o item, const MethodInfo_C0F590* method);
- System.Array$$InternalArray__ICollection_Remove<CinemachineStateDrivenCamera.HashPair> | Address=12645860 | Signature=bool System_Array__InternalArray__ICollection_Remove_CinemachineStateDrivenCamera_HashPair_ (System_Array_o* __this, Cinemachine_CinemachineStateDrivenCamera_HashPair_o item, const MethodInfo_C0F5E4* method);
- System.Array$$InternalArray__ICollection_Remove<CinemachineStateDrivenCamera.Instruction> | Address=12645944 | Signature=bool System_Array__InternalArray__ICollection_Remove_CinemachineStateDrivenCamera_Instruction_ (System_Array_o* __this, Cinemachine_CinemachineStateDrivenCamera_Instruction_o item, const MethodInfo_C0F638* method);
- System.Array$$InternalArray__ICollection_Remove<CinemachineStateDrivenCamera.ParentHash> | Address=12646028 | Signature=bool System_Array__InternalArray__ICollection_Remove_CinemachineStateDrivenCamera_ParentHash_ (System_Array_o* __this, Cinemachine_CinemachineStateDrivenCamera_ParentHash_o item, const MethodInfo_C0F68C* method);
- System.Array$$InternalArray__ICollection_Remove<CinemachineTargetGroup.Target> | Address=12646112 | Signature=bool System_Array__InternalArray__ICollection_Remove_CinemachineTargetGroup_Target_ (System_Array_o* __this, Cinemachine_CinemachineTargetGroup_Target_o item, const MethodInfo_C0F6E0* method);
- System.Array$$InternalArray__ICollection_Remove<CodePointIndexer.TableRange> | Address=12646196 | Signature=bool System_Array__InternalArray__ICollection_Remove_CodePointIndexer_TableRange_ (System_Array_o* __this, Mono_Globalization_Unicode_CodePointIndexer_TableRange_o item, const MethodInfo_C0F734* method);
- System.Array$$InternalArray__ICollection_Remove<CookieTokenizer.RecognizedAttribute> | Address=12646280 | Signature=bool System_Array__InternalArray__ICollection_Remove_CookieTokenizer_RecognizedAttribute_ (System_Array_o* __this, System_Net_CookieTokenizer_RecognizedAttribute_o item, const MethodInfo_C0F788* method);
- System.Array$$InternalArray__ICollection_Remove<CurveMeshBuilder.CurveSegment2D> | Address=12646364 | Signature=bool System_Array__InternalArray__ICollection_Remove_CurveMeshBuilder_CurveSegment2D_ (System_Array_o* __this, CurveMeshBuilder_CurveSegment2D_o item, const MethodInfo_C0F7DC* method);
- System.Array$$InternalArray__ICollection_Remove<D.LogInfo> | Address=12646448 | Signature=bool System_Array__InternalArray__ICollection_Remove_D_LogInfo_ (System_Array_o* __this, D_LogInfo_o item, const MethodInfo_C0F830* method);
- System.Array$$InternalArray__ICollection_Remove<DataError.ColumnError> | Address=12646532 | Signature=bool System_Array__InternalArray__ICollection_Remove_DataError_ColumnError_ (System_Array_o* __this, System_Data_DataError_ColumnError_o item, const MethodInfo_C0F884* method);
- System.Array$$InternalArray__ICollection_Remove<DeepReflection.PathStep> | Address=12646616 | Signature=bool System_Array__InternalArray__ICollection_Remove_DeepReflection_PathStep_ (System_Array_o* __this, Sirenix_Utilities_DeepReflection_PathStep_o item, const MethodInfo_C0F8D8* method);
- System.Array$$InternalArray__ICollection_Remove<DeferredLights.DrawCall> | Address=12646700 | Signature=bool System_Array__InternalArray__ICollection_Remove_DeferredLights_DrawCall_ (System_Array_o* __this, UnityEngine_Rendering_Universal_Internal_DeferredLights_DrawCall_o item, const MethodInfo_C0F92C* method);
- System.Array$$InternalArray__ICollection_Remove<DeferredShaderData.ComputeBufferInfo> | Address=12646784 | Signature=bool System_Array__InternalArray__ICollection_Remove_DeferredShaderData_ComputeBufferInfo_ (System_Array_o* __this, UnityEngine_Rendering_Universal_DeferredShaderData_ComputeBufferInfo_o item, const MethodInfo_C0F980* method);
- System.Array$$InternalArray__ICollection_Remove<DeferredTiler.PrePunctualLight> | Address=12646868 | Signature=bool System_Array__InternalArray__ICollection_Remove_DeferredTiler_PrePunctualLight_ (System_Array_o* __this, UnityEngine_Rendering_Universal_Internal_DeferredTiler_PrePunctualLight_o item, const MethodInfo_C0F9D4* method);
- System.Array$$InternalArray__ICollection_Remove<ExpressionParser.ReservedWords> | Address=12646952 | Signature=bool System_Array__InternalArray__ICollection_Remove_ExpressionParser_ReservedWords_ (System_Array_o* __this, System_Data_ExpressionParser_ReservedWords_o item, const MethodInfo_C0FA28* method);
- System.Array$$InternalArray__ICollection_Remove<ExtensionRegistry.ExtensionIntPair> | Address=12647036 | Signature=bool System_Array__InternalArray__ICollection_Remove_ExtensionRegistry_ExtensionIntPair_ (System_Array_o* __this, Google_ProtocolBuffers_ExtensionRegistry_ExtensionIntPair_o item, const MethodInfo_C0FA7C* method);
- System.Array$$InternalArray__ICollection_Remove<FastDepthOfFieldRenderer.LayerDef> | Address=12647120 | Signature=bool System_Array__InternalArray__ICollection_Remove_FastDepthOfFieldRenderer_LayerDef_ (System_Array_o* __this, UnityEngine_Rendering_Universal_FastDepthOfFieldRenderer_LayerDef_o item, const MethodInfo_C0FAD0* method);
- System.Array$$InternalArray__ICollection_Remove<FormatterLocator.FormatterInfo> | Address=12647204 | Signature=bool System_Array__InternalArray__ICollection_Remove_FormatterLocator_FormatterInfo_ (System_Array_o* __this, Sirenix_Serialization_FormatterLocator_FormatterInfo_o item, const MethodInfo_C0FB24* method);
- System.Array$$InternalArray__ICollection_Remove<FormatterLocator.FormatterLocatorInfo> | Address=12647288 | Signature=bool System_Array__InternalArray__ICollection_Remove_FormatterLocator_FormatterLocatorInfo_ (System_Array_o* __this, Sirenix_Serialization_FormatterLocator_FormatterLocatorInfo_o item, const MethodInfo_C0FB78* method);
- System.Array$$InternalArray__ICollection_Remove<GOEEntityMoveToSync.MoveSyncPacket> | Address=12647372 | Signature=bool System_Array__InternalArray__ICollection_Remove_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_C0FBCC* method);
- System.Array$$InternalArray__ICollection_Remove<GameClientLog.LogInfo> | Address=12647456 | Signature=bool System_Array__InternalArray__ICollection_Remove_GameClientLog_LogInfo_ (System_Array_o* __this, GOEGame_GameClientLog_LogInfo_o item, const MethodInfo_C0FC20* method);
- System.Array$$InternalArray__ICollection_Remove<Hashtable.bucket> | Address=12647540 | Signature=bool System_Array__InternalArray__ICollection_Remove_Hashtable_bucket_ (System_Array_o* __this, System_Collections_Hashtable_bucket_o item, const MethodInfo_C0FC74* method);
- System.Array$$InternalArray__ICollection_Remove<HeadingTracker.Item> | Address=12647624 | Signature=bool System_Array__InternalArray__ICollection_Remove_HeadingTracker_Item_ (System_Array_o* __this, Cinemachine_Utility_HeadingTracker_Item_o item, const MethodInfo_C0FCC8* method);
- System.Array$$InternalArray__ICollection_Remove<LightUtility.ParametricLightMeshVertex> | Address=12647708 | Signature=bool System_Array__InternalArray__ICollection_Remove_LightUtility_ParametricLightMeshVertex_ (System_Array_o* __this, UnityEngine_Experimental_Rendering_Universal_LightUtility_ParametricLightMeshVertex_o item, const MethodInfo_C0FD1C* method);
- System.Array$$InternalArray__ICollection_Remove<LightUtility.SpriteLightMeshVertex> | Address=12647792 | Signature=bool System_Array__InternalArray__ICollection_Remove_LightUtility_SpriteLightMeshVertex_ (System_Array_o* __this, UnityEngine_Experimental_Rendering_Universal_LightUtility_SpriteLightMeshVertex_o item, const MethodInfo_C0FD70* method);
- System.Array$$InternalArray__ICollection_Remove<LodDisUpdater.HandleData> | Address=12647876 | Signature=bool System_Array__InternalArray__ICollection_Remove_LodDisUpdater_HandleData_ (System_Array_o* __this, XXE_LodDisUpdater_HandleData_o item, const MethodInfo_C0FDC4* method);
- System.Array$$InternalArray__ICollection_Remove<LodDisUpdater.Lod> | Address=12647960 | Signature=bool System_Array__InternalArray__ICollection_Remove_LodDisUpdater_Lod_ (System_Array_o* __this, XXE_LodDisUpdater_Lod_o item, const MethodInfo_C0FE18* method);
- System.Array$$InternalArray__ICollection_Remove<LodDisUpdater.LodCheckResult> | Address=12648044 | Signature=bool System_Array__InternalArray__ICollection_Remove_LodDisUpdater_LodCheckResult_ (System_Array_o* __this, XXE_LodDisUpdater_LodCheckResult_o item, const MethodInfo_C0FE6C* method);
- System.Array$$InternalArray__ICollection_Remove<LodGroupBase.LodLevel> | Address=12648128 | Signature=bool System_Array__InternalArray__ICollection_Remove_LodGroupBase_LodLevel_ (System_Array_o* __this, XXE_LodGroupBase_LodLevel_o item, const MethodInfo_C0FEC0* method);
- System.Array$$InternalArray__ICollection_Remove<LodGroupBase.LodObj> | Address=12648212 | Signature=bool System_Array__InternalArray__ICollection_Remove_LodGroupBase_LodObj_ (System_Array_o* __this, XXE_LodGroupBase_LodObj_o item, const MethodInfo_C0FF14* method);
- System.Array$$InternalArray__ICollection_Remove<LookAtController.LookLimitedData> | Address=12648296 | Signature=bool System_Array__InternalArray__ICollection_Remove_LookAtController_LookLimitedData_ (System_Array_o* __this, LookAtController_LookLimitedData_o item, const MethodInfo_C0FF68* method);
- System.Array$$InternalArray__ICollection_Remove<NoiseSettings.TransformNoiseParams> | Address=12648380 | Signature=bool System_Array__InternalArray__ICollection_Remove_NoiseSettings_TransformNoiseParams_ (System_Array_o* __this, Cinemachine_NoiseSettings_TransformNoiseParams_o item, const MethodInfo_C0FFBC* method);
- System.Array$$InternalArray__ICollection_Remove<OptData3D8Bit.LayerBuf> | Address=12648464 | Signature=bool System_Array__InternalArray__ICollection_Remove_OptData3D8Bit_LayerBuf_ (System_Array_o* __this, OptData3D8Bit_LayerBuf_o item, const MethodInfo_C10010* method);
- System.Array$$InternalArray__ICollection_Remove<ParameterizedStrings.FormatParam> | Address=12648548 | Signature=bool System_Array__InternalArray__ICollection_Remove_ParameterizedStrings_FormatParam_ (System_Array_o* __this, System_ParameterizedStrings_FormatParam_o item, const MethodInfo_C10064* method);
- System.Array$$InternalArray__ICollection_Remove<ParticleSystem.Particle> | Address=12648632 | Signature=bool System_Array__InternalArray__ICollection_Remove_ParticleSystem_Particle_ (System_Array_o* __this, UnityEngine_ParticleSystem_Particle_o item, const MethodInfo_C100B8* method);
- System.Array$$InternalArray__ICollection_Remove<RegexCharClass.LowerCaseMapping> | Address=12648716 | Signature=bool System_Array__InternalArray__ICollection_Remove_RegexCharClass_LowerCaseMapping_ (System_Array_o* __this, System_Text_RegularExpressions_RegexCharClass_LowerCaseMapping_o item, const MethodInfo_C1010C* method);
- System.Array$$InternalArray__ICollection_Remove<RenderGraph.CompiledPassInfo> | Address=12648800 | Signature=bool System_Array__InternalArray__ICollection_Remove_RenderGraph_CompiledPassInfo_ (System_Array_o* __this, UnityEngine_Experimental_Rendering_RenderGraphModule_RenderGraph_CompiledPassInfo_o item, const MethodInfo_C10160* method);
- System.Array$$InternalArray__ICollection_Remove<RenderGraph.CompiledResourceInfo> | Address=12648884 | Signature=bool System_Array__InternalArray__ICollection_Remove_RenderGraph_CompiledResourceInfo_ (System_Array_o* __this, UnityEngine_Experimental_Rendering_RenderGraphModule_RenderGraph_CompiledResourceInfo_o item, const MethodInfo_C101B4* method);
- System.Array$$InternalArray__ICollection_Remove<RenderGraphDebugData.PassDebugData> | Address=12648968 | Signature=bool System_Array__InternalArray__ICollection_Remove_RenderGraphDebugData_PassDebugData_ (System_Array_o* __this, UnityEngine_Experimental_Rendering_RenderGraphModule_RenderGraphDebugData_PassDebugData_o item, const MethodInfo_C10208* method);
- System.Array$$InternalArray__ICollection_Remove<RenderGraphDebugData.ResourceDebugData> | Address=12649052 | Signature=bool System_Array__InternalArray__ICollection_Remove_RenderGraphDebugData_ResourceDebugData_ (System_Array_o* __this, UnityEngine_Experimental_Rendering_RenderGraphModule_RenderGraphDebugData_ResourceDebugData_o item, const MethodInfo_C1025C* method);
- System.Array$$InternalArray__ICollection_Remove<RenderGraphResourceRegistry.RendererListResource> | Address=12649136 | Signature=bool System_Array__InternalArray__ICollection_Remove_RenderGraphResourceRegistry_RendererListResource_ (System_Array_o* __this, UnityEngine_Experimental_Rendering_RenderGraphModule_RenderGraphResourceRegistry_RendererListResource_o item, const MethodInfo_C102B0* method);
- System.Array$$InternalArray__ICollection_Remove<RuntimeManager.LoadedBank> | Address=12649220 | Signature=bool System_Array__InternalArray__ICollection_Remove_RuntimeManager_LoadedBank_ (System_Array_o* __this, FMODUnity_RuntimeManager_LoadedBank_o item, const MethodInfo_C10304* method);
- System.Array$$InternalArray__ICollection_Remove<SendMouseEvents.HitInfo> | Address=12649304 | Signature=bool System_Array__InternalArray__ICollection_Remove_SendMouseEvents_HitInfo_ (System_Array_o* __this, UnityEngine_SendMouseEvents_HitInfo_o item, const MethodInfo_C10358* method);
- System.Array$$InternalArray__ICollection_Remove<SequenceNode.SequenceConstructPosContext> | Address=12649388 | Signature=bool System_Array__InternalArray__ICollection_Remove_SequenceNode_SequenceConstructPosContext_ (System_Array_o* __this, System_Xml_Schema_SequenceNode_SequenceConstructPosContext_o item, const MethodInfo_C103AC* method);
- System.Array$$InternalArray__ICollection_Remove<ShaderInput.LightData> | Address=12649472 | Signature=bool System_Array__InternalArray__ICollection_Remove_ShaderInput_LightData_ (System_Array_o* __this, UnityEngine_Rendering_Universal_ShaderInput_LightData_o item, const MethodInfo_C10400* method);
- System.Array$$InternalArray__ICollection_Remove<ShaderInput.ShadowData> | Address=12649556 | Signature=bool System_Array__InternalArray__ICollection_Remove_ShaderInput_ShadowData_ (System_Array_o* __this, UnityEngine_Rendering_Universal_ShaderInput_ShadowData_o item, const MethodInfo_C10454* method);
- System.Array$$InternalArray__ICollection_Remove<ShadowUtility.Edge> | Address=12649640 | Signature=bool System_Array__InternalArray__ICollection_Remove_ShadowUtility_Edge_ (System_Array_o* __this, UnityEngine_Experimental_Rendering_Universal_ShadowUtility_Edge_o item, const MethodInfo_C104A8* method);
- System.Array$$InternalArray__ICollection_Remove<Socket.WSABUF> | Address=12649724 | Signature=bool System_Array__InternalArray__ICollection_Remove_Socket_WSABUF_ (System_Array_o* __this, System_Net_Sockets_Socket_WSABUF_o item, const MethodInfo_C104FC* method);
- System.Array$$InternalArray__ICollection_Remove<SpriteLibrary.StringAndHash> | Address=12649808 | Signature=bool System_Array__InternalArray__ICollection_Remove_SpriteLibrary_StringAndHash_ (System_Array_o* __this, UnityEngine_Experimental_U2D_Animation_SpriteLibrary_StringAndHash_o item, const MethodInfo_C10550* method);
- System.Array$$InternalArray__ICollection_Remove<TMP_Text.UnicodeChar> | Address=12649892 | Signature=bool System_Array__InternalArray__ICollection_Remove_TMP_Text_UnicodeChar_ (System_Array_o* __this, TMPro_TMP_Text_UnicodeChar_o item, const MethodInfo_C105A4* method);
- System.Array$$InternalArray__ICollection_Remove<TcpClient.MsgLogInfo> | Address=12649976 | Signature=bool System_Array__InternalArray__ICollection_Remove_TcpClient_MsgLogInfo_ (System_Array_o* __this, GOEGame_TcpClient_MsgLogInfo_o item, const MethodInfo_C105F8* method);
- System.Array$$InternalArray__ICollection_Remove<TexturePacker_JsonArray.Frame> | Address=12650060 | Signature=bool System_Array__InternalArray__ICollection_Remove_TexturePacker_JsonArray_Frame_ (System_Array_o* __this, TMPro_SpriteAssetUtilities_TexturePacker_JsonArray_Frame_o item, const MethodInfo_C1064C* method);
- System.Array$$InternalArray__ICollection_Remove<TimeNotificationBehaviour.NotificationEntry> | Address=12650144 | Signature=bool System_Array__InternalArray__ICollection_Remove_TimeNotificationBehaviour_NotificationEntry_ (System_Array_o* __this, UnityEngine_Timeline_TimeNotificationBehaviour_NotificationEntry_o item, const MethodInfo_C106A0* method);
- System.Array$$InternalArray__ICollection_Remove<TimeSpanParse.TimeSpanToken> | Address=12650228 | Signature=bool System_Array__InternalArray__ICollection_Remove_TimeSpanParse_TimeSpanToken_ (System_Array_o* __this, System_Globalization_TimeSpanParse_TimeSpanToken_o item, const MethodInfo_C106F4* method);
- System.Array$$InternalArray__ICollection_Remove<TimelineHelper.EffectData> | Address=12650312 | Signature=bool System_Array__InternalArray__ICollection_Remove_TimelineHelper_EffectData_ (System_Array_o* __this, GOEGame_TimeLine_TimelineHelper_EffectData_o item, const MethodInfo_C10748* method);
- System.Array$$InternalArray__ICollection_Remove<UmAlQuraCalendar.DateMapping> | Address=12650396 | Signature=bool System_Array__InternalArray__ICollection_Remove_UmAlQuraCalendar_DateMapping_ (System_Array_o* __this, System_Globalization_UmAlQuraCalendar_DateMapping_o item, const MethodInfo_C1079C* method);
- System.Array$$InternalArray__ICollection_Remove<UnitySynchronizationContext.WorkRequest> | Address=12650480 | Signature=bool System_Array__InternalArray__ICollection_Remove_UnitySynchronizationContext_WorkRequest_ (System_Array_o* __this, UnityEngine_UnitySynchronizationContext_WorkRequest_o item, const MethodInfo_C107F0* method);
- System.Array$$InternalArray__ICollection_Remove<Uri.UriScheme> | Address=12650564 | Signature=bool System_Array__InternalArray__ICollection_Remove_Uri_UriScheme_ (System_Array_o* __this, Mono_Security_Uri_UriScheme_o item, const MethodInfo_C10844* method);
- System.Array$$InternalArray__ICollection_Remove<XmlEventCache.XmlEvent> | Address=12650648 | Signature=bool System_Array__InternalArray__ICollection_Remove_XmlEventCache_XmlEvent_ (System_Array_o* __this, System_Xml_XmlEventCache_XmlEvent_o item, const MethodInfo_C10898* method);
- System.Array$$InternalArray__ICollection_Remove<XmlNamespaceManager.NamespaceDeclaration> | Address=12650732 | Signature=bool System_Array__InternalArray__ICollection_Remove_XmlNamespaceManager_NamespaceDeclaration_ (System_Array_o* __this, System_Xml_XmlNamespaceManager_NamespaceDeclaration_o item, const MethodInfo_C108EC* method);
- System.Array$$InternalArray__ICollection_Remove<XmlNodeReaderNavigator.VirtualAttribute> | Address=12650816 | Signature=bool System_Array__InternalArray__ICollection_Remove_XmlNodeReaderNavigator_VirtualAttribute_ (System_Array_o* __this, System_Xml_XmlNodeReaderNavigator_VirtualAttribute_o item, const MethodInfo_C10940* method);
- System.Array$$InternalArray__ICollection_Remove<XmlSchemaObjectTable.XmlSchemaObjectEntry> | Address=12650900 | Signature=bool System_Array__InternalArray__ICollection_Remove_XmlSchemaObjectTable_XmlSchemaObjectEntry_ (System_Array_o* __this, System_Xml_Schema_XmlSchemaObjectTable_XmlSchemaObjectEntry_o item, const MethodInfo_C10994* method);
- System.Array$$InternalArray__ICollection_Remove<XmlSqlBinaryReader.AttrInfo> | Address=12650984 | Signature=bool System_Array__InternalArray__ICollection_Remove_XmlSqlBinaryReader_AttrInfo_ (System_Array_o* __this, System_Xml_XmlSqlBinaryReader_AttrInfo_o item, const MethodInfo_C109E8* method);
- System.Array$$InternalArray__ICollection_Remove<XmlSqlBinaryReader.ElemInfo> | Address=12651068 | Signature=bool System_Array__InternalArray__ICollection_Remove_XmlSqlBinaryReader_ElemInfo_ (System_Array_o* __this, System_Xml_XmlSqlBinaryReader_ElemInfo_o item, const MethodInfo_C10A3C* method);
- System.Array$$InternalArray__ICollection_Remove<XmlSqlBinaryReader.QName> | Address=12651152 | Signature=bool System_Array__InternalArray__ICollection_Remove_XmlSqlBinaryReader_QName_ (System_Array_o* __this, System_Xml_XmlSqlBinaryReader_QName_o item, const MethodInfo_C10A90* method);
- System.Array$$InternalArray__ICollection_Remove<XmlTextReaderImpl.ParsingState> | Address=12651236 | Signature=bool System_Array__InternalArray__ICollection_Remove_XmlTextReaderImpl_ParsingState_ (System_Array_o* __this, System_Xml_XmlTextReaderImpl_ParsingState_o item, const MethodInfo_C10AE4* method);
- System.Array$$InternalArray__ICollection_Remove<XmlTextWriter.Namespace> | Address=12651320 | Signature=bool System_Array__InternalArray__ICollection_Remove_XmlTextWriter_Namespace_ (System_Array_o* __this, System_Xml_XmlTextWriter_Namespace_o item, const MethodInfo_C10B38* method);
- System.Array$$InternalArray__ICollection_Remove<XmlTextWriter.TagInfo> | Address=12651404 | Signature=bool System_Array__InternalArray__ICollection_Remove_XmlTextWriter_TagInfo_ (System_Array_o* __this, System_Xml_XmlTextWriter_TagInfo_o item, const MethodInfo_C10B8C* method);
- System.Array$$InternalArray__ICollection_Remove<XmlWellFormedWriter.AttrName> | Address=12651488 | Signature=bool System_Array__InternalArray__ICollection_Remove_XmlWellFormedWriter_AttrName_ (System_Array_o* __this, System_Xml_XmlWellFormedWriter_AttrName_o item, const MethodInfo_C10BE0* method);
- System.Array$$InternalArray__ICollection_Remove<XmlWellFormedWriter.ElementScope> | Address=12651572 | Signature=bool System_Array__InternalArray__ICollection_Remove_XmlWellFormedWriter_ElementScope_ (System_Array_o* __this, System_Xml_XmlWellFormedWriter_ElementScope_o item, const MethodInfo_C10C34* method);
- System.Array$$InternalArray__ICollection_Remove<XmlWellFormedWriter.Namespace> | Address=12651656 | Signature=bool System_Array__InternalArray__ICollection_Remove_XmlWellFormedWriter_Namespace_ (System_Array_o* __this, System_Xml_XmlWellFormedWriter_Namespace_o item, const MethodInfo_C10C88* method);
- System.Array$$InternalArray__ICollection_Remove<AutoExposureRenderer.Renderer.BufferData> | Address=12651740 | Signature=bool System_Array__InternalArray__ICollection_Remove_AutoExposureRenderer_Renderer_BufferData_ (System_Array_o* __this, UnityEngine_Rendering_Universal_AutoExposureRenderer_Renderer_BufferData_o item, const MethodInfo_C10CDC* method);
- System.Array$$InternalArray__ICollection_Remove<BindingRestrictions.TestBuilder.AndNode> | Address=12651824 | Signature=bool System_Array__InternalArray__ICollection_Remove_BindingRestrictions_TestBuilder_AndNode_ (System_Array_o* __this, System_Dynamic_BindingRestrictions_TestBuilder_AndNode_o item, const MethodInfo_C10D30* method);
- System.Array$$InternalArray__ICollection_Remove<FacetsChecker.FacetsCompiler.Map> | Address=12651908 | Signature=bool System_Array__InternalArray__ICollection_Remove_FacetsChecker_FacetsCompiler_Map_ (System_Array_o* __this, System_Xml_Schema_FacetsChecker_FacetsCompiler_Map_o item, const MethodInfo_C10D84* method);
- System.Array$$InternalArray__ICollection_Remove<InstructionList.DebugView.InstructionView> | Address=12651992 | Signature=bool System_Array__InternalArray__ICollection_Remove_InstructionList_DebugView_InstructionView_ (System_Array_o* __this, System_Linq_Expressions_Interpreter_InstructionList_DebugView_InstructionView_o item, const MethodInfo_C10DD8* method);
- System.Array$$InternalArray__ICollection_Remove<TargetPositionCache.CacheCurve.Item> | Address=12652076 | Signature=bool System_Array__InternalArray__ICollection_Remove_TargetPositionCache_CacheCurve_Item_ (System_Array_o* __this, Cinemachine_TargetPositionCache_CacheCurve_Item_o item, const MethodInfo_C10E2C* method);
- System.Array$$InternalArray__ICollection_Remove<TargetPositionCache.CacheEntry.RecordingItem> | Address=12652160 | Signature=bool System_Array__InternalArray__ICollection_Remove_TargetPositionCache_CacheEntry_RecordingItem_ (System_Array_o* __this, Cinemachine_TargetPositionCache_CacheEntry_RecordingItem_o item, const MethodInfo_C10E80* method);
- System.Array$$InternalArray__ICollection_Remove<TerrainUtility.TerrainMap.TileCoord> | Address=12652244 | Signature=bool System_Array__InternalArray__ICollection_Remove_TerrainUtility_TerrainMap_TileCoord_ (System_Array_o* __this, UnityEngine_Experimental_TerrainAPI_TerrainUtility_TerrainMap_TileCoord_o item, const MethodInfo_C10ED4* method);
- System.Array$$InternalArray__ICollection_Remove<UniversalRenderPipeline.UICameraCtrl.Data> | Address=12652328 | Signature=bool System_Array__InternalArray__ICollection_Remove_UniversalRenderPipeline_UICameraCtrl_Data_ (System_Array_o* __this, UnityEngine_Rendering_Universal_UniversalRenderPipeline_UICameraCtrl_Data_o item, const MethodInfo_C10F28* method);
- System.Array$$InternalArray__ICollection_Contains<GOEEntityMoveToSync.MoveSyncPacket> | Address=12545392 | Signature=bool System_Array__InternalArray__ICollection_Contains_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_BF6D70* method);
- System.Array$$InternalArray__ICollection_CopyTo<GOEEntityMoveToSync.MoveSyncPacket> | Address=12609128 | Signature=void System_Array__InternalArray__ICollection_CopyTo_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t arrayIndex, const MethodInfo_C06668* method);
- System.Array$$InternalArray__IReadOnlyList_get_Item<GOEEntityMoveToSync.MoveSyncPacket> | Address=12837448 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Array__InternalArray__IReadOnlyList_get_Item_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, int32_t index, const MethodInfo_C3E248* method);
- System.Array$$InternalArray__Insert<GOEEntityMoveToSync.MoveSyncPacket> | Address=13498336 | Signature=void System_Array__InternalArray__Insert_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, int32_t index, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_CDF7E0* method);
- System.Array$$InternalArray__RemoveAt | Address=24162028 | Signature=void System_Array__InternalArray__RemoveAt (System_Array_o* __this, int32_t index, const MethodInfo* method);
- System.Array$$InternalArray__IndexOf<GOEEntityMoveToSync.MoveSyncPacket> | Address=16572860 | Signature=int32_t System_Array__InternalArray__IndexOf_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_FCE1BC* method);
- System.Array$$InternalArray__get_Item<GOEEntityMoveToSync.MoveSyncPacket> | Address=13573752 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Array__InternalArray__get_Item_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, int32_t index, const MethodInfo_CF1E78* method);
- System.Array$$InternalArray__set_Item<GOEEntityMoveToSync.MoveSyncPacket> | Address=14742848 | Signature=void System_Array__InternalArray__set_Item_GOEEntityMoveToSync_MoveSyncPacket_ (System_Array_o* __this, int32_t index, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o item, const MethodInfo_E0F540* method);
- System.Array$$IndexOfImpl<GOEEntityMoveToSync.MoveSyncPacket> | Address=13159972 | Signature=int32_t System_Array__IndexOfImpl_GOEEntityMoveToSync_MoveSyncPacket_ (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, int32_t startIndex, int32_t count, const MethodInfo_C8CE24* method);
- System.Array$$LastIndexOfImpl<GOEEntityMoveToSync.MoveSyncPacket> | Address=22944588 | Signature=int32_t System_Array__LastIndexOfImpl_GOEEntityMoveToSync_MoveSyncPacket_ (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o value, int32_t startIndex, int32_t count, const MethodInfo_15E1B4C* method);
- System.Array$$UnsafeLoad<GOEEntityMoveToSync.MoveSyncPacket> | Address=12991192 | Signature=GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o System_Array__UnsafeLoad_GOEEntityMoveToSync_MoveSyncPacket_ (GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_array* array, int32_t index, const MethodInfo_C63AD8* method);
- System.Action<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=24516696 | Signature=void System_Action_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Action_T__o* __this, Il2CppObject* object, intptr_t method, const MethodInfo_1761858* method);
- System.Action<GOEEntityMoveToSync.MoveSyncPacket>$$Invoke | Address=24516712 | Signature=void System_Action_GOEEntityMoveToSync_MoveSyncPacket___Invoke (System_Action_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o obj, const MethodInfo_1761868* method);
- System.Action<GOEEntityMoveToSync.MoveSyncPacket>$$BeginInvoke | Address=24517484 | Signature=System_IAsyncResult_o* System_Action_GOEEntityMoveToSync_MoveSyncPacket___BeginInvoke (System_Action_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o obj, System_AsyncCallback_o* callback, Il2CppObject* object, const MethodInfo_1761B6C* method);
- System.Action<GOEEntityMoveToSync.MoveSyncPacket>$$EndInvoke | Address=24517628 | Signature=void System_Action_GOEEntityMoveToSync_MoveSyncPacket___EndInvoke (System_Action_T__o* __this, System_IAsyncResult_o* result, const MethodInfo_1761BFC* method);
- System.Comparison<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=32493112 | Signature=void System_Comparison_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Comparison_T__o* __this, Il2CppObject* object, intptr_t method, const MethodInfo_1EFCE38* method);
- System.Comparison<GOEEntityMoveToSync.MoveSyncPacket>$$Invoke | Address=32493128 | Signature=int32_t System_Comparison_GOEEntityMoveToSync_MoveSyncPacket___Invoke (System_Comparison_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o x, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o y, const MethodInfo_1EFCE48* method);
- System.Comparison<GOEEntityMoveToSync.MoveSyncPacket>$$BeginInvoke | Address=32494132 | Signature=System_IAsyncResult_o* System_Comparison_GOEEntityMoveToSync_MoveSyncPacket___BeginInvoke (System_Comparison_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o x, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o y, System_AsyncCallback_o* callback, Il2CppObject* object, const MethodInfo_1EFD234* method);
- System.Comparison<GOEEntityMoveToSync.MoveSyncPacket>$$EndInvoke | Address=32494300 | Signature=int32_t System_Comparison_GOEEntityMoveToSync_MoveSyncPacket___EndInvoke (System_Comparison_T__o* __this, System_IAsyncResult_o* result, const MethodInfo_1EFD2DC* method);
- System.Predicate<GOEEntityMoveToSync.MoveSyncPacket>$$.ctor | Address=23276664 | Signature=void System_Predicate_GOEEntityMoveToSync_MoveSyncPacket____ctor (System_Predicate_T__o* __this, Il2CppObject* object, intptr_t method, const MethodInfo_1632C78* method);
- System.Predicate<GOEEntityMoveToSync.MoveSyncPacket>$$Invoke | Address=23276680 | Signature=bool System_Predicate_GOEEntityMoveToSync_MoveSyncPacket___Invoke (System_Predicate_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o obj, const MethodInfo_1632C88* method);
- System.Predicate<GOEEntityMoveToSync.MoveSyncPacket>$$BeginInvoke | Address=23277464 | Signature=System_IAsyncResult_o* System_Predicate_GOEEntityMoveToSync_MoveSyncPacket___BeginInvoke (System_Predicate_T__o* __this, GOEngine_Implement_GOEEntityMoveToSync_MoveSyncPacket_o obj, System_AsyncCallback_o* callback, Il2CppObject* object, const MethodInfo_1632F98* method);
- System.Predicate<GOEEntityMoveToSync.MoveSyncPacket>$$EndInvoke | Address=23277608 | Signature=bool System_Predicate_GOEEntityMoveToSync_MoveSyncPacket___EndInvoke (System_Predicate_T__o* __this, System_IAsyncResult_o* result, const MethodInfo_1633028* method);
- System.ArraySegment.ArraySegmentEnumerator<byte>$$MoveNext | Address=24683388 | Signature=bool System_ArraySegment_ArraySegmentEnumerator_byte___MoveNext (System_ArraySegment_ArraySegmentEnumerator_T__o* __this, const MethodInfo_178A37C* method);
- System.ArraySegment.ArraySegmentEnumerator<object>$$MoveNext | Address=24683820 | Signature=bool System_ArraySegment_ArraySegmentEnumerator_object___MoveNext (System_ArraySegment_ArraySegmentEnumerator_T__o* __this, const MethodInfo_178A52C* method);
- System.ArraySegment<byte>$$System.Collections.Generic.IList<T>.RemoveAt | Address=24686024 | Signature=void System_ArraySegment_byte___System_Collections_Generic_IList_T__RemoveAt (System_ArraySegment_byte__o __this, int32_t index, const MethodInfo_178ADC8* method);
- System.ArraySegment<object>$$System.Collections.Generic.IList<T>.RemoveAt | Address=24689364 | Signature=void System_ArraySegment_object___System_Collections_Generic_IList_T__RemoveAt (System_ArraySegment_T__o __this, int32_t index, const MethodInfo_178BAD4* method);
- System.ArraySegment<byte>$$System.Collections.Generic.ICollection<T>.Remove | Address=24686828 | Signature=bool System_ArraySegment_byte___System_Collections_Generic_ICollection_T__Remove (System_ArraySegment_byte__o __this, uint8_t item, const MethodInfo_178B0EC* method);
- System.ArraySegment<object>$$System.Collections.Generic.ICollection<T>.Remove | Address=24690168 | Signature=bool System_ArraySegment_object___System_Collections_Generic_ICollection_T__Remove (System_ArraySegment_T__o __this, Il2CppObject* item, const MethodInfo_178BDF8* method);
- System.CharEnumerator$$MoveNext | Address=17440940 | Signature=bool System_CharEnumerator__MoveNext (System_CharEnumerator_o* __this, const MethodInfo* method);
- System.Exception$$remove_SerializeObjectState | Address=20033292 | Signature=void System_Exception__remove_SerializeObjectState (System_Exception_o* __this, System_EventHandler_SafeSerializationEventArgs__o* value, const MethodInfo* method);
- System.GC$$RemoveMemoryPressure | Address=20110996 | Signature=void System_GC__RemoveMemoryPressure (int64_t bytesAllocated, const MethodInfo* method);
- System.__DTString$$RemoveTrailingInQuoteSpaces | Address=31660072 | Signature=void System___DTString__RemoveTrailingInQuoteSpaces (System___DTString_o __this, const MethodInfo* method);
- System.__DTString$$RemoveLeadingInQuoteSpaces | Address=31660412 | Signature=void System___DTString__RemoveLeadingInQuoteSpaces (System___DTString_o __this, const MethodInfo* method);
- System.String$$Remove | Address=32274584 | Signature=System_String_o* System_String__Remove (System_String_o* __this, int32_t startIndex, int32_t count, const MethodInfo* method);
- System.String$$Remove | Address=32274972 | Signature=System_String_o* System_String__Remove (System_String_o* __this, int32_t startIndex, const MethodInfo* method);
- System.AppDomain$$remove_AssemblyLoad | Address=24135344 | Signature=void System_AppDomain__remove_AssemblyLoad (System_AppDomain_o* __this, System_AssemblyLoadEventHandler_o* value, const MethodInfo* method);
- System.AppDomain$$remove_DomainUnload | Address=24135664 | Signature=void System_AppDomain__remove_DomainUnload (System_AppDomain_o* __this, System_EventHandler_o* value, const MethodInfo* method);
- System.AppDomain$$remove_UnhandledException | Address=24135984 | Signature=void System_AppDomain__remove_UnhandledException (System_AppDomain_o* __this, System_UnhandledExceptionEventHandler_o* value, const MethodInfo* method);
- System.Console.WindowsConsole$$RemoveCtrlHandler | Address=20994316 | Signature=void System_Console_WindowsConsole__RemoveCtrlHandler (const MethodInfo* method);
- System.Console$$MoveBufferArea | Address=22207248 | Signature=void System_Console__MoveBufferArea (int32_t sourceLeft, int32_t sourceTop, int32_t sourceWidth, int32_t sourceHeight, int32_t targetLeft, int32_t targetTop, const MethodInfo* method);
- System.Console$$MoveBufferArea | Address=22207592 | Signature=void System_Console__MoveBufferArea (int32_t sourceLeft, int32_t sourceTop, int32_t sourceWidth, int32_t sourceHeight, int32_t targetLeft, int32_t targetTop, uint16_t sourceChar, int32_t sourceForeColor, int32_t sourceBackColor, const MethodInfo* method);
- System.Console$$remove_CancelKeyPress | Address=22211132 | Signature=void System_Console__remove_CancelKeyPress (System_ConsoleCancelEventHandler_o* value, const MethodInfo* method);
- System.ConsoleDriver$$MoveBufferArea | Address=22207408 | Signature=void System_ConsoleDriver__MoveBufferArea (int32_t sourceLeft, int32_t sourceTop, int32_t sourceWidth, int32_t sourceHeight, int32_t targetLeft, int32_t targetTop, const MethodInfo* method);
- System.ConsoleDriver$$MoveBufferArea | Address=22207784 | Signature=void System_ConsoleDriver__MoveBufferArea (int32_t sourceLeft, int32_t sourceTop, int32_t sourceWidth, int32_t sourceHeight, int32_t targetLeft, int32_t targetTop, uint16_t sourceChar, int32_t sourceForeColor, int32_t sourceBackColor, const MethodInfo* method);
- System.Delegate$$Remove | Address=28285912 | Signature=System_Delegate_o* System_Delegate__Remove (System_Delegate_o* source, System_Delegate_o* value, const MethodInfo* method);
- System.Delegate$$RemoveImpl | Address=28286404 | Signature=System_Delegate_o* System_Delegate__RemoveImpl (System_Delegate_o* __this, System_Delegate_o* d, const MethodInfo* method);
- System.Delegate$$RemoveAll | Address=28286452 | Signature=System_Delegate_o* System_Delegate__RemoveAll (System_Delegate_o* source, System_Delegate_o* value, const MethodInfo* method);
- System.MulticastDelegate$$RemoveImpl | Address=21734116 | Signature=System_Delegate_o* System_MulticastDelegate__RemoveImpl (System_MulticastDelegate_o* __this, System_Delegate_o* value, const MethodInfo* method);
- System.NullConsoleDriver$$MoveBufferArea | Address=21754312 | Signature=void System_NullConsoleDriver__MoveBufferArea (System_NullConsoleDriver_o* __this, int32_t sourceLeft, int32_t sourceTop, int32_t sourceWidth, int32_t sourceHeight, int32_t targetLeft, int32_t targetTop, uint16_t sourceChar, int32_t sourceForeColor, int32_t sourceBackColor, const MethodInfo* method);
- System.NumberFormatter$$RemoveTrailingZeros | Address=21776144 | Signature=void System_NumberFormatter__RemoveTrailingZeros (System_NumberFormatter_o* __this, const MethodInfo* method);
- System.TermInfoDriver$$MoveBufferArea | Address=24201864 | Signature=void System_TermInfoDriver__MoveBufferArea (System_TermInfoDriver_o* __this, int32_t sourceLeft, int32_t sourceTop, int32_t sourceWidth, int32_t sourceHeight, int32_t targetLeft, int32_t targetTop, uint16_t sourceChar, int32_t sourceForeColor, int32_t sourceBackColor, const MethodInfo* method);
- System.WindowsConsoleDriver$$MoveBufferArea | Address=29388628 | Signature=void System_WindowsConsoleDriver__MoveBufferArea (System_WindowsConsoleDriver_o* __this, int32_t sourceLeft, int32_t sourceTop, int32_t sourceWidth, int32_t sourceHeight, int32_t targetLeft, int32_t targetTop, uint16_t sourceChar, int32_t sourceForeColor, int32_t sourceBackColor, const MethodInfo* method);
- System.Text.InternalEncoderBestFitFallbackBuffer$$MovePrevious | Address=22760760 | Signature=bool System_Text_InternalEncoderBestFitFallbackBuffer__MovePrevious (System_Text_InternalEncoderBestFitFallbackBuffer_o* __this, const MethodInfo* method);
- System.Text.EncoderExceptionFallbackBuffer$$MovePrevious | Address=28324320 | Signature=bool System_Text_EncoderExceptionFallbackBuffer__MovePrevious (System_Text_EncoderExceptionFallbackBuffer_o* __this, const MethodInfo* method);
- System.Text.EncoderReplacementFallbackBuffer$$MovePrevious | Address=28331568 | Signature=bool System_Text_EncoderReplacementFallbackBuffer__MovePrevious (System_Text_EncoderReplacementFallbackBuffer_o* __this, const MethodInfo* method);
- System.Text.Encoding.EncodingByteBuffer$$MovePrevious | Address=21013168 | Signature=void System_Text_Encoding_EncodingByteBuffer__MovePrevious (System_Text_Encoding_EncodingByteBuffer_o* __this, bool bThrow, const MethodInfo* method);
- System.Text.StringBuilder$$Remove | Address=32745108 | Signature=System_Text_StringBuilder_o* System_Text_StringBuilder__Remove (System_Text_StringBuilder_o* __this, int32_t startIndex, int32_t length, const MethodInfo* method);
- System.Text.StringBuilder$$Remove | Address=32745448 | Signature=void System_Text_StringBuilder__Remove (System_Text_StringBuilder_o* __this, int32_t startIndex, int32_t count, System_Text_StringBuilder_o** chunk, int32_t* indexInChunk, const MethodInfo* method);
- System.Resources.ResourceFallbackManager.<GetEnumerator>d__5$$MoveNext | Address=21051084 | Signature=bool System_Resources_ResourceFallbackManager__GetEnumerator_d__5__MoveNext (System_Resources_ResourceFallbackManager__GetEnumerator_d__5_o* __this, const MethodInfo* method);
- System.Resources.ResourceReader.ResourceEnumerator$$MoveNext | Address=21052440 | Signature=bool System_Resources_ResourceReader_ResourceEnumerator__MoveNext (System_Resources_ResourceReader_ResourceEnumerator_o* __this, const MethodInfo* method);
- System.Reflection.Assembly.ResolveEventHolder$$remove_ModuleResolve | Address=31722380 | Signature=void System_Reflection_Assembly_ResolveEventHolder__remove_ModuleResolve (System_Reflection_Assembly_ResolveEventHolder_o* __this, System_Reflection_ModuleResolveEventHandler_o* value, const MethodInfo* method);
- System.Reflection.Assembly.<get_DefinedTypes>d__140$$MoveNext | Address=31721756 | Signature=bool System_Reflection_Assembly__get_DefinedTypes_d__140__MoveNext (System_Reflection_Assembly__get_DefinedTypes_d__140_o* __this, const MethodInfo* method);
- System.Reflection.Assembly$$remove_ModuleResolve | Address=24174700 | Signature=void System_Reflection_Assembly__remove_ModuleResolve (System_Reflection_Assembly_o* __this, System_Reflection_ModuleResolveEventHandler_o* value, const MethodInfo* method);
- System.Reflection.MonoEvent$$GetRemoveMethod | Address=21706048 | Signature=System_Reflection_MethodInfo_o* System_Reflection_MonoEvent__GetRemoveMethod (System_Reflection_MonoEvent_o* __this, bool nonPublic, const MethodInfo* method);
- System.IO.Directory$$Move | Address=28296532 | Signature=void System_IO_Directory__Move (System_String_o* sourceDirName, System_String_o* destDirName, const MethodInfo* method);
- System.IO.FileInfo$$MoveTo | Address=20076876 | Signature=void System_IO_FileInfo__MoveTo (System_IO_FileInfo_o* __this, System_String_o* destFileName, const MethodInfo* method);
- System.IO.FileSystemEnumerableIterator<object>$$MoveNext | Address=24867192 | Signature=bool System_IO_FileSystemEnumerableIterator_object___MoveNext (System_IO_FileSystemEnumerableIterator_TSource__o* __this, const MethodInfo_17B7178* method);
- System.IO.Stream.SyncStream$$get_Position | Address=21076820 | Signature=int64_t System_IO_Stream_SyncStream__get_Position (System_IO_Stream_SyncStream_o* __this, const MethodInfo* method);
- System.IO.Stream.SyncStream$$set_Position | Address=21077056 | Signature=void System_IO_Stream_SyncStream__set_Position (System_IO_Stream_SyncStream_o* __this, int64_t value, const MethodInfo* method);
- System.IO.Stream.<CopyToAsyncInternal>d__27$$MoveNext | Address=21073076 | Signature=void System_IO_Stream__CopyToAsyncInternal_d__27__MoveNext (System_IO_Stream__CopyToAsyncInternal_d__27_o __this, const MethodInfo* method);
- System.IO.DirectoryInfo.<CreateEnumerateDirectoriesIterator>d__39$$MoveNext | Address=21005116 | Signature=bool System_IO_DirectoryInfo__CreateEnumerateDirectoriesIterator_d__39__MoveNext (System_IO_DirectoryInfo__CreateEnumerateDirectoriesIterator_d__39_o* __this, const MethodInfo* method);
- System.IO.DirectoryInfo.<CreateEnumerateFilesIterator>d__43$$MoveNext | Address=21006372 | Signature=bool System_IO_DirectoryInfo__CreateEnumerateFilesIterator_d__43__MoveNext (System_IO_DirectoryInfo__CreateEnumerateFilesIterator_d__43_o* __this, const MethodInfo* method);
- System.IO.DirectoryInfo.<EnumerateFileSystemInfos>d__47$$MoveNext | Address=21007788 | Signature=bool System_IO_DirectoryInfo__EnumerateFileSystemInfos_d__47__MoveNext (System_IO_DirectoryInfo__EnumerateFileSystemInfos_d__47_o* __this, const MethodInfo* method);
- System.IO.DirectoryInfo$$MoveTo | Address=28302404 | Signature=void System_IO_DirectoryInfo__MoveTo (System_IO_DirectoryInfo_o* __this, System_String_o* destDirName, const MethodInfo* method);
- System.IO.File.<ReadLines>d__58$$MoveNext | Address=21017420 | Signature=bool System_IO_File__ReadLines_d__58__MoveNext (System_IO_File__ReadLines_d__58_o* __this, const MethodInfo* method);
- System.IO.File$$Move | Address=20057212 | Signature=void System_IO_File__Move (System_String_o* sourceFileName, System_String_o* destFileName, const MethodInfo* method);
- System.IO.MonoIO$$RemoveDirectory | Address=21711168 | Signature=bool System_IO_MonoIO__RemoveDirectory (uint16_t* path, int32_t* error, const MethodInfo* method);
- System.IO.MonoIO$$RemoveDirectory | Address=21711172 | Signature=bool System_IO_MonoIO__RemoveDirectory (System_String_o* path, int32_t* error, const MethodInfo* method);
- System.IO.MonoIO$$MoveFile | Address=21711436 | Signature=bool System_IO_MonoIO__MoveFile (uint16_t* path, uint16_t* dest, int32_t* error, const MethodInfo* method);
- System.IO.MonoIO$$MoveFile | Address=21711440 | Signature=bool System_IO_MonoIO__MoveFile (System_String_o* path, System_String_o* dest, int32_t* error, const MethodInfo* method);
- System.Threading.SparselyPopulatedArrayFragment<CancellationCallbackInfo>$$SafeAtomicRemove | Address=27984340 | Signature=System_Threading_CancellationCallbackInfo_o* System_Threading_SparselyPopulatedArrayFragment_CancellationCallbackInfo___SafeAtomicRemove (System_Threading_SparselyPopulatedArrayFragment_CancellationCallbackInfo__o* __this, int32_t index, System_Threading_CancellationCallbackInfo_o* expectedElement, const MethodInfo_1AB01D4* method);
- System.Threading.SparselyPopulatedArrayFragment<object>$$SafeAtomicRemove | Address=27984340 | Signature=Il2CppObject* System_Threading_SparselyPopulatedArrayFragment_object___SafeAtomicRemove (System_Threading_SparselyPopulatedArrayFragment_T__o* __this, int32_t index, Il2CppObject* expectedElement, const MethodInfo_1AB01D4* method);
- System.Threading.SemaphoreSlim.<WaitUntilCountOrTimeoutAsync>d__31$$MoveNext | Address=21056332 | Signature=void System_Threading_SemaphoreSlim__WaitUntilCountOrTimeoutAsync_d__31__MoveNext (System_Threading_SemaphoreSlim__WaitUntilCountOrTimeoutAsync_d__31_o __this, const MethodInfo* method);
- System.Threading.SemaphoreSlim$$RemoveAsyncWaiter | Address=29961672 | Signature=bool System_Threading_SemaphoreSlim__RemoveAsyncWaiter (System_Threading_SemaphoreSlim_o* __this, System_Threading_SemaphoreSlim_TaskNode_o* task, const MethodInfo* method);
- System.Threading.ThreadPoolWorkQueue.SparseArray<object>$$Remove | Address=27983600 | Signature=void System_Threading_ThreadPoolWorkQueue_SparseArray_object___Remove (System_Threading_ThreadPoolWorkQueue_SparseArray_T__o* __this, Il2CppObject* e, const MethodInfo_1AAFEF0* method);
- System.Threading.ThreadPoolWorkQueue.SparseArray<ThreadPoolWorkQueue.WorkStealingQueue>$$Remove | Address=27983600 | Signature=void System_Threading_ThreadPoolWorkQueue_SparseArray_ThreadPoolWorkQueue_WorkStealingQueue___Remove (System_Threading_ThreadPoolWorkQueue_SparseArray_ThreadPoolWorkQueue_WorkStealingQueue__o* __this, System_Threading_ThreadPoolWorkQueue_WorkStealingQueue_o* e, const MethodInfo_1AAFEF0* method);
- System.Threading.ThreadPool.<EnumerateQueuedWorkItems>d__21$$MoveNext | Address=37482040 | Signature=bool System_Threading_ThreadPool__EnumerateQueuedWorkItems_d__21__MoveNext (System_Threading_ThreadPool__EnumerateQueuedWorkItems_d__21_o* __this, const MethodInfo* method);
- System.Threading.Timer.Scheduler$$Remove | Address=37504048 | Signature=void System_Threading_Timer_Scheduler__Remove (System_Threading_Timer_Scheduler_o* __this, System_Threading_Timer_o* timer, const MethodInfo* method);
- System.Threading.Timer.Scheduler$$InternalRemove | Address=37504280 | Signature=int32_t System_Threading_Timer_Scheduler__InternalRemove (System_Threading_Timer_Scheduler_o* __this, System_Threading_Timer_o* timer, const MethodInfo* method);
- System.Threading.Tasks.Task$$RemoveFromActiveTasks | Address=32779816 | Signature=void System_Threading_Tasks_Task__RemoveFromActiveTasks (int32_t taskId, const MethodInfo* method);
- System.Threading.Tasks.Task$$RemoveContinuation | Address=32784712 | Signature=void System_Threading_Tasks_Task__RemoveContinuation (System_Threading_Tasks_Task_o* __this, Il2CppObject* continuationObject, const MethodInfo* method);
- System.Threading.Tasks.TaskScheduler$$remove_UnobservedTaskException | Address=24187740 | Signature=void System_Threading_Tasks_TaskScheduler__remove_UnobservedTaskException (System_EventHandler_UnobservedTaskExceptionEventArgs__o* value, const MethodInfo* method);
- System.Threading.Tasks.ThreadPoolTaskScheduler.<FilterTasksFromWorkItems>d__7$$MoveNext | Address=37483080 | Signature=bool System_Threading_Tasks_ThreadPoolTaskScheduler__FilterTasksFromWorkItems_d__7__MoveNext (System_Threading_Tasks_ThreadPoolTaskScheduler__FilterTasksFromWorkItems_d__7_o* __this, const MethodInfo* method);
- System.Security.Policy.Evidence.EvidenceEnumerator$$MoveNext | Address=21016124 | Signature=bool System_Security_Policy_Evidence_EvidenceEnumerator__MoveNext (System_Security_Policy_Evidence_EvidenceEnumerator_o* __this, const MethodInfo* method);
- System.Security.AccessControl.AceEnumerator$$MoveNext | Address=24107912 | Signature=bool System_Security_AccessControl_AceEnumerator__MoveNext (System_Security_AccessControl_AceEnumerator_o* __this, const MethodInfo* method);
- System.Security.AccessControl.CommonAcl.RemoveAcesCallback<GenericAce>$$.ctor | Address=23803480 | Signature=void System_Security_AccessControl_CommonAcl_RemoveAcesCallback_GenericAce____ctor (System_Security_AccessControl_CommonAcl_RemoveAcesCallback_GenericAce__o* __this, Il2CppObject* object, intptr_t method, const MethodInfo_16B3658* method);
- System.Security.AccessControl.CommonAcl.RemoveAcesCallback<object>$$.ctor | Address=23803480 | Signature=void System_Security_AccessControl_CommonAcl_RemoveAcesCallback_object____ctor (System_Security_AccessControl_CommonAcl_RemoveAcesCallback_T__o* __this, Il2CppObject* object, intptr_t method, const MethodInfo_16B3658* method);
- System.Security.AccessControl.CommonAcl.RemoveAcesCallback<object>$$Invoke | Address=23803496 | Signature=bool System_Security_AccessControl_CommonAcl_RemoveAcesCallback_object___Invoke (System_Security_AccessControl_CommonAcl_RemoveAcesCallback_T__o* __this, Il2CppObject* ace, const MethodInfo_16B3668* method);
- System.Security.AccessControl.CommonAcl.RemoveAcesCallback<object>$$BeginInvoke | Address=23804392 | Signature=System_IAsyncResult_o* System_Security_AccessControl_CommonAcl_RemoveAcesCallback_object___BeginInvoke (System_Security_AccessControl_CommonAcl_RemoveAcesCallback_T__o* __this, Il2CppObject* ace, System_AsyncCallback_o* callback, Il2CppObject* object, const MethodInfo_16B39E8* method);
- System.Security.AccessControl.CommonAcl.RemoveAcesCallback<object>$$EndInvoke | Address=23804428 | Signature=bool System_Security_AccessControl_CommonAcl_RemoveAcesCallback_object___EndInvoke (System_Security_AccessControl_CommonAcl_RemoveAcesCallback_T__o* __this, System_IAsyncResult_o* result, const MethodInfo_16B3A0C* method);
- System.Security.AccessControl.CommonAcl$$RemoveAces<GenericAce> | Address=13030452 | Signature=void System_Security_AccessControl_CommonAcl__RemoveAces_GenericAce_ (System_Security_AccessControl_CommonAcl_o* __this, System_Security_AccessControl_CommonAcl_RemoveAcesCallback_T__o* callback, const MethodInfo_C6D434* method);
- System.Security.AccessControl.CommonAcl$$RemoveAces<object> | Address=13030452 | Signature=void System_Security_AccessControl_CommonAcl__RemoveAces_object_ (System_Security_AccessControl_CommonAcl_o* __this, System_Security_AccessControl_CommonAcl_RemoveAcesCallback_T__o* callback, const MethodInfo_C6D434* method);
- System.Security.AccessControl.RawAcl$$RemoveAce | Address=17793472 | Signature=void System_Security_AccessControl_RawAcl__RemoveAce (System_Security_AccessControl_RawAcl_o* __this, int32_t index, const MethodInfo* method);
- System.Security.Claims.ClaimsIdentity.<get_Claims>d__51$$MoveNext | Address=20991556 | Signature=bool System_Security_Claims_ClaimsIdentity__get_Claims_d__51__MoveNext (System_Security_Claims_ClaimsIdentity__get_Claims_d__51_o* __this, const MethodInfo* method);
- System.Security.Cryptography.CryptoStream.<ReadAsyncInternal>d__34$$MoveNext | Address=20995472 | Signature=void System_Security_Cryptography_CryptoStream__ReadAsyncInternal_d__34__MoveNext (System_Security_Cryptography_CryptoStream__ReadAsyncInternal_d__34_o __this, const MethodInfo* method);
- System.Security.Cryptography.CryptoStream.<WriteAsyncInternal>d__37$$MoveNext | Address=20998512 | Signature=void System_Security_Cryptography_CryptoStream__WriteAsyncInternal_d__37__MoveNext (System_Security_Cryptography_CryptoStream__WriteAsyncInternal_d__37_o __this, const MethodInfo* method);
- System.Runtime.Serialization.ObjectHolder$$RemoveDependency | Address=26337004 | Signature=void System_Runtime_Serialization_ObjectHolder__RemoveDependency (System_Runtime_Serialization_ObjectHolder_o* __this, int64_t id, const MethodInfo* method);
- System.Runtime.Serialization.LongList$$MoveNext | Address=30025156 | Signature=bool System_Runtime_Serialization_LongList__MoveNext (System_Runtime_Serialization_LongList_o* __this, const MethodInfo* method);
- System.Runtime.Serialization.LongList$$RemoveElement | Address=30025324 | Signature=bool System_Runtime_Serialization_LongList__RemoveElement (System_Runtime_Serialization_LongList_o* __this, int64_t value, const MethodInfo* method);
- System.Runtime.Serialization.ObjectHolderListEnumerator$$MoveNext | Address=26341024 | Signature=bool System_Runtime_Serialization_ObjectHolderListEnumerator__MoveNext (System_Runtime_Serialization_ObjectHolderListEnumerator_o* __this, const MethodInfo* method);
- System.Runtime.Serialization.SafeSerializationManager$$remove_SerializeObjectState | Address=29931200 | Signature=void System_Runtime_Serialization_SafeSerializationManager__remove_SerializeObjectState (System_Runtime_Serialization_SafeSerializationManager_o* __this, System_EventHandler_SafeSerializationEventArgs__o* value, const MethodInfo* method);
- System.Runtime.Serialization.SerializationInfoEnumerator$$MoveNext | Address=29950684 | Signature=bool System_Runtime_Serialization_SerializationInfoEnumerator__MoveNext (System_Runtime_Serialization_SerializationInfoEnumerator_o* __this, const MethodInfo* method);
- System.Runtime.Remoting.RemotingServices$$RemoveAppNameFromUri | Address=17847508 | Signature=System_String_o* System_Runtime_Remoting_RemotingServices__RemoveAppNameFromUri (System_String_o* uri, const MethodInfo* method);
- System.Runtime.Remoting.Messaging.MessageDictionary.DictionaryEnumerator$$MoveNext | Address=21030796 | Signature=bool System_Runtime_Remoting_Messaging_MessageDictionary_DictionaryEnumerator__MoveNext (System_Runtime_Remoting_Messaging_MessageDictionary_DictionaryEnumerator_o* __this, const MethodInfo* method);
- System.Runtime.Remoting.Messaging.MessageDictionary$$Remove | Address=30094196 | Signature=void System_Runtime_Remoting_Messaging_MessageDictionary__Remove (System_Runtime_Remoting_Messaging_MessageDictionary_o* __this, Il2CppObject* key, const MethodInfo* method);
- System.Runtime.CompilerServices.AsyncMethodBuilderCore.MoveNextRunner$$.ctor | Address=31723144 | Signature=void System_Runtime_CompilerServices_AsyncMethodBuilderCore_MoveNextRunner___ctor (System_Runtime_CompilerServices_AsyncMethodBuilderCore_MoveNextRunner_o* __this, System_Threading_ExecutionContext_o* context, System_Runtime_CompilerServices_IAsyncStateMachine_o* stateMachine, const MethodInfo* method);
- System.Runtime.CompilerServices.AsyncMethodBuilderCore.MoveNextRunner$$Run | Address=31723200 | Signature=void System_Runtime_CompilerServices_AsyncMethodBuilderCore_MoveNextRunner__Run (System_Runtime_CompilerServices_AsyncMethodBuilderCore_MoveNextRunner_o* __this, const MethodInfo* method);
- System.Runtime.CompilerServices.AsyncMethodBuilderCore.MoveNextRunner$$InvokeMoveNext | Address=31723716 | Signature=void System_Runtime_CompilerServices_AsyncMethodBuilderCore_MoveNextRunner__InvokeMoveNext (Il2CppObject* stateMachine, const MethodInfo* method);
- System.Runtime.CompilerServices.ConditionalWeakTable<object, object>$$Remove | Address=22324312 | Signature=bool System_Runtime_CompilerServices_ConditionalWeakTable_object__object___Remove (System_Runtime_CompilerServices_ConditionalWeakTable_TKey__TValue__o* __this, Il2CppObject* key, const MethodInfo_154A458* method);
- System.Runtime.CompilerServices.ConditionalWeakTable<object, SerializationInfo>$$Remove | Address=22324312 | Signature=bool System_Runtime_CompilerServices_ConditionalWeakTable_object__SerializationInfo___Remove (System_Runtime_CompilerServices_ConditionalWeakTable_object__SerializationInfo__o* __this, Il2CppObject* key, const MethodInfo_154A458* method);
- System.Collections.ArrayList.IListWrapper.IListWrapperEnumWrapper$$MoveNext | Address=37518624 | Signature=bool System_Collections_ArrayList_IListWrapper_IListWrapperEnumWrapper__MoveNext (System_Collections_ArrayList_IListWrapper_IListWrapperEnumWrapper_o* __this, const MethodInfo* method);
- System.Collections.ArrayList.IListWrapper$$Remove | Address=31689804 | Signature=void System_Collections_ArrayList_IListWrapper__Remove (System_Collections_ArrayList_IListWrapper_o* __this, Il2CppObject* value, const MethodInfo* method);
- System.Collections.ArrayList.IListWrapper$$RemoveAt | Address=31689884 | Signature=void System_Collections_ArrayList_IListWrapper__RemoveAt (System_Collections_ArrayList_IListWrapper_o* __this, int32_t index, const MethodInfo* method);
- System.Collections.ArrayList.IListWrapper$$RemoveRange | Address=31690092 | Signature=void System_Collections_ArrayList_IListWrapper__RemoveRange (System_Collections_ArrayList_IListWrapper_o* __this, int32_t index, int32_t count, const MethodInfo* method);
- System.Collections.ArrayList.SyncArrayList$$Remove | Address=31713996 | Signature=void System_Collections_ArrayList_SyncArrayList__Remove (System_Collections_ArrayList_SyncArrayList_o* __this, Il2CppObject* value, const MethodInfo* method);
- System.Collections.ArrayList.SyncArrayList$$RemoveAt | Address=31714224 | Signature=void System_Collections_ArrayList_SyncArrayList__RemoveAt (System_Collections_ArrayList_SyncArrayList_o* __this, int32_t index, const MethodInfo* method);
- System.Collections.ArrayList.SyncArrayList$$RemoveRange | Address=31714452 | Signature=void System_Collections_ArrayList_SyncArrayList__RemoveRange (System_Collections_ArrayList_SyncArrayList_o* __this, int32_t index, int32_t count, const MethodInfo* method);
- System.Collections.ArrayList.SyncIList$$Remove | Address=31720992 | Signature=void System_Collections_ArrayList_SyncIList__Remove (System_Collections_ArrayList_SyncIList_o* __this, Il2CppObject* value, const MethodInfo* method);
- System.Collections.ArrayList.SyncIList$$RemoveAt | Address=31721344 | Signature=void System_Collections_ArrayList_SyncIList__RemoveAt (System_Collections_ArrayList_SyncIList_o* __this, int32_t index, const MethodInfo* method);
- System.Collections.ArrayList.FixedSizeList$$Remove | Address=31680800 | Signature=void System_Collections_ArrayList_FixedSizeList__Remove (System_Collections_ArrayList_FixedSizeList_o* __this, Il2CppObject* value, const MethodInfo* method);
- System.Collections.ArrayList.FixedSizeList$$RemoveAt | Address=31680892 | Signature=void System_Collections_ArrayList_FixedSizeList__RemoveAt (System_Collections_ArrayList_FixedSizeList_o* __this, int32_t index, const MethodInfo* method);
- System.Collections.ArrayList.FixedSizeArrayList$$Remove | Address=31677452 | Signature=void System_Collections_ArrayList_FixedSizeArrayList__Remove (System_Collections_ArrayList_FixedSizeArrayList_o* __this, Il2CppObject* value, const MethodInfo* method);
- System.Collections.ArrayList.FixedSizeArrayList$$RemoveAt | Address=31677544 | Signature=void System_Collections_ArrayList_FixedSizeArrayList__RemoveAt (System_Collections_ArrayList_FixedSizeArrayList_o* __this, int32_t index, const MethodInfo* method);
- System.Collections.ArrayList.FixedSizeArrayList$$RemoveRange | Address=31677636 | Signature=void System_Collections_ArrayList_FixedSizeArrayList__RemoveRange (System_Collections_ArrayList_FixedSizeArrayList_o* __this, int32_t index, int32_t count, const MethodInfo* method);
- System.Collections.ArrayList.ReadOnlyList$$Remove | Address=31707088 | Signature=void System_Collections_ArrayList_ReadOnlyList__Remove (System_Collections_ArrayList_ReadOnlyList_o* __this, Il2CppObject* value, const MethodInfo* method);
- System.Collections.ArrayList.ReadOnlyList$$RemoveAt | Address=31707180 | Signature=void System_Collections_ArrayList_ReadOnlyList__RemoveAt (System_Collections_ArrayList_ReadOnlyList_o* __this, int32_t index, const MethodInfo* method);
- System.Collections.ArrayList.ReadOnlyArrayList$$Remove | Address=31704124 | Signature=void System_Collections_ArrayList_ReadOnlyArrayList__Remove (System_Collections_ArrayList_ReadOnlyArrayList_o* __this, Il2CppObject* value, const MethodInfo* method);
- System.Collections.ArrayList.ReadOnlyArrayList$$RemoveAt | Address=31704216 | Signature=void System_Collections_ArrayList_ReadOnlyArrayList__RemoveAt (System_Collections_ArrayList_ReadOnlyArrayList_o* __this, int32_t index, const MethodInfo* method);
- System.Collections.ArrayList.ReadOnlyArrayList$$RemoveRange | Address=31704308 | Signature=void System_Collections_ArrayList_ReadOnlyArrayList__RemoveRange (System_Collections_ArrayList_ReadOnlyArrayList_o* __this, int32_t index, int32_t count, const MethodInfo* method);
- System.Collections.ArrayList.ArrayListEnumerator$$MoveNext | Address=31673972 | Signature=bool System_Collections_ArrayList_ArrayListEnumerator__MoveNext (System_Collections_ArrayList_ArrayListEnumerator_o* __this, const MethodInfo* method);
- System.Collections.ArrayList.Range$$RemoveAt | Address=31699912 | Signature=void System_Collections_ArrayList_Range__RemoveAt (System_Collections_ArrayList_Range_o* __this, int32_t index, const MethodInfo* method);
- System.Collections.ArrayList.Range$$RemoveRange | Address=31700136 | Signature=void System_Collections_ArrayList_Range__RemoveRange (System_Collections_ArrayList_Range_o* __this, int32_t index, int32_t count, const MethodInfo* method);
- System.Collections.ArrayList.ArrayListEnumeratorSimple$$MoveNext | Address=31674752 | Signature=bool System_Collections_ArrayList_ArrayListEnumeratorSimple__MoveNext (System_Collections_ArrayList_ArrayListEnumeratorSimple_o* __this, const MethodInfo* method);
- System.Collections.ArrayList$$Remove | Address=24170360 | Signature=void System_Collections_ArrayList__Remove (System_Collections_ArrayList_o* __this, Il2CppObject* obj, const MethodInfo* method);
- System.Collections.ArrayList$$RemoveAt | Address=24170440 | Signature=void System_Collections_ArrayList__RemoveAt (System_Collections_ArrayList_o* __this, int32_t index, const MethodInfo* method);

Movement/network method candidates: 1500
