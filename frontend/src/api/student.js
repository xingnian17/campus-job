import request from '@/utils/request'

export const getResume = () => request.get('/student/resume')
export const saveResume = (data) => request.put('/student/resume', data)