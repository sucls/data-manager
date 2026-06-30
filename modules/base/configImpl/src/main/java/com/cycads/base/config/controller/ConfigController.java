package com.cycads.base.config.controller;

import com.cycads.base.config.entity.Config;
import com.cycads.base.config.service.ConfigService;
import com.cycads.common.base.controller.BaseController;
import com.cycads.common.base.orm.Pager;
import com.cycads.common.base.orm.PagerRecords;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * 配置控制器
 */
@RestController
@RequestMapping("/config")
public class ConfigController extends BaseController<Config, Long> {

    private ConfigService configService;

    public ConfigController(ConfigService configService) {
        super(configService);
        this.configService = configService;
    }

    @PostMapping("/findByPager")
    public PagerRecords findByPager(@RequestParam(defaultValue = "0", required = false) Integer pageIndex,
                                    @RequestParam(defaultValue = "15", required = false) Integer pageSize,
                                    @RequestBody Config config) {
        return configService.findByPager(new Pager(pageIndex, pageSize), config);
    }

    /**
     * 根据name和scope查询配置
     *
     * @param name
     * @param scope 如果为空则查询全局配置
     * @return
     */
    @GetMapping("/getConfig")
    public Optional<Config> getConfig(@RequestParam String name, @RequestParam(required = false) String scope) {
        return configService.findByName(name, scope);
    }


    @PostMapping("/updateConfig")
    public Optional<Config> updateConfig(@RequestParam String name,
                                         @RequestParam String value,
                                         @RequestParam(required = false) String scope) {
        return configService.updateConfig(name, value, scope);
    }
}
