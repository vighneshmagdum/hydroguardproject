package com.hydroguard.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FarmResponse {

    private Long id;

    private String name;

    private String location;

    private String cropType;

    private String soilType;

    private Double area;

    private Long deviceId;
}