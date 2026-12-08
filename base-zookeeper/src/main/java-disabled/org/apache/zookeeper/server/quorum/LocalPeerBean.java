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
//
//
// /**
//  * Implementation of the local peer MBean interface.
//  */
// import java.util.Locale;
// public class LocalPeerBean extends ServerBean implements LocalPeerMXBean {
//     private final QuorumPeer peer;
//
//     /**
//      * 构造LocalPeerBean实例
//      *
//      * @param peer peer
//      */
//     public LocalPeerBean(QuorumPeer peer) {
//         this.peer = peer;
//     }
//
//     /**
//      * 获取名称
//      *
//      * @return 获取到的名称
//      */
//     public String getName() {
//         return "replica." + peer.getId();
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
//      * 获取Tick时间
//      *
//      * @return 获取到的Tick时间
//      */
//     public int getTickTime() {
//         return peer.getTickTime();
//     }
//
//     /**
//      * 获取最大值客户端CnxnsPer主机
//      *
//      * @return 获取到的最大值客户端CnxnsPer主机
//      */
//     public int getMaxClientCnxnsPerHost() {
//         return peer.getMaxClientCnxnsPerHost();
//     }
//
//     /**
//      * 获取最小值会话超时时间
//      *
//      * @return 获取到的最小值会话超时时间
//      */
//     public int getMinSessionTimeout() {
//         return peer.getMinSessionTimeout();
//     }
//
//     /**
//      * 获取最大值会话超时时间
//      *
//      * @return 获取到的最大值会话超时时间
//      */
//     public int getMaxSessionTimeout() {
//         return peer.getMaxSessionTimeout();
//     }
//
//     /**
//      * 获取Init限制
//      *
//      * @return 获取到的Init限制
//      */
//     public int getInitLimit() {
//         return peer.getInitLimit();
//     }
//
//     /**
//      * 获取Sync限制
//      *
//      * @return 获取到的Sync限制
//      */
//     public int getSyncLimit() {
//         return peer.getSyncLimit();
//     }
//
//     /**
//      * 获取Tick
//      *
//      * @return 获取到的Tick
//      */
//     public int getTick() {
//         return peer.getTick();
//     }
//
//     /**
//      * 获取状态
//      *
//      * @return 获取到的状态
//      */
//     public String getState() {
//         return peer.getServerState();
//     }
//
//     /**
//      * 获取Quorum地址
//      *
//      * @return 获取到的Quorum地址
//      */
//     public String getQuorumAddress() {
//         return peer.getQuorumAddress().toString();
//     }
//
//     /**
//      * 获取Election类型
//      *
//      * @return 获取到的Election类型
//      */
//     public int getElectionType() {
//         return peer.getElectionType();
//     }
//
//     /**
//      * 获取Election地址
//      *
//      * @return 获取到的Election地址
//      */
//     public String getElectionAddress() {
//         return peer.getElectionAddress().getHostString() + ":" +
//             peer.getElectionAddress().getPort();
//     }
//
//     /**
//      * 获取客户端地址
//      *
//      * @return 获取到的客户端地址
//      */
//     public String getClientAddress() {
//         if (null != peer.cnxnFactory) {
//             return String.format(Locale.ROOT, "%s:%d", peer.cnxnFactory.getLocalAddress()
//                     .getHostString(), peer.getClientPort());
//         } else {
//             return "";
//         }
//     }
//
//     /**
//      * 获取Learner类型
//      *
//      * @return 获取到的Learner类型
//      */
//     public String getLearnerType(){
//         return peer.getLearnerType().toString();
//     }
//
//     /**
//      * 获取配置版本
//      *
//      * @return 获取到的配置版本
//      */
//     public long getConfigVersion(){
//         return peer.getQuorumVerifier().getVersion();
//     }
//
//     @Override
//     public String getQuorumSystemInfo() {
//         return peer.getQuorumVerifier().toString();
//     }
//
//     @Override
//     public boolean isPartOfEnsemble() {
//         return peer.getView().containsKey(peer.getId());
//     }
// }
