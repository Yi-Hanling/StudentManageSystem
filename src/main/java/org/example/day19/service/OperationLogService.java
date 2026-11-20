package org.example.day19.service;

import org.example.day19.dao.OperationLogDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OperationLogService {

    private final OperationLogDao dao;

    public OperationLogService(OperationLogDao dao) {
        this.dao = dao;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void saveLogRequired(String operation) {
        dao.saveLog(operation);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveLogRequiresNew(String operation) {
        dao.saveLog(operation);
    }
}