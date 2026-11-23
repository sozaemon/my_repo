package com.arif.hrs.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.arif.hrs.domain.dto.PageDto;
import com.arif.hrs.domain.dto.PaginationDto;
import com.arif.hrs.domain.dto.ScheduleShiftDto;
import com.arif.hrs.domain.service.ScheduleShiftServiceDomain;
import com.arif.hrs.mapper.ScheduleShiftMapper;
import com.arif.hrs.model.ScheduleModel;
import com.arif.hrs.model.ScheduleShiftModel;
import com.arif.hrs.model.ShiftModel;
import com.arif.hrs.repository.ScheduleRepository;
import com.arif.hrs.repository.ShiftRepository;
import com.arif.hrs.repository.specification.ScheduleShiftRepository;
import com.arif.hrs.service.serviceutility.CommonImpl;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional(rollbackOn = Exception.class)
@Slf4j
public class ScheduleShiftServiceImpl implements ScheduleShiftServiceDomain {

  private final ScheduleShiftRepository scheduleShiftRepository;
  private final ScheduleRepository scheduleRepository;
  private final ShiftRepository shiftRepository;
  private final ScheduleShiftMapper scheduleShiftMapper;

  public ScheduleShiftServiceImpl(ScheduleShiftRepository scheduleShiftRepository,
      ScheduleRepository scheduleRepository,
      ShiftRepository shiftRepository,
      ScheduleShiftMapper scheduleShiftMapper) {
    this.scheduleShiftRepository = scheduleShiftRepository;
    this.scheduleRepository = scheduleRepository;
    this.shiftRepository = shiftRepository;
    this.scheduleShiftMapper = scheduleShiftMapper;
  }

  @Override
  public Optional<ScheduleShiftDto> getOne(Integer id) {
    log.info("Get Schedule Shift By Id {}", id);

    Optional<ScheduleShiftModel> scheduleShiftModel = scheduleShiftRepository.findById(id);

    ScheduleShiftDto dto = null;
    if (scheduleShiftModel.isPresent()) {
      dto = scheduleShiftMapper.modelToDto(scheduleShiftModel.get());
    }
    return Optional.ofNullable(dto);
  }

  @Override
  public ScheduleShiftDto create(ScheduleShiftDto v) {
    log.info("Create Schedule Shift {}", v);

    ScheduleShiftModel model = scheduleShiftMapper.dtoToModel(v);

    Optional<ScheduleModel> schedule = scheduleRepository.findById(v.getScheduleId());
    if (schedule.isEmpty()) {
      throw new EntityNotFoundException("Schedule not found");
    }
    model.setSchedule(schedule.get());

    if (v.getShiftId() != null) {
      Optional<ShiftModel> shift = shiftRepository.findById(v.getShiftId());
      if (shift.isEmpty()) {
        throw new EntityNotFoundException("Shift not found");
      }
      model.setShift(shift.get());
    }

    ScheduleShiftModel savedModel = scheduleShiftRepository.save(model);
    return scheduleShiftMapper.modelToDto(savedModel);
  }

  @Override
  public ScheduleShiftDto update(ScheduleShiftDto v) throws EntityNotFoundException {
    log.info("Update Schedule Shift {}", v);

    Optional<ScheduleShiftModel> scheduleShiftModel = scheduleShiftRepository.findById(v.getId());
    if (scheduleShiftModel.isEmpty()) {
      throw new EntityNotFoundException("Schedule Shift not found");
    }

    ScheduleShiftModel model = scheduleShiftModel.get();

    if (v.getShiftId() != null) {
      Optional<ShiftModel> shift = shiftRepository.findById(v.getShiftId());
      if (shift.isEmpty()) {
        throw new EntityNotFoundException("Shift not found");
      }
      model.setShift(shift.get());
    }
    model.setRotationIndex(v.getRotationIndex());

    ScheduleShiftModel updateModel = scheduleShiftRepository.save(model);
    return scheduleShiftMapper.modelToDto(updateModel);

  }

  @Override
  public void delete(Integer id) throws EntityNotFoundException {
    log.info("Delete Schedule Shift {}", id);
    Optional<ScheduleShiftModel> scheduleShiftModel = scheduleShiftRepository.findById(id);
    if (scheduleShiftModel.isEmpty()) {
      throw new EntityNotFoundException("Schedule Shift not found");
    }
    scheduleShiftRepository.deleteById(id);
  }

  @Override
  public PageDto<ScheduleShiftDto> paginate(PaginationDto paginationRequest) {
    log.info("Paginate Schedule Shift {}", paginationRequest);

    Specification<ScheduleShiftModel> specification = CommonImpl
        .buildFilterSpecificationDto(paginationRequest.getFilters(), ScheduleShiftDto.class);
    Pageable pageModel = CommonImpl.buildPaginationPage(paginationRequest, "rotationIndex",
        ScheduleShiftDto.class);
    Page<ScheduleShiftModel> page = scheduleShiftRepository.findAll(specification, pageModel);
    List<ScheduleShiftDto> dtoResult = page.getContent().stream()
        .map(scheduleShiftMapper::modelToDto).toList();
    return new PageDto<>(page, dtoResult);
  }

}
