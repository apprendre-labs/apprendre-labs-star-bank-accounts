package com.starbank.accounts.services;

import com.starbank.accounts.dto.CustomerDto;

public interface AccountService {

    void createAccounts (CustomerDto customerDto);

    CustomerDto fetchAccounts(String mobileNumber);

    boolean updateAccount(CustomerDto customerDto);

    boolean deleteAccount(String mobileNumber);
}
