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
// import org.apache.zookeeper.server.quorum.QuorumPeer.ServerState;
//
//
// public class Vote {
//
//     /**
//      * 构造Vote实例
//      *
//      * @param id 标识
//      * @param zxid ZXID
//      */
//     public Vote(long id,
//                     long zxid) {
//         this.version = 0x0;
//         this.id = id;
//         this.zxid = zxid;
//         this.electionEpoch = -1;
//         this.peerEpoch = -1;
//         this.state = ServerState.LOOKING;
//     }
//
//     /**
//      * 构造Vote实例
//      *
//      * @param id 标识
//      * @param zxid ZXID
//      * @param peerEpoch peer纪元
//      */
//     public Vote(long id,
//                     long zxid,
//                     long peerEpoch) {
//         this.version = 0x0;
//         this.id = id;
//         this.zxid = zxid;
//         this.electionEpoch = -1;
//         this.peerEpoch = peerEpoch;
//         this.state = ServerState.LOOKING;
//     }
//
//     /**
//      * 构造Vote实例
//      *
//      * @param id 标识
//      * @param zxid ZXID
//      * @param electionEpoch election纪元
//      * @param peerEpoch peer纪元
//      */
//     public Vote(long id,
//                     long zxid,
//                     long electionEpoch,
//                     long peerEpoch) {
//         this.version = 0x0;
//         this.id = id;
//         this.zxid = zxid;
//         this.electionEpoch = electionEpoch;
//         this.peerEpoch = peerEpoch;
//         this.state = ServerState.LOOKING;
//     }
//
//     /**
//      * 构造Vote实例
//      *
//      * @param version 版本
//      * @param id 标识
//      * @param zxid ZXID
//      * @param electionEpoch election纪元
//      * @param peerEpoch peer纪元
//      * @param state 状态
//      */
//     public Vote(int version,
//                     long id,
//                     long zxid,
//                     long electionEpoch,
//                     long peerEpoch,
//                     ServerState state) {
//         this.version = version;
//         this.id = id;
//         this.zxid = zxid;
//         this.electionEpoch = electionEpoch;
//         this.state = state;
//         this.peerEpoch = peerEpoch;
//     }
//
//     /**
//      * 构造Vote实例
//      *
//      * @param id 标识
//      * @param zxid ZXID
//      * @param electionEpoch election纪元
//      * @param peerEpoch peer纪元
//      * @param state 状态
//      */
//     public Vote(long id,
//                     long zxid,
//                     long electionEpoch,
//                     long peerEpoch,
//                     ServerState state) {
//         this.id = id;
//         this.zxid = zxid;
//         this.electionEpoch = electionEpoch;
//         this.state = state;
//         this.peerEpoch = peerEpoch;
//         this.version = 0x0;
//     }
//
//     final private int version;
//
//     final private long id;
//
//     final private long zxid;
//
//     final private long electionEpoch;
//
//     final private long peerEpoch;
//
//     /**
//      * 获取版本
//      *
//      * @return 获取到的版本
//      */
//     public int getVersion() {
//         return version;
//     }
//
//     /**
//      * 获取标识
//      *
//      * @return 获取到的标识
//      */
//     public long getId() {
//         return id;
//     }
//
//     /**
//      * 获取ZXID
//      *
//      * @return 获取到的ZXID
//      */
//     public long getZxid() {
//         return zxid;
//     }
//
//     /**
//      * 获取Election纪元
//      *
//      * @return 获取到的Election纪元
//      */
//     public long getElectionEpoch() {
//         return electionEpoch;
//     }
//
//     /**
//      * 获取Peer纪元
//      *
//      * @return 获取到的Peer纪元
//      */
//     public long getPeerEpoch() {
//         return peerEpoch;
//     }
//
//     /**
//      * 获取状态
//      *
//      * @return 获取到的状态
//      */
//     public ServerState getState() {
//         return state;
//     }
//
//     final private ServerState state;
//
//     @Override
//     public boolean equals(Object o) {
//         if (!(o instanceof Vote)) {
//             return false;
//         }
//         Vote other = (Vote) o;
//         return (id == other.id
//                     && zxid == other.zxid
//                     && electionEpoch == other.electionEpoch
//                     && peerEpoch == other.peerEpoch);
//
//     }
//
//     @Override
//     public int hashCode() {
//         return (int) (id & zxid);
//     }
//
//     /**
//      * 转换为字符串
//      *
//      * @return 结果字符串
//      */
//     public String toString() {
//         return "(" + id + ", " + Long.toHexString(zxid) + ", " + Long.toHexString(peerEpoch) + ")";
//     }
// }
