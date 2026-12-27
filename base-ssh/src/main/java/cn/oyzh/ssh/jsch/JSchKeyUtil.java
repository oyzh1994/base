package cn.oyzh.ssh.jsch;

import cn.oyzh.common.util.StringUtil;
import com.jcraft.jsch.Buffer;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.KeyPair;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

/**
 * JSchKeyUtil 类。
 *
 * @author oyzh
 * @since 2026-10-22
 */
public final class JSchKeyUtil {

    private static final JSch JSCH = new JSch();

    /**
     * 构造JSchKeyUtil实例
     */
    private JSchKeyUtil() {
    }

    /**
     * 获取generateEd25519
     *
     * @param keySize 键大小
     * @param password 密码
     * @return 结果字符串
     * @throws Exception 异常
     */
    public static String[] generateEd25519(int keySize, String password) throws Exception {
        return generate(KeyPair.ED25519, requireEd25519Size(keySize), password);
    }

    /**
     * 获取generateRsa
     *
     * @param keySize 键大小
     * @param password 密码
     * @return 结果字符串
     * @throws Exception 异常
     */
    public static String[] generateRsa(int keySize, String password) throws Exception {
        return generate(KeyPair.RSA, requireRsaSize(keySize), password);
    }

    /**
     * 获取generateDsa
     *
     * @param keySize 键大小
     * @param password 密码
     * @return 结果字符串
     * @throws Exception 异常
     */
    public static String[] generateDsa(int keySize, String password) throws Exception {
        return generate(KeyPair.DSA, requireDsaSize(keySize), password);
    }

    /**
     * 获取generateEcdsa
     *
     * @param keySize 键大小
     * @param password 密码
     * @return 结果字符串
     * @throws Exception 异常
     */
    public static String[] generateEcdsa(int keySize, String password) throws Exception {
        return generate(KeyPair.ECDSA, requireEcdsaSize(keySize), password);
    }

    /**
     * 获取键大小
     *
     * @param key 键
     * @param password 密码
     * @return 获取到的键大小
     * @throws Exception 异常
     */
    public static int getKeySize(String key, String password) throws Exception {
        byte[] publicKey = extractPublicKey(key);
        if (publicKey != null) {
            return getPublicKeySize(publicKey);
        }
        KeyPair keyPair = load(key, password);
        if (keyPair == null) {
            return -1;
        }
        try {
            return JSchKeyType.SSH_ED25519.equals(normalizeType(keyPair.getKeyTypeString()))
                    ? 256
                    : keyPair.getKeySize();
        } finally {
            keyPair.dispose();
        }
    }

    /**
     * 获取键类型
     *
     * @param key 键
     * @param password 密码
     * @return 获取到的键类型
     * @throws Exception 异常
     */
    public static String getKeyType(String key, String password) throws Exception {
        byte[] publicKey = extractPublicKey(key);
        if (publicKey != null) {
            return new String(new Buffer(publicKey).getString(), StandardCharsets.UTF_8);
        }
        KeyPair keyPair = load(key, password);
        if (keyPair == null) {
            return null;
        }
        try {
            return normalizeType(keyPair.getKeyTypeString());
        } finally {
            keyPair.dispose();
        }
    }

    /**
     * 加载KeysFor字符串
     *
     * @param key 键
     * @param password 密码
     * @return 处理结果
     * @throws Exception 异常
     */
    public static Iterable<KeyPair> loadKeysForStr(String key, String password) throws Exception {
        return loadKeysForBytes(key.getBytes(StandardCharsets.UTF_8), password);
    }

    /**
     * 加载KeysFor字节数组
     *
     * @param key 键
     * @param password 密码
     * @return 处理结果
     * @throws Exception 异常
     */
    public static Iterable<KeyPair> loadKeysForBytes(byte[] key, String password) throws Exception {
        KeyPair keyPair = KeyPair.load(JSCH, key, passwordBytes(password));
        return keyPair == null ? List.of() : List.of(keyPair);
    }

    /**
     * 加载KeysFrom文件
     *
     * @param path 路径
     * @param password 密码
     * @return 处理结果
     * @throws Exception 异常
     */
    public static Iterable<KeyPair> loadKeysFromFile(String path, String password) throws Exception {
        KeyPair keyPair = KeyPair.load(JSCH, path, password);
        return keyPair == null ? List.of() : List.of(keyPair);
    }

    /**
     * 获取generate
     *
     * @param type 类型
     * @param keySize 键大小
     * @param password 密码
     * @return 结果字符串
     * @throws Exception 异常
     */
    private static String[] generate(int type, int keySize, String password) throws Exception {
        KeyPair keyPair = KeyPair.genKeyPair(JSCH, type, keySize);
        try {
            ByteArrayOutputStream publicKey = new ByteArrayOutputStream();
            ByteArrayOutputStream privateKey = new ByteArrayOutputStream();
            keyPair.writePublicKey(publicKey, null);
            if (StringUtil.isEmpty(password)) {
                keyPair.writeOpenSSHv1PrivateKey(privateKey, null);
            } else {
                keyPair.writeOpenSSHv1PrivateKey(privateKey, passwordBytes(password), "aes256-ctr", 16);
            }
            return new String[]{
                    publicKey.toString(StandardCharsets.UTF_8),
                    privateKey.toString(StandardCharsets.UTF_8)
            };
        } finally {
            keyPair.dispose();
        }
    }

    /**
     * 加载
     *
     * @param key 键
     * @param password 密码
     * @return 处理结果
     * @throws JSchException 异常
     */
    private static KeyPair load(String key, String password) throws JSchException {
        if (key == null || key.isBlank()) {
            return null;
        }
        return KeyPair.load(JSCH, key.getBytes(StandardCharsets.UTF_8), passwordBytes(password));
    }

    /**
     * 提取Public键
     *
     * @param key 键
     * @return 结果集合
     */
    private static byte[] extractPublicKey(String key) {
        if (key == null) {
            return null;
        }
        for (String line : key.split("\\R")) {
            String value = line.trim();
            if (value.isEmpty() || value.startsWith("-----")) {
                continue;
            }
            String[] parts = value.split("\\s+");
            if (parts.length < 2 || !parts[0].startsWith("ssh-") && !parts[0].startsWith("ecdsa-")) {
                continue;
            }
            try {
                return Base64.getDecoder().decode(parts[1]);
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
        return null;
    }

    /**
     * 获取Public键大小
     *
     * @param publicKey public键
     * @return 获取到的Public键大小
     */
    private static int getPublicKeySize(byte[] publicKey) {
        Buffer buffer = new Buffer(publicKey);
        String type = new String(buffer.getString(), StandardCharsets.UTF_8);
        return switch (type) {
            case JSchKeyType.SSH_RSA -> {
                buffer.getMPInt();
                yield bitLength(buffer.getMPInt());
            }
            case JSchKeyType.SSH_DSS -> bitLength(buffer.getMPInt());
            case JSchKeyType.SSH_ED25519 -> 256;
            case JSchKeyType.ECDSA_SHA2_NISTP256 -> 256;
            case JSchKeyType.ECDSA_SHA2_NISTP384 -> 384;
            case JSchKeyType.ECDSA_SHA2_NISTP521 -> 521;
            default -> -1;
        };
    }

    /**
     * 获取bit长度
     *
     * @param value 值
     * @return 处理结果
     */
    private static int bitLength(byte[] value) {
        int index = 0;
        while (index < value.length && value[index] == 0) {
            index++;
        }
        if (index == value.length) {
            return 0;
        }
        return (value.length - index - 1) * 8 + Integer.SIZE - Integer.numberOfLeadingZeros(value[index] & 0xff);
    }

    /**
     * 规范化类型
     *
     * @param type 类型
     * @return 结果字符串
     */
    private static String normalizeType(String type) {
        return switch (type) {
            case "ssh-rsa", "rsa-sha2-256", "rsa-sha2-512" -> JSchKeyType.SSH_RSA;
            case "ssh-dss" -> JSchKeyType.SSH_DSS;
            case "ssh-ed25519" -> JSchKeyType.SSH_ED25519;
            case "ecdsa-sha2-nistp256" -> JSchKeyType.ECDSA_SHA2_NISTP256;
            case "ecdsa-sha2-nistp384" -> JSchKeyType.ECDSA_SHA2_NISTP384;
            case "ecdsa-sha2-nistp521" -> JSchKeyType.ECDSA_SHA2_NISTP521;
            default -> type;
        };
    }

    /**
     * 校验Ed25519大小
     *
     * @param keySize 键大小
     * @return 处理结果
     * @throws JSchException 异常
     */
    private static int requireEd25519Size(int keySize) throws JSchException {
        if (keySize != 255 && keySize != 256) {
            throw new JSchException("Unsupported Ed25519 key size: " + keySize);
        }
        return keySize;
    }

    /**
     * 校验Rsa大小
     *
     * @param keySize 键大小
     * @return 处理结果
     * @throws JSchException 异常
     */
    private static int requireRsaSize(int keySize) throws JSchException {
        if (keySize < 1024 || keySize > 16384) {
            throw new JSchException("Unsupported RSA key size: " + keySize);
        }
        return keySize;
    }

    /**
     * 校验Dsa大小
     *
     * @param keySize 键大小
     * @return 处理结果
     * @throws JSchException 异常
     */
    private static int requireDsaSize(int keySize) throws JSchException {
        if (keySize != 1024) {
            throw new JSchException("Unsupported DSA key size: " + keySize);
        }
        return keySize;
    }

    /**
     * 校验Ecdsa大小
     *
     * @param keySize 键大小
     * @return 处理结果
     * @throws JSchException 异常
     */
    private static int requireEcdsaSize(int keySize) throws JSchException {
        return switch (keySize) {
            case 256, 384, 521 -> keySize;
            default -> throw new JSchException("Unsupported ECDSA key size: " + keySize);
        };
    }

    /**
     * 获取密码字节数组
     *
     * @param password 密码
     * @return 结果集合
     */
    private static byte[] passwordBytes(String password) {
        return StringUtil.isEmpty(password)
                ? null
                : password.getBytes(StandardCharsets.UTF_8);
    }
}
