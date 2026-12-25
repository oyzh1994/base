// 已由官方 zookeeper 包提供，整段注释保留待清理（base-zookeeper 仅保留兼容层）
// /*
//  * Licensed to the Apache Software Foundation (ASF) under one or more
//  * contributor license agreements.  See the NOTICE file distributed with
//  * this work for additional information regarding copyright ownership.
//  * The ASF licenses this file to You under the Apache License, Version 2.0
//  * (the "License"); you may not use this file except in compliance with
//  * the License.  You may obtain a copy of the License at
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
// import org.apache.zookeeper.AsyncCallback.MultiCallback;
// import org.apache.zookeeper.data.ACL;
//
// import java.util.ArrayList;
// import java.util.List;
//
// /**
//  * Provides a builder style interface for doing multiple updates.  This is
//  * really just a thin layer on top of Zookeeper.multi().
//  *
//  * @since 3.4.0
//  *
//  */
// public class Transaction {
//     private ZooKeeper zk;
//     private List<Op> ops = new ArrayList<Op>();
//
//     /**
//      * 构造Transaction实例
//      *
//      * @param zk zk
//      */
//     protected Transaction(ZooKeeper zk) {
//         this.zk = zk;
//     }
//
//     /**
//      * 创建
//      *
//      * @param path 路径
//      * @param data 数据
//      * @param acl acl
//      * @param createMode 创建模式
//      * @return 处理结果
//      */
//     public Transaction create(final String path, byte data[], List<ACL> acl,
//                               CreateMode createMode) {
//         ops.add(Op.create(path, data, acl, createMode.toFlag()));
//         return this;
//     }
//
//     /**
//      * 删除
//      *
//      * @param path 路径
//      * @param version 版本
//      * @return 处理结果
//      */
//     public Transaction delete(final String path, int version) {
//         ops.add(Op.delete(path, version));
//         return this;
//     }
//
//     /**
//      * 检查
//      *
//      * @param path 路径
//      * @param version 版本
//      * @return 处理结果
//      */
//     public Transaction check(String path, int version) {
//         ops.add(Op.check(path, version));
//         return this;
//     }
//
//     /**
//      * 设置数据
//      *
//      * @param path 路径
//      * @param data 数据
//      * @param version 版本
//      * @return 处理结果
//      */
//     public Transaction setData(final String path, byte data[], int version) {
//         ops.add(Op.setData(path, data, version));
//         return this;
//     }
//
//     /**
//      * 获取commit
//      *
//      * @return 结果集合
//      * @throws InterruptedException 异常
//      * @throws KeeperException 异常
//      */
//     public List<OpResult> commit() throws InterruptedException, KeeperException {
//         return zk.multi(ops);
//     }
//
//     /**
//      * 执行commit处理
//      *
//      * @param cb cb
//      * @param ctx ctx
//      */
//     public void commit(MultiCallback cb, Object ctx) {
//         zk.multi(ops, cb, ctx);
//     }
// }
