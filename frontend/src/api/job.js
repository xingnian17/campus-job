import request from '@/utils/request'

export const getJobPage = (params) => request.get('/job/page', { params })
export const getJobDetail = (id) => request.get(`/job/${id}`)
export const recommendJobs = (limit = 8) => request.get('/job/recommend', { params: { limit } })

export const createJob = (data) => request.post('/job', data)
export const updateJob = (id, data) => request.put(`/job/${id}`, data)
export const updateJobStatus = (id, status) => request.put(`/job/${id}/status`, null, { params: { status } })
export const getMyJobPage = (params) => request.get('/enterprise/job/page', { params })