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
// package org.apache.zookeeper.server.quorum;
//
// /**
//  * This class encapsulates the state comparison logic. Specifically,
//  * how two different states are compared.
//  */
// public class StateSummary {
// 	private long currentEpoch;
// 	private long lastZxid;
// 	/**
// 	 * 构造StateSummary实例
// 	 *
// 	 * @param currentEpoch 当前纪元
// 	 * @param lastZxid lastZXID
// 	 */
// 	public StateSummary(long currentEpoch, long lastZxid) {
// 		this.currentEpoch = currentEpoch;
// 		this.lastZxid = lastZxid;
// 	}
//
// 	/**
// 	 * 获取当前纪元
// 	 *
// 	 * @return 获取到的当前纪元
// 	 */
// 	public long getCurrentEpoch() {
// 		return currentEpoch;
// 	}
//
// 	/**
// 	 * 获取LastZXID
// 	 *
// 	 * @return 获取到的LastZXID
// 	 */
// 	public long getLastZxid() {
// 		return lastZxid;
// 	}
//
// 	/**
// 	 * 判断是否为MoreRecentThan
// 	 *
// 	 * @param ss ss
// 	 * @return 是否满足条件
// 	 */
// 	public boolean isMoreRecentThan(StateSummary ss) {
// 		return (currentEpoch > ss.currentEpoch) || (currentEpoch == ss.currentEpoch && lastZxid > ss.lastZxid);
// 	}
// 	@Override
// 	public boolean equals(Object obj) {
// 		if (!(obj instanceof StateSummary)) {
// 			return false;
// 		}
// 		StateSummary ss = (StateSummary)obj;
// 		return currentEpoch == ss.currentEpoch && lastZxid == ss.lastZxid;
// 	}
//
// 	@Override
// 	public int hashCode() {
// 		return (int)(currentEpoch ^ lastZxid);
// 	}
// }
