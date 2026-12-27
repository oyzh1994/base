package cn.oyzh.ssh.jsch;

import cn.oyzh.ssh.util.JschUtil;

/**
 * JSchAgentDescriptors 类。
 *
 * @author oyzh
 * @since 2026-10-22
 */
public final class JSchAgentDescriptors {

    public static final String PAGEANT_IDENTITY_AGENT = JschUtil.PAGEANT_IDENTITY_AGENT;

    public static final String UNIX_IDENTITY_AGENT = JschUtil.UNIX_IDENTITY_AGENT;

    /**
     * 构造JSchAgentDescriptors实例
     */
    private JSchAgentDescriptors() {
    }

    /**
     * 获取默认值IdentityAgent
     *
     * @return 结果字符串
     */
    public static String defaultIdentityAgent() {
        return JschUtil.defaultIdentityAgent();
    }
}
