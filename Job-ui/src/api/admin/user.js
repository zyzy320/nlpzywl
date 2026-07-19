import request from '@/utils/request'

// 管理员端：批量创建企业账号
export function batchCreateTeachers(data) {
  return request({
    url: '/admin/user/teachers/batch',
    method: 'post',
    data: data
  })
}

// 管理员端：查询企业列表
export function listTeachers(query) {
  return request({
    url: '/admin/user/teachers',
    method: 'get',
    params: query
  })
}

// 管理员端：获取企业详情
export function getTeacherInfo(userId) {
  return request({
    url: `/admin/user/teachers/${userId}`,
    method: 'get'
  })
}

// 管理员端：新增单个企业账号
export function insertTeacher(data) {
  return request({
    url: '/admin/user/teachers',
    method: 'post',
    data: data
  })
}

// 管理员端：更新企业账号
export function updateTeacher(data) {
  return request({
    url: '/admin/user/teachers',
    method: 'put',
    data: data
  })
}

// 管理员端：删除企业账号
export function deleteTeachers(userIds) {
  return request({
    url: `/admin/user/teachers/${userIds}`,
    method: 'delete'
  })
}

// 管理员端：重置企业密码
export function resetTeacherPassword(userId, newPassword) {
  return request({
    url: `/admin/user/teachers/${userId}/resetPwd`,
    method: 'put',
    data: { newPassword }
  })
}

// 管理员端：修改企业状态
export function changeTeacherStatus(userId, status) {
  return request({
    url: `/admin/user/teachers/${userId}/status`,
    method: 'put',
    data: { status }
  })
}

// 管理员端：Excel导入企业账号
export function importTeachers(formData) {
  return request({
    url: '/admin/user/teachers/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 管理员端：查询求职者列表
export function listStudents(query) {
  return request({
    url: '/admin/user/students',
    method: 'get',
    params: query
  })
}

// 管理员端：更新求职者账号
export function updateStudent(data) {
  return request({
    url: '/admin/user/students',
    method: 'put',
    data: data
  })
}

// 管理员端：重置求职者密码
export function resetStudentPassword(userId, newPassword) {
  return request({
    url: `/admin/user/students/${userId}/resetPwd`,
    method: 'put',
    data: { newPassword }
  })
}

export function getStudentAvatars(studentNos) {
  return request({
    url: '/admin/user/students/avatars',
    method: 'post',
    data: { studentNos }
  })
}

export function getUserAvatarsByIds(userIds) {
  return request({
    url: '/admin/user/users/avatars',
    method: 'post',
    data: { userIds }
  })
}

export function getStudentAvatarsByNames(names) {
  return request({
    url: '/admin/user/students/avatars-by-names',
    method: 'post',
    data: { names }
  })
}