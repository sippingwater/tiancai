package com.trae.crm.mapper;

import com.trae.crm.dto.CustomerQueryDTO;
import com.trae.crm.entity.Customer;
import com.trae.crm.vo.CustomerVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 客户持久化接口。
 */
public interface CustomerMapper {

    List<CustomerVO> selectPage(CustomerQueryDTO queryDTO);

    CustomerVO selectVOById(@Param("id") Long id);

    Customer selectActiveByIdForUpdate(@Param("id") Long id);

    long countByEmail(@Param("email") String email, @Param("excludeId") Long excludeId);

    long countOpportunitiesByCustomerId(@Param("customerId") Long customerId);

    int insert(Customer customer);

    int update(Customer customer);

    int softDelete(@Param("id") Long id);
}
