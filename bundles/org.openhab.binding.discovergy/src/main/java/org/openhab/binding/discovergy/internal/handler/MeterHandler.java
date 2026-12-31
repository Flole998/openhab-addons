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

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.TimeZone;

import org.openhab.binding.discovergy.internal.DiscovergyBindingConstants;
import org.openhab.binding.discovergy.internal.datamodel.Readings;
import org.openhab.core.config.core.Configuration;
import org.openhab.core.library.types.DateTimeType;
import org.openhab.core.library.types.DecimalType;
import org.openhab.core.thing.Bridge;
import org.openhab.core.thing.ChannelUID;
import org.openhab.core.thing.Thing;
import org.openhab.core.thing.ThingStatus;
import org.openhab.core.thing.ThingStatusDetail;
import org.openhab.core.thing.binding.BaseThingHandler;
import org.openhab.core.types.Command;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The {@link MeterHandler} is responsible for handling commands, which are
 * sent to one of the channels.
 *
 * @author Flole - Initial contribution
 */
public class MeterHandler extends BaseThingHandler {

    private final Logger logger = LoggerFactory.getLogger(MeterHandler.class);

    String meterID;

    public MeterHandler(Thing thing) {
        super(thing);
    }

    @Override
    public void handleCommand(ChannelUID channelUID, Command command) {
    }

    @Override
    public void initialize() {
        logger.debug("Initializing Discovergy handler '{}'", getThing().getUID());
        Configuration config = getThing().getConfiguration();
        setMeterID((String) config.get(DiscovergyBindingConstants.CONFIG_METER_ID));

        Bridge b = this.getBridge();
        if (b == null) {
            updateStatus(ThingStatus.OFFLINE, ThingStatusDetail.BRIDGE_OFFLINE,
                    "Could not find bridge. Did you select one?");
        }

        updateStatus(ThingStatus.UNKNOWN);

        logger.debug("Finished initializing!");
    }

    private void setMeterID(String meterID) {
        this.meterID = meterID;
    }

    public void setStatus(ThingStatus status) {
        updateStatus(status);
    }

    public String getMeterID() {
        return meterID;
    }

    public void updateData(Readings readings) {
        Map<String, Long> data = readings.getValues();

        if (data.get("power") != null) {
            DecimalType power = new DecimalType((float) data.get("power") / 1000);
            updateState(DiscovergyBindingConstants.CHANNEL_CURRENT_POWER, power);
        }

        if (data.get("power1") != null) {
            DecimalType power1 = new DecimalType((float) data.get("power1") / 1000);
            updateState(DiscovergyBindingConstants.CHANNEL_CURRENT_POWER_L1, power1);
        }

        if (data.get("power2") != null) {
            DecimalType power2 = new DecimalType((float) data.get("power2") / 1000);
            updateState(DiscovergyBindingConstants.CHANNEL_CURRENT_POWER_L2, power2);
        }

        if (data.get("power3") != null) {
            DecimalType power3 = new DecimalType((float) data.get("power3") / 1000);
            updateState(DiscovergyBindingConstants.CHANNEL_CURRENT_POWER_L3, power3);
        }

        if (data.get("energy") != null) {
            DecimalType reading = new DecimalType((double) data.get("energy") / 10000000000F);
            updateState(DiscovergyBindingConstants.CHANNEL_CURRENT_READING, reading);
        }

        ZonedDateTime zoned = ZonedDateTime.ofInstant(Instant.ofEpochMilli(readings.getTime()),
                TimeZone.getDefault().toZoneId());
        updateState(DiscovergyBindingConstants.CHANNEL_LAST_MEASUREMENT, new DateTimeType(zoned));
    }
}
