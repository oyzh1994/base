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
// import cn.oyzh.common.log.JulLog;
// import org.apache.zookeeper.KeeperException;
// import org.apache.zookeeper.KeeperException.SessionExpiredException;
// import org.apache.zookeeper.common.Time;
//
// import java.io.PrintWriter;
// import java.io.StringWriter;
// import java.text.MessageFormat;
// import java.util.HashSet;
// import java.util.Map;
// import java.util.Map.Entry;
// import java.util.Set;
// import java.util.TreeMap;
// import java.util.concurrent.ConcurrentHashMap;
// import java.util.concurrent.ConcurrentMap;
// import java.util.concurrent.atomic.AtomicLong;
//
// /**
//  * This is a full featured SessionTracker. It tracks session in grouped by tick
//  * interval. It always rounds up the tick interval to provide a sort of grace
//  * period. Sessions are thus expired in batches made up of sessions that expire
//  * in a given interval.
//  */
// public class SessionTrackerImpl extends ZooKeeperCriticalThread implements
//         SessionTracker {
//
//     protected final ConcurrentHashMap<Long, SessionImpl> sessionsById =
//         new ConcurrentHashMap<Long, SessionImpl>();
//
//     private final ExpiryQueue<SessionImpl> sessionExpiryQueue;
//
//     private final ConcurrentMap<Long, Integer> sessionsWithTimeout;
//     private final AtomicLong nextSessionId = new AtomicLong();
//
//     public static class SessionImpl implements Session {
//         /**
//          * 构造SessionImpl实例
//          *
//          * @param sessionId 会话标识
//          * @param timeout 超时时间
//          */
//         SessionImpl(long sessionId, int timeout) {
//             this.sessionId = sessionId;
//             this.timeout = timeout;
//             isClosing = false;
//         }
//
//         final long sessionId;
//         final int timeout;
//         boolean isClosing;
//
//         Object owner;
//
//         /**
//          * 获取会话标识
//          *
//          * @return 获取到的会话标识
//          */
//         public long getSessionId() { return sessionId; }
//         /**
//          * 获取超时时间
//          *
//          * @return 获取到的超时时间
//          */
//         public int getTimeout() { return timeout; }
//         /**
//          * 判断是否为Closing
//          *
//          * @return 是否满足条件
//          */
//         public boolean isClosing() { return isClosing; }
//
//         /**
//          * 转换为字符串
//          *
//          * @return 结果字符串
//          */
//         public String toString() {
//             return "0x" + Long.toHexString(sessionId);
//         }
//     }
//
//     /**
//      * Generates an initial sessionId. High order byte is serverId, next 5
//      * 5 bytes are from timestamp, and low order 2 bytes are 0s.
//      *
//      * @param id 标识
//      */
//     public static long initializeNextSession(long id) {
//         long nextSid;
//         nextSid = (Time.currentElapsedTime() << 24) >>> 8;
//         nextSid =  nextSid | (id <<56);
//         return nextSid;
//     }
//
//     private final SessionExpirer expirer;
//
//     /**
//      * 构造SessionTrackerImpl实例
//      *
//      * @param expirer expirer
//      * @param sessionsWithTimeout sessions超时时间
//      * @param tickTime tick时间
//      * @param serverId 服务端标识
//      * @param listener 监听器
//      */
//     public SessionTrackerImpl(SessionExpirer expirer,
//             ConcurrentMap<Long, Integer> sessionsWithTimeout, int tickTime,
//             long serverId, ZooKeeperServerListener listener)
//     {
//         super("SessionTracker", listener);
//         this.expirer = expirer;
//         this.sessionExpiryQueue = new ExpiryQueue<SessionImpl>(tickTime);
//         this.sessionsWithTimeout = sessionsWithTimeout;
//         this.nextSessionId.set(initializeNextSession(serverId));
//         for (Entry<Long, Integer> e : sessionsWithTimeout.entrySet()) {
//             addSession(e.getKey(), e.getValue());
//         }
//     }
//
//     volatile boolean running = true;
//
//     /**
//      * 输出Sessions
//      *
//      * @param pwriter 打印写入器
//      */
//     public void dumpSessions(PrintWriter pwriter) {
//         pwriter.print("Session ");
//         sessionExpiryQueue.dump(pwriter);
//     }
//
//     /**
//      * Returns a mapping from time to session IDs of sessions expiring at that time.
//      */
//     synchronized public Map<Long, Set<Long>> getSessionExpiryMap() {
//         // Convert time -> sessions map to time -> session IDs map
//         Map<Long, Set<SessionImpl>> expiryMap = sessionExpiryQueue.getExpiryMap();
//         Map<Long, Set<Long>> sessionExpiryMap = new TreeMap<Long, Set<Long>>();
//         for (Entry<Long, Set<SessionImpl>> e : expiryMap.entrySet()) {
//             Set<Long> ids = new HashSet<Long>();
//             sessionExpiryMap.put(e.getKey(), ids);
//             for (SessionImpl s : e.getValue()) {
//                 ids.add(s.sessionId);
//             }
//         }
//         return sessionExpiryMap;
//     }
//
//     @Override
//     public String toString() {
//         StringWriter sw = new StringWriter();
//         PrintWriter pwriter = new PrintWriter(sw);
//         dumpSessions(pwriter);
//         pwriter.flush();
//         pwriter.close();
//         return sw.toString();
//     }
//
//     @Override
//     public void run() {
//         try {
//             while (running) {
//                 long waitTime = sessionExpiryQueue.getWaitTime();
//                 if (waitTime > 0) {
//                     Thread.sleep(waitTime);
//                     continue;
//                 }
//
//                 for (SessionImpl s : sessionExpiryQueue.poll()) {
//                     setSessionClosing(s.sessionId);
//                     expirer.expire(s);
//                 }
//             }
//         } catch (InterruptedException e) {
//             handleException(this.getName(), e);
//         }
//         JulLog.info("SessionTrackerImpl exited loop!");
//     }
//
//     /**
//      * 判断是否touch会话
//      *
//      * @param sessionId 会话标识
//      * @param timeout 超时时间
//      * @return 是否满足条件
//      */
//     synchronized public boolean touchSession(long sessionId, int timeout) {
//         SessionImpl s = sessionsById.get(sessionId);
//
//         if (s == null) {
//             logTraceTouchInvalidSession(sessionId, timeout);
//             return false;
//         }
//
//         if (s.isClosing()) {
//             logTraceTouchClosingSession(sessionId, timeout);
//             return false;
//         }
//
//         updateSessionExpiry(s, timeout);
//         return true;
//     }
//
//     /**
//      * 更新会话Expiry
//      *
//      * @param s 参数
//      * @param timeout 超时时间
//      */
//     private void updateSessionExpiry(SessionImpl s, int timeout) {
//         logTraceTouchSession(s.sessionId, timeout, "");
//         sessionExpiryQueue.update(s, timeout);
//     }
//
//     /**
//      * 记录跟踪信息Touch会话
//      *
//      * @param sessionId 会话标识
//      * @param timeout 超时时间
//      * @param sessionStatus 会话状态
//      */
//     private void logTraceTouchSession(long sessionId, int timeout, String sessionStatus){
//         if (!JulLog.isTraceEnabled())
//             return;
//
//         String msg = MessageFormat.format(
//                 "SessionTrackerImpl --- Touch {0}session: 0x{1} with timeout {2}",
//                 sessionStatus, Long.toHexString(sessionId), Integer.toString(timeout));
//
//         ZooTrace.logTraceMessage(JulLog.getLogger(), ZooTrace.CLIENT_PING_TRACE_MASK, msg);
//     }
//
//     /**
//      * 记录跟踪信息TouchInvalid会话
//      *
//      * @param sessionId 会话标识
//      * @param timeout 超时时间
//      */
//     private void logTraceTouchInvalidSession(long sessionId, int timeout) {
//         logTraceTouchSession(sessionId, timeout, "invalid ");
//     }
//
//     /**
//      * 记录跟踪信息TouchClosing会话
//      *
//      * @param sessionId 会话标识
//      * @param timeout 超时时间
//      */
//     private void logTraceTouchClosingSession(long sessionId, int timeout) {
//         logTraceTouchSession(sessionId, timeout, "closing ");
//     }
//
//     /**
//      * 获取会话超时时间
//      *
//      * @param sessionId 会话标识
//      * @return 获取到的会话超时时间
//      */
//     public int getSessionTimeout(long sessionId) {
//         return sessionsWithTimeout.get(sessionId);
//     }
//
//     /**
//      * 设置会话Closing
//      *
//      * @param sessionId 会话标识
//      */
//     synchronized public void setSessionClosing(long sessionId) {
//         if (JulLog.isTraceEnabled()) {
//             JulLog.trace("Session closing: 0x" + Long.toHexString(sessionId));
//         }
//         SessionImpl s = sessionsById.get(sessionId);
//         if (s == null) {
//             return;
//         }
//         s.isClosing = true;
//     }
//
//     /**
//      * 删除会话
//      *
//      * @param sessionId 会话标识
//      */
//     synchronized public void removeSession(long sessionId) {
//         JulLog.debug("Removing session 0x" + Long.toHexString(sessionId));
//         SessionImpl s = sessionsById.remove(sessionId);
//         sessionsWithTimeout.remove(sessionId);
//         if (JulLog.isTraceEnabled()) {
//             ZooTrace.logTraceMessage(JulLog.getLogger(), ZooTrace.SESSION_TRACE_MASK,
//                     "SessionTrackerImpl --- Removing session 0x"
//                     + Long.toHexString(sessionId));
//         }
//         if (s != null) {
//             sessionExpiryQueue.remove(s);
//         }
//     }
//
//     /**
//      * 关闭
//      */
//     public void shutdown() {
//         JulLog.info("Shutting down");
//
//         running = false;
//         if (JulLog.isTraceEnabled()) {
//             ZooTrace.logTraceMessage(JulLog.getLogger(), ZooTrace.getTextTraceLevel(),
//                                      "Shutdown SessionTrackerImpl!");
//         }
//     }
//
//     /**
//      * 创建会话
//      *
//      * @param sessionTimeout 会话超时时间
//      * @return 处理结果
//      */
//     public long createSession(int sessionTimeout) {
//         long sessionId = nextSessionId.getAndIncrement();
//         addSession(sessionId, sessionTimeout);
//         return sessionId;
//     }
//
//     /**
//      * 添加Global会话
//      *
//      * @param id 标识
//      * @param sessionTimeout 会话超时时间
//      * @return 是否满足条件
//      */
//     public boolean addGlobalSession(long id, int sessionTimeout) {
//         return addSession(id, sessionTimeout);
//     }
//
//     /**
//      * 添加会话
//      *
//      * @param id 标识
//      * @param sessionTimeout 会话超时时间
//      * @return 是否满足条件
//      */
//     public synchronized boolean addSession(long id, int sessionTimeout) {
//         sessionsWithTimeout.put(id, sessionTimeout);
//
//         boolean added = false;
//
//         SessionImpl session = sessionsById.get(id);
//         if (session == null){
//             session = new SessionImpl(id, sessionTimeout);
//         }
//
//         // findbugs2.0.3 complains about get after put.
//         // long term strategy would be use computeIfAbsent after JDK 1.8
//         SessionImpl existedSession = sessionsById.putIfAbsent(id, session);
//
//         if (existedSession != null) {
//             session = existedSession;
//         } else {
//             added = true;
//             JulLog.debug("Adding session 0x" + Long.toHexString(id));
//         }
//
//         if (JulLog.isTraceEnabled()) {
//             String actionStr = added ? "Adding" : "Existing";
//             ZooTrace.logTraceMessage(JulLog.getLogger(), ZooTrace.SESSION_TRACE_MASK,
//                     "SessionTrackerImpl --- " + actionStr + " session 0x"
//                     + Long.toHexString(id) + " " + sessionTimeout);
//         }
//
//         updateSessionExpiry(session, sessionTimeout);
//         return added;
//     }
//
//     /**
//      * 判断是否为Tracking会话
//      *
//      * @param sessionId 会话标识
//      * @return 是否满足条件
//      */
//     public boolean isTrackingSession(long sessionId) {
//         return sessionsById.containsKey(sessionId);
//     }
//
//     /**
//      * 检查会话
//      *
//      * @param sessionId 会话标识
//      * @param owner owner
//      * @throws SessionExpiredException 异常
//      * @throws KeeperException.SessionMovedException 异常
//      * @throws KeeperException.UnknownSessionException 异常
//      */
//     public synchronized void checkSession(long sessionId, Object owner)
//             throws SessionExpiredException,
//             KeeperException.SessionMovedException,
//             KeeperException.UnknownSessionException {
//         JulLog.debug("Checking session 0x" + Long.toHexString(sessionId));
//         SessionImpl session = sessionsById.get(sessionId);
//
//         if (session == null) {
//             throw new KeeperException.UnknownSessionException();
//         }
//
//         if (session.isClosing()) {
//             throw new SessionExpiredException();
//         }
//
//         if (session.owner == null) {
//             session.owner = owner;
//         } else if (session.owner != owner) {
//             throw new KeeperException.SessionMovedException();
//         }
//     }
//
//     /**
//      * 设置Owner
//      *
//      * @param id 标识
//      * @param owner owner
//      * @throws SessionExpiredException 异常
//      */
//     synchronized public void setOwner(long id, Object owner) throws SessionExpiredException {
//         SessionImpl session = sessionsById.get(id);
//         if (session == null || session.isClosing()) {
//             throw new SessionExpiredException();
//         }
//         session.owner = owner;
//     }
//
//     /**
//      * 检查Global会话
//      *
//      * @param sessionId 会话标识
//      * @param owner owner
//      * @throws SessionExpiredException 异常
//      * @throws KeeperException.SessionMovedException 异常
//      */
//     public void checkGlobalSession(long sessionId, Object owner)
//             throws SessionExpiredException,
//             KeeperException.SessionMovedException {
//         try {
//             checkSession(sessionId, owner);
//         } catch (KeeperException.UnknownSessionException e) {
//             throw new SessionExpiredException();
//         }
//     }
// }
