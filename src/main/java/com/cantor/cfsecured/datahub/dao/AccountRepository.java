package com.cantor.cfsecured.datahub.dao;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.cantor.cfsecured.datahub.model.Account;
import com.cantor.cfsecured.datahub.utils.SQLUtils;

@Repository
public interface AccountRepository extends CrudRepository<Account, String> {
	
	@Query (nativeQuery=true, value = SQLUtils.IS_HFT_ACCOUNT)
	char isHFTAccount(String accountNumber);

}
