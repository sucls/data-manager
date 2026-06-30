package com.cycads.base.auth.service.impl;


import com.cycads.base.auth.entity.User;
import com.cycads.base.auth.repository.UserRepository;
import com.cycads.base.auth.service.UserService;
import com.cycads.common.base.service.BaseServiceImpl;
import com.cycads.sso.security.principal.UserPrincipal;
import com.cycads.sso.security.principal.service.UserPrincipalService;
import com.cycads.sso.security.principal.SimpleUserPrincipal;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import static com.cycads.base.auth.constant.IdentityConstants.CACHE_USER;

/** 用户服务实现 */
@Service
public class UserServiceImpl extends BaseServiceImpl<User, Long> implements UserService, UserPrincipalService {

    private final UserRepository repository;

    public UserServiceImpl(UserRepository repository) {
        super(repository);
        this.repository = repository;
    }

    @Override
    public UserPrincipal findByUsername(String username) {
        User user = repository.findByUsername(username);
        if( user == null ){
            return null;
        }
        // TODO 角色、权限、用户属性等信息
        SimpleUserPrincipal account = new SimpleUserPrincipal(user.getUsername(), user.getPassword());
        account.setId( String.valueOf(user.getId()) );
        return account;
    }

    @Cacheable(cacheNames = CACHE_USER, key = "#p0")
    @Override
    public User findById(Long id) {
        return super.findById(id);
    }

    @CachePut(cacheNames = CACHE_USER, key = "#result.id")
    @Override
    public User save(User entity) {
        return super.save(entity);
    }

    @CacheEvict(cacheNames = CACHE_USER, key = "#p0")
    @Override
    public int deleteById(Long id) {
        return super.deleteById(id);
    }
}
