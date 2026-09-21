package com.hydroguard.backend.dto.mqtt;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceConfigurationTelemetry {

    private String deviceUniqueIdentifier;

    private String externalWiFiSSIDName;

    private String externalWiFiPassword;

    private Boolean useSmartConfigForWifiConfiguration;

    private Integer maxNumberOfRetriesForWiFi;

    private Long waitTimeForWaterDetectionInSeconds;

    private Boolean restoreWateringWhenDeviceIsPoweredUp;

    private Boolean autoRunWhenOffline;

    private Integer offlineWorkMode;

    private Integer offlineTimerRunEveryMins;

    private Integer offlineTimerRunDurationSeconds;

    private Boolean autoRunWithSensorsWhenOnline;

    private Boolean bypassWaterSensing;
}