package com.arif.hrs.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.arif.hrs.domain.dto.PageDto;
import com.arif.hrs.domain.dto.PaginationDto;
import com.arif.hrs.domain.dto.ScheduleDto;
import com.arif.hrs.domain.service.ScheduleServiceDomain;
import com.arif.hrs.mapper.ScheduleMapper;
import com.arif.hrs.model.ScheduleModel;
import com.arif.hrs.repository.ScheduleRepository;
import com.arif.hrs.service.serviceutility.CommonImpl;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional(rollbackOn = Exception.class)
@Slf4j
public class ScheduleServiceImpl implements ScheduleServiceDomain {

  private final ScheduleRepository scheduleRepository;
  private final ScheduleMapper scheduleMapper;

  public ScheduleServiceImpl(ScheduleRepository scheduleRepository, ScheduleMapper scheduleMapper) {
    this.scheduleRepository = scheduleRepository;
    this.scheduleMapper = scheduleMapper;
  }

  @Override
  public Optional<ScheduleDto> getOne(Integer id) {
    log.info("Get Schedule By Id {}", id);

    Optional<ScheduleModel> scheduleModel = scheduleRepository.findById(id);

    ScheduleDto dto = null;
    if (scheduleModel.isPresent()) {
      dto = scheduleMapper.modelToDto(scheduleModel.get());
    }
    return Optional.ofNullable(dto);
  }

  @Override
  public ScheduleDto create(ScheduleDto v) {
    log.info("Create Schedule {}", v);

    ScheduleModel model = scheduleMapper.dtoToModel(v);
    ScheduleModel savedModel = scheduleRepository.save(model);
    return scheduleMapper.modelToDto(savedModel);
  }

  @Override
  public ScheduleDto update(ScheduleDto v) throws EntityNotFoundException {
    log.info("Update Schedule {}", v);

    Optional<ScheduleModel> optionalScheduleModel = scheduleRepository.findById(v.getId());
    if (!optionalScheduleModel.isPresent()) {
      throw new EntityNotFoundException();
    }
    ScheduleModel model = optionalScheduleModel.get();
    model.setScheduleName(v.getScheduleName());
    model.setStartDate(v.getStartDate());
    model.setIsActive(v.getIsActive());
    model.setIsFlexible(v.getIsFlexible());
    ScheduleModel updatedModel = scheduleRepository.save(model);

    return scheduleMapper.modelToDto(updatedModel);
  }

  @Override
  public void delete(Integer id) throws EntityNotFoundException {
    log.info("Delete Schedule {}", id);
    Optional<ScheduleModel> optionalScheduleModel = scheduleRepository.findById(id);
    if (!optionalScheduleModel.isPresent()) {
      throw new EntityNotFoundException();
    }
    scheduleRepository.deleteById(id);
  }

  @Override
  public PageDto<ScheduleDto> paginate(PaginationDto paginationRequest) {
    log.info("Paginate Schedule {}", paginationRequest);

    Specification<ScheduleModel> specification = CommonImpl.buildFilterSpecificationDto(
        paginationRequest.getFilters(),
        ScheduleDto.class);
    Pageable page = CommonImpl.buildPaginationPage(paginationRequest, "id", ScheduleDto.class);
    Page<ScheduleModel> pageModel = scheduleRepository.findAll(specification, page);
    List<ScheduleDto> dtoResult = pageModel.getContent().stream().map(scheduleMapper::modelToDto).toList();
    return new PageDto<>(pageModel, dtoResult);
  }

}
