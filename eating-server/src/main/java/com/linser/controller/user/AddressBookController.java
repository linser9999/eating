package com.linser.controller.user;

import com.linser.entity.AddressBook;
import com.linser.result.Result;
import com.linser.service.user.AddressBookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("userAddressBookController")
@RequestMapping("/user/addressBook")
@Slf4j
public class AddressBookController {

    @Autowired
    private AddressBookService addressBookService;

    /**
     * 新增地址
     * @param addressBook
     * @return
     */
    @PostMapping
    public Result save(@RequestBody AddressBook addressBook) {
        log.info("新增地址，{}", addressBook);
        addressBookService.save(addressBook);
        return Result.success();
    }

    /**
     * 查询当前登录用户的所有地址信息
     * @return
     */
    @GetMapping("/list")
    public Result<List<AddressBook>> list() {
        log.info("查询用户地址列表");
        List<AddressBook> addressList = addressBookService.list();
        return Result.success(addressList);
    }

    /**
     * 查询默认地址
     * @return
     */
    @GetMapping("/default")
    public Result<AddressBook> getDefault() {
        log.info("查询默认地址");
        AddressBook defaultAddress = addressBookService.getDefault();
        return Result.success(defaultAddress);
    }

    /**
     * 根据 id 修改地址
     * @param addressBook
     * @return
     */
    @PutMapping
    public Result update(@RequestBody AddressBook addressBook) {
        log.info("修改地址，{}", addressBook);
        addressBookService.update(addressBook);
        return Result.success();
    }

    /**
     * 根据 id 删除地址
     * @param id
     * @return
     */
    @DeleteMapping
    public Result delete(@RequestParam Long id) {
        log.info("删除地址，id: {}", id);
        addressBookService.deleteById(id);
        return Result.success();
    }

    /**
     * 根据 id 查询地址
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public Result<AddressBook> getById(@PathVariable Long id) {
        log.info("根据 id 查询地址，id: {}", id);
        AddressBook addressBook = addressBookService.getById(id);
        return Result.success(addressBook);
    }

    /**
     * 设置默认地址
     * @param addressBook
     * @return
     */
    @PutMapping("/default")
    public Result setDefault(@RequestBody AddressBook addressBook) {
        log.info("设置默认地址，id: {}", addressBook.getId());
        addressBookService.setDefault(addressBook.getId());
        return Result.success();
    }
}
