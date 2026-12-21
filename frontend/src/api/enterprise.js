import request from '@/utils/request'

export const getEnterpriseInfo = () => request.get('/enterprise/info')
export const saveEnterpriseInfo = (data) => request.put('/enterprise/info', data)