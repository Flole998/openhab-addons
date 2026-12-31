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

import java.util.Collections;
import java.util.Set;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.openhab.core.thing.ThingTypeUID;

/**
 * The {@link DiscovergyBindingConstants} class defines common constants, which are
 * used across the whole binding.
 *
 * @author Flole - Initial contribution
 */
@NonNullByDefault
public class DiscovergyBindingConstants {

    static final String BINDING_ID = "discovergy";

    // List of all Thing Type UIDs
    public static final ThingTypeUID THING_TYPE_ELECTRICITY_METER = new ThingTypeUID(BINDING_ID, "electricitymeter");
    public static final ThingTypeUID BRIDGE_THING_TYPE = new ThingTypeUID(BINDING_ID, "webservice");

    public static final Set<ThingTypeUID> BRIDGE_THING_TYPES_UIDS = Collections.singleton(BRIDGE_THING_TYPE);
    public static final Set<ThingTypeUID> SUPPORTED_THING_TYPES_UIDS = Collections
            .singleton(THING_TYPE_ELECTRICITY_METER);

    // List of all Channel ids
    public static final String CHANNEL_CURRENT_POWER = "current_power";
    public static final String CHANNEL_CURRENT_POWER_L1 = "current_power_l1";
    public static final String CHANNEL_CURRENT_POWER_L2 = "current_power_l2";
    public static final String CHANNEL_CURRENT_POWER_L3 = "current_power_l3";

    public static final String CHANNEL_CURRENT_READING = "current_reading";

    public static final String CHANNEL_LAST_MEASUREMENT = "last_measurement";

    // config
    public static final String CONFIG_EMAIL = "email";
    public static final String CONFIG_PASSWORD = "password";
    public static final String CONFIG_REFRESH = "refresh";
    public static final String CONFIG_METER_ID = "meterid";

    // config property
    public static final String UNIQUE_ID = "uniqueId";
}
