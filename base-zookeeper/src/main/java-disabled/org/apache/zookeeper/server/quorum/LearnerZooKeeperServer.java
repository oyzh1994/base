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
// import org.apache.zookeeper.jmx.MBeanRegistry;
// import org.apache.zookeeper.server.DataTreeBean;
// import org.apache.zookeeper.server.ServerCnxn;
// import org.apache.zookeeper.server.SyncRequestProcessor;
// import org.apache.zookeeper.server.ZKDatabase;
// import org.apache.zookeeper.server.ZooKeeperServerBean;
// import org.apache.zookeeper.server.persistence.FileTxnSnapLog;
//
// import java.io.IOException;
// import java.util.Collections;
// import java.util.Map;
//
// /**
//  * Parent class for all ZooKeeperServers for Learners
//  */
// public abstract class LearnerZooKeeperServer extends QuorumZooKeeperServer {
//
//     /*
//      * Request processors
//      */
//     protected CommitProcessor commitProcessor;
//     protected SyncRequestProcessor syncProcessor;
//
//     /**
//      * 构造LearnerZooKeeperServer实例
//      *
//      * @param logFactory 日志工厂
//      * @param tickTime tick时间
//      * @param minSessionTimeout 最小值会话超时时间
//      * @param maxSessionTimeout 最大值会话超时时间
//      * @param zkDb zk数据库
//      * @param self self
//      * @throws IOException 异常
//      */
//     public LearnerZooKeeperServer(FileTxnSnapLog logFactory, int tickTime,
//             int minSessionTimeout, int maxSessionTimeout,
//             ZKDatabase zkDb, QuorumPeer self)
//         throws IOException
//     {
//         super(logFactory, tickTime, minSessionTimeout, maxSessionTimeout, zkDb, self);
//     }
//
//     /**
//      * Abstract method to return the learner associated with this server.
//      * Since the Learner may change under our feet (when QuorumPeer reassigns
//      * it) we can't simply take a reference here. Instead, we need the
//      * subclasses to implement this.
//      */
//     abstract public Learner getLearner();
//
//     /**
//      * Returns the current state of the session tracker. This is only currently
//      * used by a Learner to build a ping response packet.
//      *
//      */
//     protected Map<Long, Integer> getTouchSnapshot() {
//         if (sessionTracker != null) {
//             return ((LearnerSessionTracker) sessionTracker).snapshot();
//         }
//         Map<Long, Integer> map = Collections.emptyMap();
//         return map;
//     }
//
//     @Override
//     public long getServerId() {
//         return self.getId();
//     }
//
//     @Override
//     public void createSessionTracker() {
//         sessionTracker = new LearnerSessionTracker(
//                 this, getZKDatabase().getSessionWithTimeOuts(),
//                 this.tickTime, self.getId(), self.areLocalSessionsEnabled(),
//                 getZooKeeperServerListener());
//     }
//
//     @Override
//     protected void revalidateSession(ServerCnxn cnxn, long sessionId,
//             int sessionTimeout) throws IOException {
//         if (upgradeableSessionTracker.isLocalSession(sessionId)) {
//             super.revalidateSession(cnxn, sessionId, sessionTimeout);
//         } else {
//             getLearner().validateSession(cnxn, sessionId, sessionTimeout);
//         }
//     }
//
//     @Override
//     protected void registerJMX() {
//         // register with JMX
//         try {
//             jmxDataTreeBean = new DataTreeBean(getZKDatabase().getDataTree());
//             MBeanRegistry.getInstance().register(jmxDataTreeBean, jmxServerBean);
//         } catch (Exception e) {
//             JulLog.warn("Failed to register with JMX", e);
//             jmxDataTreeBean = null;
//         }
//     }
//
//     /**
//      * 注册JMX
//      *
//      * @param serverBean 服务端Bean
//      * @param localPeerBean localPeerBean
//      */
//     public void registerJMX(ZooKeeperServerBean serverBean,
//             LocalPeerBean localPeerBean)
//     {
//         // register with JMX
//         if (self.jmxLeaderElectionBean != null) {
//             try {
//                 MBeanRegistry.getInstance().unregister(self.jmxLeaderElectionBean);
//             } catch (Exception e) {
//                 JulLog.warn("Failed to register with JMX", e);
//             }
//             self.jmxLeaderElectionBean = null;
//         }
//
//         try {
//             jmxServerBean = serverBean;
//             MBeanRegistry.getInstance().register(serverBean, localPeerBean);
//         } catch (Exception e) {
//             JulLog.warn("Failed to register with JMX", e);
//             jmxServerBean = null;
//         }
//     }
//
//     @Override
//     protected void unregisterJMX() {
//         // unregister from JMX
//         try {
//             if (jmxDataTreeBean != null) {
//                 MBeanRegistry.getInstance().unregister(jmxDataTreeBean);
//             }
//         } catch (Exception e) {
//             JulLog.warn("Failed to unregister with JMX", e);
//         }
//         jmxDataTreeBean = null;
//     }
//
//     /**
//      * 注销JMX
//      *
//      * @param peer peer
//      */
//     protected void unregisterJMX(Learner peer) {
//         // unregister from JMX
//         try {
//             if (jmxServerBean != null) {
//                 MBeanRegistry.getInstance().unregister(jmxServerBean);
//             }
//         } catch (Exception e) {
//             JulLog.warn("Failed to unregister with JMX", e);
//         }
//         jmxServerBean = null;
//     }
//
//     @Override
//     public synchronized void shutdown() {
//         if (!isRunning()) {
//             JulLog.debug("ZooKeeper server is not running, so not proceeding to shutdown!");
//             return;
//         }
//         JulLog.info("Shutting down");
//         try {
//             super.shutdown();
//         } catch (Exception e) {
//             JulLog.warn("Ignoring unexpected exception during shutdown", e);
//         }
//         try {
//             if (syncProcessor != null) {
//                 syncProcessor.shutdown();
//             }
//         } catch (Exception e) {
//             JulLog.warn("Ignoring unexpected exception in syncprocessor shutdown",
//                     e);
//         }
//     }
// }
