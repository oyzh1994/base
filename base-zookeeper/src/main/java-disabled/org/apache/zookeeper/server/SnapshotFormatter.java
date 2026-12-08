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
// import org.apache.jute.BinaryInputArchive;
// import org.apache.jute.InputArchive;
// import org.apache.zookeeper.data.StatPersisted;
// import org.apache.zookeeper.server.persistence.FileSnap;
//
// import java.io.BufferedInputStream;
// import java.io.FileInputStream;
// import java.io.IOException;
// import java.io.InputStream;
// import java.util.Date;
// import java.util.HashMap;
// import java.util.Map;
// import java.util.Set;
// import java.util.zip.Adler32;
// import java.util.zip.CheckedInputStream;
//
// /**
//  * Dump a snapshot file to stdout.
//  */
// public class SnapshotFormatter {
//
//     /**
//      * USAGE: SnapshotFormatter snapshot_file
//      *
//      * @param args 参数
//      */
//     public static void main(String[] args) throws Exception {
//         if (args.length != 1) {
//             System.err.println("USAGE: SnapshotFormatter snapshot_file");
//             System.exit(2);
//         }
//
//         new SnapshotFormatter().run(args[0]);
//     }
//
//     /**
//      * 执行运行逻辑
//      *
//      * @param snapshotFileName 快照文件名称
//      * @throws IOException 异常
//      */
//     public void run(String snapshotFileName) throws IOException {
//         InputStream is = new CheckedInputStream(
//                 new BufferedInputStream(new FileInputStream(snapshotFileName)),
//                 new Adler32());
//         InputArchive ia = BinaryInputArchive.getArchive(is);
//
//         FileSnap fileSnap = new FileSnap(null);
//
//         DataTree dataTree = new DataTree();
//         Map<Long, Integer> sessions = new HashMap<Long, Integer>();
//
//         fileSnap.deserialize(dataTree, sessions, ia);
//
//         printDetails(dataTree, sessions);
//     }
//
//     /**
//      * 打印Details
//      *
//      * @param dataTree 数据树
//      * @param sessions sessions
//      */
//     private void printDetails(DataTree dataTree, Map<Long, Integer> sessions) {
//         printZnodeDetails(dataTree);
//         printSessionDetails(dataTree, sessions);
//     }
//
//     /**
//      * 打印ZnodeDetails
//      *
//      * @param dataTree 数据树
//      */
//     private void printZnodeDetails(DataTree dataTree) {
//         System.out.println(String.format(Locale.ROOT, "ZNode Details (count=%d):",
//                 dataTree.getNodeCount()));
//
//         printZnode(dataTree, "/");
//         System.out.println("----");
//     }
//
//     /**
//      * 打印Znode
//      *
//      * @param dataTree 数据树
//      * @param name 名称
//      */
//     private void printZnode(DataTree dataTree, String name) {
//         System.out.println("----");
//         DataNode n = dataTree.getNode(name);
//         Set<String> children;
//         synchronized(n) { // keep findbugs happy
//             System.out.println(name);
//             printStat(n.stat);
//             if (n.data != null) {
//                 System.out.println("  dataLength = " + n.data.length);
//             } else {
//                 System.out.println("  no data");
//             }
//             children = n.getChildren();
//         }
//         if (children != null) {
//             for (String child : children) {
//                 printZnode(dataTree, name + (name.equals("/") ? "" : "/") + child);
//             }
//         }
//     }
//
//     /**
//      * 打印会话Details
//      *
//      * @param dataTree 数据树
//      * @param sessions sessions
//      */
//     private void printSessionDetails(DataTree dataTree, Map<Long, Integer> sessions) {
//         System.out.println("Session Details (sid, timeout, ephemeralCount):");
//         for (Map.Entry<Long, Integer> e : sessions.entrySet()) {
//             long sid = e.getKey();
//             System.out.println(String.format(Locale.ROOT, "%#016x, %d, %d",
//                     sid, e.getValue(), dataTree.getEphemerals(sid).size()));
//         }
//     }
//
//     /**
//      * 打印Stat
//      *
//      * @param stat stat
//      */
//     private void printStat(StatPersisted stat) {
//         printHex("cZxid", stat.getCzxid());
//         System.out.println("  ctime = " + new Date(stat.getCtime()).toString());
//         printHex("mZxid", stat.getMzxid());
//         System.out.println("  mtime = " + new Date(stat.getMtime()).toString());
//         printHex("pZxid", stat.getPzxid());
//         System.out.println("  cversion = " + stat.getCversion());
//         System.out.println("  dataVersion = " + stat.getVersion());
//         System.out.println("  aclVersion = " + stat.getAversion());
//         printHex("ephemeralOwner", stat.getEphemeralOwner());
//     }
//
//     /**
//      * 打印Hex
//      *
//      * @param prefix 前缀
//      * @param value 值
//      */
//     private void printHex(String prefix, long value) {
//         System.out.println(String.format(Locale.ROOT, "  %s = %#016x", prefix, value));
//     }
// }
