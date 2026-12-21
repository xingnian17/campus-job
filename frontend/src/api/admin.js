import request from '@/utils/request'

export const getEnterpriseAuditPage = (params) => request.get('/admin/enterprise/page', { params })
export const auditEnterprise = (id, data) => request.put(`/admin/enterprise/${id}/audit`, data)

export const getJobAuditPage = (params) => request.get('/admin/job/page', { params })
export const auditJob = (id, data) => request.put(`/admin/job/${id}/audit`, data)

export const getUserPage = (params) => request.get('/admin/user/page', { params })
export const updateUserStatus = (id, status) => request.put(`/admin/user/${id}/status`, null, { params: { status } })

export const getStatOverview = () => request.get('/admin/stat/overview')
export const getStatTrend = () => request.get('/admin/stat/trend')
export const getStatDashboard = () => request.get('/admin/stat/dashboard')