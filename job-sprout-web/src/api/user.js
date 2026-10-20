import request from '../utils/request'

// 当前用户资料
export const getUserProfile = () => request.get('/user/profile')

// 更新当前用户资料
export const updateUserProfile = (data) => request.put('/user/profile', data)

// 修改密码
export const changePassword = (data) => request.put('/user/password', data)
