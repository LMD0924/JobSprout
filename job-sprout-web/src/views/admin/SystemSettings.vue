<template>
  <div class="system-settings-page min-h-screen">
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>
    <NavBar show-user-info :show-secondary="false" action-text="返回前台" action-to="/home"
      :links="[
        { label: '首页', to: '/home' },
        { label: '数据看板', to: '/admin/dashboard' },
        { label: '用户管理', to: '/admin/users' },
        { label: '职位审核', to: '/admin/jobs' },
        { label: '系统配置', to: '/admin/settings' },
      ]" />
    <div class="relative max-w-[1400px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <section class="reveal mb-10">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 管理后台</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">系统配置</h1>
        <p class="text-lg" style="color:var(--text-soft)">平台基础设置、权限管理与安全策略</p>
      </section>

      <!-- 主体：左侧菜单 + 右侧内容 -->
      <div class="settings-layout">
        <!-- 左侧菜单 -->
        <aside class="settings-menu glass-card p-3">
          <button
            v-for="m in menus"
            :key="m.key"
            class="menu-item"
            :class="{ active: activeMenu === m.key }"
            @click="activeMenu = m.key"
          >
            <span class="menu-icon" v-html="m.icon"></span>
            <span class="menu-label">{{ m.label }}</span>
            <span v-if="m.badge" class="menu-badge">{{ m.badge }}</span>
          </button>
        </aside>

        <!-- 右侧内容 -->
        <section class="settings-content">
          <!-- 基础配置 -->
          <div v-if="activeMenu === 'basic'" class="glass-card p-6 reveal">
            <div class="flex items-center justify-between mb-6">
              <div>
                <h2 class="text-xl font-bold">基础配置</h2>
                <p class="text-sm mt-1" style="color:var(--text-mute)">平台基本信息与展示设置</p>
              </div>
              <button class="btn-brand px-5 py-2.5 rounded-xl text-sm font-semibold" @click="saveBasic">保存修改</button>
            </div>

            <div class="grid md:grid-cols-2 gap-6">
              <!-- Logo 上传与预览 -->
              <div class="form-field md:col-span-2">
                <label class="form-label">平台 Logo</label>
                <ImageUpload label="上传网站 Logo" @uploaded="setSiteLogo" />
                <div class="logo-upload">
                  <div class="logo-preview">
                    <img v-if="basicForm.siteLogo" :src="imageUrl(basicForm.siteLogo)" alt="网站 Logo" class="w-full h-full object-cover rounded-xl" />
                    <svg v-if="!basicForm.siteLogo" class="w-7 h-7" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                      <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" />
                      <polyline points="17 8 12 3 7 8" />
                      <line x1="12" x2="12" y1="3" y2="15" />
                    </svg>
                  </div>
                  <div class="flex-1">
                    <div class="text-sm font-semibold">Logo 预览</div>
                    <div class="text-xs mt-1" style="color:var(--text-mute)">建议尺寸 240×64，上传后请保存基础配置</div>
                  </div>
                </div>
              </div>

              <div class="form-field">
                <label class="form-label">平台名称</label>
                <input class="form-input" v-model="basicForm.siteName" placeholder="JobProut 求职平台" />
              </div>
              <div class="form-field">
                <label class="form-label">备案号</label>
                <input class="form-input" v-model="basicForm.icp" placeholder="京ICP备XXXXXXX号" />
              </div>
              <div class="form-field">
                <label class="form-label">客服邮箱</label>
                <input class="form-input" v-model="basicForm.supportEmail" placeholder="support@jobprout.com" />
              </div>
              <div class="form-field">
                <label class="form-label">客服电话</label>
                <input class="form-input" v-model="basicForm.supportPhone" placeholder="400-000-0000" />
              </div>
              <div class="form-field md:col-span-2">
                <label class="form-label">平台简介</label>
                <textarea class="form-input" rows="4" v-model="basicForm.intro" placeholder="一句话介绍平台定位与价值"></textarea>
              </div>
            </div>
          </div>

          <!-- 权限管理 -->
          <div v-else-if="activeMenu === 'permission'" class="glass-card p-6 reveal">
            <div class="flex items-center justify-between mb-6">
              <div>
                <h2 class="text-xl font-bold">权限管理</h2>
                <p class="text-sm mt-1" style="color:var(--text-mute)">管理员账号与角色权限矩阵</p>
              </div>
              <button class="btn-brand px-5 py-2.5 rounded-xl text-sm font-semibold flex items-center gap-2" @click="openAddAdmin">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 5v14M5 12h14" /></svg>
                添加管理员
              </button>
            </div>

            <!-- 管理员账号列表 -->
            <div class="table-wrap glass-card overflow-hidden mb-6">
              <table class="admin-table">
                <thead>
                  <tr>
                    <th>用户名</th>
                    <th>角色</th>
                    <th>创建时间</th>
                    <th>最后登录</th>
                    <th>状态</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-if="!admins.length"><td colspan="6" style="padding:24px;text-align:center;color:var(--text-mute)">暂无管理员账号</td></tr>
                  <tr v-for="a in admins" :key="a.id">
                    <td>
                      <div class="user-cell">
                        <div class="user-avatar" :style="{ background: roleColor(a.role) }">{{ a.username.charAt(0) }}</div>
                        <div>
                          <div class="font-semibold text-sm">{{ a.nickname }}</div>
                          <div class="text-xs" style="color:var(--text-mute)">@{{ a.username }}</div>
                        </div>
                      </div>
                    </td>
                    <td><span class="role-tag" :class="'role-' + a.role">{{ roleLabel(a.role) }}</span></td>
                    <td class="text-sm">{{ formatDate(a.createTime) }}</td>
                    <td class="text-sm">{{ a.lastLogin ? formatDate(a.lastLogin) : '—' }}</td>
                    <td>
                      <span class="status-tag" :class="a.status === 'active' ? 'active' : 'disabled'">
                        {{ a.status === 'active' ? '正常' : '禁用' }}
                      </span>
                    </td>
                    <td>
                      <div class="row-actions">
                        <button class="row-btn" title="编辑" @click="editAdmin(a)">
                          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M14.5 2.5a2.83 2.83 0 0 1 4 4L7 18l-4 1 1-4Z" /><path d="m15 5 4 4" /></svg>
                        </button>
                        <button v-if="a.status === 'active'" class="row-btn" title="禁用" @click="toggleAdmin(a)">
                          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10" /><line x1="4.93" x2="19.07" y1="4.93" y2="19.07" /></svg>
                        </button>
                        <button v-else class="row-btn" title="启用" @click="toggleAdmin(a)">
                          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" /><polyline points="22 4 12 14.01 9 11.01" /></svg>
                        </button>
                        <button class="row-btn danger" title="删除" @click="deleteAdmin(a)">
                          <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M3 6h18M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" /></svg>
                        </button>
                      </div>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>

            <!-- 角色权限矩阵 -->
            <div class="perm-matrix">
              <h3 class="font-bold mb-3">角色权限矩阵</h3>
              <div class="table-wrap glass-card overflow-hidden">
                <table class="admin-table">
                  <thead>
                    <tr>
                      <th>权限项</th>
                      <th v-for="r in roles" :key="r.key" class="text-center">{{ r.label }}</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="p in permMatrix" :key="p.key">
                      <td>
                        <div class="text-sm font-medium">{{ p.label }}</div>
                        <div class="text-xs" style="color:var(--text-mute)">{{ p.desc }}</div>
                      </td>
                      <td v-for="r in roles" :key="r.key" class="text-center">
                        <input
                          type="checkbox"
                          class="perm-checkbox"
                          :checked="permMap[p.key][r.key]"
                          @change="togglePerm(p.key, r.key)"
                        />
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>

          <!-- 参数配置 -->
          <div v-else-if="activeMenu === 'params'" class="glass-card p-6 reveal">
            <div class="flex items-center justify-between mb-6">
              <div>
                <h2 class="text-xl font-bold">参数配置</h2>
                <p class="text-sm mt-1" style="color:var(--text-mute)">平台业务参数与安全限制</p>
              </div>
              <button class="btn-brand px-5 py-2.5 rounded-xl text-sm font-semibold" @click="saveParams">保存参数</button>
            </div>

            <div class="grid md:grid-cols-2 gap-5">
              <!-- 投递频率限制 -->
              <div class="param-item">
                <div class="flex items-center justify-between mb-2">
                  <label class="text-sm font-semibold">投递频率限制</label>
                  <span class="param-value">{{ params.submitLimit }} 次/日</span>
                </div>
                <input type="range" min="1" max="50" v-model.number="params.submitLimit" class="param-slider" />
                <div class="flex justify-between text-xs mt-1" style="color:var(--text-mute)"><span>1</span><span>50</span></div>
              </div>

              <!-- 简历大小限制 -->
              <div class="param-item">
                <div class="flex items-center justify-between mb-2">
                  <label class="text-sm font-semibold">简历大小限制</label>
                  <span class="param-value">{{ params.resumeMaxSize }} MB</span>
                </div>
                <input type="range" min="1" max="20" v-model.number="params.resumeMaxSize" class="param-slider" />
                <div class="flex justify-between text-xs mt-1" style="color:var(--text-mute)"><span>1MB</span><span>20MB</span></div>
              </div>

              <!-- 会话保持时间 -->
              <div class="param-item">
                <div class="flex items-center justify-between mb-2">
                  <label class="text-sm font-semibold">会话保持时间</label>
                  <span class="param-value">{{ params.sessionTimeout }} 分钟</span>
                </div>
                <input type="range" min="5" max="240" v-model.number="params.sessionTimeout" class="param-slider" />
                <div class="flex justify-between text-xs mt-1" style="color:var(--text-mute)"><span>5</span><span>240</span></div>
              </div>

              <!-- 密码最小长度 -->
              <div class="param-item">
                <div class="flex items-center justify-between mb-2">
                  <label class="text-sm font-semibold">密码最小长度</label>
                  <span class="param-value">{{ params.pwdMinLen }} 位</span>
                </div>
                <input type="range" min="6" max="20" v-model.number="params.pwdMinLen" class="param-slider" />
                <div class="flex justify-between text-xs mt-1" style="color:var(--text-mute)"><span>6</span><span>20</span></div>
              </div>

              <!-- 文件类型白名单 -->
              <div class="param-item md:col-span-2">
                <label class="text-sm font-semibold block mb-2">文件类型白名单</label>
                <div class="filetype-wrap">
                  <label v-for="t in fileTypes" :key="t" class="filetype-chip" :class="{ active: params.allowedTypes.includes(t) }">
                    <input type="checkbox" :value="t" :checked="params.allowedTypes.includes(t)" @change="toggleFileType(t)" />
                    .{{ t }}
                  </label>
                </div>
              </div>

              <!-- 开关项 -->
              <div class="param-item md:col-span-2">
                <label class="text-sm font-semibold block mb-2">安全策略开关</label>
                <div class="grid sm:grid-cols-2 gap-2">
                  <label class="switch-row">
                    <span>启用图形验证码</span>
                    <input type="checkbox" v-model="params.captchaEnabled" />
                    <span class="switch-track" :class="{ on: params.captchaEnabled }"><span class="switch-thumb"></span></span>
                  </label>
                  <label class="switch-row">
                    <span>强制 HTTPS</span>
                    <input type="checkbox" v-model="params.forceHttps" />
                    <span class="switch-track" :class="{ on: params.forceHttps }"><span class="switch-thumb"></span></span>
                  </label>
                  <label class="switch-row">
                    <span>允许游客浏览职位</span>
                    <input type="checkbox" v-model="params.guestBrowse" />
                    <span class="switch-track" :class="{ on: params.guestBrowse }"><span class="switch-thumb"></span></span>
                  </label>
                  <label class="switch-row">
                    <span>开放注册</span>
                    <input type="checkbox" v-model="params.registerOpen" />
                    <span class="switch-track" :class="{ on: params.registerOpen }"><span class="switch-thumb"></span></span>
                  </label>
                </div>
              </div>
            </div>
          </div>

          <!-- 敏感词库 -->
          <div v-else-if="activeMenu === 'sensitive'" class="glass-card p-6 reveal">
            <div class="flex flex-wrap items-center justify-between gap-3 mb-6">
              <div>
                <h2 class="text-xl font-bold">敏感词库</h2>
                <p class="text-sm mt-1" style="color:var(--text-mute)">共 {{ filteredWords.length }} 个词，命中后自动审核拦截</p>
              </div>
              <div class="flex gap-2">
                <button class="btn-ghost px-4 py-2 rounded-xl text-sm font-semibold" @click="notifyImport">导入</button>
                <button class="btn-ghost px-4 py-2 rounded-xl text-sm font-semibold" @click="notifyExport">导出</button>
                <button class="btn-brand px-4 py-2 rounded-xl text-sm font-semibold flex items-center gap-2" @click="openAddWord">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12 5v14M5 12h14" /></svg>
                  添加
                </button>
              </div>
            </div>

            <!-- 分类筛选 + 搜索 -->
            <div class="filter-bar glass-card p-3 mb-4">
              <div class="flex flex-wrap items-center gap-3">
                <div class="search-input">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8" /><path d="m21 21-4.3-4.3" /></svg>
                  <input v-model="wordSearch" placeholder="搜索敏感词" class="flex-1 bg-transparent outline-none text-sm" />
                </div>
                <div class="filter-tabs">
                  <button v-for="c in wordCategories" :key="c.value" class="filter-tab" :class="{ active: wordCategory === c.value }" @click="wordCategory = c.value">
                    {{ c.label }}
                    <span class="tab-count">{{ c.count }}</span>
                  </button>
                </div>
              </div>
            </div>

            <!-- 词库列表 -->
            <div class="word-grid">
              <div v-for="w in filteredWords" :key="w.id" class="word-card glass-card p-3">
                <div class="flex items-center justify-between gap-2">
                  <span class="word-text font-semibold text-sm">{{ w.word }}</span>
                  <button class="word-del" @click="deleteWord(w)" title="删除">&times;</button>
                </div>
                <div class="flex items-center justify-between mt-2">
                  <span class="word-cat-tag" :class="'cat-' + w.category">{{ categoryLabel(w.category) }}</span>
                  <span class="text-xs" style="color:var(--text-mute)">{{ w.level }}</span>
                </div>
              </div>
            </div>
            <div v-if="filteredWords.length === 0" class="empty-state">
              <div class="text-4xl mb-2">📭</div>
              <p style="color:var(--text-mute)">没有匹配的敏感词</p>
            </div>
          </div>

          <!-- 操作日志 -->
          <div v-else-if="activeMenu === 'logs'" class="glass-card p-6 reveal">
            <div class="flex items-center justify-between mb-6">
              <div>
                <h2 class="text-xl font-bold">操作日志</h2>
                <p class="text-sm mt-1" style="color:var(--text-mute)">管理员关键操作留痕记录</p>
              </div>
              <button class="btn-ghost px-4 py-2 rounded-xl text-sm font-semibold" @click="loadOperationLogs">刷新日志</button>
            </div>

            <form class="flex gap-3 mb-4" @submit.prevent="searchLogs">
              <input v-model="logSearch" class="form-input" placeholder="搜索操作人、操作类型或目标" maxlength="100" />
              <button class="btn-brand px-4 rounded-xl shrink-0 whitespace-nowrap" :disabled="logsLoading">搜索</button>
            </form>
            <div class="table-wrap glass-card overflow-hidden" v-loading="logsLoading">
              <table class="admin-table">
                <thead>
                  <tr>
                    <th>操作人</th>
                    <th>操作类型</th>
                    <th>目标</th>
                    <th>时间</th>
                    <th>IP</th>
                    <th>详情</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-if="!operationLogs.length"><td colspan="6" style="padding:24px;text-align:center;color:var(--text-mute)">{{ logsError || '暂无操作记录，完成一次管理操作后将自动记录' }}</td></tr>
                  <tr v-for="log in operationLogs" :key="log.id">
                    <td>
                      <div class="text-sm font-semibold">{{ log.operatorName }}</div>
                      <div class="text-xs" style="color:var(--text-mute)">管理员</div>
                    </td>
                    <td><span class="log-type-tag">{{ log.action }}</span></td>
                    <td class="text-sm">{{ log.targetType }} {{ log.targetId ? `#${log.targetId}` : '' }}</td>
                    <td class="text-sm" style="color:var(--text-mute)">{{ formatDate(log.createTime) }}</td>
                    <td class="text-sm" style="color:var(--text-mute)">{{ log.ip }}</td>
                    <td class="text-sm" style="color:var(--text-soft)">{{ log.detail }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
            <div class="flex items-center justify-between mt-4 gap-4 flex-wrap">
              <span class="text-sm" style="color:var(--text-mute)">共 {{ logTotal }} 条记录</span>
              <el-pagination class="log-pagination" v-model:current-page="logPage" :page-size="10" :total="logTotal"
                layout="prev, pager, next" @current-change="loadOperationLogs" />
            </div>
          </div>
        </section>
      </div>
    </div>

    <!-- 添加管理员弹窗 -->
    <transition name="modal">
      <div v-if="showAdminModal" class="modal-overlay" @click.self="showAdminModal = false">
        <div class="modal-card glass">
          <div class="flex items-center justify-between mb-5">
            <h3 class="text-lg font-bold">{{ editingAdmin.id ? '编辑管理员' : '添加管理员' }}</h3>
            <button class="modal-close" @click="showAdminModal = false">&times;</button>
          </div>
          <div class="grid md:grid-cols-2 gap-4">
            <div class="form-field">
              <label class="form-label">用户名</label>
              <input class="form-input" v-model="editingAdmin.username" :disabled="!!editingAdmin.id" placeholder="字母/数字" />
            </div>
            <div class="form-field">
              <label class="form-label">昵称</label>
              <input class="form-input" v-model="editingAdmin.nickname" placeholder="显示昵称" />
            </div>
            <div class="form-field">
              <label class="form-label">角色</label>
              <select class="form-input" v-model="editingAdmin.role">
                <option value="super">超级管理员</option>
                <option value="admin">管理员</option>
                <option value="operator">运营</option>
                <option value="auditor">审核员</option>
              </select>
            </div>
            <div class="form-field" v-if="!editingAdmin.id">
              <label class="form-label">初始密码</label>
              <input class="form-input" type="password" v-model="editingAdmin.password" placeholder="至少 6 位" />
            </div>
          </div>
          <div class="flex justify-end gap-3 mt-5">
            <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="showAdminModal = false">取消</button>
            <button class="btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" @click="saveAdmin">{{ editingAdmin.id ? '保存' : '创建' }}</button>
          </div>
        </div>
      </div>
    </transition>

    <!-- 添加敏感词弹窗 -->
    <transition name="modal">
      <div v-if="showWordModal" class="modal-overlay" @click.self="showWordModal = false">
        <div class="modal-card glass" style="max-width:480px">
          <div class="flex items-center justify-between mb-5">
            <h3 class="text-lg font-bold">添加敏感词</h3>
            <button class="modal-close" @click="showWordModal = false">&times;</button>
          </div>
          <div class="flex flex-col gap-4">
            <div class="form-field">
              <label class="form-label">敏感词</label>
              <input class="form-input" v-model="newWord.word" placeholder="输入需要拦截的词" />
            </div>
            <div class="form-field">
              <label class="form-label">分类</label>
              <select class="form-input" v-model="newWord.category">
                <option value="politics">政治</option>
                <option value="porn">涉黄</option>
                <option value="violence">暴力</option>
                <option value="ad">广告</option>
                <option value="insult">辱骂</option>
              </select>
            </div>
            <div class="form-field">
              <label class="form-label">处理等级</label>
              <select class="form-input" v-model="newWord.level">
                <option value="拦截">拦截</option>
                <option value="替换">替换</option>
                <option value="审核">人工审核</option>
              </select>
            </div>
          </div>
          <div class="flex justify-end gap-3 mt-5">
            <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="showWordModal = false">取消</button>
            <button class="btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" @click="saveWord">添加</button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElNotification, ElMessageBox } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import { imageUrl } from '@/api/file'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { getSystemSettings, updateSystemSettings, getUsers, updateUserStatus, deleteUser, getOperationLogs } from '@/api/admin'
useScrollAnimations()

/* ===== 左侧菜单 ===== */
const menus = [
  { key: 'basic', label: '基础配置', icon: '<svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M12.22 2h-.44a2 2 0 0 0-2 2v.18a2 2 0 0 1-1 1.73l-.43.25a2 2 0 0 1-2 0l-.15-.08a2 2 0 0 0-2.73.73l-.22.38a2 2 0 0 0 .73 2.73l.15.1a2 2 0 0 1 1 1.72v.51a2 2 0 0 1-1 1.74l-.15.09a2 2 0 0 0-.73 2.73l.22.38a2 2 0 0 0 2.73.73l.15-.08a2 2 0 0 1 2 0l.43.25a2 2 0 0 1 1 1.73V20a2 2 0 0 0 2 2h.44a2 2 0 0 0 2-2v-.18a2 2 0 0 1 1-1.73l.43-.25a2 2 0 0 1 2 0l.15.08a2 2 0 0 0 2.73-.73l.22-.39a2 2 0 0 0-.73-2.73l-.15-.08a2 2 0 0 1-1-1.74v-.5a2 2 0 0 1 1-1.74l.15-.09a2 2 0 0 0 .73-2.73l-.22-.38a2 2 0 0 0-2.73-.73l-.15.08a2 2 0 0 1-2 0l-.43-.25a2 2 0 0 1-1-1.73V4a2 2 0 0 0-2-2z"/><circle cx="12" cy="12" r="3"/></svg>' },
  { key: 'permission', label: '权限管理', icon: '<svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M9 12l2 2 4-4"/><path d="M21 12c0 4.97-4.03 9-9 9s-9-4.03-9-9 4.03-9 9-9c2.39 0 4.55.93 6.13 2.44"/></svg>', badge: adminsCountBadge() },
  { key: 'params', label: '参数配置', icon: '<svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M4 6h16M4 12h16M4 18h16"/><circle cx="9" cy="6" r="2" fill="currentColor"/><circle cx="15" cy="12" r="2" fill="currentColor"/><circle cx="9" cy="18" r="2" fill="currentColor"/></svg>' },
  { key: 'sensitive', label: '敏感词库', icon: '<svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"/><line x1="7" x2="7" y1="7" y2="7"/></svg>' },
  { key: 'logs', label: '操作日志', icon: '<svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="8" x2="16" y1="13" y2="13"/><line x1="8" x2="16" y1="17" y2="17"/></svg>' },
]
const activeMenu = ref('basic')

function adminsCountBadge() {
  return ''
}

/* ===== 基础配置 ===== */
const basicForm = reactive({
  siteLogo: '',
  siteName: 'JobProut 求职平台',
  icp: '京ICP备2024888888号',
  supportEmail: 'support@jobprout.com',
  supportPhone: '400-888-0000',
  intro: '专注高校毕业生求职的一站式平台，连接学生、企业、面试官，提供简历投递、面试辅导、岗位审核与数据看板。',
})

async function saveBasic() {
  try {
    await updateSystemSettings({ settings: {
      siteLogo: basicForm.siteLogo,
      siteName: basicForm.siteName,
      icp: basicForm.icp,
      supportEmail: basicForm.supportEmail,
      supportPhone: basicForm.supportPhone,
      intro: basicForm.intro,
    } })
    window.dispatchEvent(new Event('branding-updated'))
    ElNotification.success({ title: "保存成功", message: "基础配置已更新" })
  } catch (e) {
    console.error(e)
    ElNotification.error({ title: "保存失败", message: "请稍后重试" })
  }
}
function setSiteLogo(image) {
  basicForm.siteLogo = image.url
  ElNotification.success({ title: '上传成功', message: '请保存基础配置以应用网站 Logo' })
}

/* ===== 权限管理 ===== */
const admins = ref([])

const roles = [
  { key: 'super', label: '超级管理员' },
  { key: 'admin', label: '管理员' },
  { key: 'operator', label: '运营' },
  { key: 'auditor', label: '审核员' },
]
const permMatrix = [
  { key: 'userManage', label: '用户管理', desc: '查看、编辑、禁用用户' },
  { key: 'jobAudit', label: '职位审核', desc: '审核企业发布的职位' },
  { key: 'companyManage', label: '企业管理', desc: '审核企业入驻、资质' },
  { key: 'contentAudit', label: '内容审核', desc: '面经、聊天记录审核' },
  { key: 'settings', label: '系统配置', desc: '修改平台参数与敏感词' },
  { key: 'logs', label: '查看日志', desc: '查看管理员操作日志' },
]
const permMap = reactive({
  userManage: { super: true, admin: true, operator: false, auditor: false },
  jobAudit: { super: true, admin: true, operator: false, auditor: true },
  companyManage: { super: true, admin: true, operator: true, auditor: false },
  contentAudit: { super: true, admin: true, operator: true, auditor: true },
  settings: { super: true, admin: false, operator: false, auditor: false },
  logs: { super: true, admin: true, operator: false, auditor: false },
})
function togglePerm(pKey, rKey) {
  permMap[pKey][rKey] = !permMap[pKey][rKey]
}

const showAdminModal = ref(false)
const editingAdmin = ref({})
function openAddAdmin() {
  editingAdmin.value = { role: 'auditor', status: 'active', password: '' }
  showAdminModal.value = true
}
function editAdmin(a) {
  editingAdmin.value = { ...a }
  showAdminModal.value = true
}
function saveAdmin() {
  ElNotification.info({ title: "暂未开放", message: "管理员账号创建与编辑暂未开放，请联系超级管理员" })
  showAdminModal.value = false
}

async function toggleAdmin(a) {
  const next = a.status === "active" ? 0 : 1
  try {
    await updateUserStatus(a.id, next)
    a.status = next === 1 ? "active" : "disabled"
    ElNotification.success({ title: "操作成功", message: "已" + (next === 1 ? "启用" : "禁用") + "管理员账号" })
  } catch (e) { console.error(e) }
}

async function deleteAdmin(a) {
  try {
    await ElMessageBox.confirm("确认删除管理员「" + a.nickname + "」吗？此操作不可恢复。", "删除确认", {
      type: "warning", confirmButtonText: "确认删除", cancelButtonText: "取消",
    })
    await deleteUser(a.id)
    admins.value = admins.value.filter((i) => i.id !== a.id)
    ElNotification.success({ title: "删除成功", message: "管理员已删除" })
  } catch (e) { /* 取消或失败 */ }
}

function roleLabel(r) {
  return { super: "超级管理员", admin: "管理员", operator: "运营", auditor: "审核员" }[r] || "管理员"
}
function roleColor(r) {
  return { super: "#ef4444", admin: "#f59e0b", operator: "#06b6d4", auditor: "#5B4BE0" }[r] || "#5B4BE0"
}
function formatDate(d) {
  if (!d) return "—"
  const dt = new Date(d)
  if (isNaN(dt.getTime())) return "—"
  return dt.toLocaleString("zh-CN", { year: "numeric", month: "2-digit", day: "2-digit", hour: "2-digit", minute: "2-digit" })
}
/* ===== 参数配置 ===== */
const params = reactive({
  submitLimit: 10,
  resumeMaxSize: 5,
  sessionTimeout: 60,
  pwdMinLen: 8,
  allowedTypes: ['pdf', 'doc', 'docx'],
  captchaEnabled: true,
  forceHttps: true,
  guestBrowse: true,
  registerOpen: true,
})
const fileTypes = ['pdf', 'doc', 'docx', 'jpg', 'png', 'xls', 'xlsx', 'txt', 'zip']
function toggleFileType(t) {
  if (params.allowedTypes.includes(t)) {
    params.allowedTypes = params.allowedTypes.filter(x => x !== t)
  } else {
    params.allowedTypes.push(t)
  }
}
async function saveParams() {
  try {
    await updateSystemSettings({ settings: {
      submitLimit: String(params.submitLimit),
      resumeMaxSize: String(params.resumeMaxSize),
      sessionTimeout: String(params.sessionTimeout),
      pwdMinLen: String(params.pwdMinLen),
      allowedTypes: params.allowedTypes.join(","),
      captchaEnabled: String(params.captchaEnabled),
      forceHttps: String(params.forceHttps),
      guestBrowse: String(params.guestBrowse),
      registerOpen: String(params.registerOpen),
    } })
    ElNotification.success({ title: "保存成功", message: "系统参数已更新" })
  } catch (e) {
    console.error(e)
    ElNotification.error({ title: "保存失败", message: "请稍后重试" })
  }
}
/* ===== 敏感词库 ===== */
const wordSearch = ref('')
const wordCategory = ref('')
const wordCategories = computed(() => {
  const cats = [
    { label: "全部", value: "" },
    { label: "政治", value: "politics" },
    { label: "涉黄", value: "porn" },
    { label: "暴力", value: "violence" },
    { label: "广告", value: "ad" },
    { label: "辱骂", value: "insult" },
  ]
  return cats.map((c) => ({
    ...c,
    count: c.value ? sensitiveWords.value.filter((w) => w.category === c.value).length : sensitiveWords.value.length,
  }))
})

const sensitiveWords = ref([])

const filteredWords = computed(() => {
  let result = [...sensitiveWords.value]
  if (wordCategory.value) result = result.filter(w => w.category === wordCategory.value)
  if (wordSearch.value) {
    const q = wordSearch.value.toLowerCase()
    result = result.filter(w => w.word.toLowerCase().includes(q))
  }
  return result
})

const showWordModal = ref(false)
const newWord = reactive({ word: '', category: 'ad', level: '替换' })
function openAddWord() {
  newWord.word = ''
  newWord.category = 'ad'
  newWord.level = '替换'
  showWordModal.value = true
}
function saveWord() {
  if (!newWord.word) {
    ElNotification.warning({ title: '提示', message: '请输入敏感词' })
    return
  }
  sensitiveWords.value.unshift({ id: Date.now(), word: newWord.word, category: newWord.category, level: newWord.level })
  ElNotification.success({ title: '添加成功', message: `敏感词「${newWord.word}」已加入词库` })
  showWordModal.value = false
}
async function deleteWord(w) {
  try {
    await ElMessageBox.confirm(`确认从词库中删除「${w.word}」吗？`, '删除确认', {
      type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消',
    })
    sensitiveWords.value = sensitiveWords.value.filter(i => i.id !== w.id)
    ElNotification.success({ title: '删除成功', message: '敏感词已删除' })
  } catch (e) {
    /* 取消 */
  }
}
function categoryLabel(c) {
  return { politics: '政治', porn: '涉黄', violence: '暴力', ad: '广告', insult: '辱骂' }[c] || c
}
function notifyImport() {
  ElNotification.info({ title: '提示', message: '请上传 txt/csv 词库文件（每行一词）' })
}
function notifyExport() {
  ElNotification.info({ title: "暂未开放", message: "敏感词为本地配置，导出功能暂未开放" })
}
// 日志只从后端读取，不以浏览器本地数据代替审计记录。
const operationLogs = ref([])
const logPage = ref(1)
const logTotal = ref(0)
const logSearch = ref('')
const logsLoading = ref(false)
const logsError = ref('')
let logRequestId = 0
async function loadOperationLogs() {
  const requestId = ++logRequestId
  logsLoading.value = true
  logsError.value = ''
  try {
    const res = await getOperationLogs({ pageNum: logPage.value, pageSize: 10, search: logSearch.value.trim() })
    if (requestId !== logRequestId) return
    operationLogs.value = res.data.records || []
    logTotal.value = Number(res.data.total || 0)
  } catch (e) {
    if (requestId !== logRequestId) return
    operationLogs.value = []
    logTotal.value = 0
    logsError.value = '日志加载失败，请刷新重试'
    ElNotification.error({ title: '加载失败', message: e?.result?.message || logsError.value })
  } finally {
    if (requestId === logRequestId) logsLoading.value = false
  }
}
function searchLogs() {
  logPage.value = 1
  loadOperationLogs()
}
watch(activeMenu, (menu) => { if (menu === 'logs') loadOperationLogs() })

async function loadAdmins() {
  try {
    const res = await getUsers({ page: 1, size: 100 })
    const list = (res.data && res.data.records) || []
    admins.value = list
      .filter((u) => u.role === "ADMIN")
      .map((u) => ({
        id: u.id,
        username: u.username,
        nickname: u.nickname || u.username,
        role: "admin",
        status: u.status === 0 ? "disabled" : "active",
        createTime: u.createTime,
        lastLogin: "",
      }))
  } catch (e) { console.error(e) }
}

async function loadSettings() {
  try {
    const res = await getSystemSettings()
    const m = res.data || {}
    const setStr = (key) => { if (m[key] !== undefined && m[key] !== null) basicForm[key] = m[key] }
    ["siteLogo", "siteName", "icp", "supportEmail", "supportPhone", "intro"].forEach(setStr)
    const setNum = (key) => {
      if (m[key] !== undefined && m[key] !== null && m[key] !== "") {
        const n = Number(m[key]); if (!isNaN(n)) params[key] = n
      }
    }
    ["submitLimit", "resumeMaxSize", "sessionTimeout", "pwdMinLen"].forEach(setNum)
    if (m.allowedTypes) params.allowedTypes = m.allowedTypes.split(",").map((x) => x.trim()).filter(Boolean)
    const setBool = (key) => { if (m[key] !== undefined) params[key] = m[key] === "true" }
    ["captchaEnabled", "forceHttps", "guestBrowse", "registerOpen"].forEach(setBool)
  } catch (e) { console.error(e) }
}

onMounted(() => {
  loadSettings()
  loadAdmins()
})

</script>

<style scoped>
.log-pagination {
  --el-pagination-bg-color: transparent;
  --el-pagination-button-bg-color: transparent;
  --el-pagination-button-color: var(--text-soft);
  --el-pagination-button-disabled-bg-color: transparent;
  --el-pagination-text-color: var(--text-soft);
  --el-pagination-hover-color: var(--brand);
  --el-pagination-button-disabled-color: var(--text-mute);
}

/* 设置布局 */
.settings-layout {
  display: grid;
  grid-template-columns: 220px 1fr;
  gap: 16px;
  align-items: start;
}
@media (max-width: 768px) {
  .settings-layout { grid-template-columns: 1fr; }
}

/* 左侧菜单 */
.settings-menu {
  display: flex;
  flex-direction: column;
  gap: 4px;
  position: sticky;
  top: 96px;
}
.menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
  border: 1px solid transparent;
  text-align: left;
}
.menu-item:hover {
  background: var(--bg-deep);
  color: var(--brand);
}
.menu-item.active {
  background: color-mix(in srgb, var(--brand) 12%, transparent);
  color: var(--brand);
  border-color: color-mix(in srgb, var(--brand) 28%, transparent);
  font-weight: 700;
}
.menu-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.menu-label { flex: 1; }
.menu-badge {
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 999px;
  background: var(--card-soft);
  color: var(--text-mute);
}

/* 右侧内容 */
.settings-content { min-width: 0; }

/* 表单元素（沿用 UserManage 风格） */
.form-field { display: flex; flex-direction: column; gap: 6px; }
.form-label { font-size: 12px; font-weight: 600; color: var(--text-soft); }
.form-input {
  padding: 10px 14px;
  border-radius: 10px;
  background: var(--bg-deep);
  border: 1px solid transparent;
  outline: none;
  font-size: 14px;
  color: var(--text);
  transition: border-color .15s;
  resize: vertical;
  font-family: inherit;
}
.form-input:focus { border-color: var(--brand); }
.form-input:disabled { opacity: .5; }

/* Logo 上传 */
.logo-upload {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px 18px;
  border-radius: 14px;
  border: 2px dashed var(--card-border);
  cursor: pointer;
  transition: all .2s;
  background: var(--bg-deep);
}
.logo-upload:hover {
  border-color: var(--brand);
  background: color-mix(in srgb, var(--brand) 4%, transparent);
}
.logo-preview {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  background: color-mix(in srgb, var(--brand) 12%, transparent);
  color: var(--brand);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

/* 表格（沿用） */
.table-wrap { border-radius: 14px; }
.admin-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}
.admin-table thead { background: var(--bg-deep); }
.admin-table th {
  padding: 12px 16px;
  text-align: left;
  font-weight: 600;
  font-size: 12px;
  color: var(--text-mute);
  text-transform: uppercase;
  letter-spacing: .03em;
}
.admin-table td {
  padding: 12px 16px;
  border-top: 1px solid var(--line);
}
.admin-table tbody tr { transition: background .15s; }
.admin-table tbody tr:hover { background: color-mix(in srgb, var(--brand) 4%, transparent); }
.admin-table th.text-center, .admin-table td.text-center { text-align: center; }

/* 用户单元格 */
.user-cell { display: flex; align-items: center; gap: 10px; }
.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  color: #fff;
  font-weight: 700;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

/* 角色/状态标签 */
.role-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}
.role-super { background: color-mix(in srgb, #ef4444 12%, transparent); color: #ef4444; }
.role-admin { background: color-mix(in srgb, #f59e0b 12%, transparent); color: #f59e0b; }
.role-operator { background: color-mix(in srgb, #06b6d4 12%, transparent); color: #06b6d4; }
.role-auditor { background: color-mix(in srgb, #5B4BE0 12%, transparent); color: #5B4BE0; }

.status-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}
.status-tag::before { content: ''; width: 6px; height: 6px; border-radius: 50%; }
.status-tag.active { background: color-mix(in srgb, #22c55e 12%, transparent); color: #22c55e; }
.status-tag.active::before { background: #22c55e; }
.status-tag.disabled { background: color-mix(in srgb, #ef4444 12%, transparent); color: #ef4444; }
.status-tag.disabled::before { background: #ef4444; }

/* 行操作按钮 */
.row-actions { display: flex; gap: 4px; }
.row-btn {
  width: 30px;
  height: 30px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
}
.row-btn:hover { background: var(--bg-deep); color: var(--brand); }
.row-btn.danger:hover {
  background: color-mix(in srgb, #ef4444 12%, transparent);
  color: #ef4444;
}

/* 权限矩阵 */
.perm-matrix h3 { font-size: 16px; }
.perm-checkbox {
  width: 16px;
  height: 16px;
  cursor: pointer;
  accent-color: var(--brand);
}

/* 参数配置 */
.param-item {
  padding: 16px;
  border-radius: 14px;
  background: var(--bg-deep);
}
.param-value {
  font-size: 13px;
  font-weight: 800;
  color: var(--brand);
  padding: 2px 10px;
  border-radius: 8px;
  background: color-mix(in srgb, var(--brand) 10%, transparent);
}
.param-slider {
  -webkit-appearance: none;
  appearance: none;
  width: 100%;
  height: 6px;
  border-radius: 999px;
  background: var(--card-soft);
  outline: none;
  cursor: pointer;
}
.param-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  appearance: none;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: var(--brand);
  border: 3px solid var(--card-solid);
  box-shadow: 0 1px 4px rgba(0,0,0,.15);
  cursor: pointer;
}
.param-slider::-moz-range-thumb {
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: var(--brand);
  border: 3px solid var(--card-solid);
  box-shadow: 0 1px 4px rgba(0,0,0,.15);
  cursor: pointer;
}

/* 文件类型白名单 */
.filetype-wrap { display: flex; flex-wrap: wrap; gap: 8px; }
.filetype-chip {
  padding: 6px 14px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 600;
  background: var(--bg-deep);
  color: var(--text-soft);
  cursor: pointer;
  border: 1px solid var(--line);
  transition: all .15s;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}
.filetype-chip input { display: none; }
.filetype-chip.active {
  background: color-mix(in srgb, var(--brand) 14%, transparent);
  color: var(--brand);
  border-color: color-mix(in srgb, var(--brand) 35%, transparent);
}

/* 开关 */
.switch-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  border-radius: 10px;
  background: var(--bg-deep);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
}
.switch-row input { display: none; }
.switch-row span:first-child { flex: 1; }
.switch-track {
  position: relative;
  width: 36px;
  height: 20px;
  border-radius: 999px;
  background: var(--card-soft);
  transition: background .2s;
  flex-shrink: 0;
}
.switch-track.on { background: var(--brand); }
.switch-thumb {
  position: absolute;
  top: 2px;
  left: 2px;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: #fff;
  transition: transform .2s;
  box-shadow: 0 1px 3px rgba(0,0,0,.2);
}
.switch-track.on .switch-thumb { transform: translateX(16px); }

/* 筛选栏 */
.filter-bar { border-radius: 12px; }
.search-input {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 14px;
  border-radius: 10px;
  background: var(--bg-deep);
  min-width: 200px;
  flex: 1;
  max-width: 320px;
}
.filter-tabs {
  display: flex;
  gap: 4px;
  background: var(--bg-deep);
  border-radius: 10px;
  padding: 4px;
  flex-wrap: wrap;
}
.filter-tab {
  padding: 6px 12px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}
.filter-tab:hover { color: var(--brand); }
.filter-tab.active {
  background: var(--card-solid);
  color: var(--brand);
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
}
.tab-count {
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 999px;
  background: var(--card-soft);
}
.filter-tab.active .tab-count {
  background: color-mix(in srgb, var(--brand) 14%, transparent);
  color: var(--brand);
}

/* 敏感词卡片 */
.word-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 10px;
}
.word-card {
  transition: transform .2s, border-color .2s;
}
.word-card:hover { transform: translateY(-2px); }
.word-text { letter-spacing: .02em; }
.word-del {
  width: 22px;
  height: 22px;
  border-radius: 6px;
  font-size: 18px;
  line-height: 1;
  color: var(--text-mute);
  cursor: pointer;
  transition: all .15s;
}
.word-del:hover {
  background: color-mix(in srgb, #ef4444 12%, transparent);
  color: #ef4444;
}
.word-cat-tag {
  display: inline-block;
  padding: 1px 8px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 600;
}
.word-cat-tag.cat-politics { background: color-mix(in srgb, #ef4444 12%, transparent); color: #ef4444; }
.word-cat-tag.cat-porn { background: color-mix(in srgb, #ec4899 12%, transparent); color: #ec4899; }
.word-cat-tag.cat-violence { background: color-mix(in srgb, #f59e0b 12%, transparent); color: #f59e0b; }
.word-cat-tag.cat-ad { background: color-mix(in srgb, #06b6d4 12%, transparent); color: #06b6d4; }
.word-cat-tag.cat-insult { background: color-mix(in srgb, #5B4BE0 12%, transparent); color: #5B4BE0; }

/* 日志类型标签 */
.log-type-tag {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}
.log-type-tag.type-info { background: color-mix(in srgb, #06b6d4 12%, transparent); color: #06b6d4; }
.log-type-tag.type-success { background: color-mix(in srgb, #22c55e 12%, transparent); color: #22c55e; }
.log-type-tag.type-warning { background: color-mix(in srgb, #f59e0b 12%, transparent); color: #f59e0b; }
.log-type-tag.type-danger { background: color-mix(in srgb, #ef4444 12%, transparent); color: #ef4444; }

/* 空状态 */
.empty-state { padding: 48px 0; text-align: center; }

/* 弹窗 */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,.4);
  backdrop-filter: blur(4px);
  z-index: 200;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}
.modal-card {
  width: 100%;
  max-width: 600px;
  border-radius: 20px;
  padding: 28px;
  background: var(--glass-bg-strong);
  backdrop-filter: blur(24px) saturate(180%);
  border: 1px solid var(--glass-border);
  box-shadow: 0 24px 60px -12px rgba(0,0,0,.2);
}
.modal-close {
  font-size: 24px;
  color: var(--text-mute);
  cursor: pointer;
}

/* 弹窗动画 */
.modal-enter-active,
.modal-leave-active { transition: opacity .25s; }
.modal-enter-from,
.modal-leave-to { opacity: 0; }
.modal-enter-active .modal-card,
.modal-leave-active .modal-card { transition: transform .25s; }
.modal-enter-from .modal-card,
.modal-leave-to .modal-card { transform: scale(.95); }
</style>
