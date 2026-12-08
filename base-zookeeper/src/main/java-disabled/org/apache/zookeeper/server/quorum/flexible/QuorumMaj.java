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
// package org.apache.zookeeper.server.quorum.flexible;
//
// import org.apache.zookeeper.server.quorum.QuorumPeer.LearnerType;
// import org.apache.zookeeper.server.quorum.QuorumPeer.QuorumServer;
// import org.apache.zookeeper.server.quorum.QuorumPeerConfig.ConfigException;
//
// import java.util.HashMap;
// import java.util.Map;
// import java.util.Map.Entry;
// import java.util.Properties;
// import java.util.Set;
//
// /**
//  * This class implements a validator for majority quorums. The implementation is
//  * straightforward.
//  *
//  */
// public class QuorumMaj implements QuorumVerifier {
//     private Map<Long, QuorumServer> allMembers = new HashMap<Long, QuorumServer>();
//     private HashMap<Long, QuorumServer> votingMembers = new HashMap<Long, QuorumServer>();
//     private HashMap<Long, QuorumServer> observingMembers = new HashMap<Long, QuorumServer>();
//     private long version = 0;
//     private int half;
//
//     /**
//      * 获取哈希码
//      *
//      * @return 判断是否成立
//      */
//     public int hashCode() {
//         assert false : "hashCode not designed";
//         return 42; // any arbitrary constant will do
//     }
//
//     /**
//      * 比较对象是否相等
//      *
//      * @param o 参数
//      * @return 是否满足条件
//      */
//     public boolean equals(Object o) {
//         if (!(o instanceof QuorumMaj)) {
//             return false;
//         }
//         QuorumMaj qm = (QuorumMaj) o;
//         if (qm.getVersion() == version)
//             return true;
//         if (allMembers.size() != qm.getAllMembers().size())
//             return false;
//         for (QuorumServer qs : allMembers.values()) {
//             QuorumServer qso = qm.getAllMembers().get(qs.id);
//             if (qso == null || !qs.equals(qso))
//                 return false;
//         }
//         return true;
//     }
//
//     /**
//      * Defines a majority to avoid computing it every time.
//      *
//      * @param allMembers allMembers
//      */
//     public QuorumMaj(Map<Long, QuorumServer> allMembers) {
//         this.allMembers = allMembers;
//         for (QuorumServer qs : allMembers.values()) {
//             if (qs.type == LearnerType.PARTICIPANT) {
//                 votingMembers.put(Long.valueOf(qs.id), qs);
//             } else {
//                 observingMembers.put(Long.valueOf(qs.id), qs);
//             }
//         }
//         half = votingMembers.size() / 2;
//     }
//
//     /**
//      * 构造QuorumMaj实例
//      *
//      * @param props props
//      * @throws ConfigException 异常
//      */
//     public QuorumMaj(Properties props) throws ConfigException {
//         for (Entry<Object, Object> entry : props.entrySet()) {
//             String key = entry.getKey().toString();
//             String value = entry.getValue().toString();
//
//             if (key.startsWith("server.")) {
//                 int dot = key.indexOf('.');
//                 long sid = Long.parseLong(key.substring(dot + 1));
//                 QuorumServer qs = new QuorumServer(sid, value);
//                 allMembers.put(Long.valueOf(sid), qs);
//                 if (qs.type == LearnerType.PARTICIPANT)
//                     votingMembers.put(Long.valueOf(sid), qs);
//                 else {
//                     observingMembers.put(Long.valueOf(sid), qs);
//                 }
//             } else if (key.equals("version")) {
//                 version = Long.parseLong(value, 16);
//             }
//         }
//         half = votingMembers.size() / 2;
//     }
//
//     /**
//      * Returns weight of 1 by default.
//      *
//      * @param id 标识
//      */
//     public long getWeight(long id) {
//         return (long) 1;
//     }
//
//     /**
//      * 转换为字符串
//      *
//      * @return 结果字符串
//      */
//     public String toString() {
//         StringBuilder sw = new StringBuilder();
//
//         for (QuorumServer member : getAllMembers().values()) {
//             String key = "server." + member.id;
//             String value = member.toString();
//             sw.append(key);
//             sw.append('=');
//             sw.append(value);
//             sw.append('\n');
//         }
//         String hexVersion = Long.toHexString(version);
//         sw.append("version=");
//         sw.append(hexVersion);
//         return sw.toString();
//     }
//
//     /**
//      * Verifies if a set is a majority. Assumes that ackSet contains acks only
//      * from votingMembers
//      *
//      * @param ackSet ackSet
//      */
//     public boolean containsQuorum(Set<Long> ackSet) {
//         return (ackSet.size() > half);
//     }
//
//     /**
//      * 获取AllMembers
//      *
//      * @return 获取到的AllMembers
//      */
//     public Map<Long, QuorumServer> getAllMembers() {
//         return allMembers;
//     }
//
//     /**
//      * 获取VotingMembers
//      *
//      * @return 获取到的VotingMembers
//      */
//     public Map<Long, QuorumServer> getVotingMembers() {
//         return votingMembers;
//     }
//
//     /**
//      * 获取ObservingMembers
//      *
//      * @return 获取到的ObservingMembers
//      */
//     public Map<Long, QuorumServer> getObservingMembers() {
//         return observingMembers;
//     }
//
//     /**
//      * 获取版本
//      *
//      * @return 获取到的版本
//      */
//     public long getVersion() {
//         return version;
//     }
//
//     /**
//      * 设置版本
//      *
//      * @param ver ver
//      */
//     public void setVersion(long ver) {
//         version = ver;
//     }
// }
