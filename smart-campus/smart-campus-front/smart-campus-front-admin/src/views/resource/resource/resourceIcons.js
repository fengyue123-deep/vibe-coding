// 资源类型图标：统一取 src/assets 下的静态图标
import videoIcon from '@/assets/video.png'
import pdfIcon from '@/assets/pdf.png'
import wordIcon from '@/assets/word.png'
import pptIcon from '@/assets/ppt1.png'
import txtIcon from '@/assets/txt.png'
import excelIcon from '@/assets/excel.png'
import zipIcon from '@/assets/zip.png'
import exeIcon from '@/assets/exe.png'
import otherIcon from '@/assets/others.png'
import folderIcon from '@/assets/folder.png'

export { folderIcon }

const EXTENSION_ICON_MAP = {
  // 视频 / 音频统一使用播放图标
  mp4: videoIcon,
  avi: videoIcon,
  mov: videoIcon,
  wmv: videoIcon,
  flv: videoIcon,
  mkv: videoIcon,
  webm: videoIcon,
  mp3: videoIcon,
  wav: videoIcon,
  flac: videoIcon,
  aac: videoIcon,
  m4a: videoIcon,
  ogg: videoIcon,
  // 文档
  pdf: pdfIcon,
  doc: wordIcon,
  docx: wordIcon,
  wps: wordIcon,
  ppt: pptIcon,
  pptx: pptIcon,
  txt: txtIcon,
  md: txtIcon,
  xls: excelIcon,
  xlsx: excelIcon,
  csv: excelIcon,
  // 压缩包
  zip: zipIcon,
  rar: zipIcon,
  '7z': zipIcon,
  tar: zipIcon,
  gz: zipIcon,
  // 可执行文件
  exe: exeIcon,
  msi: exeIcon
}

const TYPE_ICON_MAP = {
  // 1视频 2图片 3文档 4压缩包 5其他
  1: videoIcon,
  2: otherIcon,
  3: otherIcon,
  4: zipIcon,
  5: otherIcon
}

export function getResourceIcon(row) {
  const ext = (row?.fileExt || '').toLowerCase()
  return EXTENSION_ICON_MAP[ext] || TYPE_ICON_MAP[row?.resourceType] || otherIcon
}
