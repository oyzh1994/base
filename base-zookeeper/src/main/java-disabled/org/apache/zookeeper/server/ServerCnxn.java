// 已由官方 zookeeper 包提供，整段注释保留待清理（base-zookeeper 仅保留兼容层）
// /**
//  * Licensed to the Apache Software Foundation (ASF) under one
//  * or more contributor license agreements.  See the NOTICE file
//  * distributed with this work for additional information
//  * regarding copyright ownership.  The ASF licenses this file
//  * to you under the Apache License, Version 2.0 (the
//  * "License"); you may not use this file except in compliance
//  * with the License.  You may obtain a copy of the License at
//  *
//  *     http://www.apache.org/licenses/LICENSE-2.0
//  *
//  * Unless required by applicable law or agreed to in writing, software
//  * distributed under the License is distributed on an "AS IS" BASIS,
//  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
//  * See the License for the specific language governing permissions and
//  * limitations under the License.
//  */
//
// package org.apache.zookeeper.server;
//
// import cn.oyzh.common.log.JulLog;
// import org.apache.jute.Record;
// import org.apache.zookeeper.WatchedEvent;
// import org.apache.zookeeper.Watcher;
// import org.apache.zookeeper.data.Id;
// import org.apache.zookeeper.proto.ReplyHeader;
// import org.apache.zookeeper.proto.RequestHeader;
//
// import java.io.IOException;
// import java.io.PrintWriter;
// import java.io.StringWriter;
// import java.net.InetSocketAddress;
// import java.nio.ByteBuffer;
// import java.security.cert.Certificate;
// import java.util.ArrayList;
// import java.util.Collections;
// import java.util.Date;
// import java.util.LinkedHashMap;
// import java.util.List;
// import java.util.Map;
// import java.util.concurrent.atomic.AtomicLong;
//
// /**
//  * Interface to a Server connection - represents a connection from a client
//  * to the server.
//  */
// public abstract class ServerCnxn implements Stats, Watcher {
//     // This is just an arbitrary object to represent requests issued by
//     // (aka owned by) this class
//     final public static Object me = new Object();
//
//     protected ArrayList<Id> authInfo = new ArrayList<Id>();
//
//     /**
//      * If the client is of old version, we don't send r-o mode info to it.
//      * The reason is that if we would, old C client doesn't read it, which
//      * results in TCP RST packet, i.e. "connection reset by peer".
//      */
//     boolean isOldClient = true;
//
//     /**
//      * 获取会话超时时间
//      *
//      * @return 获取到的会话超时时间
//      */
//     abstract int getSessionTimeout();
//
//     /**
//      * 关闭
//      */
//     abstract void close();
//
//     /**
//      * 发送响应
//      *
//      * @param h h
//      * @param r r
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public abstract void sendResponse(ReplyHeader h, Record r, String tag)
//         throws IOException;
//
//     /* notify the client the session is closing and close/cleanup socket */
//     /**
//      * 发送Close会话
//      */
//     abstract void sendCloseSession();
//
//     /**
//      * 处理
//      *
//      * @param event 事件
//      */
//     public abstract void process(WatchedEvent event);
//
//     /**
//      * 获取会话标识
//      *
//      * @return 获取到的会话标识
//      */
//     public abstract long getSessionId();
//
//     /**
//      * 设置会话标识
//      *
//      * @param sessionId 会话标识
//      */
//     abstract void setSessionId(long sessionId);
//
//     /**
//      * auth info for the cnxn, returns an unmodifyable list
//      */
//     public List<Id> getAuthInfo() {
//         return Collections.unmodifiableList(authInfo);
//     }
//
//     /**
//      * 添加Auth信息
//      *
//      * @param id 标识
//      */
//     public void addAuthInfo(Id id) {
//         if (authInfo.contains(id) == false) {
//             authInfo.add(id);
//         }
//     }
//
//     /**
//      * 删除Auth信息
//      *
//      * @param id 标识
//      * @return 是否满足条件
//      */
//     public boolean removeAuthInfo(Id id) {
//         return authInfo.remove(id);
//     }
//
//     /**
//      * 发送缓冲区
//      *
//      * @param closeConn close连接
//      */
//     abstract void sendBuffer(ByteBuffer closeConn);
//
//     /**
//      * 启用Recv
//      */
//     abstract void enableRecv();
//
//     /**
//      * 禁用Recv
//      */
//     abstract void disableRecv();
//
//     /**
//      * 设置会话超时时间
//      *
//      * @param sessionTimeout 会话超时时间
//      */
//     abstract void setSessionTimeout(int sessionTimeout);
//
//     protected ZooKeeperSaslServer zooKeeperSaslServer = null;
//
//     protected static class CloseRequestException extends IOException {
//         private static final long serialVersionUID = -7854505709816442681L;
//
//         /**
//          * 构造CloseRequestException实例
//          *
//          * @param msg 消息
//          */
//         public CloseRequestException(String msg) {
//             super(msg);
//         }
//     }
//
//     protected static class EndOfStreamException extends IOException {
//         private static final long serialVersionUID = -8255690282104294178L;
//
//         /**
//          * 构造EndOfStreamException实例
//          *
//          * @param msg 消息
//          */
//         public EndOfStreamException(String msg) {
//             super(msg);
//         }
//
//         /**
//          * 转换为字符串
//          *
//          * @return 结果字符串
//          */
//         public String toString() {
//             return "EndOfStreamException: " + getMessage();
//         }
//     }
//
//     /**
//      * 执行数据包Received处理
//      */
//     protected void packetReceived() {
//         incrPacketsReceived();
//         ServerStats serverStats = serverStats();
//         if (serverStats != null) {
//             serverStats().incrementPacketsReceived();
//         }
//     }
//
//     /**
//      * 执行数据包Sent处理
//      */
//     protected void packetSent() {
//         incrPacketsSent();
//         ServerStats serverStats = serverStats();
//         if (serverStats != null) {
//             serverStats().incrementPacketsSent();
//         }
//     }
//
//     /**
//      * 获取服务端统计信息
//      *
//      * @return 处理结果
//      */
//     protected abstract ServerStats serverStats();
//
//     protected final Date established = new Date();
//
//     protected final AtomicLong packetsReceived = new AtomicLong();
//     protected final AtomicLong packetsSent = new AtomicLong();
//
//     protected long minLatency;
//     protected long maxLatency;
//     protected String lastOp;
//     protected long lastCxid;
//     protected long lastZxid;
//     protected long lastResponseTime;
//     protected long lastLatency;
//
//     protected long count;
//     protected long totalLatency;
//
//     /**
//      * 重置统计信息
//      */
//     public synchronized void resetStats() {
//         packetsReceived.set(0);
//         packetsSent.set(0);
//         minLatency = Long.MAX_VALUE;
//         maxLatency = 0;
//         lastOp = "NA";
//         lastCxid = -1;
//         lastZxid = -1;
//         lastResponseTime = 0;
//         lastLatency = 0;
//
//         count = 0;
//         totalLatency = 0;
//     }
//
//     /**
//      * 获取incrPacketsReceived
//      *
//      * @return 处理结果
//      */
//     protected long incrPacketsReceived() {
//         return packetsReceived.incrementAndGet();
//     }
//
//     /**
//      * 执行incrOutstandingRequests处理
//      *
//      * @param h h
//      */
//     protected void incrOutstandingRequests(RequestHeader h) {
//     }
//
//     /**
//      * 获取incrPacketsSent
//      *
//      * @return 处理结果
//      */
//     protected long incrPacketsSent() {
//         return packetsSent.incrementAndGet();
//     }
//
//     /**
//      * 更新统计信息For响应
//      *
//      * @param cxid cxid
//      * @param zxid ZXID
//      * @param op 操作
//      * @param start start
//      * @param end end
//      */
//     protected synchronized void updateStatsForResponse(long cxid, long zxid,
//             String op, long start, long end)
//     {
//         // don't overwrite with "special" xids - we're interested
//         // in the clients last real operation
//         if (cxid >= 0) {
//             lastCxid = cxid;
//         }
//         lastZxid = zxid;
//         lastOp = op;
//         lastResponseTime = end;
//         long elapsed = end - start;
//         lastLatency = elapsed;
//         if (elapsed < minLatency) {
//             minLatency = elapsed;
//         }
//         if (elapsed > maxLatency) {
//             maxLatency = elapsed;
//         }
//         count++;
//         totalLatency += elapsed;
//     }
//
//     /**
//      * 获取Established
//      *
//      * @return 获取到的Established
//      */
//     public Date getEstablished() {
//         return (Date)established.clone();
//     }
//
//     /**
//      * 获取OutstandingRequests
//      *
//      * @return 获取到的OutstandingRequests
//      */
//     public abstract long getOutstandingRequests();
//
//     /**
//      * 获取PacketsReceived
//      *
//      * @return 获取到的PacketsReceived
//      */
//     public long getPacketsReceived() {
//         return packetsReceived.longValue();
//     }
//
//     /**
//      * 获取PacketsSent
//      *
//      * @return 获取到的PacketsSent
//      */
//     public long getPacketsSent() {
//         return packetsSent.longValue();
//     }
//
//     /**
//      * 获取最小值Latency
//      *
//      * @return 获取到的最小值Latency
//      */
//     public synchronized long getMinLatency() {
//         return minLatency == Long.MAX_VALUE ? 0 : minLatency;
//     }
//
//     /**
//      * 获取AvgLatency
//      *
//      * @return 获取到的AvgLatency
//      */
//     public synchronized long getAvgLatency() {
//         return count == 0 ? 0 : totalLatency / count;
//     }
//
//     /**
//      * 获取最大值Latency
//      *
//      * @return 获取到的最大值Latency
//      */
//     public synchronized long getMaxLatency() {
//         return maxLatency;
//     }
//
//     /**
//      * 获取LastOperation
//      *
//      * @return 获取到的LastOperation
//      */
//     public synchronized String getLastOperation() {
//         return lastOp;
//     }
//
//     /**
//      * 获取LastCxid
//      *
//      * @return 获取到的LastCxid
//      */
//     public synchronized long getLastCxid() {
//         return lastCxid;
//     }
//
//     /**
//      * 获取LastZXID
//      *
//      * @return 获取到的LastZXID
//      */
//     public synchronized long getLastZxid() {
//         return lastZxid;
//     }
//
//     /**
//      * 获取Last响应时间
//      *
//      * @return 获取到的Last响应时间
//      */
//     public synchronized long getLastResponseTime() {
//         return lastResponseTime;
//     }
//
//     /**
//      * 获取LastLatency
//      *
//      * @return 获取到的LastLatency
//      */
//     public synchronized long getLastLatency() {
//         return lastLatency;
//     }
//
//     @Override
//     public String toString() {
//         StringWriter sw = new StringWriter();
//         PrintWriter pwriter = new PrintWriter(sw);
//         dumpConnectionInfo(pwriter, false);
//         pwriter.flush();
//         pwriter.close();
//         return sw.toString();
//     }
//
//     /**
//      * 获取RemoteSocket地址
//      *
//      * @return 获取到的RemoteSocket地址
//      */
//     public abstract InetSocketAddress getRemoteSocketAddress();
//     /**
//      * 获取InterestOps
//      *
//      * @return 获取到的InterestOps
//      */
//     public abstract int getInterestOps();
//     /**
//      * 判断是否为Secure
//      *
//      * @return 是否满足条件
//      */
//     public abstract boolean isSecure();
//     /**
//      * 获取客户端CertificateChain
//      *
//      * @return 获取到的客户端CertificateChain
//      */
//     public abstract Certificate[] getClientCertificateChain();
//     /**
//      * 设置客户端CertificateChain
//      *
//      * @param chain chain
//      */
//     public abstract void setClientCertificateChain(Certificate[] chain);
//
//     /**
//      * Print information about the connection.
//      *
//      * @param brief iff true prints brief details, otw full detail
//      * @param pwriter 打印写入器
//      */
//     public synchronized void
//     dumpConnectionInfo(PrintWriter pwriter, boolean brief) {
//         pwriter.print(" ");
//         pwriter.print(getRemoteSocketAddress());
//         pwriter.print("[");
//         int interestOps = getInterestOps();
//         pwriter.print(interestOps == 0 ? "0" : Integer.toHexString(interestOps));
//         pwriter.print("](queued=");
//         pwriter.print(getOutstandingRequests());
//         pwriter.print(",recved=");
//         pwriter.print(getPacketsReceived());
//         pwriter.print(",sent=");
//         pwriter.print(getPacketsSent());
//
//         if (!brief) {
//             long sessionId = getSessionId();
//             if (sessionId != 0) {
//                 pwriter.print(",sid=0x");
//                 pwriter.print(Long.toHexString(sessionId));
//                 pwriter.print(",lop=");
//                 pwriter.print(getLastOperation());
//                 pwriter.print(",est=");
//                 pwriter.print(getEstablished().getTime());
//                 pwriter.print(",to=");
//                 pwriter.print(getSessionTimeout());
//                 long lastCxid = getLastCxid();
//                 if (lastCxid >= 0) {
//                     pwriter.print(",lcxid=0x");
//                     pwriter.print(Long.toHexString(lastCxid));
//                 }
//                 pwriter.print(",lzxid=0x");
//                 pwriter.print(Long.toHexString(getLastZxid()));
//                 pwriter.print(",lresp=");
//                 pwriter.print(getLastResponseTime());
//                 pwriter.print(",llat=");
//                 pwriter.print(getLastLatency());
//                 pwriter.print(",minlat=");
//                 pwriter.print(getMinLatency());
//                 pwriter.print(",avglat=");
//                 pwriter.print(getAvgLatency());
//                 pwriter.print(",maxlat=");
//                 pwriter.print(getMaxLatency());
//             }
//         }
//         pwriter.print(")");
//     }
//
//     /**
//      * 获取连接信息
//      *
//      * @param brief brief
//      * @return 获取到的连接信息
//      */
//     public synchronized Map<String, Object> getConnectionInfo(boolean brief) {
//         Map<String, Object> info = new LinkedHashMap<String, Object>();
//         info.put("remote_socket_address", getRemoteSocketAddress());
//         info.put("interest_ops", getInterestOps());
//         info.put("outstanding_requests", getOutstandingRequests());
//         info.put("packets_received", getPacketsReceived());
//         info.put("packets_sent", getPacketsSent());
//         if (!brief) {
//             info.put("session_id", getSessionId());
//             info.put("last_operation", getLastOperation());
//             info.put("established", getEstablished());
//             info.put("session_timeout", getSessionTimeout());
//             info.put("last_cxid", getLastCxid());
//             info.put("last_zxid", getLastZxid());
//             info.put("last_response_time", getLastResponseTime());
//             info.put("last_latency", getLastLatency());
//             info.put("min_latency", getMinLatency());
//             info.put("avg_latency", getAvgLatency());
//             info.put("max_latency", getMaxLatency());
//         }
//         return info;
//     }
//
//     /**
//      * clean up the socket related to a command and also make sure we flush the
//      * data before we do that
//      *
//      * @param pwriter 打印写入器
//      *            the pwriter for a command socket
//      */
//     public void cleanupWriterSocket(PrintWriter pwriter) {
//         try {
//             if (pwriter != null) {
//                 pwriter.flush();
//                 pwriter.close();
//             }
//         } catch (Exception e) {
//             JulLog.info("Error closing PrintWriter ", e);
//         } finally {
//             try {
//                 close();
//             } catch (Exception e) {
//                 JulLog.error("Error closing a command socket ", e);
//             }
//         }
//     }
// }
