package com.iagemini.asset_management.repository;

import com.iagemini.asset_management.model.entity.Device;
import com.iagemini.asset_management.model.entity.DeviceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Long>, JpaSpecificationExecutor<Device> {

    boolean existsBySerialNumberIgnoreCase(String serialNumber);

    List<Device> findAllByStatus(DeviceStatus status);
}
