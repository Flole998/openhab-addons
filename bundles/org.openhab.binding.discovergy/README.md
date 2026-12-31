# Discovergy Binding

This binding integrates smart electricity meters operated through the [Discovergy](https://www.discovergy.com/) (inexogy) web service.
It connects to the Discovergy API using your account credentials, discovers the meters linked to the account, and exposes their live readings as channels.

## Supported Things

| Thing                | Type   | Description                                                             |
|----------------------|--------|-------------------------------------------------------------------------|
| `webservice`         | Bridge | Connection to the Discovergy web service for a single account.          |
| `electricitymeter`   | Thing  | A smart electricity meter reported by the account.                      |

## Discovery

Once a `webservice` bridge is configured and online, the electricity meters of the account are discovered automatically and added to the inbox.
Meters that are already configured as things are skipped.

## Thing Configuration

### `webservice` Bridge

| Parameter  | Type    | Required | Default | Description                                   |
|------------|---------|----------|---------|-----------------------------------------------|
| `email`    | text    | yes      |         | E-mail address of the Discovergy account.     |
| `password` | text    | yes      |         | Password of the Discovergy account.           |
| `refresh`  | integer | yes      | 60      | Refresh interval in seconds (minimum 1).      |

### `electricitymeter` Thing

| Parameter | Type | Required | Description                         |
|-----------|------|----------|-------------------------------------|
| `meterid` | text | yes      | Smart-Meter-ID of the meter to read. |

## Channels

The `electricitymeter` thing provides the following channels:

| Channel            | Type     | Description                                  |
|--------------------|----------|----------------------------------------------|
| `current_reading`  | Number   | Current meter reading in kilowatt-hours.     |
| `current_power`    | Number   | Current total power.                         |
| `current_power_l1` | Number   | Current power on phase L1.                   |
| `current_power_l2` | Number   | Current power on phase L2.                   |
| `current_power_l3` | Number   | Current power on phase L3.                   |
| `last_measurement` | DateTime | Time at which the last measurement was taken. |

## Full Example

### `discovergy.things` Example

```java
Bridge discovergy:webservice:account "Discovergy Account" [ email="user@example.com", password="secret", refresh=60 ] {
    Thing electricitymeter meter "Electricity Meter" [ meterid="0123456789abcdef0123456789abcdef" ]
}
```

### `discovergy.items` Example

```java
Number Meter_Reading       "Reading [%.2f kWh]"   { channel="discovergy:electricitymeter:account:meter:current_reading" }
Number Meter_Power         "Power [%.1f W]"       { channel="discovergy:electricitymeter:account:meter:current_power" }
DateTime Meter_LastMeasure "Last Measurement [%1$tF %1$tT]" { channel="discovergy:electricitymeter:account:meter:last_measurement" }
```
