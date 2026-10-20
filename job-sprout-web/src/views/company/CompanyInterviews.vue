<template>
  <div class="company-interviews-page min-h-screen">
    <div class="bg-grid"></div>
    <div class="bg-glow g1"></div>
    <div class="bg-glow g2"></div>
    <NavBar show-user-info :show-secondary="false" action-text="发布职位" action-to="/company/jobs"
      :links="[
        { label: '首页', to: '/home' },
        { label: '工作台', to: '/company/dashboard' },
        { label: '职位管理', to: '/company/jobs' },
        { label: '面试管理', to: '/company/interviews' },
      ]" />
    <div class="relative max-w-[1400px] mx-auto px-6 md:px-10 pt-36 pb-24">
      <section class="reveal mb-10">
        <div class="text-sm font-medium mb-3" style="color:var(--brand)">— 企业中心</div>
        <h1 class="text-4xl md:text-5xl font-black tracking-tight mb-4">面试管理</h1>
        <p class="text-lg" style="color:var(--text-soft)">安排面试日程，记录面试评价，跟踪面试结果</p>
      </section>

      <!-- ============ 统计卡 ============ -->
      <section class="reveal mb-6">
        <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
          <div v-for="s in stats" :key="s.label" class="stat-mini glass-card p-5">
            <div class="flex items-center justify-between mb-3">
              <div class="stat-icon" :style="{ background: 'color-mix(in srgb,' + s.color + ' 14%,transparent)', color: s.color }">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" v-html="s.icon"></svg>
              </div>
            </div>
            <div class="text-3xl font-black">{{ s.value }}</div>
            <div class="text-sm mt-1" style="color:var(--text-mute)">{{ s.label }}</div>
          </div>
        </div>
      </section>

      <!-- ============ 视图切换 ============ -->
      <section class="reveal mb-4 flex items-center justify-between gap-4 flex-wrap">
        <div class="view-tabs">
          <button class="view-tab" :class="{ active: viewMode === 'schedule' }" @click="viewMode = 'schedule'">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
            日程视图
          </button>
          <button class="view-tab" :class="{ active: viewMode === 'list' }" @click="viewMode = 'list'">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><line x1="8" y1="6" x2="21" y2="6"/><line x1="8" y1="12" x2="21" y2="12"/><line x1="8" y1="18" x2="21" y2="18"/><line x1="3" y1="6" x2="3.01" y2="6"/><line x1="3" y1="12" x2="3.01" y2="12"/><line x1="3" y1="18" x2="3.01" y2="18"/></svg>
            列表视图
          </button>
        </div>
        <div class="text-sm" style="color:var(--text-soft)">
          共 <span class="font-bold" style="color:var(--brand)">{{ filteredInterviews.length }}</span> 场面试
        </div>
      </section>

      <!-- ============ 筛选 ============ -->
      <section class="reveal mb-6">
        <div class="filter-bar glass-card p-4">
          <div class="flex flex-wrap items-center gap-3">
            <div class="search-input">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>
              <input v-model="search" placeholder="搜索候选人 / 职位 / 面试官" class="flex-1 bg-transparent outline-none text-sm" @input="onFilterChange" />
            </div>
            <div class="filter-tabs">
              <button v-for="t in statusTabs" :key="t.value" class="filter-tab" :class="{ active: filterStatus === t.value }" @click="filterStatus = t.value; onFilterChange()">
                {{ t.label }}
                <span class="tab-count">{{ t.count }}</span>
              </button>
            </div>
            <div class="date-range-wrap">
              <input v-model="dateFrom" type="date" class="date-input" @change="onFilterChange" />
              <span class="date-sep">至</span>
              <input v-model="dateTo" type="date" class="date-input" @change="onFilterChange" />
            </div>
          </div>
        </div>
      </section>

      <!-- ============ 日程视图 ============ -->
      <section v-if="viewMode === 'schedule'" class="reveal mb-6">
        <div class="schedule-header glass-card px-6 py-4 mb-4 flex items-center gap-3">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24" style="color:var(--brand)"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
          <div>
            <div class="font-bold text-base">今日面试日程</div>
            <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ todayLabel }} · 共 {{ todayInterviews.length }} 场</div>
          </div>
        </div>

        <div v-if="todayInterviews.length" class="timeline">
          <div v-for="(itv, idx) in todayInterviews" :key="itv.id" class="timeline-item">
            <div class="timeline-node">
              <div class="timeline-dot" :class="itv.status"></div>
              <div v-if="idx < todayInterviews.length - 1" class="timeline-line"></div>
            </div>
            <div class="schedule-card glass-card p-5">
              <div class="schedule-card-head">
                <div class="time-block">
                  <div class="time-text">{{ formatTime(itv.time) }}</div>
                  <div class="time-date">{{ formatDate(itv.time) }}</div>
                </div>
                <span class="status-tag" :class="itv.status">{{ statusLabel(itv.status) }}</span>
              </div>
              <div class="schedule-card-body">
                <div class="sched-main">
                  <div class="flex items-center gap-3">
                    <div class="applicant-avatar" :style="{ background: itv.avatarBg }">{{ itv.candidate.charAt(0) }}</div>
                    <div>
                      <div class="font-bold text-base">{{ itv.candidate }}</div>
                      <div class="text-sm mt-0.5" style="color:var(--text-soft)">{{ itv.position }}</div>
                    </div>
                  </div>
                </div>
                <div class="sched-meta">
                  <div class="meta-item">
                    <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
                    <span class="text-xs" style="color:var(--text-mute)">面试官</span>
                    <span class="text-sm font-medium">{{ itv.interviewer }}</span>
                    <span v-if="itv.interviewerRole" class="text-xs" style="color:var(--text-mute)">{{ itv.interviewerRole }}</span>
                  </div>
                  <div class="meta-item">
                    <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>
                    <span class="text-xs" style="color:var(--text-mute)">地点</span>
                    <span class="text-sm font-medium">{{ itv.location }}</span>
                    <span class="loc-type" :class="itv.locationType">{{ itv.locationType === 'online' ? '线上' : '线下' }}</span>
                  </div>
                </div>
              </div>
              <div class="schedule-card-foot">
                <button class="row-btn-label" @click="openDetail(itv)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"/><circle cx="12" cy="12" r="3"/></svg>
                  查看详情
                </button>
                <button v-if="itv.status === 'completed'" class="row-btn-label brand" @click="openEvalModal(itv)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.12 2.12 0 0 1 3 3L12 15l-4 1 1-4z"/></svg>
                  填写评价
                </button>
                <button v-if="itv.status === 'pending'" class="row-btn-label" @click="openRescheduleModal(itv)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
                  改时间
                </button>
                <button v-if="itv.status === 'pending'" class="row-btn-label danger" @click="handleCancel(itv)">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><line x1="15" y1="9" x2="9" y2="15"/><line x1="9" y1="9" x2="15" y2="15"/></svg>
                  取消面试
                </button>
              </div>
            </div>
          </div>
        </div>

        <div v-else class="empty-state">
          <div class="empty-icon">
            <svg class="w-16 h-16" fill="none" stroke="currentColor" stroke-width="1.2" viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
          </div>
          <h3 class="text-xl font-bold mt-4">今日暂无面试安排</h3>
          <p class="text-sm mt-2" style="color:var(--text-mute)">切换到列表视图查看全部面试</p>
          <button class="btn-brand mt-6 px-6 py-2.5 rounded-xl text-sm font-semibold" @click="viewMode = 'list'">查看全部面试</button>
        </div>
      </section>

      <!-- ============ 列表视图 ============ -->
      <section v-else class="reveal mb-6">
        <div class="table-wrap glass-card overflow-hidden">
          <table class="admin-table">
            <thead>
              <tr>
                <th>候选人</th>
                <th>应聘职位</th>
                <th>面试时间</th>
                <th>面试官</th>
                <th>地点</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="itv in pagedInterviews" :key="itv.id">
                <td>
                  <div class="flex items-center gap-2">
                    <div class="applicant-avatar" :style="{ background: itv.avatarBg }">{{ itv.candidate.charAt(0) }}</div>
                    <div>
                      <div class="font-semibold text-sm">{{ itv.candidate }}</div>
                      <div class="text-xs mt-0.5" style="color:var(--text-mute)">{{ itv.education }} · {{ itv.school }}</div>
                    </div>
                  </div>
                </td>
                <td class="text-sm font-medium">{{ itv.position }}</td>
                <td class="text-sm">{{ formatDateTime(itv.time) }}</td>
                <td>
                  <div class="text-sm font-medium">{{ itv.interviewer }}</div>
                  <div v-if="itv.interviewerRole" class="text-xs mt-0.5" style="color:var(--text-mute)">{{ itv.interviewerRole }}</div>
                </td>
                <td>
                  <div class="text-sm">{{ itv.location }}</div>
                  <span class="loc-type" :class="itv.locationType">{{ itv.locationType === 'online' ? '线上' : '线下' }}</span>
                </td>
                <td>
                  <span class="status-tag" :class="itv.status">{{ statusLabel(itv.status) }}</span>
                </td>
                <td>
                  <div class="row-actions">
                    <button class="row-btn" title="查看详情" @click="openDetail(itv)">
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"/><circle cx="12" cy="12" r="3"/></svg>
                    </button>
                    <button v-if="itv.status === 'completed'" class="row-btn brand" title="填写评价" @click="openEvalModal(itv)">
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.12 2.12 0 0 1 3 3L12 15l-4 1 1-4z"/></svg>
                    </button>
                    <button v-if="itv.status === 'pending'" class="row-btn" title="改时间" @click="openRescheduleModal(itv)">
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
                    </button>
                    <button v-if="itv.status === 'pending'" class="row-btn warn" title="取消面试" @click="handleCancel(itv)">
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><line x1="15" y1="9" x2="9" y2="15"/><line x1="9" y1="9" x2="15" y2="15"/></svg>
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>

          <div v-if="filteredInterviews.length === 0" class="empty-state">
            <div class="empty-icon">
              <svg class="w-16 h-16" fill="none" stroke="currentColor" stroke-width="1.2" viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
            </div>
            <h3 class="text-xl font-bold mt-4">暂无匹配的面试</h3>
            <p class="text-sm mt-2" style="color:var(--text-mute)">调整筛选条件或清除筛选</p>
            <button class="btn-brand mt-6 px-6 py-2.5 rounded-xl text-sm font-semibold" @click="clearFilters">清除筛选</button>
          </div>
        </div>

        <!-- 分页 -->
        <div v-if="totalPages > 1" class="reveal flex justify-center items-center gap-2 mt-8">
          <button class="page-btn" :disabled="page === 1" @click="page--">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m15 18-6-6 6-6"/></svg>
          </button>
          <button v-for="p in totalPages" :key="p" class="page-btn" :class="{ active: page === p }" @click="page = p">{{ p }}</button>
          <button class="page-btn" :disabled="page === totalPages" @click="page++">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="m9 18 6-6-6-6"/></svg>
          </button>
        </div>
      </section>

      <!-- ============ 面试评价弹窗 ============ -->
      <transition name="modal">
        <div v-if="showEvalModal" class="modal-overlay" @click.self="closeEvalModal">
          <div class="modal-card glass">
            <div class="flex items-center justify-between mb-5">
              <h3 class="text-lg font-bold">填写面试评价</h3>
              <button class="modal-close" @click="closeEvalModal">&times;</button>
            </div>

            <div v-if="evalTarget" class="mb-4 p-3 rounded-xl" style="background:var(--bg-deep)">
              <div class="flex items-center gap-2">
                <div class="applicant-avatar" :style="{ background: evalTarget.avatarBg }">{{ evalTarget.candidate.charAt(0) }}</div>
                <div>
                  <div class="text-sm font-semibold">{{ evalTarget.candidate }}</div>
                  <div class="text-xs" style="color:var(--text-mute)">{{ evalTarget.position }} · {{ formatDateTime(evalTarget.time) }}</div>
                </div>
              </div>
            </div>

            <div class="form-grid">
              <!-- 评分 -->
              <div class="form-field span-2">
                <label class="form-label">综合评分 <span class="req">*</span></label>
                <div class="star-rating">
                  <button v-for="n in 5" :key="n" type="button" class="star" :class="{ active: n <= evalForm.rating }" @click="evalForm.rating = n" @mouseenter="hoverStar = n" @mouseleave="hoverStar = 0">
                    <svg class="w-7 h-7" fill="currentColor" viewBox="0 0 24 24"><path d="M12 2l2.9 6.3 6.8.6-5.1 4.5 1.5 6.7L12 17.3 6 20.6l1.5-6.7L2.3 8.9l6.8-.6z"/></svg>
                  </button>
                  <span class="star-text">{{ evalForm.rating }} / 5 分</span>
                </div>
              </div>

              <!-- 优点 -->
              <div class="form-field span-2">
                <label class="form-label">候选人优点</label>
                <textarea v-model="evalForm.strengths" class="form-input form-textarea" rows="3" placeholder="如：技术基础扎实，沟通表达清晰，有大型项目经验"></textarea>
              </div>

              <!-- 不足 -->
              <div class="form-field span-2">
                <label class="form-label">不足之处</label>
                <textarea v-model="evalForm.weaknesses" class="form-input form-textarea" rows="3" placeholder="如：对分布式系统理解较浅，项目深度有待提升"></textarea>
              </div>

              <!-- 建议 -->
              <div class="form-field span-2">
                <label class="form-label">面试建议</label>
                <textarea v-model="evalForm.suggestion" class="form-input form-textarea" rows="3" placeholder="如：建议进入下一轮技术面，或重点考察系统设计能力"></textarea>
              </div>

              <!-- 录用结果 -->
              <div class="form-field span-2">
                <label class="form-label">录用结果 <span class="req">*</span></label>
                <div class="eval-result-group">
                  <button type="button" class="eval-result pass" :class="{ active: evalForm.result === 'pass' }" @click="evalForm.result = 'pass'">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2.2" viewBox="0 0 24 24"><polyline points="20 6 9 17 4 12"/></svg>
                    通过
                  </button>
                  <button type="button" class="eval-result fail" :class="{ active: evalForm.result === 'fail' }" @click="evalForm.result = 'fail'">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2.2" viewBox="0 0 24 24"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
                    不通过
                  </button>
                  <button type="button" class="eval-result pending" :class="{ active: evalForm.result === 'pending' }" @click="evalForm.result = 'pending'">
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2.2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>
                    待定
                  </button>
                </div>
              </div>
            </div>

            <div class="flex justify-end gap-3 mt-6 pt-4" style="border-top:1px solid var(--line)">
              <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="closeEvalModal">取消</button>
              <button class="btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" @click="saveEvaluation">提交评价</button>
            </div>
          </div>
        </div>
      </transition>

      <!-- ============ 面试详情弹窗 ============ -->
      <transition name="modal">
        <div v-if="showDetailModal" class="modal-overlay" @click.self="closeDetail">
          <div class="modal-card glass">
            <div class="flex items-center justify-between mb-5">
              <h3 class="text-lg font-bold">面试详情</h3>
              <button class="modal-close" @click="closeDetail">&times;</button>
            </div>

            <div v-if="viewing" class="flex flex-col gap-5">
              <!-- 候选人信息 -->
              <div class="detail-header p-4 rounded-xl" style="background:var(--bg-deep)">
                <div class="flex items-center gap-3">
                  <div class="applicant-avatar lg" :style="{ background: viewing.avatarBg }">{{ viewing.candidate.charAt(0) }}</div>
                  <div class="flex-1 min-w-0">
                    <div class="flex items-center gap-2">
                      <span class="font-bold text-base">{{ viewing.candidate }}</span>
                      <span class="status-tag" :class="viewing.status">{{ statusLabel(viewing.status) }}</span>
                    </div>
                    <div class="text-xs mt-1" style="color:var(--text-mute)">
                      <template v-if="viewing.age">{{ viewing.age }}岁 · </template>{{ viewing.education }} · {{ viewing.school }} · {{ viewing.position }}
                    </div>
                    <div class="flex flex-wrap gap-3 mt-2 text-xs" style="color:var(--text-mute)">
                      <span>📞 {{ viewing.phone }}</span>
                      <span>✉️ {{ viewing.email }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 面试安排 -->
              <div>
                <div class="section-title">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
                  面试安排
                </div>
                <div class="grid grid-cols-2 gap-3">
                  <div class="detail-item">
                    <div class="detail-label">面试时间</div>
                    <div class="detail-value">{{ formatDateTime(viewing.time) }}</div>
                  </div>
                  <div class="detail-item">
                    <div class="detail-label">面试官</div>
                    <div class="detail-value">{{ viewing.interviewer }}<template v-if="viewing.interviewerRole">（{{ viewing.interviewerRole }}）</template></div>
                  </div>
                  <div class="detail-item">
                    <div class="detail-label">面试地点</div>
                    <div class="detail-value">{{ viewing.location }}</div>
                  </div>
                  <div class="detail-item">
                    <div class="detail-label">面试形式</div>
                    <div class="detail-value">{{ viewing.locationType === 'online' ? '线上面试' : '线下面试' }}</div>
                  </div>
                </div>
              </div>

              <!-- 评价记录 -->
              <div>
                <div class="section-title">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.12 2.12 0 0 1 3 3L12 15l-4 1 1-4z"/></svg>
                  评价记录
                </div>
                <div v-if="viewing.evaluation" class="eval-record">
                  <div class="eval-record-head">
                    <div class="star-rating readonly">
                      <svg v-for="n in 5" :key="n" class="w-5 h-5" :class="{ active: n <= viewing.evaluation.rating }" fill="currentColor" viewBox="0 0 24 24"><path d="M12 2l2.9 6.3 6.8.6-5.1 4.5 1.5 6.7L12 17.3 6 20.6l1.5-6.7L2.3 8.9l6.8-.6z"/></svg>
                      <span class="star-text">{{ viewing.evaluation.rating }} / 5 分</span>
                    </div>
                    <span class="eval-result-tag" :class="viewing.evaluation.result">{{ evalResultLabel(viewing.evaluation.result) }}</span>
                  </div>
                  <div class="eval-record-body">
                    <div class="eval-row">
                      <div class="eval-row-label">优点</div>
                      <div class="eval-row-text">{{ viewing.evaluation.strengths || '—' }}</div>
                    </div>
                    <div class="eval-row">
                      <div class="eval-row-label">不足</div>
                      <div class="eval-row-text">{{ viewing.evaluation.weaknesses || '—' }}</div>
                    </div>
                    <div class="eval-row">
                      <div class="eval-row-label">建议</div>
                      <div class="eval-row-text">{{ viewing.evaluation.suggestion || '—' }}</div>
                    </div>
                  </div>
                </div>
                <div v-else class="p-4 rounded-xl text-sm text-center" style="background:var(--bg-deep); color:var(--text-mute)">
                  暂无评价记录
                </div>
              </div>

              <!-- 底部操作 -->
              <div class="flex flex-wrap justify-end gap-3 pt-4" style="border-top:1px solid var(--line)">
                <button v-if="viewing.status === 'completed'" class="btn-brand px-5 py-2.5 rounded-xl text-sm font-semibold" @click="openEvalFromDetail">填写评价</button>
                <button v-if="viewing.status === 'pending'" class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="openRescheduleFromDetail">改时间</button>
                <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="closeDetail">关闭</button>
              </div>
            </div>
          </div>
        </div>
      </transition>

      <!-- ============ 改时间弹窗 ============ -->
      <transition name="modal">
        <div v-if="showRescheduleModal" class="modal-overlay" @click.self="closeRescheduleModal">
          <div class="modal-card glass" style="max-width:480px">
            <div class="flex items-center justify-between mb-5">
              <h3 class="text-lg font-bold">修改面试时间</h3>
              <button class="modal-close" @click="closeRescheduleModal">&times;</button>
            </div>

            <div v-if="rescheduleTarget" class="mb-4 p-3 rounded-xl" style="background:var(--bg-deep)">
              <div class="flex items-center gap-2">
                <div class="applicant-avatar" :style="{ background: rescheduleTarget.avatarBg }">{{ rescheduleTarget.candidate.charAt(0) }}</div>
                <div>
                  <div class="text-sm font-semibold">{{ rescheduleTarget.candidate }}</div>
                  <div class="text-xs" style="color:var(--text-mute)">{{ rescheduleTarget.position }}</div>
                </div>
              </div>
            </div>

            <div class="form-grid" style="grid-template-columns:1fr">
              <div class="form-field">
                <label class="form-label">原面试时间</label>
                <div class="text-sm" style="color:var(--text-soft)">{{ formatDateTime(rescheduleTarget.time) }}</div>
              </div>
              <div class="form-field">
                <label class="form-label">新面试时间 <span class="req">*</span></label>
                <input v-model="rescheduleForm.time" type="datetime-local" class="form-input" />
              </div>
            </div>

            <div class="flex justify-end gap-3 mt-6 pt-4" style="border-top:1px solid var(--line)">
              <button class="btn-ghost px-5 py-2.5 rounded-xl text-sm font-semibold" @click="closeRescheduleModal">取消</button>
              <button class="btn-brand px-6 py-2.5 rounded-xl text-sm font-semibold" @click="confirmReschedule">确认修改</button>
            </div>
          </div>
        </div>
      </transition>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElNotification } from 'element-plus'
import NavBar from '@/components/NavBar.vue'
import { useScrollAnimations } from '@/composables/useScrollAnimations'
import { getCompanyInterviews, cancelInterview, submitEvaluation, updateInterview } from '@/api/interview'
import { toDate } from '@/utils/format'
useScrollAnimations()

// ============ 日期工具 ============
const now = new Date()
const today = new Date(now)
today.setHours(0, 0, 0, 0)

function dateOffset(days, h, m = 0) {
  const d = new Date(today)
  d.setDate(d.getDate() + days)
  d.setHours(h, m, 0, 0)
  return d
}

function pad(n) { return String(n).padStart(2, '0') }

function toDateTimeStr(d) {
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`
}

function toDateStr(d) {
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

function getMonday(d) {
  const date = new Date(d)
  const day = date.getDay()
  const diff = day === 0 ? -6 : (1 - day)
  date.setDate(date.getDate() + diff)
  date.setHours(0, 0, 0, 0)
  return date
}

function isSameDay(timeStr, ref) {
  const d = new Date(timeStr)
  return d.getFullYear() === ref.getFullYear() && d.getMonth() === ref.getMonth() && d.getDate() === ref.getDate()
}

function isThisWeek(timeStr) {
  const d = new Date(timeStr)
  const monday = getMonday(today)
  const sunday = new Date(monday)
  sunday.setDate(sunday.getDate() + 6)
  sunday.setHours(23, 59, 59, 999)
  return d >= monday && d <= sunday
}

const todayLabel = new Intl.DateTimeFormat('zh-CN', { month: 'long', day: 'numeric', weekday: 'long' }).format(now)

// ============ 筛选状态 ============
const search = ref('')
const filterStatus = ref('')
const dateFrom = ref('')
const dateTo = ref('')
const page = ref(1)
const pageSize = 8
const viewMode = ref('schedule')

// ============ 面试数据（真实接口） ============
// 后端 interview.status：0 待面试，2 已完成(已评价)，3 已取消；评价结论 eval_result=pass/fail/pending
function hashColor(str) {
  const palette = ['#5B4BE0', '#06b6d4', '#f59e0b', '#22c55e', '#ec4899', '#8b5cf6', '#f97316', '#ef4444']
  let h = 0
  for (let i = 0; i < String(str || '').length; i++) h = (h * 31 + String(str).charCodeAt(i)) % palette.length
  return `linear-gradient(135deg,${palette[h]},${palette[(h + 1) % palette.length]})`
}

function parseInterviewer(remark) {
  if (!remark) return ''
  const m = String(remark).match(/面试官[:：]\s*([^（(；;]+)/)
  return m ? m[1].trim() : ''
}

function deriveStatus(i) {
  const st = Number(i.status)
  if (st === 3) return 'cancelled'
  if (st === 2) {
    if (i.evalResult === 'pass') return 'passed'
    if (i.evalResult === 'fail') return 'failed'
    return 'evaluated'
  }
  // 已过面试时间但尚未评价 → 待评价
  const d = toDate(i.interviewTime)
  if (d && d.getTime() < Date.now()) return 'completed'
  return 'pending'
}

function normalize(i) {
  const name = i.studentName || '候选人'
  const d = toDate(i.interviewTime)
  const evaluation = Number(i.status) === 2 && i.rating
    ? {
      rating: i.rating,
      strengths: i.strengths || '',
      weaknesses: i.weaknesses || '',
      suggestion: i.suggestion || '',
      result: i.evalResult || 'pending',
    }
    : null
  return {
    id: i.id,
    jobId: i.jobId,
    studentUserId: i.studentUserId,
    applyId: i.applyId,
    candidate: name,
    age: null,
    education: i.education || '—',
    school: i.school || '—',
    phone: i.phone || '—',
    email: i.email || '—',
    avatarBg: hashColor(name),
    position: i.jobTitle || '职位',
    time: d ? toDateTimeStr(d) : '',
    interviewer: parseInterviewer(i.remark) || '—',
    interviewerRole: '',
    location: i.location || '—',
    locationType: i.type === 'online' ? 'online' : 'offline',
    rawType: i.type || 'onsite',
    status: deriveStatus(i),
    remark: i.remark || '',
    evaluation,
  }
}

const interviews = ref([])

async function loadInterviews() {
  try {
    const res = await getCompanyInterviews({ page: 1, size: 1000 })
    const d = res.data
    const records = Array.isArray(d) ? d : (d && Array.isArray(d.records) ? d.records : [])
    interviews.value = records.map(normalize)
  } catch (e) {
    console.error('面试列表加载失败', e)
    ElNotification.error({ title: '加载失败', message: '面试列表加载失败，请稍后重试' })
  }
}

onMounted(loadInterviews)

// ============ 统计卡 ============
const stats = computed(() => {
  const todayCount = interviews.value.filter(i => isSameDay(i.time, today)).length
  const weekCount = interviews.value.filter(i => isThisWeek(i.time)).length
  const pendingEval = interviews.value.filter(i => i.status === 'completed').length
  const passed = interviews.value.filter(i => i.status === 'passed').length
  const failed = interviews.value.filter(i => i.status === 'failed').length
  const evaluated = passed + failed
  const passRate = evaluated > 0 ? Math.round((passed / evaluated) * 100) : 0
  return [
    { label: '今日面试', value: todayCount, color: '#5B4BE0', icon: '<rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/>' },
    { label: '本周面试', value: weekCount, color: '#06b6d4', icon: '<circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/>' },
    { label: '待评价', value: pendingEval, color: '#f59e0b', icon: '<path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.12 2.12 0 0 1 3 3L12 15l-4 1 1-4z"/>' },
    { label: '通过率', value: passRate + '%', color: '#22c55e', icon: '<polyline points="20 6 9 17 4 12"/>' },
  ]
})

// ============ 状态 Tabs ============
const statusTabs = computed(() => [
  { label: '全部', value: '', count: interviews.value.length },
  { label: '待面试', value: 'pending', count: interviews.value.filter(i => i.status === 'pending').length },
  { label: '已完成', value: 'completed', count: interviews.value.filter(i => i.status === 'completed').length },
  { label: '已评价', value: 'evaluated', count: interviews.value.filter(i => i.status === 'evaluated').length },
  { label: '已通过', value: 'passed', count: interviews.value.filter(i => i.status === 'passed').length },
  { label: '未通过', value: 'failed', count: interviews.value.filter(i => i.status === 'failed').length },
])

// ============ 过滤 + 分页 ============
const filteredInterviews = computed(() => {
  let r = interviews.value.filter(i => {
    if (search.value) {
      const q = search.value.toLowerCase()
      const matchName = i.candidate.toLowerCase().includes(q)
      const matchPos = i.position.toLowerCase().includes(q)
      const matchInter = i.interviewer.toLowerCase().includes(q)
      if (!matchName && !matchPos && !matchInter) return false
    }
    if (filterStatus.value && i.status !== filterStatus.value) return false
    const itvDate = i.time.slice(0, 10)
    if (dateFrom.value && itvDate < dateFrom.value) return false
    if (dateTo.value && itvDate > dateTo.value) return false
    return true
  })
  return [...r].sort((a, b) => new Date(a.time) - new Date(b.time))
})

// 日程视图：今日面试（应用搜索 + 状态筛选，按时间从早到晚）
const todayInterviews = computed(() => {
  return filteredInterviews.value.filter(i => isSameDay(i.time, today))
})

const totalPages = computed(() => Math.max(1, Math.ceil(filteredInterviews.value.length / pageSize)))
const pagedInterviews = computed(() => {
  const start = (page.value - 1) * pageSize
  return filteredInterviews.value.slice(start, start + pageSize)
})

function onFilterChange() { page.value = 1 }

function clearFilters() {
  search.value = ''
  filterStatus.value = ''
  dateFrom.value = ''
  dateTo.value = ''
  page.value = 1
}

// ============ 格式化 ============
function formatTime(t) {
  return t.slice(11, 16)
}
function formatDate(t) {
  return t.slice(0, 10)
}
function formatDateTime(t) {
  return t.replace('T', ' ').slice(0, 16)
}

function statusLabel(s) {
  return {
    pending: '待面试',
    completed: '已完成',
    evaluated: '已评价',
    passed: '已通过',
    failed: '未通过',
    cancelled: '已取消',
  }[s] || s
}

function evalResultLabel(r) {
  return { pass: '通过', fail: '不通过', pending: '待定' }[r] || r
}

// ============ 操作：取消面试 ============
async function handleCancel(itv) {
  try {
    await cancelInterview(itv.id)
    ElNotification.info({ title: '已取消面试', message: `「${itv.candidate}」的面试已取消` })
    loadInterviews()
  } catch (e) {
    console.error('取消面试失败', e)
    ElNotification.error({ title: '操作失败', message: e?.result?.message || '请稍后重试' })
  }
}

// ============ 评价弹窗 ============
const showEvalModal = ref(false)
const evalTarget = ref(null)
const hoverStar = ref(0)
const evalForm = ref({ rating: 0, strengths: '', weaknesses: '', suggestion: '', result: '' })

function openEvalModal(itv) {
  evalTarget.value = itv
  evalForm.value = { rating: 0, strengths: '', weaknesses: '', suggestion: '', result: '' }
  hoverStar.value = 0
  showEvalModal.value = true
}

function closeEvalModal() {
  showEvalModal.value = false
  evalTarget.value = null
}

async function saveEvaluation() {
  if (!evalForm.value.rating) { ElNotification.warning({ title: '请选择评分' }); return }
  if (!evalForm.value.result) { ElNotification.warning({ title: '请选择录用结果' }); return }

  const t = evalTarget.value
  if (!t) return
  try {
    await submitEvaluation(t.id, {
      rating: evalForm.value.rating,
      result: evalForm.value.result,
      strengths: evalForm.value.strengths.trim(),
      weaknesses: evalForm.value.weaknesses.trim(),
      suggestion: evalForm.value.suggestion.trim(),
    })
    ElNotification.success({ title: '评价已提交', message: `「${t.candidate}」面试评价已保存` })
    closeEvalModal()
    loadInterviews()
  } catch (e) {
    console.error('提交评价失败', e)
    ElNotification.error({ title: '提交失败', message: e?.result?.message || '请稍后重试' })
  }
}

// ============ 详情弹窗 ============
const showDetailModal = ref(false)
const viewing = ref(null)

function openDetail(itv) {
  viewing.value = itv
  showDetailModal.value = true
}

function closeDetail() {
  showDetailModal.value = false
  viewing.value = null
}

function openEvalFromDetail() {
  if (viewing.value) {
    const target = viewing.value
    closeDetail()
    openEvalModal(target)
  }
}

function openRescheduleFromDetail() {
  if (viewing.value) {
    const target = viewing.value
    closeDetail()
    openRescheduleModal(target)
  }
}

// ============ 改时间弹窗 ============
const showRescheduleModal = ref(false)
const rescheduleTarget = ref(null)
const rescheduleForm = ref({ time: '' })

function openRescheduleModal(itv) {
  rescheduleTarget.value = itv
  const d = new Date(itv.time)
  d.setHours(d.getHours() + 24)
  rescheduleForm.value = { time: toDateTimeStr(d) }
  showRescheduleModal.value = true
}

function closeRescheduleModal() {
  showRescheduleModal.value = false
  rescheduleTarget.value = null
}

async function confirmReschedule() {
  if (!rescheduleForm.value.time) { ElNotification.warning({ title: '请选择新的面试时间' }); return }
  const t = rescheduleTarget.value
  if (!t) return
  try {
    await updateInterview(t.id, {
      jobId: t.jobId,
      studentUserId: t.studentUserId,
      applyId: t.applyId,
      interviewTime: rescheduleForm.value.time.replace('T', ' '),
      location: t.location === '—' ? '' : t.location,
      type: t.rawType,
      remark: t.remark,
    })
    ElNotification.success({
      title: '面试时间已修改',
      message: `「${t.candidate}」面试时间改为 ${formatDateTime(rescheduleForm.value.time)}`,
    })
    closeRescheduleModal()
    loadInterviews()
  } catch (e) {
    console.error('改期失败', e)
    ElNotification.error({ title: '改期失败', message: e?.result?.message || '请稍后重试' })
  }
}
</script>

<style scoped>
/* ============ 统计小卡 ============ */
.stat-mini { transition: transform .3s, box-shadow .3s; }
.stat-mini:hover { transform: translateY(-3px); box-shadow: 0 16px 40px -16px var(--shadow-strong); }
.stat-icon {
  display: flex; align-items: center; justify-content: center;
  width: 40px; height: 40px;
  border-radius: 12px;
}

/* ============ 视图切换 ============ */
.view-tabs {
  display: inline-flex;
  gap: 4px;
  background: var(--bg-deep);
  border-radius: 12px;
  padding: 4px;
}
.view-tab {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 600;
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
  border: none;
  background: transparent;
}
.view-tab:hover { color: var(--brand); }
.view-tab.active {
  background: var(--card-solid);
  color: var(--brand);
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
}

/* ============ 筛选栏 ============ */
.filter-bar { border-radius: 18px; }

.search-input {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 14px;
  border-radius: 10px;
  background: var(--bg-deep);
  min-width: 240px;
  flex: 1;
  max-width: 400px;
  color: var(--text-mute);
}
.search-input input { color: var(--text); }
.search-input input::placeholder { color: var(--text-mute); }

.filter-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  background: var(--bg-deep);
  border-radius: 10px;
  padding: 4px;
}
.filter-tab {
  padding: 6px 14px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  color: var(--text-soft);
  cursor: pointer;
  transition: all .15s;
  display: flex;
  align-items: center;
  gap: 6px;
  border: none;
  background: transparent;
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
  color: var(--text-mute);
}
.filter-tab.active .tab-count {
  background: color-mix(in srgb, var(--brand) 14%, transparent);
  color: var(--brand);
}

.select-input {
  padding: 8px 14px;
  border-radius: 10px;
  background: var(--bg-deep);
  font-size: 13px;
  border: none;
  outline: none;
  cursor: pointer;
  color: var(--text);
}

/* 日期范围 */
.date-range-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
}
.date-input {
  padding: 8px 12px;
  border-radius: 10px;
  background: var(--bg-deep);
  font-size: 13px;
  border: none;
  outline: none;
  color: var(--text);
  font-family: inherit;
}
.date-sep {
  font-size: 13px;
  color: var(--text-mute);
}

/* ============ 日程视图 ============ */
.schedule-header { border-radius: 14px; }

.timeline {
  display: flex;
  flex-direction: column;
  gap: 0;
}
.timeline-item {
  display: flex;
  gap: 16px;
  min-height: 60px;
}
.timeline-node {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 20px;
  flex-shrink: 0;
}
.timeline-dot {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background: var(--text-mute);
  border: 3px solid var(--glass-bg-strong);
  box-shadow: 0 0 0 2px var(--line);
  flex-shrink: 0;
  z-index: 1;
}
.timeline-dot.pending { background: #f59e0b; box-shadow: 0 0 0 2px color-mix(in srgb, #f59e0b 40%, transparent); }
.timeline-dot.completed { background: #06b6d4; box-shadow: 0 0 0 2px color-mix(in srgb, #06b6d4 40%, transparent); }
.timeline-dot.evaluated { background: #8b5cf6; box-shadow: 0 0 0 2px color-mix(in srgb, #8b5cf6 40%, transparent); }
.timeline-dot.passed { background: #22c55e; box-shadow: 0 0 0 2px color-mix(in srgb, #22c55e 40%, transparent); }
.timeline-dot.failed { background: #ef4444; box-shadow: 0 0 0 2px color-mix(in srgb, #ef4444 40%, transparent); }
.timeline-dot.cancelled { background: #94a3b8; box-shadow: 0 0 0 2px color-mix(in srgb, #94a3b8 40%, transparent); }
.timeline-line {
  flex: 1;
  width: 2px;
  background: var(--line);
  margin-top: 4px;
  min-height: 40px;
}

.schedule-card {
  flex: 1;
  margin-bottom: 16px;
  transition: transform .3s cubic-bezier(.16,1,.3,1), box-shadow .3s, border-color .3s;
}
.schedule-card:hover {
  transform: translateY(-2px);
  border-color: color-mix(in srgb, var(--brand) 30%, var(--glass-border));
  box-shadow: 0 16px 40px -12px var(--shadow-strong);
}
.schedule-card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--line);
}
.time-block {
  display: flex;
  flex-direction: column;
}
.time-text {
  font-size: 22px;
  font-weight: 900;
  color: var(--brand);
  font-variant-numeric: tabular-nums;
  line-height: 1.1;
}
html.dark .time-text { color: var(--accent); }
.time-date {
  font-size: 12px;
  margin-top: 2px;
  color: var(--text-mute);
}
.schedule-card-body {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}
.sched-meta {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}
.loc-type {
  padding: 1px 8px;
  border-radius: 6px;
  font-size: 11px;
  font-weight: 600;
}
.loc-type.online { background: color-mix(in srgb, #06b6d4 14%, transparent); color: #06b6d4; }
.loc-type.offline { background: var(--bg-deep); color: var(--text-mute); }

.schedule-card-foot {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px solid var(--line);
}
.row-btn-label {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 600;
  color: var(--text-soft);
  background: var(--bg-deep);
  border: none;
  cursor: pointer;
  transition: all .15s;
}
.row-btn-label:hover { background: color-mix(in srgb, var(--brand) 12%, transparent); color: var(--brand); }
.row-btn-label.brand:hover { background: color-mix(in srgb, var(--brand) 12%, transparent); color: var(--brand); }
.row-btn-label.danger:hover { background: color-mix(in srgb, #ef4444 12%, transparent); color: #ef4444; }

/* ============ 表格 ============ */
.table-wrap { border-radius: 18px; }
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
  white-space: nowrap;
}
.admin-table td {
  padding: 14px 16px;
  border-top: 1px solid var(--line);
  vertical-align: middle;
}
.admin-table tbody tr { transition: background .15s; }
.admin-table tbody tr:hover { background: color-mix(in srgb, var(--brand) 4%, transparent); }

/* 求职者头像 */
.applicant-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  color: #fff;
  font-weight: 800;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.applicant-avatar.lg {
  width: 48px;
  height: 48px;
  font-size: 18px;
}

/* 地点类型 */
.admin-table .loc-type { margin-top: 2px; display: inline-block; }

/* 状态标签 */
.status-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
}
.status-tag::before {
  content: '';
  width: 6px;
  height: 6px;
  border-radius: 50%;
}
.status-tag.pending { background: color-mix(in srgb, #f59e0b 14%, transparent); color: #f59e0b; }
.status-tag.pending::before { background: #f59e0b; }
.status-tag.completed { background: color-mix(in srgb, #06b6d4 14%, transparent); color: #06b6d4; }
.status-tag.completed::before { background: #06b6d4; }
.status-tag.evaluated { background: color-mix(in srgb, #8b5cf6 14%, transparent); color: #8b5cf6; }
.status-tag.evaluated::before { background: #8b5cf6; }
.status-tag.passed { background: color-mix(in srgb, #22c55e 14%, transparent); color: #22c55e; }
.status-tag.passed::before { background: #22c55e; }
.status-tag.failed { background: color-mix(in srgb, #ef4444 14%, transparent); color: #ef4444; }
.status-tag.failed::before { background: #ef4444; }
.status-tag.cancelled { background: color-mix(in srgb, #94a3b8 14%, transparent); color: #94a3b8; }
.status-tag.cancelled::before { background: #94a3b8; }

/* 行操作 */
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
  background: transparent;
  border: none;
}
.row-btn:hover { background: var(--bg-deep); color: var(--brand); }
.row-btn.brand:hover { background: color-mix(in srgb, var(--brand) 14%, transparent); color: var(--brand); }
.row-btn.warn:hover { background: color-mix(in srgb, #ef4444 14%, transparent); color: #ef4444; }

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: var(--text-mute);
}
.empty-icon {
  width: 96px;
  height: 96px;
  border-radius: 28px;
  background: var(--bg-deep);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

/* ============ 分页 ============ */
.page-btn {
  min-width: 40px;
  height: 40px;
  border-radius: 12px;
  background: var(--glass-bg);
  border: 1px solid var(--glass-border);
  color: var(--text);
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all .15s;
}
.page-btn:hover:not(:disabled) {
  border-color: var(--brand);
  color: var(--brand);
}
.page-btn.active {
  background: var(--brand);
  color: #fff;
  border-color: transparent;
}
.page-btn:disabled {
  opacity: .4;
  cursor: not-allowed;
}

/* ============ 弹窗 ============ */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,.4);
  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
  z-index: 200;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}
.modal-card {
  width: 100%;
  max-width: 640px;
  border-radius: 22px;
  padding: 28px;
  background: var(--glass-bg-strong);
  backdrop-filter: blur(24px) saturate(180%);
  -webkit-backdrop-filter: blur(24px) saturate(180%);
  border: 1px solid var(--glass-border);
  box-shadow: 0 24px 60px -12px rgba(0,0,0,.2);
  max-height: 88vh;
  overflow-y: auto;
}
.modal-close {
  font-size: 24px;
  line-height: 1;
  color: var(--text-mute);
  cursor: pointer;
  background: transparent;
  border: none;
}
.modal-close:hover { color: var(--brand); }

/* ============ 表单 ============ */
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}
.form-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.form-field.span-2 { grid-column: 1 / -1; }
.form-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-soft);
}
.form-label .req { color: #ef4444; }
.form-input {
  width: 100%;
  padding: 10px 14px;
  border-radius: 12px;
  background: var(--bg-deep);
  border: 1px solid transparent;
  outline: none;
  font-size: 14px;
  color: var(--text);
  transition: border-color .15s, box-shadow .15s;
  font-family: inherit;
}
.form-input:focus {
  border-color: var(--brand);
  box-shadow: 0 0 0 3px color-mix(in srgb, var(--brand) 14%, transparent);
}
.form-input::placeholder { color: var(--text-mute); }
.form-textarea {
  resize: vertical;
  min-height: 80px;
  line-height: 1.6;
}
html.dark .form-input {
  background: var(--bg-deep);
  border-color: var(--card-border);
}

/* ============ 星级评分 ============ */
.star-rating {
  display: flex;
  align-items: center;
  gap: 4px;
}
.star {
  background: transparent;
  border: none;
  cursor: pointer;
  padding: 2px;
  color: var(--text-mute);
  transition: transform .12s, color .12s;
  line-height: 0;
}
.star:hover { transform: scale(1.15); }
.star.active { color: #f59e0b; }
.star-text {
  margin-left: 10px;
  font-size: 14px;
  font-weight: 700;
  color: var(--text-soft);
}
.star-rating.readonly .star { cursor: default; }
.star-rating.readonly .star:hover { transform: none; }

/* ============ 录用结果选择 ============ */
.eval-result-group {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
.eval-result {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 10px 18px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  border: 1.5px solid var(--line);
  background: var(--bg-deep);
  color: var(--text-soft);
  transition: all .15s;
}
.eval-result:hover { border-color: var(--brand); }
.eval-result.pass.active {
  background: color-mix(in srgb, #22c55e 14%, transparent);
  border-color: #22c55e;
  color: #22c55e;
}
.eval-result.fail.active {
  background: color-mix(in srgb, #ef4444 14%, transparent);
  border-color: #ef4444;
  color: #ef4444;
}
.eval-result.pending.active {
  background: color-mix(in srgb, #f59e0b 14%, transparent);
  border-color: #f59e0b;
  color: #f59e0b;
}

/* ============ 详情弹窗 ============ */
.detail-header { border-radius: 14px; }

.section-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 700;
  margin-bottom: 12px;
  color: var(--text);
}
.section-title svg { color: var(--brand); }

.detail-item {
  padding: 12px 14px;
  border-radius: 12px;
  background: var(--bg-deep);
}
.detail-label {
  font-size: 12px;
  color: var(--text-mute);
  margin-bottom: 4px;
}
.detail-value {
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
}

/* ============ 评价记录 ============ */
.eval-record {
  border-radius: 14px;
  background: var(--bg-deep);
  overflow: hidden;
}
.eval-record-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 16px;
  border-bottom: 1px solid var(--line);
}
.eval-result-tag {
  padding: 3px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}
.eval-result-tag.pass { background: color-mix(in srgb, #22c55e 14%, transparent); color: #22c55e; }
.eval-result-tag.fail { background: color-mix(in srgb, #ef4444 14%, transparent); color: #ef4444; }
.eval-result-tag.pending { background: color-mix(in srgb, #f59e0b 14%, transparent); color: #f59e0b; }
.eval-record-body {
  padding: 14px 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.eval-row {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.eval-row-label {
  font-size: 12px;
  font-weight: 700;
  color: var(--brand);
}
.eval-row-text {
  font-size: 13px;
  color: var(--text-soft);
  line-height: 1.6;
}

/* ============ 弹窗动画 ============ */
.modal-enter-active,
.modal-leave-active { transition: opacity .25s; }
.modal-enter-from,
.modal-leave-to { opacity: 0; }
.modal-enter-active .modal-card,
.modal-leave-active .modal-card { transition: transform .25s cubic-bezier(.16,1,.3,1); }
.modal-enter-from .modal-card,
.modal-leave-to .modal-card { transform: scale(.95) translateY(10px); }

@media (max-width: 768px) {
  .admin-table { font-size: 12px; }
  .admin-table th,
  .admin-table td { padding: 10px 8px; }
  .form-grid { grid-template-columns: 1fr; }
  .form-field.span-2 { grid-column: 1; }
  .schedule-card-body { flex-direction: column; align-items: flex-start; }
  .date-range-wrap { flex-wrap: wrap; }
}
</style>
