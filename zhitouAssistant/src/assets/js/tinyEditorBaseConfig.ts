export const fontSize = [
    { label: '初号', value: '42pt' },
    { label: '小初', value: '36pt' },
    { label: '一号', value: '26pt' },
    { label: '小一', value: '24pt' },
    { label: '二号', value: '22pt' },
    { label: '小二', value: '18pt' },
    { label: '三号', value: '16pt' },
    { label: '小三', value: '15pt' },
    { label: '四号', value: '14pt' },
    { label: '小四', value: '12pt' },
    { label: '五号', value: '10.5pt' },
    { label: '小五', value: '9pt' },
    { label: '六号', value: '7.5pt' },
    { label: '小六', value: '6.5pt' },
    { label: '七号', value: '5.5pt' },
    { label: '八号', value: '5pt' },
    { label: '5', value: '5pt' },
    { label: '5.5', value: '5.5pt' },
    { label: '6.5', value: '6.5pt' },
    { label: '7.5', value: '7.5pt' },
    { label: '8', value: '8pt' },
    { label: '9', value: '9pt' },
    { label: '10', value: '10pt' },
    { label: '10.5', value: '10.5pt' },
    { label: '11', value: '11pt' },
    { label: '12', value: '12pt' },
    { label: '14', value: '14pt' },
    { label: '16', value: '16pt' },
    { label: '18', value: '18pt' },
    { label: '20', value: '20pt' },
    { label: '22', value: '22pt' },
    { label: '24', value: '24pt' },
    { label: '26', value: '26pt' },
    { label: '28', value: '28pt' },
    { label: '36', value: '36pt' },
    { label: '48', value: '48pt' },
    { label: '72', value: '72pt' },
]


export const lineHeights = [
    { label: '1', value: '1' },
    { label: '1.15', value: '1.15' },
    { label: '1.25', value: '1.25' },
    { label: '1.5', value: '1.5' },
    { label: '2', value: '2' },
    { label: '2.5', value: '2.5' },
    { label: '3', value: '3' },
];

export const align = [
    { label: '左对齐', value: 'left' },
    { label: '居中对齐', value: 'center' },
    { label: '右对齐', value: 'right' },
    { label: '两端对齐', value: 'justify' }
]


export const spacings = [
    { label: '段前距 12磅', style: { marginTop: '12pt' } },
    { label: '段前距 16磅', style: { marginTop: '16pt' } },
    { label: '段前距 20磅', style: { marginTop: '20pt' } },
    { label: '段前距 24磅', style: { marginTop: '24pt' } },
    { label: '段前距 28磅', style: { marginTop: '28pt' } },

    { type: 'separator' }, // 👈 插入分隔线

    { label: '段后距 12磅', style: { marginBottom: '12pt' } },
    { label: '段后距 16磅', style: { marginBottom: '16pt' } },
    { label: '段后距 20磅', style: { marginBottom: '20pt' } },
    { label: '段后距 24磅', style: { marginBottom: '24pt' } },
    { label: '段后距 28磅', style: { marginBottom: '28pt' } },
    
    { type: 'separator' }, // 👈 插入分隔线

    { label: '段前后距 12磅', style: { margin: '12pt 0' } },
    { label: '段前后距 16磅', style: { margin: '16pt 0' } },
    { label: '段前后距 20磅', style: { margin: '20pt 0' } },
    { label: '段前后距 24磅', style: { margin: '24pt 0' } },
    { label: '段前后距 28磅', style: { margin: '28pt 0' } },

    { type: 'separator' }, // 👈 插入分隔线

    { label: '移除段距', style: { margin: '0' } },
];

export const fontFamilies = [
    { label: '仿宋', value: '仿宋, FangSong' },
    { label: '宋体', value: '宋体, SimSun' },
    { label: '楷体', value: '楷体, KaiTi' },
    { label: '黑体', value: '黑体, SimHei' },
    { label: 'Arial', value: 'arial, helvetica, sans-serif' },
    { label: 'Courier New', value: 'courier new, courier, monospace' }
];
// 转成tinymce格式  
export const getTinyMCEFontConfig = () => fontFamilies.map(f => `${f.label}=${f.value}`).join('; ') + ';';

export const colorOptions = [
    { label: 'Light Green', value: '#BFEDD2', },
    { label: 'Light Yellow', value: '#FBEEB8', },
    { label: 'Light Red', value: '#F8CAC6', },
    { label: 'Light Purple', value: '#ECCAFA', },
    { label: 'Light Blue', value: '#C2E0F4', },
    { label: 'Green', value: '#2DC26B', },
    { label: 'Yellow', value: '#F1C40F', },
    { label: 'Red', value: '#FF0000', },
    { label: 'Purple', value: '#B96AD9', },
    { label: 'Blue', value: '#3598DB', },
    { label: 'Dark Turquoise', value: '#169179', },
    { label: 'Orange', value: '#E67E23', },
    { label: 'Dark Red', value: '#BA372A', },
    { label: 'Dark Purple', value: '#843FA1', },
    { label: 'Dark Blue', value: '#236FA1', },
    { label: 'Light Gray', value: '#ECF0F1', },
    { label: 'Medium Gray', value: '#CED4D9', },
    { label: 'Gray', value: '#95A5A6', },
    { label: 'Dark Gray', value: '#7E8C8D', },
    { label: 'Navy Blue', value: '#34495E', },
    { label: 'Black', value: '#000000', },
    { label: 'White', value: '#ffffff', }
];
// 转成tinymce格式  
export const getTinyMCEColorMap = () => colorOptions.flatMap(color => [color.value, color.label]);
  
