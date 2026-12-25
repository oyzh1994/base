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
// import org.apache.zookeeper.server.quorum.QuorumPeer.QuorumServer;
//
// import java.util.Map;
// import java.util.Set;
//
// /**
//  * All quorum validators have to implement a method called
//  * containsQuorum, which verifies if a HashSet of server
//  * identifiers constitutes a quorum.
//  *
//  */
//
// public interface QuorumVerifier {
//     /**
//      * 获取权重
//      *
//      * @param id 标识
//      * @return 获取到的权重
//      */
//     long getWeight(long id);
//     /**
//      * 判断是否包含Quorum
//      *
//      * @param set set
//      * @return 是否满足条件
//      */
//     boolean containsQuorum(Set<Long> set);
//     /**
//      * 获取版本
//      *
//      * @return 获取到的版本
//      */
//     long getVersion();
//     /**
//      * 设置版本
//      *
//      * @param ver ver
//      */
//     void setVersion(long ver);
//     /**
//      * 获取AllMembers
//      *
//      * @return 获取到的AllMembers
//      */
//     Map<Long, QuorumServer> getAllMembers();
//     /**
//      * 获取VotingMembers
//      *
//      * @return 获取到的VotingMembers
//      */
//     Map<Long, QuorumServer> getVotingMembers();
//     /**
//      * 获取ObservingMembers
//      *
//      * @return 获取到的ObservingMembers
//      */
//     Map<Long, QuorumServer> getObservingMembers();
//     /**
//      * 比较对象是否相等
//      *
//      * @param o 参数
//      * @return 是否满足条件
//      */
//     boolean equals(Object o);
//     /**
//      * 转换为字符串
//      *
//      * @return 结果字符串
//      */
//     String toString();
// }
