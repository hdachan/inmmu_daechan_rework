

// 리팩토링된 reservationForm.js (방마다 테이블 새로 렌더링 방식)

const dayKeyMap = [null, "mon", "tue", "wed", "thu", "fri", "sat"];
// const hours = [
//     "10:00", "10:30", "11:00", "11:30", "12:00", "12:30",
//     "13:00", "13:30", "14:00", "14:30", "15:00", "15:30",
//     "16:00", "16:30", "17:00", "17:30", "18:00", "18:30",
//     "19:00", "19:30", "20:00", "20:30", "21:00", "21:30",
//     "22:00", "22:30", "23:00", "23:30"
// ];

let selectedRoomId = null;
let csrfToken, csrfHeader, monday;
let reservationStartDate, reservationEndDate, reservationOpenedAt;

function getAvailableHoursByFloor(floor) {
    const fullHours = [
        "10:00", "10:30", "11:00", "11:30", "12:00", "12:30",
        "13:00", "13:30", "14:00", "14:30", "15:00", "15:30",
        "16:00", "16:30", "17:00", "17:30", "18:00", "18:30",
        "19:00", "19:30", "20:00", "20:30", "21:00", "21:30",
        "22:00", "22:30", "23:00", "23:30"
    ];

    if (floor === "7") {
        return fullHours.slice(0, fullHours.indexOf("22:00")); // "21:30"까지
    }

    return fullHours; // 5층 포함: 전체 허용
}


//테이블 헤더 렌더링
function renderDateHeaders() {

    const daysOfWeek = ['월', '화', '수', '목', '금', '토'];
    const dateFormatter = new Intl.DateTimeFormat('ko-KR', { month: '2-digit', day: '2-digit' });
    const row = document.getElementById('dateHeaderRow');

    [...row.children].forEach((th, idx) => {
        if (idx === 0) return;
        const date = new Date(monday);
        date.setDate(monday.getDate() + idx - 1);
        th.textContent = `${daysOfWeek[idx - 1]} (${dateFormatter.format(date)})`;
    });
}

// 테이블 렌더링
function renderTable(room, reservationList = []) {

    const tbody = document.querySelector("#reservationTableBody");

    tbody.innerHTML = "";

    const availableHours = getAvailableHoursByFloor(String(room.floor)); // 층 정보는 문자열로

    for (const time of availableHours) {

        const tr = document.createElement("tr");
        const timeTd = document.createElement("td");

        timeTd.innerText = time;
        tr.appendChild(timeTd);

        for (let i = 0; i < 6; i++) {

            const date = new Date(monday);

            date.setDate(date.getDate() + i);

            const reservedDate = date.toISOString().slice(0, 10);
            const key = `${dayKeyMap[date.getDay()]}-${time}`;

            const td = document.createElement("td");
            td.dataset.value = key;

            const checkbox = document.createElement("input");
            checkbox.type = "checkbox";
            checkbox.value = key;
            td.appendChild(checkbox);

            tr.appendChild(td);
        }

        tbody.appendChild(tr);
    }

    renderReservationNames(reservationList, room.roomId);
}

function renderReservationNames(reservationList, roomId) {

    const tbody = document.querySelector("#reservationTableBody");
    if (!tbody) return;

    reservationList.forEach(reservation => {
        if (reservation.roomId !== roomId) return;

        const { reservedDate, startTime, reserverName, staffId: reserverId, reservationId } = reservation;
        const date = new Date(reservedDate);
        const key = `${dayKeyMap[date.getDay()]}-${startTime}`;

        const cell = tbody.querySelector(`td[data-value="${key}"]`);
        if (!cell) return;

        const cb = cell.querySelector("input[type='checkbox']");
        if (cb) cb.remove();

        const span = document.createElement("span");
        span.innerText = reserverName;
        span.className = "text-dark small me-1";
        cell.appendChild(span);

        const isOwn = String(loggedStaffId) === String(reserverId);
        const isAdmin = loggedRole === "MANAGER" || loggedRole === "HEADOFFICE";

        if (isOwn || isAdmin) {

            const cancelBtn = document.createElement("i");

            cancelBtn.className = "bi bi-x-circle-fill res-cancel-btn clickable";
            cancelBtn.style.color = "red";

            cancelBtn.onclick = () => {

                if (confirm("예약을 취소하시겠습니까?")) {
                    cancelReservation(reservationId);
                }
            };
            cell.appendChild(cancelBtn);
        }
    });
}

function cancelReservation(reservationId) {
    fetch(`/api/reservations/${reservationId}`, {
        method: 'DELETE',
        headers: { [csrfHeader]: csrfToken }
    })
        .then(res => {
            if (res.ok) {

                alert("예약이 취소되었습니다.");

                console.log(selectedRoomId)
                reloadRoomTable(selectedRoomId);
            } else {
                return res.text().then(msg => { throw new Error(msg); });
            }
        })
        .catch(err => alert("에러: " + err.message));
}


function reloadRoomTable(roomId) {

    console.log(roomId)

    if (!roomId) return;

    const mondayStr = monday.toISOString().slice(0, 10);

    // ✅ 예약 테이블 새로 조회
    fetch(`/api/reservations/weekly?roomId=${roomId}&mondayDate=${mondayStr}`)
        .then(res => res.json())
        .then(data => {
            // ✅ 최신 room 정보는 전역 roomList 대신 API에서 다시 가져오기
            fetch(`/api/reservations/rooms/by-branch`)
                .then(r => r.json())
                .then(roomData => {
                    const updatedRoom = roomData.find(r => r.roomId === roomId);
                    if (updatedRoom) {
                        renderTable(updatedRoom, data);
                    }
                });
        });
}


document.addEventListener('DOMContentLoaded', () => {

    csrfToken = document.querySelector("meta[name='_csrf']").getAttribute("content");
    csrfHeader = document.querySelector("meta[name='_csrf_header']").getAttribute("content");


    const floorSelect = document.getElementById("floorSelect"); //층 select
    const roomContainer = document.getElementById("roomBadgeContainer"); // 전체 room선택 버튼을 감싸는 container
    const roomInfoDisplay = document.getElementById("roomInfoDisplay"); // 방 설명

    let roomList = []; // 방 전체 목록

    // renderDateHeaders();

    if (selectedRoomId) {

        reloadRoomTable(selectedRoomId);  // 방이 선택된 경우에만 테이블을 로드
    }


    //주간 예약 시간 셋팅
    fetch('/api/reservations/week-setting')
        .then(res => res.json())
        .then(data => {

            reservationStartDate = new Date(data.startDate);
            reservationEndDate = new Date(data.endDate);
            reservationOpenedAt = new Date(data.openedAt);

            //시작일
            monday = new Date(reservationStartDate);

            renderDateHeaders()

            // 예약 오픈 시간이 안 지났으면 사용자에게 안내
            const now = new Date();
            const submitBtn = document.getElementById("submitReservationBtn");


            if (now < reservationOpenedAt) {

                alert("예약은 토요일 밤 10시부터 가능합니다.");

                submitBtn.disabled = true;
                submitBtn.style.display = "none";

                // 몇 초 후에 예약 오픈되는지 계산
                const millisUntilOpen = reservationOpenedAt.getTime() - now.getTime();
                const millisUntilShow = millisUntilOpen + (5 * 60 * 1000); // 오픈 시간 + 5분 후

                setTimeout(() => {
                    submitBtn.style.display = "inline-block"; // 또는 block
                    submitBtn.disabled = false;
                }, millisUntilShow);
            }

        })
        .catch(err => console.error("주간 예약 세팅 로딩 실패:", err));



    // 방 목록 로딩
    fetch('/api/reservations/rooms/by-branch')
        .then(res => res.json())
        .then(data => {
            roomList = data; // 전역 변수에 저장
        })
        .catch(err => {
            console.error("방 목록 로딩 실패:", err);
        });


    // 층 선택 시 방 필터링
    floorSelect.addEventListener("change", () => {
        const selectedFloor = floorSelect.value.replace("층", "");

        roomContainer.innerHTML = "";
        roomInfoDisplay.textContent = "";
        selectedRoomId = null;

        const filteredRooms = roomList.filter(room => room.floor === selectedFloor);

        if (filteredRooms.length === 0) {
            roomContainer.innerHTML = "<div class='text-muted'>해당 층에 등록된 방이 없습니다.</div>";
            return;
        }

        const now = new Date();
        const fiveMinutesAfterOpen = new Date(reservationOpenedAt.getTime() + 5 * 60 * 1000);
        const isBeforeFiveMinutes = now < fiveMinutesAfterOpen;

        filteredRooms.forEach(room => {
            const allowedRoomIds = [6, 10, 15, 16];

            if (room.roomId === 24 || room.roomId === 25) return;

            if (isBeforeFiveMinutes && !allowedRoomIds.includes(room.roomId)) {
                return; // 5분 전에는 특정 roomId만 보이게
            }

            const badge = document.createElement("span");
            badge.className = "badge room-name p-2 me-2 mb-2";
            badge.style.cursor = "pointer";
            badge.textContent = room.roomName;

            badge.addEventListener("click", () => {
                selectedRoomId = room.roomId;
                document.querySelectorAll("#roomBadgeContainer .badge").forEach(b => b.classList.remove("bg-success"));
                badge.classList.add("bg-success");

                const detail = room.roomDetail ? ` (${room.roomDetail})` : '';
                roomInfoDisplay.textContent = `[${room.roomName}] ${room.purpose}${detail}`;

                //시작일
                const mondayStr = monday.toISOString().slice(0, 10);
                fetch(`/api/reservations/weekly?roomId=${room.roomId}&mondayDate=${mondayStr}`)
                    .then(res => res.json())
                    .then(data => renderTable(room, data))
                    .catch(err => console.error("예약 목록 로딩 실패:", err));
            });

            roomContainer.appendChild(badge);
        });
    });


    function cloneDate(baseDate) {
        return new Date(baseDate.getFullYear(), baseDate.getMonth(), baseDate.getDate());
    }

    //예약 제출
    document.getElementById("submitReservationBtn").addEventListener("click", () => {


        if (!selectedRoomId) return alert("방을 먼저 선택해주세요.");

        const dayOffset = { mon: 0, tue: 1, wed: 2, thu: 3, fri: 4, sat: 5 };
        const checkboxes = document.querySelectorAll("#reservationTableBody input[type='checkbox']:checked");

        const reservations = [...checkboxes].map(cb => {
            const [dayKey, timeStr] = cb.value.split('-');

            if (!(dayKey in dayOffset)) {
                throw new Error(`⚠️ 알 수 없는 요일 키: ${dayKey}`);
            }

            const offset = dayOffset[dayKey];
            const reservedDate = cloneDate(monday);
            reservedDate.setDate(reservedDate.getDate() + offset);

            console.log("📌 체크박스 값:", cb.value);
            console.log("📌 dayKey:", dayKey, "timeStr:", timeStr);
            console.log("📌 offset:", offset);


            return {
                reservedDate: formatDateOnly(reservedDate),
                startTime: timeStr
            };

        });

        function formatDateOnly(date) {

            const year = date.getFullYear();
            const month = String(date.getMonth() + 1).padStart(2, "0");
            const day = String(date.getDate()).padStart(2, "0");
            return `${year}-${month}-${day}`;

        }

        for (const r of reservations) {
            const d = formatDateOnly(new Date(r.reservedDate));
            const start = formatDateOnly(reservationStartDate);
            const end = formatDateOnly(reservationEndDate);

            // if (d < start || d > end) {
            //     alert("예약 가능 날짜를 벗어났습니다.");
            //     return;
            // }

        }

        console.table(reservations)

        if (reservations.length === 0) return alert("예약 시간을 선택해주세요.");

        const roomIdForReload = selectedRoomId;

        fetch('/api/reservations/reserve', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', [csrfHeader]: csrfToken },
            body: JSON.stringify({ roomId: roomIdForReload, reservations })
        })
            .then(res => {

                if (!res.ok) return res.text().then(msg => { throw new Error(msg); });

                // ✅ 예약 완료 알림
                alert("예약이 완료되었습니다.");

                // ✅ 체크박스 해제 (선택 초기화)
                checkboxes.forEach(cb => cb.checked = false);

                console.log("📌 [reload] 현재 선택된 roomId:", roomIdForReload);

                // ✅ 예약 내역 갱신
                reloadRoomTable(roomIdForReload);

            })
            .catch(err => alert("예약 실패: " + err.message));
    });
});
