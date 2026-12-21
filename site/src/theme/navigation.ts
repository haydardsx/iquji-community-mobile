import { COMPONENT_CATEGORIES, MOBILE_COMPONENTS } from '../catalog';

export type Page = { path: string; zh: string; en: string };
export type Group = { zh: string; en: string; pages: Page[] };
export type Section = { zh: string; en: string; groups: Group[] };
const page = (path: string, zh: string, en: string) => ({ path, zh, en });
const group = (zh: string, en: string, pages: Page[]) => ({ zh, en, pages });
const component = (id: string) => {
  const item = MOBILE_COMPONENTS.find(item => item.id === id)!;
  return page('ui/' + item.id, item.nameZh, item.nameEn);
};
const foundations = ['theme', 'shape', 'blur', 'glass', 'core'];
export const sections: Section[] = [
  { zh: '快速上手', en: 'Get started', groups: [
    group('开始使用', 'Get started', [page('ui', '安装与组件目录', 'Installation & catalog'), page('guide', '组件使用规范', 'Usage guidelines')]),
  ] },
  { zh: '组件', en: 'Components', groups: COMPONENT_CATEGORIES.map(c => group(c.labelZh, c.labelEn,
    MOBILE_COMPONENTS.filter(item => item.category === c.id && !foundations.includes(item.id)).map(item => component(item.id)),
  )) },
  { zh: '页面示例', en: 'Examples', groups: [
    group('概览', 'Overview', [page('examples', '页面组合', 'Page patterns')]),
    group('活动与出行', 'Outings', [
      page('examples/search', '活动搜索', 'Event search'),
      page('examples/booking', '分步预约', 'Workshop booking'),
      page('examples/review', '活动评价', 'Workshop feedback'),
      page('examples/packing', '行李清单', 'Packing checklist'),
      page('examples/inbox', '通知收件箱', 'Notification inbox'),
    ]),
    group('阅读与统计', 'Reading', [
      page('examples/form', '新建清单', 'Create a list'),
      page('examples/library', '图书列表与详情', 'Books & details'),
      page('examples/preferences', '阅读设置', 'Reading preferences'),
      page('examples/report', '阅读周报', 'Weekly report'),
    ]),
  ] },
  { zh: '主题与样式', en: 'Styles', groups: [
    group('外观', 'Appearance', [page('styles', '风格与令牌', 'Presets & tokens'), component('theme')]),
    group('形状与材质', 'Shapes & materials', ['shape', 'glass', 'blur'].map(component)),
  ] },
  { zh: '开发参考', en: 'Reference', groups: [group('参考', 'Reference', [
    page('reference', '模块与平台', 'Modules & platforms'), component('core'), page('changelog', '发行记录', 'Release notes'),
  ])] },
];
export const sectionFor = (path: string) =>
  sections.find(section => section.groups.some(g => g.pages.some(p => p.path === path)));
