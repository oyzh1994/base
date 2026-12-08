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
// public class LearnerSnapshot {
//     private final LearnerSnapshotThrottler throttler;
//     private final int concurrentSnapshotNumber;
//     private final boolean essential;
//
//     /**
//      * 构造LearnerSnapshot实例
//      *
//      * @param throttler throttler
//      * @param concurrentSnapshotNumber concurrent快照数值
//      * @param essential essential
//      */
//     LearnerSnapshot(LearnerSnapshotThrottler throttler, 
//             int concurrentSnapshotNumber, boolean essential) {
//         this.throttler = throttler;
//         this.concurrentSnapshotNumber = concurrentSnapshotNumber;
//         this.essential = essential;
//     }
//
//     /**
//      * 关闭
//      */
//     public void close() {
//         throttler.endSnapshot();
//     }
//
//     /**
//      * 获取Concurrent快照数值
//      *
//      * @return 获取到的Concurrent快照数值
//      */
//     public int getConcurrentSnapshotNumber() {
//         return concurrentSnapshotNumber;
//     }
//
//     /**
//      * 判断是否为Essential
//      *
//      * @return 是否满足条件
//      */
//     public boolean isEssential() {
//         return essential;
//     }
// }
