<template>
  <div class="resume-page min-h-screen">
    <!-- 背景 -->
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>

    <!-- 导航栏 -->
    <NavBar
      show-user-info
      :show-secondary="false"
      action-text="浏览职位"
      action-to="/jobs"
      :links="[
        { label: '首页', to: '/home' },
        { label: '简历', to: '/resume' },
        { label: '投递记录', to: '/applications' },
        { label: '消息', to: '/messages' },
      ]"
    />

    <div class="relative max-w-[1200px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <!-- 页面标题 -->
      <section class="reveal mb-12">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 我的简历</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">简历管理</h1>
        <p class="text-lg" style="color:var(--text-soft)">在线编辑简历，或上传 PDF/Word 文件，让企业快速了解你</p>
      </section>

      <div class="grid lg:grid-cols-[280px_1fr] gap-6">
        <!-- 左栏：简历导航 -->
        <aside class="reveal glass-card p-6 h-fit sticky top-28">
          <div class="text-xs font-bold uppercase tracking-wider mb-4" style="color:var(--text-mute)">简历模块</div>
          <nav class="flex flex-col gap-1">
            <a
              v-for="sec in sections"
              :key="sec.id"
              href="javascript:void(0)"
              class="resume-nav-item"
              :class="{ active: activeSec === sec.id }"
              @click="scrollToSection(sec.id)"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="sec.icon"></svg>
              <span>{{ sec.label }}</span>
            </a>
          </nav>

          <div class="mt-6 pt-6" style="border-top:1px solid var(--line)">
            <div class="text-xs mb-3" style="color:var(--text-mute)">完整度</div>
            <div class="resume-progress">
              <div class="resume-progress-bar" :style="{ width: completeness + '%' }"></div>
            </div>
            <div class="text-2xl font-black mt-2">{{ completeness }}<span class="text-sm font-normal" style="color:var(--text-mute)">%</span></div>
          </div>
        </aside>

        <!-- 右栏：编辑区 -->
        <div class="flex flex-col gap-6">
          <!-- 文件上传区 -->
          <section id="upload" class="reveal glass-card p-8">
            <div class="flex items-center gap-3 mb-6">
              <div class="w-10 h-10 rounded-xl flex items-center justify-center" style="background:color-mix(in srgb,var(--accent) 12%,transparent);color:var(--accent)">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" x2="12" y1="3" y2="15"/></svg>
              </div>
              <div>
                <h3 class="text-lg font-bold">上传附件简历</h3>
                <p class="text-xs" style="color:var(--text-mute)">支持 PDF / DOC / DOCX，最大 10MB</p>
              </div>
            </div>

            <div
              class="upload-zone"
              :class="{ dragging }"
              @dragover.prevent="dragging = true"
              @dragleave.prevent="dragging = false"
              @drop.prevent="onDrop"
              @click="fileInput?.click()"
            >
              <input ref="fileInput" type="file" accept=".pdf,.doc,.docx" class="hidden" @change="onFileSelect" />
              <template v-if="!uploadedFile">
                <svg class="w-12 h-12 mb-3" fill="none" stroke="currentColor" stroke-width="1.5" viewBox="0 0 24 24" style="color:var(--text-mute)"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" x2="12" y1="3" y2="15"/></svg>
                <p class="text-sm font-medium mb-1">点击或拖拽文件到此处上传</p>
                <p class="text-xs" style="color:var(--text-mute)">PDF / DOC / DOCX，最大 10MB</p>
              </template>
              <template v-else>
                <div class="flex items-center gap-4 w-full">
                  <div class="w-12 h-12 rounded-xl flex items-center justify-center text-white font-bold" style="background:var(--brand)">
                    {{ uploadedFile.ext }}
                  </div>
                  <div class="flex-1 min-w-0 text-left">
                    <div class="font-bold truncate">{{ uploadedFile.name }}</div>
                    <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ uploadedFile.size }} · 已上传</div>
                  </div>
                  <button class="btn-ghost px-3 py-1.5 rounded-lg text-xs font-semibold" @click.stop="removeFile">删除</button>
                </div>
              </template>
            </div>
          </section>

          <!-- 基本信息模块 -->
          <section id="basic" class="reveal glass-card p-8">
            <div class="flex items-center justify-between mb-6">
              <div class="flex items-center gap-3">
                <div class="w-10 h-10 rounded-xl flex items-center justify-center" style="background:color-mix(in srgb,var(--brand) 12%,transparent);color:var(--brand)">
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
                </div>
                <div>
                  <h3 class="text-lg font-bold">基本信息</h3>
                  <p class="text-xs" style="color:var(--text-mute)">个人身份与联系方式</p>
                </div>
              </div>
              <button class="btn-ghost px-4 py-2 rounded-lg text-sm font-semibold" @click="toggleEdit('basic')">
                {{ editing.basic ? '完成' : '编辑' }}
              </button>
            </div>

            <div class="grid md:grid-cols-2 gap-5">
              <div class="form-field md:col-span-2 flex items-center gap-4">
                <img v-if="resume.avatar" :src="imageUrl(resume.avatar)" alt="简历照片" class="w-20 h-20 object-cover rounded-2xl" />
                <ImageUpload label="上传简历照片" @uploaded="setResumeAvatar" />
              </div>
              <div class="form-field">
                <label class="form-label">姓名</label>
                <input class="form-input" :disabled="!editing.basic" v-model="resume.name" placeholder="请输入姓名" />
              </div>
              <div class="form-field">
                <label class="form-label">性别</label>
                <select class="form-input" :disabled="!editing.basic" v-model="resume.gender">
                  <option value="">未设置</option>
                  <option value="male">男</option>
                  <option value="female">女</option>
                </select>
              </div>
              <div class="form-field">
                <label class="form-label">出生年月</label>
                <input class="form-input" type="month" :disabled="!editing.basic" v-model="resume.birth" />
              </div>
              <div class="form-field">
                <label class="form-label">最高学历</label>
                <select class="form-input" :disabled="!editing.basic" v-model="resume.educationLevel">
                  <option value="">请选择</option>
                  <option value="大专">大专</option>
                  <option value="本科">本科</option>
                  <option value="硕士">硕士</option>
                  <option value="博士">博士</option>
                </select>
              </div>
              <div class="form-field">
                <label class="form-label">手机号</label>
                <input class="form-input" :disabled="!editing.basic" v-model="resume.phone" placeholder="请输入手机号" />
              </div>
              <div class="form-field">
                <label class="form-label">邮箱</label>
                <input class="form-input" :disabled="!editing.basic" v-model="resume.email" placeholder="请输入邮箱" />
              </div>
            </div>
          </section>

          <!-- 教育经历 -->
          <section id="education" class="reveal glass-card p-8">
            <div class="flex items-center justify-between mb-6">
              <div class="flex items-center gap-3">
                <div class="w-10 h-10 rounded-xl flex items-center justify-center" style="background:color-mix(in srgb,#22c55e 12%,transparent);color:#22c55e">
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M22 10v6M2 10l10-5 10 5-10 5z"/><path d="M6 12v5c3 3 9 3 12 0v-5"/></svg>
                </div>
                <div>
                  <h3 class="text-lg font-bold">教育经历</h3>
                  <p class="text-xs" style="color:var(--text-mute)">你的学习轨迹</p>
                </div>
              </div>
              <button class="btn-ghost px-4 py-2 rounded-lg text-sm font-semibold flex items-center gap-1.5" @click="addItem('education')">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M5 12h14"/><path d="M12 5v14"/></svg>
                添加
              </button>
            </div>

            <div class="flex flex-col gap-4">
              <div v-for="(item, i) in resume.education" :key="i" class="sub-card">
                <div class="grid md:grid-cols-2 gap-4">
                  <div class="form-field">
                    <label class="form-label">学校名称</label>
                    <input class="form-input" v-model="item.school" placeholder="如：清华大学" />
                  </div>
                  <div class="form-field">
                    <label class="form-label">专业</label>
                    <input class="form-input" v-model="item.major" placeholder="如：计算机科学与技术" />
                  </div>
                  <div class="form-field">
                    <label class="form-label">学历</label>
                    <select class="form-input" v-model="item.degree">
                      <option value="">请选择</option>
                      <option value="大专">大专</option>
                      <option value="本科">本科</option>
                      <option value="硕士">硕士</option>
                      <option value="博士">博士</option>
                    </select>
                  </div>
                  <div class="form-field">
                    <label class="form-label">时间</label>
                    <input class="form-input" v-model="item.period" placeholder="如：2020.09 - 2024.06" />
                  </div>
                </div>
                <button class="sub-card-remove" @click="removeItem('education', i)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 6h18M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>
                </button>
              </div>
              <div v-if="!resume.education.length" class="empty-hint">暂无教育经历，点击右上角添加</div>
            </div>
          </section>

          <!-- 实习/工作经历 -->
          <section id="work" class="reveal glass-card p-8">
            <div class="flex items-center justify-between mb-6">
              <div class="flex items-center gap-3">
                <div class="w-10 h-10 rounded-xl flex items-center justify-center" style="background:color-mix(in srgb,#f59e0b 12%,transparent);color:#f59e0b">
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><rect x="2" y="7" width="20" height="14" rx="2"/><path d="M16 21V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16"/></svg>
                </div>
                <div>
                  <h3 class="text-lg font-bold">实习 / 工作经历</h3>
                  <p class="text-xs" style="color:var(--text-mute)">你的实践经历</p>
                </div>
              </div>
              <button class="btn-ghost px-4 py-2 rounded-lg text-sm font-semibold flex items-center gap-1.5" @click="addItem('work')">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M5 12h14"/><path d="M12 5v14"/></svg>
                添加
              </button>
            </div>

            <div class="flex flex-col gap-4">
              <div v-for="(item, i) in resume.work" :key="i" class="sub-card">
                <div class="grid md:grid-cols-2 gap-4">
                  <div class="form-field">
                    <label class="form-label">公司名称</label>
                    <input class="form-input" v-model="item.company" placeholder="如：字节跳动" />
                  </div>
                  <div class="form-field">
                    <label class="form-label">职位</label>
                    <input class="form-input" v-model="item.position" placeholder="如：Java 后端实习生" />
                  </div>
                  <div class="form-field md:col-span-2">
                    <label class="form-label">时间</label>
                    <input class="form-input" v-model="item.period" placeholder="如：2023.07 - 2024.03" />
                  </div>
                  <div class="form-field md:col-span-2">
                    <label class="form-label">工作内容</label>
                    <textarea class="form-input form-textarea" v-model="item.description" rows="3" placeholder="描述你的主要职责和成果..."></textarea>
                  </div>
                </div>
                <button class="sub-card-remove" @click="removeItem('work', i)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 6h18M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>
                </button>
              </div>
              <div v-if="!resume.work.length" class="empty-hint">暂无工作经历，点击右上角添加</div>
            </div>
          </section>

          <!-- 项目经历 -->
          <section id="project" class="reveal glass-card p-8">
            <div class="flex items-center justify-between mb-6">
              <div class="flex items-center gap-3">
                <div class="w-10 h-10 rounded-xl flex items-center justify-center" style="background:color-mix(in srgb,#8b5cf6 12%,transparent);color:#8b5cf6">
                  <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 9h18M9 21V9M21 9v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V9"/><path d="M7 9V5a2 2 0 0 1 2-2h6a2 2 0 0 1 2 2v4"/></svg>
                </div>
                <div>
                  <h3 class="text-lg font-bold">项目经历</h3>
                  <p class="text-xs" style="color:var(--text-mute)">展示你的实战能力</p>
                </div>
              </div>
              <button class="btn-ghost px-4 py-2 rounded-lg text-sm font-semibold flex items-center gap-1.5" @click="addItem('project')">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M5 12h14"/><path d="M12 5v14"/></svg>
                添加
              </button>
            </div>

            <div class="flex flex-col gap-4">
              <div v-for="(item, i) in resume.project" :key="i" class="sub-card">
                <div class="grid md:grid-cols-2 gap-4">
                  <div class="form-field md:col-span-2">
                    <label class="form-label">项目名称</label>
                    <input class="form-input" v-model="item.name" placeholder="如：校园招聘平台" />
                  </div>
                  <div class="form-field">
                    <label class="form-label">担任角色</label>
                    <input class="form-input" v-model="item.role" placeholder="如：后端开发负责人" />
                  </div>
                  <div class="form-field">
                    <label class="form-label">项目链接</label>
                    <input class="form-input" v-model="item.link" placeholder="如 GitHub 仓库地址" />
                  </div>
                  <div class="form-field md:col-span-2">
                    <label class="form-label">项目描述</label>
                    <textarea class="form-input form-textarea" v-model="item.description" rows="3" placeholder="描述技术栈、职责与成果..."></textarea>
                  </div>
                </div>
                <button class="sub-card-remove" @click="removeItem('project', i)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 6h18M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>
                </button>
              </div>
              <div v-if="!resume.project.length" class="empty-hint">暂无项目经历，点击右上角添加</div>
            </div>
          </section>

          <!-- 技能 -->
          <section id="skills" class="reveal glass-card p-8">
            <div class="flex items-center gap-3 mb-6">
              <div class="w-10 h-10 rounded-xl flex items-center justify-center" style="background:color-mix(in srgb,#06b6d4 12%,transparent);color:#06b6d4">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m13 2-3 11h6l-3 9"/></svg>
              </div>
              <div>
                <h3 class="text-lg font-bold">专业技能</h3>
                <p class="text-xs" style="color:var(--text-mute)">掌握的技术与工具</p>
              </div>
            </div>

            <div class="form-field">
              <label class="form-label">技能标签</label>
              <div class="tags-input flex flex-wrap gap-2 p-3 rounded-xl" style="background:var(--bg-deep)">
                <span v-for="(tag, i) in resume.skills" :key="tag" class="tag-chip">
                  {{ tag }}
                  <button class="tag-remove" @click="resume.skills.splice(i, 1)">&times;</button>
                </span>
                <input
                  class="flex-1 min-w-[120px] bg-transparent outline-none text-sm"
                  v-model="skillInput"
                  placeholder="输入技能后回车，如 Java、Spring Boot"
                  @keydown.enter.prevent="addSkill"
                />
              </div>
            </div>
          </section>

          <!-- 自我评价 -->
          <section id="summary" class="reveal glass-card p-8">
            <div class="flex items-center gap-3 mb-6">
              <div class="w-10 h-10 rounded-xl flex items-center justify-center" style="background:color-mix(in srgb,#ec4899 12%,transparent);color:#ec4899">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 2v6m0 12v6M2 12h6m8 0h6"/></svg>
              </div>
              <div>
                <h3 class="text-lg font-bold">自我评价</h3>
                <p class="text-xs" style="color:var(--text-mute)">让企业快速了解你的亮点</p>
              </div>
            </div>

            <div class="form-field">
              <textarea class="form-input form-textarea" v-model="resume.summary" rows="4" placeholder="用 200-400 字总结你的优势、特点与职业目标..."></textarea>
            </div>
          </section>

          <!-- 底部操作 -->
          <div class="reveal flex flex-wrap items-center justify-end gap-3">
            <button class="btn-ghost px-6 py-3 rounded-xl text-sm font-semibold" @click="showPreview = true">预览简历</button>
            <button class="btn-ghost px-6 py-3 rounded-xl text-sm font-semibold" @click="downloadPdf">下载 PDF</button>
            <button class="magnetic btn-brand px-8 py-3 rounded-xl text-sm font-semibold" @click="saveAll">保存简历</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 简历预览弹窗 -->
    <transition name="modal">
      <div v-if="showPreview" class="preview-overlay" @click.self="showPreview = false">
        <div class="preview-card glass">
          <div class="preview-header">
            <h3 class="text-xl font-bold">简历预览</h3>
            <div class="flex gap-2">
              <button class="btn-ghost px-4 py-2 rounded-lg text-xs font-semibold" @click="downloadPdf">下载 PDF</button>
              <button class="modal-close" @click="showPreview = false">&times;</button>
            </div>
          </div>

          <div class="preview-body">
            <!-- 头部 -->
            <div class="pv-head">
              <div class="pv-avatar"><img v-if="resume.avatar" :src="imageUrl(resume.avatar)" alt="简历照片" class="w-full h-full object-cover rounded-[inherit]" /><span v-else>{{ resume.name?.charAt(0) || '芽' }}</span></div>
              <div class="flex-1">
                <h2 class="text-2xl font-black">{{ resume.name || '未填写' }}</h2>
                <div class="pv-meta">
                  <span>{{ genderLabel }}</span>
                  <span v-if="resume.birth">· {{ resume.birth }}</span>
                  <span v-if="resume.educationLevel">· {{ resume.educationLevel }}</span>
                </div>
                <div class="pv-contact">
                  <span v-if="resume.phone">📱 {{ resume.phone }}</span>
                  <span v-if="resume.email">✉ {{ resume.email }}</span>
                </div>
              </div>
            </div>

            <!-- 教育经历 -->
            <div v-if="resume.education?.length" class="pv-section">
              <h4 class="pv-section-title">教育经历</h4>
              <div v-for="(item, i) in resume.education" :key="i" class="pv-item">
                <div class="pv-item-head">
                  <span class="font-bold">{{ item.school || '—' }}</span>
                  <span class="pv-period">{{ item.period }}</span>
                </div>
                <div class="text-xs mt-1" style="color:var(--text-mute)">{{ item.major }} · {{ item.degree }}</div>
              </div>
            </div>

            <!-- 工作经历 -->
            <div v-if="resume.work?.length" class="pv-section">
              <h4 class="pv-section-title">实习 / 工作经历</h4>
              <div v-for="(item, i) in resume.work" :key="i" class="pv-item">
                <div class="pv-item-head">
                  <span class="font-bold">{{ item.company || '—' }} · {{ item.position }}</span>
                  <span class="pv-period">{{ item.period }}</span>
                </div>
                <p class="text-sm mt-2" style="color:var(--text-soft)">{{ item.description }}</p>
              </div>
            </div>

            <!-- 项目经历 -->
            <div v-if="resume.project?.length" class="pv-section">
              <h4 class="pv-section-title">项目经历</h4>
              <div v-for="(item, i) in resume.project" :key="i" class="pv-item">
                <div class="pv-item-head">
                  <span class="font-bold">{{ item.name || '—' }}</span>
                  <span class="pv-period">{{ item.role }}</span>
                </div>
                <p class="text-sm mt-2" style="color:var(--text-soft)">{{ item.description }}</p>
                <a v-if="item.link" :href="item.link" target="_blank" class="pv-link">{{ item.link }}</a>
              </div>
            </div>

            <!-- 技能 -->
            <div v-if="resume.skills?.length" class="pv-section">
              <h4 class="pv-section-title">专业技能</h4>
              <div class="pv-tags">
                <span v-for="tag in resume.skills" :key="tag" class="pv-tag">{{ tag }}</span>
              </div>
            </div>

            <!-- 自我评价 -->
            <div v-if="resume.summary" class="pv-section">
              <h4 class="pv-section-title">自我评价</h4>
              <p class="text-sm leading-relaxed" style="color:var(--text-soft)">{{ resume.summary }}</p>
            </div>

            <!-- 附件 -->
            <div v-if="uploadedFile" class="pv-section">
              <h4 class="pv-section-title">附件简历</h4>
              <div class="pv-file">
                <div class="pv-file-icon">{{ uploadedFile.ext }}</div>
                <div class="flex-1 min-w-0">
                  <div class="font-semibold text-sm truncate">{{ uploadedFile.name }}</div>
                  <div class="text-xs" style="color:var(--text-mute)">{{ uploadedFile.size }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { ElNotification } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import { imageUrl } from '@/api/file'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { getMyResume, createResume, updateResume } from '@/api/resume'

useScrollAnimations()

const sections = [
  { id: 'upload', label: '附件简历', icon: '<path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" x2="12" y1="3" y2="15"/>' },
  { id: 'basic', label: '基本信息', icon: '<path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/>' },
  { id: 'education', label: '教育经历', icon: '<path d="M22 10v6M2 10l10-5 10 5-10 5z"/><path d="M6 12v5c3 3 9 3 12 0v-5"/>' },
  { id: 'work', label: '工作经历', icon: '<rect x="2" y="7" width="20" height="14" rx="2"/><path d="M16 21V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16"/>' },
  { id: 'project', label: '项目经历', icon: '<path d="M3 9h18M9 21V9"/>' },
  { id: 'skills', label: '专业技能', icon: '<path d="m13 2-3 11h6l-3 9"/>' },
  { id: 'summary', label: '自我评价', icon: '<path d="M12 2v6m0 12v6M2 12h6m8 0h6"/>' },
]

const activeSec = ref('basic')
const fileInput = ref(null)
const dragging = ref(false)
const uploadedFile = ref(null)
const skillInput = ref('')

const editing = reactive({ basic: false })

const resume = reactive({
  avatar: '',
  name: '',
  gender: 'male',
  birth: '',
  educationLevel: '本科',
  phone: '',
  email: '',
  education: [],
  work: [],
  project: [],
  skills: [],
  summary: '',
})
const resumeId = ref(null)

function setResumeAvatar(image) {
  resume.avatar = image.url
  ElNotification.success({ title: '照片上传成功', message: '请保存简历以应用照片' })
}

function normalizeResume(r) {
  resumeId.value = r.id
  resume.avatar = r.avatar || ''
  resume.name = r.realName || ''
  resume.gender = r.gender === 1 ? 'female' : 'male'
  resume.birth = r.birthday ? String(r.birthday).slice(0, 7) : ''
  resume.educationLevel = r.education || '本科'
  resume.phone = r.phone || ''
  resume.email = r.email || ''
  resume.education = (r.school || r.major || r.education)
    ? [{ school: r.school || '', major: r.major || '', degree: r.education || '', period: r.graduationYear || '' }]
    : []
  resume.work = r.internshipExperience
    ? [{ company: '', position: '', period: '', description: r.internshipExperience }]
    : []
  resume.project = r.projectExperience
    ? [{ name: '', role: '', link: '', description: r.projectExperience }]
    : []
  resume.skills = r.skills ? r.skills.split(/[,，]/).map((t) => t.trim()).filter(Boolean) : []
  resume.summary = r.selfIntro || ''
}

function buildResumeDTO() {
  const edu0 = resume.education[0] || {}
  const workText = resume.work
    .map((w) => [w.position, w.company, w.period].filter(Boolean).join(' | ') + (w.description ? '：' + w.description : ''))
    .filter(Boolean).join('\n')
  const projectText = resume.project
    .map((p) => [p.name, p.role, p.period].filter(Boolean).join(' | ') + (p.description ? '：' + p.description : '') + (p.link ? '\n' + p.link : ''))
    .filter(Boolean).join('\n')
  const gradYear = edu0.period ? String(edu0.period).replace(/.*(\d{4}).*/, '$1') : null
  return {
    avatar: resume.avatar || null,
    realName: resume.name || undefined,
    gender: resume.gender === 'female' ? 1 : 0,
    birthday: resume.birth ? resume.birth + '-01' : null,
    phone: resume.phone || null,
    email: resume.email || null,
    education: edu0.degree || resume.educationLevel || null,
    school: edu0.school || null,
    major: edu0.major || null,
    graduationYear: gradYear,
    skills: (resume.skills || []).join(','),
    selfIntro: resume.summary || null,
    projectExperience: projectText || null,
    internshipExperience: workText || null,
  }
}

async function loadResume() {
  try {
    const res = await getMyResume()
    if (res.data) normalizeResume(res.data)
  } catch (e) {
    // 尚未创建简历，保持空表单
  }
}

async function saveAll() {
  if (!resume.name.trim()) {
    ElNotification({ title: '请填写姓名', message: '姓名为必填项', type: 'warning' })
    return
  }
  try {
    const dto = buildResumeDTO()
    const res = resumeId.value
      ? await updateResume(resumeId.value, dto)
      : await createResume(dto)
    if (res.data && res.data.id) resumeId.value = res.data.id
    ElNotification({ title: '保存成功', message: '简历已保存', type: 'success' })
  } catch (e) {
    console.error('简历保存失败', e)
    ElNotification.error({ title: '保存失败', message: e?.result?.message || '请稍后重试' })
  }
}

const completeness = computed(() => {
  let total = 7
  let done = 0
  if (resume.name) done++
  if (resume.education?.length) done++
  if (resume.work.length) done++
  if (resume.project.length) done++
  if (resume.skills.length) done++
  if (resume.summary) done++
  if (uploadedFile.value) done++
  return Math.round((done / total) * 100)
})

function toggleEdit(key) {
  editing[key] = !editing[key]
}

function addItem(type) {
  if (type === 'education') resume.education.push({ school: '', major: '', degree: '', period: '' })
  if (type === 'work') resume.work.push({ company: '', position: '', period: '', description: '' })
  if (type === 'project') resume.project.push({ name: '', role: '', link: '', description: '' })
}

function removeItem(type, i) {
  if (type === 'education') resume.education.splice(i, 1)
  if (type === 'work') resume.work.splice(i, 1)
  if (type === 'project') resume.project.splice(i, 1)
}

function addSkill() {
  const t = skillInput.value.trim()
  if (t && !resume.skills.includes(t)) resume.skills.push(t)
  skillInput.value = ''
}

function onFileSelect(e) {
  const file = e.target.files?.[0]
  if (file) handleFile(file)
}

function onDrop(e) {
  dragging.value = false
  const file = e.dataTransfer.files?.[0]
  if (file) handleFile(file)
}

function handleFile(file) {
  if (file.size > 10 * 1024 * 1024) {
    ElNotification({ title: '文件过大', message: '请上传 10MB 以内的文件', type: 'warning' })
    return
  }
  ElNotification({ title: '暂未开放', message: '附件上传功能即将上线，当前请在简历正文中填写经历', type: 'info' })
}

function removeFile() {
  uploadedFile.value = null
  fileInput.value = null
}

// 预览弹窗
const showPreview = ref(false)

// 性别显示
const genderLabel = computed(() => {
  if (resume.gender === 'male') return '男'
  if (resume.gender === 'female') return '女'
  return '未设置'
})

// 下载 PDF（调用浏览器打印，可另存为 PDF）
function downloadPdf() {
  window.print()
}

// =================== 滚动联动左侧菜单 ===================
let observer = null

function setupScrollSpy() {
  nextTick(() => {
    const sectionEls = sections.map(s => document.getElementById(s.id)).filter(Boolean)
    if (!sectionEls.length) return

    // 使用 IntersectionObserver 监听 section 可见性
    observer = new IntersectionObserver(
      (entries) => {
        // 选择目前可见度最高的 section
        let best = null
        let bestRatio = 0
        entries.forEach(e => {
          if (e.isIntersecting && e.intersectionRatio > bestRatio) {
            bestRatio = e.intersectionRatio
            best = e.target.id
          }
        })
        if (best) activeSec.value = best
      },
      {
        // 距顶部 1/4 处作为触发线
        rootMargin: '-25% 0px -60% 0px',
        threshold: [0, 0.1, 0.3, 0.5, 0.8, 1],
      }
    )
    sectionEls.forEach(el => observer.observe(el))

    // 兜底：滚动时也手动计算一次
    window.addEventListener('scroll', onScrollSpy, { passive: true })
  })
}

function onScrollSpy() {
  const scrollY = window.scrollY
  // 找到当前在视口顶部 1/4 附近的 section
  const triggerLine = scrollY + window.innerHeight * 0.25
  let current = sections[0]?.id
  for (const s of sections) {
    const el = document.getElementById(s.id)
    if (!el) continue
    const top = el.getBoundingClientRect().top + scrollY
    if (top <= triggerLine) current = s.id
  }
  if (current) activeSec.value = current
}

function scrollToSection(id) {
  const el = document.getElementById(id)
  if (el) {
    const top = el.getBoundingClientRect().top + window.scrollY - 120
    window.scrollTo({ top, behavior: 'smooth' })
    activeSec.value = id
  }
}

onMounted(() => {
  setupScrollSpy()
  loadResume()
})

onBeforeUnmount(() => {
  if (observer) observer.disconnect()
  window.removeEventListener('scroll', onScrollSpy)
})
</script>

<style scoped>
.resume-nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
}
.resume-nav-item:hover {
  background: color-mix(in srgb, var(--brand) 8%, transparent);
  color: var(--brand);
}
.resume-nav-item.active {
  background: color-mix(in srgb, var(--brand) 12%, transparent);
  color: var(--brand);
  font-weight: 600;
}

.resume-progress {
  height: 6px;
  border-radius: 3px;
  background: var(--bg-deep);
  overflow: hidden;
}
.resume-progress-bar {
  height: 100%;
  border-radius: 3px;
  background: linear-gradient(90deg, var(--brand), var(--accent));
  transition: width .5s cubic-bezier(.16,1,.3,1);
}

.upload-zone {
  border: 2px dashed var(--card-border);
  border-radius: 16px;
  padding: 40px;
  text-align: center;
  cursor: pointer;
  transition: all .25s;
}
.upload-zone:hover,
.upload-zone.dragging {
  border-color: var(--brand);
  background: color-mix(in srgb, var(--brand) 4%, transparent);
}
.upload-zone.dragging {
  transform: scale(1.01);
}

.sub-card {
  position: relative;
  padding: 20px;
  border-radius: 16px;
  background: var(--card-soft);
  border: 1px solid var(--card-border);
}
.sub-card-remove {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 28px;
  height: 28px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-mute);
  cursor: pointer;
  transition: all .15s;
}
.sub-card-remove:hover {
  background: color-mix(in srgb, #ef4444 12%, transparent);
  color: #ef4444;
}

.empty-hint {
  text-align: center;
  padding: 32px;
  font-size: 14px;
  color: var(--text-mute);
}

/* =================== 预览弹窗 =================== */
.preview-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, .5);
  backdrop-filter: blur(10px);
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}
.preview-card {
  width: 100%;
  max-width: 720px;
  max-height: 88vh;
  overflow-y: auto;
  padding: 32px;
  border-radius: 24px;
}
.preview-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--line);
}

.preview-body {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.pv-head {
  display: flex;
  gap: 16px;
  align-items: center;
}
.pv-avatar {
  width: 64px;
  height: 64px;
  border-radius: 18px;
  background: var(--brand);
  color: #fff;
  font-weight: 900;
  font-size: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
html.dark .pv-avatar { background: var(--accent); }
.pv-meta {
  font-size: 13px;
  color: var(--text-soft);
  margin-top: 4px;
}
.pv-contact {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: var(--text-mute);
  margin-top: 4px;
  flex-wrap: wrap;
}

.pv-section {
  padding-bottom: 20px;
  border-bottom: 1px solid var(--line);
}
.pv-section:last-child {
  border-bottom: none;
  padding-bottom: 0;
}
.pv-section-title {
  font-size: 15px;
  font-weight: 800;
  color: var(--brand);
  margin-bottom: 12px;
  padding-left: 10px;
  border-left: 3px solid var(--brand);
}
html.dark .pv-section-title { color: var(--accent); }

.pv-item {
  padding: 8px 0;
}
.pv-item + .pv-item {
  border-top: 1px solid var(--line);
  padding-top: 12px;
  margin-top: 4px;
}
.pv-item-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}
.pv-period {
  font-size: 12px;
  color: var(--text-mute);
  white-space: nowrap;
}
.pv-link {
  display: block;
  font-size: 12px;
  color: var(--brand);
  margin-top: 6px;
  word-break: break-all;
}

.pv-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.pv-tag {
  padding: 4px 12px;
  border-radius: 8px;
  font-size: 12px;
  background: var(--bg-deep);
  color: var(--text-soft);
  border: 1px solid var(--card-border);
}

.pv-file {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 12px;
  background: var(--bg-deep);
}
.pv-file-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: #ef4444;
  color: #fff;
  font-weight: bold;
  font-size: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.modal-close {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  font-size: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-mute);
  cursor: pointer;
  transition: all .15s;
}
.modal-close:hover {
  background: var(--bg-deep);
  color: var(--text);
}

.modal-enter-active { transition: all .25s; }
.modal-leave-active { transition: all .18s; }
.modal-enter-from, .modal-leave-to { opacity: 0; }
.modal-enter-from .preview-card, .modal-leave-to .preview-card { transform: scale(.96); }
</style>
