package com.roshine.adp.security.service.service.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.roshine.adp.base.client.exception.Asserts;
import com.roshine.adp.security.service.domain.AccAccountDO;
import com.roshine.adp.security.service.manager.AccAccountManager;
import com.roshine.adp.security.service.service.AccAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-06-14 23:19
 * @description
 */
@Service
public class AccAccountServiceImpl implements AccAccountService {

    @Autowired
    private PasswordEncoder pw;

    @Autowired
    private AccAccountManager accAccountManager;

    @Override
    public UserDetails loadUserByUsername(String accountNo) throws UsernameNotFoundException {
        Asserts.assertTrue(StrUtil.isNotBlank(accountNo), "账号不可为空！");
        AccAccountDO accountDO = accAccountManager.lambdaQuery().eq(AccAccountDO::getAccountNo, accountNo).one();
        Assert.isTrue(ObjectUtil.isNotEmpty(accountDO), () -> new RuntimeException("用户未找到"));
        String password = pw.encode(accountDO.getAccountPassword());
        accountDO.setAccountPassword(password);
        Set<GrantedAuthority> authorities = new HashSet<>();
        authorities.add(new SimpleGrantedAuthority("user"));
        accountDO.setAuthorities(authorities);
        return accountDO;
    }
}
