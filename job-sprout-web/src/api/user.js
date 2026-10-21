import request from '../utils/request'
import { useUserStore } from '@/stores/user'

// 当前用户资料
export const getUserProfile = () => request.get('/user/profile')

// 更新当前用户资料
export const updateUserProfile = async (data) => {
  const result = await request.put('/user/profile', data)
  useUserStore().updateUserInfo(result.data || data)
  return result
}

// 修改密码
export const changePassword = (data) => request.put('/user/password', data)
