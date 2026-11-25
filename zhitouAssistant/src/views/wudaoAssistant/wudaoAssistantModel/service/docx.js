const styles = `
.markdown,
.md {
//   font-family:  'Microsoft YaHei', 'SimSun', 'STSong', 'Helvetica Neue', Arial, sans-serif;
    font-size: 14px;
    line-height: 24px;
    font-style: normal;
    white-space: normal;
    text-transform: none;
//   color: #384D6B;
    font-family: "FangSong_GB2312", "仿宋_GB2312", serif;

h1, h2, h3, h4, h5, h6, p, blockquote, pre,
a, abbr, acronym, address, big, cite, code,
del, dfn, em, img, ins, kbd, q, s, samp,
small, strike, strong, sub, sup, tt, var,
b, u, i{
    font: revert;
    font-family: "FangSong_GB2312", "仿宋_GB2312", serif;
}
pre{
    white-space: pre-wrap;
    font-family: "FangSong_GB2312", "仿宋_GB2312", serif;
}
ol {
    list-style: revert;
    font-family: "FangSong_GB2312", "仿宋_GB2312", serif;
}
dl, dt, dd, ol, ul, li{
    padding: revert;
    margin: revert;
    list-style: revert;
    font-family: "FangSong_GB2312", "仿宋_GB2312", serif;
}
li {
    strong {
        font-family: "FangSong_GB2312", "仿宋_GB2312", serif;
    }
}
ul, ol, dl {
    // margin-bottom: 14px;
    font-family: "FangSong_GB2312", "仿宋_GB2312", serif;
}
pre{
    white-space: pre-wrap;
}

h1 {
    font-family: "FZXiaoBiaoSong-B05S", "方正小标宋简体", serif;
    font-size: 22pt; /* 可根据需要调整字号 */
    line-height: 38.67px;
    text-align: center;
}

h2 {
    font-family: "SimHei", "黑体", sans-serif;
    font-size: 16pt;
    line-height: 38.67px;
}

h3 {
    font-family: "KaiTi_GB2312", "楷体_GB2312", serif;
    font-size: 16pt;
    line-height: 34px;
}

h4,
h5,
h6,
p {
    font-family: "FangSong_GB2312", "仿宋_GB2312", serif;
    font-size: 16pt;
    line-height: 34px;
}
p {
    text-indent: 32pt;
}
&.article {
    h6, p {
        text-indent: 28px;
    }
}
table {
    max-width: 100%;
    min-width: 80%;
    margin: 0 auto;
    // margin-bottom: 14px;
    text-align: center;
    border: 1px solid #000; /* 1px 黑色实线边框 */
    border-collapse: collapse; /* 确保边框合并 */
    th, td {
        border: 1px solid #000; /* 给表格的单元格添加边框 */
    }
}
img {
    margin: 0 auto;
    // margin-bottom: 18px;
    width: 50%;
    margin-left: 20%;
    margin-right: 25%;
    border-radius: 10px;
}
hr {
    // margin: 12px 0;
    border-color: rgba(56, 77, 107, 0.2);
    border-width: 1px;
    border-left: unset;
    border-right: unset;
    border-bottom: unset;
}
}`
export default styles
