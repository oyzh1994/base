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
//
//
// import org.apache.zookeeper.common.Time;
//
// /**
//  * Basic Server Statistics
//  */
// public class ServerStats {
//     private long packetsSent;
//     private long packetsReceived;
//     private long maxLatency;
//     private long minLatency = Long.MAX_VALUE;
//     private long totalLatency = 0;
//     private long count = 0;
//
//     private final Provider provider;
//
//     public interface Provider {
//         /**
//          * 获取OutstandingRequests
//          *
//          * @return 获取到的OutstandingRequests
//          */
//         public long getOutstandingRequests();
//         /**
//          * 获取LastProcessedZXID
//          *
//          * @return 获取到的LastProcessedZXID
//          */
//         public long getLastProcessedZxid();
//         /**
//          * 获取状态
//          *
//          * @return 获取到的状态
//          */
//         public String getState();
//         /**
//          * 获取数值AliveConnections
//          *
//          * @return 获取到的数值AliveConnections
//          */
//         public int getNumAliveConnections();
//         /**
//          * 获取数据目录大小
//          *
//          * @return 获取到的数据目录大小
//          */
//         public long getDataDirSize();
//         /**
//          * 获取日志目录大小
//          *
//          * @return 获取到的日志目录大小
//          */
//         public long getLogDirSize();
//     }
//
//     /**
//      * 构造ServerStats实例
//      *
//      * @param provider provider
//      */
//     public ServerStats(Provider provider) {
//         this.provider = provider;
//     }
//
//     // getters
//     synchronized public long getMinLatency() {
//         return minLatency == Long.MAX_VALUE ? 0 : minLatency;
//     }
//
//     /**
//      * 获取AvgLatency
//      *
//      * @return 获取到的AvgLatency
//      */
//     synchronized public long getAvgLatency() {
//         if (count != 0) {
//             return totalLatency / count;
//         }
//         return 0;
//     }
//
//     /**
//      * 获取最大值Latency
//      *
//      * @return 获取到的最大值Latency
//      */
//     synchronized public long getMaxLatency() {
//         return maxLatency;
//     }
//
//     /**
//      * 获取OutstandingRequests
//      *
//      * @return 获取到的OutstandingRequests
//      */
//     public long getOutstandingRequests() {
//         return provider.getOutstandingRequests();
//     }
//
//     /**
//      * 获取LastProcessedZXID
//      *
//      * @return 获取到的LastProcessedZXID
//      */
//     public long getLastProcessedZxid(){
//         return provider.getLastProcessedZxid();
//     }
//
//     /**
//      * 获取数据目录大小
//      *
//      * @return 获取到的数据目录大小
//      */
//     public long getDataDirSize() {
//         return provider.getDataDirSize();
//     }
//
//     /**
//      * 获取日志目录大小
//      *
//      * @return 获取到的日志目录大小
//      */
//     public long getLogDirSize() {
//         return provider.getLogDirSize();
//     }
//
//     /**
//      * 获取PacketsReceived
//      *
//      * @return 获取到的PacketsReceived
//      */
//     synchronized public long getPacketsReceived() {
//         return packetsReceived;
//     }
//
//     /**
//      * 获取PacketsSent
//      *
//      * @return 获取到的PacketsSent
//      */
//     synchronized public long getPacketsSent() {
//         return packetsSent;
//     }
//
//     /**
//      * 获取服务端状态
//      *
//      * @return 获取到的服务端状态
//      */
//     public String getServerState() {
//         return provider.getState();
//     }
//
//     /**
//      * The number of client connections alive to this server
//      */
//     public int getNumAliveClientConnections() {
//     	return provider.getNumAliveConnections();
//     }
//
//     /**
//      * 判断是否为ProviderNull
//      *
//      * @return 是否满足条件
//      */
//     public boolean isProviderNull() {
//         return provider == null;
//     }
//
//     @Override
//     public String toString(){
//         StringBuilder sb = new StringBuilder();
//         sb.append("Latency min/avg/max: " + getMinLatency() + "/"
//                 + getAvgLatency() + "/" + getMaxLatency() + "\n");
//         sb.append("Received: " + getPacketsReceived() + "\n");
//         sb.append("Sent: " + getPacketsSent() + "\n");
//         sb.append("Connections: " + getNumAliveClientConnections() + "\n");
//
//         if (provider != null) {
//             sb.append("Outstanding: " + getOutstandingRequests() + "\n");
//             sb.append("Zxid: 0x"+ Long.toHexString(getLastProcessedZxid())+ "\n");
//         }
//         sb.append("Mode: " + getServerState() + "\n");
//         return sb.toString();
//     }
//     // mutators
//     synchronized void updateLatency(long requestCreateTime) {
//         long latency = Time.currentElapsedTime() - requestCreateTime;
//         totalLatency += latency;
//         count++;
//         if (latency < minLatency) {
//             minLatency = latency;
//         }
//         if (latency > maxLatency) {
//             maxLatency = latency;
//         }
//     }
//     /**
//      * 重置Latency
//      */
//     synchronized public void resetLatency(){
//         totalLatency = 0;
//         count = 0;
//         maxLatency = 0;
//         minLatency = Long.MAX_VALUE;
//     }
//     /**
//      * 重置最大值Latency
//      */
//     synchronized public void resetMaxLatency(){
//         maxLatency = getMinLatency();
//     }
//     /**
//      * 执行incrementPacketsReceived处理
//      */
//     synchronized public void incrementPacketsReceived() {
//         packetsReceived++;
//     }
//     /**
//      * 执行incrementPacketsSent处理
//      */
//     synchronized public void incrementPacketsSent() {
//         packetsSent++;
//     }
//     /**
//      * 重置请求Counters
//      */
//     synchronized public void resetRequestCounters(){
//         packetsReceived = 0;
//         packetsSent = 0;
//     }
//     /**
//      * 重置
//      */
//     synchronized public void reset() {
//         resetLatency();
//         resetRequestCounters();
//     }
//
// }
