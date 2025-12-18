package com.gd.microservices.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class AvailabilityRequest {

    private List<String> uniqIds;
}
