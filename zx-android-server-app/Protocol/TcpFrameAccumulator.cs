namespace Zx.Android.Server.App.Protocol;

/// <summary>
/// Buffers arbitrary TCP receive chunks and yields complete framed messages.
/// It handles fragmentation and coalescing without assuming socket read boundaries.
/// </summary>
internal sealed class TcpFrameAccumulator
{
    private byte[] _buffer = new byte[TcpFrameCodec.HeaderLength];
    private int _count;

    public int BufferedByteCount => _count;

    public void Append(ReadOnlySpan<byte> data)
    {
        if (data.IsEmpty) return;

        var required = checked(_count + data.Length);
        if (required > TcpFrameCodec.MaximumFrameLength * 2)
            throw new InvalidDataException("TCP receive buffer exceeded the bounded accumulation limit.");

        EnsureCapacity(required);
        data.CopyTo(_buffer.AsSpan(_count));
        _count = required;
    }

    public bool TryReadFrame(out uint messageId, out byte[] payload)
    {
        messageId = 0;
        payload = Array.Empty<byte>();

        if (!TcpFrameCodec.TryDecode(_buffer.AsSpan(0, _count), out messageId, out payload, out var consumed))
            return false;

        var remaining = _count - consumed;
        if (remaining > 0)
            Buffer.BlockCopy(_buffer, consumed, _buffer, 0, remaining);
        _count = remaining;
        return true;
    }

    private void EnsureCapacity(int required)
    {
        if (required <= _buffer.Length) return;

        var capacity = _buffer.Length;
        while (capacity < required)
            capacity = Math.Min(checked(capacity * 2), TcpFrameCodec.MaximumFrameLength * 2);

        Array.Resize(ref _buffer, capacity);
    }
}