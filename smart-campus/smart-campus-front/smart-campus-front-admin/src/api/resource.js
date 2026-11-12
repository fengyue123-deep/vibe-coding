// 资源管理接口
// 与后端 /resourceInfo 模块对齐：目录树 / 目录增删改 / 文件列表 / 上传 / 重新上传 / 转移 / 删除 / 下载。
import request from '@/utils/request'

// 分页查询当前目录（含子目录）下的文件
export function loadResourceList(params = {}) {
  return request({
    url: '/resourceInfo/loadDataList',
    method: 'post',
    data: params
  })
}

// 加载完整目录树
export function loadDirectoryTree() {
  return request({
    url: '/resourceInfo/loadDirectoryTree',
    method: 'get'
  })
}

// 新增目录
export function addDirectory(data) {
  return request({
    url: '/resourceInfo/addDirectory',
    method: 'post',
    data
  })
}

// 修改目录（重命名 / 调整上级目录）
export function updateDirectory(data) {
  return request({
    url: '/resourceInfo/updateDirectory',
    method: 'post',
    data
  })
}

// 目录同级排序（仅支持同一上级目录下的目录重新排序）
export function saveDirectorySort(parentId, resourceIds) {
  return request({
    url: '/resourceInfo/saveDirectorySort',
    method: 'post',
    data: { parentId, resourceIds }
  })
}

// 删除目录（目录及其子目录下的文件上移）
export function deleteDirectory(resourceId) {
  return request({
    url: '/resourceInfo/deleteDirectory',
    method: 'post',
    data: { resourceId }
  })
}

// 修改文件基本信息
export function updateResource(data) {
  return request({
    url: '/resourceInfo/update',
    method: 'post',
    data
  })
}

// 批量转移文件
export function transferResources(resourceIds, targetParentId) {
  return request({
    url: '/resourceInfo/transfer',
    method: 'post',
    data: { resourceIds, targetParentId }
  })
}

// 上传文件（多文件）
export function uploadResources({ files, parentId, resourceType }) {
  const formData = new FormData()
  files.forEach((file) => formData.append('files', file))
  formData.append('parentId', parentId || '0')
  formData.append('resourceType', resourceType)
  return request({
    url: '/resourceInfo/upload',
    method: 'post',
    data: formData
  })
}

// 重新上传文件
export function reuploadResource(resourceId, file) {
  const formData = new FormData()
  formData.append('resourceId', resourceId)
  formData.append('file', file)
  return request({
    url: '/resourceInfo/reupload',
    method: 'post',
    data: formData
  })
}

// 删除文件
export function deleteResource(resourceId) {
  return request({
    url: '/resourceInfo/delete',
    method: 'post',
    data: { resourceId }
  })
}

// 下载文件（二进制响应）
export function downloadResource(resourceId) {
  return request({
    url: '/resourceInfo/download',
    method: 'get',
    params: { resourceId },
    responseType: 'blob'
  })
}
