package cn.oyzh.etcd.v2;

import cn.oyzh.etcd.v2.model.EtcdV2Exception;
import cn.oyzh.etcd.v2.model.EtcdV2Member;
import cn.oyzh.etcd.v2.model.EtcdV2Node;
import cn.oyzh.etcd.v2.model.EtcdV2Role;
import cn.oyzh.etcd.v2.model.EtcdV2SelfStats;
import cn.oyzh.etcd.v2.model.EtcdV2User;
import cn.oyzh.etcd.v2.model.EtcdV2Version;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * etcd v2 HTTP 客户端单元测试（本地 JDK HttpServer 模拟服务端）
 *
 * @author oyzh
 * @since 2026-12-28
 */
public class EtcdV2ClientTest {

    private HttpServer server;

    private EtcdV2Client client;

    private volatile int responseStatus = 200;

    private volatile String responseBody = "";

    private volatile long index = 0;

    private volatile long raftIndex = 0;

    private volatile long raftTerm = 0;

    private volatile String method;

    private volatile String rawPath;

    private volatile String rawQuery;

    private volatile String requestBody;

    private volatile String authorization;

    @Before
    public void setUp() throws IOException {
        this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        this.server.createContext("/", this::handle);
        this.server.start();
        int port = this.server.getAddress().getPort();
        this.client = new EtcdV2Client("http://127.0.0.1:" + port + "/", "root", "p@ss:word", 2000, 3000, false);
    }

    @After
    public void tearDown() {
        if (this.client != null) {
            this.client.close();
        }
        if (this.server != null) {
            this.server.stop(0);
        }
    }

    private void handle(HttpExchange exchange) throws IOException {
        this.method = exchange.getRequestMethod();
        this.rawPath = exchange.getRequestURI().getRawPath();
        this.rawQuery = exchange.getRequestURI().getRawQuery();
        this.authorization = exchange.getRequestHeaders().getFirst("Authorization");
        this.requestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        if (this.index > 0) {
            exchange.getResponseHeaders().set("X-Etcd-Cluster-Id", "cdf818194e3a8c32");
            exchange.getResponseHeaders().set("X-Etcd-Index", String.valueOf(this.index));
        }
        if (this.raftIndex > 0) {
            exchange.getResponseHeaders().set("X-Raft-Index", String.valueOf(this.raftIndex));
        }
        if (this.raftTerm > 0) {
            exchange.getResponseHeaders().set("X-Raft-Term", String.valueOf(this.raftTerm));
        }
        byte[] bytes = this.responseBody.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(this.responseStatus, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private void respond(String body) {
        this.responseStatus = 200;
        this.responseBody = body;
    }

    private void resetHeaders() {
        this.index = 0;
        this.raftIndex = 0;
        this.raftTerm = 0;
    }

    @Test
    public void versionStatsAndMembers() {
        this.index = 123;
        this.raftIndex = 456;
        this.raftTerm = 7;
        this.respond("{\"etcdserver\":\"3.5.17\",\"etcdcluster\":\"3.5.0\"}");
        EtcdV2Version version = this.client.version();
        assertEquals("3.5.17", version.getServerVersion());
        assertEquals("3.5.0", version.getClusterVersion());
        assertEquals("/version", this.rawPath);
        assertEquals(123, this.client.lastIndex());
        assertEquals("cdf818194e3a8c32", this.client.lastClusterId());
        assertEquals(456, this.client.lastRaftIndex());
        assertEquals(7, this.client.lastRaftTerm());
        // 纯文本版本响应
        this.respond("\"3.5.17\"");
        assertEquals("3.5.17", this.client.version().getServerVersion());
        // 自身统计
        this.resetHeaders();
        this.respond("{\"id\":\"abc\",\"name\":\"node1\",\"state\":\"Leader\","
                + "\"startTime\":\"2026-01-01T00:00:00Z\",\"leaderInfo\":{\"leader\":\"abc\"}}");
        EtcdV2SelfStats stats = this.client.statsSelf();
        assertEquals("/v2/stats/self", this.rawPath);
        assertEquals("abc", stats.getId());
        assertEquals("node1", stats.getName());
        assertEquals("Leader", stats.getState());
        assertEquals("abc", stats.getLeader());
        assertNotNull(stats.getStartTime());
        // 成员
        this.respond("{\"members\":[{\"id\":\"abc\",\"name\":\"node1\","
                + "\"peerURLs\":[\"http://127.0.0.1:2380\"],\"clientURLs\":[\"http://127.0.0.1:2379\"]}]}");
        List<EtcdV2Member> members = this.client.members();
        assertEquals(1, members.size());
        EtcdV2Member member = members.get(0);
        assertEquals("abc", member.getId());
        assertEquals("node1", member.getName());
        assertEquals(List.of("http://127.0.0.1:2380"), member.getPeerURLs());
        assertEquals(List.of("http://127.0.0.1:2379"), member.getClientURLs());
        assertTrue(member.getPeerURLs().contains("http://127.0.0.1:2380"));
        // 成员增删改
        this.respond("{\"id\":\"def\",\"name\":\"node2\",\"peerURLs\":[\"http://127.0.0.1:12380\"]}");
        EtcdV2Member added = this.client.addMember(List.of("http://127.0.0.1:12380"));
        assertEquals("POST", this.method);
        assertEquals("/v2/members", this.rawPath);
        assertEquals("{\"peerURLs\":[\"http://127.0.0.1:12380\"]}", this.requestBody);
        assertNotNull(added);
        this.respond("{\"id\":\"def\",\"peerURLs\":[\"http://127.0.0.1:22380\"]}");
        this.client.updateMember("def", List.of("http://127.0.0.1:22380"));
        assertEquals("PUT", this.method);
        assertEquals("/v2/members/def", this.rawPath);
        this.respond("{}");
        this.client.removeMember("def");
        assertEquals("DELETE", this.method);
        assertEquals("/v2/members/def", this.rawPath);
    }

    @Test
    public void keysApiEncodingAndErrors() {
        this.index = 50;
        this.raftTerm = 2;
        this.respond("{\"action\":\"get\",\"node\":{\"key\":\"/中文/a b\",\"value\":\"v\","
                + "\"modifiedIndex\":50,\"createdIndex\":49}}");
        EtcdV2Node node = this.client.get("/中文/a b", true);
        assertNotNull(node);
        assertEquals("/中文/a b", node.getKey());
        assertEquals("v", node.getValue());
        assertFalse(node.isDir());
        assertEquals("GET", this.method);
        assertEquals("/v2/keys/%E4%B8%AD%E6%96%87/a%20b", this.rawPath);
        assertEquals("recursive=true", this.rawQuery);
        String expectedAuth = "Basic " + Base64.getEncoder()
                .encodeToString("root:p@ss:word".getBytes(StandardCharsets.UTF_8));
        assertEquals(expectedAuth, this.authorization);
        // 根路径规范化
        this.respond("{\"action\":\"get\",\"node\":{\"dir\":true,\"nodes\":[{\"key\":\"/a\",\"value\":\"1\"}]}}");
        EtcdV2Node root = this.client.get("/", true);
        assertEquals("/v2/keys/", this.rawPath);
        assertNotNull(root);
        assertTrue(root.isDir());
        assertEquals(1, root.getNodes().size());
        // 键不存在返回 null
        this.responseStatus = 404;
        this.responseBody = "{\"errorCode\":100,\"message\":\"Key not found\",\"cause\":\"/missing\",\"index\":50}";
        assertNull(this.client.get("/missing", false));
        // 其他错误保留错误码/原因/索引/HTTP状态
        this.responseStatus = 500;
        this.responseBody = "{\"errorCode\":101,\"message\":\"Compare failed\",\"cause\":\"[a != b]\",\"index\":77}";
        try {
            this.client.get("/compare", false);
            throw new AssertionError("expected EtcdV2Exception");
        } catch (EtcdV2Exception ex) {
            assertEquals(101, ex.getErrorCode());
            assertEquals("Compare failed", ex.getMessage());
            assertEquals("[a != b]", ex.getErrorCause());
            assertEquals(77, ex.getIndex());
            assertEquals(500, ex.getStatusCode());
        }
        // 非 JSON 错误
        this.responseStatus = 502;
        this.responseBody = "bad gateway";
        try {
            this.client.get("/bad", false);
            throw new AssertionError("expected EtcdV2Exception");
        } catch (EtcdV2Exception ex) {
            assertEquals(502, ex.getStatusCode());
            assertTrue(ex.getMessage().contains("bad gateway"));
        }
        // 嵌套节点解析
        JSONObject json = JSON.parseObject("{\"key\":\"/dir\",\"dir\":true,\"modifiedIndex\":10,"
                + "\"createdIndex\":9,\"ttl\":30,\"nodes\":[{\"key\":\"/dir/a\",\"value\":\"1\"}]}");
        EtcdV2Node parsed = EtcdV2Client.parseNode(json);
        assertNotNull(parsed);
        assertTrue(parsed.isDir());
        assertEquals(30L, parsed.getTtl().longValue());
        assertEquals(1, parsed.getNodes().size());
        assertEquals("/dir/a", parsed.getNodes().get(0).getKey());
    }

    @Test
    public void writeAndDeleteRequests() {
        this.index = 88;
        this.respond("{\"action\":\"set\",\"node\":{\"key\":\"/k\",\"value\":\"a b&c\",\"ttl\":30}}");
        this.client.put("/k", "a b&c", 30);
        assertEquals("PUT", this.method);
        assertEquals("/v2/keys/k", this.rawPath);
        assertTrue(this.requestBody.contains("value=a%20b%26c"));
        assertTrue(this.requestBody.contains("ttl=30"));
        // 更新并清除TTL
        this.respond("{\"action\":\"update\",\"node\":{\"key\":\"/k\",\"value\":\"v\"}}");
        this.client.setExisting("/k", "v", null);
        assertTrue(this.requestBody.contains("value=v"));
        assertTrue(this.requestBody.contains("prevExist=true"));
        assertTrue(this.requestBody.contains("ttl="));
        // 刷新TTL
        this.respond("{\"action\":\"update\",\"node\":{\"key\":\"/k\",\"value\":\"v\",\"ttl\":45}}");
        this.client.refreshTtl("/k", 45);
        assertTrue(this.requestBody.contains("ttl=45"));
        assertTrue(this.requestBody.contains("refresh=true"));
        // 目录下顺序创建
        this.respond("{\"action\":\"create\",\"node\":{\"key\":\"/q/00000000000000000001\",\"value\":\"x\"}}");
        this.client.createInOrder("/q", "x", 60);
        assertEquals("POST", this.method);
        assertEquals("/v2/keys/q", this.rawPath);
        assertTrue(this.requestBody.contains("value=x"));
        assertTrue(this.requestBody.contains("ttl=60"));
        // 递归目录删除
        this.respond("{\"action\":\"delete\",\"node\":{\"key\":\"/dir\",\"dir\":true}}");
        this.client.delete("/dir", true, true);
        assertEquals("DELETE", this.method);
        assertEquals("/v2/keys/dir", this.rawPath);
        assertTrue(this.rawQuery.contains("recursive=true"));
        assertTrue(this.rawQuery.contains("dir=true"));
    }

    @Test
    public void authApiMapping() {
        this.respond("{\"enabled\":true}");
        assertTrue(this.client.authEnabled());
        assertEquals("/v2/auth/enable", this.rawPath);
        this.respond("{}");
        this.client.authEnable();
        assertEquals("PUT", this.method);
        this.client.authDisable();
        assertEquals("DELETE", this.method);
        // 用户列表与角色列表
        this.respond("{\"users\":[{\"user\":\"root\"},{\"user\":\"bob\"}]}");
        assertEquals(List.of("root", "bob"), this.client.userNames());
        assertEquals("/v2/auth/users", this.rawPath);
        this.respond("{\"roles\":[{\"role\":\"root\"},{\"role\":\"reader\"}]}");
        assertEquals(List.of("root", "reader"), this.client.roleNames());
        assertEquals("/v2/auth/roles", this.rawPath);
        // 用户详情（roles 对象与字符串混合兼容）
        this.respond("{\"user\":\"bob\",\"roles\":[{\"role\":\"reader\"},\"writer\"]}");
        EtcdV2User user = this.client.user("bob");
        assertNotNull(user);
        assertEquals("bob", user.getName());
        assertEquals(List.of("reader", "writer"), user.getRoles());
        assertEquals("/v2/auth/users/bob", this.rawPath);
        // 用户不存在返回 null
        this.responseStatus = 404;
        this.responseBody = "{\"errorCode\":100,\"message\":\"User not found\"}";
        assertNull(this.client.user("none"));
        // 角色详情
        this.responseStatus = 200;
        this.respond("{\"role\":\"reader\",\"permissions\":{\"kv\":{\"read\":[\"/*\"],\"write\":[\"/a/*\"]}}}");
        EtcdV2Role role = this.client.role("reader");
        assertNotNull(role);
        assertEquals("reader", role.getName());
        assertEquals(List.of("/*"), role.getReadPatterns());
        assertEquals(List.of("/a/*"), role.getWritePatterns());
        // 用户写操作JSON体
        this.respond("{}");
        this.client.userAdd("bob", "pw");
        assertEquals("PUT", this.method);
        assertEquals("/v2/auth/users/bob", this.rawPath);
        JSONObject userAdd = JSON.parseObject(this.requestBody);
        assertEquals("bob", userAdd.getString("user"));
        assertEquals("pw", userAdd.getString("password"));
        this.client.userChangePassword("bob", "pw2");
        JSONObject change = JSON.parseObject(this.requestBody);
        assertEquals("bob", change.getString("user"));
        assertEquals("pw2", change.getString("password"));
        this.client.userGrantRole("bob", "reader");
        JSONObject grant = JSON.parseObject(this.requestBody);
        assertEquals("bob", grant.getString("user"));
        assertEquals(List.of("reader"), grant.getJSONArray("grant").toJavaList(String.class));
        this.client.userRevokeRole("bob", "reader");
        JSONObject revoke = JSON.parseObject(this.requestBody);
        assertEquals(List.of("reader"), revoke.getJSONArray("revoke").toJavaList(String.class));
        this.client.userDelete("bob");
        assertEquals("DELETE", this.method);
        // 角色写操作与权限修改
        this.client.roleAdd("reader");
        assertEquals("PUT", this.method);
        assertEquals("{\"role\":\"reader\"}", this.requestBody);
        this.client.roleGrant("reader", List.of("/a/*"), List.of("/b/*"));
        JSONObject permissions = JSON.parseObject(this.requestBody);
        assertEquals("reader", permissions.getString("role"));
        JSONObject kv = permissions.getJSONObject("grant").getJSONObject("kv");
        assertEquals(List.of("/a/*"), kv.getJSONArray("read").toJavaList(String.class));
        assertEquals(List.of("/b/*"), kv.getJSONArray("write").toJavaList(String.class));
        this.client.roleRevoke("reader", List.of("/a/*"), null);
        JSONObject revokeRole = JSON.parseObject(this.requestBody);
        JSONObject revokeKv = revokeRole.getJSONObject("revoke").getJSONObject("kv");
        assertEquals(List.of("/a/*"), revokeKv.getJSONArray("read").toJavaList(String.class));
        assertFalse(revokeKv.containsKey("write"));
        this.client.roleDelete("reader");
        assertEquals("DELETE", this.method);
    }
}