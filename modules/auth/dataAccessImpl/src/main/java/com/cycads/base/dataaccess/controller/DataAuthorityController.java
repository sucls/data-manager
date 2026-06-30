package com.cycads.base.dataaccess.controller;

import com.cycads.base.dataaccess.entity.DataAuthority;
import com.cycads.base.dataaccess.service.DataAuthorityService;
import com.cycads.common.base.controller.BaseController;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据权限控制器
 */
@RestController
@RequestMapping("/dataAuthority")
public class DataAuthorityController extends BaseController<DataAuthority, Long> {

    private final DataAuthorityService dataAuthorityService;

    public DataAuthorityController(DataAuthorityService baseService) {
        super(baseService);
        this.dataAuthorityService = baseService;
    }

    /**
     * openFeign 使用
     * @param authType
     * @return
     */
    @GetMapping("/findDataAuthorities")
    public List<DataAuthority> findDataAuthorities(@RequestParam("authType") String authType,
                                                   @RequestParam("authId") String authId){
        return dataAuthorityService.findDataAuthorities(authType, authId);
    }

    /**
     * 保存数据权限
     * @param authType
     * @param authId
     * @param dataAuthorities
     * @return
     */
    @PostMapping("/deleteDataAuthority")
    public List<DataAuthority> saveDataAuthority(@RequestParam("authType") String authType,
                                                 @RequestParam("authId") String authId,
                                                 @RequestBody List<DataAuthority> dataAuthorities){
        return dataAuthorityService.saveAuthorities(authType, authId, dataAuthorities);
    }

    /**
     * 删除数据权限
     * @param authType
     * @param authId
     */
    @PostMapping("/deleteDataAuthority")
    public void deleteDataAuthority(@RequestParam("authType") String authType,
                                    @RequestParam("authId") String authId){
        dataAuthorityService.deleteDataAuthority(authType, authId);
    }

}
