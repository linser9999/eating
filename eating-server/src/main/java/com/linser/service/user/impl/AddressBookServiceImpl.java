package com.linser.service.user.impl;

import com.linser.Mapper.AddressBookMapper;
import com.linser.context.BaseContext;
import com.linser.context.DefaultConstant;
import com.linser.context.MessageConstant;
import com.linser.entity.AddressBook;
import com.linser.exception.AddressBookBusinessException;
import com.linser.service.user.AddressBookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service("userAddressBookServiceImpl")
@Slf4j
public class AddressBookServiceImpl implements AddressBookService {

    @Autowired
    private AddressBookMapper addressBookMapper;

    /**
     * 新增地址
     * @param addressBook
     */
    @Override
    @Transactional
    public void save(AddressBook addressBook) {
        // 获取当前用户 ID
        Long userId = BaseContext.getCurrentId();

        // 设置用户 ID
        addressBook.setUserId(userId);

        // 如果是默认地址，先将其他地址取消默认
        // 并设置该地址为默认
        if (addressBook.getIsDefault() != null && addressBook.getIsDefault() == 1) {
            cancelDefault(userId);
            // 设置为默认
            addressBook.setIsDefault(DefaultConstant.DEFAULT);
        }

        // 设置为不默认
        addressBook.setIsDefault(DefaultConstant.NOT_DEFAULT);

        // 插入地址
        addressBookMapper.insert(addressBook);

        log.info("新增地址，userId: {}, addressBookId: {}", userId, addressBook.getId());
    }

    /**
     * 查询当前登录用户的所有地址信息
     * @return
     */
    @Override
    public List<AddressBook> list() {
        // 获取当前用户 ID
        Long userId = BaseContext.getCurrentId();

        // 查询地址列表
        List<AddressBook> addressList = addressBookMapper.list(userId);

        log.info("查询用户地址列表，userId: {}, 地址数量：{}", userId, addressList.size());

        return addressList;
    }

    /**
     * 查询默认地址
     * @return
     */
    @Override
    public AddressBook getDefault() {
        // 获取当前用户 ID
        Long userId = BaseContext.getCurrentId();

        // 查询用户所有地址
        List<AddressBook> addressList = addressBookMapper.list(userId);

        // 查找默认地址
        AddressBook defaultAddress = null;
        if (addressList != null && !addressList.isEmpty()) {
            for (AddressBook address : addressList) {
                if (address.getIsDefault() != null && address.getIsDefault() == 1) {
                    defaultAddress = address;
                    break;
                }
            }
        }

        log.info("查询默认地址，userId: {}, 是否找到：{}", userId, defaultAddress != null);

        return defaultAddress;
    }

    /**
     * 根据 id 修改地址
     * @param addressBook
     */
    @Override
    @Transactional
    public void update(AddressBook addressBook) {
        // 获取当前用户 ID
        Long userId = BaseContext.getCurrentId();

        // 查询原地址信息
        AddressBook oldAddress = addressBookMapper.getById(addressBook.getId());
        if (oldAddress == null) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_NOT_FOUND);
        }

        // 验证地址是否属于当前用户
        if (!oldAddress.getUserId().equals(userId)) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_NOT_FOUND);
        }

        // 如果设置为默认地址，先将其他地址取消默认
        if (addressBook.getIsDefault() != null && addressBook.getIsDefault() == 1) {
            cancelDefault(userId);
        }

        // 更新地址
        addressBookMapper.update(addressBook);

        log.info("修改地址，userId: {}, addressBookId: {}", userId, addressBook.getId());
    }

    /**
     * 根据 id 删除地址
     * @param id
     */
    @Override
    @Transactional
    public void deleteById(Long id) {
        // 获取当前用户 ID
        Long userId = BaseContext.getCurrentId();

        // 查询地址信息
        AddressBook addressBook = addressBookMapper.getById(id);
        if (addressBook == null) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_NOT_FOUND);
        }

        // 验证地址是否属于当前用户
        if (!addressBook.getUserId().equals(userId)) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_NOT_FOUND);
        }

        // 删除地址
        addressBookMapper.deleteById(id);

        log.info("删除地址，userId: {}, addressBookId: {}", userId, id);
    }

    /**
     * 根据 id 查询地址
     * @param id
     * @return
     */
    @Override
    public AddressBook getById(Long id) {
        // 获取当前用户 ID
        Long userId = BaseContext.getCurrentId();

        // 查询地址
        AddressBook addressBook = addressBookMapper.getById(id);
        if (addressBook == null) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_NOT_FOUND);
        }

        // 验证地址是否属于当前用户
        if (!addressBook.getUserId().equals(userId)) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_NOT_FOUND);
        }

        return addressBook;
    }

    /**
     * 设置默认地址
     * @param id
     */
    @Override
    @Transactional
    public void setDefault(Long id) {
        // 获取当前用户 ID
        Long userId = BaseContext.getCurrentId();

        // 查询地址信息
        AddressBook addressBook = addressBookMapper.getById(id);
        if (addressBook == null) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_NOT_FOUND);
        }

        // 验证地址是否属于当前用户
        if (!addressBook.getUserId().equals(userId)) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_NOT_FOUND);
        }

        // 取消其他地址的默认状态
        cancelDefault(userId);

        // 设置当前地址为默认地址
        AddressBook updateAddress = AddressBook.builder()
                .id(id)
                .isDefault(1)
                .build();
        addressBookMapper.update(updateAddress);

        log.info("设置默认地址，userId: {}, addressBookId: {}", userId, id);
    }

    /**
     * 取消当前用户所有地址的默认状态
     * @param userId
     */
    private void cancelDefault(Long userId) {
        List<AddressBook> addressList = addressBookMapper.list(userId);
        if (addressList != null && !addressList.isEmpty()) {
            for (AddressBook address : addressList) {
                if (address.getIsDefault() != null && address.getIsDefault() == 1) {
                    AddressBook updateAddress = AddressBook.builder()
                            .id(address.getId())
                            .isDefault(0)
                            .build();
                    addressBookMapper.update(updateAddress);
                }
            }
        }
    }
}
