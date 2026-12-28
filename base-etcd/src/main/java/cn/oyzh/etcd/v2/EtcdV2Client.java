package cn.oyzh.etcd.v2;

import cn.oyzh.common.security.TrustAllX509TrustManager;
import cn.oyzh.etcd.v2.model.EtcdV2Exception;
import cn.oyzh.etcd.v2.model.EtcdV2Member;
import cn.oyzh.etcd.v2.model.EtcdV2Node;
import cn.oyzh.etcd.v2.model.EtcdV2Response;
import cn.oyzh.etcd.v2.model.EtcdV2Role;
import cn.oyzh.etcd.v2.model.EtcdV2SelfStats;
import cn.oyzh.etcd.v2.model.EtcdV2User;
import cn.oyzh.etcd.v2.model.EtcdV2Version;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.TrustManager;
import java.io.IOException;
import java.net.ProxySelector;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * etcd v2 HTTP 客户端（基于 JDK HttpClient）
 *
 * @author oyzh
 * @since 2026-12-28
 */
public class EtcdV2Client implements AutoCloseable {

    /**
     * 端点地址
     */
    private final String endpoint;

    /**
     * 用户名
     */
    private final String username;

    /**
     * 密码
     */
    private final String password;

    /**
     * HTTP客户端
     */
    private final HttpClient httpClient;

    /**
     * 连接超时（毫秒）
     */
    private final int connectTimeout;

    /**
     * 请求超时（毫秒）
     */
    private final int requestTimeout;

    /**
     * 最近响应集群id
     */
    private volatile String lastClusterId;

    /**
     * 最近响应索引
     */
    private volatile long lastIndex;

    /**
     * 最近响应raft索引
     */
    private volatile long lastRaftIndex;

    /**
     * 最近响应raft任期
     */
    private volatile long lastRaftTerm;

    /**
     * 构造客户端
     *
     * @param endpoint         端点地址
     * @param username         用户名
     * @param password         密码
     * @param connectTimeout   连接超时（毫秒）
     * @param requestTimeout   请求超时（毫秒）
     * @param trustAllCerts    是否信任全部证书
     */
    public EtcdV2Client(String endpoint, String username, String password, int connectTimeout,
                        int requestTimeout, boolean trustAllCerts) {
        this.endpoint = endpoint == null ? "" : endpoint.replaceAll("/+$", "");
        this.username = username;
        this.password = password;
        this.connectTimeout = Math.max(connectTimeout, 1);
        this.requestTimeout = Math.max(requestTimeout, 1);
        try {
            HttpClient.Builder builder = HttpClient.newBuilder()
                    .version(HttpClient.Version.HTTP_1_1)
                    .connectTimeout(Duration.ofMillis(this.connectTimeout))
                    .followRedirects(HttpClient.Redirect.NEVER)
                    .proxy(ProxySelector.of(null));
            if (trustAllCerts) {
                SSLContext context = SSLContext.getInstance("TLS");
                context.init(null, new TrustManager[]{TrustAllX509TrustManager.INSTANCE}, new SecureRandom());
                SSLParameters parameters = new SSLParameters();
                parameters.setEndpointIdentificationAlgorithm("");
                builder.sslContext(context);
                builder.sslParameters(parameters);
            }
            this.httpClient = builder.build();
        } catch (Exception ex) {
            throw new EtcdV2Exception("Unable to initialize etcd v2 HTTP client: " + ex.getMessage(), ex);
        }
    }

    /**
     * 获取最近响应集群id
     *
     * @return 集群id
     */
    public String lastClusterId() {
        return lastClusterId;
    }

    /**
     * 获取最近响应索引
     *
     * @return 索引
     */
    public long lastIndex() {
        return lastIndex;
    }

    /**
     * 获取最近响应raft索引
     *
     * @return raft索引
     */
    public long lastRaftIndex() {
        return lastRaftIndex;
    }

    /**
     * 获取最近响应raft任期
     *
     * @return raft任期
     */
    public long lastRaftTerm() {
        return lastRaftTerm;
    }

    /**
     * 获取服务端版本
     *
     * @return 版本信息
     */
    public EtcdV2Version version() {
        String body = this.executeText("GET", "/version", null, null, null);
        EtcdV2Version version = new EtcdV2Version();
        if (body == null || body.isBlank()) {
            return version;
        }
        String text = body.trim();
        if (!text.startsWith("{")) {
            version.setServerVersion(text.replace("\"", ""));
            return version;
        }
        JSONObject json = JSON.parseObject(text);
        if (json != null) {
            version.setServerVersion(json.getString("etcdserver"));
            version.setClusterVersion(json.getString("etcdcluster"));
        }
        return version;
    }

    /**
     * 获取健康状态
     *
     * @return 是否健康
     */
    public boolean health() {
        try {
            String body = this.executeText("GET", "/health", null, null, null);
            if (body == null) {
                return false;
            }
            JSONObject json = JSON.parseObject(body);
            return json != null && "true".equalsIgnoreCase(String.valueOf(json.getString("health")));
        } catch (Exception ex) {
            return false;
        }
    }

    /**
     * 获取自身统计信息
     *
     * @return 统计信息
     */
    public EtcdV2SelfStats statsSelf() {
        String body = this.executeText("GET", "/v2/stats/self", null, null, null);
        EtcdV2SelfStats stats = new EtcdV2SelfStats();
        if (body == null || body.isBlank()) {
            return stats;
        }
        JSONObject json = JSON.parseObject(body);
        if (json == null) {
            return stats;
        }
        stats.setId(json.getString("id"));
        stats.setName(json.getString("name"));
        stats.setState(json.getString("state"));
        stats.setStartTime(json.getString("startTime"));
        JSONObject leaderInfo = json.getJSONObject("leaderInfo");
        if (leaderInfo != null) {
            stats.setLeader(leaderInfo.getString("leader"));
        }
        return stats;
    }

    /**
     * 读取Prometheus指标文本
     *
     * @return 指标文本
     */
    public String metrics() {
        return this.executeText("GET", "/metrics", null, null, null);
    }

    /**
     * 获取全部成员
     *
     * @return 成员列表
     */
    public List<EtcdV2Member> members() {
        String body = this.executeText("GET", "/v2/members", null, null, null);
        List<EtcdV2Member> members = new ArrayList<>();
        if (body == null || body.isBlank()) {
            return members;
        }
        JSONObject json = JSON.parseObject(body);
        JSONArray array = json == null ? null : json.getJSONArray("members");
        if (array != null) {
            for (int i = 0; i < array.size(); i++) {
                EtcdV2Member member = parseMember(array.getJSONObject(i));
                if (member != null) {
                    members.add(member);
                }
            }
        }
        return members;
    }

    /**
     * 添加成员
     *
     * @param peerURLs peer地址列表
     * @return 成员
     */
    public EtcdV2Member addMember(List<String> peerURLs) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("peerURLs", peerURLs == null ? new ArrayList<>() : peerURLs);
        String response = this.executeText("POST", "/v2/members", JSON.toJSONString(body), "application/json", null);
        if (response == null || response.isBlank()) {
            return null;
        }
        return parseMember(JSON.parseObject(response));
    }

    /**
     * 删除成员
     *
     * @param id 成员id
     */
    public void removeMember(String id) {
        this.executeText("DELETE", "/v2/members/" + encodeSegment(id), null, null, null);
    }

    /**
     * 修改成员peer地址
     *
     * @param id       成员id
     * @param peerURLs peer地址列表
     * @return 成员
     */
    public EtcdV2Member updateMember(String id, List<String> peerURLs) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("peerURLs", peerURLs == null ? new ArrayList<>() : peerURLs);
        String response = this.executeText("PUT", "/v2/members/" + encodeSegment(id),
                JSON.toJSONString(body), "application/json", null);
        if (response == null || response.isBlank()) {
            return null;
        }
        return parseMember(JSON.parseObject(response));
    }

    /**
     * 获取节点
     *
     * @param key       键
     * @param recursive 是否递归
     * @return 节点，不存在返回null
     */
    public EtcdV2Node get(String key, boolean recursive) {
        Map<String, String> query = new LinkedHashMap<>();
        if (recursive) {
            query.put("recursive", "true");
        }
        try {
            String body = this.executeText("GET", this.keyPath(key), null, null, query);
            EtcdV2Response response = parseResponse(body);
            return response == null ? null : response.getNode();
        } catch (EtcdV2Exception ex) {
            if (ex.getErrorCode() == 100) {
                return null;
            }
            throw ex;
        }
    }

    /**
     * 写入键值
     *
     * @param key        键
     * @param value      值
     * @param ttlSeconds 存活时间（秒），为空或小于等于0表示不设置
     * @return 响应
     */
    public EtcdV2Response put(String key, String value, Integer ttlSeconds) {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("value", value == null ? "" : value);
        if (ttlSeconds != null && ttlSeconds > 0) {
            form.put("ttl", String.valueOf(ttlSeconds));
        }
        String body = this.executeText("PUT", this.keyPath(key), this.encodeForm(form),
                "application/x-www-form-urlencoded", null);
        return parseResponse(body);
    }

    /**
     * 更新已存在的键值及TTL
     *
     * @param key        键
     * @param value      值
     * @param ttlSeconds 存活时间（秒），为空表示清除TTL
     * @return 响应
     */
    public EtcdV2Response setExisting(String key, String value, Integer ttlSeconds) {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("value", value == null ? "" : value);
        form.put("prevExist", "true");
        form.put("ttl", ttlSeconds != null && ttlSeconds > 0 ? String.valueOf(ttlSeconds) : "");
        String body = this.executeText("PUT", this.keyPath(key), this.encodeForm(form),
                "application/x-www-form-urlencoded", null);
        return parseResponse(body);
    }

    /**
     * 刷新TTL
     *
     * @param key        键
     * @param ttlSeconds 存活时间（秒）
     * @return 响应
     */
    public EtcdV2Response refreshTtl(String key, int ttlSeconds) {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("ttl", String.valueOf(ttlSeconds));
        form.put("refresh", "true");
        form.put("prevExist", "true");
        String body = this.executeText("PUT", this.keyPath(key), this.encodeForm(form),
                "application/x-www-form-urlencoded", null);
        return parseResponse(body);
    }

    /**
     * 在目录下按序创建键
     *
     * @param dir        目录
     * @param value      值
     * @param ttlSeconds 存活时间（秒）
     * @return 响应
     */
    public EtcdV2Response createInOrder(String dir, String value, int ttlSeconds) {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("value", value == null ? "" : value);
        if (ttlSeconds > 0) {
            form.put("ttl", String.valueOf(ttlSeconds));
        }
        String body = this.executeText("POST", this.keyPath(dir), this.encodeForm(form),
                "application/x-www-form-urlencoded", null);
        return parseResponse(body);
    }

    /**
     * 删除节点
     *
     * @param key       键
     * @param recursive 是否递归
     * @param dir       是否为目录
     * @return 响应
     */
    public EtcdV2Response delete(String key, boolean recursive, boolean dir) {
        Map<String, String> query = new LinkedHashMap<>();
        if (recursive) {
            query.put("recursive", "true");
        }
        if (dir) {
            query.put("dir", "true");
        }
        String body = this.executeText("DELETE", this.keyPath(key), null, null, query);
        return parseResponse(body);
    }

    /**
     * 获取认证状态
     *
     * @return 是否启用
     */
    public boolean authEnabled() {
        String body = this.executeText("GET", "/v2/auth/enable", null, null, null);
        if (body == null || body.isBlank()) {
            return false;
        }
        JSONObject json = JSON.parseObject(body);
        return json != null && json.getBooleanValue("enabled");
    }

    /**
     * 启用认证
     */
    public void authEnable() {
        this.executeText("PUT", "/v2/auth/enable", null, null, null);
    }

    /**
     * 关闭认证
     */
    public void authDisable() {
        this.executeText("DELETE", "/v2/auth/enable", null, null, null);
    }

    /**
     * 获取用户名列表
     *
     * @return 用户名列表
     */
    public List<String> userNames() {
        String body = this.executeText("GET", "/v2/auth/users", null, null, null);
        List<String> names = new ArrayList<>();
        if (body == null || body.isBlank()) {
            return names;
        }
        JSONObject json = JSON.parseObject(body);
        JSONArray array = json == null ? null : json.getJSONArray("users");
        if (array != null) {
            for (int i = 0; i < array.size(); i++) {
                JSONObject item = array.getJSONObject(i);
                if (item != null && item.getString("user") != null) {
                    names.add(item.getString("user"));
                }
            }
        }
        return names;
    }

    /**
     * 获取用户
     *
     * @param name 用户名
     * @return 用户，不存在返回null
     */
    public EtcdV2User user(String name) {
        try {
            String body = this.executeText("GET", "/v2/auth/users/" + encodeSegment(name), null, null, null);
            return parseUser(body, name);
        } catch (EtcdV2Exception ex) {
            if (ex.getErrorCode() == 100 || ex.getStatusCode() == 404) {
                return null;
            }
            throw ex;
        }
    }

    /**
     * 获取全部用户
     *
     * @return 用户列表
     */
    public List<EtcdV2User> users() {
        List<EtcdV2User> users = new ArrayList<>();
        for (String name : this.userNames()) {
            EtcdV2User user = this.user(name);
            if (user != null) {
                users.add(user);
            }
        }
        return users;
    }

    /**
     * 添加用户
     *
     * @param user     用户名
     * @param password 密码
     */
    public void userAdd(String user, String password) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("user", user);
        body.put("password", password == null ? "" : password);
        this.executeText("PUT", "/v2/auth/users/" + encodeSegment(user), JSON.toJSONString(body),
                "application/json", null);
    }

    /**
     * 删除用户
     *
     * @param user 用户名
     */
    public void userDelete(String user) {
        this.executeText("DELETE", "/v2/auth/users/" + encodeSegment(user), null, null, null);
    }

    /**
     * 修改用户密码
     *
     * @param user     用户名
     * @param password 密码
     */
    public void userChangePassword(String user, String password) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("user", user);
        body.put("password", password == null ? "" : password);
        this.executeText("PUT", "/v2/auth/users/" + encodeSegment(user), JSON.toJSONString(body),
                "application/json", null);
    }

    /**
     * 授予用户角色
     *
     * @param user 用户名
     * @param role 角色名
     */
    public void userGrantRole(String user, String role) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("user", user);
        body.put("grant", List.of(role));
        this.executeText("PUT", "/v2/auth/users/" + encodeSegment(user), JSON.toJSONString(body),
                "application/json", null);
    }

    /**
     * 撤销用户角色
     *
     * @param user 用户名
     * @param role 角色名
     */
    public void userRevokeRole(String user, String role) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("user", user);
        body.put("revoke", List.of(role));
        this.executeText("PUT", "/v2/auth/users/" + encodeSegment(user), JSON.toJSONString(body),
                "application/json", null);
    }

    /**
     * 获取角色名列表
     *
     * @return 角色名列表
     */
    public List<String> roleNames() {
        String body = this.executeText("GET", "/v2/auth/roles", null, null, null);
        List<String> names = new ArrayList<>();
        if (body == null || body.isBlank()) {
            return names;
        }
        JSONObject json = JSON.parseObject(body);
        JSONArray array = json == null ? null : json.getJSONArray("roles");
        if (array != null) {
            for (int i = 0; i < array.size(); i++) {
                JSONObject item = array.getJSONObject(i);
                if (item != null && item.getString("role") != null) {
                    names.add(item.getString("role"));
                }
            }
        }
        return names;
    }

    /**
     * 获取角色
     *
     * @param name 角色名
     * @return 角色，不存在返回null
     */
    public EtcdV2Role role(String name) {
        try {
            String body = this.executeText("GET", "/v2/auth/roles/" + encodeSegment(name), null, null, null);
            return parseRole(body, name);
        } catch (EtcdV2Exception ex) {
            if (ex.getErrorCode() == 100 || ex.getStatusCode() == 404) {
                return null;
            }
            throw ex;
        }
    }

    /**
     * 获取全部角色
     *
     * @return 角色列表
     */
    public List<EtcdV2Role> roles() {
        List<EtcdV2Role> roles = new ArrayList<>();
        for (String name : this.roleNames()) {
            EtcdV2Role role = this.role(name);
            if (role != null) {
                roles.add(role);
            }
        }
        return roles;
    }

    /**
     * 添加角色
     *
     * @param role 角色名
     */
    public void roleAdd(String role) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("role", role);
        this.executeText("PUT", "/v2/auth/roles/" + encodeSegment(role), JSON.toJSONString(body),
                "application/json", null);
    }

    /**
     * 删除角色
     *
     * @param role 角色名
     */
    public void roleDelete(String role) {
        this.executeText("DELETE", "/v2/auth/roles/" + encodeSegment(role), null, null, null);
    }

    /**
     * 授予角色权限
     *
     * @param role          角色名
     * @param readPatterns  只读权限模式
     * @param writePatterns 只写权限模式
     */
    public void roleGrant(String role, List<String> readPatterns, List<String> writePatterns) {
        this.changeRolePermissions(role, "grant", readPatterns, writePatterns);
    }

    /**
     * 撤销角色权限
     *
     * @param role          角色名
     * @param readPatterns  只读权限模式
     * @param writePatterns 只写权限模式
     */
    public void roleRevoke(String role, List<String> readPatterns, List<String> writePatterns) {
        this.changeRolePermissions(role, "revoke", readPatterns, writePatterns);
    }

    /**
     * 修改角色权限
     *
     * @param role          角色名
     * @param action        动作（grant/revoke）
     * @param readPatterns  只读权限模式
     * @param writePatterns 只写权限模式
     */
    private void changeRolePermissions(String role, String action, List<String> readPatterns,
                                       List<String> writePatterns) {
        Map<String, Object> kv = new LinkedHashMap<>();
        if (readPatterns != null && !readPatterns.isEmpty()) {
            kv.put("read", readPatterns);
        }
        if (writePatterns != null && !writePatterns.isEmpty()) {
            kv.put("write", writePatterns);
        }
        Map<String, Object> permission = new LinkedHashMap<>();
        permission.put("kv", kv);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("role", role);
        body.put(action, permission);
        this.executeText("PUT", "/v2/auth/roles/" + encodeSegment(role), JSON.toJSONString(body),
                "application/json", null);
    }

    /**
     * 关闭客户端
     */
    @Override
    public void close() {
        this.httpClient.close();
    }

    /**
     * 发送文本请求
     *
     * @param method      请求方法
     * @param path        路径
     * @param body        请求体
     * @param contentType 请求体类型
     * @param query       查询参数
     * @return 响应文本
     */
    private String executeText(String method, String path, String body, String contentType,
                               Map<String, String> query) {
        StringBuilder url = new StringBuilder(this.endpoint).append(path);
        if (query != null && !query.isEmpty()) {
            url.append(url.indexOf("?") >= 0 ? '&' : '?');
            url.append(this.encodeForm(query));
        }
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url.toString()))
                    .timeout(Duration.ofMillis(this.requestTimeout));
            if (this.username != null && !this.username.isEmpty()) {
                String token = this.username + ":" + (this.password == null ? "" : this.password);
                String encoded = Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));
                builder.header("Authorization", "Basic " + encoded);
            }
            if (body != null) {
                if (contentType != null) {
                    builder.header("Content-Type", contentType);
                }
                builder.method(method, HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8));
            } else {
                builder.method(method, HttpRequest.BodyPublishers.noBody());
            }
            HttpResponse<String> response = this.httpClient.send(builder.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            this.captureHeaders(response);
            int status = response.statusCode();
            String responseBody = response.body();
            if (status < 200 || status >= 300) {
                throw this.error(responseBody, status);
            }
            return responseBody;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new EtcdV2Exception("etcd v2 request interrupted: " + method + " " + path, ex);
        } catch (HttpTimeoutException ex) {
            throw new EtcdV2Exception("etcd v2 request timed out: " + method + " " + path, ex);
        } catch (IOException ex) {
            throw new EtcdV2Exception("Unable to connect to etcd v2 endpoint: " + this.endpoint + " (" + ex.getMessage() + ")", ex);
        }
    }

    /**
     * 捕获响应头元数据
     *
     * @param response 响应
     */
    private void captureHeaders(HttpResponse<String> response) {
        response.headers().firstValue("X-Etcd-Cluster-Id").ifPresent(value -> this.lastClusterId = value);
        response.headers().firstValue("X-Etcd-Index").ifPresent(value -> this.lastIndex = parseLong(value));
        response.headers().firstValue("X-Raft-Index").ifPresent(value -> this.lastRaftIndex = parseLong(value));
        response.headers().firstValue("X-Raft-Term").ifPresent(value -> this.lastRaftTerm = parseLong(value));
    }

    /**
     * 解析错误
     *
     * @param body   响应体
     * @param status HTTP状态码
     * @return 异常
     */
    private EtcdV2Exception error(String body, int status) {
        int code = status;
        String message = body == null ? "" : body;
        String cause = null;
        long index = this.lastIndex;
        if (body != null && !body.isBlank() && body.trim().startsWith("{")) {
            try {
                JSONObject json = JSON.parseObject(body);
                if (json != null) {
                    code = json.getIntValue("errorCode", status);
                    String text = json.getString("message");
                    if (text != null && !text.isBlank()) {
                        message = text;
                    }
                    cause = json.getString("cause");
                    index = json.getLongValue("index", index);
                }
            } catch (Exception ignored) {
                // 非标准JSON错误响应按原始文本返回
            }
        }
        return new EtcdV2Exception(message, code, cause, index, status);
    }

    /**
     * 解析响应
     *
     * @param body 响应文本
     * @return 响应
     */
    private static EtcdV2Response parseResponse(String body) {
        if (body == null || body.isBlank()) {
            return null;
        }
        JSONObject json = JSON.parseObject(body);
        if (json == null) {
            return null;
        }
        EtcdV2Response response = new EtcdV2Response();
        response.setAction(json.getString("action"));
        response.setNode(parseNode(json.getJSONObject("node")));
        response.setPrevNode(parseNode(json.getJSONObject("prevNode")));
        return response;
    }

    /**
     * 解析节点
     *
     * @param json 节点json
     * @return 节点
     */
    public static EtcdV2Node parseNode(JSONObject json) {
        if (json == null) {
            return null;
        }
        EtcdV2Node node = new EtcdV2Node();
        node.setKey(json.getString("key"));
        node.setValue(json.getString("value"));
        node.setDir(json.getBooleanValue("dir"));
        node.setModifiedIndex(json.getLongValue("modifiedIndex"));
        node.setCreatedIndex(json.getLongValue("createdIndex"));
        node.setExpiration(json.getString("expiration"));
        if (json.containsKey("ttl")) {
            node.setTtl(json.getLong("ttl"));
        }
        JSONArray nodes = json.getJSONArray("nodes");
        List<EtcdV2Node> children = new ArrayList<>();
        if (nodes != null) {
            for (int i = 0; i < nodes.size(); i++) {
                EtcdV2Node child = parseNode(nodes.getJSONObject(i));
                if (child != null) {
                    children.add(child);
                }
            }
        }
        node.setNodes(children);
        return node;
    }

    /**
     * 解析成员
     *
     * @param json 成员json
     * @return 成员
     */
    private static EtcdV2Member parseMember(JSONObject json) {
        if (json == null) {
            return null;
        }
        EtcdV2Member member = new EtcdV2Member();
        member.setId(json.getString("id"));
        member.setName(json.getString("name"));
        member.setPeerURLs(stringList(json.getJSONArray("peerURLs")));
        member.setClientURLs(stringList(json.getJSONArray("clientURLs")));
        return member;
    }

    /**
     * 解析用户
     *
     * @param body 响应文本
     * @param name 用户名
     * @return 用户
     */
    private static EtcdV2User parseUser(String body, String name) {
        EtcdV2User user = new EtcdV2User();
        user.setName(name);
        if (body == null || body.isBlank()) {
            return user;
        }
        JSONObject json = JSON.parseObject(body);
        if (json == null) {
            return user;
        }
        JSONArray roles = json.getJSONArray("roles");
        List<String> names = new ArrayList<>();
        if (roles != null) {
            for (int i = 0; i < roles.size(); i++) {
                Object item = roles.get(i);
                if (item instanceof String text) {
                    names.add(text);
                } else if (item instanceof JSONObject object) {
                    String role = object.getString("role");
                    if (role != null) {
                        names.add(role);
                    }
                }
            }
        }
        user.setRoles(names);
        return user;
    }

    /**
     * 解析角色
     *
     * @param body 响应文本
     * @param name 角色名
     * @return 角色
     */
    private static EtcdV2Role parseRole(String body, String name) {
        EtcdV2Role role = new EtcdV2Role();
        role.setName(name);
        if (body == null || body.isBlank()) {
            return role;
        }
        JSONObject json = JSON.parseObject(body);
        if (json == null) {
            return role;
        }
        JSONObject permissions = json.getJSONObject("permissions");
        JSONObject kv = permissions == null ? null : permissions.getJSONObject("kv");
        if (kv != null) {
            role.setReadPatterns(stringList(kv.getJSONArray("read")));
            role.setWritePatterns(stringList(kv.getJSONArray("write")));
        }
        return role;
    }

    /**
     * 转换字符串列表
     *
     * @param array json数组
     * @return 字符串列表
     */
    private static List<String> stringList(JSONArray array) {
        List<String> list = new ArrayList<>();
        if (array != null) {
            for (int i = 0; i < array.size(); i++) {
                String value = array.getString(i);
                if (value != null) {
                    list.add(value);
                }
            }
        }
        return list;
    }

    /**
     * 生成键路径
     *
     * @param key 键
     * @return 路径
     */
    private String keyPath(String key) {
        if (key == null || key.isEmpty() || "/".equals(key)) {
            return "/v2/keys/";
        }
        String value = key.startsWith("/") ? key : "/" + key;
        StringBuilder path = new StringBuilder("/v2/keys");
        String[] segments = value.split("/", -1);
        for (int i = 0; i < segments.length; i++) {
            if (i == 0 && segments[i].isEmpty()) {
                continue;
            }
            path.append('/').append(encodeSegment(segments[i]));
        }
        return path.toString();
    }

    /**
     * 编码表单或查询参数
     *
     * @param values 参数
     * @return 编码文本
     */
    private String encodeForm(Map<String, String> values) {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, String> entry : values.entrySet()) {
            if (builder.length() > 0) {
                builder.append('&');
            }
            builder.append(encodeSegment(entry.getKey())).append('=');
            builder.append(encodeSegment(entry.getValue() == null ? "" : entry.getValue()));
        }
        return builder.toString();
    }

    /**
     * 编码路径片段
     *
     * @param value 文本
     * @return 编码文本
     */
    private static String encodeSegment(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    /**
     * 解析长整型
     *
     * @param value 文本
     * @return 数值
     */
    private static long parseLong(String value) {
        try {
            return Long.parseLong(value.trim());
        } catch (Exception ex) {
            return 0;
        }
    }
}