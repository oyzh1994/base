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
// import org.apache.zookeeper.common.Time;
// import org.apache.zookeeper.jmx.MBeanRegistry;
// import org.apache.zookeeper.jmx.ZKMBeanInfo;
//
// import javax.management.ObjectName;
// import java.net.Inet6Address;
// import java.net.InetAddress;
// import java.net.InetSocketAddress;
// import java.util.Arrays;
//
// /**
//  * Implementation of connection MBean interface.
//  */
// public class ConnectionBean implements ConnectionMXBean, ZKMBeanInfo {
//
//     private final ServerCnxn connection;
//     private final Stats stats;
//
//     private final ZooKeeperServer zk;
//
//     private final String remoteIP;
//     private final long sessionId;
//
//     /**
//      * 构造ConnectionBean实例
//      *
//      * @param connection 连接
//      * @param zk zk
//      */
//     public ConnectionBean(ServerCnxn connection,ZooKeeperServer zk){
//         this.connection = connection;
//         this.stats = connection;
//         this.zk = zk;
//
//         InetSocketAddress sockAddr = connection.getRemoteSocketAddress();
//         if (sockAddr == null) {
//             remoteIP = "Unknown";
//         } else {
//             InetAddress addr = sockAddr.getAddress();
//             if (addr instanceof Inet6Address) {
//                 remoteIP = ObjectName.quote(addr.getHostAddress());
//             } else {
//                 remoteIP = addr.getHostAddress();
//             }
//         }
//         sessionId = connection.getSessionId();
//     }
//
//     /**
//      * 获取会话标识
//      *
//      * @return 获取到的会话标识
//      */
//     public String getSessionId() {
//         return "0x" + Long.toHexString(sessionId);
//     }
//
//     /**
//      * 获取来源IP 地址
//      *
//      * @return 获取到的来源IP 地址
//      */
//     public String getSourceIP() {
//         InetSocketAddress sockAddr = connection.getRemoteSocketAddress();
//         if (sockAddr == null) {
//             return null;
//         }
//         return sockAddr.getAddress().getHostAddress()
//             + ":" + sockAddr.getPort();
//     }
//
//     /**
//      * 获取名称
//      *
//      * @return 获取到的名称
//      */
//     public String getName() {
//         return MBeanRegistry.getInstance().makeFullPath("Connections", remoteIP,
//                 getSessionId());
//     }
//
//     /**
//      * 判断是否为Hidden
//      *
//      * @return 是否满足条件
//      */
//     public boolean isHidden() {
//         return false;
//     }
//
//     /**
//      * 获取EphemeralNodes
//      *
//      * @return 获取到的EphemeralNodes
//      */
//     public String[] getEphemeralNodes() {
//         if(zk.getZKDatabase()  !=null){
//             String[] res = zk.getZKDatabase().getEphemerals(sessionId)
//                 .toArray(new String[0]);
//             Arrays.sort(res);
//             return res;
//         }
//         return null;
//     }
//
//     /**
//      * 获取Started时间
//      *
//      * @return 获取到的Started时间
//      */
//     public String getStartedTime() {
//         return stats.getEstablished().toString();
//     }
//
//     /**
//      * 终止会话
//      */
//     public void terminateSession() {
//         try {
//             zk.closeSession(sessionId);
//         } catch (Exception e) {
//             JulLog.warn("Unable to closeSession() for session: 0x"
//                     + getSessionId(), e);
//         }
//     }
//
//     /**
//      * 终止连接
//      */
//     public void terminateConnection() {
//         connection.sendCloseSession();
//     }
//
//     /**
//      * 重置Counters
//      */
//     public void resetCounters() {
//         stats.resetStats();
//     }
//
//     @Override
//     public String toString() {
//         return "ConnectionBean{ClientIP=" + ObjectName.quote(getSourceIP())
//             + ",SessionId=0x" + getSessionId() + "}";
//     }
//
//     /**
//      * 获取OutstandingRequests
//      *
//      * @return 获取到的OutstandingRequests
//      */
//     public long getOutstandingRequests() {
//         return stats.getOutstandingRequests();
//     }
//
//     /**
//      * 获取PacketsReceived
//      *
//      * @return 获取到的PacketsReceived
//      */
//     public long getPacketsReceived() {
//         return stats.getPacketsReceived();
//     }
//
//     /**
//      * 获取PacketsSent
//      *
//      * @return 获取到的PacketsSent
//      */
//     public long getPacketsSent() {
//         return stats.getPacketsSent();
//     }
//
//     /**
//      * 获取会话超时时间
//      *
//      * @return 获取到的会话超时时间
//      */
//     public int getSessionTimeout() {
//         return connection.getSessionTimeout();
//     }
//
//     /**
//      * 获取最小值Latency
//      *
//      * @return 获取到的最小值Latency
//      */
//     public long getMinLatency() {
//         return stats.getMinLatency();
//     }
//
//     /**
//      * 获取AvgLatency
//      *
//      * @return 获取到的AvgLatency
//      */
//     public long getAvgLatency() {
//         return stats.getAvgLatency();
//     }
//
//     /**
//      * 获取最大值Latency
//      *
//      * @return 获取到的最大值Latency
//      */
//     public long getMaxLatency() {
//         return stats.getMaxLatency();
//     }
//
//     /**
//      * 获取LastOperation
//      *
//      * @return 获取到的LastOperation
//      */
//     public String getLastOperation() {
//         return stats.getLastOperation();
//     }
//
//     /**
//      * 获取LastCxid
//      *
//      * @return 获取到的LastCxid
//      */
//     public String getLastCxid() {
//         return "0x" + Long.toHexString(stats.getLastCxid());
//     }
//
//     /**
//      * 获取LastZXID
//      *
//      * @return 获取到的LastZXID
//      */
//     public String getLastZxid() {
//         return "0x" + Long.toHexString(stats.getLastZxid());
//     }
//
//     /**
//      * 获取Last响应时间
//      *
//      * @return 获取到的Last响应时间
//      */
//     public String getLastResponseTime() {
//         return Time.elapsedTimeToDate(stats.getLastResponseTime()).toString();
//     }
//
//     /**
//      * 获取LastLatency
//      *
//      * @return 获取到的LastLatency
//      */
//     public long getLastLatency() {
//         return stats.getLastLatency();
//     }
// }
