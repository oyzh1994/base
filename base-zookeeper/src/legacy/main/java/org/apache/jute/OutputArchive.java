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
// package org.apache.jute;
//
// import java.io.IOException;
// import java.util.List;
// import java.util.TreeMap;
//
// /**
//  * Interface that alll the serializers have to implement.
//  *
//  */
// public interface OutputArchive {
//     /**
//      * 写入字节
//      *
//      * @param b 参数
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void writeByte(byte b, String tag) throws IOException;
//     /**
//      * 写入Bool
//      *
//      * @param b 参数
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void writeBool(boolean b, String tag) throws IOException;
//     /**
//      * 写入Int
//      *
//      * @param i 参数
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void writeInt(int i, String tag) throws IOException;
//     /**
//      * 写入Long
//      *
//      * @param l l
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void writeLong(long l, String tag) throws IOException;
//     /**
//      * 写入Float
//      *
//      * @param f f
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void writeFloat(float f, String tag) throws IOException;
//     /**
//      * 写入Double
//      *
//      * @param d d
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void writeDouble(double d, String tag) throws IOException;
//     /**
//      * 写入字符串
//      *
//      * @param s 参数
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void writeString(String s, String tag) throws IOException;
//     /**
//      * 写入缓冲区
//      *
//      * @param buf buf
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void writeBuffer(byte buf[], String tag)
//         throws IOException;
//     /**
//      * 写入记录
//      *
//      * @param r r
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void writeRecord(Record r, String tag) throws IOException;
//     /**
//      * 启动记录
//      *
//      * @param r r
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void startRecord(Record r, String tag) throws IOException;
//     /**
//      * 执行end记录处理
//      *
//      * @param r r
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void endRecord(Record r, String tag) throws IOException;
//     /**
//      * 启动Vector
//      *
//      * @param v v
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void startVector(List<?> v, String tag) throws IOException;
//     /**
//      * 执行endVector处理
//      *
//      * @param v v
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void endVector(List<?> v, String tag) throws IOException;
//     /**
//      * 启动映射
//      *
//      * @param v v
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void startMap(TreeMap<?,?> v, String tag) throws IOException;
//     /**
//      * 执行end映射处理
//      *
//      * @param v v
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void endMap(TreeMap<?,?> v, String tag) throws IOException;
//
// }
