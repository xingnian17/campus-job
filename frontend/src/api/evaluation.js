import request from '@/utils/request'

export const createEvaluation = (data) => request.post('/evaluation', data)
export const getEvaluationPage = (params) => request.get('/evaluation/page', { params })