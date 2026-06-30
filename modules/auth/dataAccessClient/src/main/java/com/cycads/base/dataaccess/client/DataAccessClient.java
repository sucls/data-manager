package com.cycads.base.dataaccess.client;


import com.cycads.base.dataaccess.entity.DataAuthority;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author sucl
 * @date 2026/6/30 14:34
 * @since 1.0.0
 */
@FeignClient(name = "${services.client.server:server-sso}", path = "dataAuthority", contextId = "dataAccessClient")
public interface DataAccessClient {

    /**
     *
     * @param authType
     * @return
     */
    @GetMapping("/findDataAuthorities")
    List<DataAuthority> findDataAuthorities(@RequestParam("authType") String authType, @RequestParam("authId") String authId);

}
