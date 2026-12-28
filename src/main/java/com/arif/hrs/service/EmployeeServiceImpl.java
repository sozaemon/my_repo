package com.arif.hrs.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.arif.hrs.domain.dto.EmployeeDto;
import com.arif.hrs.domain.dto.PageDto;
import com.arif.hrs.domain.dto.PaginationDto;
import com.arif.hrs.domain.service.EmployeeServiceDomain;
import com.arif.hrs.mapper.EmployeeMapper;
import com.arif.hrs.model.EmployeeModel;
import com.arif.hrs.repository.EmployeeRepository;
import com.arif.hrs.service.serviceutility.CommonImpl;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional(rollbackOn = Exception.class)
@Slf4j
public class EmployeeServiceImpl implements EmployeeServiceDomain {

  private final EmployeeRepository employeeRepository;
  private final EmployeeMapper employeeMapper;

  public EmployeeServiceImpl(EmployeeRepository employeeRepository, EmployeeMapper employeeMapper) {
    this.employeeRepository = employeeRepository;
    this.employeeMapper = employeeMapper;
  }

  @Override
  public Optional<EmployeeDto> getOne(Integer id) {
    log.info("Get Employee By Id {}", id);
    EmployeeModel model = employeeRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + id));
    return Optional.of(employeeMapper.modelToDto(model));
  }

  @Override
  public EmployeeDto create(EmployeeDto employeeDto) {
    log.info("Create Employee");
    EmployeeModel model = employeeMapper.dtoToModel(employeeDto);
    EmployeeModel savedModel = employeeRepository.save(model);
    return employeeMapper.modelToDto(savedModel);
  }

  @Override
  public EmployeeDto update(EmployeeDto employeeDto) throws EntityNotFoundException {
    log.info("Update Employee By Id {}", employeeDto.getId());
    EmployeeModel model = employeeRepository.findById(employeeDto.getId())
        .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + employeeDto.getId()));

    model.setFirstName(employeeDto.getFirstName());
    model.setLastName(employeeDto.getLastName());
    model.setGender(employeeDto.getGender());
    model.setIdentificationKey(employeeDto.getIdentificationKey());
    model.setIdentificationType(employeeDto.getIdentificationType());
    model.setTaxNumber(employeeDto.getTaxNumber());
    model.setPhoneNumber(employeeDto.getPhoneNumber());
    model.setEmail(employeeDto.getEmail());
    model.setEmployeeNumber(employeeDto.getEmployeeNumber());
    model.setDateOfBirth(employeeDto.getDateOfBirth());

    EmployeeModel updatedModel = employeeRepository.save(model);
    return employeeMapper.modelToDto(updatedModel);
  }

  @Override
  public void delete(Integer id) throws EntityNotFoundException {
    log.info("Delete Employee By Id {}", id);
    EmployeeModel model = employeeRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + id));
    employeeRepository.delete(model);
  }

  @Override
  public PageDto<EmployeeDto> paginate(PaginationDto paginationRequest) {
    log.info("Paginate Employees");
    Specification<EmployeeModel> specification = CommonImpl.buildFilterSpecificationDto(
        paginationRequest.getFilters(), EmployeeDto.class);
    Pageable page = CommonImpl.buildPaginationPage(paginationRequest, "id", EmployeeDto.class);
    Page<EmployeeModel> pageModel = employeeRepository.findAll(specification, page);
    List<EmployeeDto> dtoResult = pageModel.getContent().stream().map(employeeMapper::modelToDto).toList();
    return new PageDto<>(pageModel, dtoResult);
  }
}
