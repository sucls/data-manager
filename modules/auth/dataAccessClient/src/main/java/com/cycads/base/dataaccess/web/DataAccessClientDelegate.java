package com.cycads.base.dataaccess.web;


import com.cycads.base.dataaccess.client.DataAccessClient;
import com.cycads.base.dataaccess.entity.DataAuthority;
import com.cycads.base.dataaccess.service.DataAuthorityClientService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @author sucl
 * @date 2026/6/30 14:44
 * @since 1.0.0
 */
public class DataAccessClientDelegate {

    private DataAccessClient dataAccessClient;

    private DataAuthorityClientService dataAuthorityClientService;

    @Autowired(required = false)
    public void setDataAccessClient(DataAccessClient dataAccessClient) {
        this.dataAccessClient = dataAccessClient;
    }

    @Autowired(required = false)
    public void setDataAuthorityClientService(DataAuthorityClientService dataAuthorityClientService) {
        this.dataAuthorityClientService = dataAuthorityClientService;
    }

    /**
     *
     * @param authType
     * @param authId
     * @return
     */
    public List<DataAuthority> findDataAuthorities(String authType, String authId) {
        if( dataAuthorityClientService != null ){
            return dataAuthorityClientService.findDataAuthorities(authType, authId);
        }
        return dataAccessClient.findDataAuthorities(authType, authId);
    }

}
