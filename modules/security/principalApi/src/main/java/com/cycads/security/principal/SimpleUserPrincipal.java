package com.cycads.security.principal;


import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 默认用户账号信息
 */
@Setter
@Getter
public class SimpleUserPrincipal implements UserPrincipal {

    private String id;

    private String username;

    private String password;

    private String caption;

    private PrincipalStatus status;

    private List<String> roles;

    private List<String> permissions;

    private Map<String, Object> configs;

    public SimpleUserPrincipal(String username, String password) {
        this(username, password, new ArrayList<String>());
    }

    public SimpleUserPrincipal(String username, String password, List<String> roles) {
        this.username = username;
        this.password = password;
        this.roles = roles;
    }

    public SimpleUserPrincipal addRole(String role) {
        if (roles == null) {
            roles = new ArrayList<String>();
        }
        roles.add(role);
        return this;
    }

    public SimpleUserPrincipal addPermission(String permission) {
        if (permissions == null) {
            permissions = new ArrayList<String>();
        }
        permissions.add(permission);
        return this;
    }

    public SimpleUserPrincipal addConfig(String key, Object value) {
        if (configs == null) {
            configs = new HashMap<>();
        }
        configs.put(key, value);
        return this;
    }

}
