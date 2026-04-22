package com.starbank.accounts.mappers;

import com.starbank.accounts.dto.CustomerDto;
import com.starbank.accounts.entity.Customer;

public class CustomerMapper {

        public static CustomerDto mapToCustomerDto(Customer customer, CustomerDto customerDto) {
            customerDto.setName(customer.getName());
            customerDto.setEmail(customer.getEmail());
            customerDto.setMobileNumber(customer.getMobileNumber());
            return customerDto;
        }

        // write method to convert dto object to entity object
        public static Customer mapToCustomer(CustomerDto customerDto, Customer customer) {
            customer.setName(customerDto.getName());
            customer.setEmail(customerDto.getEmail());
            customer.setMobileNumber(customerDto.getMobileNumber());
            return customer;
        }
}
