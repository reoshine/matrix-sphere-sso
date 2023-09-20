//package com.roshine.adp.security.service.rpc.impl;
//
//import com.roshine.adp.base.client.response.AbstractServiceCallback;
//import com.roshine.adp.base.client.response.ServiceResponse;
//import com.roshine.adp.base.client.response.ServiceTemplate;
//import com.roshine.adp.security.client.domain.AuthClientDetailsDTO;
//import com.roshine.adp.security.client.domain.req.IAuthClientDetailsRequest;
//import com.roshine.adp.security.client.service.RpcAuthClientDetailsService;
//import com.roshine.adp.security.service.converter.SsoConverter;
//import com.roshine.adp.security.service.domain.AuthClientDetails;
//import com.roshine.adp.security.service.service.SsoAuthClientDetailsService;
//import org.apache.dubbo.config.annotation.DubboService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
///**
// * @author roshine
// * @version 1.0.0
// * @date 2023-09-05 22:19
// */
//@Component
//@DubboService(version = "${spring.rpc.version}", group = "${spring.rpc.group}", interfaceClass = RpcAuthClientDetailsService.class)
//public class RpcAuthClientDetailsServiceImpl implements RpcAuthClientDetailsService {
//
//    @Autowired
//    private ServiceTemplate serviceTemplate;
//
//    @Autowired
//    private SsoAuthClientDetailsService ssoAuthClientDetailsService;
//
//    @Override
//    public ServiceResponse<AuthClientDetailsDTO> loadClientByClientId(IAuthClientDetailsRequest request) {
//        return serviceTemplate.execute(request, new AbstractServiceCallback<AuthClientDetailsDTO>() {
//            @Override
//            public ServiceResponse<AuthClientDetailsDTO> doInOperation(ServiceResponse<AuthClientDetailsDTO> response) throws Exception {
//                AuthClientDetails authClientDetails = ssoAuthClientDetailsService.loadClientByClientId(request.getClientId());
////                AuthClientDetailsDTO dto = new AuthClientDetailsDTO();
////                dto.setId(authClientDetails.getId());
////                dto.setClientId(authClientDetails.getClientId());
////                dto.setClientSecret(authClientDetails.getClientSecret());
////                dto.setResourceIds(authClientDetails.getResourceIds());
//                return response.setBody(SsoConverter.INSTANCE.do2dto(authClientDetails));
//            }
//        });
//    }
//}
