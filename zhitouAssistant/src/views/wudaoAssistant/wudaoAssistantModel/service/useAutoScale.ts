import { ref, onMounted, onUnmounted } from "vue";

interface ScaleParams {
  scale: string; // 最终缩放比例
  contentWidth: string; // 动态计算宽度
}

export default function useAutoScale() {
  const appRef = ref<HTMLElement>();
  const scaleParams = ref<ScaleParams>({
    scale: "1",
    contentWidth: "1524px",
  });

  // 设计稿基准尺寸
  const baseWidth = 1524;
  const baseHeight = 600;

  // 使用raf节流替代防抖
  let rafId: number | null = null;
  let lastCallTime = 0;
  const RAF_THROTTLE_THRESHOLD = 16; // 约60fps

  // 核心计算逻辑（优化版）
  const calcScaleParams = () => {
    if (!appRef.value?.parentElement) return;

    const container = appRef.value.parentElement;
    const cw = container.clientWidth;
    const ch = container.clientHeight;

    // 双重比例计算
    const widthRatio = cw / baseWidth;
    const heightRatio = ch / baseHeight;

    // 动态决策缩放策略
    const scale = Math.min(widthRatio, heightRatio);
    let contentWidth = baseWidth;

    // 当高度限制成为瓶颈时（高度优先）
    if (heightRatio < widthRatio) {
      // 确保高度适配后宽度也能适配
      contentWidth = Math.min(baseWidth, cw / scale);
    }

    scaleParams.value = {
      scale: scale.toFixed(5),
      contentWidth: `${contentWidth}px`,
    };

    applyTransform();
  };

  // 应用缩放样式（优化版）
  const applyTransform = () => {
    if (!appRef.value) return;

    // 使用独立样式赋值避免覆盖其他样式
    appRef.value.style.transform = `scale(${scaleParams.value.scale})`;
    appRef.value.style.transformOrigin = "0 0";
    appRef.value.style.width = scaleParams.value.contentWidth;
    appRef.value.style.height = `${baseHeight}px`;
  };

  // 优化节流逻辑
  const throttledCalc = () => {
    const now = Date.now();

    // 节流控制：确保执行间隔
    if (!lastCallTime || now - lastCallTime >= RAF_THROTTLE_THRESHOLD) {
      lastCallTime = now;
      calcScaleParams();
    }

    // 使用RAF保证在渲染前执行
    if (rafId) cancelAnimationFrame(rafId);
    rafId = requestAnimationFrame(() => {
      rafId = null;
      throttledCalc();
    });
  };

  // 清理函数
  const cleanup = () => {
    if (rafId) {
      cancelAnimationFrame(rafId);
      rafId = null;
    }
  };

  onMounted(() => {
    const observer = new ResizeObserver(throttledCalc);

    if (appRef.value?.parentElement) {
      observer.observe(appRef.value.parentElement);
      // 下一帧初始化避免布局抖动
      requestAnimationFrame(() => {
        calcScaleParams();
        // 额外执行一次确保尺寸稳定
        setTimeout(calcScaleParams, 300);
      });
    }

    window.addEventListener("resize", throttledCalc);

    onUnmounted(() => {
      cleanup();
      observer.disconnect();
      window.removeEventListener("resize", throttledCalc);
    });
  });

  return { appRef, scaleParams };
}
