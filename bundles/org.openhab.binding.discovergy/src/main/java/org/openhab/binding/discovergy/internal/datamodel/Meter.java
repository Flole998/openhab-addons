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

package org.openhab.binding.discovergy.internal.datamodel;

/**
 * The {@link Meter} contains the data model for meters returned by the API
 *
 * @author Flole - Initial contribution
 */
public class Meter {

    String meterId;
    String manufacturerId;
    String serialNumber;
    String fullSerialNumber;
    Location location;
    String administrationNumber;
    String type;
    String measurementType;
    String loadProfileType;
    int scalingFactor;
    int currentScalingFactor;
    int voltageScalingFactor;
    int internalMeters;
    long firstMeasurementTime;
    long lastMeasurementTime;

    public String getName() {
        StringBuilder sb = new StringBuilder();
        sb.append(measurementType.substring(0, 1).toUpperCase());
        sb.append(measurementType.substring(1).toLowerCase());
        sb.append(" ");
        sb.append(location.street);
        sb.append(" ");
        sb.append(location.streetNumber);
        sb.append(", ");
        sb.append(location.city);
        return sb.toString();
    }

    public String getId() {
        return meterId;
    }
}

/**
 * The {@link Location} contains the data model for locations returned by the API
 *
 * @author Flole - Initial contribution
 */
class Location {
    String street;
    String streetNumber;
    String zip;
    String city;
    String country;
}
