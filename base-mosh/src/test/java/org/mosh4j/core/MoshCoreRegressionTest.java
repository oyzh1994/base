package org.mosh4j.core;

import org.junit.jupiter.api.Test;
import org.mosh4j.core.datagram.FragmentCodec;
import org.mosh4j.core.datagram.ReplayWindow;
import org.mosh4j.crypto.MoshKey;
import org.mosh4j.crypto.Nonce;
import org.mosh4j.terminal.SimpleFramebuffer;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * mosh 手写核心类回归测试
 */
public class MoshCoreRegressionTest {

    @Test
    public void nonceDirectionAndSequenceRoundTrip() {
        long seq = 0x0123_4567_89AB_CDEFL;
        byte[] nonce = Nonce.create(true, seq);
        assertTrue(Nonce.directionServerToClient(nonce));
        assertEquals(seq, Nonce.getSequence(nonce));
        byte[] clientNonce = Nonce.create(false, seq);
        assertFalse(Nonce.directionServerToClient(clientNonce));
        assertEquals(seq, Nonce.getSequence(clientNonce));
    }

    @Test
    public void replayWindowRejectsDuplicatesAndStale() {
        ReplayWindow window = new ReplayWindow(4);
        assertTrue(window.accept(10));
        assertFalse(window.accept(10));
        assertTrue(window.accept(11));
        assertTrue(window.accept(9)); // 窗口内的乱序包应被接受
        assertFalse(window.accept(9)); // 重复包应被拒绝
        assertTrue(window.accept(13));
        assertFalse(window.accept(10)); // 已滑出窗口
    }

    @Test
    public void fragmentCodecSingleFragmentRoundTrip() {
        byte[] payload = "hello mosh".getBytes(StandardCharsets.UTF_8);
        byte[] fragment = FragmentCodec.encodeSingle(7L, payload);
        FragmentCodec codec = new FragmentCodec();
        assertArrayEquals(payload, codec.decode(fragment));
    }

    @Test
    public void fragmentCodecMultiFragmentRoundTrip() {
        byte[] payload = new byte[4000];
        for (int i = 0; i < payload.length; i++) {
            payload[i] = (byte) (i % 251);
        }
        List<byte[]> fragments = FragmentCodec.encode(9L, payload, 256);
        assertTrue(fragments.size() > 1);
        FragmentCodec codec = new FragmentCodec();
        byte[] result = null;
        for (byte[] fragment : fragments) {
            result = codec.decode(fragment);
        }
        assertArrayEquals(payload, result);
    }

    @Test
    public void moshKeyBase64RoundTrip() {
        MoshKey key = MoshKey.fromBytes(new byte[16]);
        MoshKey decoded = MoshKey.fromBase64(java.util.Base64.getEncoder().withoutPadding()
                .encodeToString(key.getKeyBytes()));
        assertArrayEquals(key.getKeyBytes(), decoded.getKeyBytes());
    }

    @Test
    public void framebufferStateRoundTrip() {
        SimpleFramebuffer buffer = new SimpleFramebuffer(4, 2);
        buffer.feedHostBytes("AB".getBytes(StandardCharsets.US_ASCII));
        SimpleFramebuffer copy = new SimpleFramebuffer(4, 2);
        copy.fromStateBytes(buffer.toStateBytes());
        assertNotNull(copy.getCell(0, 0));
        assertEquals('A', copy.getCell(0, 0).getCodePoints()[0]);
        assertEquals('B', copy.getCell(0, 1).getCodePoints()[0]);
    }
}
