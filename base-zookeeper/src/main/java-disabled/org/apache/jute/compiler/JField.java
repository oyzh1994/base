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
// public class JField {
//     private JType mType;
//     private String mName;
//     /**
//      * Creates a new instance of JField
//      *
//      * @param type 类型
//      * @param name 名称
//      */
//     public JField(JType type, String name) {
//         mType = type;
//         mName = name;
//     }
//
//     /**
//      * 获取Signature
//      *
//      * @return 获取到的Signature
//      */
//     public String getSignature() {
//         return mType.getSignature();
//     }
//
//     /**
//      * 获取genCppDecl
//      *
//      * @return 结果字符串
//      */
//     public String genCppDecl() {
//         return mType.genCppDecl(mName);
//     }
//
// 	/**
// 	 * 获取genCDecl
// 	 *
// 	 * @return 结果字符串
// 	 */
// 	public String genCDecl() {
// 		return mType.genCDecl(mName);
// 	}
//
//     /**
//      * 获取genCsharpDecl
//      *
//      * @return 结果字符串
//      */
//     public String genCsharpDecl() {
//         return mType.genCsharpDecl(mName);
//     }
//
//     /**
//      * 获取genCsharpConstructor参数
//      *
//      * @param fname fname
//      * @return 结果字符串
//      */
//     public String genCsharpConstructorParam(String fname) {
//         return mType.genCsharpConstructorParam(fname);
//     }
//
//     /**
//      * 获取genJavaDecl
//      *
//      * @return 结果字符串
//      */
//     public String genJavaDecl() {
//         return mType.genJavaDecl(mName);
//     }
//
//     /**
//      * 获取genJavaConstructor参数
//      *
//      * @param fname fname
//      * @return 结果字符串
//      */
//     public String genJavaConstructorParam(String fname) {
//         return mType.genJavaConstructorParam(fname);
//     }
//
//     /**
//      * 获取名称
//      *
//      * @return 获取到的名称
//      */
//     public String getName() {
//         return mName;
//     }
//
//     /**
//      * 获取Csharp名称
//      *
//      * @return 获取到的Csharp名称
//      */
//     public String getCsharpName() {
//         return "Id".equals(mName) ? "ZKId" : mName;
//     }
//
//     /**
//      * 获取Tag
//      *
//      * @return 获取到的Tag
//      */
//     public String getTag() {
//         return mName;
//     }
//
//     /**
//      * 获取类型
//      *
//      * @return 获取到的类型
//      */
//     public JType getType() {
//         return mType;
//     }
//
//     /**
//      * 获取genCppGetSet
//      *
//      * @param fIdx fIdx
//      * @return 结果字符串
//      */
//     public String genCppGetSet(int fIdx) {
//         return mType.genCppGetSet(mName, fIdx);
//     }
//
//     /**
//      * 获取genCsharpConstructorSet
//      *
//      * @param fname fname
//      * @return 结果字符串
//      */
//     public String genCsharpConstructorSet(String fname) {
//         return mType.genCsharpConstructorSet(mName, fname);
//     }
//
//     /**
//      * 获取genCsharpGetSet
//      *
//      * @param fIdx fIdx
//      * @return 结果字符串
//      */
//     public String genCsharpGetSet(int fIdx) {
//         return mType.genCsharpGetSet(getCsharpName(), fIdx);
//     }
//
//     /**
//      * 获取genCsharp写入方法名称
//      *
//      * @return 结果字符串
//      */
//     public String genCsharpWriteMethodName() {
//         return mType.genCsharpWriteMethod(getCsharpName(), getTag());
//     }
//
//     /**
//      * 获取genCsharp读取方法名称
//      *
//      * @return 结果字符串
//      */
//     public String genCsharpReadMethodName() {
//         return mType.genCsharpReadMethod(getCsharpName(), getTag());
//     }
//
//     /**
//      * 获取genCsharpCompareTo
//      *
//      * @return 结果字符串
//      */
//     public String genCsharpCompareTo() {
//         return mType.genCsharpCompareTo(getCsharpName());
//     }
//
//     /**
//      * 获取genCsharpEquals
//      *
//      * @return 结果字符串
//      */
//     public String genCsharpEquals() {
//         return mType.genCsharpEquals(getCsharpName(), "peer."+getCsharpName());
//     }
//
//     /**
//      * 获取genCsharpHash代码
//      *
//      * @return 结果字符串
//      */
//     public String genCsharpHashCode() {
//         return mType.genCsharpHashCode(getCsharpName());
//     }
//
//
//     /**
//      * 获取genJavaGetSet
//      *
//      * @param fIdx fIdx
//      * @return 结果字符串
//      */
//     public String genJavaGetSet(int fIdx) {
//         return mType.genJavaGetSet(mName, fIdx);
//     }
//
//     /**
//      * 获取genJava写入方法名称
//      *
//      * @return 结果字符串
//      */
//     public String genJavaWriteMethodName() {
//         return mType.genJavaWriteMethod(getName(), getTag());
//     }
//
//     /**
//      * 获取genJava读取方法名称
//      *
//      * @return 结果字符串
//      */
//     public String genJavaReadMethodName() {
//         return mType.genJavaReadMethod(getName(), getTag());
//     }
//
//     /**
//      * 获取genJavaCompareTo
//      *
//      * @return 结果字符串
//      */
//     public String genJavaCompareTo() {
//         return mType.genJavaCompareTo(getName());
//     }
//
//     /**
//      * 获取genJavaEquals
//      *
//      * @return 结果字符串
//      */
//     public String genJavaEquals() {
//         return mType.genJavaEquals(getName(), "peer."+getName());
//     }
//
//     /**
//      * 获取genJavaHash代码
//      *
//      * @return 结果字符串
//      */
//     public String genJavaHashCode() {
//         return mType.genJavaHashCode(getName());
//     }
//
//     /**
//      * 获取genJavaConstructorSet
//      *
//      * @param fname fname
//      * @return 结果字符串
//      */
//     public String genJavaConstructorSet(String fname) {
//         return mType.genJavaConstructorSet(mName, fname);
//     }
//
// }
