package com.roshine.adp.security.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.dubbo.config.annotation.Reference;
import com.roshine.adp.base.client.exception.Asserts;
import com.roshine.adp.base.client.response.RPCServiceHelper;
import com.roshine.adp.management.client.domain.AccAccountDTO;
import com.roshine.adp.management.client.domain.req.IAccAccountQueryRequest;
import com.roshine.adp.management.client.rpc.RpcAccAccountService;
import com.roshine.adp.security.domain.User;
import com.roshine.adp.security.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-06-14 23:19
 * @description
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private PasswordEncoder pw;

    @Reference(group = "adp-management-service", version = "1.0.0")
    private RpcAccAccountService rpcAccAccountService;

    @Override
    public UserDetails loadUserByUsername(String accountNo) throws UsernameNotFoundException {
        Asserts.assertTrue(StrUtil.isNotBlank(accountNo), "账号不可为空！");
        IAccAccountQueryRequest request = new IAccAccountQueryRequest();
        request.setAccountNo(accountNo);
        AccAccountDTO accAccountDTO = RPCServiceHelper.handleResponse(rpcAccAccountService.getByAccountNo(request));
        String password = pw.encode(accAccountDTO.getAccountPassword());
        //username, password, AuthorityUtils.commaSeparatedStringToAuthorityList("user")
        User user = new User();
        user.setAccountNo(accountNo);
        user.setAccountName(accAccountDTO.getAccountName());
        user.setAccountPassword(password);
        user.setAccountStatus(accAccountDTO.getAccountStatus());
        user.setIdCardNo(accAccountDTO.getIdCardNo());
        user.setCellPhone(accAccountDTO.getCellPhone());
        user.setAuthorities(AuthorityUtils.commaSeparatedStringToAuthorityList("user"));
        return user;
    }
}
