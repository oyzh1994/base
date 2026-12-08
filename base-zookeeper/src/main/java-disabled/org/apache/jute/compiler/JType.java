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
// import java.util.Locale;
//
// /**
//  * Abstract Base class for all types supported by Hadoop Record I/O.
//  * 
//  */
// abstract public class JType {
//
// 	private String mCName;
//     private String mCppName;
//     private String mCsharpName;
//     private String mJavaName;
//     protected String mMethodSuffix;
//     private String mWrapper;
//     private String mSharpWrapper;
//     private String mUnwrapMethod;
//
//     /**
//      * Creates a new instance of JType
//      *
//      * @param cname 参数
//      * @param cppname 参数
//      * @param csharpName csharp名称
//      * @param javaname 参数
//      * @param suffix 后缀
//      * @param wrapper 包装器
//      * @param csharpWrapper csharp包装器
//      * @param unwrap 参数
//      */
//     JType(String cname, String cppname, String csharpName, String javaname, String suffix, String wrapper, String csharpWrapper, String unwrap) {
//     	mCName = cname;
//         mCppName = cppname;
//         mCsharpName = "Id".equals(csharpName) ? "ZKId" : csharpName;
//         mJavaName = javaname;
//         mMethodSuffix = suffix;
//         mWrapper = wrapper;
//         mSharpWrapper = csharpWrapper;
//         mUnwrapMethod = unwrap;
//     }
//
//     /**
//      * 获取Signature
//      *
//      * @return 获取到的Signature
//      */
//     abstract String getSignature();
//
//     /**
//      * 获取genCppDecl
//      *
//      * @param fname fname
//      * @return 结果字符串
//      */
//     String genCppDecl(String fname) {
//         return "  "+mCppName+" m"+fname+";\n"; 
//     }
//
// 	/**
// 	 * 获取genCDecl
// 	 *
// 	 * @param name 名称
// 	 * @return 结果字符串
// 	 */
// 	String genCDecl(String name) {
// 		return "    " + mCName + " "+name+";\n"; 
// 	}
//
//     /**
//      * 获取genCsharpDecl
//      *
//      * @param name 名称
//      * @return 结果字符串
//      */
//     public String genCsharpDecl(String name) {
//         return "  private "+mCsharpName+" " +name+";\n";
//     }
//
//     /**
//      * 获取genJavaDecl
//      *
//      * @param fname fname
//      * @return 结果字符串
//      */
//     String genJavaDecl (String fname) {
//         return "  private "+mJavaName+" " +fname+";\n";
//     }
//
//     /**
//      * 获取genJavaConstructor参数
//      *
//      * @param fname fname
//      * @return 结果字符串
//      */
//     String genJavaConstructorParam (String fname) {
//         return "        "+mJavaName+" "+fname;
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
//         String getFunc = "  virtual "+mCppName+" get"+fname+"() const {\n";
//         getFunc += "    return m"+fname+";\n";
//         getFunc += "  }\n";
//         String setFunc = "  virtual void set"+fname+"("+mCppName+" m_) {\n";
//         setFunc += "    m"+fname+"=m_; bs_.set("+fIdx+");\n";
//         setFunc += "  }\n";
//         return getFunc+setFunc;
//     }
//
//     /**
//      * 获取genCsharpGetSet
//      *
//      * @param fname fname
//      * @param fIdx fIdx
//      * @return 结果字符串
//      */
//     String genCsharpGetSet(String fname, int fIdx) {
//         String getFunc = "  public " + getCsharpType() + " " + capitalize(fname) + " { get; set; } ";
//         return getFunc;
//     }
//
//     /**
//      * 获取capitalize
//      *
//      * @param s 参数
//      * @return 结果字符串
//      */
//     static String capitalize(String s) {
//         return s.substring(0,1).toUpperCase(Locale.ROOT)+s.substring(1);
//     }
//     /**
//      * 获取genJavaGetSet
//      *
//      * @param fname fname
//      * @param fIdx fIdx
//      * @return 结果字符串
//      */
//     String genJavaGetSet(String fname, int fIdx) {
//         String getFunc = "  public "+mJavaName+" get"+capitalize(fname)+"() {\n";
//         getFunc += "    return "+fname+";\n";
//         getFunc += "  }\n";
//         String setFunc = "  public void set"+capitalize(fname)+"("+mJavaName+" m_) {\n";
//         setFunc += "    " + fname+"=m_;\n";
//         setFunc += "  }\n";
//         return getFunc+setFunc;
//     }
//
//     /**
//      * 获取C类型
//      *
//      * @return 获取到的C类型
//      */
//     String getCType() {
//     	return mCName;
//     }
//     /**
//      * 获取Cpp类型
//      *
//      * @return 获取到的Cpp类型
//      */
//     String getCppType() {
//         return mCppName;
//     }
//
//     /**
//      * 获取Csharp类型
//      *
//      * @return 获取到的Csharp类型
//      */
//     String getCsharpType() {
//         return mCsharpName;
//     }
//
//     /**
//      * 获取Java类型
//      *
//      * @return 获取到的Java类型
//      */
//     String getJavaType() {
//         return mJavaName;
//     }
//
//     /**
//      * 获取Java包装器类型
//      *
//      * @return 获取到的Java包装器类型
//      */
//     String getJavaWrapperType() {
//         return mWrapper;
//     }
//
//     /**
//      * 获取Csharp包装器类型
//      *
//      * @return 获取到的Csharp包装器类型
//      */
//     String getCsharpWrapperType() {
//         return mSharpWrapper;
//     }
//
//     /**
//      * 获取方法后缀
//      *
//      * @return 获取到的方法后缀
//      */
//     String getMethodSuffix() {
//         return mMethodSuffix;
//     }
//
//     /**
//      * 获取genJava写入方法
//      *
//      * @param fname fname
//      * @param tag tag
//      * @return 结果字符串
//      */
//     String genJavaWriteMethod(String fname, String tag) {
//         return "    a_.write"+mMethodSuffix+"("+fname+",\""+tag+"\");\n";
//     }
//
//     /**
//      * 获取genJava读取方法
//      *
//      * @param fname fname
//      * @param tag tag
//      * @return 结果字符串
//      */
//     String genJavaReadMethod(String fname, String tag) {
//         return "    "+fname+"=a_.read"+mMethodSuffix+"(\""+tag+"\");\n";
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
//     String genJavaReadWrapper(String fname, String tag, boolean decl) {
//         String ret = "";
//         if (decl) {
//             ret = "    "+mWrapper+" "+fname+";\n";
//         }
//         return ret + "    "+fname+"=new "+mWrapper+"(a_.read"+mMethodSuffix+"(\""+tag+"\"));\n";
//     }
//
//     /**
//      * 获取genJava写入包装器
//      *
//      * @param fname fname
//      * @param tag tag
//      * @return 结果字符串
//      */
//     String genJavaWriteWrapper(String fname, String tag) {
//         return "        a_.write"+mMethodSuffix+"("+fname+"."+mUnwrapMethod+"(),\""+tag+"\");\n";
//     }
//
//     /**
//      * 获取genJavaCompareTo
//      *
//      * @param fname fname
//      * @return 结果字符串
//      */
//     String genJavaCompareTo(String fname) {
//         return "    ret = ("+fname+" == peer."+fname+")? 0 :(("+fname+"<peer."+fname+")?-1:1);\n";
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
//         return "    ret = ("+fname+"=="+peer+");\n";
//     }
//
//     /**
//      * 获取genJavaHash代码
//      *
//      * @param fname fname
//      * @return 结果字符串
//      */
//     String genJavaHashCode(String fname) {
//         return "    ret = (int)"+fname+";\n";
//     }
//
//     /**
//      * 获取genJavaConstructorSet
//      *
//      * @param fname fname
//      * @param name 名称
//      * @return 结果字符串
//      */
//     String genJavaConstructorSet(String fname, String name) {
//         return "    this."+fname+"="+name+";\n";
//     }
//
//     /**
//      * 获取genCsharp写入方法
//      *
//      * @param fname fname
//      * @param tag tag
//      * @return 结果字符串
//      */
//     String genCsharpWriteMethod(String fname, String tag) {
//         return "    a_.Write"+mMethodSuffix+"("+capitalize(fname)+",\""+tag+"\");\n";
//     }
//
//     /**
//      * 获取genCsharp读取方法
//      *
//      * @param fname fname
//      * @param tag tag
//      * @return 结果字符串
//      */
//     String genCsharpReadMethod(String fname, String tag) {
//         return "    "+capitalize(fname)+"=a_.Read"+mMethodSuffix+"(\""+tag+"\");\n";
//     }
//
//     /**
//      * 获取genCsharp读取包装器
//      *
//      * @param fname fname
//      * @param tag tag
//      * @param decl decl
//      * @return 结果字符串
//      */
//     String genCsharpReadWrapper(String fname, String tag, boolean decl) {
//         String ret = "";
//         if (decl) {
//             ret = "    "+mWrapper+" "+fname+";\n";
//         }
//         return ret + "    "+fname+"=a_.Read"+mMethodSuffix+"(\""+tag+"\");\n";
//     }
//
//     /**
//      * 获取genCsharp写入包装器
//      *
//      * @param fname fname
//      * @param tag tag
//      * @return 结果字符串
//      */
//     String genCsharpWriteWrapper(String fname, String tag) {
//         if (mUnwrapMethod == null) return "        a_.Write"+mMethodSuffix+"("+fname+","+tag+");\n";
//         return "        a_.Write"+mMethodSuffix+"("+fname+"."+mUnwrapMethod+"(),\""+tag+"\");\n";
//     }
//
//     /**
//      * 获取genCsharpCompareTo
//      *
//      * @param name 名称
//      * @return 结果字符串
//      */
//     String genCsharpCompareTo(String name) {
//         return "    ret = ("+capitalize(name)+" == peer."+capitalize(name)+")? 0 :(("+capitalize(name)+"<peer."+capitalize(name)+")?-1:1);\n";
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
//         return "    ret = ("+capitalize(name)+"=="+peerSplit[0] + "." + capitalize(peerSplit[1]) + ");\n";
//     }
//
//     /**
//      * 获取genCsharpHash代码
//      *
//      * @param fname fname
//      * @return 结果字符串
//      */
//     String genCsharpHashCode(String fname) {
//         return "    ret = (int)"+capitalize(fname)+";\n";
//     }
//
//     /**
//      * 获取genCsharpConstructorSet
//      *
//      * @param mName m名称
//      * @param fname fname
//      * @return 结果字符串
//      */
//     String genCsharpConstructorSet(String mName, String fname) {
//         return capitalize(fname)+"="+mName+";\n";
//     }
//
//     /**
//      * 获取genCsharpConstructor参数
//      *
//      * @param fname fname
//      * @return 结果字符串
//      */
//     public String genCsharpConstructorParam(String fname) {
//         return "  "+mCsharpName+" " +fname+"\n";
//     }
// }
