<style scoped>
.seat-page {
  max-width: 820px;
  margin: 12px auto;
  padding: 8px 16px;
  font-family: Arial, sans-serif;
}

.seat-page h1 {
  font-size: 30px;
  line-height: 1.2;
  margin: 4px 0 16px;
}

/* 座位排列 */
.seat-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
  margin-top: 0;
}

/* 三種顏色圖例 */
.seat-legend {
  display: flex;
  align-items: center;
  gap: 14px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 13px;
}

.legend-color {
  width: 14px;
  height: 14px;
  display: inline-block;
  border-radius: 3px;
}

.empty {
  background: #f0f1f3;
  border: 1px solid #c7cbd1;
}

.selected {
  background: #bee8cb;
  border: 1px solid #51a66a;
}

.occupied-color {
  background: #f7dada;
  border: 1px solid #d89494;
}

.seat {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  padding: 10px 6px;
  min-height: 56px;
  border-radius: 8px;
  border: 1px solid #ccc;
  color: #333;
  cursor: pointer;
  font-family: inherit;
}

.seat strong {
  font-size: 16px;
}

.seat span {
  font-size: 13px;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.available {
  background: #f0f1f3;
}

.occupied {
  background: #f7dada;
}

.seat.chosen-seat {
  background: #bee8cb;
  border-color: #51a66a;
}

.seat:disabled {
  cursor: not-allowed;
  opacity: 1;
}

.seat.pending-clear {
  background: #f7dada;
  border: 2px dashed #d89494;
}

.seat.pending-clear span {
  color: #a13a3a;
  font-weight: 600;
}

.employee-selector {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
}

.employee-selector select {
  padding: 7px 10px;
  font-size: 14px;
  border: 1px solid #ccc;
  border-radius: 6px;
}

.floor-section {
  margin-top: 16px;
}

.floor-section h2 {
  text-align: left;
  font-size: 19px;
  margin: 0 0 8px;
}

.submit-button {
  padding: 9px 24px;
  border: none;
  border-radius: 6px;
  background: #2563eb;
  color: white;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
}

.submit-button:hover:not(:disabled) {
  background: #1d4ed8;
}

.submit-button:disabled {
  background: #aeb7c4;
  cursor: not-allowed;
}

.success-message {
  color: #23834b;
  font-weight: 600;
  margin: 8px 0;
}

@media (max-width: 600px) {
  .seat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .seat-page h1 {
    font-size: 24px;
  }
}

</style>

<template>
  <main class="seat-page">
    <h1>員工座位管理系統</h1>

    <div class="toolbar">
      <!-- 員工下拉選單 -->
      <div class="employee-selector">
        <label for="employee">選擇員工：</label>

        <select id="employee" v-model="selectedEmployee" @change="selectedSeatSeq = null; clearOwnSeat = false"; successMessage = ''>
          <option value="">請選擇員工</option>

          <option
            v-for="employee in employees"
            :key="employee.EMP_ID"
            :value="employee.EMP_ID"
          >
            {{ employee.EMP_ID }}－{{ employee.NAME }}
          </option>
        </select>
      </div>

      <!-- 座位顏色說明 -->
      <div class="seat-legend">
        <div class="legend-item">
          <span class="legend-color empty"></span>
          <span>空位</span>
        </div>

        <div class="legend-item">
          <span class="legend-color selected"></span>
          <span>已選擇</span>
        </div>

        <div class="legend-item">
          <span class="legend-color occupied-color"></span>
          <span>已佔用</span>
        </div>
      </div>
      <button
        type="button"
        class="submit-button"
        :disabled="!selectedEmployee || !hasPendingChange || saving"
        @click="submitChange"
      >
        {{ saving ? '儲存中...' : '送出' }}
      </button>
    </div>

    <p v-if="error">{{ error }}</p>
    <p v-if="successMessage" class="success-message">
      {{ successMessage }}
    </p>

    <!-- 一次顯示所有樓層 -->
    <section
      v-for="floor in floors"
      :key="floor"
      class="floor-section"
    >
      <h2>{{ floor }} 樓</h2>

      <div class="seat-grid">
        <button
          v-for="seat in getSeatsByFloor(floor)"
          :key="seat.FLOOR_SEAT_SEQ"
          type="button"
          class="seat"
          :class="{
            occupied: Boolean(seat.EMP_ID),
            available: !seat.EMP_ID &&
              selectedSeatSeq !== seat.FLOOR_SEAT_SEQ,
            'chosen-seat': selectedSeatSeq === seat.FLOOR_SEAT_SEQ,
            'pending-clear': isPendingClear(seat)
          }"
          :disabled="
            !selectedEmployee ||
            Boolean(seat.EMP_ID && seat.EMP_ID !== selectedEmployee)
          "
          @click="chooseSeat(seat)"
        >
          <strong>{{ seat.SEAT_NO }}</strong>

          <span>
            {{
              isPendingClear(seat)
                ? '待清除'
                : selectedSeatSeq === seat.FLOOR_SEAT_SEQ
                  ? '已選擇'
                  : seat.EMP_ID
                    ? `員編：${seat.EMP_ID}`
                    : '空位'
            }}
          </span>
        </button>
      </div>
    </section>
  </main>
</template>



<script setup>
import { ref, computed, onMounted } from 'vue'

const seats = ref([])
const employees = ref([])
const selectedEmployee = ref('')
const selectedSeatSeq = ref(null)
const clearOwnSeat = ref(false)
const saving = ref(false)
const successMessage = ref('')
const error = ref('')

// 從後端取得所有座位與員工
async function loadData() {
  error.value = ''

  try {
    const [seatResponse, employeeResponse] = await Promise.all([
      fetch('/api/seats/all'),
      fetch('/api/employees')
    ])

    if (!seatResponse.ok || !employeeResponse.ok) {
      throw new Error('API 讀取失敗')
    }

    seats.value = await seatResponse.json()
    employees.value = await employeeResponse.json()

  } catch (err) {
    error.value = `資料載入失敗：${err.message}`
  }
}

// 從座位資料中取得所有樓層，不寫死 1～4 樓
const floors = computed(() => {
  return [...new Set(seats.value.map(seat => seat.FLOOR_NO))]
    .sort((a, b) => a - b)
})

//目前選擇的員工原本坐在哪裡
const currentEmployee = computed(() => {
  return employees.value.find(
    employee => employee.EMP_ID === selectedEmployee.value
  )
})

const originalSeatSeq = computed(() => {
  return currentEmployee.value?.FLOOR_SEAT_SEQ ?? null
})

const hasPendingChange = computed(() => {
  return selectedSeatSeq.value !== null || clearOwnSeat.value
})

// 取得指定樓層的座位
function getSeatsByFloor(floorNo) {
  return seats.value.filter(seat => seat.FLOOR_NO === floorNo)
}


function chooseSeat(seat) {
  if (!selectedEmployee.value) {
    error.value = '請先選擇員工'
    return
  }

  const seatSeq = seat.FLOOR_SEAT_SEQ

  // 不允許操作其他員工的座位
  if (seat.EMP_ID && seat.EMP_ID !== selectedEmployee.value) {
    return
  }

  error.value = ''

  // 點選自己原本的座位
  if (seatSeq === originalSeatSeq.value) {
    if (selectedSeatSeq.value !== null) {
      // 原本正在換位，改成取消換位
      selectedSeatSeq.value = null
      clearOwnSeat.value = false
    } else {
      // 單獨清除自己的座位，或取消清除
      clearOwnSeat.value = !clearOwnSeat.value
    }
    return
  }

  // 點選空位，準備換位
  selectedSeatSeq.value =
    selectedSeatSeq.value === seatSeq ? null : seatSeq
  successMessage.value = ''
  clearOwnSeat.value = false
}


async function submitChange() {
  // 沒選員工、沒異動，或正在儲存，就不送出
  if (!selectedEmployee.value || !hasPendingChange.value || saving.value) {
    return
  }

  saving.value = true
  error.value = ''
  successMessage.value = ''

  // 要異動的員工
  const empId = selectedEmployee.value

  // 清除座位傳 null；分配或換位傳新座位序號
  const newSeatSeq = clearOwnSeat.value
    ? null
    : selectedSeatSeq.value

  try {
    const response = await fetch(
      `/api/employees/${encodeURIComponent(empId)}/seat`,
      {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          seatSeq: newSeatSeq
        })
      }
    )

    // 檢查後端是否更新成功
    if (!response.ok) {
      const result = await response.json().catch(() => ({}))

      if (response.status === 409) {
        // 座位可能已被其他人選走，重新讀取最新資料
        selectedSeatSeq.value = null
        clearOwnSeat.value = false
        await loadData()
      }

      throw new Error(
        result.message || `座位更新失敗（HTTP ${response.status}）`
      )
    }

    // 成功後清除前端暫存狀態
    selectedSeatSeq.value = null
    clearOwnSeat.value = false

    // 重新讀取資料庫中的座位與員工資料
    await loadData()

    if (!error.value) {
      successMessage.value = '座位更新成功！'
    }

  } catch (err) {
    error.value = err.message || '座位更新失敗'

  } finally {
    saving.value = false
  }
}


function isPendingClear(seat) {
  return (
    originalSeatSeq.value === seat.FLOOR_SEAT_SEQ &&
    (selectedSeatSeq.value !== null || clearOwnSeat.value)
  )
}
onMounted(loadData)
</script>