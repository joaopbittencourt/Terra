package com.house58.terra.finance.controller;

import com.house58.terra.finance.entity.FinancialFlow;
import com.house58.terra.finance.service.FinancialFlowService;
import jakarta.ws.rs.PathParam;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/financialflow")
public class FinancialFlowController {

    private final FinancialFlowService financialFlowService;

    public FinancialFlowController(FinancialFlowService financialFlowService) {
        this.financialFlowService = financialFlowService;
    }

    @GetMapping("/get-movement/{dateIn}/{dateFin}")
    public List<FinancialFlow> getMovement(@PathVariable("dateIn") String dateIn, @PathVariable("dateFin") String dateFin){

        return this.financialFlowService.getMovement(Timestamp.from(Instant.parse(dateIn)), Timestamp.from(Instant.parse(dateFin)));
     }
}
