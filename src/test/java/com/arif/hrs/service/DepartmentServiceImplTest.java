package com.arif.hrs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityNotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.arif.hrs.domain.dto.DepartmentDto;
import com.arif.hrs.domain.dto.PageDto;
import com.arif.hrs.domain.dto.PaginationDto;
import com.arif.hrs.mapper.DepartmentMapper;
import com.arif.hrs.model.DepartmentModel;
import com.arif.hrs.repository.DepartmentRepository;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceImplTest {

  @Mock
  private DepartmentRepository departmentRepository;

  @Mock
  private DepartmentMapper mapper;

  @InjectMocks
  private DepartmentServiceImpl departmentService;

  @Test
  void getOneReturnsMappedDepartmentWhenFound() {
    DepartmentModel model = departmentModel(1, "HR", "Human Resources", null, true);
    DepartmentDto dto = departmentDto(1, "HR", "Human Resources", null, true);
    when(departmentRepository.findById(1)).thenReturn(Optional.of(model));
    when(mapper.modelToDto(model)).thenReturn(dto);

    Optional<DepartmentDto> result = departmentService.getOne(1);

    assertEquals(Optional.of(dto), result);
    verify(mapper).modelToDto(model);
  }

  @Test
  void getOneThrowsWhenDepartmentDoesNotExist() {
    when(departmentRepository.findById(1)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> departmentService.getOne(1));
  }

  @Test
  void createMapsAndSavesDepartment() {
    DepartmentDto request = departmentDto(null, "HR", "Human Resources", null, true);
    DepartmentModel model = departmentModel(null, "HR", "Human Resources", null, true);
    DepartmentModel savedModel = departmentModel(1, "HR", "Human Resources", null, true);
    DepartmentDto savedDto = departmentDto(1, "HR", "Human Resources", null, true);
    when(mapper.dtoToModel(request)).thenReturn(model);
    when(departmentRepository.save(model)).thenReturn(savedModel);
    when(mapper.modelToDto(savedModel)).thenReturn(savedDto);

    DepartmentDto result = departmentService.create(request);

    assertEquals(savedDto, result);
    verify(departmentRepository).save(model);
    verify(mapper).modelToDto(savedModel);
  }

  @Test
  void createThrowsWhenParentDepartmentDoesNotExist() {
    DepartmentDto request = departmentDto(null, "HR", "Human Resources", 2, true);
    when(departmentRepository.existsById(2)).thenReturn(false);

    assertThrows(EntityNotFoundException.class, () -> departmentService.create(request));
  }

  @Test
  void updateChangesDepartmentNameParentAndActiveWithoutChangingCode() {
    DepartmentDto request = departmentDto(1, "NEW", "People", 2, false);
    DepartmentModel existing = departmentModel(1, "HR", "Human Resources", null, true);
    DepartmentModel updated = departmentModel(1, "NEW", "People", 2, false);
    DepartmentModel parent = departmentModel(2, "OPS", "Operations", null, true);
    DepartmentDto updatedDto = departmentDto(1, "HR", "People", 2, false);
    when(departmentRepository.findById(1)).thenReturn(Optional.of(existing));
    when(departmentRepository.findById(2)).thenReturn(Optional.of(parent));
    when(departmentRepository.existsById(2)).thenReturn(true);
    when(mapper.dtoToModel(request)).thenReturn(updated);
    when(departmentRepository.save(existing)).thenReturn(existing);
    when(mapper.modelToDto(existing)).thenReturn(updatedDto);

    DepartmentDto result = departmentService.update(request);

    assertEquals(updatedDto, result);
    assertEquals("HR", existing.getDepartmentCode());
    assertEquals("People", existing.getDepartmentName());
    assertEquals(2, existing.getParentDepartment().getId());
    assertEquals(false, existing.getActive());
    verify(departmentRepository).save(existing);
  }

  @Test
  void updateThrowsWhenParentDepartmentDoesNotExist() {
    DepartmentDto request = departmentDto(1, "HR", "Human Resources", 2, true);
    when(departmentRepository.findById(1)).thenReturn(Optional.of(departmentModel(1, "HR", "Human Resources", null, true)));
    when(departmentRepository.existsById(2)).thenReturn(false);

    assertThrows(EntityNotFoundException.class, () -> departmentService.update(request));
  }

  @Test
  void updateThrowsWhenParentDepartmentIsDescendant() {
    DepartmentDto request = departmentDto(1, "HR", "Human Resources", 2, true);
    DepartmentModel existing = departmentModel(1, "HR", "Human Resources", null, true);
    DepartmentModel descendant = departmentModel(2, "OPS", "Operations", 1, true);
    when(departmentRepository.findById(1)).thenReturn(Optional.of(existing));
    when(departmentRepository.findById(2)).thenReturn(Optional.of(descendant));
    when(departmentRepository.existsById(2)).thenReturn(true);

    assertThrows(IllegalArgumentException.class, () -> departmentService.update(request));
  }

  @Test
  void updateThrowsWhenParentDepartmentIsSelf() {
    DepartmentDto request = departmentDto(1, "HR", "Human Resources", 1, true);
    DepartmentModel existing = departmentModel(1, "HR", "Human Resources", null, true);
    when(departmentRepository.findById(1)).thenReturn(Optional.of(existing));
    when(departmentRepository.existsById(1)).thenReturn(true);

    assertThrows(IllegalArgumentException.class, () -> departmentService.update(request));
  }

  @Test
  void updateThrowsWhenParentHierarchyAlreadyContainsCycle() {
    DepartmentDto request = departmentDto(1, "HR", "Human Resources", 2, true);
    DepartmentModel existing = departmentModel(1, "HR", "Human Resources", null, true);
    DepartmentModel parent = departmentModel(2, "OPS", "Operations", 3, true);
    DepartmentModel ancestor = departmentModel(3, "FIN", "Finance", 2, true);
    when(departmentRepository.findById(1)).thenReturn(Optional.of(existing));
    when(departmentRepository.findById(2)).thenReturn(Optional.of(parent));
    when(departmentRepository.findById(3)).thenReturn(Optional.of(ancestor));
    when(departmentRepository.existsById(2)).thenReturn(true);

    assertThrows(IllegalArgumentException.class, () -> departmentService.update(request));
  }

  @Test
  void updateThrowsWhenDepartmentDoesNotExist() {
    DepartmentDto request = departmentDto(1, "HR", "Human Resources", null, true);
    when(departmentRepository.findById(1)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> departmentService.update(request));
  }

  @Test
  void deleteRemovesExistingDepartment() {
    DepartmentModel model = departmentModel(1, "HR", "Human Resources", null, true);
    when(departmentRepository.findById(1)).thenReturn(Optional.of(model));

    departmentService.delete(1);

    verify(departmentRepository).delete(model);
  }

  @Test
  void deleteThrowsWhenDepartmentDoesNotExist() {
    when(departmentRepository.findById(1)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> departmentService.delete(1));
  }

  @Test
  void paginateUsesDepartmentParentJoinForSorting() {
    PaginationDto request = new PaginationDto();
    request.setPage(1);
    request.setPageSize(10);
    request.setSortBy("parentDepartmentName");
    request.setSortDirection("asc");
    DepartmentModel model = departmentModel(1, "HR", "Human Resources", null, true);
    DepartmentDto dto = departmentDto(1, "HR", "Human Resources", null, true);
    when(departmentRepository.findAll(
        org.mockito.ArgumentMatchers.<Specification<DepartmentModel>>isNull(),
        any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(model), PageRequest.of(0, 10), 1));
    when(mapper.modelToDto(model)).thenReturn(dto);

    PageDto<DepartmentDto> result = departmentService.paginate(request);

    assertEquals(List.of(dto), result.getData());
    ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
    verify(departmentRepository).findAll(
        org.mockito.ArgumentMatchers.<Specification<DepartmentModel>>isNull(),
        pageableCaptor.capture());
    assertEquals("parentDepartment.departmentName",
        pageableCaptor.getValue().getSort().getOrderFor("parentDepartment.departmentName").getProperty());
  }

  private static DepartmentModel departmentModel(
      Integer id, String code, String name, Integer parentId, Boolean active) {
    DepartmentModel model = new DepartmentModel();
    model.setId(id);
    model.setDepartmentCode(code);
    model.setDepartmentName(name);
    model.setActive(active);
    if (parentId != null) {
      DepartmentModel parent = new DepartmentModel();
      parent.setId(parentId);
      model.setParentDepartment(parent);
    }
    return model;
  }

  private static DepartmentDto departmentDto(
      Integer id, String code, String name, Integer parentId, Boolean active) {
    DepartmentDto dto = new DepartmentDto();
    dto.setId(id);
    dto.setDepartmentCode(code);
    dto.setDepartmentName(name);
    dto.setParentDepartmentId(parentId);
    dto.setActive(active);
    return dto;
  }
}
