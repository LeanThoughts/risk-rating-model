package com.pfs.riskmodel.service.Impl;

import com.pfs.riskmodel.client.LMSEnquiryClient;
import com.pfs.riskmodel.resource.*;
import com.pfs.riskmodel.service.ILoanApplicationService;
import com.pfs.riskmodel.service.IWelcomeService;
import feign.FeignException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.openfeign.EnableFeignClients;
import com.pfs.riskmodel.config.EntraAccessToken;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletRequest;

@Service
@EnableFeignClients
public class LoanApplicationService implements ILoanApplicationService {

    @Autowired
    HttpServletRequest request;

    @Autowired
    LMSEnquiryClient lmsEnquiryClient;

    @Autowired
    EntraAccessToken entraAccessToken;




    private String getAuthorizationBearer() {
        return entraAccessToken.bearer(request);
    }

    @Override
    public LoanApplication getEnquiryById(String enquiryId) {

        Long enquiryIdAsLong = Long.parseLong(enquiryId);

        ResponseEntity<LoanApplication> loanApplicationResponseEntity;
        ResponseEntity responseEntity;


        try {
            responseEntity =  lmsEnquiryClient.getLoanAppById(enquiryIdAsLong, getAuthorizationBearer());
        } catch (FeignException feignException) {
            System.out.println("Feign Exception -> Get Loan by Enquiry Id:" + enquiryId  +": " +  feignException.getMessage() );
            return null;
        }

        LoanApplication loanApplication = (LoanApplication)responseEntity.getBody();

        return loanApplication;
    }

    @Override
    public LoanApplication getEnquiryByLoanNumber(String loanNumber) {


        ResponseEntity<LoanApplication> loanApplicationResponseEntity;
        LoanNumberResource loanNumberResource = new LoanNumberResource();
        loanNumberResource.setLoanNumber(loanNumber);
        LoanApplication loanApplication;

        try {
            loanApplicationResponseEntity = lmsEnquiryClient.getLoanApp(loanNumberResource, getAuthorizationBearer());
            loanApplication = loanApplicationResponseEntity.getBody();
        } catch (FeignException feignException) {
            System.out.println("Feign Exception -> Get Loan by Loan Number:" + loanNumber  +": " +  feignException.getMessage() );
            return null;
        }

        return  loanApplication;

    }


}
