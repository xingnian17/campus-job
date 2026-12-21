import request from '@/utils/request'

export const applyJob = (jobId, applyRemark) =>
  request.post('/delivery', null, { params: { jobId, applyRemark } })
export const getMyDeliveryPage = (params) => request.get('/delivery/my', { params })
export const getReceivedDeliveryPage = (params) => request.get('/delivery/received', { params })
export const handleDelivery = (id, data) => request.put(`/delivery/${id}/handle`, data)