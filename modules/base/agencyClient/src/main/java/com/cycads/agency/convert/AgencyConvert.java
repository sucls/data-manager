package com.cycads.agency.convert;

import com.cycads.base.agency.constant.AgencyConstants;
import com.cycads.common.core.serializer.ConvertItem;

/**
 * 机构转换
 */
public interface AgencyConvert {

    String agencyId();

    default ConvertItem getAgencyConvert() {
        String id = agencyId();
        if (id == null) {
            return null;
        }
        return new ConvertItem(id, AgencyConstants.CACHE_AGENCY);
    }

}
