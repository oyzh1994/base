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
// import org.apache.zookeeper.jmx.ZKMBeanInfo;
//
// /**
//  * This class implements the data tree MBean.
//  */
// public class DataTreeBean implements DataTreeMXBean, ZKMBeanInfo {
//     DataTree dataTree;
//
//     /**
//      * 构造DataTreeBean实例
//      *
//      * @param dataTree 数据树
//      */
//     public DataTreeBean(DataTree dataTree){
//         this.dataTree = dataTree;
//     }
//
//     /**
//      * 获取节点数量
//      *
//      * @return 获取到的节点数量
//      */
//     public int getNodeCount() {
//         return dataTree.getNodeCount();
//     }
//
//     /**
//      * 获取approximate数据大小
//      *
//      * @return 处理结果
//      */
//     public long approximateDataSize() {
//         return dataTree.approximateDataSize();
//     }
//
//     /**
//      * 统计Ephemerals
//      *
//      * @return 处理结果
//      */
//     public int countEphemerals() {
//         return dataTree.getEphemeralsCount();
//     }
//
//     /**
//      * 获取Watch数量
//      *
//      * @return 获取到的Watch数量
//      */
//     public int getWatchCount() {
//         return dataTree.getWatchCount();
//     }
//
//     /**
//      * 获取名称
//      *
//      * @return 获取到的名称
//      */
//     public String getName() {
//         return "InMemoryDataTree";
//     }
//
//     /**
//      * 判断是否为Hidden
//      *
//      * @return 是否满足条件
//      */
//     public boolean isHidden() {
//         return false;
//     }
//
//     /**
//      * 获取LastZXID
//      *
//      * @return 获取到的LastZXID
//      */
//     public String getLastZxid() {
//         return "0x" + Long.toHexString(dataTree.lastProcessedZxid);
//     }
//
// }
