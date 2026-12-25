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
// package org.apache.zookeeper;
//
// import cn.oyzh.common.log.JulLog;
// import org.apache.jute.BinaryInputArchive;
// import org.apache.zookeeper.ClientCnxn.Packet;
// import org.apache.zookeeper.client.ZKClientConfig;
// import org.apache.zookeeper.common.Time;
// import org.apache.zookeeper.common.ZKConfig;
// import org.apache.zookeeper.proto.ConnectResponse;
// import org.apache.zookeeper.server.ByteBufferInputStream;
//
// import java.io.IOException;
// import java.net.InetSocketAddress;
// import java.net.SocketAddress;
// import java.nio.ByteBuffer;
// import java.util.List;
// import java.util.concurrent.LinkedBlockingDeque;
//
// /**
//  * A ClientCnxnSocket does the lower level communication with a socket
//  * implementation.
//  *
//  * This code has been moved out of ClientCnxn so that a Netty implementation can
//  * be provided as an alternative to the NIO socket code.
//  *
//  */
// public abstract class ClientCnxnSocket {
//
//     protected boolean initialized;
//
//     /**
//      * This buffer is only used to read the length of the incoming message.
//      */
//     protected final ByteBuffer lenBuffer = ByteBuffer.allocateDirect(4);
//
//     /**
//      * After the length is read, a new incomingBuffer is allocated in
//      * readLength() to receive the full message.
//      */
//     protected ByteBuffer incomingBuffer = lenBuffer;
//     protected long sentCount = 0;
//     protected long recvCount = 0;
//     protected long lastHeard;
//     protected long lastSend;
//     protected long now;
//     protected ClientCnxn.SendThread sendThread;
//     protected LinkedBlockingDeque<Packet> outgoingQueue;
//     protected ZKClientConfig clientConfig;
//     private int packetLen = ZKClientConfig.CLIENT_MAX_PACKET_LENGTH_DEFAULT;
//
//     /**
//      * The sessionId is only available here for Log and Exception messages.
//      * Otherwise the socket doesn't need to know it.
//      */
//     protected long sessionId;
//
//     /**
//      * 执行introduce处理
//      *
//      * @param sendThread send线程
//      * @param sessionId 会话标识
//      * @param outgoingQueue outgoing队列
//      */
//     void introduce(ClientCnxn.SendThread sendThread, long sessionId,
//                    LinkedBlockingDeque<Packet> outgoingQueue) {
//         this.sendThread = sendThread;
//         this.sessionId = sessionId;
//         this.outgoingQueue = outgoingQueue;
//     }
//
//     /**
//      * 更新Now
//      */
//     void updateNow() {
//         now = Time.currentElapsedTime();
//     }
//
//     /**
//      * 获取IdleRecv
//      *
//      * @return 获取到的IdleRecv
//      */
//     int getIdleRecv() {
//         return (int) (now - lastHeard);
//     }
//
//     /**
//      * 获取IdleSend
//      *
//      * @return 获取到的IdleSend
//      */
//     int getIdleSend() {
//         return (int) (now - lastSend);
//     }
//
//     /**
//      * 获取Sent数量
//      *
//      * @return 获取到的Sent数量
//      */
//     long getSentCount() {
//         return sentCount;
//     }
//
//     /**
//      * 获取Recv数量
//      *
//      * @return 获取到的Recv数量
//      */
//     long getRecvCount() {
//         return recvCount;
//     }
//
//     /**
//      * 更新LastHeard
//      */
//     void updateLastHeard() {
//         this.lastHeard = now;
//     }
//
//     /**
//      * 更新LastSend
//      */
//     void updateLastSend() {
//         this.lastSend = now;
//     }
//
//     /**
//      * 更新LastSendHeard
//      */
//     void updateLastSendAndHeard() {
//         this.lastSend = now;
//         this.lastHeard = now;
//     }
//
//     /**
//      * 读取长度
//      *
//      * @throws IOException 异常
//      */
//     protected void readLength() throws IOException {
//         int len = incomingBuffer.getInt();
//         if (len < 0 || len >= packetLen) {
//             throw new IOException("Packet len" + len + " is out of range!");
//         }
//         incomingBuffer = ByteBuffer.allocate(len);
//     }
//
//     /**
//      * 读取Connect结果
//      *
//      * @throws IOException 异常
//      */
//     void readConnectResult() throws IOException {
//         if (JulLog.isTraceEnabled()) {
//             StringBuilder buf = new StringBuilder("0x[");
//             for (byte b : incomingBuffer.array()) {
//                 buf.append(Integer.toHexString(b) + ",");
//             }
//             buf.append("]");
//             JulLog.trace("readConnectResult " + incomingBuffer.remaining() + " "
//                     + buf.toString());
//         }
//         ByteBufferInputStream bbis = new ByteBufferInputStream(incomingBuffer);
//         BinaryInputArchive bbia = BinaryInputArchive.getArchive(bbis);
//         ConnectResponse conRsp = new ConnectResponse();
//         conRsp.deserialize(bbia, "connect");
//
//         // read "is read-only" flag
//         boolean isRO = false;
//         try {
//             isRO = bbia.readBool("readOnly");
//         } catch (IOException e) {
//             // this is ok -- just a packet from an old server which
//             // doesn't contain readOnly field
//             JulLog.warn("Connected to an old server; r-o mode will be unavailable");
//         }
//
//         this.sessionId = conRsp.getSessionId();
//         sendThread.onConnected(conRsp.getTimeOut(), this.sessionId,
//                 conRsp.getPasswd(), isRO);
//     }
//
//     /**
//      * 判断是否为Connected
//      *
//      * @return 是否满足条件
//      */
//     abstract boolean isConnected();
//
//     /**
//      * 连接
//      *
//      * @param addr addr
//      * @throws IOException 异常
//      */
//     abstract void connect(InetSocketAddress addr) throws IOException;
//
//     /**
//      * Returns the address to which the socket is connected.
//      */
//     abstract SocketAddress getRemoteSocketAddress();
//
//     /**
//      * Returns the address to which the socket is bound.
//      */
//     abstract SocketAddress getLocalSocketAddress();
//
//     /**
//      * Clean up resources for a fresh new socket.
//      * It's called before reconnect or close.
//      */
//     abstract void cleanup();
//
//     /**
//      * new packets are added to outgoingQueue.
//      */
//     abstract void packetAdded();
//
//     /**
//      * connState is marked CLOSED and notify ClientCnxnSocket to react.
//      */
//     abstract void onClosing();
//
//     /**
//      * Sasl completes. Allows non-priming packgets to be sent.
//      * Note that this method will only be called if Sasl starts and completes.
//      */
//     abstract void saslCompleted();
//
//     /**
//      * being called after ClientCnxn finish PrimeConnection
//      */
//     abstract void connectionPrimed();
//
//     /**
//      * Do transportation work:
//      * - read packets into incomingBuffer.
//      * - write outgoing queue packets.
//      * - update relevant timestamp.
//      *
//      * @param waitTimeOut timeout in blocking wait. Unit in MilliSecond.
//      * @param pendingQueue These are the packets that have been sent and
//      *                     are waiting for a response.
//      * @param cnxn 连接
//      * @throws IOException
//      * @throws InterruptedException
//      */
//     abstract void doTransport(int waitTimeOut, List<Packet> pendingQueue,
//             ClientCnxn cnxn)
//             throws IOException, InterruptedException;
//
//     /**
//      * Close the socket.
//      */
//     abstract void testableCloseSocket() throws IOException;
//
//     /**
//      * Close this client.
//      */
//     abstract void close();
//
//     /**
//      * Send Sasl packets directly.
//      * The Sasl process will send the first (requestHeader == null) packet,
//      * and then block the doTransport write,
//      * finally unblock it when finished.
//      *
//      * @param p 参数
//      */
//     abstract void sendPacket(Packet p) throws IOException;
//
//     /**
//      * 初始化Properties
//      */
//     protected void initProperties() {
//         packetLen = Integer.getInteger(
//                 clientConfig.getProperty(ZKConfig.JUTE_MAXBUFFER),
//                 ZKClientConfig.CLIENT_MAX_PACKET_LENGTH_DEFAULT);
//         if (JulLog.isDebugEnabled()) {
//             JulLog.debug("{} is {}", ZKConfig.JUTE_MAXBUFFER, packetLen);
//         }
//     }
//
//
// }
