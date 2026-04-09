package com.linser.service.admin;

import com.linser.dto.EmployeeDTO;
import com.linser.dto.EmployeeLoginDTO;
import com.linser.dto.EmployeePageQueryDTO;
import com.linser.dto.PasswordEditDTO;
import com.linser.entity.Employee;
import com.linser.result.PageResult;
import com.linser.vo.EmployeeLoginVO;

public interface EmployeeService {

    EmployeeLoginVO login(EmployeeLoginDTO employeeLoginDTO);

    void editPassword(PasswordEditDTO passwordEditDTO);

    void updateStatus(Integer status, Long id);

    PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO);

    void save(EmployeeDTO employeeDTO);

    Employee getById(Long id);

    void update(EmployeeDTO employeeDTO);
}
