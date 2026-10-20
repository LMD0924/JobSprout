import { onMounted, onBeforeUnmount } from 'vue'

/**
 * 滚动动画 composable
 * - .reveal 元素进入视口时添加 .show 类（淡入上移）
 * - .counter 元素进入视口时执行数字递增动画
 * - .magnetic 按钮鼠标磁性跟随效果
 */
export function useScrollAnimations() {
  let revealObs = null
  let counterObs = null
  let dynamicObs = null

  function initReveal() {
    revealObs = new IntersectionObserver((entries) => {
      entries.forEach((entry, i) => {
        if (entry.isIntersecting) {
          setTimeout(() => entry.target.classList.add('show'), i * 60)
          revealObs.unobserve(entry.target)
        }
      })
    }, { threshold: 0.1 })
    document.querySelectorAll('.reveal').forEach((el) => revealObs.observe(el))
  }

  function initCounters() {
    counterObs = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          const el = entry.target
          const target = +el.dataset.target
          const duration = 1600
          const start = performance.now()
          const step = (now) => {
            const p = Math.min((now - start) / duration, 1)
            const eased = 1 - Math.pow(1 - p, 3)
            el.textContent = Math.floor(eased * target).toLocaleString()
            if (p < 1) requestAnimationFrame(step)
            else el.textContent = target.toLocaleString()
          }
          requestAnimationFrame(step)
          counterObs.unobserve(el)
        }
      })
    }, { threshold: 0.5 })
    document.querySelectorAll('.counter').forEach((el) => counterObs.observe(el))
  }

  function initMagnetic() {
    document.querySelectorAll('.magnetic').forEach((btn) => {
      btn.addEventListener('mousemove', onMagneticMove)
      btn.addEventListener('mouseleave', onMagneticLeave)
    })
  }

  function onMagneticMove(e) {
    const btn = e.currentTarget
    const rect = btn.getBoundingClientRect()
    const x = e.clientX - rect.left
    const y = e.clientY - rect.top
    const cx = rect.width / 2
    const cy = rect.height / 2
    btn.style.transform = `translate(${(x - cx) * 0.25}px, ${(y - cy) * 0.35}px)`
    btn.style.setProperty('--mx', x + 'px')
    btn.style.setProperty('--my', y + 'px')
  }

  function onMagneticLeave(e) {
    e.currentTarget.style.transform = ''
  }

  function cleanupMagnetic() {
    document.querySelectorAll('.magnetic').forEach((btn) => {
      btn.removeEventListener('mousemove', onMagneticMove)
      btn.removeEventListener('mouseleave', onMagneticLeave)
    })
  }

  // 异步数据加载后动态插入的 .reveal / .counter 也能被监听
  function watchDynamic() {
    dynamicObs = new MutationObserver((mutations) => {
      mutations.forEach((m) => {
        m.addedNodes.forEach((node) => {
          if (node.nodeType !== 1) return
          const check = (el) => {
            if (el.classList.contains('reveal') && !el.classList.contains('show')) {
              revealObs?.observe(el)
            }
            if (el.classList.contains('counter')) {
              counterObs?.observe(el)
            }
          }
          check(node)
          node.querySelectorAll?.('.reveal, .counter').forEach((el) => {
            if (el.classList.contains('reveal') || el.classList.contains('counter')) {
              if (el.classList.contains('reveal') && !el.classList.contains('show')) revealObs?.observe(el)
              if (el.classList.contains('counter')) counterObs?.observe(el)
            }
          })
        })
      })
    })
    dynamicObs.observe(document.body, { childList: true, subtree: true })
  }

  onMounted(() => {
    initReveal()
    initCounters()
    initMagnetic()
    watchDynamic()
  })

  onBeforeUnmount(() => {
    revealObs?.disconnect()
    counterObs?.disconnect()
    dynamicObs?.disconnect()
    cleanupMagnetic()
  })
}
