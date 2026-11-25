const styles = `
#editor—wrapper {
    padding: 20px;
    width: 1038px;
    box-sizing: border-box;
    background: #FFF;
    overflow: hidden;
    border-radius: 8px;
    margin: 16px;
    position: relative;
}
#toolbar-container {
    border-bottom: 1px solid #ccc;
    position: relative;
}
:deep #editor-container {
    position: relative;
    height: calc(100vh - 182px);
    overflow: auto;
}

h1, h2,h3,h4 {
    pointer-events: none;
    position: relative;
    width: max-content;
    display: flex;
    align-items: center;
    ::after{
        content: "AI写作";
        width: 94px;
        padding: 0 10px 0 34px;
        box-sizing: border-box;

        color: rgba(1, 104, 251, 1);
        line-height: 28px;
        border-radius: 4px;
        border: 1px solid rgba(1, 104, 251, 1);


        background: url('@/assets/img/aiDoc/bot.png') no-repeat;
        background-size: 20px 20px;
        background-color: rgba(227,238,255,0.51);
        background-position: 10px center;

        font-size: 16px;
        cursor: pointer;
        pointer-events: auto;
    }
 } 
.hide-ai-btn::after {
 display: none;
} 
#newEle {
    width: 100%;
    height: 300px;
}
h1 {
    width: unset !important;
    display: block !important;
    font-size: 32px;
    font-weight: 500;
    text-align: center;
}
h2 {
    font-size: 23px;
    font-weight: 500;
    font-family: SimHei, "微软雅黑" !important;
}
h3 {
    font-size: 23px;
    font-weight: 400;
    font-family: KaiTi, "楷体" !important;
}
h4 {
    font-size: 23px;
    font-weight: 400;
}
p {
    font-size: 23px;
    text-indent: 42px;
    font-family: FangSong, "宋体" !important;
}
.record{
    position:absolute;
    right: 0px;
    top:10px;
    z-index: 1;
    width: 100px;
    cursor: pointer;
    img{
        width: 14px;
        margin-right: 4px;
    }
}
:deep .w-e-hover-bar {
    padding: 0;
    display: block;
}
.w-e-hover-bar .w-e-bar-item {
    padding: 0;
}
.w-e-hover-bar .w-e-bar-item button {
    min-width: 170px;
    width: 100%;
    justify-content: space-between;
    display: flex;
    position: relative;
}
.w-e-hover-bar .w-e-bar-item button svg {
    display: absolute;
    top: 50%;
    right: 0;
    transform: rotate(-90deg);
    width: 20px;
}
.w-e-hover-bar .w-e-bar-item .w-e-select-list {
    left: calc(100% + 8px);
    top: 4px;
    margin-top: 0;
}
.w-e-hover-bar .w-e-bar-item:first-of-type {
    button {
        font-weight: 500;
    }
}
:deep .w-e-select-list {
    z-index: 2;
}
.right-menu {
    position: fixed;
    z-index: 99;
}
:deep div[eleid|="w-e-element-new-graph"] {
    padding: 0 100px !important;
    width: 100% !important;
    height: 400px !important;
}
:deep .choose-text {
    background: rgb(179, 215, 254);
}`
export default styles