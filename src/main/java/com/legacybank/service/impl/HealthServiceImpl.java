package com.legacybank.service.impl;

import com.legacybank.dto.HealthResponse;
import com.legacybank.service.HealthService;

public class HealthServiceImpl implements HealthService {

    public HealthResponse getHealth() {
        return new HealthResponse("UP", "LegacyBank");
    }
}
