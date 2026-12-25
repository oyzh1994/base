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
//  * Abstract base class for all the "compound" types such as ustring,
//  * buffer, vector, map, and record.
//  */
// abstract class JCompType extends JType {
//
//     /**
//      * Creates a new instance of JCompType
//      *
//      * @param cType c类型
//      * @param cppType cpp类型
//      * @param csharpType csharp类型
//      * @param javaType java类型
//      * @param suffix 后缀
//      * @param wrapper 包装器
//      * @param csharpWrapper csharp包装器
//      */
//     JCompType(String cType, String cppType, String csharpType, String javaType, String suffix, String wrapper, String csharpWrapper) {
//         super(cType, cppType, csharpType, javaType, suffix, wrapper, csharpWrapper, null);
//     }
//
//     /**
//      * 获取genCppGetSet
//      *
//      * @param fname fname
//      * @param fIdx fIdx
//      * @return 结果字符串
//      */
//     String genCppGetSet(String fname, int fIdx) {
//         String cgetFunc = "  virtual const "+getCppType()+"& get"+fname+"() const {\n";
//         cgetFunc += "    return m"+fname+";\n";
//         cgetFunc += "  }\n";
//         String getFunc = "  virtual "+getCppType()+"& get"+fname+"() {\n";
//         getFunc += "    bs_.set("+fIdx+");return m"+fname+";\n";
//         getFunc += "  }\n";
//         return cgetFunc + getFunc;
//     }
//
//     /**
//      * 获取genJavaCompareTo
//      *
//      * @param fname fname
//      * @return 结果字符串
//      */
//     String genJavaCompareTo(String fname) {
//         return "    ret = "+fname+".compareTo(peer."+fname+");\n";
//     }
//
//     /**
//      * 获取genJavaEquals
//      *
//      * @param fname fname
//      * @param peer peer
//      * @return 结果字符串
//      */
//     String genJavaEquals(String fname, String peer) {
//         return "    ret = "+fname+".equals("+peer+");\n";
//     }
//
//     /**
//      * 获取genJavaHash代码
//      *
//      * @param fname fname
//      * @return 结果字符串
//      */
//     String genJavaHashCode(String fname) {
//         return "    ret = "+fname+".hashCode();\n";
//     }
//
//     /**
//      * 获取genCsharpHash代码
//      *
//      * @param fname fname
//      * @return 结果字符串
//      */
//     String genCsharpHashCode(String fname) {
//         return "    ret = "+capitalize(fname)+".GetHashCode();\n";
//     }
//
//     /**
//      * 获取genCsharpEquals
//      *
//      * @param name 名称
//      * @param peer peer
//      * @return 结果字符串
//      */
//     String genCsharpEquals(String name, String peer) {
//         String[] peerSplit = peer.split("\\.");
//         return "    ret = "+capitalize(name)+".Equals("+peerSplit[0] + "." + capitalize(peerSplit[1]) + ");\n";
//     }
//
//     /**
//      * 获取genCsharpCompareTo
//      *
//      * @param name 名称
//      * @return 结果字符串
//      */
//     String genCsharpCompareTo(String name) {
//         return "    ret = "+capitalize(name)+".CompareTo(peer."+capitalize(name)+");\n";
//     }
// }
