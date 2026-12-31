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

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.model.OAuth1AccessToken;
import com.github.scribejava.core.model.OAuth1RequestToken;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.core.oauth.OAuth10aService;
import com.github.scribejava.core.utils.StreamUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

/**
 * Client for the Discovergy API (<a href="https://api.inexogy.com/docs/">https://api.inexogy.com/docs/</a>)
 *
 * @author Discovergy GmbH - Initial contribution
 */
public class DiscovergyApiClient {

    private final static Logger logger = LoggerFactory.getLogger(DiscovergyApiClient.class);

    /**
     * Unique client id
     */
    private final String clientId;

    private final DiscovergyApi api;

    private static OAuth10aService authenticationService = null;
    private final OAuth1AccessToken accessToken;

    private final Gson gson = new Gson();

    public DiscovergyApiClient(String email, String password, String clientId, boolean force)
            throws InterruptedException, ExecutionException, IOException {
        this(new DiscovergyApi(email, password), clientId, force);
    }

    public DiscovergyApiClient(DiscovergyApi api, String clientId, boolean force)
            throws InterruptedException, ExecutionException, IOException {
        this.api = api;
        this.clientId = clientId;
        if (authenticationService == null || force) {
            try {
                Map<String, String> consumerTokenEntries = getConsumerToken();
                authenticationService = new ServiceBuilder(consumerTokenEntries.get("key"))
                        .apiSecret(consumerTokenEntries.get("secret")).build(api);
            } catch (Exception e) {
                if (authenticationService == null) {
                    throw e;
                }
            }
        }
        OAuth1RequestToken requestToken = authenticationService.getRequestToken();
        String authorizationURL = authenticationService.getAuthorizationUrl(requestToken);
        String verifier = authorize(authorizationURL);
        accessToken = authenticationService.getAccessToken(requestToken, verifier);
    }

    public DiscovergyApi getApi() {
        return api;
    }

    public OAuthRequest createRequest(Verb verb, String endpoint)
            throws InterruptedException, ExecutionException, IOException {
        return new OAuthRequest(verb, api.getBaseAddress() + endpoint);
    }

    public Response executeRequest(OAuthRequest request) throws InterruptedException, ExecutionException, IOException {
        authenticationService.signRequest(accessToken, request);
        return authenticationService.execute(request);
    }

    public Response executeRequest(OAuthRequest request, int expectedStatusCode)
            throws InterruptedException, ExecutionException, IOException {
        Response response = executeRequest(request);
        int respcode = response.getCode();
        if (respcode != expectedStatusCode) {
            response.close();
            throw new RuntimeException("" + respcode);
        }
        return response;
    }

    private Map<String, String> getConsumerToken() throws IOException {
        logger.debug("calling consumer_token API as {}", clientId);
        byte[] rawRequest = ("client=" + clientId).getBytes(StandardCharsets.UTF_8);
        HttpURLConnection connection = getConnection(api.getBaseAddress() + "/oauth1/consumer_token", "POST", true,
                true);
        connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=utf-8");
        connection.setRequestProperty("Content-Length", Integer.toString(rawRequest.length));
        connection.connect();
        connection.getOutputStream().write(rawRequest);
        connection.getOutputStream().flush();
        String content = StreamUtils.getStreamContents(connection.getInputStream());
        connection.disconnect();
        logger.debug("consumer_token API returned {}", content);
        Map<String, Object> objmap = gson.fromJson(content, new TypeToken<Map<String, Object>>() {
        }.getType());
        Map<String, String> stringmap = new HashMap<>();
        for (Map.Entry<String, Object> entry : objmap.entrySet()) {
            if (entry.getKey() instanceof String && entry.getValue() instanceof String) {
                stringmap.put(entry.getKey(), (String) entry.getValue());
            }
        }
        return stringmap;
    }

    private static String authorize(String authorizationURL) throws IOException {
        HttpURLConnection connection = getConnection(authorizationURL, "GET", true, false);
        connection.connect();
        String content = StreamUtils.getStreamContents(connection.getInputStream());
        connection.disconnect();
        logger.debug("authorize API returned {}", content);
        return content.substring(content.indexOf('=') + 1);
    }

    private static HttpURLConnection getConnection(String rawURL, String method, boolean doInput, boolean doOutput)
            throws IOException {
        URL url = new URL(rawURL);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setDoInput(doInput);
        connection.setDoOutput(doOutput);
        connection.setRequestMethod(method);
        connection.setRequestProperty("Accept", "*");
        connection.setInstanceFollowRedirects(false);
        connection.setRequestProperty("charset", "utf-8");
        connection.setUseCaches(false);
        return connection;
    }
}
