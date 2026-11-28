
package com.fitsync.gateway.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fitsync.gateway.service.GatewayService;

@RestController
public class GatewayController {

    @Autowired
    private GatewayService gatewayService;

    @GetMapping("/gateway/health")
    public String healthCheck() {
        return gatewayService.getHealthStatus();
    }
}
