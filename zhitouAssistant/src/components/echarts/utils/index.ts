/**
 * @description 格式化数字
 * @param num 需要格式化的数字或者字符串
 * @returns
 */
const formatNumber = (num: number | string) => {
  return Number(num || 0).toLocaleString();
};

/**
 * @description 十六进制颜色，传透明度，转成rgba
 */
const hexToRgba = (hex: string, opacity: number) => {
  let rgbaColor = "";
  const reg = /^#[\da-f]{6}$/i;
  if (reg.test(hex)) {
    rgbaColor = `rgba(${parseInt("0x" + hex.slice(1, 3))},${parseInt(
      "0x" + hex.slice(3, 5)
    )},${parseInt("0x" + hex.slice(5, 7))},${opacity})`;
  }
  return rgbaColor;
};
export { formatNumber, hexToRgba };
