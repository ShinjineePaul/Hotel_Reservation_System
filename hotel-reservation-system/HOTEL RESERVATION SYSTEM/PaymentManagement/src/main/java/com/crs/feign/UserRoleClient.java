package com.crs.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "Hotel-Login-Service", url = "http://localhost:8080/auth")
public interface UserRoleClient {

    @GetMapping("/validate/customer")
    Boolean isCustomer(@RequestHeader("Authorization") String token);

    @GetMapping("/validate/admin")
    Boolean isAdmin(@RequestHeader("Authorization") String token);
}
