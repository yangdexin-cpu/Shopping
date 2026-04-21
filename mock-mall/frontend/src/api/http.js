import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getOrCreateSessionId } from '@/utils/session'

export const SESSION_HEADER = 'X-Mall-Session'

const http = axios.create({
  baseURL: '',
  timeout: 15000,
})

http.interceptors.request.use((config) => {
  const sid = getOrCreateSessionId()
  config.headers = config.headers ?? {}
  config.headers[SESSION_HEADER] = sid
  return config
})

http.interceptors.response.use(
  (r) => r,
  (err) => {
    const msg = err.response?.data?.message || err.message || '请求失败'
    ElMessage.error(typeof msg === 'string' ? msg : '请求失败')
    return Promise.reject(err)
  },
)

export default http
