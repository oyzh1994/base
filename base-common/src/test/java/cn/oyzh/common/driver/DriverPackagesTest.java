package cn.oyzh.common.driver;

import org.junit.Assert;
import org.junit.Test;

import java.util.List;

/**
 * 多版本场景下的版本挑选与声明校验。
 *
 * <p>协议驱动允许并存多个版本，判定与展示只用一个代表版本：满足策略的优先，
 * 没有就取最高的。安装也只接受清单声明过的版本。</p>
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class DriverPackagesTest {

    /**
     * 装了新旧两个版本、应用要求新版本时，不能因为并存反而判成需升级。
     */
    @Test
    public void matchingVersionWinsOverHighest() {
        String installed = DriverPackages.chooseInstalled("9.0.3",
                DriverVersionPolicy.EXACT, List.of("9.0.2", "9.0.3"));
        Assert.assertEquals("9.0.3", installed);
        Assert.assertEquals(DriverVersionStatus.MATCH,
                DriverVersionCheck.status("9.0.3", installed, DriverVersionPolicy.EXACT));
    }

    /**
     * 没有满足策略的版本时取最高的，结论为版本偏低。
     */
    @Test
    public void highestIsUsedWhenNothingMatches() {
        String installed = DriverPackages.chooseInstalled("9.0.3",
                DriverVersionPolicy.EXACT, List.of("8.5.17", "9.0.1"));
        Assert.assertEquals("9.0.1", installed);
        Assert.assertEquals(DriverVersionStatus.OUTDATED,
                DriverVersionCheck.status("9.0.3", installed, DriverVersionPolicy.EXACT));
    }

    /**
     * 未安装时没有代表版本。
     */
    @Test
    public void emptyInstalledChoosesNothing() {
        Assert.assertNull(DriverPackages.chooseInstalled("1.0.0",
                DriverVersionPolicy.EXACT, List.of()));
        Assert.assertNull(DriverPackages.chooseInstalled("1.0.0", null, null));
    }

    /**
     * 声明版本列表：推荐版本排最前且去重。
     */
    @Test
    public void declaredVersionsKeepRecommendedFirst() {
        DriverPackage driverPackage = new DriverPackage();
        driverPackage.setId("telnet");
        driverPackage.setVersion("3.13.0");
        driverPackage.setVersions(List.of("3.11.1", "3.13.0", " "));

        Assert.assertEquals(List.of("3.13.0", "3.11.1"), driverPackage.declaredVersions());
        Assert.assertTrue(driverPackage.isMultiVersion());
        Assert.assertTrue(driverPackage.supportsVersion("3.11.1"));
        Assert.assertFalse(driverPackage.supportsVersion("3.12.0"));
    }

    /**
     * 只声明一个版本时仍是单版本语义（安装即替换）。
     */
    @Test
    public void singleDeclaredVersionIsNotMulti() {
        DriverPackage driverPackage = new DriverPackage();
        driverPackage.setId("http");
        driverPackage.setVersion("5.3.2");
        Assert.assertFalse(driverPackage.isMultiVersion());
        Assert.assertEquals(List.of("5.3.2"), driverPackage.declaredVersions());
    }
}
