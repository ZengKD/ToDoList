import request from '@/utils/request'

export function generateReport(data) {
  return request({
    url: '/report/generate',
    method: 'post',
    data,
    timeout: 60000
  })
}