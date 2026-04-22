package com.starbank.accounts.services;

import com.starbank.accounts.constants.AccountConstants;
import com.starbank.accounts.dto.AccountDto;
import com.starbank.accounts.dto.CustomerDto;
import com.starbank.accounts.entity.Accounts;
import com.starbank.accounts.entity.Customer;
import com.starbank.accounts.exceptions.CustomerAlreadyExistException;
import com.starbank.accounts.exceptions.ResourceNotFoundException;
import com.starbank.accounts.mappers.AccountMapper;
import com.starbank.accounts.mappers.CustomerMapper;
import com.starbank.accounts.repository.AccountsRepository;
import com.starbank.accounts.repository.CustomerRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@AllArgsConstructor
public class AccountsServiceImpl implements AccountService {

    private final AccountsRepository accountsRepository;
    private final CustomerRepository customerRepository;

    private static final String PREFIX = "C";
    private static final int TOTAL_LENGTH = 10; // C + 9 digits

    @Override
    public void createAccounts(CustomerDto customerDto) {

        Customer customer = CustomerMapper.mapToCustomer(customerDto, new Customer());
        Optional<Customer> optionalCustomer = customerRepository.findByMobileNumber(customer.getMobileNumber());
        if (optionalCustomer.isPresent()) {
            throw new CustomerAlreadyExistException("Customer with this phone number already exists");
        }
        Customer savedCustomer = customerRepository.save(customer);
        Accounts accounts = createNewAccounts(savedCustomer);
        accountsRepository.save(accounts);
    }

    @Override
    public CustomerDto fetchAccounts(String mobileNumber) {

        Customer customer = customerRepository.findByMobileNumber(mobileNumber).orElseThrow(
                () -> new ResourceNotFoundException("Customer", "mobileNumber", mobileNumber)
        );

        Accounts accounts = accountsRepository.findByCustomerId(customer.getId()).orElseThrow(
                () -> new ResourceNotFoundException("Accounts", "accountNumber", customer.getCustomerId())
        );

        CustomerDto customerDto = CustomerMapper.mapToCustomerDto(customer, new CustomerDto());
        customerDto.setAccountDto(AccountMapper.mapToAccountsDto(accounts, new AccountDto()));

        return customerDto;
    }

    @Override
    public boolean updateAccount(CustomerDto customerDto) {
        boolean isUpdate = false;
        AccountDto accountDto = customerDto.getAccountDto();
        if (accountDto != null) {
            Accounts accounts = accountsRepository.findByAccountNumber(accountDto.getAccountNumber()).orElseThrow(
                    () -> new ResourceNotFoundException("Accounts", "accountNumber", accountDto.getAccountNumber())
            );


            Accounts uaccounts = AccountMapper.mapToAccounts(accountDto, accounts);
            Accounts savedAccounts = accountsRepository.save(uaccounts);

            Customer customer = uaccounts.getCustomer();

            CustomerMapper.mapToCustomer(customerDto, customer);
            Customer savedCustomer = customerRepository.save(customer);
            isUpdate = true;

        }
        return isUpdate;
    }

    @Override
    public boolean deleteAccount(String mobileNumber) {
        boolean isDelete = false;
        Customer customer = customerRepository.findByMobileNumber(mobileNumber).orElseThrow(
                () -> new ResourceNotFoundException("Customer", "mobileNumber", mobileNumber)
        );

        accountsRepository.deleteByCustomerId(customer.getId());

        customerRepository.deleteById(customer.getId());


        return true;
    }


    private Accounts createNewAccounts(Customer customer) {
        Accounts newAccount = new Accounts();
        newAccount.setCustomer(customer);
        newAccount.setAccountNumber(generateAccountNumber(customer.getId()));
        newAccount.setAccountType(AccountConstants.SAVINGS);
        newAccount.setBranchAddress(AccountConstants.ADDRESS);
        return newAccount;
    }


    private String generateAccountNumber(long sequenceNumber) {
        return String.format("%s%0" + (TOTAL_LENGTH - 1) + "d", PREFIX, sequenceNumber);
    }

    private String generateCustomerId(long sequenceNumber) {
        return String.format("%s%0" + (TOTAL_LENGTH - 1) + "d", PREFIX, sequenceNumber);
    }
}
