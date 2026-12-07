/*
 * Copyright 2008-present MongoDB, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.mongodb.internal.dns;

import cn.oyzh.common.util.CollectionUtil;

import java.util.Locale;

import com.mongodb.MongoConfigurationException;
import com.mongodb.lang.Nullable;
import com.mongodb.spi.dns.DnsClient;
import com.mongodb.spi.dns.DnsClientProvider;
import com.mongodb.spi.dns.DnsWithResponseCodeException;

import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;
import java.util.stream.StreamSupport;

import static java.lang.String.format;
import static java.util.Arrays.asList;

/**
 * Utility class for resolving SRV and TXT records.
 *
 * <p>This class is not part of the public API and may be removed or changed at any time</p>
 */
public final class DefaultDnsResolver implements DnsResolver {

    private static final DnsClient DEFAULT_DNS_CLIENT;

    static {
        DEFAULT_DNS_CLIENT = StreamSupport.stream(ServiceLoader.load(DnsClientProvider.class).spliterator(), false)
                .findFirst()
                .map(DnsClientProvider::create)
                .orElse(new JndiDnsClient());
    }

    private final DnsClient dnsClient;

    /**
     * 构造DefaultDnsResolver实例
     */
    public DefaultDnsResolver() {
        this(DEFAULT_DNS_CLIENT);
    }

    /**
     * 构造DefaultDnsResolver实例
     *
     * @param dnsClient dns客户端
     */
    public DefaultDnsResolver(@Nullable final DnsClient dnsClient) {
        this.dnsClient = dnsClient == null ? DEFAULT_DNS_CLIENT : dnsClient;
    }

    @Override
    public List<String> resolveHostFromSrvRecords(final String srvHost, final String srvServiceName) {
        String srvHostDomain = srvHost.substring(srvHost.indexOf('.') + 1);
        List<String> srvHostDomainParts = asList(srvHostDomain.split("\\."));
        List<String> hosts = new ArrayList<>();
        String resourceName = "_" + srvServiceName + "._tcp." + srvHost;
        try {
            List<String> srvAttributeValues = dnsClient.getResourceRecordData(resourceName, "SRV");
            if (CollectionUtil.isEmpty(srvAttributeValues)) {
                throw new MongoConfigurationException(format(Locale.ROOT, "No SRV records available for '%s'.", resourceName));
            }

            for (String srvRecord : srvAttributeValues) {
                String[] split = srvRecord.split(" ");
                String resolvedHost = split[3].endsWith(".") ? split[3].substring(0, split[3].length() - 1) : split[3];
                String resolvedHostDomain = resolvedHost.substring(resolvedHost.indexOf('.') + 1);
                if (!sameParentDomain(srvHostDomainParts, resolvedHostDomain)) {
                    throw new MongoConfigurationException(
                            format(Locale.ROOT, "The SRV host name '%s' resolved to a host '%s 'that is not in a sub-domain of the SRV host.",
                                    srvHost, resolvedHost));
                }
                hosts.add(resolvedHost + ":" + split[2]);
            }

        } catch (Exception e) {
            throw new MongoConfigurationException(format(Locale.ROOT, "Failed looking up SRV record for '%s'.", resourceName), e);
        }
        return hosts;
    }

    /**
     * 判断是否same父级Domain
     *
     * @param srvHostDomainParts srv主机DomainParts
     * @param resolvedHostDomain resolved主机Domain
     * @return 是否满足条件
     */
    private static boolean sameParentDomain(final List<String> srvHostDomainParts, final String resolvedHostDomain) {
        List<String> resolvedHostDomainParts = asList(resolvedHostDomain.split("\\."));
        if (srvHostDomainParts.size() > resolvedHostDomainParts.size()) {
            return false;
        }
        return resolvedHostDomainParts.subList(resolvedHostDomainParts.size() - srvHostDomainParts.size(), resolvedHostDomainParts.size())
                .equals(srvHostDomainParts);
    }

    @Override
    public String resolveAdditionalQueryParametersFromTxtRecords(final String host) {
        try {
            List<String> attributeValues = dnsClient.getResourceRecordData(host, "TXT");
            if (CollectionUtil.isEmpty(attributeValues)) {
                return "";
            }
            if (attributeValues.size() > 1) {
                throw new MongoConfigurationException(format(Locale.ROOT, "Multiple TXT records found for host '%s'.  Only one is permitted",
                        host));
            }
            // Remove all space characters, as the DNS resolver for TXT records inserts a space character
            // between each character-string in a single TXT record.  That whitespace is spurious in
            // this context and must be removed
            return attributeValues.get(0).replaceAll("\\s", "");
        } catch (DnsWithResponseCodeException e) {
            // ignore NXDomain error (error code 3, "Non-Existent Domain)
            if (e.getResponseCode() != 3) {
                throw new MongoConfigurationException("Failed looking up TXT record for host " + host, e);
            }
            return "";
        } catch (Exception e) {
            throw new MongoConfigurationException("Failed looking up TXT record for host " + host, e);
        }
    }
}
