// 界面小组件共用的头像与首字工具

const AVATAR_GRADIENTS = [
  'linear-gradient(145deg, #4a4a52, #1c1c20)',
  'linear-gradient(145deg, #5c5c66, #24242a)',
  'linear-gradient(145deg, #3d3d46, #18181c)',
  'linear-gradient(145deg, #6a6a74, #2c2c33)',
]

export function initialOf(name) {
  const s = String(name || '').trim()
  if (!s) return 'U'
  const ch = Array.from(s)[0]
  return /[a-z]/.test(ch) ? ch.toUpperCase() : ch
}

export function avatarStyle(name) {
  let sum = 0
  for (const ch of String(name || '')) sum += ch.codePointAt(0)
  return { background: AVATAR_GRADIENTS[sum % AVATAR_GRADIENTS.length] }
}