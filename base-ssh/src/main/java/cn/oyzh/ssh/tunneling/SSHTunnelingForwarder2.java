package cn.oyzh.ssh.tunneling;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.ssh.SSHException;
import cn.oyzh.ssh.SSHForwarder2;
import cn.oyzh.ssh.domain.SSHTunneling;
import org.apache.sshd.client.session.ClientSession;
import org.apache.sshd.common.util.net.SshdSocketAddress;

import java.io.IOException;
import java.util.List;

/**
 * ssh隧道转发器
 *
 * @author oyzh
 * @since 2024-10-18
 */
public class SSHTunnelingForwarder2 extends SSHForwarder2 {

    /**
     * 端口转发
     *
     * @param tunnelings ssh隧道信息
     * @param session    ssh会话
     * @throws SSHException ssh异常
     */
    public void forward(List<? extends SSHTunneling> tunnelings, ClientSession session) throws SSHException {
        if (CollectionUtil.isNotEmpty(tunnelings)) {
            try {
                for (SSHTunneling tunneling : tunnelings) {
                    if (tunneling.isLocalType()) {
                        int remotePort = tunneling.getRemotePort();
                        SshdSocketAddress local = new SshdSocketAddress(tunneling.getLocalHost(), tunneling.getLocalPort());
                        SshdSocketAddress remote = new SshdSocketAddress(tunneling.getRemoteHost(), tunneling.getRemotePort());
                        SshdSocketAddress address = session.startLocalPortForwarding(local, remote);
                        JulLog.info("Local port forwarding established, local port: {}, remote port: {}, tunneling: {}", address.getPort(), remotePort, tunneling);
                    } else if (tunneling.isRemoteType()) {
                        int localPort = tunneling.getLocalPort();
                        int remotePort = tunneling.getRemotePort();
                        SshdSocketAddress local = new SshdSocketAddress(tunneling.getLocalHost(), tunneling.getLocalPort());
                        SshdSocketAddress remote = new SshdSocketAddress(tunneling.getRemoteHost(), tunneling.getRemotePort());
                        session.startRemotePortForwarding(remote, local);
                        JulLog.info("Remote port forwarding established, local port: {}, remote port: {}, tunneling: {}", localPort, remotePort, tunneling);
                    } else if (tunneling.isDynamicType()) {
                        int localPort = tunneling.getLocalPort();
                        SshdSocketAddress local = new SshdSocketAddress(tunneling.getLocalHost(), tunneling.getLocalPort());
                        session.startDynamicPortForwarding(local);
                        JulLog.info("Dynamic port forwarding established, local port: {}, tunneling: {}", localPort, tunneling);
                    }
                    this.sessions.add(session);
                }
            } catch (IOException ex) {
                throw new SSHException(ex);
            }
        }
    }
}
