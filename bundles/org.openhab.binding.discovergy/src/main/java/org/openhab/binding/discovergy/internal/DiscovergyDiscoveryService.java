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
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import org.eclipse.jdt.annotation.Nullable;
import org.openhab.binding.discovergy.internal.datamodel.Meter;
import org.openhab.binding.discovergy.internal.handler.MeterHandler;
import org.openhab.binding.discovergy.internal.handler.WebserviceHandler;
import org.openhab.core.config.discovery.AbstractDiscoveryService;
import org.openhab.core.config.discovery.DiscoveryResult;
import org.openhab.core.config.discovery.DiscoveryResultBuilder;
import org.openhab.core.thing.Thing;
import org.openhab.core.thing.ThingTypeUID;
import org.openhab.core.thing.ThingUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The {@link DiscovergyDiscoveryService} is responsible for the discovery of smart meters
 *
 * @author Flole - Initial contribution
 */

public class DiscovergyDiscoveryService extends AbstractDiscoveryService {

    private final Logger logger = LoggerFactory.getLogger(DiscovergyDiscoveryService.class);

    private static final Set<ThingTypeUID> SUPPORTED_THING_TYPES = Collections.unmodifiableSet(
            DiscovergyBindingConstants.SUPPORTED_THING_TYPES_UIDS.stream().collect(Collectors.toSet()));

    private static final int SEARCH_TIME = 10;

    private final WebserviceHandler webserviceHandler;

    public DiscovergyDiscoveryService(WebserviceHandler webserviceHandler) {
        super(SEARCH_TIME);
        this.webserviceHandler = webserviceHandler;
    }

    @Override
    protected void startScan() {
        logger.debug("Starting Scan for things....");
        try {
            Meter[] mtrs = webserviceHandler.getMeters();
            for (Meter mtr : mtrs) {
                if (!meterExists(mtr)) {
                    addMeter(mtr);
                } else {
                    logger.debug("Skipping existing meter {}....", mtr.getId());
                }
            }
        } catch (IOException | InterruptedException | ExecutionException e) {
            logger.debug("Error during getMeters");
        }
    }

    @SuppressWarnings("null")
    private boolean meterExists(Meter mtr) {
        for (Thing thing : webserviceHandler.getThing().getThings()) {
            if (thing.getHandler() != null) {
                if (((MeterHandler) thing.getHandler()).getMeterID().equals(mtr.getId())) {
                    return true;
                }
            }
        }
        return false;
    }

    private void addMeter(Meter mtr) {

        ThingUID bridgeUID = webserviceHandler.getThing().getUID();
        ThingUID thingUID = getThingUID(mtr);
        ThingTypeUID thingTypeUID = getThingTypeUID(mtr);

        if (thingUID != null && thingTypeUID != null) {
            Map<String, Object> properties = new HashMap<>();
            String uniqueID = mtr.getId();
            if (uniqueID != null) {
                properties.put(DiscovergyBindingConstants.UNIQUE_ID, uniqueID);
            }
            DiscoveryResult discoveryResult = DiscoveryResultBuilder.create(thingUID).withThingType(thingTypeUID)
                    .withProperties(properties).withBridge(bridgeUID)
                    .withRepresentationProperty(DiscovergyBindingConstants.UNIQUE_ID).withLabel(mtr.getName()).build();

            thingDiscovered(discoveryResult);
        }
    }

    private @Nullable ThingUID getThingUID(Meter mtr) {
        ThingUID bridgeUID = webserviceHandler.getThing().getUID();
        ThingTypeUID thingTypeUID = getThingTypeUID(mtr);

        if (thingTypeUID != null && getSupportedThingTypes().contains(thingTypeUID)) {
            return new ThingUID(thingTypeUID, bridgeUID, mtr.getId());
        } else {
            return null;
        }
    }

    private @Nullable ThingTypeUID getThingTypeUID(Meter mtr) {
        return DiscovergyBindingConstants.THING_TYPE_ELECTRICITY_METER;
    }

    @Override
    protected synchronized void stopScan() {
        logger.debug("Stopped scan for things");
        super.stopScan();
        removeOlderResults(getTimestampOfLastScan());
    }

    @Override
    public Set<ThingTypeUID> getSupportedThingTypes() {
        return SUPPORTED_THING_TYPES;
    }
}
