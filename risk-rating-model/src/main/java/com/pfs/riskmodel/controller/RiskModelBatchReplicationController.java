package com.pfs.riskmodel.controller;

import com.pfs.riskmodel.client.LMSEnquiryClient;
import com.pfs.riskmodel.config.ApiController;
import com.pfs.riskmodel.resource.LoanApplicationResource;
import com.pfs.riskmodel.resource.ProcessorResource;
import com.pfs.riskmodel.resource.SearchResource;
import com.pfs.riskmodel.service.IBatchReplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@ApiController
@RequiredArgsConstructor
public class RiskModelBatchReplicationController {

    private final LMSEnquiryClient lmsEnquiryClient;

    IBatchReplicationService iBatchReplicationService;

    @GetMapping("/replicator")
    public ResponseEntity searchLoanApplications(@RequestParam(value = "enquiryNumberFrom", required = false) Integer loanNumberFrom,
                                                 @RequestParam(value = "enquiryNumberTo", required = false) Integer loanNumberTo,
                                                 HttpServletRequest request) {
        SearchResource resource = new SearchResource();

        if (loanNumberFrom != null)
            resource.setLoanNumberFrom(loanNumberFrom);
        if (loanNumberTo != null)
            resource.setLoanNumberTo(loanNumberTo);

        iBatchReplicationService.replicationService(request,loanNumberFrom,loanNumberTo);

        //ResponseEntity<List<LoanApplicationResource>> resources = lmsEnquiryClient.searchEnquiries(resource, getAuthorizationBearer(request.getUserPrincipal()));


        return ResponseEntity.ok("Done");
    }
}
