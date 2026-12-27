//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package cn.oyzh.i18n.baidu;

import cn.oyzh.common.log.JulLog;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.Map;

/**
 * http请求
 *
 * @author oyzh
 * @since 2025-01-23
 */
class HttpGet {

    /**
     * 连接超时时间（毫秒）
     */
    protected static final int SOCKET_TIMEOUT = 10000;

    /**
     * GET请求方法名
     */
    protected static final String GET = "GET";

    /**
     * 信任所有证书的信任管理器
     */
    private static TrustManager myX509TrustManager = new X509TrustManager() {
        /**
         * 获取受信任的证书颁发者
         *
         * @return 证书颁发者数组，此处返回null表示信任所有颁发者
         */
        public X509Certificate[] getAcceptedIssuers() {
            return null;
        }

        /**
         * 校验服务端证书
         *
         * @param chain    证书链
         * @param authType 认证类型
         * @throws CertificateException 证书校验异常
         */
        public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
        }

        /**
         * 校验客户端证书
         *
         * @param chain    证书链
         * @param authType 认证类型
         * @throws CertificateException 证书校验异常
         */
        public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
        }
    };

    /**
     * 构造HttpGet实例
     */
    HttpGet() {
    }

    /**
     * 发起GET请求并返回响应内容
     *
     * @param host   请求地址
     * @param params 请求参数
     * @return 响应内容，请求失败时返回null
     */
    public static String get(String host, Map<String, String> params) {
        try {
            SSLContext sslcontext = SSLContext.getInstance("TLS");
            sslcontext.init((KeyManager[]) null, new TrustManager[]{myX509TrustManager}, (SecureRandom) null);
            String sendUrl = getUrlWithQueryString(host, params);
            URL uri = new URL(sendUrl);
            HttpURLConnection conn = (HttpURLConnection) uri.openConnection();
            if (conn instanceof HttpsURLConnection) {
                ((HttpsURLConnection) conn).setSSLSocketFactory(sslcontext.getSocketFactory());
            }

            conn.setConnectTimeout(SOCKET_TIMEOUT);
            conn.setReadTimeout(SOCKET_TIMEOUT);
            conn.setRequestMethod("GET");
            int statusCode = conn.getResponseCode();
            if (statusCode != 200) {
                System.out.println("Http错误码：" + statusCode);
            }

            InputStream is = conn.getInputStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            StringBuilder builder = new StringBuilder();
            String line = null;

            while ((line = br.readLine()) != null) {
                builder.append(line);
            }

            String text = builder.toString();
            close(br);
            close(is);
            conn.disconnect();
            return text;
        } catch (MalformedURLException e) {
            JulLog.error("Exception caught", e);
        } catch (IOException e) {
            JulLog.error("Exception caught", e);
        } catch (KeyManagementException e) {
            JulLog.error("Exception caught", e);
        } catch (NoSuchAlgorithmException e) {
            JulLog.error("Exception caught", e);
        }

        return null;
    }

    /**
     * 将请求参数拼接到请求地址后形成完整URL
     *
     * @param url    请求地址
     * @param params 请求参数，为null时直接返回原地址
     * @return 拼接参数后的URL
     */
    public static String getUrlWithQueryString(String url, Map<String, String> params) {
        if (params == null) {
            return url;
        } else {
            StringBuilder builder = new StringBuilder(url);
            if (url.contains("?")) {
                builder.append("&");
            } else {
                builder.append("?");
            }

            int i = 0;

            for (String key : params.keySet()) {
                String value = (String) params.get(key);
                if (value != null) {
                    if (i != 0) {
                        builder.append('&');
                    }

                    builder.append(key);
                    builder.append('=');
                    builder.append(encode(value));
                    ++i;
                }
            }

            return builder.toString();
        }
    }

    /**
     * 关闭可关闭的资源，忽略关闭时的异常
     *
     * @param closeable 待关闭的资源
     */
    protected static void close(Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (IOException e) {
                JulLog.error("Exception caught", e);
            }
        }

    }

    /**
     * 对参数值进行utf-8编码
     *
     * @param input 待编码内容
     * @return 编码后的内容，输入为null时返回空字符串
     */
    public static String encode(String input) {
        if (input == null) {
            return "";
        } else {
            try {
                return URLEncoder.encode(input, "utf-8");
            } catch (UnsupportedEncodingException e) {
                JulLog.error("Exception caught", e);
                return input;
            }
        }
    }

//    static class HttpGet$1 implements X509TrustManager {
//        HttpGet$1() {
//        }
//
//        public X509Certificate[] getAcceptedIssuers() {
//            return null;
//        }
//
//        public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
//        }
//
//        public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
//        }
//    }
}
