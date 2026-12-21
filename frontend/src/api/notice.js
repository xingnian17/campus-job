import request from '@/utils/request'

export const getNoticePage = (params) => request.get('/notice/page', { params })
export const createNotice = (data) => request.post('/admin/notice', data)
export const updateNotice = (id, data) => request.put(`/admin/notice/${id}`, data)
export const deleteNotice = (id) => request.delete(`/admin/notice/${id}`)