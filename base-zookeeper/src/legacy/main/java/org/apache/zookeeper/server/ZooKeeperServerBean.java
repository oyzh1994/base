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
// import java.util.Locale;
// import org.apache.zookeeper.Version;
// import org.apache.zookeeper.jmx.ZKMBeanInfo;
//
// import java.util.Date;
//
// /**
//  * This class implements the ZooKeeper server MBean interface.
//  */
// public class ZooKeeperServerBean implements ZooKeeperServerMXBean, ZKMBeanInfo {
//     private final Date startTime;
//     private final String name;
//
//     protected final ZooKeeperServer zks;
//
//     /**
//      * 构造ZooKeeperServerBean实例
//      *
//      * @param zks zks
//      */
//     public ZooKeeperServerBean(ZooKeeperServer zks) {
//         startTime = new Date();
//         this.zks = zks;
//         name = "StandaloneServer_port" + zks.getClientPort();
//     }
//
//     /**
//      * 获取客户端端口
//      *
//      * @return 获取到的客户端端口
//      */
//     public String getClientPort() {
//         return Integer.toString(zks.getClientPort());
//     }
//
//     /**
//      * 获取名称
//      *
//      * @return 获取到的名称
//      */
//     public String getName() {
//         return name;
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
//      * 获取Start时间
//      *
//      * @return 获取到的Start时间
//      */
//     public String getStartTime() {
//         return startTime.toString();
//     }
//
//     /**
//      * 获取版本
//      *
//      * @return 获取到的版本
//      */
//     public String getVersion() {
//         return Version.getFullVersion();
//     }
//
//     /**
//      * 获取Avg请求Latency
//      *
//      * @return 获取到的Avg请求Latency
//      */
//     public long getAvgRequestLatency() {
//         return zks.serverStats().getAvgLatency();
//     }
//
//     /**
//      * 获取最大值请求Latency
//      *
//      * @return 获取到的最大值请求Latency
//      */
//     public long getMaxRequestLatency() {
//         return zks.serverStats().getMaxLatency();
//     }
//
//     /**
//      * 获取最小值请求Latency
//      *
//      * @return 获取到的最小值请求Latency
//      */
//     public long getMinRequestLatency() {
//         return zks.serverStats().getMinLatency();
//     }
//
//     /**
//      * 获取OutstandingRequests
//      *
//      * @return 获取到的OutstandingRequests
//      */
//     public long getOutstandingRequests() {
//         return zks.serverStats().getOutstandingRequests();
//     }
//
//     /**
//      * 获取Tick时间
//      *
//      * @return 获取到的Tick时间
//      */
//     public int getTickTime() {
//         return zks.getTickTime();
//     }
//
//     /**
//      * 设置Tick时间
//      *
//      * @param tickTime tick时间
//      */
//     public void setTickTime(int tickTime) {
//         zks.setTickTime(tickTime);
//     }
//
//     /**
//      * 获取最大值客户端CnxnsPer主机
//      *
//      * @return 获取到的最大值客户端CnxnsPer主机
//      */
//     public int getMaxClientCnxnsPerHost() {
//         return zks.getMaxClientCnxnsPerHost();
//     }
//
//     /**
//      * 设置最大值客户端CnxnsPer主机
//      *
//      * @param max 最大值
//      */
//     public void setMaxClientCnxnsPerHost(int max) {
//         if (zks.serverCnxnFactory != null) {
//             zks.serverCnxnFactory.setMaxClientCnxnsPerHost(max);
//         }
//         if (zks.secureServerCnxnFactory != null) {
//             zks.secureServerCnxnFactory.setMaxClientCnxnsPerHost(max);
//         }
//     }
//
//     /**
//      * 获取最小值会话超时时间
//      *
//      * @return 获取到的最小值会话超时时间
//      */
//     public int getMinSessionTimeout() {
//         return zks.getMinSessionTimeout();
//     }
//
//     /**
//      * 设置最小值会话超时时间
//      *
//      * @param min 最小值
//      */
//     public void setMinSessionTimeout(int min) {
//         zks.setMinSessionTimeout(min);
//     }
//
//     /**
//      * 获取最大值会话超时时间
//      *
//      * @return 获取到的最大值会话超时时间
//      */
//     public int getMaxSessionTimeout() {
//         return zks.getMaxSessionTimeout();
//     }
//
//     /**
//      * 设置最大值会话超时时间
//      *
//      * @param max 最大值
//      */
//     public void setMaxSessionTimeout(int max) {
//         zks.setMaxSessionTimeout(max);
//     }
//
//     /**
//      * 获取数据目录大小
//      *
//      * @return 获取到的数据目录大小
//      */
//     public long getDataDirSize() {
//         return zks.getDataDirSize();
//     }
//
//     /**
//      * 获取日志目录大小
//      *
//      * @return 获取到的日志目录大小
//      */
//     public long getLogDirSize() {
//         return zks.getLogDirSize();
//     }
//
//     /**
//      * 获取PacketsReceived
//      *
//      * @return 获取到的PacketsReceived
//      */
//     public long getPacketsReceived() {
//         return zks.serverStats().getPacketsReceived();
//     }
//
//     /**
//      * 获取PacketsSent
//      *
//      * @return 获取到的PacketsSent
//      */
//     public long getPacketsSent() {
//         return zks.serverStats().getPacketsSent();
//     }
//
//     /**
//      * 重置Latency
//      */
//     public void resetLatency() {
//         zks.serverStats().resetLatency();
//     }
//
//     /**
//      * 重置最大值Latency
//      */
//     public void resetMaxLatency() {
//         zks.serverStats().resetMaxLatency();
//     }
//
//     /**
//      * 重置Statistics
//      */
//     public void resetStatistics() {
//         ServerStats serverStats = zks.serverStats();
//         serverStats.resetRequestCounters();
//         serverStats.resetLatency();
//     }
//
//     /**
//      * 获取数值AliveConnections
//      *
//      * @return 获取到的数值AliveConnections
//      */
//     public long getNumAliveConnections() {
//         return zks.getNumAliveConnections();
//     }
//
//     @Override
//     public String getSecureClientPort() {
//         if (zks.secureServerCnxnFactory != null) {
//             return Integer.toString(zks.secureServerCnxnFactory.getLocalPort());
//         }
//         return "";
//     }
//
//     @Override
//     public String getSecureClientAddress() {
//         if (zks.secureServerCnxnFactory != null) {
//             return String.format(Locale.ROOT, "%s:%d", zks.secureServerCnxnFactory
//                     .getLocalAddress().getHostString(),
//                     zks.secureServerCnxnFactory.getLocalPort());
//         }
//         return "";
//     }
// }
