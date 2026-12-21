import * as echarts from "echarts";

const colorPalette = [
    '#3B91EE',
    '#91CC76',
    '#FAC758',
    '#EE6666',
    '#30E6FA',
    '#3BA272',
    '#FC8352',
    '#9960B4',
    '#EA7CCC',
    '#006064',
    '#d5d344',
    '#dc855f',
    '#70e436',
    '#72eaca',
];

const toGradientColor = (color: string)=>{
    return new echarts.graphic.LinearGradient(0, 1, 0, 0, [{offset: 0, color}, {offset: 1, color: color+'CB'}])
}

echarts.registerTheme('default', {
    "color": colorPalette.map(toGradientColor),
    "backgroundColor": "rgba(0, 0, 0, 0)",
    "textStyle": {},
    "title": {
        "textStyle": {
            "color": "#656972"
        },
        "subtextStyle": {
            "color": "#ddd"
        }
    },
    "line": {
        "itemStyle": {
            "borderWidth": 1
        },
        "lineStyle": {
            "width": 2
        },
        "symbolSize": 4,
        "symbol": "emptyCircle",
        "smooth": false
    },
    "radar": {
        "itemStyle": {
            "borderWidth": 1
        },
        "lineStyle": {
            "width": 2
        },
        "symbolSize": 4,
        "symbol": "emptyCircle",
        "smooth": false,
        splitArea: {
            areaStyle: {
                color: ['#021f39', '#013f75', '#005baa', '#006ac7','#006ece'].reverse(),
                shadowColor: 'rgba(0, 0, 0, 0.2)',
                shadowBlur: 10
            }
        },
        axisLine: {
            show: false,
            lineStyle: {
                color: '#000'
            }
        },
        splitLine: {
            show: false,
            lineStyle: {
                color: 'rgba(211, 253, 250, 0.8)'
            }
        },
        axisName: {
            color: '#000',
        },
    },
    "bar": {
        "itemStyle": {
            "barBorderWidth": 0,
            "barBorderColor": "#ccc"
        }
    },
    "pie": {
        "itemStyle": {
            "borderWidth": 0,
            "borderColor": "#ccc"
        }
    },
    "scatter": {
        "itemStyle": {
            "borderWidth": 0,
            "borderColor": "#ccc"
        }
    },
    "boxplot": {
        "itemStyle": {
            "borderWidth": 0,
            "borderColor": "#ccc"
        }
    },
    "parallel": {
        "itemStyle": {
            "borderWidth": 0,
            "borderColor": "#ccc"
        }
    },
    "sankey": {
        "itemStyle": {
            "borderWidth": 0,
            "borderColor": "#ccc"
        }
    },
    "funnel": {
        "itemStyle": {
            "borderWidth": 0,
            "borderColor": "#ccc"
        }
    },
    "gauge": {
        splitNumber: 10,
        "itemStyle": {
            "borderWidth": 0,
            "borderColor": "#ccc",
            "color": new echarts.graphic.LinearGradient(0, 1, 0, 0,[{offset: 0,color: "#2195ff"},{offset: 1,color: "#04c5ff"}])
        },
        progress: { // 进度
            show: true,
            width: 8
        },
        pointer: { // 指针
            show: true,
            width: 4,
        },
        axisLine: {// 轨道轴
            lineStyle: {
                width: 7,
                color: [ [1, '#37455d'] ],
            }
        },
        axisTick: { //
            show: false,
            distance: -20,
            splitNumber: 5,
            lineStyle: {
                width: 2,
                color: '#50637d'
            }
        },
        splitLine: {// 分割线
            show: false,
            distance: -25,
            length: 10,
            lineStyle: {
                width: 1,
                color: '#cfd2d4'
            }
        },
        axisLabel: { // 刻度标签
            show: true,
            distance: 28,
            color: '#d4d9e1',
            fontSize: 8
        },
        anchor: { // 指针中间
            show: false,
            showAbove: true,
            size: 10,
            itemStyle: {
                borderWidth: 10
            }
        },
    },
    "candlestick": {
        "itemStyle": {
            "color": "#eb5454",
            "color0": "#47b262",
            "borderColor": "#eb5454",
            "borderColor0": "#47b262",
            "borderWidth": 1
        }
    },
    "graph": {
        "itemStyle": {
            "borderWidth": 0,
            "borderColor": "#ccc"
        },
        "lineStyle": {
            "width": 1,
            "color": "#aaa"
        },
        "symbolSize": 4,
        "symbol": "emptyCircle",
        "smooth": false,
        "color": [
            "#5470c6",
            "#91cc75",
            "#fac858",
            "#ee6666",
            "#73c0de",
            "#3ba272",
            "#fc8452",
            "#9a60b4",
            "#ea7ccc"
        ],
        "label": {
            "color": "#eee"
        }
    },
    "map": {
        "itemStyle": {
            "areaColor": "#eee",
            "borderColor": "#444",
            "borderWidth": 0.5
        },
        "label": {
            "color": "#000"
        },
        "emphasis": {
            "itemStyle": {
                "areaColor": "rgba(255,215,0,0.8)",
                "borderColor": "#444",
                "borderWidth": 1
            },
            "label": {
                "color": "rgb(100,0,0)"
            }
        }
    },
    "geo": {
        "itemStyle": {
            "areaColor": "#eee",
            "borderColor": "#444",
            "borderWidth": 0.5
        },
        "label": {
            "color": "#000"
        },
        "emphasis": {
            "itemStyle": {
                "areaColor": "rgba(255,215,0,0.8)",
                "borderColor": "#444",
                "borderWidth": 1
            },
            "label": {
                "color": "rgb(100,0,0)"
            }
        }
    },
    "categoryAxis": {
        "axisLine": {
            "show": true,
            "lineStyle": {
                "color": "#656972"
            }
        },
        "axisTick": {
            "show": true,
            "lineStyle": {
                "color": "#b1bed9"
            }
        },
        "axisLabel": {
            "show": true,
            "color": "#656972"
        },
        "splitLine": {
            "show": false,
            "lineStyle": {
                "color": [
                    "#0735a255"
                ]
            }
        },
        "splitArea": {
            "show": false,
            "areaStyle": {
                "color": [
                    "rgba(250,250,250,0.2)",
                    "rgba(210,219,238,0.2)"
                ]
            }
        }
    },
    "valueAxis": {
        "axisLine": {
            "show": false,
            "lineStyle": {
                "color": "#656972"
            }
        },
        "axisTick": {
            "show": false,
            "lineStyle": {
                "color": "#b1bed9"
            }
        },
        "axisLabel": {
            "show": true,
            "color": "#656972"
        },
        "splitLine": {
            "show": true,
            "lineStyle": {
                width: 1, //网格线的加粗程度
                type: 'dashed', //网格线类型
                "color": [
                    "#b1bed9"
                ]
            }
        },
        "splitArea": {
            "show": false,
            "areaStyle": {
                "color": [
                    "rgba(250,250,250,0.2)",
                    "rgba(210,219,238,0.2)"
                ]
            }
        }
    },
    "logAxis": {
        "axisLine": {
            "show": false,
            "lineStyle": {
                "color": "#6E7079"
            }
        },
        "axisTick": {
            "show": false,
            "lineStyle": {
                "color": "#6E7079"
            }
        },
        "axisLabel": {
            "show": true,
            "color": "#6E7079"
        },
        "splitLine": {
            "show": true,
            "lineStyle": {
                "color": [
                    "#E0E6F1"
                ]
            }
        },
        "splitArea": {
            "show": false,
            "areaStyle": {
                "color": [
                    "rgba(250,250,250,0.2)",
                    "rgba(210,219,238,0.2)"
                ]
            }
        }
    },
    "timeAxis": {
        "axisLine": {
            "show": true,
            "lineStyle": {
                "color": "#6E7079"
            }
        },
        "axisTick": {
            "show": true,
            "lineStyle": {
                "color": "#6E7079"
            }
        },
        "axisLabel": {
            "show": true,
            "color": "#6E7079"
        },
        "splitLine": {
            "show": false,
            "lineStyle": {
                "color": [
                    "#E0E6F1"
                ]
            }
        },
        "splitArea": {
            "show": false,
            "areaStyle": {
                "color": [
                    "rgba(250,250,250,0.2)",
                    "rgba(210,219,238,0.2)"
                ]
            }
        }
    },
    "toolbox": {
        "iconStyle": {
            "borderColor": "#999"
        },
        "emphasis": {
            "iconStyle": {
                "borderColor": "#666"
            }
        }
    },
    "legend": {
        "textStyle": {
            "color": "#333"
        },
        "left": "center",
        "right": "auto",
        "top": 0,
        "bottom": 10
    },
    "tooltip": {
        "axisPointer": {
            "lineStyle": {
                "color": "#ccc",
                "width": 1
            },
            "crossStyle": {
                "color": "#ccc",
                "width": 1
            }
        }
    },
    "timeline": {
        "lineStyle": {
            "color": "#DAE1F5",
            "width": 2
        },
        "itemStyle": {
            "color": "#A4B1D7",
            "borderWidth": 1
        },
        "controlStyle": {
            "color": "#A4B1D7",
            "borderColor": "#A4B1D7",
            "borderWidth": 1
        },
        "checkpointStyle": {
            "color": "#316bf3",
            "borderColor": "#fff"
        },
        "label": {
            "color": "#A4B1D7"
        },
        "emphasis": {
            "itemStyle": {
                "color": "#FFF"
            },
            "controlStyle": {
                "color": "#A4B1D7",
                "borderColor": "#A4B1D7",
                "borderWidth": 1
            },
            "label": {
                "color": "#A4B1D7"
            }
        }
    },
    "visualMap": {
        "color": [
            "#bf444c",
            "#d88273",
            "#f6efa6"
        ]
    },
    "markPoint": {
        "label": {
            "color": "#eee"
        },
        "emphasis": {
            "label": {
                "color": "#eee"
            }
        }
    },
    "grid": {
        "left": "10%",
        "right": "10%",
        "top": 30,
        "bottom": 30
    }
});
