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
package org.openhab.binding.discovergy.internal.handler;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import org.openhab.binding.discovergy.internal.DiscovergyApiClient;
import org.openhab.binding.discovergy.internal.DiscovergyBindingConstants;
import org.openhab.binding.discovergy.internal.datamodel.Meter;
import org.openhab.binding.discovergy.internal.datamodel.Readings;
import org.openhab.core.config.core.Configuration;
import org.openhab.core.thing.Bridge;
import org.openhab.core.thing.ChannelUID;
import org.openhab.core.thing.Thing;
import org.openhab.core.thing.ThingStatus;
import org.openhab.core.thing.ThingStatusDetail;
import org.openhab.core.thing.binding.BaseBridgeHandler;
import org.openhab.core.types.Command;
import org.osgi.framework.FrameworkUtil;
import org.osgi.framework.Version;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Verb;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

/**
 * The {@link WebserviceHandler} is responsible for handling commands, which are
 * sent to one of the channels.
 *
 * @author Flole - Initial contribution
 */
public class WebserviceHandler extends BaseBridgeHandler {

    private final Logger logger = LoggerFactory.getLogger(WebserviceHandler.class);
    private String email;
    private String password;
    private String userAgent;
    private int refreshInterval;
    private DiscovergyApiClient apiClient;
    final Gson gson = new Gson();

    private Configuration config;

    private ScheduledFuture<?> pollingJob;

    public WebserviceHandler(Bridge bridge) {
        super(bridge);
    }

    @Override
    public void initialize() {
        logger.debug("Start initializing bridge!");
        config = getThing().getConfiguration();
        setEmail((String) config.get(DiscovergyBindingConstants.CONFIG_EMAIL));
        setPassword((String) config.get(DiscovergyBindingConstants.CONFIG_PASSWORD));
        setRefreshInterval(((BigDecimal) config.get(DiscovergyBindingConstants.CONFIG_REFRESH)).intValue());

        // set the UserAgent, this string is used by DiscovergyService
        // to set a custom UserAgent for the WebRequest
        StringBuilder sb = new StringBuilder();
        sb.append("openHAB Discovergy Binding (Version: ");
        Version version = FrameworkUtil.getBundle(this.getClass()).getVersion();
        sb.append(version.toString());
        sb.append(")");
        userAgent = sb.toString();

        updateStatus(ThingStatus.UNKNOWN);

        // Example for background initialization:
        scheduler.execute(() -> {
            try {
                apiClient = new DiscovergyApiClient(email, password, userAgent, false);
                logger.debug("Got API Client for {}", email);
            } catch (RuntimeException | IOException | InterruptedException | ExecutionException r) {
                logger.error("Failed getting API Client for {} due to ", email, r);
            }

            if (apiClient != null) {
                int pollingPeriod = this.getRefreshInterval();
                pollingJob = scheduler.scheduleWithFixedDelay(() -> {
                    logger.debug("Try to refresh data");
                    for (Thing thing : getThing().getThings()) {
                        MeterHandler mtr = (MeterHandler) thing.getHandler();
                        if (mtr != null) {
                            logger.debug("Refreshing meter {}", mtr.getMeterID());
                            try {
                                Readings data = readMeter(mtr.getMeterID());
                                mtr.updateData(data);
                                mtr.setStatus(ThingStatus.ONLINE);
                            } catch (RuntimeException r) {
                                if (r.getMessage() != null && r.getMessage().equals("401")) {
                                    try {
                                        apiClient = new DiscovergyApiClient(email, password, userAgent, true);
                                        logger.debug("Got API Client for {}", email);
                                    } catch (RuntimeException | IOException | InterruptedException
                                            | ExecutionException f) {
                                        logger.error("Failed getting API Client for {} due to ", email, f);
                                    }
                                } else {
                                    logger.error(
                                            "Caught exception in ScheduledExecutorService of BridgeHandler. RuntimeException: ",
                                            r);
                                    mtr.setStatus(ThingStatus.OFFLINE);
                                }
                            } catch (IOException | InterruptedException | ExecutionException r) {
                                logger.error(
                                        "Caught exception in ScheduledExecutorService of BridgeHandler. Exception: ",
                                        r);
                                mtr.setStatus(ThingStatus.OFFLINE);
                            }
                        }
                    }
                }, pollingPeriod, pollingPeriod, TimeUnit.SECONDS);
                logger.debug("Refresh job scheduled to run every {} seconds for '{}'", pollingPeriod,
                        getThing().getUID());
                updateStatus(ThingStatus.ONLINE);
            } else {
                updateStatus(ThingStatus.OFFLINE, ThingStatusDetail.CONFIGURATION_ERROR, "Login failed");
            }
        });

        logger.debug("Finished initializing!");
    }

    public Meter[] getMeters() throws IOException, InterruptedException, ExecutionException {
        if (apiClient == null) {
            return null;
        }
        OAuthRequest request = apiClient.createRequest(Verb.GET, "/meters");
        request.addHeader("Content-Type", "application/json");
        String content = apiClient.executeRequest(request, 200).getBody();
        logger.debug("Read meterlist: {}", content);
        return gson.fromJson(content, new TypeToken<Meter[]>() {
        }.getType());
    }

    public String[] getFields(String meterID) throws IOException, InterruptedException, ExecutionException {
        if (apiClient == null) {
            return null;
        }
        OAuthRequest request = apiClient.createRequest(Verb.GET, "/field_names?meterId=" + meterID);
        String content = apiClient.executeRequest(request, 200).getBody();
        logger.debug("Read Fields: {}", content);
        return gson.fromJson(content, new TypeToken<String[]>() {
        }.getType());
    }

    public Readings readMeter(String meterID) throws IOException, InterruptedException, ExecutionException {
        if (apiClient == null) {
            return null;
        }
        logger.debug("Reading from meter {}...", meterID);
        OAuthRequest request = apiClient.createRequest(Verb.GET, "/last_reading?meterId=" + meterID);
        String content = apiClient.executeRequest(request, 200).getBody();
        logger.debug("Read from Meter ID {} succesfull: {}", meterID, content);
        return gson.fromJson(content, Readings.class);
    }

    @Override
    public void dispose() {
        if (pollingJob != null) {
            pollingJob.cancel(true);
        }
    }

    @Override
    public void handleCommand(ChannelUID arg0, Command arg1) {
        // no commands, nothing to do
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String username) {
        this.email = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getRefreshInterval() {
        return refreshInterval;
    }

    public void setRefreshInterval(int refreshInterval) {
        this.refreshInterval = refreshInterval;
    }

    public String getUserAgent() {
        return userAgent;
    }
}
