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
// package org.apache.zookeeper.server.quorum;
//
// import java.util.Locale;
// import cn.oyzh.common.log.JulLog;
// import org.apache.zookeeper.KeeperException.BadArgumentsException;
// import org.apache.zookeeper.common.AtomicFileWritingIdiom;
// import org.apache.zookeeper.common.AtomicFileWritingIdiom.WriterStatement;
// import org.apache.zookeeper.common.Time;
// import org.apache.zookeeper.jmx.MBeanRegistry;
// import org.apache.zookeeper.jmx.ZKMBeanInfo;
// import org.apache.zookeeper.server.ServerCnxnFactory;
// import org.apache.zookeeper.server.ZKDatabase;
// import org.apache.zookeeper.server.ZooKeeperServer;
// import org.apache.zookeeper.server.ZooKeeperThread;
// import org.apache.zookeeper.server.admin.AdminServer;
// import org.apache.zookeeper.server.admin.AdminServer.AdminServerException;
// import org.apache.zookeeper.server.admin.AdminServerFactory;
// import org.apache.zookeeper.server.persistence.FileTxnSnapLog;
// import org.apache.zookeeper.server.quorum.QuorumPeerConfig.ConfigException;
// import org.apache.zookeeper.server.quorum.flexible.QuorumMaj;
// import org.apache.zookeeper.server.quorum.flexible.QuorumVerifier;
// import org.apache.zookeeper.server.util.ZxidUtils;
//
// import java.io.BufferedReader;
// import java.io.File;
// import java.io.FileNotFoundException;
// import java.io.FileReader;
// import java.io.IOException;
// import java.io.StringReader;
// import java.io.StringWriter;
// import java.io.Writer;
// import java.net.DatagramPacket;
// import java.net.DatagramSocket;
// import java.net.InetAddress;
// import java.net.InetSocketAddress;
// import java.net.SocketException;
// import java.net.UnknownHostException;
// import java.nio.ByteBuffer;
// import java.util.ArrayList;
// import java.util.Collections;
// import java.util.HashMap;
// import java.util.HashSet;
// import java.util.List;
// import java.util.Map;
// import java.util.Map.Entry;
// import java.util.Properties;
// import java.util.Set;
// import java.util.concurrent.atomic.AtomicInteger;
//
// /**
//  * This class manages the quorum protocol. There are three states this server
//  * can be in:
//  * <ol>
//  * <li>Leader election - each server will elect a leader (proposing itself as a
//  * leader initially).</li>
//  * <li>Follower - the server will synchronize with the leader and replicate any
//  * transactions.</li>
//  * <li>Leader - the server will process requests and forward them to followers.
//  * A majority of followers must log the request before it can be accepted.
//  * </ol>
//  *
//  * This class will setup a datagram socket that will always respond with its
//  * view of the current leader. The response will take the form of:
//  *
//  * <pre>
//  * int xid;
//  *
//  * long myid;
//  *
//  * long leader_id;
//  *
//  * long leader_zxid;
//  * </pre>
//  *
//  * The request for the current leader will consist solely of an xid: int xid;
//  */
// public class QuorumPeer extends ZooKeeperThread implements QuorumStats.Provider {
//
//     private QuorumBean jmxQuorumBean;
//     LocalPeerBean jmxLocalPeerBean;
//     private Map<Long, RemotePeerBean> jmxRemotePeerBean;
//     LeaderElectionBean jmxLeaderElectionBean;
//     private QuorumCnxManager qcm;
//
//     /**
//      * ZKDatabase is a top level member of quorumpeer
//      * which will be used in all the zookeeperservers
//      * instantiated later. Also, it is created once on
//      * bootup and only thrown away in case of a truncate
//      * message from the leader
//      */
//     private ZKDatabase zkDb;
//
//     public static class QuorumServer {
//         public InetSocketAddress addr = null;
//
//         public InetSocketAddress electionAddr = null;
//
//         public InetSocketAddress clientAddr = null;
//
//         public long id;
//
//         public LearnerType type = LearnerType.PARTICIPANT;
//
//         private List<InetSocketAddress> myAddrs;
//
//         /**
//          * 构造QuorumServer实例
//          *
//          * @param id 标识
//          * @param addr addr
//          * @param electionAddr electionAddr
//          * @param clientAddr 客户端Addr
//          */
//         public QuorumServer(long id, InetSocketAddress addr,
//                 InetSocketAddress electionAddr, InetSocketAddress clientAddr) {
//             this(id, addr, electionAddr, clientAddr, LearnerType.PARTICIPANT);
//         }
//
//         /**
//          * 构造QuorumServer实例
//          *
//          * @param id 标识
//          * @param addr addr
//          * @param electionAddr electionAddr
//          */
//         public QuorumServer(long id, InetSocketAddress addr,
//                 InetSocketAddress electionAddr) {
//             this(id, addr, electionAddr, (InetSocketAddress)null, LearnerType.PARTICIPANT);
//         }
//
//         /**
//          * 构造QuorumServer实例
//          *
//          * @param id 标识
//          * @param addr addr
//          */
//         public QuorumServer(long id, InetSocketAddress addr) {
//             this(id, addr, (InetSocketAddress)null, (InetSocketAddress)null, LearnerType.PARTICIPANT);
//         }
//
//         /**
//          * Performs a DNS lookup for server address and election address.
//          *
//          * If the DNS lookup fails, this.addr and electionAddr remain
//          * unmodified.
//          */
//         public void recreateSocketAddresses() {
//             if (this.addr == null) {
//                 JulLog.warn("Server address has not been initialized");
//                 return;
//             }
//             if (this.electionAddr == null) {
//                 JulLog.warn("Election address has not been initialized");
//                 return;
//             }
//             String host = this.addr.getHostString();
//             InetAddress address = null;
//             try {
//                 address = InetAddress.getByName(host);
//             } catch (UnknownHostException ex) {
//                 JulLog.warn("Failed to resolve address: {}", host, ex);
//                 return;
//             }
//             JulLog.debug("Resolved address for {}: {}", host, address);
//             int port = this.addr.getPort();
//             this.addr = new InetSocketAddress(address, port);
//             port = this.electionAddr.getPort();
//             this.electionAddr = new InetSocketAddress(address, port);
//         }
//
//         /**
//          * 设置类型
//          *
//          * @param s 参数
//          * @throws ConfigException 异常
//          */
//         private void setType(String s) throws ConfigException {
//             if (s.toLowerCase(Locale.ROOT).equals("observer")) {
//                type = LearnerType.OBSERVER;
//            } else if (s.toLowerCase(Locale.ROOT).equals("participant")) {
//                type = LearnerType.PARTICIPANT;
//             } else {
//                throw new ConfigException("Unrecognised peertype: " + s);
//             }
//         }
//
//         /**
//          * 拆分LeadingHostname
//          *
//          * @param s 参数
//          * @return 结果字符串
//          * @throws ConfigException 异常
//          */
//         private static String[] splitWithLeadingHostname(String s)
//                 throws ConfigException
//         {
//             /* Does it start with an IPv6 literal? */
//             if (s.startsWith("[")) {
//                 int i = s.indexOf("]:");
//                 if (i < 0) {
//                     throw new ConfigException(s + " starts with '[' but has no matching ']:'");
//                 }
//
//                 String[] sa = s.substring(i + 2).split(":");
//                 String[] nsa = new String[sa.length + 1];
//                 nsa[0] = s.substring(1, i);
//                 System.arraycopy(sa, 0, nsa, 1, sa.length);
//
//                 return nsa;
//             } else {
//                 return s.split(":");
//             }
//         }
//
//         private static final String wrongFormat = " does not have the form server_config or server_config;client_config"+
//         " where server_config is host:port:port or host:port:port:type and client_config is port or host:port";
//
//         /**
//          * 构造QuorumServer实例
//          *
//          * @param sid sid
//          * @param addressStr 地址字符串
//          * @throws ConfigException 异常
//          */
//         public QuorumServer(long sid, String addressStr) throws ConfigException {
//             // JulLog.warn("sid = " + sid + " addressStr = " + addressStr);
//             this.id = sid;
//             String serverClientParts[] = addressStr.split(";");
//             String serverParts[] = splitWithLeadingHostname(serverClientParts[0]);
//             if ((serverClientParts.length > 2) || (serverParts.length < 3)
//                     || (serverParts.length > 4)) {
//                 throw new ConfigException(addressStr + wrongFormat);
//             }
//
//             if (serverClientParts.length == 2) {
//                 //JulLog.warn("ClientParts: " + serverClientParts[1]);
//                 String clientParts[] = splitWithLeadingHostname(serverClientParts[1]);
//                 if (clientParts.length > 2) {
//                     throw new ConfigException(addressStr + wrongFormat);
//                 }
//
//                 // is client_config a host:port or just a port
//                 String hostname = (clientParts.length == 2) ? clientParts[0] : "0.0.0.0";
//                 try {
//                     clientAddr = new InetSocketAddress(hostname,
//                             Integer.parseInt(clientParts[clientParts.length - 1]));
//                     //JulLog.warn("Set clientAddr to " + clientAddr);
//                 } catch (NumberFormatException e) {
//                     throw new ConfigException("Address unresolved: " + hostname + ":" + clientParts[clientParts.length - 1]);
//                 }
//             }
//
//             // server_config should be either host:port:port or host:port:port:type
//             try {
//                 addr = new InetSocketAddress(serverParts[0],
//                         Integer.parseInt(serverParts[1]));
//             } catch (NumberFormatException e) {
//                 throw new ConfigException("Address unresolved: " + serverParts[0] + ":" + serverParts[1]);
//             }
//             try {
//                 electionAddr = new InetSocketAddress(serverParts[0],
//                         Integer.parseInt(serverParts[2]));
//             } catch (NumberFormatException e) {
//                 throw new ConfigException("Address unresolved: " + serverParts[0] + ":" + serverParts[2]);
//             }
//
//             if (serverParts.length == 4) {
//                 setType(serverParts[3]);
//             }
//
//             setMyAddrs();
//         }
//
//         /**
//          * 构造QuorumServer实例
//          *
//          * @param id 标识
//          * @param addr addr
//          * @param electionAddr electionAddr
//          * @param type 类型
//          */
//         public QuorumServer(long id, InetSocketAddress addr,
//                     InetSocketAddress electionAddr, LearnerType type) {
//             this(id, addr, electionAddr, (InetSocketAddress)null, type);
//         }
//
//         /**
//          * 构造QuorumServer实例
//          *
//          * @param id 标识
//          * @param addr addr
//          * @param electionAddr electionAddr
//          * @param clientAddr 客户端Addr
//          * @param type 类型
//          */
//         public QuorumServer(long id, InetSocketAddress addr,
//                 InetSocketAddress electionAddr, InetSocketAddress clientAddr, LearnerType type) {
//             this.id = id;
//             this.addr = addr;
//             this.electionAddr = electionAddr;
//             this.type = type;
//             this.clientAddr = clientAddr;
//
//             setMyAddrs();
//         }
//
//         /**
//          * 设置MyAddrs
//          */
//         private void setMyAddrs() {
//             this.myAddrs = new ArrayList<InetSocketAddress>();
//             this.myAddrs.add(this.addr);
//             this.myAddrs.add(this.clientAddr);
//             this.myAddrs.add(this.electionAddr);
//             this.myAddrs = excludedSpecialAddresses(this.myAddrs);
//         }
//
//         /**
//          * 获取delimited主机字符串
//          *
//          * @param addr addr
//          * @return 结果字符串
//          */
//         private static String delimitedHostString(InetSocketAddress addr)
//         {
//             String host = addr.getHostString();
//             if (host.contains(":")) {
//                 return "[" + host + "]";
//             } else {
//                 return host;
//             }
//         }
//
//         /**
//          * 转换为字符串
//          *
//          * @return 结果字符串
//          */
//         public String toString(){
//             StringWriter sw = new StringWriter();
//             //addr should never be null, but just to make sure
//             if (addr !=null) {
//                 sw.append(delimitedHostString(addr));
//                 sw.append(":");
//                 sw.append(String.valueOf(addr.getPort()));
//             }
//             if (electionAddr!=null){
//                 sw.append(":");
//                 sw.append(String.valueOf(electionAddr.getPort()));
//             }
//             if (type == LearnerType.OBSERVER) sw.append(":observer");
//             else if (type == LearnerType.PARTICIPANT) sw.append(":participant");
//             if (clientAddr!=null){
//                 sw.append(";");
//                 sw.append(delimitedHostString(clientAddr));
//                 sw.append(":");
//                 sw.append(String.valueOf(clientAddr.getPort()));
//             }
//             return sw.toString();
//         }
//
//         /**
//          * 获取哈希码
//          *
//          * @return 判断是否成立
//          */
//         public int hashCode() {
//           assert false : "hashCode not designed";
//           return 42; // any arbitrary constant will do
//         }
//
//         /**
//          * 检查地址列表Equal
//          *
//          * @param addr1 addr1
//          * @param addr2 addr2
//          * @return 是否满足条件
//          */
//         private boolean checkAddressesEqual(InetSocketAddress addr1, InetSocketAddress addr2){
//             if ((addr1 == null && addr2!=null) ||
//                 (addr1!=null && addr2==null) ||
//                 (addr1!=null && addr2!=null && !addr1.equals(addr2))) return false;
//             return true;
//         }
//
//         /**
//          * 比较对象是否相等
//          *
//          * @param o 参数
//          * @return 是否满足条件
//          */
//         public boolean equals(Object o){
//             if (!(o instanceof QuorumServer)) return false;
//             QuorumServer qs = (QuorumServer)o;
//             if ((qs.id != id) || (qs.type != type)) return false;
//             if (!checkAddressesEqual(addr, qs.addr)) return false;
//             if (!checkAddressesEqual(electionAddr, qs.electionAddr)) return false;
//             if (!checkAddressesEqual(clientAddr, qs.clientAddr)) return false;
//             return true;
//         }
//
//         /**
//          * 检查地址Duplicate
//          *
//          * @param s 参数
//          * @throws BadArgumentsException 异常
//          */
//         public void checkAddressDuplicate(QuorumServer s) throws BadArgumentsException {
//             List<InetSocketAddress> otherAddrs = new ArrayList<InetSocketAddress>();
//             otherAddrs.add(s.addr);
//             otherAddrs.add(s.clientAddr);
//             otherAddrs.add(s.electionAddr);
//             otherAddrs = excludedSpecialAddresses(otherAddrs);
//
//             for (InetSocketAddress my: this.myAddrs) {
//
//                 for (InetSocketAddress other: otherAddrs) {
//                     if (my.equals(other)) {
//                         String error = String.format(Locale.ROOT, "%s of server.%d conflicts %s of server.%d", my, this.id, other, s.id);
//                         throw new BadArgumentsException(error);
//                     }
//                 }
//             }
//         }
//
//         /**
//          * 获取excludedSpecial地址列表
//          *
//          * @param addrs addrs
//          * @return 结果集合
//          */
//         private List<InetSocketAddress> excludedSpecialAddresses(List<InetSocketAddress> addrs) {
//             List<InetSocketAddress> included = new ArrayList<InetSocketAddress>();
//             InetAddress wcAddr = new InetSocketAddress(0).getAddress();
//
//             for (InetSocketAddress addr : addrs) {
//                 if (addr == null) {
//                     continue;
//                 }
//                 InetAddress inetaddr = addr.getAddress();
//
//                 if (inetaddr == null ||
//                     inetaddr.equals(wcAddr) || // wildCard address(0.0.0.0)
//                     inetaddr.isLoopbackAddress()) { // loopback address(localhost/127.0.0.1)
//                     continue;
//                 }
//                 included.add(addr);
//             }
//             return included;
//         }
//     }
//
//
//     public enum ServerState {
//         LOOKING, FOLLOWING, LEADING, OBSERVING;
//     }
//
//     /*
//      * A peer can either be participating, which implies that it is willing to
//      * both vote in instances of consensus and to elect or become a Leader, or
//      * it may be observing in which case it isn't.
//      *
//      * We need this distinction to decide which ServerState to move to when
//      * conditions change (e.g. which state to become after LOOKING).
//      */
//     public enum LearnerType {
//         PARTICIPANT, OBSERVER;
//     }
//
//     /*
//      * To enable observers to have no identifier, we need a generic identifier
//      * at least for QuorumCnxManager. We use the following constant to as the
//      * value of such a generic identifier.
//      */
//
//     static final long OBSERVER_ID = Long.MAX_VALUE;
//
//     /*
//      * Record leader election time
//      */
//     public long start_fle, end_fle; // fle = fast leader election
//     public static final String FLE_TIME_UNIT = "MS";
//
//     /*
//      * Default value of peer is participant
//      */
//     private LearnerType learnerType = LearnerType.PARTICIPANT;
//
//     /**
//      * 获取Learner类型
//      *
//      * @return 获取到的Learner类型
//      */
//     public LearnerType getLearnerType() {
//         return learnerType;
//     }
//
//     /**
//      * Sets the LearnerType
//      *
//      * @param p 参数
//      */
//     public void setLearnerType(LearnerType p) {
//         learnerType = p;
//     }
//
//     /**
//      * 设置配置文件名称
//      *
//      * @param s 参数
//      */
//     protected synchronized void setConfigFileName(String s) {
//         configFilename = s;
//     }
//
//     private String configFilename = null;
//
//     /**
//      * 获取Quorum大小
//      *
//      * @return 获取到的Quorum大小
//      */
//     public int getQuorumSize(){
//         return getVotingView().size();
//     }
//
//     /**
//      * QuorumVerifier implementation; default (majority).
//      */
//
//     //last committed quorum verifier
//     public QuorumVerifier quorumVerifier;
//
//     //last proposed quorum verifier
//     public QuorumVerifier lastSeenQuorumVerifier = null;
//
//     /**
//      * My id
//      */
//     private long myid;
//
//
//     /**
//      * get the id of this quorum peer.
//      */
//     public long getId() {
//         return myid;
//     }
//
//     /**
//      * This is who I think the leader currently is.
//      */
//     volatile private Vote currentVote;
//
//     /**
//      * 获取当前Vote
//      *
//      * @return 获取到的当前Vote
//      */
//     public synchronized Vote getCurrentVote(){
//         return currentVote;
//     }
//
//     /**
//      * 设置当前Vote
//      *
//      * @param v v
//      */
//     public synchronized void setCurrentVote(Vote v){
//         currentVote = v;
//     }
//
//     volatile boolean running = true;
//
//     /**
//      * The number of milliseconds of each tick
//      */
//     protected int tickTime;
//
//     /**
//      * Whether learners in this quorum should create new sessions as local.
//      * False by default to preserve existing behavior.
//      */
//     protected boolean localSessionsEnabled = false;
//
//     /**
//      * Whether learners in this quorum should upgrade local sessions to
//      * global. Only matters if local sessions are enabled.
//      */
//     protected boolean localSessionsUpgradingEnabled = true;
//
//     /**
//      * Minimum number of milliseconds to allow for session timeout.
//      * A value of -1 indicates unset, use default.
//      */
//     protected int minSessionTimeout = -1;
//
//     /**
//      * Maximum number of milliseconds to allow for session timeout.
//      * A value of -1 indicates unset, use default.
//      */
//     protected int maxSessionTimeout = -1;
//
//     /**
//      * The number of ticks that the initial synchronization phase can take
//      */
//     protected int initLimit;
//
//     /**
//      * The number of ticks that can pass between sending a request and getting
//      * an acknowledgment
//      */
//     protected int syncLimit;
//
//     /**
//      * Enables/Disables sync request processor. This option is enabled
//      * by default and is to be used with observers.
//      */
//     protected boolean syncEnabled = true;
//
//     /**
//      * The current tick
//      */
//     protected AtomicInteger tick = new AtomicInteger();
//
//     /**
//      * Whether or not to listen on all IPs for the two quorum ports
//      * (broadcast and fast leader election).
//      */
//     protected boolean quorumListenOnAllIPs = false;
//
//     /**
//      * @deprecated As of release 3.4.0, this class has been deprecated, since
//      * it is used with one of the udp-based versions of leader election, which
//      * we are also deprecating.
//      *
//      * This class simply responds to requests for the current leader of this
//      * node.
//      * <p>
//      * The request contains just an xid generated by the requestor.
//      * <p>
//      * The response has the xid, the id of this server, the id of the leader,
//      * and the zxid of the leader.
//      *
//      *
//      */
//     @Deprecated
//     class ResponderThread extends ZooKeeperThread {
//         /**
//          * 构造ResponderThread实例
//          */
//         ResponderThread() {
//             super("ResponderThread");
//         }
//
//         volatile boolean running = true;
//
//         @Override
//         public void run() {
//             try {
//                 byte b[] = new byte[36];
//                 ByteBuffer responseBuffer = ByteBuffer.wrap(b);
//                 DatagramPacket packet = new DatagramPacket(b, b.length);
//                 while (running) {
//                     udpSocket.receive(packet);
//                     if (packet.getLength() != 4) {
//                         JulLog.warn("Got more than just an xid! Len = "
//                                 + packet.getLength());
//                     } else {
//                         responseBuffer.clear();
//                         responseBuffer.getInt(); // Skip the xid
//                         responseBuffer.putLong(myid);
//                         Vote current = getCurrentVote();
//                         switch (getPeerState()) {
//                         case LOOKING:
//                             responseBuffer.putLong(current.getId());
//                             responseBuffer.putLong(current.getZxid());
//                             break;
//                         case LEADING:
//                             responseBuffer.putLong(myid);
//                             try {
//                                 long proposed;
//                                 synchronized(leader) {
//                                     proposed = leader.lastProposed;
//                                 }
//                                 responseBuffer.putLong(proposed);
//                             } catch (NullPointerException npe) {
//                                 // This can happen in state transitions,
//                                 // just ignore the request
//                             }
//                             break;
//                         case FOLLOWING:
//                             responseBuffer.putLong(current.getId());
//                             try {
//                                 responseBuffer.putLong(follower.getZxid());
//                             } catch (NullPointerException npe) {
//                                 // This can happen in state transitions,
//                                 // just ignore the request
//                             }
//                             break;
//                         case OBSERVING:
//                             // Do nothing, Observers keep themselves to
//                             // themselves.
//                             break;
//                         }
//                         packet.setData(b);
//                         udpSocket.send(packet);
//                     }
//                     packet.setLength(b.length);
//                 }
//             } catch (RuntimeException e) {
//                 JulLog.warn("Unexpected runtime exception in ResponderThread",e);
//             } catch (IOException e) {
//                 JulLog.warn("Unexpected IO exception in ResponderThread",e);
//             } finally {
//                 JulLog.warn("QuorumPeer responder thread exited");
//             }
//         }
//     }
//
//     private ServerState state = ServerState.LOOKING;
//
//     private boolean reconfigFlag = false; // indicates that a reconfig just committed
//
//     /**
//      * 设置Peer状态
//      *
//      * @param newState new状态
//      */
//     public synchronized void setPeerState(ServerState newState){
//         state=newState;
//     }
//     /**
//      * 执行reconfig标志Set处理
//      */
//     public synchronized void reconfigFlagSet(){
//        reconfigFlag = true;
//     }
//     /**
//      * 执行reconfig标志清空处理
//      */
//     public synchronized void reconfigFlagClear(){
//        reconfigFlag = false;
//     }
//     /**
//      * 判断是否为Reconfig状态Change
//      *
//      * @return 是否满足条件
//      */
//     public synchronized boolean isReconfigStateChange(){
//        return reconfigFlag;
//     }
//     /**
//      * 获取Peer状态
//      *
//      * @return 获取到的Peer状态
//      */
//     public synchronized ServerState getPeerState(){
//         return state;
//     }
//
//     DatagramSocket udpSocket;
//
//     private InetSocketAddress myQuorumAddr;
//     private InetSocketAddress myElectionAddr = null;
//     private InetSocketAddress myClientAddr = null;
//
//     /**
//      * Resolves hostname for a given server ID.
//      *
//      * This method resolves hostname for a given server ID in both quorumVerifer
//      * and lastSeenQuorumVerifier. If the server ID matches the local server ID,
//      * it also updates myQuorumAddr and myElectionAddr.
//      *
//      * @param id 标识
//      */
//     public void recreateSocketAddresses(long id) {
//         QuorumVerifier qv = getQuorumVerifier();
//         if (qv != null) {
//             QuorumServer qs = qv.getAllMembers().get(id);
//             if (qs != null) {
//                 qs.recreateSocketAddresses();
//                 if (id == getId()) {
//                     setQuorumAddress(qs.addr);
//                     setElectionAddress(qs.electionAddr);
//                 }
//             }
//         }
//         qv = getLastSeenQuorumVerifier();
//         if (qv != null) {
//             QuorumServer qs = qv.getAllMembers().get(id);
//             if (qs != null) {
//                 qs.recreateSocketAddresses();
//             }
//         }
//     }
//
//     /**
//      * 获取Quorum地址
//      *
//      * @return 获取到的Quorum地址
//      */
//     public synchronized InetSocketAddress getQuorumAddress(){
//         return myQuorumAddr;
//     }
//
//     /**
//      * 设置Quorum地址
//      *
//      * @param addr addr
//      */
//     public synchronized void setQuorumAddress(InetSocketAddress addr){
//         myQuorumAddr = addr;
//     }
//
//     /**
//      * 获取Election地址
//      *
//      * @return 获取到的Election地址
//      */
//     public InetSocketAddress getElectionAddress(){
//         return myElectionAddr;
//     }
//
//     /**
//      * 设置Election地址
//      *
//      * @param addr addr
//      */
//     public void setElectionAddress(InetSocketAddress addr){
//         myElectionAddr = addr;
//     }
//
//     /**
//      * 获取客户端地址
//      *
//      * @return 获取到的客户端地址
//      */
//     public InetSocketAddress getClientAddress(){
//         return myClientAddr;
//     }
//
//     /**
//      * 设置客户端地址
//      *
//      * @param addr addr
//      */
//     public void setClientAddress(InetSocketAddress addr){
//         myClientAddr = addr;
//     }
//
//     private int electionType;
//
//     Election electionAlg;
//
//     ServerCnxnFactory cnxnFactory;
//     ServerCnxnFactory secureCnxnFactory;
//
//     private FileTxnSnapLog logFactory = null;
//
//     private final QuorumStats quorumStats;
//
//     AdminServer adminServer;
//
//     /**
//      * 构造QuorumPeer实例
//      */
//     public QuorumPeer() {
//         super("QuorumPeer");
//         quorumStats = new QuorumStats(this);
//         jmxRemotePeerBean = new HashMap<Long, RemotePeerBean>();
//         adminServer = AdminServerFactory.createAdminServer();
//     }
//
//
//     /**
//      * For backward compatibility purposes, we instantiate QuorumMaj by default.
//      *
//      * @param quorumPeers quorumPeers
//      * @param dataDir 数据目录
//      * @param dataLogDir 数据日志目录
//      * @param electionType election类型
//      * @param myid 参数
//      * @param tickTime tick时间
//      * @param initLimit init限制
//      * @param syncLimit sync限制
//      * @param cnxnFactory 连接工厂
//      */
//
//     public QuorumPeer(Map<Long, QuorumServer> quorumPeers, File dataDir,
//             File dataLogDir, int electionType,
//             long myid, int tickTime, int initLimit, int syncLimit,
//             ServerCnxnFactory cnxnFactory) throws IOException {
//         this(quorumPeers, dataDir, dataLogDir, electionType, myid, tickTime,
//                 initLimit, syncLimit, false, cnxnFactory,
//                 new QuorumMaj(quorumPeers));
//     }
//
//     /**
//      * 构造QuorumPeer实例
//      *
//      * @param quorumPeers quorumPeers
//      * @param dataDir 数据目录
//      * @param dataLogDir 数据日志目录
//      * @param electionType election类型
//      * @param myid myid
//      * @param tickTime tick时间
//      * @param initLimit init限制
//      * @param syncLimit sync限制
//      * @param quorumListenOnAllIPs quorumListenOnAllIPs
//      * @param cnxnFactory 连接工厂
//      * @param quorumConfig quorum配置
//      * @throws IOException 异常
//      */
//     public QuorumPeer(Map<Long, QuorumServer> quorumPeers, File dataDir,
//             File dataLogDir, int electionType,
//             long myid, int tickTime, int initLimit, int syncLimit,
//             boolean quorumListenOnAllIPs,
//             ServerCnxnFactory cnxnFactory,
//             QuorumVerifier quorumConfig) throws IOException {
//         this();
//         this.cnxnFactory = cnxnFactory;
//         this.electionType = electionType;
//         this.myid = myid;
//         this.tickTime = tickTime;
//         this.initLimit = initLimit;
//         this.syncLimit = syncLimit;
//         this.quorumListenOnAllIPs = quorumListenOnAllIPs;
//         this.logFactory = new FileTxnSnapLog(dataLogDir, dataDir);
//         this.zkDb = new ZKDatabase(this.logFactory);
//         if(quorumConfig == null) quorumConfig = new QuorumMaj(quorumPeers);
//         setQuorumVerifier(quorumConfig, false);
//         adminServer = AdminServerFactory.createAdminServer();
//     }
//
//     /**
//      * 获取quorum统计信息
//      *
//      * @return 处理结果
//      */
//     QuorumStats quorumStats() {
//         return quorumStats;
//     }
//
//     @Override
//     public synchronized void start() {
//         if (!getView().containsKey(myid)) {
//             throw new RuntimeException("My id " + myid + " not in the peer list");
//          }
//         loadDataBase();
//         startServerCnxnFactory();
//         try {
//             adminServer.start();
//         } catch (AdminServerException e) {
//             JulLog.warn("Problem starting AdminServer", e);
//             System.out.println(e);
//         }
//         startLeaderElection();
//         super.start();
//     }
//
//     /**
//      * 加载数据Base
//      */
//     private void loadDataBase() {
//         try {
//             zkDb.loadDataBase();
//
//             // load the epochs
//             long lastProcessedZxid = zkDb.getDataTree().lastProcessedZxid;
//             long epochOfZxid = ZxidUtils.getEpochFromZxid(lastProcessedZxid);
//             try {
//                 currentEpoch = readLongFromFile(CURRENT_EPOCH_FILENAME);
//             } catch(FileNotFoundException e) {
//             	// pick a reasonable epoch number
//             	// this should only happen once when moving to a
//             	// new code version
//             	currentEpoch = epochOfZxid;
//             	JulLog.info(CURRENT_EPOCH_FILENAME
//             	        + " not found! Creating with a reasonable default of {}. This should only happen when you are upgrading your installation",
//             	        currentEpoch);
//             	writeLongToFile(CURRENT_EPOCH_FILENAME, currentEpoch);
//             }
//             if (epochOfZxid > currentEpoch) {
//                 throw new IOException("The current epoch, " + ZxidUtils.zxidToString(currentEpoch) + ", is older than the last zxid, " + lastProcessedZxid);
//             }
//             try {
//                 acceptedEpoch = readLongFromFile(ACCEPTED_EPOCH_FILENAME);
//             } catch(FileNotFoundException e) {
//             	// pick a reasonable epoch number
//             	// this should only happen once when moving to a
//             	// new code version
//             	acceptedEpoch = epochOfZxid;
//             	JulLog.info(ACCEPTED_EPOCH_FILENAME
//             	        + " not found! Creating with a reasonable default of {}. This should only happen when you are upgrading your installation",
//             	        acceptedEpoch);
//             	writeLongToFile(ACCEPTED_EPOCH_FILENAME, acceptedEpoch);
//             }
//             if (acceptedEpoch < currentEpoch) {
//                 throw new IOException("The accepted epoch, " + ZxidUtils.zxidToString(acceptedEpoch) + " is less than the current epoch, " + ZxidUtils.zxidToString(currentEpoch));
//             }
//         } catch(IOException ie) {
//             JulLog.error("Unable to load database on disk", ie);
//             throw new RuntimeException("Unable to run quorum server ", ie);
//         }
//     }
//
//     ResponderThread responder;
//
//     /**
//      * 停止LeaderElection
//      */
//     synchronized public void stopLeaderElection() {
//         responder.running = false;
//         responder.interrupt();
//     }
//     /**
//      * 启动LeaderElection
//      */
//     synchronized public void startLeaderElection() {
//        try {
//            if (getPeerState() == ServerState.LOOKING) {
//                currentVote = new Vote(myid, getLastLoggedZxid(), getCurrentEpoch());
//            }
//        } catch(IOException e) {
//            RuntimeException re = new RuntimeException(e.getMessage());
//            re.setStackTrace(e.getStackTrace());
//            throw re;
//        }
//
//        // if (!getView().containsKey(myid)) {
//       //      throw new RuntimeException("My id " + myid + " not in the peer list");
//         //}
//         if (electionType == 0) {
//             try {
//                 udpSocket = new DatagramSocket(myQuorumAddr.getPort());
//                 responder = new ResponderThread();
//                 responder.start();
//             } catch (SocketException e) {
//                 throw new RuntimeException(e);
//             }
//         }
//         this.electionAlg = createElectionAlgorithm(electionType);
//     }
//
//     /**
//      * Count the number of nodes in the map that could be followers.
//      *
//      * @param peers 参数
//      * @return The number of followers in the map
//      */
//     protected static int countParticipants(Map<Long,QuorumServer> peers) {
//       int count = 0;
//       for (QuorumServer q : peers.values()) {
//           if (q.type == LearnerType.PARTICIPANT) {
//               count++;
//           }
//       }
//       return count;
//     }
//
//     /**
//
//      * This constructor is only used by the existing unit test code.
//      * It defaults to FileLogProvider persistence provider.
//      *
//      * @param quorumPeers quorumPeers
//      * @param snapDir snap目录
//      * @param logDir 日志目录
//      * @param clientPort 客户端端口
//      * @param electionAlg electionAlg
//      * @param myid 参数
//      * @param tickTime tick时间
//      * @param initLimit init限制
//      * @param syncLimit sync限制
//      */
//     public QuorumPeer(Map<Long,QuorumServer> quorumPeers, File snapDir,
//             File logDir, int clientPort, int electionAlg,
//             long myid, int tickTime, int initLimit, int syncLimit)
//         throws IOException
//     {
//         this(quorumPeers, snapDir, logDir, electionAlg, myid, tickTime, initLimit, syncLimit, false,
//                 ServerCnxnFactory.createFactory(getClientAddress(quorumPeers, myid, clientPort), -1),
//                 new QuorumMaj(quorumPeers));
//     }
//
//     /**
//      * This constructor is only used by the existing unit test code.
//      * It defaults to FileLogProvider persistence provider.
//      *
//      * @param quorumPeers quorumPeers
//      * @param snapDir snap目录
//      * @param logDir 日志目录
//      * @param clientPort 客户端端口
//      * @param electionAlg electionAlg
//      * @param myid 参数
//      * @param tickTime tick时间
//      * @param initLimit init限制
//      * @param syncLimit sync限制
//      * @param quorumConfig quorum配置
//      */
//     public QuorumPeer(Map<Long,QuorumServer> quorumPeers, File snapDir,
//             File logDir, int clientPort, int electionAlg,
//             long myid, int tickTime, int initLimit, int syncLimit,
//             QuorumVerifier quorumConfig)
//         throws IOException
//     {
//         this(quorumPeers, snapDir, logDir, electionAlg,
//                 myid,tickTime, initLimit,syncLimit, false,
//                 ServerCnxnFactory.createFactory(getClientAddress(quorumPeers, myid, clientPort), -1),
//                 quorumConfig);
//     }
//
//     /**
//      * 获取客户端地址
//      *
//      * @param quorumPeers quorumPeers
//      * @param myid myid
//      * @param clientPort 客户端端口
//      * @return 获取到的客户端地址
//      * @throws IOException 异常
//      */
//     private static InetSocketAddress getClientAddress(Map<Long, QuorumServer> quorumPeers, long myid, int clientPort)
//             throws IOException {
//         QuorumServer quorumServer = quorumPeers.get(myid);
//         if (null == quorumServer) {
//             throw new IOException("No QuorumServer correspoding to myid " + myid);
//         }
//         if (null == quorumServer.clientAddr) {
//             return new InetSocketAddress(clientPort);
//         }
//         if (quorumServer.clientAddr.getPort() != clientPort) {
//             throw new IOException("QuorumServer port " + quorumServer.clientAddr.getPort()
//                     + " does not match with given port " + clientPort);
//         }
//         return quorumServer.clientAddr;
//     }
//
//     /**
//      * returns the highest zxid that this host has seen
//      *
//      * @return the highest zxid for this host
//      */
//     public long getLastLoggedZxid() {
//         if (!zkDb.isInitialized()) {
//             loadDataBase();
//         }
//         return zkDb.getDataTreeLastProcessedZxid();
//     }
//
//     public Follower follower;
//     public Leader leader;
//     public Observer observer;
//
//     /**
//      * 构造Follower
//      *
//      * @param logFactory 日志工厂
//      * @return 处理结果
//      * @throws IOException 异常
//      */
//     protected Follower makeFollower(FileTxnSnapLog logFactory) throws IOException {
//         return new Follower(this, new FollowerZooKeeperServer(logFactory, this, this.zkDb));
//     }
//
//     /**
//      * 构造Leader
//      *
//      * @param logFactory 日志工厂
//      * @return 处理结果
//      * @throws IOException 异常
//      */
//     protected Leader makeLeader(FileTxnSnapLog logFactory) throws IOException {
//         return new Leader(this, new LeaderZooKeeperServer(logFactory, this, this.zkDb));
//     }
//
//     /**
//      * 构造Observer
//      *
//      * @param logFactory 日志工厂
//      * @return 处理结果
//      * @throws IOException 异常
//      */
//     protected Observer makeObserver(FileTxnSnapLog logFactory) throws IOException {
//         return new Observer(this, new ObserverZooKeeperServer(logFactory, this, this.zkDb));
//     }
//
//     /**
//      * 创建ElectionAlgorithm
//      *
//      * @param electionAlgorithm electionAlgorithm
//      * @return 处理结果
//      */
//     @SuppressWarnings("deprecation")
//     protected Election createElectionAlgorithm(int electionAlgorithm){
//         Election le=null;
//
//         //TODO: use a factory rather than a switch
//         switch (electionAlgorithm) {
//         case 0:
//             le = new LeaderElection(this);
//             break;
//         case 1:
//             le = new AuthFastLeaderElection(this);
//             break;
//         case 2:
//             le = new AuthFastLeaderElection(this, true);
//             break;
//         case 3:
//             qcm = new QuorumCnxManager(this);
//             QuorumCnxManager.Listener listener = qcm.listener;
//             if(listener != null){
//                 listener.start();
//                 FastLeaderElection fle = new FastLeaderElection(this, qcm);
//                 fle.start();
//                 le = fle;
//             } else {
//                 JulLog.error("Null listener when initializing cnx manager");
//             }
//             break;
//         default:
//             assert false;
//         }
//         return le;
//     }
//
//     /**
//      * 构造LEStrategy
//      *
//      * @return 处理结果
//      */
//     @SuppressWarnings("deprecation")
//     protected Election makeLEStrategy(){
//         JulLog.debug("Initializing leader election protocol...");
//         if (getElectionType() == 0) {
//             electionAlg = new LeaderElection(this);
//         }
//         return electionAlg;
//     }
//
//     /**
//      * 设置Leader
//      *
//      * @param newLeader newLeader
//      */
//     synchronized protected void setLeader(Leader newLeader){
//         leader=newLeader;
//     }
//
//     /**
//      * 设置Follower
//      *
//      * @param newFollower newFollower
//      */
//     synchronized protected void setFollower(Follower newFollower){
//         follower=newFollower;
//     }
//
//     /**
//      * 设置Observer
//      *
//      * @param newObserver newObserver
//      */
//     synchronized protected void setObserver(Observer newObserver){
//         observer=newObserver;
//     }
//
//     /**
//      * 获取Active服务端
//      *
//      * @return 获取到的Active服务端
//      */
//     synchronized public ZooKeeperServer getActiveServer(){
//         if(leader!=null)
//             return leader.zk;
//         else if(follower!=null)
//             return follower.zk;
//         else if (observer != null)
//             return observer.zk;
//         return null;
//     }
//
//     boolean shuttingDownLE = false;
//
//     @Override
//     public void run() {
//         updateThreadName();
//
//         JulLog.debug("Starting quorum peer");
//         try {
//             jmxQuorumBean = new QuorumBean(this);
//             MBeanRegistry.getInstance().register(jmxQuorumBean, null);
//             for(QuorumServer s: getView().values()){
//                 ZKMBeanInfo p;
//                 if (getId() == s.id) {
//                     p = jmxLocalPeerBean = new LocalPeerBean(this);
//                     try {
//                         MBeanRegistry.getInstance().register(p, jmxQuorumBean);
//                     } catch (Exception e) {
//                         JulLog.warn("Failed to register with JMX", e);
//                         jmxLocalPeerBean = null;
//                     }
//                 } else {
//                     RemotePeerBean rBean = new RemotePeerBean(s);
//                     try {
//                         MBeanRegistry.getInstance().register(rBean, jmxQuorumBean);
//                         jmxRemotePeerBean.put(s.id, rBean);
//                     } catch (Exception e) {
//                         JulLog.warn("Failed to register with JMX", e);
//                     }
//                 }
//             }
//         } catch (Exception e) {
//             JulLog.warn("Failed to register with JMX", e);
//             jmxQuorumBean = null;
//         }
//
//         try {
//             /*
//              * Main loop
//              */
//             while (running) {
//                 switch (getPeerState()) {
//                 case LOOKING:
//                     JulLog.info("LOOKING");
//
//                     if (Boolean.getBoolean("readonlymode.enabled")) {
//                         JulLog.info("Attempting to start ReadOnlyZooKeeperServer");
//
//                         // Create read-only server but don't start it immediately
//                         final ReadOnlyZooKeeperServer roZk =
//                             new ReadOnlyZooKeeperServer(logFactory, this, this.zkDb);
//
//                         // Instead of starting roZk immediately, wait some grace
//                         // period before we decide we're partitioned.
//                         //
//                         // Thread is used here because otherwise it would require
//                         // changes in each of election strategy classes which is
//                         // unnecessary code coupling.
//                         Thread roZkMgr = new Thread() {
//                             /**
//                              * 执行运行逻辑
//                              */
//                             public void run() {
//                                 try {
//                                     // lower-bound grace period to 2 secs
//                                     sleep(Math.max(2000, tickTime));
//                                     if (ServerState.LOOKING.equals(getPeerState())) {
//                                         roZk.startup();
//                                     }
//                                 } catch (InterruptedException e) {
//                                     JulLog.info("Interrupted while attempting to start ReadOnlyZooKeeperServer, not started");
//                                 } catch (Exception e) {
//                                     JulLog.error("FAILED to start ReadOnlyZooKeeperServer", e);
//                                 }
//                             }
//                         };
//                         try {
//                             roZkMgr.start();
//                             reconfigFlagClear();
//                             if (shuttingDownLE) {
//                                 shuttingDownLE = false;
//                                 startLeaderElection();
//                             }
//                             setCurrentVote(makeLEStrategy().lookForLeader());
//                         } catch (Exception e) {
//                             JulLog.warn("Unexpected exception", e);
//                             setPeerState(ServerState.LOOKING);
//                         } finally {
//                             // If the thread is in the the grace period, interrupt
//                             // to come out of waiting.
//                             roZkMgr.interrupt();
//                             roZk.shutdown();
//                         }
//                     } else {
//                         try {
//                            reconfigFlagClear();
//                             if (shuttingDownLE) {
//                                shuttingDownLE = false;
//                                startLeaderElection();
//                                }
//                             setCurrentVote(makeLEStrategy().lookForLeader());
//                         } catch (Exception e) {
//                             JulLog.warn("Unexpected exception", e);
//                             setPeerState(ServerState.LOOKING);
//                         }
//                     }
//                     break;
//                 case OBSERVING:
//                     try {
//                         JulLog.info("OBSERVING");
//                         setObserver(makeObserver(logFactory));
//                         observer.observeLeader();
//                     } catch (Exception e) {
//                         JulLog.warn("Unexpected exception",e );
//                     } finally {
//                         observer.shutdown();
//                         setObserver(null);
//                        updateServerState();
//                     }
//                     break;
//                 case FOLLOWING:
//                     try {
//                        JulLog.info("FOLLOWING");
//                         setFollower(makeFollower(logFactory));
//                         follower.followLeader();
//                     } catch (Exception e) {
//                        JulLog.warn("Unexpected exception",e);
//                     } finally {
//                        follower.shutdown();
//                        setFollower(null);
//                        updateServerState();
//                     }
//                     break;
//                 case LEADING:
//                     JulLog.info("LEADING");
//                     try {
//                         setLeader(makeLeader(logFactory));
//                         leader.lead();
//                         setLeader(null);
//                     } catch (Exception e) {
//                         JulLog.warn("Unexpected exception",e);
//                     } finally {
//                         if (leader != null) {
//                             leader.shutdown("Forcing shutdown");
//                             setLeader(null);
//                         }
//                         updateServerState();
//                     }
//                     break;
//                 }
//                 start_fle = Time.currentElapsedTime();
//             }
//         } finally {
//             JulLog.warn("QuorumPeer main thread exited");
//             MBeanRegistry instance = MBeanRegistry.getInstance();
//             instance.unregister(jmxQuorumBean);
//             instance.unregister(jmxLocalPeerBean);
//
//             for (RemotePeerBean remotePeerBean : jmxRemotePeerBean.values()) {
//                 instance.unregister(remotePeerBean);
//             }
//
//             jmxQuorumBean = null;
//             jmxLocalPeerBean = null;
//             jmxRemotePeerBean = null;
//         }
//     }
//
//     /**
//      * 更新服务端状态
//      */
//     private synchronized void updateServerState(){
//        if (!reconfigFlag) {
//            setPeerState(ServerState.LOOKING);
//            JulLog.warn("PeerState set to LOOKING");
//            return;
//        }
//
//        if (getId() == getCurrentVote().getId()) {
//            setPeerState(ServerState.LEADING);
//            JulLog.debug("PeerState set to LEADING");
//        } else if (getLearnerType() == LearnerType.PARTICIPANT) {
//            setPeerState(ServerState.FOLLOWING);
//            JulLog.debug("PeerState set to FOLLOWING");
//        } else if (getLearnerType() == LearnerType.OBSERVER) {
//            setPeerState(ServerState.OBSERVING);
//            JulLog.debug("PeerState set to OBSERVER");
//        } else { // currently shouldn't happen since there are only 2 learner types
//            setPeerState(ServerState.LOOKING);
//            JulLog.debug("Shouldn't be here");
//        }
//        reconfigFlag = false;
//     }
//
//     /**
//      * 关闭
//      */
//     public void shutdown() {
//         running = false;
//         if (leader != null) {
//             leader.shutdown("quorum Peer shutdown");
//         }
//         if (follower != null) {
//             follower.shutdown();
//         }
//         shutdownServerCnxnFactory();
//         if(udpSocket != null) {
//             udpSocket.close();
//         }
//
//         try {
//             adminServer.shutdown();
//         } catch (AdminServerException e) {
//             JulLog.warn("Problem stopping AdminServer", e);
//         }
//
//         if(getElectionAlg() != null){
//             this.interrupt();
//             getElectionAlg().shutdown();
//         }
//         try {
//             zkDb.close();
//         } catch (IOException ie) {
//             JulLog.warn("Error closing logs ", ie);
//         }
//     }
//
//     /**
//      * A 'view' is a node's current opinion of the membership of the entire
//      * ensemble.
//      */
//     public Map<Long, QuorumServer> getView() {
//         return Collections.unmodifiableMap(getQuorumVerifier().getAllMembers());
//     }
//
//     /**
//      * Observers are not contained in this view, only nodes with
//      * PeerType=PARTICIPANT.
//      */
//     public Map<Long, QuorumServer> getVotingView() {
//         return getQuorumVerifier().getVotingMembers();
//     }
//
//     /**
//      * Returns only observers, no followers.
//      */
//     public Map<Long, QuorumServer> getObservingView() {
//        return getQuorumVerifier().getObservingMembers();
//     }
//
//     /**
//      * 获取当前下一个配置Voters
//      *
//      * @return 获取到的当前下一个配置Voters
//      */
//     public synchronized Set<Long> getCurrentAndNextConfigVoters() {
//         Set<Long> voterIds = new HashSet<Long>(getQuorumVerifier()
//                 .getVotingMembers().keySet());
//         if (getLastSeenQuorumVerifier() != null) {
//             voterIds.addAll(getLastSeenQuorumVerifier().getVotingMembers()
//                     .keySet());
//         }
//         return voterIds;
//     }
//
//     /**
//      * Check if a node is in the current view. With static membership, the
//      * result of this check will never change; only when dynamic membership
//      * is introduced will this be more useful.
//      *
//      * @param sid 参数
//      */
//     public boolean viewContains(Long sid) {
//         return this.getView().containsKey(sid);
//     }
//
//     /**
//      * Only used by QuorumStats at the moment
//      */
//     public String[] getQuorumPeers() {
//         List<String> l = new ArrayList<String>();
//         synchronized (this) {
//             if (leader != null) {
//                 for (LearnerHandler fh : leader.getLearners()) {
//                     if (fh.getSocket() != null) {
//                         String s = fh.getSocket().getRemoteSocketAddress().toString();
//                         if (leader.isLearnerSynced(fh))
//                             s += "*";
//                         l.add(s);
//                     }
//                 }
//             } else if (follower != null) {
//                 l.add(follower.sock.getRemoteSocketAddress().toString());
//             }
//         }
//         return l.toArray(new String[0]);
//     }
//
//     /**
//      * 获取服务端状态
//      *
//      * @return 获取到的服务端状态
//      */
//     public String getServerState() {
//         switch (getPeerState()) {
//         case LOOKING:
//             return QuorumStats.Provider.LOOKING_STATE;
//         case LEADING:
//             return QuorumStats.Provider.LEADING_STATE;
//         case FOLLOWING:
//             return QuorumStats.Provider.FOLLOWING_STATE;
//         case OBSERVING:
//             return QuorumStats.Provider.OBSERVING_STATE;
//         }
//         return QuorumStats.Provider.UNKNOWN_STATE;
//     }
//
//
//     /**
//      * set the id of this quorum peer.
//      *
//      * @param myid 参数
//      */
//     public void setMyid(long myid) {
//         this.myid = myid;
//     }
//
//     /**
//      * Get the number of milliseconds of each tick
//      */
//     public int getTickTime() {
//         return tickTime;
//     }
//
//     /**
//      * Set the number of milliseconds of each tick
//      *
//      * @param tickTime tick时间
//      */
//     public void setTickTime(int tickTime) {
//         JulLog.info("tickTime set to " + tickTime);
//         this.tickTime = tickTime;
//     }
//
//     /**
//      * Maximum number of connections allowed from particular host (ip)
//      */
//     public int getMaxClientCnxnsPerHost() {
//         if (cnxnFactory != null) {
//             return cnxnFactory.getMaxClientCnxnsPerHost();
//         }
//         if (secureCnxnFactory != null) {
//             return secureCnxnFactory.getMaxClientCnxnsPerHost();
//         }
//         return -1;
//     }
//
//     /**
//      * Whether local sessions are enabled
//      */
//     public boolean areLocalSessionsEnabled() {
//         return localSessionsEnabled;
//     }
//
//     /**
//      * Whether to enable local sessions
//      *
//      * @param flag 标志
//      */
//     public void enableLocalSessions(boolean flag) {
//         JulLog.info("Local sessions " + (flag ? "enabled" : "disabled"));
//         localSessionsEnabled = flag;
//     }
//
//     /**
//      * Whether local sessions are allowed to upgrade to global sessions
//      */
//     public boolean isLocalSessionsUpgradingEnabled() {
//         return localSessionsUpgradingEnabled;
//     }
//
//     /**
//      * Whether to allow local sessions to upgrade to global sessions
//      *
//      * @param flag 标志
//      */
//     public void enableLocalSessionsUpgrading(boolean flag) {
//         JulLog.info("Local session upgrading " + (flag ? "enabled" : "disabled"));
//         localSessionsUpgradingEnabled = flag;
//     }
//
//     /**
//      * minimum session timeout in milliseconds
//      */
//     public int getMinSessionTimeout() {
//         return minSessionTimeout;
//     }
//
//     /**
//      * minimum session timeout in milliseconds
//      *
//      * @param min 最小值
//      */
//     public void setMinSessionTimeout(int min) {
//         JulLog.info("minSessionTimeout set to " + min);
//         this.minSessionTimeout = min;
//     }
//
//     /**
//      * maximum session timeout in milliseconds
//      */
//     public int getMaxSessionTimeout() {
//         return maxSessionTimeout;
//     }
//
//     /**
//      * maximum session timeout in milliseconds
//      *
//      * @param max 最大值
//      */
//     public void setMaxSessionTimeout(int max) {
//         JulLog.info("maxSessionTimeout set to " + max);
//         this.maxSessionTimeout = max;
//     }
//
//     /**
//      * Get the number of ticks that the initial synchronization phase can take
//      */
//     public int getInitLimit() {
//         return initLimit;
//     }
//
//     /**
//      * Set the number of ticks that the initial synchronization phase can take
//      *
//      * @param initLimit init限制
//      */
//     public void setInitLimit(int initLimit) {
//         JulLog.info("initLimit set to " + initLimit);
//         this.initLimit = initLimit;
//     }
//
//     /**
//      * Get the current tick
//      */
//     public int getTick() {
//         return tick.get();
//     }
//
//     /**
//      * 获取配置From字符串
//      *
//      * @param s 参数
//      * @return 处理结果
//      * @throws IOException 异常
//      * @throws ConfigException 异常
//      */
//     public QuorumVerifier configFromString(String s) throws IOException, ConfigException{
//         Properties props = new Properties();
//         props.load(new StringReader(s));
//         return QuorumPeerConfig.parseDynamicConfig(props, electionType, false, false);
//     }
//
//     /**
//      * Return QuorumVerifier object for the last committed configuration
//      */
//
//     public synchronized QuorumVerifier getQuorumVerifier(){
//         return quorumVerifier;
//
//     }
//
//     /**
//      * 获取LastSeenQuorumVerifier
//      *
//      * @return 获取到的LastSeenQuorumVerifier
//      */
//     public synchronized QuorumVerifier getLastSeenQuorumVerifier(){
//         return lastSeenQuorumVerifier;
//     }
//
//     /**
//      * 连接NewPeers
//      */
//     public synchronized void connectNewPeers(){
//        if (qcm!=null && getQuorumVerifier()!=null && getLastSeenQuorumVerifier()!=null) {
//            Map<Long, QuorumServer> committedView = getQuorumVerifier().getAllMembers();
//            for (Entry<Long, QuorumServer> e: getLastSeenQuorumVerifier().getAllMembers().entrySet()){
//                if (e.getKey() != getId() && !committedView.containsKey(e.getKey()))
//                    qcm.connectOne(e.getKey());
//            }
//         }
//     }
//
//     /**
//      * 执行restartLeaderElection处理
//      *
//      * @param qvOLD qv旧
//      * @param qvNEW qvNEW
//      */
//     public synchronized void restartLeaderElection(QuorumVerifier qvOLD, QuorumVerifier qvNEW){
//         if (qvOLD == null || !qvOLD.equals(qvNEW)) {
//             JulLog.warn("Restarting Leader Election");
//             getElectionAlg().shutdown();
//             shuttingDownLE = false;
//             startLeaderElection();
//         }
//     }
//
//     /**
//      * 获取下一个Dynamic配置文件名
//      *
//      * @return 获取到的下一个Dynamic配置文件名
//      */
//     public String getNextDynamicConfigFilename() {
//         return configFilename + QuorumPeerConfig.nextDynamicConfigFileSuffix;
//     }
//
//     /**
//      * 设置LastSeenQuorumVerifier
//      *
//      * @param qv qv
//      * @param writeToDisk 写入ToDisk
//      */
//     public synchronized void setLastSeenQuorumVerifier(QuorumVerifier qv, boolean writeToDisk){
//         if (lastSeenQuorumVerifier!=null && lastSeenQuorumVerifier.getVersion() > qv.getVersion()) {
//            JulLog.error("setLastSeenQuorumVerifier called with stale config " + qv.getVersion() +
//                    ". Current version: " + quorumVerifier.getVersion());
//
//         }
//         // assuming that a version uniquely identifies a configuration, so if
//         // version is the same, nothing to do here.
//         if (lastSeenQuorumVerifier != null &&
//             lastSeenQuorumVerifier.getVersion() == qv.getVersion()) {
//             return;
//         }
//         lastSeenQuorumVerifier = qv;
//         connectNewPeers();
//         if (writeToDisk) {
//             try {
//                 QuorumPeerConfig.writeDynamicConfig(
//                         getNextDynamicConfigFilename(), qv, true);
//            } catch(IOException e){
//                 JulLog.error("Error writing next dynamic config file to disk: ", e.getMessage());
//             }
//         }
//
//      }
//
//     /**
//      * 设置QuorumVerifier
//      *
//      * @param qv qv
//      * @param writeToDisk 写入ToDisk
//      * @return 处理结果
//      */
//     public synchronized QuorumVerifier setQuorumVerifier(QuorumVerifier qv, boolean writeToDisk){
//         if ((quorumVerifier != null) && (quorumVerifier.getVersion() >= qv.getVersion())) {
//             // this is normal. For example - server found out about new config through FastLeaderElection gossiping
//            // and then got the same config in UPTODATE message so its already known
//            JulLog.debug(getId() + " setQuorumVerifier called with known or old config " + qv.getVersion() +
//                    ". Current version: " + quorumVerifier.getVersion());
//            return quorumVerifier;
//         }
//         QuorumVerifier prevQV = quorumVerifier;
//         quorumVerifier = qv;
//         if (lastSeenQuorumVerifier == null || (qv.getVersion() > lastSeenQuorumVerifier.getVersion()))
//             lastSeenQuorumVerifier = qv;
//
//         if (writeToDisk) {
//             // some tests initialize QuorumPeer without a static config file
//             if (configFilename != null) {
//                 try {
//                     String dynamicConfigFilename = makeDynamicConfigFilename(
//                             qv.getVersion());
//                     QuorumPeerConfig.writeDynamicConfig(
//                             dynamicConfigFilename, qv, false);
//                     QuorumPeerConfig.editStaticConfig(configFilename,
//                             dynamicConfigFilename,
//                             needEraseClientInfoFromStaticConfig());
//                 } catch (IOException e) {
//                     JulLog.error("Error closing file: ", e.getMessage());
//                 }
//             } else {
//                 JulLog.info("writeToDisk == true but configFilename == null");
//             }
//         }
//
//         if (qv.getVersion() == lastSeenQuorumVerifier.getVersion()){
//            QuorumPeerConfig.deleteFile( getNextDynamicConfigFilename() );
//         }
//         QuorumServer qs = qv.getAllMembers().get(getId());
//         if (qs!=null){
//             setQuorumAddress(qs.addr);
//             setElectionAddress(qs.electionAddr);
//             setClientAddress(qs.clientAddr);
//         }
//         return prevQV;
//     }
//
//     /**
//      * 构造Dynamic配置文件名
//      *
//      * @param version 版本
//      * @return 结果字符串
//      */
//     private String makeDynamicConfigFilename(long version) {
//         return configFilename + ".dynamic." + Long.toHexString(version);
//     }
//
//     /**
//      * 判断是否needErase客户端信息FromStatic配置
//      *
//      * @return 是否满足条件
//      */
//     private boolean needEraseClientInfoFromStaticConfig() {
//         QuorumServer server = quorumVerifier.getAllMembers().get(getId());
//         return (server != null && server.clientAddr != null);
//     }
//
//     /**
//      * Get an instance of LeaderElection
//      */
//     public Election getElectionAlg(){
//         return electionAlg;
//     }
//
//     /**
//      * Get the synclimit
//      */
//     public int getSyncLimit() {
//         return syncLimit;
//     }
//
//     /**
//      * Set the synclimit
//      *
//      * @param syncLimit sync限制
//      */
//     public void setSyncLimit(int syncLimit) {
//         this.syncLimit = syncLimit;
//     }
//
//
//     /**
//      * The syncEnabled can also be set via a system property.
//      */
//     public static final String SYNC_ENABLED = "zookeeper.observer.syncEnabled";
//
//     /**
//      * Return syncEnabled.
//      *
//      * @return
//      */
//     public boolean getSyncEnabled() {
//         if (System.getProperty(SYNC_ENABLED) != null) {
//             JulLog.info(SYNC_ENABLED + "=" + Boolean.getBoolean(SYNC_ENABLED));
//             return Boolean.getBoolean(SYNC_ENABLED);
//         } else {
//             return syncEnabled;
//         }
//     }
//
//     /**
//      * Set syncEnabled.
//      *
//      * @param syncEnabled syncEnabled
//      */
//     public void setSyncEnabled(boolean syncEnabled) {
//         this.syncEnabled = syncEnabled;
//     }
//
//     /**
//      * Gets the election type
//      */
//     public int getElectionType() {
//         return electionType;
//     }
//
//     /**
//      * Sets the election type
//      *
//      * @param electionType election类型
//      */
//     public void setElectionType(int electionType) {
//         this.electionType = electionType;
//     }
//
//     /**
//      * 获取QuorumListenOnAllIPs
//      *
//      * @return 是否满足条件
//      */
//     public boolean getQuorumListenOnAllIPs() {
//         return quorumListenOnAllIPs;
//     }
//
//     /**
//      * 设置QuorumListenOnAllIPs
//      *
//      * @param quorumListenOnAllIPs quorumListenOnAllIPs
//      */
//     public void setQuorumListenOnAllIPs(boolean quorumListenOnAllIPs) {
//         this.quorumListenOnAllIPs = quorumListenOnAllIPs;
//     }
//
//     /**
//      * 设置连接工厂
//      *
//      * @param cnxnFactory 连接工厂
//      */
//     public void setCnxnFactory(ServerCnxnFactory cnxnFactory) {
//         this.cnxnFactory = cnxnFactory;
//     }
//
//     /**
//      * 设置Secure连接工厂
//      *
//      * @param secureCnxnFactory secure连接工厂
//      */
//     public void setSecureCnxnFactory(ServerCnxnFactory secureCnxnFactory) {
//         this.secureCnxnFactory = secureCnxnFactory;
//     }
//
//     /**
//      * 启动服务端连接工厂
//      */
//     private void startServerCnxnFactory() {
//         if (cnxnFactory != null) {
//             cnxnFactory.start();
//         }
//         if (secureCnxnFactory != null) {
//             secureCnxnFactory.start();
//         }
//     }
//
//     /**
//      * 关闭服务端连接工厂
//      */
//     private void shutdownServerCnxnFactory() {
//         if (cnxnFactory != null) {
//             cnxnFactory.shutdown();
//         }
//         if (secureCnxnFactory != null) {
//             secureCnxnFactory.shutdown();
//         }
//     }
//
//     // Leader and learner will control the zookeeper server and pass it into QuorumPeer.
//     public void setZooKeeperServer(ZooKeeperServer zks) {
//         if (cnxnFactory != null) {
//             cnxnFactory.setZooKeeperServer(zks);
//         }
//         if (secureCnxnFactory != null) {
//             secureCnxnFactory.setZooKeeperServer(zks);
//         }
//     }
//
//     /**
//      * 关闭AllConnections
//      */
//     public void closeAllConnections() {
//         if (cnxnFactory != null) {
//             cnxnFactory.closeAll();
//         }
//         if (secureCnxnFactory != null) {
//             secureCnxnFactory.closeAll();
//         }
//     }
//
//     /**
//      * 获取客户端端口
//      *
//      * @return 获取到的客户端端口
//      */
//     public int getClientPort() {
//         if (cnxnFactory != null) {
//             return cnxnFactory.getLocalPort();
//         }
//         return -1;
//     }
//
//     /**
//      * 设置Txn工厂
//      *
//      * @param factory 工厂
//      */
//     public void setTxnFactory(FileTxnSnapLog factory) {
//         this.logFactory = factory;
//     }
//
//     /**
//      * 获取Txn工厂
//      *
//      * @return 获取到的Txn工厂
//      */
//     public FileTxnSnapLog getTxnFactory() {
//         return this.logFactory;
//     }
//
//     /**
//      * set zk database for this node
//      *
//      * @param database 数据库
//      */
//     public void setZKDatabase(ZKDatabase database) {
//         this.zkDb = database;
//     }
//
//     /**
//      * 获取Zk数据库
//      *
//      * @return 获取到的Zk数据库
//      */
//     protected ZKDatabase getZkDb() {
//         return zkDb;
//     }
//
//     /**
//      * 初始化配置InZK数据库
//      */
//     public synchronized void initConfigInZKDatabase() {
//         if (zkDb != null) zkDb.initConfigInZKDatabase(getQuorumVerifier());
//     }
//
//     /**
//      * 设置Running
//      *
//      * @param running running
//      */
//     public void setRunning(boolean running) {
//         this.running = running;
//     }
//
//     /**
//      * 判断是否为Running
//      *
//      * @return 是否满足条件
//      */
//     public boolean isRunning() {
//         return running;
//     }
//
//     /**
//      * get reference to QuorumCnxManager
//      */
//     public QuorumCnxManager getQuorumCnxManager() {
//         return qcm;
//     }
//     /**
//      * 读取LongFrom文件
//      *
//      * @param name 名称
//      * @return 处理结果
//      * @throws IOException 异常
//      */
//     private long readLongFromFile(String name) throws IOException {
//         File file = new File(logFactory.getSnapDir(), name);
//         BufferedReader br = new BufferedReader(new FileReader(file));
//         String line = "";
//         try {
//             line = br.readLine();
//             return Long.parseLong(line);
//         } catch(NumberFormatException e) {
//             throw new IOException("Found " + line + " in " + file);
//         } finally {
//             br.close();
//         }
//     }
//
//     private long acceptedEpoch = -1;
//     private long currentEpoch = -1;
//
//     public static final String CURRENT_EPOCH_FILENAME = "currentEpoch";
//
//     public static final String ACCEPTED_EPOCH_FILENAME = "acceptedEpoch";
//
// 	/**
// 	 * Write a long value to disk atomically. Either succeeds or an exception
// 	 * is thrown.
// 	 *
// 	 * @param name file name to write the long to
// 	 * @param value the long value to write to the named file
// 	 * @throws IOException if the file cannot be written atomically
// 	 */
//     private void writeLongToFile(String name, final long value) throws IOException {
//         File file = new File(logFactory.getSnapDir(), name);
//         new AtomicFileWritingIdiom(file, new WriterStatement() {
//             @Override
//             public void write(Writer bw) throws IOException {
//                 bw.write(Long.toString(value));
//             }
//         });
//     }
//
//     /**
//      * 获取当前纪元
//      *
//      * @return 获取到的当前纪元
//      * @throws IOException 异常
//      */
//     public long getCurrentEpoch() throws IOException {
//         if (currentEpoch == -1) {
//             currentEpoch = readLongFromFile(CURRENT_EPOCH_FILENAME);
//         }
//         return currentEpoch;
//     }
//
//     /**
//      * 获取Accepted纪元
//      *
//      * @return 获取到的Accepted纪元
//      * @throws IOException 异常
//      */
//     public long getAcceptedEpoch() throws IOException {
//         if (acceptedEpoch == -1) {
//             acceptedEpoch = readLongFromFile(ACCEPTED_EPOCH_FILENAME);
//         }
//         return acceptedEpoch;
//     }
//
//     /**
//      * 设置当前纪元
//      *
//      * @param e 参数
//      * @throws IOException 异常
//      */
//     public void setCurrentEpoch(long e) throws IOException {
//         currentEpoch = e;
//         writeLongToFile(CURRENT_EPOCH_FILENAME, e);
//
//     }
//
//     /**
//      * 设置Accepted纪元
//      *
//      * @param e 参数
//      * @throws IOException 异常
//      */
//     public void setAcceptedEpoch(long e) throws IOException {
//         acceptedEpoch = e;
//         writeLongToFile(ACCEPTED_EPOCH_FILENAME, e);
//     }
//
//     /**
//      * 处理Reconfig
//      *
//      * @param qv qv
//      * @param suggestedLeaderId suggestedLeader标识
//      * @param zxid ZXID
//      * @param restartLE restartLE
//      * @return 是否满足条件
//      */
//     public boolean processReconfig(QuorumVerifier qv, Long suggestedLeaderId, Long zxid, boolean restartLE) {
//        InetSocketAddress oldClientAddr = getClientAddress();
//
//        // update last committed quorum verifier, write the new config to disk
//        // and restart leader election if config changed
//        QuorumVerifier prevQV = setQuorumVerifier(qv, true);
//
//        // There is no log record for the initial config, thus after syncing
//        // with leader
//        // /zookeeper/config is empty! it is also possible that last committed
//        // config is propagated during leader election
//        // without the propagation the corresponding log records.
//        // so we should explicitly do this (this is not necessary when we're
//        // already a Follower/Observer, only
//        // for Learner):
//        initConfigInZKDatabase();
//
//        if (prevQV.getVersion() < qv.getVersion() && !prevQV.equals(qv)) {
//            Map<Long, QuorumServer> newMembers = qv.getAllMembers();
//            updateRemotePeerMXBeans(newMembers);
//            if (restartLE) restartLeaderElection(prevQV, qv);
//
//            QuorumServer myNewQS = newMembers.get(getId());
//            if (myNewQS != null && myNewQS.clientAddr != null
//                    && !myNewQS.clientAddr.equals(oldClientAddr)) {
//                cnxnFactory.reconfigure(myNewQS.clientAddr);
//                updateThreadName();
//            }
//
//            boolean roleChange = updateLearnerType(qv);
//            boolean leaderChange = false;
//            if (suggestedLeaderId != null) {
//                // zxid should be non-null too
//                leaderChange = updateVote(suggestedLeaderId, zxid);
//            } else {
//                long currentLeaderId = getCurrentVote().getId();
//                QuorumServer myleaderInCurQV = prevQV.getVotingMembers().get(currentLeaderId);
//                QuorumServer myleaderInNewQV = qv.getVotingMembers().get(currentLeaderId);
//                leaderChange = (myleaderInCurQV == null || myleaderInCurQV.addr == null ||
//                                myleaderInNewQV == null || !myleaderInCurQV.addr.equals(myleaderInNewQV.addr));
//                // we don't have a designated leader - need to go into leader
//                // election
//                reconfigFlagClear();
//            }
//
//            if (roleChange || leaderChange) {
//                return true;
//            }
//        }
//        return false;
//
//    }
//
//     /**
//      * 更新RemotePeerMXBeans
//      *
//      * @param newMembers newMembers
//      */
//     private void updateRemotePeerMXBeans(Map<Long, QuorumServer> newMembers) {
//         Set<Long> existingMembers = new HashSet<Long>(newMembers.keySet());
//         existingMembers.retainAll(jmxRemotePeerBean.keySet());
//         for (Long id : existingMembers) {
//             RemotePeerBean rBean = jmxRemotePeerBean.get(id);
//             rBean.setQuorumServer(newMembers.get(id));
//         }
//
//         Set<Long> joiningMembers = new HashSet<Long>(newMembers.keySet());
//         joiningMembers.removeAll(jmxRemotePeerBean.keySet());
//         joiningMembers.remove(getId()); // remove self as it is local bean
//         for (Long id : joiningMembers) {
//             QuorumServer qs = newMembers.get(id);
//             RemotePeerBean rBean = new RemotePeerBean(qs);
//             try {
//                 MBeanRegistry.getInstance().register(rBean, jmxQuorumBean);
//                 jmxRemotePeerBean.put(qs.id, rBean);
//             } catch (Exception e) {
//                 JulLog.warn("Failed to register with JMX", e);
//             }
//         }
//
//         Set<Long> leavingMembers = new HashSet<Long>(jmxRemotePeerBean.keySet());
//         leavingMembers.removeAll(newMembers.keySet());
//         for (Long id : leavingMembers) {
//             RemotePeerBean rBean = jmxRemotePeerBean.remove(id);
//             try {
//                 MBeanRegistry.getInstance().unregister(rBean);
//             } catch (Exception e) {
//                 JulLog.warn("Failed to unregister with JMX", e);
//             }
//         }
//     }
//
//    /**
//     * 更新Learner类型
//     *
//     * @param newQV newQV
//     * @return 是否满足条件
//     */
//    private boolean updateLearnerType(QuorumVerifier newQV) {
//        //check if I'm an observer in new config
//        if (newQV.getObservingMembers().containsKey(getId())) {
//            if (getLearnerType()!=LearnerType.OBSERVER){
//                setLearnerType(LearnerType.OBSERVER);
//                JulLog.info("Becoming an observer");
//                reconfigFlagSet();
//                return true;
//            } else {
//                return false;
//            }
//        } else if (newQV.getVotingMembers().containsKey(getId())) {
//            if (getLearnerType()!=LearnerType.PARTICIPANT){
//                setLearnerType(LearnerType.PARTICIPANT);
//                JulLog.info("Becoming a voting participant");
//                reconfigFlagSet();
//                return true;
//            } else {
//                return false;
//            }
//        }
//        // I'm not in the view
//       if (getLearnerType()!=LearnerType.PARTICIPANT){
//           setLearnerType(LearnerType.PARTICIPANT);
//           JulLog.info("Becoming a non-voting participant");
//           reconfigFlagSet();
//           return true;
//       }
//       return false;
//    }
//
//    /**
//     * 更新Vote
//     *
//     * @param designatedLeader designatedLeader
//     * @param zxid ZXID
//     * @return 是否满足条件
//     */
//    private boolean updateVote(long designatedLeader, long zxid){
//        Vote currentVote = getCurrentVote();
//        if (currentVote!=null && designatedLeader != currentVote.getId()) {
//            setCurrentVote(new Vote(designatedLeader, zxid));
//            reconfigFlagSet();
//            JulLog.warn("Suggested leader: " + designatedLeader);
//            return true;
//        }
//        return false;
//    }
//
//     /**
//      * Updates leader election info to avoid inconsistencies when
//      * a new server tries to join the ensemble.
//      *
//      * @param newEpoch new纪元
//      * @see https://issues.apache.org/jira/browse/ZOOKEEPER-1732
//      */
//     protected void updateElectionVote(long newEpoch) {
//         Vote currentVote = getCurrentVote();
//         if (currentVote != null) {
//             setCurrentVote(new Vote(currentVote.getId(),
//                 currentVote.getZxid(),
//                 currentVote.getElectionEpoch(),
//                 newEpoch,
//                 currentVote.getState()));
//         }
//     }
//
//     /**
//      * 更新线程名称
//      */
//     private void updateThreadName() {
//         String plain = cnxnFactory != null ?
//                 cnxnFactory.getLocalAddress() != null ?
//                         cnxnFactory.getLocalAddress().toString() : "disabled" : "disabled";
//         String secure = secureCnxnFactory != null ? secureCnxnFactory.getLocalAddress().toString() : "disabled";
//         setName(String.format(Locale.ROOT, "QuorumPeer[myid=%d](plain=%s)(secure=%s)", getId(), plain, secure));
//     }
// }
