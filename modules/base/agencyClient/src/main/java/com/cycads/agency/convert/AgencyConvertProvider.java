package com.cycads.agency.convert;

import com.cycads.base.agency.constant.AgencyConstants;
import com.cycads.base.agency.entity.Agency;
import com.cycads.common.core.serializer.ConvertItem;
import com.cycads.common.serializer.jackson.support.CacheItemConvertAdapter;
import org.springframework.stereotype.Component;

/**
 * 机构转换提供者
 */
@Component
public class AgencyConvertProvider extends CacheItemConvertAdapter {


    public AgencyConvertProvider() {
        super(AgencyConstants.CACHE_AGENCY, Agency.class);
    }

    public boolean support(ConvertItem convertItem) {
        return convertItem != null && AgencyConstants.CACHE_AGENCY.equals(convertItem.getDimId());
    }

    public String convert(ConvertItem convertItem) {
        Agency agency = (Agency) fromCache(convertItem.getId());
        if (agency != null) {
            return agency.getCaption();
        }
        return "";
    }

}
