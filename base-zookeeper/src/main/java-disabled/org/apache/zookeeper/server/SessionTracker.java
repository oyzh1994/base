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
// import org.apache.zookeeper.KeeperException;
// import org.apache.zookeeper.KeeperException.SessionExpiredException;
// import org.apache.zookeeper.KeeperException.SessionMovedException;
//
// import java.io.PrintWriter;
// import java.util.Map;
// import java.util.Set;
//
// /**
//  * This is the basic interface that ZooKeeperServer uses to track sessions. The
//  * standalone and leader ZooKeeperServer use the same SessionTracker. The
//  * FollowerZooKeeperServer uses a SessionTracker which is basically a simple
//  * shell to track information to be forwarded to the leader.
//  */
// public interface SessionTracker {
//     public static interface Session {
//         /**
//          * 获取会话标识
//          *
//          * @return 获取到的会话标识
//          */
//         long getSessionId();
//         /**
//          * 获取超时时间
//          *
//          * @return 获取到的超时时间
//          */
//         int getTimeout();
//         /**
//          * 判断是否为Closing
//          *
//          * @return 是否满足条件
//          */
//         boolean isClosing();
//     }
//     public static interface SessionExpirer {
//         /**
//          * 执行expire处理
//          *
//          * @param session 会话
//          */
//         void expire(Session session);
//
//         /**
//          * 获取服务端标识
//          *
//          * @return 获取到的服务端标识
//          */
//         long getServerId();
//     }
//
//     /**
//      * 创建会话
//      *
//      * @param sessionTimeout 会话超时时间
//      * @return 处理结果
//      */
//     long createSession(int sessionTimeout);
//
//     /**
//      * Add a global session to those being tracked.
//      *
//      * @param id sessionId
//      * @param to sessionTimeout
//      * @return whether the session was newly added (if false, already existed)
//      */
//     boolean addGlobalSession(long id, int to);
//
//     /**
//      * Add a session to those being tracked. The session is added as a local
//      * session if they are enabled, otherwise as global.
//      *
//      * @param id sessionId
//      * @param to sessionTimeout
//      * @return whether the session was newly added (if false, already existed)
//      */
//     boolean addSession(long id, int to);
//
//     /**
//      *
//      * @param sessionId 会话标识
//      * @param sessionTimeout 会话超时时间
//      * @return false if session is no longer active
//      */
//     boolean touchSession(long sessionId, int sessionTimeout);
//
//     /**
//      * Mark that the session is in the process of closing.
//      *
//      * @param sessionId 会话标识
//      */
//     void setSessionClosing(long sessionId);
//
//     /**
//      *
//      */
//     void shutdown();
//
//     /**
//      *
//      * @param sessionId 会话标识
//      */
//     void removeSession(long sessionId);
//
//     /**
//      *
//      * @param sessionId 会话标识
//      * @return whether or not the SessionTracker is aware of this session
//      */
//     boolean isTrackingSession(long sessionId);
//
//     /**
//      * Checks whether the SessionTracker is aware of this session, the session
//      * is still active, and the owner matches. If the owner wasn't previously
//      * set, this sets the owner of the session.
//      *
//      * UnknownSessionException should never been thrown to the client. It is
//      * only used internally to deal with possible local session from other
//      * machine
//      *
//      * @param sessionId 会话标识
//      * @param owner 参数
//      */
//     public void checkSession(long sessionId, Object owner)
//             throws SessionExpiredException,
//             SessionMovedException,
//             KeeperException.UnknownSessionException;
//
//     /**
//      * Strictly check that a given session is a global session or not
//      *
//      * @param sessionId 会话标识
//      * @param owner 参数
//      * @throws SessionExpiredException
//      * @throws SessionMovedException
//      */
//     public void checkGlobalSession(long sessionId, Object owner)
//             throws SessionExpiredException,
//             SessionMovedException;
//
//     /**
//      * 设置Owner
//      *
//      * @param id 标识
//      * @param owner owner
//      * @throws SessionExpiredException 异常
//      */
//     void setOwner(long id, Object owner) throws SessionExpiredException;
//
//     /**
//      * Text dump of session information, suitable for debugging.
//      *
//      * @param pwriter the output writer
//      */
//     void dumpSessions(PrintWriter pwriter);
//
//     /**
//      * Returns a mapping of time to session IDs that expire at that time.
//      */
//     Map<Long, Set<Long>> getSessionExpiryMap();
// }
