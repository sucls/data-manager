package com.cycads.agency.convert;

import com.cycads.base.auth.constant.IdentityConstants;
import com.cycads.base.auth.entity.User;
import com.cycads.common.core.serializer.ConvertItem;
import com.cycads.common.serializer.jackson.support.CacheItemConvertAdapter;
import org.springframework.stereotype.Component;

/**
 * 用户转换提供者
 */
@Component
public class UserConvertProvider extends CacheItemConvertAdapter {


    public UserConvertProvider() {
        super(IdentityConstants.CACHE_USER, User.class);
    }

    public boolean support(ConvertItem convertItem) {
        return convertItem != null && IdentityConstants.CACHE_USER.equals(convertItem.getDimId());
    }

    public String convert(ConvertItem convertItem) {
        User user = (User) fromCache(convertItem.getId());
        if (user != null) {
            return user.getCaption();
        }
        return "";
    }

}
