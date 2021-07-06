package com.cantor.cfsecured.datahub.service;

import org.springframework.stereotype.Service;

@Service
public interface PendingJobService {

	public void processAllPendingRecords();
}
