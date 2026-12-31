/*
 * Copyright (c) 2010-2026 Contributors to the openHAB project
 *
 * See the NOTICE file(s) distributed with this work for additional
 * information.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 */

package org.openhab.binding.discovergy.internal;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

import com.github.scribejava.core.builder.api.DefaultApi10a;
import com.github.scribejava.core.model.OAuth1RequestToken;

/**
 * API implementation based on (<a href="https://api.inexogy.com/docs/">https://api.inexogy.com/docs/</a>)
 *
 * @author Discovergy GmbH - Initial contribution
 */

public class DiscovergyApi extends DefaultApi10a {

    private final String baseAddress;
    private final String user;
    private final String password;

    public DiscovergyApi(String user, String password) {
        this("https://api.inexogy.com/public/v1", user, password);
    }

    public DiscovergyApi(String baseAddress, String user, String password) {
        this.baseAddress = baseAddress;
        this.user = user;
        this.password = password;
    }

    public String getBaseAddress() {
        return baseAddress;
    }

    public String getUser() {
        return user;
    }

    @Override
    public String getRequestTokenEndpoint() {
        return baseAddress + "/oauth1/request_token";
    }

    @Override
    public String getAccessTokenEndpoint() {
        return baseAddress + "/oauth1/access_token";
    }

    @Override
    public String getAuthorizationUrl(OAuth1RequestToken requestToken) {
        try {
            return baseAddress + "/oauth1/authorize?oauth_token=" + requestToken.getToken() + "&email="
                    + URLEncoder.encode(user, UTF_8.name()) + "&password=" + URLEncoder.encode(password, UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected String getAuthorizationBaseUrl() {
        return baseAddress;
    }
}
