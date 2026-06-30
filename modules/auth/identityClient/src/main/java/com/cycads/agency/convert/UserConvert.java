package com.cycads.agency.convert;

import com.cycads.base.auth.constant.IdentityConstants;
import com.cycads.common.core.serializer.ConvertItem;

/**
 * 用户转换
 */
public interface UserConvert {

    String userId();

    default ConvertItem getUserConvert() {
        String id = userId();
        if (id == null) {
            return null;
        }
        return new ConvertItem(id, IdentityConstants.CACHE_USER);
    }

}
