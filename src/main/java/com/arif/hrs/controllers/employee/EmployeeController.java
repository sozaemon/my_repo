package com.arif.hrs.controllers.employee;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arif.hrs.controllers.ResponseModel;
import com.arif.hrs.controllers.httpmodel.Employee;
import com.arif.hrs.controllers.httpmodel.PageResponse;
import com.arif.hrs.controllers.httpmodel.PaginationRequest;
import com.arif.hrs.controllers.util.ControllerUtil;
import com.arif.hrs.domain.dto.EmployeeDto;
import com.arif.hrs.domain.dto.PageDto;
import com.arif.hrs.domain.dto.PaginationDto;
import com.arif.hrs.domain.dto.annotations.ValidationGroups;
import com.arif.hrs.domain.service.EmployeeServiceDomain;
import com.arif.hrs.mapper.EmployeeMapper;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/employee")
@Slf4j
public class EmployeeController {

  private final EmployeeServiceDomain employeeService;
  private final EmployeeMapper employeeMapper;

  public EmployeeController(EmployeeServiceDomain employeeService, EmployeeMapper employeeMapper) {
    this.employeeService = employeeService;
    this.employeeMapper = employeeMapper;
  }

  @PostMapping("/list")
  public ResponseEntity<ResponseModel<PageResponse<Employee>>> listEmployee(
      @Valid @RequestBody PaginationRequest request) {
    log.info("list employee");

    PageDto<EmployeeDto> result = employeeService.paginate(new PaginationDto(request));
    List<Employee> employees = result.getData().stream().map(employeeMapper::dtoToHttp).toList();
    PageResponse<Employee> response = new PageResponse<>(result, employees);

    return ControllerUtil.createSuccessResponse(response, "success to fetch employee");
  }

  @PostMapping("/create")
  public ResponseEntity<ResponseModel<Employee>> createEmployee(
      @Validated(ValidationGroups.Create.class) @RequestBody Employee employee) {
    log.info("create employee");

    EmployeeDto dtoResult = employeeService.create(employeeMapper.httpToDto(employee));

    return ControllerUtil.createSuccessResponse(employeeMapper.dtoToHttp(dtoResult), "success create employee");
  }

  @PutMapping("/update")
  public ResponseEntity<ResponseModel<Employee>> updateEmployee(
      @Validated(ValidationGroups.Update.class) @RequestBody Employee employee) {
    log.info("update employee");

    EmployeeDto dtoResult = employeeService.update(employeeMapper.httpToDto(employee));

    return ControllerUtil.createSuccessResponse(employeeMapper.dtoToHttp(dtoResult), "success update employee");

  }

  @DeleteMapping("/delete/{employeeId}")
  public ResponseEntity<ResponseModel<String>> deleteEmployee(@PathVariable("employeeId") Integer employeeId) {
    log.info("delete employee");

    employeeService.delete(employeeId);

    return ControllerUtil.createSuccessResponse("Deleted", "success delete employee");
  }
}
