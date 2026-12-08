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
// package org.apache.zookeeper.server.quorum;
//
// import org.apache.zookeeper.jmx.ZKMBeanInfo;
//
// public class QuorumBean implements QuorumMXBean, ZKMBeanInfo {
//     private final QuorumPeer peer;
//     private final String name;
//
//     /**
//      * 构造QuorumBean实例
//      *
//      * @param peer peer
//      */
//     public QuorumBean(QuorumPeer peer){
//         this.peer = peer;
//         name = "ReplicatedServer_id" + peer.getId();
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
//      * 获取Quorum大小
//      *
//      * @return 获取到的Quorum大小
//      */
//     public int getQuorumSize() {
//         return peer.getQuorumSize();
//     }
// }
