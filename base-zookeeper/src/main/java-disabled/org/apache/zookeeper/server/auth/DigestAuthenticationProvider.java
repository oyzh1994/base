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
// package org.apache.zookeeper.server.auth;
//
// import cn.oyzh.common.log.JulLog;
// import org.apache.zookeeper.KeeperException;
// import org.apache.zookeeper.data.Id;
// import org.apache.zookeeper.server.ServerCnxn;
//
// import java.security.MessageDigest;
// import java.security.NoSuchAlgorithmException;
//
// public class DigestAuthenticationProvider implements AuthenticationProvider {
//
//     /** specify a command line property with key of
//      * "zookeeper.DigestAuthenticationProvider.superDigest"
//      * and value of "super:<base64encoded(SHA1(password))>" to enable
//      * super user access (i.e. acls disabled)
//      */
//     private final static String superDigest = System.getProperty(
//         "zookeeper.DigestAuthenticationProvider.superDigest");
//
//     /**
//      * 获取Scheme
//      *
//      * @return 获取到的Scheme
//      */
//     public String getScheme() {
//         return "digest";
//     }
//
//     /**
//      * 获取base64Encode
//      *
//      * @param b 参数
//      * @return 结果字符串
//      */
//     static final private String base64Encode(byte b[]) {
//         StringBuilder sb = new StringBuilder();
//         for (int i = 0; i < b.length;) {
//             int pad = 0;
//             int v = (b[i++] & 0xff) << 16;
//             if (i < b.length) {
//                 v |= (b[i++] & 0xff) << 8;
//             } else {
//                 pad++;
//             }
//             if (i < b.length) {
//                 v |= (b[i++] & 0xff);
//             } else {
//                 pad++;
//             }
//             sb.append(encode(v >> 18));
//             sb.append(encode(v >> 12));
//             if (pad < 2) {
//                 sb.append(encode(v >> 6));
//             } else {
//                 sb.append('=');
//             }
//             if (pad < 1) {
//                 sb.append(encode(v));
//             } else {
//                 sb.append('=');
//             }
//         }
//         return sb.toString();
//     }
//
//     /**
//      * 编码
//      *
//      * @param i 参数
//      * @return 处理结果
//      */
//     static final private char encode(int i) {
//         i &= 0x3f;
//         if (i < 26) {
//             return (char) ('A' + i);
//         }
//         if (i < 52) {
//             return (char) ('a' + i - 26);
//         }
//         if (i < 62) {
//             return (char) ('0' + i - 52);
//         }
//         return i == 62 ? '+' : '/';
//     }
//
//     /**
//      * 获取generateDigest
//      *
//      * @param idPassword 标识密码
//      * @return 结果字符串
//      * @throws NoSuchAlgorithmException 异常
//      */
//     static public String generateDigest(String idPassword)
//             throws NoSuchAlgorithmException {
//         String parts[] = idPassword.split(":", 2);
//         byte digest[] = MessageDigest.getInstance("SHA1").digest(
//                 idPassword.getBytes());
//         return parts[0] + ":" + base64Encode(digest);
//     }
//
//     /**
//      * 处理Authentication
//      *
//      * @param cnxn 连接
//      * @param authData auth数据
//      * @return 处理结果
//      */
//     public KeeperException.Code
//         handleAuthentication(ServerCnxn cnxn, byte[] authData)
//     {
//         String id = new String(authData);
//         try {
//             String digest = generateDigest(id);
//             if (digest.equals(superDigest)) {
//                 cnxn.addAuthInfo(new Id("super", ""));
//             }
//             cnxn.addAuthInfo(new Id(getScheme(), digest));
//             return KeeperException.Code.OK;
//         } catch (NoSuchAlgorithmException e) {
//             JulLog.error("Missing algorithm",e);
//         }
//         return KeeperException.Code.AUTHFAILED;
//     }
//
//     /**
//      * 判断是否为Authenticated
//      *
//      * @return 是否满足条件
//      */
//     public boolean isAuthenticated() {
//         return true;
//     }
//
//     /**
//      * 判断是否为Valid
//      *
//      * @param id 标识
//      * @return 是否满足条件
//      */
//     public boolean isValid(String id) {
//         String parts[] = id.split(":");
//         return parts.length == 2;
//     }
//
//     /**
//      * 判断是否matches
//      *
//      * @param id 标识
//      * @param aclExpr aclExpr
//      * @return 是否满足条件
//      */
//     public boolean matches(String id, String aclExpr) {
//         return id.equals(aclExpr);
//     }
//
//     /** Call with a single argument of user:pass to generate authdata.
//      * Authdata output can be used when setting superDigest for example.
//      *
//      * @param args single argument of user:pass
//      * @throws NoSuchAlgorithmException
//      */
//     public static void main(String args[]) throws NoSuchAlgorithmException {
//         for (int i = 0; i < args.length; i++) {
//             System.out.println(args[i] + "->" + generateDigest(args[i]));
//         }
//     }
// }
