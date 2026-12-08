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
// import org.apache.zookeeper.server.FinalRequestProcessor;
// import org.apache.zookeeper.server.Request;
// import org.apache.zookeeper.server.RequestProcessor;
// import org.apache.zookeeper.server.SyncRequestProcessor;
// import org.apache.zookeeper.server.ZKDatabase;
// import org.apache.zookeeper.server.persistence.FileTxnSnapLog;
//
// import java.io.IOException;
// import java.util.concurrent.ConcurrentLinkedQueue;
//
// /**
//  * A ZooKeeperServer for the Observer node type. Not much is different, but
//  * we anticipate specializing the request processors in the future.
//  *
//  */
// public class ObserverZooKeeperServer extends LearnerZooKeeperServer {
//
//     /**
//      * Enable since request processor for writing txnlog to disk and
//      * take periodic snapshot. Default is ON.
//      */
//
//     private boolean syncRequestProcessorEnabled = this.self.getSyncEnabled();
//
//     /*
//      * Pending sync requests
//      */
//     ConcurrentLinkedQueue<Request> pendingSyncs =
//         new ConcurrentLinkedQueue<Request>();
//
//     /**
//      * 构造ObserverZooKeeperServer实例
//      *
//      * @param logFactory 日志工厂
//      * @param self self
//      * @param zkDb zk数据库
//      * @throws IOException 异常
//      */
//     ObserverZooKeeperServer(FileTxnSnapLog logFactory, QuorumPeer self, ZKDatabase zkDb) throws IOException {
//         super(logFactory, self.tickTime, self.minSessionTimeout, self.maxSessionTimeout, zkDb, self);
//         JulLog.info("syncEnabled =" + syncRequestProcessorEnabled);
//     }
//
//     /**
//      * 获取Observer
//      *
//      * @return 获取到的Observer
//      */
//     public Observer getObserver() {
//         return self.observer;
//     }
//
//     @Override
//     public Learner getLearner() {
//         return self.observer;
//     }
//
//     /**
//      * Unlike a Follower, which sees a full request only during the PROPOSAL
//      * phase, Observers get all the data required with the INFORM packet.
//      * This method commits a request that has been unpacked by from an INFORM
//      * received from the Leader.
//      *
//      * @param request 请求
//      */
//     public void commitRequest(Request request) {
//         if (syncRequestProcessorEnabled) {
//             // Write to txnlog and take periodic snapshot
//             syncProcessor.processRequest(request);
//         }
//         commitProcessor.commit(request);
//     }
//
//     @Override
//     protected void setupRequestProcessors() {
//         // We might consider changing the processor behaviour of
//         // Observers to, for example, remove the disk sync requirements.
//         // Currently, they behave almost exactly the same as followers.
//         RequestProcessor finalProcessor = new FinalRequestProcessor(this);
//         commitProcessor = new CommitProcessor(finalProcessor,
//                 Long.toString(getServerId()), true,
//                 getZooKeeperServerListener());
//         commitProcessor.start();
//         firstProcessor = new ObserverRequestProcessor(this, commitProcessor);
//         ((ObserverRequestProcessor) firstProcessor).start();
//
//         /*
//          * Observer should write to disk, so that the it won't request
//          * too old txn from the leader which may lead to getting an entire
//          * snapshot.
//          *
//          * However, this may degrade performance as it has to write to disk
//          * and do periodic snapshot which may double the memory requirements
//          */
//         if (syncRequestProcessorEnabled) {
//             syncProcessor = new SyncRequestProcessor(this, null);
//             syncProcessor.start();
//         }
//     }
//
//     /*
//      * Process a sync request
//      */
//     /**
//      * 执行sync处理
//      */
//     synchronized public void sync(){
//         if(pendingSyncs.size() ==0){
//             JulLog.warn("Not expecting a sync.");
//             return;
//         }
//
//         Request r = pendingSyncs.remove();
//         commitProcessor.commit(r);
//     }
//
//     @Override
//     public String getState() {
//         return "observer";
//     };
//
//     @Override
//     public synchronized void shutdown() {
//         if (!isRunning()) {
//             JulLog.debug("ZooKeeper server is not running, so not proceeding to shutdown!");
//             return;
//         }
//         super.shutdown();
//         if (syncRequestProcessorEnabled && syncProcessor != null) {
//             syncProcessor.shutdown();
//         }
//     }
// }
