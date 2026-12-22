package com.iagemini.asset_management.repository;

import com.iagemini.asset_management.model.entity.Assignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long>, JpaSpecificationExecutor<Assignment> {

    Optional<Assignment> findByDevice_IdAndEndDateIsNull(Long idDevice);

    List<Assignment> findAllByEmployee_IdAndEndDateIsNull(Long idEmployee);

    Page<Assignment> findAllByEmployee_Id(Long idEmployee, Pageable pageable);

    Page<Assignment> findAllByDevice_Id(Long idDevice, Pageable pageable);

}
