package com.holmes.apigateway;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/lb")
public class LoadBalanceInfoController {

    private final DiscoveryClient discoveryClient;

    public LoadBalanceInfoController(DiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;
    }

    @GetMapping("/instances/{serviceId}")
    public List<Map<String, Object>> listInstances(@PathVariable("serviceId") String serviceId) {
        List<ServiceInstance> instances = discoveryClient.getInstances(serviceId);
        if (instances == null || instances.isEmpty()) {
            instances = discoveryClient.getInstances(serviceId.toUpperCase());
        }
        if (instances == null || instances.isEmpty()) {
            instances = discoveryClient.getInstances(serviceId.toLowerCase());
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (ServiceInstance instance : instances) {
            Map<String, Object> item = new HashMap<>();
            item.put("serviceId", instance.getServiceId());
            item.put("host", instance.getHost());
            item.put("port", instance.getPort());
            item.put("uri", instance.getUri() != null ? instance.getUri().toString() : "");
            item.put("instanceId", instance.getInstanceId());
            result.add(item);
        }
        return result;
    }
}
