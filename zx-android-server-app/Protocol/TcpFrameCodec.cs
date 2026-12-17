using System.Buffers.Binary;

namespace Zx.Android.Server.App.Protocol;

/// <summary>
/// Implements the original client's confirmed 8-byte TCP frame header.
/// Payload serialization and message-ID dispatch are deliberately separate.
/// </summary>
internal static class TcpFrameCodec
{
    public const int HeaderLength = 8;
    public const int MinimumFrameLength = HeaderLength;
    public const int MaximumFrameLength = 0x40000;

    public static byte[] Encode(uint messageId, ReadOnlySpan<byte> payload)
    {
        var frameLength = checked(HeaderLength + payload.Length);
        if (frameLength > MaximumFrameLength)
            throw new ArgumentOutOfRangeException(nameof(payload), "TCP frame exceeds the client receive limit.");

        var frame = new byte[frameLength];
        BinaryPrimitives.WriteUInt32BigEndian(frame.AsSpan(0, 4), (uint)frameLength);
        BinaryPrimitives.WriteUInt32BigEndian(frame.AsSpan(4, 4), messageId);
        payload.CopyTo(frame.AsSpan(HeaderLength));
        return frame;
    }

    /// <summary>
    /// Attempts to decode one frame from the beginning of buffer.
    /// Returns false only when more bytes are needed. Invalid lengths throw.
    /// </summary>
    public static bool TryDecode(
        ReadOnlySpan<byte> buffer,
        out uint messageId,
        out byte[] payload,
        out int bytesConsumed)
    {
        messageId = 0;
        payload = Array.Empty<byte>();
        bytesConsumed = 0;

        if (buffer.Length < HeaderLength)
            return false;

        var frameLength = BinaryPrimitives.ReadUInt32BigEndian(buffer.Slice(0, 4));
        if (frameLength < MinimumFrameLength || frameLength > MaximumFrameLength)
            throw new InvalidDataException($"Invalid TCP frame length: {frameLength}.");

        if (buffer.Length < frameLength)
            return false;

        messageId = BinaryPrimitives.ReadUInt32BigEndian(buffer.Slice(4, 4));
        var payloadLength = checked((int)frameLength - HeaderLength);
        payload = buffer.Slice(HeaderLength, payloadLength).ToArray();
        bytesConsumed = checked((int)frameLength);
        return true;
    }
}