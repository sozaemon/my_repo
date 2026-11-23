package com.arif.hrs.controllers.schedule;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.arif.hrs.controllers.ResponseModel;
import com.arif.hrs.controllers.httpmodel.PageResponse;
import com.arif.hrs.controllers.httpmodel.PaginationRequest;
import com.arif.hrs.controllers.httpmodel.Schedule;
import com.arif.hrs.controllers.util.ControllerUtil;
import com.arif.hrs.domain.dto.PageDto;
import com.arif.hrs.domain.dto.PaginationDto;
import com.arif.hrs.domain.dto.ScheduleDto;
import com.arif.hrs.domain.dto.annotations.ValidationGroups;
import com.arif.hrs.domain.service.ScheduleServiceDomain;
import com.arif.hrs.mapper.ScheduleMapper;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/schedules")
@Slf4j
public class ScheduleController {

  private final ScheduleServiceDomain scheduleService;
  private final ScheduleMapper mapper;

  public ScheduleController(ScheduleServiceDomain scheduleService, ScheduleMapper mapper) {
    this.scheduleService = scheduleService;
    this.mapper = mapper;
  }

  @GetMapping("/{scheduleId}")
  public ResponseEntity<ResponseModel<Schedule>> get(@PathVariable("scheduleId") Integer id) {
    log.info("list all schedule");

    Optional<ScheduleDto> dto = scheduleService.getOne(id);
    return ControllerUtil.createSuccessResponse(mapper.dtoToHttp(dto.get()), "success to fetch schedule");
  }

  @PostMapping("/list")
  public ResponseEntity<ResponseModel<PageResponse<Schedule>>> listSchedule(
      @Valid @RequestBody PaginationRequest request) {
    log.info("list schedule");

    PageDto<ScheduleDto> result = scheduleService.paginate(new PaginationDto(request));

    List<Schedule> schedules = result.getData().stream().map(mapper::dtoToHttp).toList();
    PageResponse<Schedule> response = new PageResponse<>(result, schedules);

    return ControllerUtil.createSuccessResponse(response, "success to fetch schedule");
  }

  @PostMapping("/create")
  public ResponseEntity<ResponseModel<Schedule>> create(
      @Validated(ValidationGroups.Create.class) @RequestBody ScheduleDto v) {
    log.info("create schedule {}", v);

    ScheduleDto dto = scheduleService.create(v);
    return ControllerUtil.createSuccessResponse(mapper.dtoToHttp(dto), "success to create schedule");
  }

  @PutMapping("/update")
  public ResponseEntity<ResponseModel<Schedule>> update(
      @Validated(ValidationGroups.Update.class) @RequestBody ScheduleDto v) {
    log.info("update schedule {}", v);

    ScheduleDto dto = scheduleService.update(v);
    return ControllerUtil.createSuccessResponse(mapper.dtoToHttp(dto), "success to update schedule");
  }

  @DeleteMapping("/delete/{id}")
  public ResponseEntity<ResponseModel<String>> delete(@PathVariable Integer id) {
    log.info("delete schedule {}", id);
    scheduleService.delete(id);
    return ControllerUtil.createSuccessResponse("success to delete schedule", "success to delete schedule");
  }
}
