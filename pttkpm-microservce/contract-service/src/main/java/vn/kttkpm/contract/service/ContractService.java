package vn.kttkpm.contract.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import vn.kttkpm.contract.dao.ContractDAO;
import vn.kttkpm.contract.model.Contract;

import java.time.LocalDate;

@Service
public class ContractService {
    private final ContractDAO contractDAO;

    public ContractService(ContractDAO contractDAO) {
        this.contractDAO = contractDAO;
    }

    public Contract createContract(int bookingId,
                                     int customerId,
                                     int roomId,
                                     LocalDate startDate,
                                     LocalDate endDate,
                                     long depositAmount,
                                     long totalAmount) {
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "endDate must be after startDate");
        }
        if (depositAmount < 0 || totalAmount < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "depositAmount/totalAmount must be >= 0");
        }

        Contract contract = new Contract(0, bookingId, customerId, roomId, startDate, endDate, depositAmount, totalAmount);
        contractDAO.create(contract);
        return contract;
    }
}

