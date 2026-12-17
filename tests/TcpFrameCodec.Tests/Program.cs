using Zx.Android.Server.App.Protocol;

static void Assert(bool condition, string message)
{
    if (!condition) throw new InvalidOperationException(message);
}

static void Throws<T>(Action action, string message) where T : Exception
{
    try { action(); }
    catch (T) { return; }
    throw new InvalidOperationException(message);
}

// Keep the recovered login/character message IDs pinned to the ILProject evidence.
Assert((uint)KnownMessageIds.CsLogin == 30101, "CSLogin ID mismatch.");
Assert((uint)KnownMessageIds.ScLogin == 30102, "SCLogin ID mismatch.");
Assert((uint)KnownMessageIds.CsCharacterQuery == 30201, "CSCharacterQuery ID mismatch.");
Assert((uint)KnownMessageIds.ScCharacterQuery == 30202, "SCCharacterQuery ID mismatch.");
Assert((uint)KnownMessageIds.CsCharacterLogin == 30207, "CSCharacterLogin ID mismatch.");
Assert((uint)KnownMessageIds.ScInitRoleDetailData == 30210, "SCInitRoleDetailData ID mismatch.");

// Empty payload and exact wire bytes.
var empty = TcpFrameCodec.Encode(0x01020304, ReadOnlySpan<byte>.Empty);
Assert(empty.Length == 8, "Empty payload frame must be exactly 8 bytes.");
Assert(empty.SequenceEqual(new byte[] { 0, 0, 0, 8, 1, 2, 3, 4 }), "Header must be big-endian.");

// Round trip a representative payload.
var payload = new byte[] { 0x08, 0x96, 0x01, 0x12, 0x03, 0x61, 0x62, 0x63 };
var encoded = TcpFrameCodec.Encode(30101, payload);
Assert(TcpFrameCodec.TryDecode(encoded, out var id, out var decoded, out var consumed), "Complete frame should decode.");
Assert(id == 30101, "Message ID mismatch.");
Assert(decoded.SequenceEqual(payload), "Payload mismatch.");
Assert(consumed == encoded.Length, "Consumed byte count mismatch.");

// Partial header and partial body must wait for more bytes.
Assert(!TcpFrameCodec.TryDecode(encoded.AsSpan(0, 7), out _, out _, out _), "Partial header must not decode.");
Assert(!TcpFrameCodec.TryDecode(encoded.AsSpan(0, encoded.Length - 1), out _, out _, out _), "Partial body must not decode.");

// Two coalesced frames must be independently consumable.
var second = TcpFrameCodec.Encode(30201, new byte[] { 0xAA });
var combined = encoded.Concat(second).ToArray();
Assert(TcpFrameCodec.TryDecode(combined, out var firstId, out _, out var firstConsumed), "First coalesced frame missing.");
Assert(firstId == 30101 && firstConsumed == encoded.Length, "First frame boundary mismatch.");
Assert(TcpFrameCodec.TryDecode(combined.AsSpan(firstConsumed), out var secondId, out var secondPayload, out var secondConsumed), "Second coalesced frame missing.");
Assert(secondId == 30201 && secondPayload.SequenceEqual(new byte[] { 0xAA }) && secondConsumed == second.Length, "Second frame mismatch.");

// Invalid lengths are rejected; maximum accepted length is exact.
Throws<InvalidDataException>(() => TcpFrameCodec.TryDecode(new byte[] { 0, 0, 0, 7, 0, 0, 0, 1 }, out _, out _, out _), "Length below 8 must throw.");
Throws<InvalidDataException>(() => TcpFrameCodec.TryDecode(new byte[] { 0, 4, 0, 1, 0, 0, 0, 1 }, out _, out _, out _), "Length above 262144 must throw.");
Throws<ArgumentOutOfRangeException>(() => TcpFrameCodec.Encode(1, new byte[TcpFrameCodec.MaximumFrameLength - TcpFrameCodec.HeaderLength + 1]), "Oversized payload must throw.");

var maximum = TcpFrameCodec.Encode(1, new byte[TcpFrameCodec.MaximumFrameLength - TcpFrameCodec.HeaderLength]);
Assert(maximum.Length == TcpFrameCodec.MaximumFrameLength, "Maximum legal frame length mismatch.");

// Stream accumulator: fragmented frame across several socket reads.
var accumulator = new TcpFrameAccumulator();
accumulator.Append(encoded.AsSpan(0, 3));
Assert(!accumulator.TryReadFrame(out _, out _), "Fragmented prefix must wait.");
accumulator.Append(encoded.AsSpan(3, 4));
Assert(!accumulator.TryReadFrame(out _, out _), "Incomplete header must wait.");
accumulator.Append(encoded.AsSpan(7));
Assert(accumulator.TryReadFrame(out var streamId, out var streamPayload), "Completed fragmented frame should decode.");
Assert(streamId == 30101 && streamPayload.SequenceEqual(payload), "Fragmented stream frame mismatch.");
Assert(accumulator.BufferedByteCount == 0, "Accumulator should be empty after consuming frame.");

// One socket read containing two complete frames should yield two messages.
accumulator.Append(combined);
Assert(accumulator.TryReadFrame(out var coalescedId1, out _) && coalescedId1 == 30101, "Accumulator first coalesced frame mismatch.");
Assert(accumulator.TryReadFrame(out var coalescedId2, out var coalescedPayload2) && coalescedId2 == 30201 && coalescedPayload2.SequenceEqual(new byte[] { 0xAA }), "Accumulator second coalesced frame mismatch.");
Assert(!accumulator.TryReadFrame(out _, out _), "No extra frame should remain.");

Console.WriteLine("PASS: TCP frame codec tests");
