package cn.oyzh.common.driver;

import org.junit.Assert;
import org.junit.Test;

import java.util.List;

/**
 * 驱动版本策略与一致性结论测试。
 *
 * @author oyzh
 * @since 2026-12-07
 */
public class DriverVersionCheckTest {

    @Test
    public void exactPolicyRejectsAnyOtherVersion() {
        DriverVersionPolicy policy = DriverVersionPolicy.of("exact");
        Assert.assertTrue(policy.accepts("7.1.0", "7.1.0"));
        Assert.assertFalse(policy.accepts("7.1.0", "7.1.1"));
        Assert.assertFalse(policy.accepts("7.1.0", "7.0.9"));
    }

    @Test
    public void prefixPolicyAcceptsSameLine() {
        DriverVersionPolicy policy = DriverVersionPolicy.of("prefix");
        Assert.assertTrue(policy.accepts("7.1.0", "7.1.9"));
        Assert.assertFalse(policy.accepts("7.1.0", "7.2.0"));
    }

    @Test
    public void minPolicyAllowsUpgradeOnly() {
        DriverVersionPolicy policy = DriverVersionPolicy.of("min");
        Assert.assertTrue(policy.accepts("7.1.0", "7.2.0"));
        Assert.assertFalse(policy.accepts("7.1.0", "7.0.9"));
    }

    @Test
    public void nonePolicySkipsCheck() {
        DriverVersionCheck check = DriverVersionCheck.of("custom", "Custom", List.of("ssh"),
                null, null, DriverVersionPolicy.NONE, true);
        Assert.assertEquals(DriverVersionStatus.UNCHECKED, check.status());
        Assert.assertFalse(check.needsUpgrade());
        Assert.assertFalse(check.isBlocking());
    }

    @Test
    public void missingVersionIsOutdatedWhenOlder() {
        DriverVersionCheck check = DriverVersionCheck.of("redis", "Redis", List.of("redis"),
                "7.1.0", "7.0.0", DriverVersionPolicy.EXACT, true);
        Assert.assertEquals(DriverVersionStatus.OUTDATED, check.status());
        Assert.assertTrue(check.needsUpgrade());
        Assert.assertTrue(check.isBlocking());
        Assert.assertTrue(check.binds("redis"));
        Assert.assertFalse(check.binds("valkey"));
    }

    @Test
    public void newerVersionAsksForApplicationUpgrade() {
        DriverVersionCheck check = DriverVersionCheck.of("redis", "Redis", List.of("redis"),
                "7.1.0", "8.0.0", DriverVersionPolicy.EXACT, false);
        Assert.assertEquals(DriverVersionStatus.NEWER, check.status());
        // 驱动比应用新：不是「升级驱动」，而是应用该升级了
        Assert.assertFalse(check.needsUpgrade());
        Assert.assertTrue(check.status().needsAttention());
        // strict=false 时只提示，不阻断
        Assert.assertFalse(check.isBlocking());
        // strict=true 时版本不一致即阻断，避免用错版本的类库连库
        Assert.assertTrue(DriverVersionCheck.of("redis", "Redis", List.of("redis"),
                "7.1.0", "8.0.0", DriverVersionPolicy.EXACT, true).isBlocking());
    }

    @Test
    public void notInstalledProtocolIsMissing() {
        // 协议驱动不随应用发布，没装就是缺失，需要用户从驱动页安装
        DriverVersionCheck missing = DriverVersionCheck.of("telnet", "Telnet",
                List.of("telnet"), "3.13.0", null, DriverVersionPolicy.EXACT, false);
        Assert.assertEquals(DriverVersionStatus.MISSING, missing.status());
        Assert.assertTrue(missing.needsUpgrade());
        Assert.assertTrue(missing.status().needsAttention());
        Assert.assertFalse(missing.isBlocking());

        DriverVersionCheck empty = DriverVersionCheck.of("rsh", "RSH",
                List.of("rsh"), "3.13.0", "", DriverVersionPolicy.EXACT, false);
        Assert.assertEquals(DriverVersionStatus.MISSING, empty.status());
    }

    @Test
    public void unknownVersionIsReported() {
        DriverVersionCheck check = DriverVersionCheck.of("smbj", "SMB", List.of("smb"),
                "0.14.0", "unknown", DriverVersionPolicy.EXACT, false);
        Assert.assertEquals(DriverVersionStatus.UNKNOWN_VERSION, check.status());
        Assert.assertTrue(check.needsUpgrade());
    }

    @Test
    public void normalizeVersionAcceptsNumericOnlyVersion() {
        // 纯数字大版本（如 Trino 435）必须能识别，否则版本目录被判为 unknown
        Assert.assertEquals("435", DriverLayout.normalizeVersion("435"));
        Assert.assertEquals("2024", DriverLayout.normalizeVersion("2024"));
        // 带点版本仍按原样提取
        Assert.assertEquals("7.1.0", DriverLayout.normalizeVersion("7.1.0"));
        Assert.assertEquals("3.6.0", DriverLayout.normalizeVersion("taos-jdbcdriver-3.6.0"));
        // 带限定符
        Assert.assertEquals("3.1.4.RELEASE", DriverLayout.normalizeVersion("3.1.4.RELEASE"));
        // 无数字文本仍返回空串，交由上层回退到 unknown
        Assert.assertEquals("", DriverLayout.normalizeVersion("unknown"));
        Assert.assertEquals("", DriverLayout.normalizeVersion(""));
        // 目录名同样接受纯数字版本
        Assert.assertEquals("trino-jdbc-remote-435",
                DriverLayout.versionDirName("trino-jdbc", "remote", "435"));
    }

    @Test
    public void versionComparisonIsNatural() {
        Assert.assertTrue(DriverVersions.compare("2.5.10", "2.5.9") > 0);
        Assert.assertTrue(DriverVersions.compare("7.1.0", "7.1") == 0);
        Assert.assertEquals("7.1.", DriverVersions.lineOf("7.1.0"));
        Assert.assertEquals("4", DriverVersions.lineOf("4"));
    }

    @Test
    public void versionComparisonHandlesReleaseQualifiers() {
        Assert.assertEquals(0, DriverVersions.compare("3.1.4.RELEASE", "3.1.4"));
        Assert.assertTrue(DriverVersions.compare("1.0-beta", "1.0.0-beta") < 0);
        Assert.assertTrue(DriverVersions.compare("1.0-alpha", "1.0-beta") < 0);
        Assert.assertTrue(DriverVersions.compare("1.0-rc1", "1.0") < 0);
        Assert.assertTrue(DriverVersions.compare("1.0-beta", "1.0.0") < 0);
        Assert.assertTrue(DriverVersions.compare("1.0-sp1", "1.0") > 0);
    }

    @Test
    public void protocolDriverBindsItsOwnProtocol() {
        // 一个协议一条声明：Telnet 与 RSH 共用 commons-net 制品，但是两条独立声明
        DriverPackage telnet = new DriverPackage();
        telnet.setId("telnet");
        telnet.setName("Telnet");
        telnet.setVersion("3.13.0");
        telnet.setProtocols(List.of("telnet"));
        telnet.setDriverClass("org.apache.commons.net.telnet.TelnetClient");
        telnet.setPolicy("exact");
        Assert.assertTrue(telnet.binds("TELNET"));
        Assert.assertFalse(telnet.binds("rsh"));
        Assert.assertEquals(DriverVersionPolicy.EXACT, telnet.versionPolicy());
        // 清单里的 driverClass 与元数据里的 anchorClass 是同一个字段
        Assert.assertEquals("org.apache.commons.net.telnet.TelnetClient",
                telnet.getAnchorClass());

        DriverVersionCheck check = DriverPackages.check(telnet, "3.13.0");
        Assert.assertEquals(DriverVersionStatus.MATCH, check.status());
        Assert.assertEquals(1, check.protocols().size());
    }

    @Test
    public void packageWithoutAnchorHasNoLinkedVersion() {
        Assert.assertEquals("", DriverPackages.classpathVersion(null));
        Assert.assertEquals("", DriverPackages.classpathVersion("cn.oyzh.common.driver.NotExists"));
        // 测试期类是 classes 目录，读不到版本
        Assert.assertEquals("", DriverPackages.classpathVersion(DriverPackage.class.getName()));
    }
}
