import request from '../utils/request'

/** 分页查询客户。 */
export function getCustomers(params) {
  return request({
    url: '/api/customers',
    method: 'get',
    params
  })
}

/** 新增客户。 */
export function createCustomer(data) {
  return request({
    url: '/api/customers',
    method: 'post',
    data
  })
}

/** 编辑客户。 */
export function updateCustomer(id, data) {
  return request({
    url: `/api/customers/${id}`,
    method: 'put',
    data
  })
}

/** 软删除客户。 */
export function deleteCustomer(id) {
  return request({
    url: `/api/customers/${id}`,
    method: 'delete'
  })
}
