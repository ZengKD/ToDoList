import request from '@/utils/request'

export function getCategoryList() {
  return request({
    url: '/dict/category/list',
    method: 'get'
  })
}

export function addCategory(name) {
  return request({
    url: '/dict/category',
    method: 'post',
    data: { name }
  })
}

export function updateCategory(id, name) {
  return request({
    url: `/dict/category/${id}`,
    method: 'put',
    data: { name }
  })
}

export function deleteCategory(id) {
  return request({
    url: `/dict/category/${id}`,
    method: 'delete'
  })
}

export function getImportanceList() {
  return request({
    url: '/dict/importance/list',
    method: 'get'
  })
}

export function addImportance(name) {
  return request({
    url: '/dict/importance',
    method: 'post',
    data: { name }
  })
}

export function updateImportance(id, name) {
  return request({
    url: `/dict/importance/${id}`,
    method: 'put',
    data: { name }
  })
}

export function deleteImportance(id) {
  return request({
    url: `/dict/importance/${id}`,
    method: 'delete'
  })
}

export function getStatusList() {
  return request({
    url: '/dict/status/list',
    method: 'get'
  })
}

export function addStatus(name) {
  return request({
    url: '/dict/status',
    method: 'post',
    data: { name }
  })
}

export function updateStatus(id, name) {
  return request({
    url: `/dict/status/${id}`,
    method: 'put',
    data: { name }
  })
}

export function deleteStatus(id) {
  return request({
    url: `/dict/status/${id}`,
    method: 'delete'
  })
}

export function getAllDict() {
  return request({
    url: '/dict/all',
    method: 'get'
  })
}
