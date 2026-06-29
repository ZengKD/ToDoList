import request from '@/utils/request'

export function createTodo(data) {
  return request({
    url: '/todo',
    method: 'post',
    data
  })
}

export function getTodoList(params) {
  return request({
    url: '/todo/list',
    method: 'get',
    params
  })
}

export function getTodoById(id) {
  return request({
    url: `/todo/${id}`,
    method: 'get'
  })
}

export function updateTodo(id, data) {
  return request({
    url: `/todo/${id}`,
    method: 'put',
    data
  })
}

export function deleteTodo(id) {
  return request({
    url: `/todo/${id}`,
    method: 'delete'
  })
}

export function completeTodo(id) {
  return request({
    url: `/todo/${id}/complete`,
    method: 'put'
  })
}

export function uncompleteTodo(id) {
  return request({
    url: `/todo/${id}/uncomplete`,
    method: 'put'
  })
}

export function batchDeleteTodo(ids) {
  return request({
    url: '/todo/batch',
    method: 'delete',
    data: { ids }
  })
}

export function batchCompleteTodo(ids) {
  return request({
    url: '/todo/batch/complete',
    method: 'put',
    data: { ids }
  })
}
