export const COMPONENT_CATEGORIES = [
  { id: 'layout', labelEn: 'Theme & Layout', labelZh: '主题与布局' },
  { id: 'actions', labelEn: 'Actions', labelZh: '操作与数量' },
  { id: 'forms', labelEn: 'Forms & Selection', labelZh: '表单与选择' },
  { id: 'navigation', labelEn: 'Navigation', labelZh: '导航与分页' },
  { id: 'overlays', labelEn: 'Dialogs & Sheets', labelZh: '弹窗与浮层' },
  { id: 'feedback', labelEn: 'Feedback', labelZh: '状态反馈' },
  { id: 'content', labelEn: 'Content & Data', labelZh: '内容与数据' },
] as const;

export type MobileCategoryId = (typeof COMPONENT_CATEGORIES)[number]['id'];

export type MobileModuleItem = {
  slug: string;
  id: string;
  icon: string;
  titleEn: string;
  titleZh: string;
  descEn: string;
  descZh: string;
};

export const MOBILE_MODULES: readonly MobileModuleItem[] = [
  {
    slug: 'ui',
    id: 'iquji-community-mobile-component',
    icon: '◈',
    titleEn: 'Compose UI',
    titleZh: 'Compose UI 组件库',
    descEn: 'Minimalist glassmorphic Compose Multiplatform controls with backdrop blur and spring motion.',
    descZh: '面向 Android 与 iOS 的极简毛玻璃 Compose 组件库，内置高斯模糊与流畅微动效。',
  },
  {
    slug: 'ui/theme',
    id: 'theme',
    icon: '◐',
    titleEn: 'Theme & Tokens',
    titleZh: '主题与字号排版 · theme',
    descEn: 'Semantic color tokens, text scale presets, typography styles, and appearance switching.',
    descZh: '语义化颜色令牌、字号尺度预设、排版风格与浅深外观切换系统。',
  },
  {
    slug: 'ui/shape',
    id: 'shape',
    icon: '▢',
    titleEn: 'G2 Smooth Corners',
    titleZh: '平滑圆角 · shape',
    descEn: 'Apple-style G2 continuous curvature rounded rectangles with zero Material dependencies.',
    descZh: '零 Material 依赖的高连续 G2 平滑圆角几何图形原语。',
  },
  {
    slug: 'ui/blur',
    id: 'blur',
    icon: '◎',
    titleEn: 'Backdrop Blur',
    titleZh: '背景模糊 · blur',
    descEn: 'Real-time backdrop sampling and platform-accelerated blur lens primitives.',
    descZh: '跨平台实时背景采样与可控半径的高斯模糊镜头模块。',
  },
  {
    slug: 'ui/glass',
    id: 'glass',
    icon: '❖',
    titleEn: 'Glass Surface',
    titleZh: '毛玻璃材质 · glass',
    descEn: 'Minimalist translucent glass surfaces, specular borders, and soft elevation shadows.',
    descZh: '极简半透明毛玻璃容器、高光描边与轻阴影层级体系。',
  },
  {
    slug: 'ui/core',
    id: 'core',
    icon: '⬡',
    titleEn: 'Unstyled Primitives',
    titleZh: '无样式原语 · core',
    descEn: 'Composable unstyled interaction primitives for toggles, sheets, pagination, and foldables.',
    descZh: '可组合的零预设样式交互原语，驱动开关、折叠与分页逻辑。',
  },
];

export type MobileComponentItem = {
  id: string;
  symbol: string;
  category: MobileCategoryId;
  nameEn: string;
  nameZh: string;
};

export const MOBILE_COMPONENTS: readonly MobileComponentItem[] = [
  { id: 'theme', symbol: 'IqujiTheme', category: 'layout', nameEn: 'Theme & Tokens', nameZh: '主题与色板' },
  { id: 'shape', symbol: 'SmoothRoundedCornerShape', category: 'layout', nameEn: 'Shape (G2 Corners)', nameZh: '平滑圆角库 · Shape' },
  { id: 'blur', symbol: 'BackdropHost', category: 'layout', nameEn: 'Blur (Backdrop)', nameZh: '实时模糊库 · Blur' },
  { id: 'glass', symbol: 'GlassSurface', category: 'layout', nameEn: 'Glass Surface', nameZh: '毛玻璃库 · Glass' },
  { id: 'core', symbol: 'CoreCollapsible', category: 'layout', nameEn: 'Core Primitives', nameZh: '无样式原语 · Core' },
  { id: 'scaffold', symbol: 'IqujiScaffold', category: 'layout', nameEn: 'Frosted Scaffold', nameZh: '毛玻璃框架' },
  { id: 'card', symbol: 'IqujiCard', category: 'layout', nameEn: 'Glass & Surface Card', nameZh: '极简与毛玻璃卡片' },
  { id: 'divider', symbol: 'IqujiDivider', category: 'layout', nameEn: 'Hairline Divider', nameZh: '极细分割线' },
  { id: 'section-header', symbol: 'IqujiSectionHeader', category: 'layout', nameEn: 'Section Header', nameZh: '章节标题栏' },

  { id: 'button', symbol: 'IqujiButton', category: 'actions', nameEn: 'Button', nameZh: '按钮' },
  { id: 'icon-button', symbol: 'IqujiIconButton', category: 'actions', nameEn: 'Icon Button', nameZh: '图标按钮' },
  { id: 'floating-action-button', symbol: 'IqujiFloatingActionButton', category: 'actions', nameEn: 'Floating Action Button', nameZh: '悬浮动作按钮' },
  { id: 'tag', symbol: 'IqujiTag', category: 'actions', nameEn: 'Status Tag', nameZh: '状态标签' },
  { id: 'stepper', symbol: 'IqujiStepper', category: 'actions', nameEn: 'Stepper', nameZh: '步进器' },

  { id: 'text-field', symbol: 'IqujiTextField', category: 'forms', nameEn: 'Text Field', nameZh: '单行输入框' },
  { id: 'text-area', symbol: 'IqujiTextArea', category: 'forms', nameEn: 'Text Area', nameZh: '多行文本域' },
  { id: 'password-field', symbol: 'IqujiPasswordField', category: 'forms', nameEn: 'Password Field', nameZh: '密码输入框' },
  { id: 'search-field', symbol: 'IqujiSearchField', category: 'forms', nameEn: 'Search Field', nameZh: '胶囊搜索框' },
  { id: 'one-time-code', symbol: 'IqujiOneTimeCodeField', category: 'forms', nameEn: 'One-Time Code', nameZh: '验证码输入框' },
  { id: 'dropdown-field', symbol: 'IqujiDropdownField', category: 'forms', nameEn: 'Dropdown Field', nameZh: '毛玻璃下拉框' },
  { id: 'date-picker', symbol: 'IqujiDatePickerDialog', category: 'forms', nameEn: 'Date Picker Dialog', nameZh: '毛玻璃日期选择器' },
  { id: 'time-picker', symbol: 'IqujiTimePickerDialog', category: 'forms', nameEn: 'Time Picker Dialog', nameZh: '滚轮时间选择器' },
  { id: 'wheel-picker', symbol: 'IqujiWheelPicker', category: 'forms', nameEn: 'Wheel Picker', nameZh: '单列滚轮选择器' },
  { id: 'checkbox-row', symbol: 'IqujiCheckboxRow', category: 'forms', nameEn: 'Checkbox Row', nameZh: '复选框行' },
  { id: 'radio-group', symbol: 'IqujiRadioGroup', category: 'forms', nameEn: 'Radio Group', nameZh: '单选分组' },
  { id: 'switch-row', symbol: 'IqujiSwitchRow', category: 'forms', nameEn: 'Switch Row', nameZh: '弹性开关行' },
  { id: 'segmented-selector', symbol: 'IqujiSegmentedSelector', category: 'forms', nameEn: 'Segmented Selector', nameZh: '滑动分段选择' },
  { id: 'filter-chip', symbol: 'IqujiFilterChip', category: 'forms', nameEn: 'Filter Chip', nameZh: '单色筛选胶囊' },
  { id: 'slider', symbol: 'IqujiSlider', category: 'forms', nameEn: 'Slider', nameZh: '滑块' },
  { id: 'range-slider', symbol: 'IqujiRangeSlider', category: 'forms', nameEn: 'Range Slider', nameZh: '双端区间滑块' },
  { id: 'rating-bar', symbol: 'IqujiRatingBar', category: 'forms', nameEn: 'Rating Bar', nameZh: '星级评分条' },

  { id: 'app-top-bar', symbol: 'IqujiAppTopBar', category: 'navigation', nameEn: 'App Top Bar', nameZh: '毛玻璃顶栏' },
  { id: 'bottom-navigation', symbol: 'IqujiBottomNavigation', category: 'navigation', nameEn: 'Bottom Navigation', nameZh: '悬浮毛玻璃底栏' },
  { id: 'sticky-bottom-bar', symbol: 'IqujiStickyBottomBar', category: 'navigation', nameEn: 'Sticky Bottom Bar', nameZh: '吸底操作条' },
  { id: 'navigation-tabs', symbol: 'IqujiNavigationTabs', category: 'navigation', nameEn: 'Navigation Tabs', nameZh: '分段导航标签' },
  { id: 'breadcrumb', symbol: 'IqujiBreadcrumb', category: 'navigation', nameEn: 'Breadcrumb', nameZh: '面包屑导航' },
  { id: 'popup-menu', symbol: 'IqujiPopupMenu', category: 'navigation', nameEn: 'Popup Menu', nameZh: '上下文菜单' },
  { id: 'side-drawer', symbol: 'IqujiSideDrawer', category: 'navigation', nameEn: 'Side Drawer', nameZh: '毛玻璃侧边抽屉' },
  { id: 'pagination', symbol: 'IqujiPagination', category: 'navigation', nameEn: 'Pagination', nameZh: '分页器' },

  { id: 'confirm-dialog', symbol: 'IqujiConfirmDialog', category: 'overlays', nameEn: 'Confirm Dialog', nameZh: '毛玻璃确认弹窗' },
  { id: 'input-dialog', symbol: 'IqujiInputDialog', category: 'overlays', nameEn: 'Input Dialog', nameZh: '输入确认弹窗' },
  { id: 'action-sheet', symbol: 'IqujiActionSheet', category: 'overlays', nameEn: 'Action Sheet', nameZh: '毛玻璃操作面板' },
  { id: 'modal-sheet', symbol: 'IqujiModalSheet', category: 'overlays', nameEn: 'Modal Sheet', nameZh: '通用底部抽屉' },
  { id: 'option-picker-sheet', symbol: 'IqujiOptionPickerSheet', category: 'overlays', nameEn: 'Option Picker Sheet', nameZh: '底部滚轮选择器' },
  { id: 'multi-select-dialog', symbol: 'IqujiMultiSelectDialog', category: 'overlays', nameEn: 'Multi-Select Dialog', nameZh: '多选弹窗' },
  { id: 'search-dialog', symbol: 'IqujiSearchDialog', category: 'overlays', nameEn: 'Search Dialog', nameZh: '搜索弹窗' },

  { id: 'snackbar', symbol: 'IqujiSnackbarHost', category: 'feedback', nameEn: 'Snackbar Host', nameZh: '毛玻璃胶囊提示' },
  { id: 'count-badge', symbol: 'IqujiCountBadge', category: 'feedback', nameEn: 'Count Badge', nameZh: '计数角标' },
  { id: 'progress-indicator', symbol: 'IqujiProgressIndicator', category: 'feedback', nameEn: 'Progress Indicator', nameZh: '进度指示器' },
  { id: 'progress-overlay', symbol: 'IqujiProgressOverlay', category: 'feedback', nameEn: 'Progress Overlay', nameZh: '毛玻璃加载浮层' },
  { id: 'pull-to-refresh', symbol: 'IqujiPullToRefresh', category: 'feedback', nameEn: 'Pull To Refresh', nameZh: '下拉刷新容器' },
  { id: 'skeleton', symbol: 'IqujiSkeletonListItem', category: 'feedback', nameEn: 'Skeleton', nameZh: '骨架占位' },
  { id: 'notice-bar', symbol: 'IqujiNoticeBar', category: 'feedback', nameEn: 'Notice Bar', nameZh: '顶部通告栏' },
  { id: 'empty-state', symbol: 'IqujiEmptyState', category: 'feedback', nameEn: 'Empty State', nameZh: '空白状态' },
  { id: 'error-state', symbol: 'IqujiErrorState', category: 'feedback', nameEn: 'Error State', nameZh: '错误重试状态' },
  { id: 'status-banner', symbol: 'IqujiStatusBanner', category: 'feedback', nameEn: 'Status Banner', nameZh: '半透明状态横幅' },
  { id: 'tooltip', symbol: 'IqujiTooltip', category: 'feedback', nameEn: 'Tooltip', nameZh: '毛玻璃提示气泡' },

  { id: 'avatar', symbol: 'IqujiAvatar', category: 'content', nameEn: 'Avatar', nameZh: '头像' },
  { id: 'avatar-group', symbol: 'IqujiAvatarGroup', category: 'content', nameEn: 'Avatar Group', nameZh: '堆叠头像组' },
  { id: 'settings-group', symbol: 'IqujiSettingsGroup', category: 'content', nameEn: 'Settings Group & Row', nameZh: '设置分组与行' },
  { id: 'list-item', symbol: 'IqujiListItem', category: 'content', nameEn: 'List Item', nameZh: '标准列表行' },
  { id: 'key-value-row', symbol: 'IqujiKeyValueRow', category: 'content', nameEn: 'Key Value Row', nameZh: '键值对行' },
  { id: 'swipe-action-row', symbol: 'IqujiSwipeActionRow', category: 'content', nameEn: 'Swipe Action Row', nameZh: '左滑操作行' },
  { id: 'form-steps', symbol: 'IqujiFormSteps', category: 'content', nameEn: 'Form Steps', nameZh: '步骤条' },
  { id: 'stat-card', symbol: 'IqujiStatCard', category: 'content', nameEn: 'Stat Card', nameZh: '指标统计卡' },
  { id: 'carousel', symbol: 'IqujiCarousel', category: 'content', nameEn: 'Carousel', nameZh: '轮播容器' },
  { id: 'timeline', symbol: 'IqujiTimelineItems', category: 'content', nameEn: 'Timeline', nameZh: '时间线' },
  { id: 'color-picker', symbol: 'IqujiColorPicker', category: 'content', nameEn: 'Color Picker & Palette', nameZh: '拾色器与色板' },
  { id: 'accordion', symbol: 'IqujiAccordion', category: 'content', nameEn: 'Accordion', nameZh: '手风琴折叠' },
  { id: 'data-table', symbol: 'IqujiDataTable', category: 'content', nameEn: 'Data Table', nameZh: '数据表格' },
  { id: 'log-viewer', symbol: 'IqujiLogViewer', category: 'content', nameEn: 'Log Viewer', nameZh: '日志查看器' },
  { id: 'tour-prompt', symbol: 'IqujiTourPrompt', category: 'content', nameEn: 'Tour Prompt', nameZh: '锚点引导浮窗' },
];
