import { onScopeDispose, ref, type Ref } from 'vue';
import { getCodeImg } from '@/api/login';

export function useCaptcha(form: Ref<{ code?: string; uuid?: string }>) {
  const captchaEnabled = ref(true);
  const captchaLoading = ref(false);
  const captchaError = ref('');
  const codeUrl = ref('');
  let disposed = false;
  onScopeDispose(() => {
    disposed = true;
  });

  const getCode = async () => {
    if (disposed || captchaLoading.value) return;
    captchaLoading.value = true;
    captchaError.value = '';
    codeUrl.value = '';
    form.value.code = '';
    form.value.uuid = '';
    try {
      for (let attempt = 0; attempt < 2; attempt++) {
        if (disposed) return;
        try {
          const { data } = await getCodeImg();
          if (disposed) return;
          captchaEnabled.value = data.captchaEnabled !== false;
          if (!captchaEnabled.value) return;
          if (!data.uuid || !data.img) throw new Error('验证码响应不完整');

          // 图片解码成功后再一起更新图片和校验标识。
          const image = new Image();
          image.src = `data:image/png;base64,${data.img}`;
          await image.decode();
          if (disposed) return;
          codeUrl.value = image.src;
          form.value.uuid = data.uuid;
          return;
        } catch (error) {
          const failure = error as { response?: { status?: number }; responseCode?: number };
          const status = failure?.response?.status ?? failure?.responseCode;
          if (attempt > 0 || (status && status < 500)) break;
          await new Promise(resolve => setTimeout(resolve, 1200));
        }
      }
      captchaError.value = '验证码暂时无法加载，请点击刷新。';
    } finally {
      captchaLoading.value = false;
    }
  };

  return { captchaEnabled, captchaLoading, captchaError, codeUrl, getCode };
}
