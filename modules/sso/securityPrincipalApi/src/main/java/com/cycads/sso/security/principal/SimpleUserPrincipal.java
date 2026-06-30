package com.cycads.sso.security.principal;


import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 简单Account
 */
@Setter
@Getter
public class SimpleUserPrincipal implements UserPrincipal {

    private String id;

    private String username;

    private String password;

    private String caption;

    private List<String> roles;

    private List<String> permissions;

    public SimpleUserPrincipal(String username, String password) {
        this(username, password, new ArrayList<String>());
    }

    public SimpleUserPrincipal(String username, String password, List<String> roles) {
        this.username = username;
        this.password = password;
        this.roles = roles;
    }
}
