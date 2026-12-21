/**
 * 表单校验规则集合：字段级提示文案与前端校验的唯一来源
 * 与《表单校验规则》表对应，后端仍会做二次校验
 */

/** 手机号：11 位数字且以 1 开头 */
export const PHONE_REG = /^1\d{10}$/

export const required = (message, trigger = 'blur') => [{ required: true, message, trigger }]

export const phoneRule = [
  { required: false, message: '请输入手机号', trigger: 'blur' },
  { pattern: PHONE_REG, message: '手机号需为 11 位数字', trigger: 'blur' }
]

export const phoneRequiredRule = [
  { required: true, message: '请输入手机号', trigger: 'blur' },
  { pattern: PHONE_REG, message: '手机号需为 11 位数字', trigger: 'blur' }
]

export const emailRule = [{ type: 'email', message: '邮箱格式不正确，例如 name@example.com', trigger: 'blur' }]

export const lengthRule = (min, max, message) => [{ min, max, message, trigger: 'blur' }]

/** 金额：必须为大于 0 的数字 */
export const positiveNumberRule = (message = '请输入大于 0 的数值') => [
  {
    validator: (rule, value, callback) => {
      if (value === null || value === undefined || value === '') {
        callback(new Error(message))
        return
      }
      const num = Number(value)
      if (Number.isNaN(num) || num <= 0) {
        callback(new Error(message))
        return
      }
      callback()
    },
    trigger: 'blur'
  }
]

/** 富文本/长文本：去空格后不得为空 */
export const notBlankRule = (message) => [
  {
    validator: (rule, value, callback) => {
      if (!value || !String(value).trim()) {
        callback(new Error(message))
        return
      }
      callback()
    },
    trigger: 'blur'
  }
]

/** 统一执行校验，返回是否通过，避免 validate 抛错打断后续逻辑 */
export const validateForm = async (formRef) => {
  if (!formRef) return true
  try {
    await formRef.validate()
    return true
  } catch (e) {
    return false
  }
}