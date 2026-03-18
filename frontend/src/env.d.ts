declare module '*.vue' {
  import type { DefineComponent } from 'vue';

  const component: DefineComponent<Record<string, never>, Record<string, never>, unknown>;
  export default component;
}

declare module '@wangeditor/editor-for-vue' {
  export const Editor: unknown;
  export const Toolbar: unknown;
}
