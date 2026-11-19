// 试卷导出：按右侧预览版式生成打印页，浏览器打印面板中可直接"另存为 PDF"
import { formatScore, groupIndexLabel } from './paperMeta'

function escapeHtml(value) {
  return String(value == null ? '' : value)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;')
}

function renderQuestion(item, index) {
  const score = `<span class="score">（${formatScore(item.score)} 分）</span>`
  const title = `<div class="question-title"><span>${index + 1}.</span><span class="content">${escapeHtml(item.questionContent)}</span>${score}</div>`

  let body = ''
  if (item.questionType === 1 || item.questionType === 2) {
    const options = Array.isArray(item.options) ? item.options : []
    body = `<div class="options">${options
      .map((option) => `<span class="option">${escapeHtml(option.optionLabel)}. ${escapeHtml(option.optionContent)}</span>`)
      .join('')}</div>`
  } else if (item.questionType === 3) {
    body = '<div class="judge">（<span class="blank"></span>）</div>'
  } else {
    body = '<div class="answer"><span>答：</span><span class="answer-line"></span><span class="answer-line"></span></div>'
  }

  return `<div class="question">${title}${body}</div>`
}

function renderGroup(group, index) {
  const questions = group.questions || []
  const total = questions.reduce((sum, item) => sum + Number(item.score || 0), 0)
  const heading = questions.length
    ? `（共 ${questions.length} 题，共 ${formatScore(total)} 分）`
    : ''
  return `<div class="group">
    <div class="group-title">${groupIndexLabel(index)}、${escapeHtml(group.groupName || '未命名分组')}${heading}</div>
    ${questions.map((item, qIndex) => renderQuestion(item, qIndex)).join('')}
  </div>`
}

const PRINT_STYLE = `
  @page { size: A4; margin: 16mm 14mm; }
  * { box-sizing: border-box; }
  body {
    margin: 0;
    font-family: "Microsoft YaHei", "PingFang SC", "SimSun", sans-serif;
    color: #1f2d3d;
    font-size: 14px;
    line-height: 1.9;
    -webkit-print-color-adjust: exact;
    print-color-adjust: exact;
  }
  .paper-title { margin: 0 0 10px; font-size: 22px; font-weight: 700; letter-spacing: 1px; text-align: center; }
  .paper-meta { text-align: center; font-size: 13px; color: #606266; }
  .paper-desc {
    margin-top: 16px; padding: 10px 14px; font-size: 13px; line-height: 1.7; color: #606266;
    border: 1px dashed #dcdfe6; border-radius: 4px; white-space: pre-wrap;
  }
  .group { margin-top: 26px; }
  .group-title {
    padding-bottom: 6px; margin-bottom: 14px; font-size: 16px; font-weight: 700;
    border-bottom: 1px solid #dcdfe6; page-break-after: avoid;
  }
  .question { margin-bottom: 18px; page-break-inside: avoid; }
  .question-title { display: flex; align-items: flex-start; gap: 6px; }
  .content { flex: 1; white-space: pre-wrap; word-break: break-word; }
  .score { flex-shrink: 0; font-size: 12px; color: #606266; }
  .options { display: flex; flex-wrap: wrap; gap: 4px 20px; padding-left: 24px; margin-top: 2px; }
  .option { width: 45%; word-break: break-word; }
  .judge { padding-left: 24px; }
  .blank { display: inline-block; width: 56px; border-bottom: 1px solid #333; }
  .answer { padding-left: 24px; margin-top: 6px; }
  .answer-line { display: block; height: 1px; margin-top: 18px; background: #dcdfe6; }
`

/**
 * 打开打印窗口并唤起打印面板，内容与右侧预览一致
 * @param {{ paperName: string, previewMeta: string, description: string, groups: Array }} paper
 * @returns {boolean} 弹窗被浏览器拦截时返回 false
 */
export function exportPaperPdf(paper) {
  const groups = (paper.groups || []).map((group, index) => renderGroup(group, index)).join('')
  const html = `<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8" />
  <title>${escapeHtml(paper.paperName || '未命名试卷')}</title>
  <style>${PRINT_STYLE}</style>
</head>
<body>
  <h2 class="paper-title">${escapeHtml(paper.paperName || '未命名试卷')}</h2>
  <div class="paper-meta">${escapeHtml(paper.previewMeta)}</div>
  ${paper.description ? `<div class="paper-desc">${escapeHtml(paper.description)}</div>` : ''}
  ${groups}
</body>
</html>`

  const win = window.open('', '_blank', 'width=900,height=1000')
  if (!win) return false
  win.document.open()
  win.document.write(html)
  win.document.close()
  win.focus()
  win.setTimeout(() => win.print(), 300)
  return true
}
