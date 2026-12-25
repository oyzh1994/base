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
// package org.apache.zookeeper.server.quorum;
//
// import org.apache.zookeeper.server.SessionTrackerImpl;
// import org.apache.zookeeper.server.ZooKeeperServerListener;
//
// import java.util.concurrent.ConcurrentMap;
//
// /**
//  * Local session tracker.
//  */
// public class LocalSessionTracker extends SessionTrackerImpl {
//     /**
//      * 构造LocalSessionTracker实例
//      *
//      * @param expirer expirer
//      * @param sessionsWithTimeouts sessionsTimeouts
//      * @param tickTime tick时间
//      * @param id 标识
//      * @param listener 监听器
//      */
//     public LocalSessionTracker(SessionExpirer expirer,
//             ConcurrentMap<Long, Integer> sessionsWithTimeouts,
//             int tickTime, long id, ZooKeeperServerListener listener) {
//         super(expirer, sessionsWithTimeouts, tickTime, id, listener);
//     }
//
//     /**
//      * 判断是否为Local会话
//      *
//      * @param sessionId 会话标识
//      * @return 是否满足条件
//      */
//     public boolean isLocalSession(long sessionId) {
//         return isTrackingSession(sessionId);
//     }
//
//     /**
//      * 判断是否为Global会话
//      *
//      * @param sessionId 会话标识
//      * @return 是否满足条件
//      */
//     public boolean isGlobalSession(long sessionId) {
//         return false;
//     }
//
//     /**
//      * 添加Global会话
//      *
//      * @param sessionId 会话标识
//      * @param sessionTimeout 会话超时时间
//      * @return 是否满足条件
//      */
//     public boolean addGlobalSession(long sessionId, int sessionTimeout) {
//         throw new UnsupportedOperationException();
//     }
// }
