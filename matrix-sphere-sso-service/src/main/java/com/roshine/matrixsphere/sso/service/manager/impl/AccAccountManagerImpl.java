package com.roshine.matrixsphere.sso.service.manager.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.roshine.matrixsphere.sso.service.domain.AccAccountDO;
import com.roshine.matrixsphere.sso.service.manager.AccAccountManager;
import com.roshine.matrixsphere.sso.service.mapper.AccAccountMapper;
import org.springframework.stereotype.Service;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2023-09-20 22:10
 */
@Service
public class AccAccountManagerImpl extends ServiceImpl<AccAccountMapper, AccAccountDO> implements AccAccountManager {
}
