package com.pfs.riskmodel.service.Impl;

import com.pfs.riskmodel.client.LMSEnquiryClient;
import com.pfs.riskmodel.config.EntraAccessToken;
import com.pfs.riskmodel.resource.EmailId;
import com.pfs.riskmodel.resource.User;
import com.pfs.riskmodel.service.IWelcomeService;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
@Slf4j
@Service
public class WelcomeService implements IWelcomeService {

    @Autowired
    HttpServletRequest request;

    @Autowired
    LMSEnquiryClient lmsEnquiryClient;

    @Autowired
    EntraAccessToken entraAccessToken;

    @Override
    public User     getUser() {
        log.info("WELCOME SERVICE : GetUser.........................");
        ResponseEntity<User> user = lmsEnquiryClient.getUser(getAuthorizationBearer());
        return user.getBody();
    }

    @Override
    public User getUserByEmail(EmailId emailId) {
        ResponseEntity<User> user;

        try {
            user = lmsEnquiryClient.getUserByEmail(emailId, getAuthorizationBearer());
        } catch (FeignException feignException) {
            System.out.println("Feign Exception -> Get User By Email:" + emailId.getEmailId() +": " +  feignException.getMessage() );
            return null;
        }
       return user.getBody();

       // return null;
    }


    private String getAuthorizationBearer() {
        return entraAccessToken.bearer(request);
    }
}
