package com.cycads.base.agency.controller;

import com.cycads.base.agency.entity.Agency;
import com.cycads.base.agency.service.AgencyService;
import com.cycads.common.base.controller.BaseController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/agency")
public class AgencyController extends BaseController<Agency, Long> {

    public AgencyController(AgencyService baseService) {
        super(baseService);
    }
}
