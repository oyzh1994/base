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
// import java.io.DataInput;
// import java.io.DataInputStream;
// import java.io.IOException;
// import java.io.InputStream;
//
// /**
//  *
//  */
// public class BinaryInputArchive implements InputArchive {
//     static public final String UNREASONBLE_LENGTH= "Unreasonable length = ";
//     private DataInput in;
//
//     /**
//      * 获取Archive
//      *
//      * @param strm strm
//      * @return 获取到的Archive
//      */
//     static public BinaryInputArchive getArchive(InputStream strm) {
//         return new BinaryInputArchive(new DataInputStream(strm));
//     }
//
//     static private class BinaryIndex implements Index {
//         private int nelems;
//         /**
//          * 构造BinaryIndex实例
//          *
//          * @param nelems nelems
//          */
//         BinaryIndex(int nelems) {
//             this.nelems = nelems;
//         }
//         /**
//          * 判断是否done
//          *
//          * @return 是否满足条件
//          */
//         public boolean done() {
//             return (nelems <= 0);
//         }
//         /**
//          * 执行incr处理
//          */
//         public void incr() {
//             nelems--;
//         }
//     }
//     /**
//      * Creates a new instance of BinaryInputArchive
//      *
//      * @param in 参数
//      */
//     public BinaryInputArchive(DataInput in) {
//         this.in = in;
//     }
//
//     /**
//      * 读取字节
//      *
//      * @param tag tag
//      * @return 处理结果
//      * @throws IOException 异常
//      */
//     public byte readByte(String tag) throws IOException {
//         return in.readByte();
//     }
//
//     /**
//      * 读取Bool
//      *
//      * @param tag tag
//      * @return 是否满足条件
//      * @throws IOException 异常
//      */
//     public boolean readBool(String tag) throws IOException {
//         return in.readBoolean();
//     }
//
//     /**
//      * 读取Int
//      *
//      * @param tag tag
//      * @return 处理结果
//      * @throws IOException 异常
//      */
//     public int readInt(String tag) throws IOException {
//         return in.readInt();
//     }
//
//     /**
//      * 读取Long
//      *
//      * @param tag tag
//      * @return 处理结果
//      * @throws IOException 异常
//      */
//     public long readLong(String tag) throws IOException {
//         return in.readLong();
//     }
//
//     /**
//      * 读取Float
//      *
//      * @param tag tag
//      * @return 处理结果
//      * @throws IOException 异常
//      */
//     public float readFloat(String tag) throws IOException {
//         return in.readFloat();
//     }
//
//     /**
//      * 读取Double
//      *
//      * @param tag tag
//      * @return 处理结果
//      * @throws IOException 异常
//      */
//     public double readDouble(String tag) throws IOException {
//         return in.readDouble();
//     }
//
//     /**
//      * 读取字符串
//      *
//      * @param tag tag
//      * @return 结果字符串
//      * @throws IOException 异常
//      */
//     public String readString(String tag) throws IOException {
//     	int len = in.readInt();
//     	if (len == -1) return null;
//         checkLength(len);
//     	byte b[] = new byte[len];
//     	in.readFully(b);
//     	return new String(b, "UTF8");
//     }
//
//     static public final int maxBuffer = Integer.getInteger("jute.maxbuffer", 0xfffff);
//
//     /**
//      * 读取缓冲区
//      *
//      * @param tag tag
//      * @return 结果集合
//      * @throws IOException 异常
//      */
//     public byte[] readBuffer(String tag) throws IOException {
//         int len = readInt(tag);
//         if (len == -1) return null;
//         checkLength(len);
//         byte[] arr = new byte[len];
//         in.readFully(arr);
//         return arr;
//     }
//
//     /**
//      * 读取记录
//      *
//      * @param r r
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void readRecord(Record r, String tag) throws IOException {
//         r.deserialize(this, tag);
//     }
//
//     /**
//      * 启动记录
//      *
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void startRecord(String tag) throws IOException {}
//
//     /**
//      * 执行end记录处理
//      *
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void endRecord(String tag) throws IOException {}
//
//     /**
//      * 启动Vector
//      *
//      * @param tag tag
//      * @return 处理结果
//      * @throws IOException 异常
//      */
//     public Index startVector(String tag) throws IOException {
//         int len = readInt(tag);
//         if (len == -1) {
//         	return null;
//         }
// 		return new BinaryIndex(len);
//     }
//
//     /**
//      * 执行endVector处理
//      *
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void endVector(String tag) throws IOException {}
//
//     /**
//      * 启动映射
//      *
//      * @param tag tag
//      * @return 处理结果
//      * @throws IOException 异常
//      */
//     public Index startMap(String tag) throws IOException {
//         return new BinaryIndex(readInt(tag));
//     }
//
//     /**
//      * 执行end映射处理
//      *
//      * @param tag tag
//      * @throws IOException 异常
//      */
//     public void endMap(String tag) throws IOException {}
//
//     // Since this is a rough sanity check, add some padding to maxBuffer to
//     // make up for extra fields, etc. (otherwise e.g. clients may be able to
//     // write buffers larger than we can read from disk!)
//     private void checkLength(int len) throws IOException {
//         if (len < 0 || len > maxBuffer + 1024) {
//             throw new IOException(UNREASONBLE_LENGTH + len);
//         }
//     }
// }
