/**
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.zookeeper.cli;

import java.util.Locale;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.apache.commons.cli.Parser;
import org.apache.commons.cli.PosixParser;
import org.apache.zookeeper.KeeperException;
import org.apache.zookeeper.data.Stat;
import org.apache.zookeeper.server.quorum.QuorumPeerConfig;

import java.io.FileInputStream;
import java.util.Properties;

/**
 * reconfig command for cli
 */
public class ReconfigCommand extends CliCommand {

    private static Options options = new Options();

    /* joining - comma separated list of server config strings for servers to be added to the ensemble.
     * Each entry is identical in syntax as it would appear in a configuration file. Only used for
     * incremental reconfigurations.
     */
    private String joining;

    /* leaving - comma separated list of server IDs to be removed from the ensemble. Only used for
     * incremental reconfigurations.
     */
    private String leaving;

    /* members - comma separated list of new membership information (e.g., contents of a membership
     * configuration file) - for use only with a non-incremental reconfiguration. This may be specified
     * manually via the -members flag or it will automatically be filled in by reading the contents
     * of an actual configuration file using the -file flag.
     */
    private String members;

    /* version - version of config from which we want to reconfigure - if current config is different
     * reconfiguration will fail. Should be ommitted from the CLI to disable this option.
     */
    long version = -1;
    private CommandLine cl;

    {
        options.addOption("s", false, "stats");
        options.addOption("v", true, "required current config version");
        options.addOption("file", true, "path of config file to parse for membership");
        options.addOption("members", true, "comma-separated list of config strings for " +
        		"non-incremental reconfig");
        options.addOption("add", true, "comma-separated list of config strings for " +
        		"new servers");
        options.addOption("remove", true, "comma-separated list of server IDs to remove");
    }

    /**
     * 构造ReconfigCommand实例
     */
    public ReconfigCommand() {
        super("reconfig", "[-s] " +
        		"[-v version] " +
        		"[[-file path] | " +
        		"[-members serverID=host:port1:port2;port3[,...]*]] | " +
        		"[-add serverId=host:port1:port2;port3[,...]]* " +
        		"[-remove serverId[,...]*]");
    }

    @Override
    public CliCommand parse(String[] cmdArgs) throws ParseException {
        joining = null;
        leaving = null;
        members = null;
        Parser parser = new PosixParser();
        cl = parser.parse(options, cmdArgs);
        if (!(cl.hasOption("file") || cl.hasOption("members")) && !cl.hasOption("add") && !cl.hasOption("remove")) {
            throw new ParseException(getUsageStr());
        }
        if (cl.hasOption("v")) {
            try{
                version = Long.parseLong(cl.getOptionValue("v"), 16);
            } catch (NumberFormatException e){
                throw new ParseException("-v must be followed by a long (configuration version)");
            }
        } else {
            version = -1;
        }

        // Simple error checking for conflicting modes
        if ((cl.hasOption("file") || cl.hasOption("members")) && (cl.hasOption("add") || cl.hasOption("remove"))) {
            throw new ParseException("Can't use -file or -members together with -add or -remove (mixing incremental" +
            		" and non-incremental modes is not allowed)");
        }
        if (cl.hasOption("file") && cl.hasOption("members"))
        {
            throw new ParseException("Can't use -file and -members together (conflicting non-incremental modes)");
        }

        // Set the joining/leaving/members values based on the mode we're in
        if (cl.hasOption("add")) {
           joining = cl.getOptionValue("add").toLowerCase(Locale.ROOT);
        }
        if (cl.hasOption("remove")) {
           leaving = cl.getOptionValue("remove").toLowerCase(Locale.ROOT);
        }
        if (cl.hasOption("members")) {
           members = cl.getOptionValue("members").toLowerCase(Locale.ROOT);
        }
        if (cl.hasOption("file")) {
            try {
                FileInputStream inConfig = new FileInputStream(cl.getOptionValue("file"));
                Properties dynamicCfg = new Properties();
                try {
                    dynamicCfg.load(inConfig);
                } finally {
                    inConfig.close();
                }
                //check that membership makes sense; leader will make these checks again
                //don't check for leader election ports since
                //client doesn't know what leader election alg is used
                java.lang.reflect.Method parseMethod = null;
                for (java.lang.reflect.Method m : QuorumPeerConfig.class.getMethods()) {
                    if (!m.getName().equals("parseDynamicConfig")) continue;
                    Class<?>[] ps = m.getParameterTypes();
                    if (ps.length == 4 && ps[0] == Properties.class) { parseMethod = m; break; }
                    if (ps.length == 5 && ps[0] == Properties.class) { parseMethod = m; }
                }
                if (parseMethod == null) throw new NoSuchMethodException("parseDynamicConfig");
                Object parsed = parseMethod.getParameterCount() == 4
                        ? parseMethod.invoke(null, dynamicCfg, 0, true, false)
                        : parseMethod.invoke(null, dynamicCfg, 0, true, false, null);
                members = parsed == null ? "" : parsed.toString();
            } catch (Exception e) {
                throw new ParseException("Error processing " + cl.getOptionValue("file") + e.getMessage());
            }
        }
        return this;
    }

    @Override
    public boolean exec() throws KeeperException, InterruptedException {
        try {
            Stat stat = new Stat();
            java.lang.reflect.Method reconfigMethod = null;
            for (java.lang.reflect.Method m : zk.getClass().getMethods()) {
                if (!m.getName().equals("reconfig") || m.getParameterCount() != 5) continue;
                Class<?>[] ps = m.getParameterTypes();
                if (ps[0] == String.class && ps[1] == String.class && ps[2] == String.class
                        && ps[3] == long.class && ps[4] == Stat.class) { reconfigMethod = m; break; }
            }
            if (reconfigMethod == null) throw new KeeperException.UnimplementedException();
            byte[] curConfig;
            try {
                curConfig = (byte[]) reconfigMethod.invoke(zk, joining, leaving, members, version, stat);
            } catch (ReflectiveOperationException ex) {
                throw new KeeperException.UnimplementedException();
            }
            out.println("Committed new configuration:\n" + new String(curConfig));

            if (cl.hasOption("s")) {
                new StatPrinter(out).print(stat);
            }
        } catch (KeeperException ex) {
            err.println(ex.getMessage());
        }
        return false;
    }
}
