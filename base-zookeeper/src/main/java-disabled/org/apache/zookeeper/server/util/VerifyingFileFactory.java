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
// package org.apache.zookeeper.server.util;
//
//
// import cn.oyzh.common.log.JulLevel;
//
// import java.io.File;
// import java.util.logging.Logger;
//
// public final class VerifyingFileFactory {
//
//     private final boolean warnForRelativePath;
//     private final boolean failForNonExistingPath;
//     private final Logger log;
//
//     /**
//      * 构造VerifyingFileFactory实例
//      *
//      * @param builder 构建器
//      */
//     public VerifyingFileFactory(Builder builder) {
//         warnForRelativePath = builder.warnForRelativePathOption;
//         failForNonExistingPath = builder.failForNonExistingPathOption;
//         log = builder.log;
//         assert (log != null);
//     }
//
//     /**
//      * 创建
//      *
//      * @param path 路径
//      * @return 处理结果
//      */
//     public File create(String path) {
//         File file = new File(path);
//         return validate(file);
//     }
//
//     /**
//      * 校验
//      *
//      * @param file 文件
//      * @return 处理结果
//      */
//     public File validate(File file) {
//         if (warnForRelativePath) doWarnForRelativePath(file);
//         if (failForNonExistingPath) doFailForNonExistingPath(file);
//         return file;
//     }
//
//     /**
//      * 执行FailForNonExisting路径
//      *
//      * @param file 文件
//      */
//     private void doFailForNonExistingPath(File file) {
//         if (!file.exists()) {
//             throw new IllegalArgumentException(file.toString()
//                     + " file is missing");
//         }
//     }
//
//     /**
//      * 执行警告ForRelative路径
//      *
//      * @param file 文件
//      */
//     private void doWarnForRelativePath(File file) {
//         if (file.isAbsolute()) return;
//         if (file.getPath().substring(0, 2).equals("." + File.separator)) return;
//         log.log(JulLevel.WARN.toLevel(), file.getPath() + " is relative. Prepend ."
//                 + File.separator + " to indicate that you're sure!");
//     }
//
//     public static class Builder {
//         private boolean warnForRelativePathOption = false;
//         private boolean failForNonExistingPathOption = false;
//         private final Logger log;
//
//         /**
//          * 构造Builder实例
//          *
//          * @param log 日志
//          */
//         public Builder(Logger log) {
//             this.log = log;
//         }
//
//         /**
//          * 警告ForRelative路径
//          *
//          * @return 处理结果
//          */
//         public Builder warnForRelativePath() {
//             warnForRelativePathOption = true;
//             return this;
//         }
//
//         /**
//          * 获取failForNonExisting路径
//          *
//          * @return 处理结果
//          */
//         public Builder failForNonExistingPath() {
//             failForNonExistingPathOption = true;
//             return this;
//         }
//
//         /**
//          * 构建
//          *
//          * @return 处理结果
//          */
//         public VerifyingFileFactory build() {
//             return new VerifyingFileFactory(this);
//         }
//     }
// }
