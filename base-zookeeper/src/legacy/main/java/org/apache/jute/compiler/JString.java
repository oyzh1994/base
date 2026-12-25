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
// package org.apache.jute.compiler;
//
// /**
//  *
//  */
// public class JString extends JCompType {
//
//     /**
//      * Creates a new instance of JString
//      */
//     public JString() {
//         super("char *", " ::std::string", "string", "String", "String", "String", "string");
//     }
//
//     /**
//      * 获取Signature
//      *
//      * @return 获取到的Signature
//      */
//     public String getSignature() {
//         return "s";
//     }
//
//     /**
//      * 获取genJava读取包装器
//      *
//      * @param fname fname
//      * @param tag tag
//      * @param decl decl
//      * @return 结果字符串
//      */
//     public String genJavaReadWrapper(String fname, String tag, boolean decl) {
//         String ret = "";
//         if (decl) {
//             ret = "    String "+fname+";\n";
//         }
//         return ret + "        "+fname+"=a_.readString(\""+tag+"\");\n";
//     }
//
//     /**
//      * 获取genJava写入包装器
//      *
//      * @param fname fname
//      * @param tag tag
//      * @return 结果字符串
//      */
//     public String genJavaWriteWrapper(String fname, String tag) {
//         return "        a_.writeString("+fname+",\""+tag+"\");\n";
//     }
// }
