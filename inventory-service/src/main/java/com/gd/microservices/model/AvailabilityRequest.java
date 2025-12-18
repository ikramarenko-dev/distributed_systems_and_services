package com.gd.microservices.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AvailabilityRequest {

    private List<String> uniqIds;
}

