// 已由官方 zookeeper 包提供，整段注释保留待清理（base-zookeeper 仅保留兼容层）
// /**
//  * Licensed to the Apache Software Foundation (ASF) under one
//  * or more contributor license agreements.  See the NOTICE file
//  * distributed with this work for additional information
//  * regarding copyright ownership.  The ASF licenses this file
//  * to you under the Apache License, Version 2.0 (the
//  * "License"); you may not use this file except in compliance
//  * with the License.  You may obtain a copy of the License at
//  * <p>
//  * http://www.apache.org/licenses/LICENSE-2.0
//  * <p>
//  * Unless required by applicable law or agreed to in writing, software
//  * distributed under the License is distributed on an "AS IS" BASIS,
//  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
//  * See the License for the specific language governing permissions and
//  * limitations under the License.
//  */
//
// package org.apache.zookeeper.server;
//
//
// import cn.oyzh.common.log.JulLevel;
// import cn.oyzh.common.log.JulLog;
// import org.apache.zookeeper.server.quorum.QuorumPacket;
//
// import java.util.logging.Logger;
//
// /**
//  * This class encapsulates and centralizes tracing for the ZooKeeper server.
//  * Trace messages go to the log with TRACE level.
//  * <p>
//  * Log4j must be correctly configured to capture the TRACE messages.
//  */
// public class ZooTrace {
//     final static public long CLIENT_REQUEST_TRACE_MASK = 1 << 1;
//
//     final static public long CLIENT_DATA_PACKET_TRACE_MASK = 1 << 2;
//
//     final static public long CLIENT_PING_TRACE_MASK = 1 << 3;
//
//     final static public long SERVER_PACKET_TRACE_MASK = 1 << 4;
//
//     final static public long SESSION_TRACE_MASK = 1 << 5;
//
//     final static public long EVENT_DELIVERY_TRACE_MASK = 1 << 6;
//
//     final static public long SERVER_PING_TRACE_MASK = 1 << 7;
//
//     final static public long WARNING_TRACE_MASK = 1 << 8;
//
//     final static public long JMX_TRACE_MASK = 1 << 9;
//
//     private static long traceMask = CLIENT_REQUEST_TRACE_MASK
//             | SERVER_PACKET_TRACE_MASK | SESSION_TRACE_MASK
//             | WARNING_TRACE_MASK;
//
//     /**
//      * 获取文本跟踪信息级别
//      *
//      * @return 获取到的文本跟踪信息级别
//      */
//     public static synchronized long getTextTraceLevel() {
//         return traceMask;
//     }
//
//     /**
//      * 设置文本跟踪信息级别
//      *
//      * @param mask mask
//      */
//     public static synchronized void setTextTraceLevel(long mask) {
//         traceMask = mask;
//         JulLog.info("Set text trace mask to 0x" + Long.toHexString(mask));
//     }
//
//     /**
//      * 判断是否为跟踪信息Enabled
//      *
//      * @param log 日志
//      * @param mask mask
//      * @return 是否满足条件
//      */
//     public static synchronized boolean isTraceEnabled(Logger log, long mask) {
//         return log.isLoggable(JulLevel.TRACE.toLevel()) && (mask & traceMask) != 0;
//     }
//
//     /**
//      * 记录跟踪信息消息
//      *
//      * @param log 日志
//      * @param mask mask
//      * @param msg 消息
//      */
//     public static void logTraceMessage(Logger log, long mask, String msg) {
//         if (isTraceEnabled(log, mask)) {
//             log.log(JulLevel.TRACE.toLevel(), msg);
//         }
//     }
//
//     /**
//      * 记录Quorum数据包
//      *
//      * @param log 日志
//      * @param mask mask
//      * @param direction direction
//      * @param qp qp
//      */
//     static public void logQuorumPacket(Logger log, long mask,
//                                        char direction, QuorumPacket qp) {
//         return;
//
//         // if (isTraceEnabled(log, mask)) {
//         // logTraceMessage(LOG, mask, direction + " "
//         // + FollowerHandler.packetToString(qp));
//         // }
//     }
//
//     /**
//      * 记录请求
//      *
//      * @param log 日志
//      * @param mask mask
//      * @param rp rp
//      * @param request 请求
//      * @param header 头信息
//      */
//     static public void logRequest(Logger log, long mask,
//                                   char rp, Request request, String header) {
//         if (isTraceEnabled(log, mask)) {
//             log.log(JulLevel.TRACE.toLevel(), header + ":" + rp + request.toString());
//         }
//     }
// }
