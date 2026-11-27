package com.house58.terra.finance.service;

import com.house58.terra.finance.dao.MovementInputRepository;
import com.house58.terra.finance.dao.MovementOutputRepository;
import com.house58.terra.finance.entity.FinancialFlow;
import com.house58.terra.finance.entity.MovementInput;
import com.house58.terra.finance.entity.MovementOutput;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class FinancialFlowService {

    private final MovementInputRepository movementInputRepository;
    private final MovementOutputRepository movementOutputRepository;

    public FinancialFlowService(MovementInputRepository movementInputRepository, MovementOutputRepository movementOutputRepository) {
        this.movementInputRepository = movementInputRepository;
        this.movementOutputRepository = movementOutputRepository;
    }

    public List<FinancialFlow> getMovement(Timestamp dateIni, Timestamp dateFin){
        List<MovementInput> movementInputList = this.movementInputRepository.getMovement(dateIni, dateFin);
        List<MovementOutput> movementOutputList = this.movementOutputRepository.getMovement(dateIni, dateFin);
        List<FinancialFlow> movementList =  new ArrayList<FinancialFlow>();
        movementList.addAll(movementInputList);
        movementList.addAll(movementOutputList);

        return movementList;
    }
}
