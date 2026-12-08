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
// import org.apache.zookeeper.server.ZooKeeperServer;
// import org.apache.zookeeper.server.ZooKeeperServerBean;
//
// /**
//  * Follower MBean inteface implementation
//  */
// public class FollowerBean extends ZooKeeperServerBean implements FollowerMXBean {
//     private final Follower follower;
//
//     /**
//      * 构造FollowerBean实例
//      *
//      * @param follower follower
//      * @param zks zks
//      */
//     public FollowerBean(Follower follower, ZooKeeperServer zks) {
//         super(zks);
//         this.follower = follower;
//     }
//
//     /**
//      * 获取名称
//      *
//      * @return 获取到的名称
//      */
//     public String getName() {
//         return "Follower";
//     }
//
//     /**
//      * 获取Quorum地址
//      *
//      * @return 获取到的Quorum地址
//      */
//     public String getQuorumAddress() {
//         return follower.sock.toString();
//     }
//
//     /**
//      * 获取LastQueuedZXID
//      *
//      * @return 获取到的LastQueuedZXID
//      */
//     public String getLastQueuedZxid() {
//         return "0x" + Long.toHexString(follower.getLastQueued());
//     }
//
//     /**
//      * 获取PendingRevalidation数量
//      *
//      * @return 获取到的PendingRevalidation数量
//      */
//     public int getPendingRevalidationCount() {
//         return follower.getPendingRevalidationsCount();
//     }
// }
