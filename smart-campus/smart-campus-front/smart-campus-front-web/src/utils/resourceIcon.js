// 资源文件图标：统一取 src/assets 下的静态图标
import videoIcon from '@/assets/video.png'
import pdfIcon from '@/assets/pdf.png'
import wordIcon from '@/assets/word.png'
import pptIcon from '@/assets/ppt1.png'
import txtIcon from '@/assets/txt.png'
import excelIcon from '@/assets/excel.png'
import zipIcon from '@/assets/zip.png'
import exeIcon from '@/assets/exe.png'
import imageIcon from '@/assets/image.png'
import musicIcon from '@/assets/music.png'
import otherIcon from '@/assets/others.png'

const EXTENSION_ICON_MAP = {
  // 视频
  mp4: videoIcon,
  avi: videoIcon,
  mov: videoIcon,
  wmv: videoIcon,
  flv: videoIcon,
  mkv: videoIcon,
  webm: videoIcon,
  m4v: videoIcon,
  mpg: videoIcon,
  mpeg: videoIcon,
  // 音频
  mp3: musicIcon,
  wav: musicIcon,
  flac: musicIcon,
  aac: musicIcon,
  m4a: musicIcon,
  ogg: musicIcon,
  // 图片
  jpg: imageIcon,
  jpeg: imageIcon,
  png: imageIcon,
  gif: imageIcon,
  webp: imageIcon,
  bmp: imageIcon,
  svg: imageIcon,
  tif: imageIcon,
  tiff: imageIcon,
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
  bz2: zipIcon,
  // 可执行文件
  exe: exeIcon,
  msi: exeIcon
}

/**
 * 按文件扩展名取图标，未知类型回退到通用文件图标
 */
export function getResourceIcon(fileExt) {
  const ext = (fileExt || '').toLowerCase()
  return EXTENSION_ICON_MAP[ext] || otherIcon
}
