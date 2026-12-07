package com.github.moaxcp.x11.protocol;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.EOFException;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * x11 手写核心类回归测试
 */
public class X11CoreRegressionTest {

    @Test
    public void displayNameParsesHostWithDots() {
        DisplayName name = new DisplayName("127.0.0.1:2.3");
        assertEquals("127.0.0.1", name.getHostName());
        assertEquals(2, name.getDisplayNumber());
        assertEquals(3, name.getScreenNumber());
        assertEquals(6002, name.getPort());
    }

    @Test
    public void littleEndianInputRejectsTruncatedPrimitives() {
        X11Input in = new X11LittleEndianInputStream(new ByteArrayInputStream(new byte[]{1, 2}));
        try {
            in.readInt32();
            fail("truncated int32 must fail");
        } catch (EOFException expected) {
            // expected
        } catch (IOException e) {
            fail("expected EOFException, got " + e);
        }
    }

    @Test
    public void littleEndianInputReadsStringFully() throws Exception {
        byte[] data = "hello".getBytes(StandardCharsets.US_ASCII);
        X11Input in = new X11LittleEndianInputStream(new ByteArrayInputStream(data));
        assertEquals("hello", in.readString8(data.length));
    }

    @Test
    public void littleEndianPrimitivesRoundTrip() throws Exception {
        byte[] buffer = new byte[8];
        LittleEndian.write(-123456789, buffer);
        assertEquals(-123456789, LittleEndian.toInt(buffer));
        byte[] neg = new byte[]{(byte) 0x80, (byte) 0xFF, (byte) 0xFE, (byte) 0xDC};
        assertEquals(0xDCFEFF80, LittleEndian.toInt(neg));
    }

    @Test
    public void bigEndianStringReadsFully() throws Exception {
        byte[] data = "abc".getBytes(StandardCharsets.US_ASCII);
        X11Input in = new X11BigEndianInputStream(new ByteArrayInputStream(data));
        assertEquals("abc", in.readString8(3));
    }

    @Test
    public void bigEndianUtilsIntegersRoundTrip() {
        assertArrayEquals(new int[]{0x01020304, 0x80818283},
                Utilities.toIntegers(new byte[]{1, 2, 3, 4, (byte) 0x80, (byte) 0x81, (byte) 0x82, (byte) 0x83}));
    }

    /** 模拟 socket 等不支持 mark/reset 的底层流 */
    private static InputStream nonMarkableStream(byte[] data) {
        return new FilterInputStream(new ByteArrayInputStream(data)) {
            @Override
            public boolean markSupported() {
                return false;
            }
        };
    }

    @Test
    public void peekWorksOnNonMarkableStream() throws Exception {
        byte[] data = new byte[]{1, 2, 3, 4, 5, 6, 7, 8};
        X11Input big = new X11BigEndianInputStream(nonMarkableStream(data));
        assertEquals(1, big.peekByte());
        assertEquals(1, big.peekByte());
        assertEquals(1, big.readInt8());
        big.peekWith(in -> assertEquals(0x02030405, in.readInt32()));
        assertEquals(0x02030405, big.readInt32());

        X11Input little = new X11LittleEndianInputStream(nonMarkableStream(data));
        assertEquals(1, little.peekByte());
        little.peekWith(in -> assertEquals(0x04030201, in.readInt32()));
        assertEquals(0x04030201, little.readInt32());
    }

    @Test
    public void peekWithResetsStreamWhenConsumerThrows() throws Exception {
        byte[] data = new byte[]{1, 2, 3, 4, 5, 6, 7, 8};
        X11Input big = new X11BigEndianInputStream(nonMarkableStream(data));
        try {
            big.peekWith(in -> {
                in.readInt32();
                throw new IOException("consumer failure");
            });
            fail("consumer exception should propagate");
        } catch (IOException expected) {
            assertEquals("consumer failure", expected.getMessage());
        }
        // peek 中已读 4 字节，异常后必须复位，后续仍从字节 1 开始
        assertEquals(1, big.readInt8());
        assertEquals(0x02030405, big.readInt32());

        X11Input little = new X11LittleEndianInputStream(nonMarkableStream(data));
        try {
            little.peekWith(in -> {
                in.readInt32();
                throw new IOException("consumer failure");
            });
            fail("consumer exception should propagate");
        } catch (IOException expected) {
            assertEquals("consumer failure", expected.getMessage());
        }
        assertEquals(1, little.readInt8());
        assertEquals(0x05040302, little.readInt32());
    }

    @Test
    public void authorityMatchingUsesDisplayNumber() throws Exception {
        XAuthority.Family family = XAuthority.Family.LOCAL;
        byte[] address = "127.0.0.1".getBytes(StandardCharsets.US_ASCII);
        byte[] name = "MIT-MAGIC-COOKIE-1".getBytes(StandardCharsets.US_ASCII);
        byte[] data = new byte[]{1, 2, 3, 4};
        XAuthority auth0 = new XAuthority(family, address, 0, name, data);
        java.util.List<XAuthority> authorities = java.util.Collections.singletonList(auth0);
        // 请求 display 2 时不应命中 display 0 的 cookie
        assertTrue(XAuthority.getAuthority(authorities, new DisplayName("127.0.0.1:2.0")).isEmpty());
    }
}
