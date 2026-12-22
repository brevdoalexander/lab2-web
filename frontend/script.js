let results = [];
const STORAGE_KEY = 'lab2-results-58217-v2';
const xSelect = document.querySelector('#x');
const rCheckboxes = document.querySelectorAll('input[name="r"]')
for (const checkbox of rCheckboxes) {
    checkbox.addEventListener('change', function () {
    if (checkbox.checked) {
       for (const otherCheckbox of rCheckboxes) {
           if (otherCheckbox !== checkbox) {
               otherCheckbox.checked = false;
           }
       }
    }
    });
}
const form = document.querySelector('form');
const yInput = document.querySelector('#y');
form.addEventListener('submit', async function (event) {
    event.preventDefault();
    const selectedX = Number(xSelect.value);
    const checkedR = document.querySelector('input[name="r"]:checked');
    if (xSelect.value === "" || checkedR === null) {
        alert("Выбери X и R");
        return;
    }
    const selectedR = Number(checkedR.value);
    if (!Number.isInteger(selectedX) || !Number.isInteger(selectedR) || selectedX < -4 || selectedX > 4 || selectedR < 1 || selectedR > 5) {
        alert("Выбери допустимые X и R");
        return;
    }
    const rawY = yInput.value.trim();
    const y = Number(rawY);
    if ((rawY === "") || (!Number.isFinite(y)) || (y <= -5) || (y >= 3)) {
        alert("Y должен быть больше -5 и меньше 3");
        yInput.focus();
        return;
    }
    const params = new URLSearchParams();
    params.append('x', selectedX);
    params.append('y', y);
    params.append('r', selectedR);
    try {
        const response = await fetch('/api/check', {
            method: 'POST',
            body: params
        });
        if (!response.ok) {
           throw new Error("Ошибка сервера: " + response.status);
        }
        const result = await response.json();
        drawPlot();
        drawPoint(result.x, result.y, result.r, result.hit);
        results.push(result);
        addResultRow(result);
        try {
           localStorage.setItem(STORAGE_KEY, JSON.stringify(results));
        } catch (error) {
           console.error("Не удалось сохранить историю", error);
        }
        } catch (error) {
            alert(error.message);
        }
});
const resultsBody = document.querySelector('#results-body');
try {
    const savedResults = localStorage.getItem(STORAGE_KEY);
    if (savedResults !== null) {
        const parsedResults = JSON.parse(savedResults);
        if (Array.isArray(parsedResults)) {
            results = parsedResults;
            for (const result of results) {
                addResultRow(result);
            }
        }
    }
} catch (error) {
    console.error("Не удалось восстановить историю", error);
}
function addResultRow(result) {
    const row = document.createElement('tr');
    const values = [
        result.x,
        result.y,
        result.r,
        result.hit ? 'Попадание' : 'Промах',
        new Date(result.currentTime).toLocaleString('ru-RU'),
        result.executionTimeMs.toFixed(4)
    ];
    for (const value of values) {
        const cell = document.createElement('td');
        cell.textContent = value;
        row.append(cell);
    }
    resultsBody.prepend(row);
}
const canvas = document.querySelector("#plot");
const ctx = canvas.getContext("2d");
function drawPlot() {
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    ctx.fillStyle = '#3399ff';
    ctx.fillRect(200, 60, 140, 140);
    ctx.beginPath();
    ctx.moveTo(200, 200);
    ctx.lineTo(130, 200);
    ctx.lineTo(200, 130);
    ctx.closePath();
    ctx.fill();
    ctx.beginPath();
    ctx.moveTo(200, 200);
    ctx.arc(200, 200, 70, Math.PI / 2, Math.PI);
    ctx.closePath();
    ctx.fill();
    ctx.beginPath();
    ctx.moveTo(20, 200);
    ctx.lineTo(380, 200);
    ctx.moveTo(200, 380);
    ctx.lineTo(200, 20);
    ctx.strokeStyle = '#1f2937';
    ctx.lineWidth = 1;
    ctx.moveTo(372, 195);
    ctx.lineTo(380, 200);
    ctx.lineTo(372, 205);
    ctx.moveTo(195, 28);
    ctx.lineTo(200, 20);
    ctx.lineTo(205, 28);
    for (const x of [60, 130, 270, 340]) {
        ctx.moveTo(x, 196);
        ctx.lineTo(x, 204);
    }
    for (const y of [60, 130, 270, 340]) {
        ctx.moveTo(196, y);
        ctx.lineTo(204, y);
    }
    ctx.stroke();
    ctx.fillStyle = 'black';
    ctx.font = '14px Arial';
    ctx.fillText("-R", 50, 190);
    ctx.fillText("-R/2", 110, 190);
    ctx.fillText("R/2", 260, 190);
    ctx.fillText("R", 335, 190);
    ctx.fillText("R", 210, 65);
    ctx.fillText("R/2", 210, 135);
    ctx.fillText("-R/2", 210, 275);
    ctx.fillText("-R", 210, 345);
    ctx.fillText("X", 380, 190);
    ctx.fillText("Y", 210, 20);
}
function drawPoint(x, y, r, hit) {
    const scale = 140 / r;
    const pixelX = 200 + x * scale;
    const pixelY = 200 - y * scale;
    ctx.beginPath();
    ctx.arc(pixelX, pixelY, 4, 0, 2 * Math.PI);
    ctx.fillStyle = hit ? 'green' : 'red';
    ctx.fill();
}
drawPlot();
if (results.length > 0) {
    const lastResult = results[results.length - 1];
    drawPoint(
        lastResult.x,
        lastResult.y,
        lastResult.r,
        lastResult.hit
    );
}