<template>
  <div ref="root" class="emoji-picker">
    <button type="button" class="chat-icon-btn" :disabled="disabled" title="表情" @click.stop="open = !open">
      <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
        <circle cx="12" cy="12" r="10"/><path d="M8 14s1.5 2 4 2 4-2 4-2"/>
        <line x1="9" y1="9" x2="9.01" y2="9"/><line x1="15" y1="9" x2="15.01" y2="9"/>
      </svg>
    </button>
    <transition name="dropdown">
      <div v-if="open" class="emoji-panel" @click.stop>
        <div class="emoji-panel-title">选择表情</div>
        <div class="emoji-grid">
          <button v-for="emoji in emojis" :key="emoji" type="button" class="emoji-item" :title="emoji" @click="pick(emoji)">{{ emoji }}</button>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'

defineProps({ disabled: Boolean })
const emit = defineEmits(['pick'])
const root = ref(null)
const open = ref(false)

// 常用表情：笑脸 / 手势 / 心意 / 事物，点击后插入输入框，可作为纯表情消息发送。
const emojis = [
  '😀','😃','😄','😁','😆','😅','😂','🤣','😊','😇','🙂','🙃','😉','😍','🥰','😘',
  '😋','😜','🤪','😎','🥳','😏','😒','😞','😔','😟','😢','😭','😤','😡','🤯','😱',
  '🤔','🤨','😐','😶','😴','🤤','😷','🤒','🤕','🥺','😬','😑','🤐','😌','😪','💤',
  '👍','👎','👏','🙌','🤝','🙏','💪','👌','✌️','🤞','👋','🤙','🫶','☝️','👀','🫡',
  '❤️','🧡','💛','💚','💙','💜','🖤','💔','💕','💯','✨','🎉','🎊','🔥','🌟','💡',
  '🌸','🌻','🍀','🍎','☕','🍺','🎁','📚','💼','📝','📌','✅','❌','⏰','📎','🚀',
]

function pick(emoji) {
  emit('pick', emoji)
  open.value = false
}

function onDocumentClick(event) {
  if (root.value && !root.value.contains(event.target)) open.value = false
}

onMounted(() => document.addEventListener('click', onDocumentClick))
onBeforeUnmount(() => document.removeEventListener('click', onDocumentClick))
</script>

<style scoped>
.emoji-picker { position: relative; display: inline-flex; }
.chat-icon-btn {
  width: 36px; height: 36px; border-radius: 10px; border: none;
  display: flex; align-items: center; justify-content: center;
  color: var(--text-soft); background: transparent; cursor: pointer; transition: all .15s;
}
.chat-icon-btn:hover:not(:disabled) { background: var(--bg-deep); color: var(--brand); }
.chat-icon-btn:disabled { opacity: .45; cursor: not-allowed; }
.emoji-panel {
  position: absolute;
  bottom: calc(100% + 10px);
  left: 0;
  width: 336px;
  max-width: calc(100vw - 32px);
  padding: 12px;
  border-radius: 16px;
  background: var(--glass-bg-strong, var(--card-bg, #fff));
  border: 1px solid var(--glass-border, rgba(128,128,128,.2));
  box-shadow: 0 18px 50px -12px var(--shadow-strong, rgba(0,0,0,.3));
  z-index: 30;
}
.emoji-panel-title {
  font-size: 12px; font-weight: 700; color: var(--text-mute);
  padding: 0 4px 8px;
}
.emoji-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 2px;
  max-height: 240px;
  overflow-y: auto;
}
.emoji-item {
  border: none; background: transparent; cursor: pointer;
  font-size: 21px; line-height: 1;
  width: 100%; height: 36px; border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
  transition: background .15s, transform .15s;
}
.emoji-item:hover { background: var(--bg-deep); transform: scale(1.18); }
.dropdown-enter-active, .dropdown-leave-active { transition: opacity .18s, transform .18s; }
.dropdown-enter-from, .dropdown-leave-to { opacity: 0; transform: translateY(8px); }
</style>
