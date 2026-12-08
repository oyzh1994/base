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
// package org.apache.zookeeper.server.util;
//
// public class ZxidUtils {
// 	/**
// 	 * 私有构造，禁止实例化
// 	 */
// 	private ZxidUtils() {
// 	}
//
// 	/**
// 	 * 从ZXID获取纪元
// 	 *
// 	 * @param zxid ZXID
// 	 * @return 获取到的纪元
// 	 */
// 	static public long getEpochFromZxid(long zxid) {
// 		return zxid >> 32L;
// 	}
// 	/**
// 	 * 从ZXID获取计数器
// 	 *
// 	 * @param zxid ZXID
// 	 * @return 获取到的计数器
// 	 */
// 	static public long getCounterFromZxid(long zxid) {
// 		return zxid & 0xffffffffL;
// 	}
// 	/**
// 	 * 构造ZXID
// 	 *
// 	 * @param epoch 纪元
// 	 * @param counter 计数器
// 	 * @return 处理结果
// 	 */
// 	static public long makeZxid(long epoch, long counter) {
// 		return (epoch << 32L) | (counter & 0xffffffffL);
// 	}
// 	/**
// 	 * 将ZXID转换为字符串
// 	 *
// 	 * @param zxid ZXID
// 	 * @return 结果字符串
// 	 */
// 	static public String zxidToString(long zxid) {
// 		return Long.toHexString(zxid);
// 	}
// }
