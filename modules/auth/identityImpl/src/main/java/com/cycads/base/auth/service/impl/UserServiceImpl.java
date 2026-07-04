package com.cycads.base.auth.service.impl;


import com.cycads.base.auth.entity.User;
import com.cycads.base.auth.repository.UserConfigRepository;
import com.cycads.base.auth.repository.UserPermRepository;
import com.cycads.base.auth.repository.UserRepository;
import com.cycads.base.auth.repository.UserRoleRepository;
import com.cycads.base.auth.service.UserService;
import com.cycads.common.base.service.BaseServiceImpl;
import com.cycads.security.principal.PrincipalStatus;
import com.cycads.security.principal.UserPrincipal;
import com.cycads.security.principal.service.UserPrincipalService;
import com.cycads.security.principal.SimpleUserPrincipal;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import static com.cycads.base.auth.constant.IdentityConstants.CACHE_USER;

/** 用户服务实现 */
@Service
public class UserServiceImpl extends BaseServiceImpl<User, Long> implements UserService, UserPrincipalService {

    private final UserRepository repository;

    private final UserRoleRepository userRoleRepository;

    private final UserPermRepository userPermRepository;

    private final UserConfigRepository userConfigRepository;

    public UserServiceImpl(UserRepository repository,
                           UserRoleRepository userRoleRepository,
                           UserPermRepository userPermRepository,
                           UserConfigRepository userConfigRepository) {
        super(repository);
        this.repository = repository;
        this.userRoleRepository = userRoleRepository;
        this.userPermRepository = userPermRepository;
        this.userConfigRepository = userConfigRepository;
    }

    @Override
    public UserPrincipal findByUsername(String username) {
        User user = repository.findByUsername(username);
        if( user == null ){
            return null;
        }
        SimpleUserPrincipal account = new SimpleUserPrincipal(user.getUsername(), user.getPassword());
        account.setId( String.valueOf(user.getId()) );
        account.setCaption(user.getCaption());
        // 用户状态转换
        if( user.getStatus() != null ){
            account.setStatus( PrincipalStatus.from(user.getStatus().getCode()) );
        }
        // 角色、权限、用户属性等信息
        userRoleRepository.getUserRoleNames(user.getId()).forEach(account::addRole);
        userPermRepository.getUserPermExpressions(user.getId()).forEach(account::addPermission);
        // 绑定用户扩展信息
        bindUserConfig(account, user);
        return account;
    }

    private void bindUserConfig(SimpleUserPrincipal account, User user) {
        account.addConfig("caption", user.getCaption());
        userConfigRepository.findByUserId(user.getId()).forEach(config->{
            account.addConfig(config.getName(), config.getValue());
        });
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
