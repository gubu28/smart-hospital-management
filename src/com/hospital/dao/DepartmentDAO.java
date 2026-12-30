package com.hospital.dao;

import com.hospital.model.Department;
import java.util.List;
import java.util.Optional;

public interface DepartmentDAO {
    Department create(Department department);
    Optional<Department> findById(Long id);
    Optional<Department> findByCode(String code);
    List<Department> findAll();
    boolean update(Department department);
    boolean delete(Long id);
}
