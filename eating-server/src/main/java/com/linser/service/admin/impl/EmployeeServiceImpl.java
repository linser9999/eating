package com.linser.service.admin.impl;

import cn.hutool.core.bean.BeanUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.linser.Mapper.EmployeeMapper;
import com.linser.context.JwtClaimsConstant;
import com.linser.context.MessageConstant;
import com.linser.context.PasswordConstant;
import com.linser.context.StatusConstant;
import com.linser.dto.EmployeeDTO;
import com.linser.dto.EmployeeLoginDTO;
import com.linser.dto.EmployeePageQueryDTO;
import com.linser.dto.PasswordEditDTO;
import com.linser.entity.Employee;
import com.linser.exception.AccountLockedException;
import com.linser.exception.AccountNotFoundException;
import com.linser.exception.PasswordErrorException;
import com.linser.properties.JwtProperties;
import com.linser.result.PageResult;
import com.linser.service.admin.EmployeeService;
import com.linser.utils.JwtUtil;
import com.linser.vo.EmployeeLoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;


@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    public EmployeeMapper employeeMapper;

    @Autowired
    public JwtProperties jwtProperties;

    /**
     * 用户登录
     *
     * @param employeeLoginDTO
     * @return
     */
    @Override
    public EmployeeLoginVO login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();

        // 根据 username 查 Employee 对象
        Employee employee = employeeMapper.selectByUsername(username);

        if (employee == null) {
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        // 加密比对密码不一致
        if (!employee.getPassword().equals(DigestUtils.md5DigestAsHex(password.getBytes()))) {
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        // 账号被锁定
        if (employee.getStatus().equals(StatusConstant.DISABLE)) {
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        EmployeeLoginVO employeevo = BeanUtil.copyProperties(employee, EmployeeLoginVO.class);

        // 生成 token
        HashMap<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employeevo.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims
        );

        employeevo.setToken(token);

        return employeevo;
    }

    /**
     * 修改密码
     *
     * @param passwordEditDTO
     */
    @Override
    public void editPassword(PasswordEditDTO passwordEditDTO) {
        Long empId = passwordEditDTO.getEmpId();
        String oldPassword = passwordEditDTO.getOldPassword();
        String newPassword = passwordEditDTO.getNewPassword();

        // 根据员工 ID 查询员工信息
        Employee employee = employeeMapper.selectById(empId);

        if (employee == null) {
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        // 验证旧密码
        if (!employee.getPassword().equals(DigestUtils.md5DigestAsHex(oldPassword.getBytes()))) {
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        // 更新密码
        employee.setPassword(DigestUtils.md5DigestAsHex(newPassword.getBytes()));
        employee.setUpdateTime(LocalDateTime.now());
        employee.setUpdateUser(empId);

        employeeMapper.update(employee);
    }

    /**
     * 启用、禁用员工账号
     *
     * @param status
     * @param id
     */
    @Override
    public void updateStatus(Integer status, Long id) {
        Employee employee = Employee.builder()
                .id(id)
                .status(status)
                .updateTime(LocalDateTime.now())
                .build();

        employeeMapper.update(employee);
    }

    /**
     * 员工分页查询
     *
     * @param employeePageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO) {
        // 设置分页参数
        PageHelper.startPage(employeePageQueryDTO.getPage(), employeePageQueryDTO.getPageSize());

        // 执行查询
        Page<Employee> page = employeeMapper.pageQuery(employeePageQueryDTO);

        // 封装结果
        long total = page.getTotal();
        List<Employee> records = page.getResult();

        return new PageResult(total, records);
    }

    /**
     * 新增员工
     *
     * @param employeeDTO
     */
    @Override
    public void save(EmployeeDTO employeeDTO) {
        Employee employee = BeanUtil.copyProperties(employeeDTO, Employee.class);

        // 补 前后端大小写不一致的 坑
        employee.setUserName(employeeDTO.getUsername());

        // 设置默认密码（123456）
        employee.setPassword(DigestUtils.md5DigestAsHex(PasswordConstant.DEFAULT_PASSWORD.getBytes()));

        // 设置状态为禁用
        employee.setStatus(StatusConstant.DISABLE);

        // 设置创建时间
        employee.setCreateTime(LocalDateTime.now());

        // 设置更新时间
        employee.setUpdateTime(LocalDateTime.now());

        employeeMapper.insert(employee);
    }

    /**
     * 根据 id 查询员工
     *
     * @param id
     * @return
     */
    @Override
    public Employee getById(Long id) {
        return employeeMapper.selectById(id);
    }

    /**
     * 编辑员工信息
     *
     * @param employeeDTO
     */
    @Override
    public void update(EmployeeDTO employeeDTO) {
        Employee employee = BeanUtil.copyProperties(employeeDTO, Employee.class);

        // 设置更新时间
        employee.setUpdateTime(LocalDateTime.now());

        employeeMapper.update(employee);
    }
}
