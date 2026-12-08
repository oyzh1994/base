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
// public class JBuffer extends JCompType {
//
//     /**
//      * Creates a new instance of JBuffer
//      */
//     public JBuffer() {
//         super("struct buffer", " ::std::string", "byte[]", "byte[]", "Buffer", "byte[]", "byte[]");
//     }
//
//     /**
//      * 获取genCppGetSet
//      *
//      * @param fname fname
//      * @param fIdx fIdx
//      * @return 结果字符串
//      */
//     public String genCppGetSet(String fname, int fIdx) {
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
//      * 获取Signature
//      *
//      * @return 获取到的Signature
//      */
//     public String getSignature() {
//         return "B";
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
//             ret = "    byte[] "+fname+";\n";
//         }
//         return ret + "        "+fname+"=a_.readBuffer(\""+tag+"\");\n";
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
//         return "        a_.writeBuffer("+fname+",\""+tag+"\");\n";
//     }
//
//     /**
//      * 获取genJavaCompareTo
//      *
//      * @param fname fname
//      * @param other other
//      * @return 结果字符串
//      */
//     public String genJavaCompareTo(String fname, String other) {
//       StringBuilder sb = new StringBuilder();
//       sb.append("    {\n");
//       sb.append("      byte[] my = "+fname+";\n");
//       sb.append("      byte[] ur = "+other+";\n");
//       sb.append("      ret = org.apache.jute.Utils.compareBytes(my,0,my.length,ur,0,ur.length);\n");
//       sb.append("    }\n");
//       return sb.toString();
//     }
//
//     /**
//      * 获取genJavaCompareTo
//      *
//      * @param fname fname
//      * @return 结果字符串
//      */
//     public String genJavaCompareTo(String fname) {
//         return genJavaCompareTo(fname, "peer."+fname);
//     }
//     /**
//      * 将genJavaCompare转换为包装器
//      *
//      * @param fname fname
//      * @param other other
//      * @return 结果字符串
//      */
//     public String genJavaCompareToWrapper(String fname, String other) {
//       return "    "+genJavaCompareTo(fname, other);
//     }
//
//     /**
//      * 获取genJavaEquals
//      *
//      * @param fname fname
//      * @param peer peer
//      * @return 结果字符串
//      */
//     public String genJavaEquals(String fname, String peer) {
//         return "    ret = org.apache.jute.Utils.bufEquals("+fname+","+peer+");\n";
//     }
//
//     /**
//      * 获取genJavaHash代码
//      *
//      * @param fname fname
//      * @return 结果字符串
//      */
//     public String genJavaHashCode(String fname) {
//         return "    ret = java.util.Arrays.toString("+fname+").hashCode();\n";
//     }
//
//     /**
//      * 获取genJavaSlurp字节数组
//      *
//      * @param b 参数
//      * @param s 参数
//      * @param l l
//      * @return 结果字符串
//      */
//     public String genJavaSlurpBytes(String b, String s, String l) {
//       StringBuilder sb = new StringBuilder();
//       sb.append("        {\n");
//       sb.append("           int i = org.apache.jute.Utils.readVInt("+b+", "+s+");\n");
//       sb.append("           int z = WritableUtils.getVIntSize(i);\n");
//       sb.append("           "+s+" += z+i; "+l+" -= (z+i);\n");
//       sb.append("        }\n");
//       return sb.toString();
//     }
//
//     /**
//      * 获取genJavaCompare字节数组
//      *
//      * @return 结果字符串
//      */
//     public String genJavaCompareBytes() {
//       StringBuilder sb = new StringBuilder();
//       sb.append("        {\n");
//       sb.append("           int i1 = org.apache.jute.Utils.readVInt(b1, s1);\n");
//       sb.append("           int i2 = org.apache.jute.Utils.readVInt(b2, s2);\n");
//       sb.append("           int z1 = WritableUtils.getVIntSize(i1);\n");
//       sb.append("           int z2 = WritableUtils.getVIntSize(i2);\n");
//       sb.append("           s1+=z1; s2+=z2; l1-=z1; l2-=z2;\n");
//       sb.append("           int r1 = org.apache.jute.Utils.compareBytes(b1,s1,l1,b2,s2,l2);\n");
//       sb.append("           if (r1 != 0) { return (r1<0)?-1:0; }\n");
//       sb.append("           s1+=i1; s2+=i2; l1-=i1; l1-=i2;\n");
//       sb.append("        }\n");
//       return sb.toString();
//     }
// }
