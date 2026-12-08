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
// import org.apache.zookeeper.KeeperException;
// import org.apache.zookeeper.server.ServerCnxn;
//
// public class SASLAuthenticationProvider implements AuthenticationProvider {
//
//     /**
//      * 获取Scheme
//      *
//      * @return 获取到的Scheme
//      */
//     public String getScheme() {
//         return "sasl";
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
//         // Should never call this: SASL authentication is negotiated at session initiation.
//         // TODO: consider substituting current implementation of direct ClientCnxn manipulation with
//         // a call to this method (SASLAuthenticationProvider:handleAuthentication()) at session initiation.
//         return KeeperException.Code.AUTHFAILED;
//
//     }
//
//     /**
//      * 判断是否matches
//      *
//      * @param id 标识
//      * @param aclExpr aclExpr
//      * @return 是否满足条件
//      */
//     public boolean matches(String id,String aclExpr) {
//         if (System.getProperty("zookeeper.superUser") != null) {
//             if (id.equals(System.getProperty("zookeeper.superUser")) || id.equals(aclExpr)) {
//               return true;
//             }
//         }
//         if ((id.equals("super") || id.equals(aclExpr))) {
//           return true;
//         }
//         String readAccessUser = System.getProperty("zookeeper.letAnySaslUserDoX");
//         if ( readAccessUser != null && aclExpr.equals(readAccessUser)) {
//           return true;
//         }
//         return false;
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
//         // Since the SASL authenticator will usually be used with Kerberos authentication,
//         // it should enforce that these names are valid according to Kerberos's
//         // syntax for principals.
//         //
//         // Use the KerberosName(id) constructor to define validity:
//         // if KerberosName(id) throws IllegalArgumentException, then id is invalid.
//         // otherwise, it is valid.
//         //
//         try {
//             new KerberosName(id);
//             return true;
//         }
//         catch (IllegalArgumentException e) {
//             return false;
//         }
//    }
//
//
// }
