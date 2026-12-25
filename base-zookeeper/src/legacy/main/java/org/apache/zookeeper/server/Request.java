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
//  *uuuuu
//  * Unless required by applicable law or agreed to in writing, software
//  * distributed under the License is distributed on an "/RequuuAS IS" BASIS,
//  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
//  * See the License for the specific language governing permissions and
//  * limitations under the License.
//  */
//
// package org.apache.zookeeper.server;
//
// import org.apache.jute.Record;
// import org.apache.zookeeper.KeeperException;
// import org.apache.zookeeper.ZooDefs.OpCode;
// import org.apache.zookeeper.common.Time;
// import org.apache.zookeeper.data.Id;
// import org.apache.zookeeper.server.quorum.flexible.QuorumVerifier;
// import org.apache.zookeeper.txn.TxnHeader;
//
// import java.nio.ByteBuffer;
// import java.util.List;
//
// /**
//  * This is the structure that represents a request moving through a chain of
//  * RequestProcessors. There are various pieces of information that is tacked
//  * onto the request as it is processed.
//  */
// public class Request {
//     public final static Request requestOfDeath = new Request(null, 0, 0, 0, null, null);
//
//     /**
//      * 构造Request实例
//      *
//      * @param cnxn 连接
//      * @param sessionId 会话标识
//      * @param xid xid
//      * @param type 类型
//      * @param bb bb
//      * @param authInfo auth信息
//      */
//     public Request(ServerCnxn cnxn, long sessionId, int xid, int type, ByteBuffer bb, List<Id> authInfo) {
//         this.cnxn = cnxn;
//         this.sessionId = sessionId;
//         this.cxid = xid;
//         this.type = type;
//         this.request = bb;
//         this.authInfo = authInfo;
//     }
//
//     /**
//      * 构造Request实例
//      *
//      * @param sessionId 会话标识
//      * @param xid xid
//      * @param type 类型
//      * @param hdr hdr
//      * @param txn txn
//      * @param zxid ZXID
//      */
//     public Request(long sessionId, int xid, int type, TxnHeader hdr, Record txn, long zxid) {
//         this.sessionId = sessionId;
//         this.cxid = xid;
//         this.type = type;
//         this.hdr = hdr;
//         this.txn = txn;
//         this.zxid = zxid;
//         this.request = null;
//         this.cnxn = null;
//         this.authInfo = null;
//     }
//
//     public final long sessionId;
//
//     public final int cxid;
//
//     public final int type;
//
//     public final ByteBuffer request;
//
//     public final ServerCnxn cnxn;
//
//     private TxnHeader hdr;
//
//     private Record txn;
//
//     public long zxid = -1;
//
//     public final List<Id> authInfo;
//
//     public final long createTime = Time.currentElapsedTime();
//
//     private Object owner;
//
//     private KeeperException e;
//
//     public QuorumVerifier qv = null;
//
//     /**
//      * If this is a create or close request for a local-only session.
//      */
//     private boolean isLocalSession = false;
//
//     /**
//      * 判断是否为Local会话
//      *
//      * @return 是否满足条件
//      */
//     public boolean isLocalSession() {
//         return isLocalSession;
//     }
//
//     /**
//      * 设置Local会话
//      *
//      * @param isLocalSession isLocal会话
//      */
//     public void setLocalSession(boolean isLocalSession) {
//         this.isLocalSession = isLocalSession;
//     }
//
//     /**
//      * 获取Owner
//      *
//      * @return 获取到的Owner
//      */
//     public Object getOwner() {
//         return owner;
//     }
//
//     /**
//      * 设置Owner
//      *
//      * @param owner owner
//      */
//     public void setOwner(Object owner) {
//         this.owner = owner;
//     }
//
//     /**
//      * 获取Hdr
//      *
//      * @return 获取到的Hdr
//      */
//     public TxnHeader getHdr() {
//         return hdr;
//     }
//
//     /**
//      * 设置Hdr
//      *
//      * @param hdr hdr
//      */
//     public void setHdr(TxnHeader hdr) {
//         this.hdr = hdr;
//     }
//
//     /**
//      * 获取Txn
//      *
//      * @return 获取到的Txn
//      */
//     public Record getTxn() {
//         return txn;
//     }
//
//     /**
//      * 设置Txn
//      *
//      * @param txn txn
//      */
//     public void setTxn(Record txn) {
//         this.txn = txn;
//     }
//
//     /**
//      * is the packet type a valid packet in zookeeper
//      *
//      * @param type 类型
//      *                the type of the packet
//      * @return true if a valid packet, false if not
//      */
//     static boolean isValid(int type) {
//         // make sure this is always synchronized with Zoodefs!!
//         switch (type) {
//         case OpCode.notification:
//             return false;
//         case OpCode.check:
//         case OpCode.closeSession:
//         case OpCode.create:
//         case OpCode.create2:
//         case OpCode.createContainer:
//         case OpCode.createSession:
//         case OpCode.delete:
//         case OpCode.deleteContainer:
//         case OpCode.exists:
//         case OpCode.getACL:
//         case OpCode.getChildren:
//         case OpCode.getChildren2:
//         case OpCode.getData:
//         case OpCode.multi:
//         case OpCode.ping:
//         case OpCode.reconfig:
//         case OpCode.setACL:
//         case OpCode.setData:
//         case OpCode.setWatches:
//         case OpCode.sync:
//         case OpCode.checkWatches:
//         case OpCode.removeWatches:
//             return true;
//         default:
//             return false;
//         }
//     }
//
//     /**
//      * 判断是否为Quorum
//      *
//      * @return 是否满足条件
//      */
//     public boolean isQuorum() {
//         switch (this.type) {
//         case OpCode.exists:
//         case OpCode.getACL:
//         case OpCode.getChildren:
//         case OpCode.getChildren2:
//         case OpCode.getData:
//             return false;
//         case OpCode.create:
//         case OpCode.create2:
//         case OpCode.createContainer:
//         case OpCode.error:
//         case OpCode.delete:
//         case OpCode.deleteContainer:
//         case OpCode.setACL:
//         case OpCode.setData:
//         case OpCode.check:
//         case OpCode.multi:
//         case OpCode.reconfig:
//             return true;
//         case OpCode.closeSession:
//         case OpCode.createSession:
//             return !this.isLocalSession;
//         default:
//             return false;
//         }
//     }
//
//     /**
//      * 获取op2字符串
//      *
//      * @param op 操作
//      * @return 结果字符串
//      */
//     static String op2String(int op) {
//         switch (op) {
//         case OpCode.notification:
//             return "notification";
//         case OpCode.create:
//             return "create";
//         case OpCode.create2:
//             return "create2";
//         case OpCode.createContainer:
//             return "createContainer";
//         case OpCode.setWatches:
//             return "setWatches";
//         case OpCode.delete:
//             return "delete";
//         case OpCode.deleteContainer:
//             return "deleteContainer";
//         case OpCode.exists:
//             return "exists";
//         case OpCode.getData:
//             return "getData";
//         case OpCode.check:
//             return "check";
//         case OpCode.multi:
//             return "multi";
//         case OpCode.setData:
//             return "setData";
//         case OpCode.sync:
//               return "sync:";
//         case OpCode.getACL:
//             return "getACL";
//         case OpCode.setACL:
//             return "setACL";
//         case OpCode.getChildren:
//             return "getChildren";
//         case OpCode.getChildren2:
//             return "getChildren2";
//         case OpCode.ping:
//             return "ping";
//         case OpCode.createSession:
//             return "createSession";
//         case OpCode.closeSession:
//             return "closeSession";
//         case OpCode.error:
//             return "error";
//         case OpCode.reconfig:
//            return "reconfig";
//         case OpCode.checkWatches:
//             return "checkWatches";
//         case OpCode.removeWatches:
//             return "removeWatches";
//         default:
//             return "unknown " + op;
//         }
//     }
//
//     @Override
//     public String toString() {
//         StringBuilder sb = new StringBuilder();
//         sb.append("sessionid:0x").append(Long.toHexString(sessionId))
//             .append(" type:").append(op2String(type))
//             .append(" cxid:0x").append(Long.toHexString(cxid))
//             .append(" zxid:0x").append(Long.toHexString(hdr == null ?
//                     -2 : hdr.getZxid()))
//             .append(" txntype:").append(hdr == null ?
//                     "unknown" : "" + hdr.getType());
//
//         // best effort to print the path assoc with this request
//         String path = "n/a";
//         if (type != OpCode.createSession
//                 && type != OpCode.setWatches
//                 && type != OpCode.closeSession
//                 && request != null
//                 && request.remaining() >= 4)
//         {
//             try {
//                 // make sure we don't mess with request itself
//                 ByteBuffer rbuf = request.asReadOnlyBuffer();
//                 rbuf.clear();
//                 int pathLen = rbuf.getInt();
//                 // sanity check
//                 if (pathLen >= 0
//                         && pathLen < 4096
//                         && rbuf.remaining() >= pathLen)
//                 {
//                     byte b[] = new byte[pathLen];
//                     rbuf.get(b);
//                     path = new String(b);
//                 }
//             } catch (Exception e) {
//                 // ignore - can't find the path, will output "n/a" instead
//             }
//         }
//         sb.append(" reqpath:").append(path);
//
//         return sb.toString();
//     }
//
//     /**
//      * 设置异常
//      *
//      * @param e 异常
//      */
//     public void setException(KeeperException e) {
//         this.e = e;
//     }
//
//     /**
//      * 获取异常
//      *
//      * @return 获取到的异常
//      */
//     public KeeperException getException() {
//         return e;
//     }
// }
