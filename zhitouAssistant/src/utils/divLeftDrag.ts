
const divLeftDrag = {
  install(app){
    app.directive('divLeftDrag', {
      // 当被绑定的元素挂载到 DOM 中时……
      mounted(el) {
        // 聚焦元素
        drag(el);
      }
    })
  }
}
export const drag = (el: any) => {
  const dragBox = el; //获取当前元素
  const dragBoxCont:any = document.getElementsByClassName("drag-cont")[0]
  dragBox.onmousedown = function (e: any) {
    //算出鼠标相对元素的位置
    const disX = e.clientX - dragBox.offsetLeft;
    const width = dragBoxCont.style.width
    const dragContLeft = e.clientX
    const newWidth  = parseInt(width.split('px')[0]) || 600
    const startX = e.clientX //鼠标点击位置相对于浏览器可视区的水平距离
    document.onmousemove = function (e: any) {
      //用鼠标的位置减去鼠标相对元素的位置，得到元素的位置
      const left = e.clientX - disX;
      const boxLeft = startX - left -3 
      dragBoxCont.style.width = newWidth + boxLeft + "px";
      dragBoxCont.style.left = left +2 + "px";
      dragBox.style.left = left + "px";
    };
    document.onmouseup = function (e: any) {
      //鼠标弹起来的时候不再移动
      document.onmousemove = null;
      //预防鼠标弹起来后还会循环（即预防鼠标放上去的时候还会移动）
      document.onmouseup = null;
    };
  }
}
export default divLeftDrag;