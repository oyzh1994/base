package cn.oyzh.pkg.compact;

import java.net.URL;
import java.net.URLClassLoader;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 启动器类加载器。
 *
 * <p>应用进程里的业务类都由它定义，所以它的 URL 列表就是「应用类路径」。
 * 与标准 {@link URLClassLoader} 只差一件事：把 {@code addURL} 暴露出来，
 * 允许运行期把新的 jar 接进类路径。</p>
 *
 * <p>需要它的原因：协议驱动（redis / smb / s3 / http 等）的第三方类库不随发行包
 * 发布，而是按需下载到用户驱动目录。业务代码在编译期就引用了这些类库，运行时
 * 由「定义业务类的加载器」去解析依赖，所以只有把驱动 jar 接进应用类路径才生效；
 * 换一个子加载器加载驱动类是行不通的（业务侧引用的客户端类会落到另一个类域，
 * 出现同一个类的两个副本）。</p>
 *
 * <p>版本选择交给业务侧：这里只接收「要接哪些 jar」，不判断该用哪个版本。</p>
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class LauncherClassLoader extends URLClassLoader {

    /**
     * 已接入的 URL（外部形式），用于去重。
     */
    private final Set<String> appended = ConcurrentHashMap.newKeySet();

    /**
     * 构造LauncherClassLoader实例
     *
     * @param urls   启动类路径
     * @param parent 父加载器
     */
    public LauncherClassLoader(URL[] urls, ClassLoader parent) {
        super(urls, parent);
        this.track(urls);
    }

    /**
     * 接入一个 jar，重复接入时忽略。
     *
     * @param url jar 的 URL
     * @return 本次真正接入返回 true
     */
    public boolean append(URL url) {
        if (url == null || !this.appended.add(url.toExternalForm())) {
            return false;
        }
        this.addURL(url);
        return true;
    }

    /**
     * 批量接入 jar。
     *
     * @param urls jar 的 URL 列表
     * @return 本次真正接入的数量
     */
    public int appendAll(Collection<URL> urls) {
        if (urls == null || urls.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (URL url : urls) {
            if (this.append(url)) {
                count++;
            }
        }
        return count;
    }

    /**
     * 判断某个 jar 是否已接入。
     *
     * @param url jar 的 URL
     * @return 已接入返回 true
     */
    public boolean appended(URL url) {
        return url != null && this.appended.contains(url.toExternalForm());
    }

    /**
     * 记录启动时已有的 URL。
     *
     * @param urls 启动类路径
     */
    private void track(URL[] urls) {
        if (urls != null) {
            for (URL url : urls) {
                if (url != null) {
                    this.appended.add(url.toExternalForm());
                }
            }
        }
    }

    /**
     * 当前的启动器类加载器。
     *
     * <p>业务类的定义加载器就是它，所以业务侧优先传
     * {@code Xxx.class.getClassLoader()} 判断；这里给一个不依赖业务类的兜底入口，
     * 先看线程上下文加载器，再看本类自己的加载器。</p>
     *
     * @return 启动器类加载器，非启动器启动（例如 IDE 直接运行）时返回 null
     */
    public static LauncherClassLoader current() {
        ClassLoader context = Thread.currentThread().getContextClassLoader();
        if (context instanceof LauncherClassLoader loader) {
            return loader;
        }
        ClassLoader own = LauncherClassLoader.class.getClassLoader();
        return own instanceof LauncherClassLoader loader ? loader : null;
    }
}
