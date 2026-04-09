package com.linser.Mapper;

import com.linser.entity.AddressBook;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface AddressBookMapper {

    /**
     * 根据 id 查询地址
     * @param id
     * @return
     */
    @Select("select * from address_book where id = #{id}")
    AddressBook getById(Long id);

    /**
     * 根据用户 id 查询所有地址
     * @param userId
     * @return
     */
    @Select("select * from address_book where user_id = #{userId}")
    List<AddressBook> list(Long userId);

    /**
     * 插入地址
     * @param addressBook
     */
    @Insert("insert into address_book (user_id, consignee, phone, sex, province_code, province_name, " +
            "city_code, city_name, district_code, district_name, detail, label, is_default) " +
            "values (#{userId}, #{consignee}, #{phone}, #{sex}, #{provinceCode}, #{provinceName}, " +
            "#{cityCode}, #{cityName}, #{districtCode}, #{districtName}, #{detail}, #{label}, #{isDefault})")
    void insert(AddressBook addressBook);

    /**
     * 更新地址
     * @param addressBook
     */
    @Update("<script>" +
            "update address_book " +
            "<set>" +
            "<if test='consignee != null'>consignee = #{consignee},</if>" +
            "<if test='phone != null'>phone = #{phone},</if>" +
            "<if test='sex != null'>sex = #{sex},</if>" +
            "<if test='provinceCode != null'>province_code = #{provinceCode},</if>" +
            "<if test='provinceName != null'>province_name = #{provinceName},</if>" +
            "<if test='cityCode != null'>city_code = #{cityCode},</if>" +
            "<if test='cityName != null'>city_name = #{cityName},</if>" +
            "<if test='districtCode != null'>district_code = #{districtCode},</if>" +
            "<if test='districtName != null'>district_name = #{districtName},</if>" +
            "<if test='detail != null'>detail = #{detail},</if>" +
            "<if test='label != null'>label = #{label},</if>" +
            "<if test='isDefault != null'>is_default = #{isDefault},</if>" +
            "</set>" +
            "where id = #{id}" +
            "</script>")
    void update(AddressBook addressBook);

    /**
     * 删除地址
     * @param id
     */
    @Delete("delete from address_book where id = #{id}")
    void deleteById(Long id);
}
