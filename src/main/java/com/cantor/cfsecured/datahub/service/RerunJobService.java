package com.cantor.cfsecured.datahub.service;

import org.springframework.stereotype.Service;

@Service
public interface RerunJobService {

	public void processAllReadyRecords();
}
