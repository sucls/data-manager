package com.cycads.base.dataaccess.controller;

import com.cycads.base.dataaccess.entity.DataAuthorityGroup;
import com.cycads.base.dataaccess.service.DataAuthorityGroupService;
import com.cycads.common.base.controller.BaseController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;

/**
 * 数据权限组控制器
 */
@RestController
@RequestMapping("/dataAuthorityGroup")
public class DataAuthorityGroupController extends BaseController<DataAuthorityGroup, Long> {

    private final DataAuthorityGroupService dataAuthorityGroupService;

    public DataAuthorityGroupController(DataAuthorityGroupService baseService) {
        super(baseService);
        this.dataAuthorityGroupService = baseService;
    }

    /**
     *
     * @param loginUser
     * @return
     */
    @PostMapping("/findAllGroups")
    public List<DataAuthorityGroup> findAllGroups() {
        return findAll(Collections.emptyList(), Collections.emptyList());
    }

}
