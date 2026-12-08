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
// package org.apache.zookeeper.server.command;
//
// import org.apache.zookeeper.Version;
// import org.apache.zookeeper.server.ServerCnxn;
// import org.apache.zookeeper.server.ServerStats;
// import org.apache.zookeeper.server.ZKDatabase;
// import org.apache.zookeeper.server.quorum.Leader;
// import org.apache.zookeeper.server.quorum.LeaderZooKeeperServer;
// import org.apache.zookeeper.server.util.OSMXBean;
//
// import java.io.PrintWriter;
//
// public class MonitorCommand extends AbstractFourLetterCommand {
//
//     /**
//      * 构造MonitorCommand实例
//      *
//      * @param pw pw
//      * @param serverCnxn 服务端连接
//      */
//     MonitorCommand(PrintWriter pw, ServerCnxn serverCnxn) {
//         super(pw, serverCnxn);
//     }
//
//     @Override
//     public void commandRun() {
//         if (zkServer == null) {
//             pw.println(ZK_NOT_SERVING);
//             return;
//         }
//         ZKDatabase zkdb = zkServer.getZKDatabase();
//         ServerStats stats = zkServer.serverStats();
//
//         print("version", Version.getFullVersion());
//
//         print("avg_latency", stats.getAvgLatency());
//         print("max_latency", stats.getMaxLatency());
//         print("min_latency", stats.getMinLatency());
//
//         print("packets_received", stats.getPacketsReceived());
//         print("packets_sent", stats.getPacketsSent());
//         print("num_alive_connections", stats.getNumAliveClientConnections());
//
//         print("outstanding_requests", stats.getOutstandingRequests());
//
//         print("server_state", stats.getServerState());
//         print("znode_count", zkdb.getNodeCount());
//
//         print("watch_count", zkdb.getDataTree().getWatchCount());
//         print("ephemerals_count", zkdb.getDataTree().getEphemeralsCount());
//         print("approximate_data_size", zkdb.getDataTree().approximateDataSize());
//
//         OSMXBean osMbean = new OSMXBean();
//         if (osMbean != null && osMbean.getUnix() == true) {
//             print("open_file_descriptor_count", osMbean.getOpenFileDescriptorCount());
//             print("max_file_descriptor_count", osMbean.getMaxFileDescriptorCount());
//         }
//
//         if (stats.getServerState().equals("leader")) {
//             Leader leader = ((LeaderZooKeeperServer)zkServer).getLeader();
//
//             print("followers", leader.getLearners().size());
//             print("synced_followers", leader.getForwardingFollowers().size());
//             print("pending_syncs", leader.getNumPendingSyncs());
//         }
//     }
//
//     /**
//      * 打印
//      *
//      * @param key 键
//      * @param number 数值
//      */
//     private void print(String key, long number) {
//         print(key, "" + number);
//     }
//
//     /**
//      * 打印
//      *
//      * @param key 键
//      * @param value 值
//      */
//     private void print(String key, String value) {
//         pw.print("zk_");
//         pw.print(key);
//         pw.print("\t");
//         pw.println(value);
//     }
//
// }
