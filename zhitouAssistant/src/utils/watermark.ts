export function addWaterMark(info,el){
    if(info.type == '' || info.type == 0){
        const box = document.getElementById('watermark')
        if(box != null)
            box.remove()
        return
    }
    const can = document.createElement('canvas');
    can.width = 350
    can.height = 140    
    const cans: any = can.getContext('2d');
    cans.beginPath();
    cans.rotate(-22 * Math.PI / 180);
    cans.font = info.fontSize + 'px Arial';
    cans.fillStyle = info.color;
    cans.setFillStyle = info.color;
    cans.fillText(info.text, 10, 100);
    //cans.fillText(info.warning, 50, 110);
    cans.fill();
    // cans.closePath();
    const box = document.getElementById('watermark')
    if(box != null)
        box.remove()
    const div = document.createElement('div');
    div.id = 'watermark';
    div.style.pointerEvents = 'none';
    div.style.top = '75px';
    div.style.left = '0px';
    div.style.position = 'absolute';
    div.style.zIndex = '14499';
    div.style.textAlign = 'center';
    div.style.width = el.clientWidth + 'px';
    div.style.height = el.clientHeight + 'px';
    div.style.background = 'url(' + can.toDataURL('image/png') + ')repeat';
    div.style.opacity = info.opacity.toString();
    el.appendChild(div);
}