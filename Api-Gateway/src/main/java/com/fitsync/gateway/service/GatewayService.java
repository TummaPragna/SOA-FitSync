
package com.fitsync.gateway.service;

import org.springframework.stereotype.Service;

@Service
public class GatewayService {

    public String getHealthStatus() {
        return "FitSync API Gateway is running successfully!";
    }
}
