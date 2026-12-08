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
// import cn.oyzh.common.log.JulLog;
// import org.apache.zookeeper.KeeperException;
// import org.apache.zookeeper.server.SessionTracker;
// import org.apache.zookeeper.server.ZooKeeperServerListener;
//
// import java.util.concurrent.ConcurrentHashMap;
// import java.util.concurrent.ConcurrentMap;
//
// /**
//  * A session tracker that supports upgradeable local sessions.
//  */
// public abstract class UpgradeableSessionTracker implements SessionTracker {
//
//     private ConcurrentMap<Long, Integer> localSessionsWithTimeouts;
//     protected LocalSessionTracker localSessionTracker;
//
//     /**
//      * 启动
//      */
//     public void start() {}
//
//     /**
//      * 创建Local会话跟踪器
//      *
//      * @param expirer expirer
//      * @param tickTime tick时间
//      * @param id 标识
//      * @param listener 监听器
//      */
//     public void createLocalSessionTracker(SessionExpirer expirer,
//             int tickTime, long id, ZooKeeperServerListener listener) {
//         this.localSessionsWithTimeouts =
//             new ConcurrentHashMap<Long, Integer>();
//         this.localSessionTracker = new LocalSessionTracker(
//             expirer, this.localSessionsWithTimeouts, tickTime, id, listener);
//     }
//
//     /**
//      * 判断是否为Tracking会话
//      *
//      * @param sessionId 会话标识
//      * @return 是否满足条件
//      */
//     public boolean isTrackingSession(long sessionId) {
//         return isLocalSession(sessionId) || isGlobalSession(sessionId);
//     }
//
//     /**
//      * 判断是否为Local会话
//      *
//      * @param sessionId 会话标识
//      * @return 是否满足条件
//      */
//     public boolean isLocalSession(long sessionId) {
//         return localSessionTracker != null &&
//             localSessionTracker.isTrackingSession(sessionId);
//     }
//
//     /**
//      * 判断是否为Global会话
//      *
//      * @param sessionId 会话标识
//      * @return 是否满足条件
//      */
//     abstract public boolean isGlobalSession(long sessionId);
//
//     /**
//      * Upgrades the session to a global session.
//      * This simply removes the session from the local tracker and marks
//      * it as global.  It is up to the caller to actually
//      * queue up a transaction for the session.
//      *
//      * @param sessionId 会话标识
//      * @return session timeout (-1 if not a local session)
//      */
//     public int upgradeSession(long sessionId) {
//         if (localSessionsWithTimeouts == null) {
//             return -1;
//         }
//         // We won't race another upgrade attempt because only one thread
//         // will get the timeout from the map
//         Integer timeout = localSessionsWithTimeouts.remove(sessionId);
//         if (timeout != null) {
//             JulLog.info("Upgrading session 0x" + Long.toHexString(sessionId));
//             // Add as global before removing as local
//             addGlobalSession(sessionId, timeout);
//             localSessionTracker.removeSession(sessionId);
//             return timeout;
//         }
//         return -1;
//     }
//
//     /**
//      * 检查Global会话
//      *
//      * @param sessionId 会话标识
//      * @param owner owner
//      * @throws KeeperException.SessionExpiredException 异常
//      * @throws KeeperException.SessionMovedException 异常
//      */
//     public void checkGlobalSession(long sessionId, Object owner)
//             throws KeeperException.SessionExpiredException,
//             KeeperException.SessionMovedException {
//         throw new UnsupportedOperationException();
//     }
// }
