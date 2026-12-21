import request from '@/utils/request'

export const getMessagePage = (params) => request.get('/message/page', { params })
export const readMessage = (id) => request.put(`/message/${id}/read`)