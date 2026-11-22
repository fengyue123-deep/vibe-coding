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

// 加载资源上传人选项（供资源选择弹窗按上传人筛选）
export function loadResourceUploaderOptions() {
  return request({
    url: '/resourceInfo/getUploaderOptions',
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

// 创建分片上传任务：先落库（状态=上传中），返回每个文件的分片规则
export function createUploadTasks({ parentId, resourceType, files }) {
  return request({
    url: '/resourceInfo/createUploadTask',
    method: 'post',
    data: { parentId, resourceType, files }
  })
}

// 上传单个分片
export function uploadChunk({ resourceId, chunkIndex, chunk }) {
  const formData = new FormData()
  formData.append('resourceId', resourceId)
  formData.append('chunkIndex', chunkIndex)
  formData.append('chunk', chunk)
  return request({
    url: '/resourceInfo/uploadChunk',
    method: 'post',
    data: formData,
    timeout: 120000
  })
}

// 中止上传任务（清理临时分片并将未完成的记录置为上传失败）
export function abortUploadTask(resourceId) {
  return request({
    url: '/resourceInfo/abortUploadTask',
    method: 'post',
    data: { resourceId }
  })
}

// 查询上传任务处理状态（1上传中 2转码中 3上传成功 4转码失败 5上传失败）
export function getUploadTaskStatus(resourceId) {
  return request({
    url: '/resourceInfo/getUploadTaskStatus',
    method: 'get',
    params: { resourceId }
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

// 获取视频播放凭证（返回 { ticket, hls }，hls 标识是否可走切片播放）
export function getResourcePlayTicket(resourceId) {
  return request({
    url: '/resourceInfo/getPlayTicket',
    method: 'get',
    params: { resourceId }
  })
}

// 获取视频封面（二进制响应，供列表图标展示）
export function getResourceCover(resourceId) {
  return request({
    url: '/resourceInfo/getCover',
    method: 'get',
    params: { resourceId },
    responseType: 'blob'
  })
}

// 下载文件（二进制响应）
// 大视频下载耗时远超默认 15 秒超时，timeout: 0 表示不限制，避免中途被中断
export function downloadResource(resourceId) {
  return request({
    url: '/resourceInfo/download',
    method: 'get',
    params: { resourceId },
    responseType: 'blob',
    timeout: 0
  })
}
