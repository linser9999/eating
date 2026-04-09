
// ... existing code ...
package com.linser.Mapper;

import com.github.pagehelper.Page;
import com.linser.dto.EmployeePageQueryDTO;
import com.linser.entity.Employee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface EmployeeMapper {

    /**
     * 根据 username 查员工
     * @param username
     * @return
     */
    Employee selectByUsername(String username);

    /**
     * 根据 id 查询员工
     * @param id
     * @return
     */
    @Select("select * from employee where id = #{id}")
    Employee selectById(Long id);

    /**
     * 更新员工信息
     * @param employee
     */
    void update(Employee employee);

    /**
     * 分页查询
     * @param employeePageQueryDTO
     * @return
     */
    Page<Employee> pageQuery(EmployeePageQueryDTO employeePageQueryDTO);

    /**
     * 插入员工
     * @param employee
     */
    void insert(Employee employee);
}