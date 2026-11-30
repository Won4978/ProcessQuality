// 집계표의 실제 수치를 읽는다. 상세 그래프는 미투입 공정도 표시한다.
function readChartData(section) {
    const includeEmpty = section.id === 'detail';
    const rows = section.querySelectorAll('.statistics-table tbody tr');
    const data = [];

    for (const row of rows) {
        const name = row.dataset.chartName;
        const input = Number(row.dataset.input);
        const output = Number(row.dataset.output);
        const defects = Number(row.dataset.defects);

        if (!name || !Number.isFinite(input) || input < 0 ||
            !Number.isFinite(output) || !Number.isFinite(defects) || defects < 0) {
            continue;
        }
        if (!includeEmpty && input === 0) {
            continue;
        }

        data.push({
            name: name,
            input: input,
            output: output,
            defects: defects,
            rate: input > 0 ? defects / input * 100 : null
        });
    }
    return data;
}

// 그래프는 0부터 시작한다. 불량률은 세 영역에서 공통 눈금을 사용한다.
function getChartScale(values, metric) {
    const maximum = Math.max(0, ...values.filter(value => value !== null));
    const target = Math.max(metric === 'quantity' ? 5 : 1, maximum * 1.15) / 5;
    const power = Math.pow(10, Math.floor(Math.log10(target)));
    const step = [1, 2, 2.5, 5, 10]
        .map(value => value * power)
        .find(value => value >= target && (metric !== 'quantity' || Number.isInteger(value)));
    return { max: step * 5, step: step };
}

function chartValue(item, metric) {
    return metric === 'quantity' ? item.defects : item.rate;
}

function formatValue(value, metric) {
    if (value === null) {
        return '—';
    }
    return metric === 'quantity'
        ? value.toLocaleString('ja-JP') + ' EA'
        : value.toFixed(2) + '%';
}

function formatTick(value, metric) {
    return metric === 'quantity'
        ? value.toLocaleString('ja-JP')
        : Number(value.toFixed(2)) + '%';
}

function tooltipLines(item) {
    return [
        '投入数量：' + item.input.toLocaleString('ja-JP') + ' EA',
        '作業完了数量：' + item.output.toLocaleString('ja-JP') + ' EA',
        '不良・損失数量：' + item.defects.toLocaleString('ja-JP') + ' EA',
        '不良率：' + formatValue(item.rate, 'rate')
    ];
}

// 상세 집계에서만 최대값을 강조한다. 0건과 미투입은 강조하지 않는다.
function getBarColors(data, metric, highlight) {
    const maximum = Math.max(0, ...data.map(item => chartValue(item, metric) ?? 0));
    return data.map(item => {
        if (!highlight) {
            return '#B94C0C';
        }
        const value = chartValue(item, metric);
        return maximum > 0 && value === maximum ? '#B94C0C' : '#E8A16F';
    });
}

// 막대 위 수치 표시용 Chart.js 플러그인
function createValueLabelPlugin(metric) {
    return {
        id: 'qualityValueLabels',
        afterDatasetsDraw(chart) {
            const ctx = chart.ctx;
            const bars = chart.getDatasetMeta(0).data;
            const values = chart.data.datasets[0].data;

            ctx.save();
            ctx.font = '600 13px system-ui, sans-serif';
            ctx.fillStyle = '#292a2c';
            ctx.textAlign = 'center';
            ctx.textBaseline = 'bottom';

            bars.forEach((bar, index) => {
                const value = values[index];
                const x = chart.scales.x.getPixelForValue(index);
                const y = chart.scales.y.getPixelForValue(value ?? 0);
                ctx.fillText(formatValue(value, metric), x, y - 6);
            });
            ctx.restore();
        }
    };
}

// 공통 세로 막대그래프: 수량과 비율은 단위에 맞춰 별도 눈금을 사용한다.
function renderChart(canvas, data, scale, metric, highlight) {
    return new Chart(canvas, {
        type: 'bar',
        data: {
            labels: data.map(item => item.name),
            datasets: [{
                label: metric === 'quantity' ? '不良数量 (EA)' : '不良率 (%)',
                data: data.map(item => chartValue(item, metric)),
                backgroundColor: getBarColors(data, metric, highlight),
                borderRadius: 4,
                maxBarThickness: 64
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            animation: false,
            locale: 'ja-JP',
            layout: {
                padding: { top: 18, right: 8 }
            },
            scales: {
                x: {
                    grid: { display: false },
                    ticks: { autoSkip: false, maxRotation: 0 }
                },
                y: {
                    beginAtZero: true,
                    min: 0,
                    max: scale.max,
                    ticks: {
                        stepSize: scale.step,
                        callback: value => formatTick(value, metric)
                    }
                }
            },
            plugins: {
                legend: { display: false },
                tooltip: {
                    callbacks: {
                        label(context) {
                            return tooltipLines(data[context.dataIndex]);
                        }
                    }
                }
            }
        },
        plugins: [createValueLabelPlugin(metric)]
    });
}

// CDN에 연결하지 못해도 기본 HTML/CSS 막대그래프가 동작한다.
function renderFallback(container, data, scale, metric, highlight) {
    const plot = document.createElement('div');
    plot.className = 'statistics-fallback-plot';
    const colors = getBarColors(data, metric, highlight);

    for (let index = 0; index <= 5; index++) {
        const tick = document.createElement('div');
        tick.className = 'statistics-fallback-tick';
        tick.style.bottom = (index / 5 * 100) + '%';
        const label = document.createElement('span');
        label.textContent = formatTick(index * scale.step, metric);
        tick.append(label);
        plot.append(tick);
    }

    data.forEach((item, index) => {
        const column = document.createElement('div');
        column.className = 'statistics-fallback-column';
        column.title = tooltipLines(item).join('\n');
        const amount = chartValue(item, metric);

        const bar = document.createElement('div');
        bar.className = 'statistics-fallback-bar';
        bar.style.height = ((amount ?? 0) / scale.max * 100) + '%';
        bar.style.backgroundColor = colors[index];
        const value = document.createElement('span');
        value.className = 'statistics-fallback-value';
        value.textContent = formatValue(amount, metric);
        bar.append(value);

        const name = document.createElement('span');
        name.className = 'statistics-fallback-name';
        name.textContent = item.name;
        name.translate = false;
        column.append(bar, name);
        plot.append(column);
    });

    container.replaceChildren(plot);
    container.hidden = false;
}

// 단위를 전환할 때 이전 차트 인스턴스를 제거한 후 다시 그린다.
function drawStatisticsChart(group, rateScale, metric) {
    const chart = group.chart;
    const plot = chart.querySelector('.statistics-chart-plot');
    const canvas = plot.querySelector('canvas');
    const fallback = plot.querySelector('.statistics-chart-fallback');
    const empty = chart.querySelector('.statistics-chart-empty');
    const note = chart.querySelector('.statistics-chart-note');

    if (group.instance) {
        group.instance.destroy();
        group.instance = null;
    }
    fallback.hidden = true;
    fallback.replaceChildren();
    canvas.hidden = false;

    if (note && group.highlight) {
        note.textContent = metric === 'quantity'
            ? '縦軸：不良・損失数量 (EA) ／ 最多発生工程を強調しています。'
            : '縦軸：不良率 (%) ／ 共通の目盛りで表示します。— は投入実績なし。';
    }
    const hasData = group.data.some(item => item.input > 0 || item.defects > 0);
    empty.hidden = hasData;
    plot.hidden = !hasData;
    if (!hasData) {
        return;
    }

    const scale = metric === 'quantity'
        ? getChartScale(group.data.map(item => item.defects), metric)
        : rateScale;
    plot.style.minWidth = Math.max(290, group.data.length * 110 + 60) + 'px';

    if (typeof Chart === 'function') {
        try {
            group.instance = renderChart(canvas, group.data, scale, metric, group.highlight);
            return;
        } catch (error) {
            console.warn('Chart.js の表示に失敗しました。', error);
            const instance = Chart.getChart(canvas);
            if (instance) {
                instance.destroy();
            }
        }
    }
    canvas.hidden = true;
    renderFallback(fallback, group.data, scale, metric, group.highlight);
}

function setupStatisticsCharts() {
    const groups = [];
    for (const section of document.querySelectorAll('.statistics-section')) {
        const chart = section.querySelector('.statistics-chart');
        if (chart) {
            groups.push({
                chart: chart,
                data: readChartData(section),
                highlight: section.id === 'detail',
                instance: null
            });
        }
    }

    const rateScale = getChartScale(groups.flatMap(group => group.data.map(item => item.rate)), 'rate');
    for (const group of groups) {
        drawStatisticsChart(group, rateScale, group.highlight ? 'quantity' : 'rate');
        if (!group.highlight) {
            continue;
        }

        // 발생 수량 기준 최다 공정. 공동 1위는 모두 표시한다.
        const maximum = Math.max(0, ...group.data.map(item => item.defects));
        const top = document.getElementById('detailTopProcess');
        if (top) {
            top.textContent = maximum > 0
                ? group.data.filter(item => item.defects === maximum).map(item => item.name).join('・')
                : '該当なし';
        }

        const buttons = group.chart.querySelectorAll('[data-metric]');
        const heading = document.getElementById('detailChartTitle');
        buttons.forEach(button => {
            button.addEventListener('click', () => {
                const metric = button.dataset.metric;
                buttons.forEach(other => {
                    const selected = other === button;
                    other.classList.toggle('is-selected', selected);
                    other.setAttribute('aria-pressed', String(selected));
                });
                const title = metric === 'quantity' ? '工程別不良数量比較' : '工程別不良率比較';
                heading.textContent = title;
                group.chart.querySelector('canvas').setAttribute('aria-label', title);
                drawStatisticsChart(group, rateScale, metric);
            });
        });
    }
}

// defer 속성으로 HTML이 준비된 후 실행된다.
setupStatisticsCharts();
