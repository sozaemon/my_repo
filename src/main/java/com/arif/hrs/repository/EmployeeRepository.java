package com.arif.hrs.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.arif.hrs.model.EmployeeModel;

public interface EmployeeRepository
    extends JpaRepository<EmployeeModel, Integer>, JpaSpecificationExecutor<EmployeeModel> {

}
