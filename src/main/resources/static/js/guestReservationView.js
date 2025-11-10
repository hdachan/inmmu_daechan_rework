
// 예약 첫째날과 마지막날
let reservationStartDate, reservationEndDate;
let dates = [];

const HOURS = [
    "13:00", "13:30", "14:00", "14:30", "15:00", "15:30",
    "16:00", "16:30", "17:00", "17:30", "18:00", "18:30",
    "19:00", "19:30", "20:00", "20:30", "21:00", "21:30",
    "22:00", "22:30", "23:00", "23:30"
];


const roomMap = {
    "7": [24],
    "5": [25]
};


document.addEventListener("DOMContentLoaded", () => {

    // 예약 날짜 설정
    fetch('/api/guest/reservations/week-setting')
        .then(res => res.json())
        .then(data => {

            //서버에서 첫째날과 마지막날을 받아옴
            reservationStartDate = new Date(data.startDate);
            reservationEndDate = new Date(data.endDate);

            //시작일부터 종료일까지 몇 일이 있는지 계산
            const dayCount = (reservationEndDate - reservationStartDate) / (1000 * 60 * 60 * 24) + 1;

            //날짜별 배열 생성
            dates = Array.from({ length: dayCount }) // 날짜 수만큼 배열을 생성
                .map((_, i) => {
                    const date = new Date(reservationStartDate);
                    date.setDate(reservationStartDate.getDate() + i);
                    return {
                        label: ['일','월','화','수','목','금','토'][date.getDay()],
                        date: date.toISOString().split('T')[0],
                        dayOfWeek: date.getDay() // 0: 일요일
                    };
                })
                .filter(d => d.dayOfWeek !== 0); // 일요일 제외

            //예시 결과
            /*
            [
                { label: '월', date: '2025-07-08', dayOfWeek: 1 },
                { label: '화', date: '2025-07-09', dayOfWeek: 2 },
                { label: '수', date: '2025-07-10', dayOfWeek: 3 },
                { label: '목', date: '2025-07-11', dayOfWeek: 4 },
                { label: '금', date: '2025-07-12', dayOfWeek: 5 },
                { label: '토', date: '2025-07-13', dayOfWeek: 6 }
            ]
            */

            // 몇층인지 선택
            const floorSelect = document.getElementById("floorSelect");

            floorSelect.addEventListener("change", () => {
                const selectedFloor = floorSelect.value;
                if (!roomMap[selectedFloor]) return;
                loadReservations(selectedFloor); // 선택된 층 예약 불러오기
            });

            // ✅ 페이지 처음 열었을 때 화면 크기 기준으로 맞춤 로딩
            const defaultFloor = "5"; // 초기 층 기본값
            floorSelect.value = defaultFloor; // select 박스 초기값 설정
            loadReservations(defaultFloor);

            // ✅ 화면 리사이즈 시 UI 재조정
            window.addEventListener("resize", () => {
                const currentFloor = floorSelect.value;
                loadReservations(currentFloor);
            });


        })
        .catch(() => {
            alert("예약 가능 기간을 불러오지 못했습니다.");
        });


    //예약 submit 모달
    document.getElementById("reservationForm").addEventListener("submit", (e) => {

        e.preventDefault();

        document.getElementById("guestNameError").innerText = "";
        document.getElementById("guestPasswordError").innerText = "";

        const roomId = document.getElementById("modalRoomId").value;
        const startTime = document.getElementById("modalStartTime").value;
        const guestName = document.getElementById("guestName").value;
        const reservedDate = document.getElementById("modalReservedDate").value;
        const guestPassword = document.getElementById("guestPassword").value;
        const durationMinutes = parseInt(document.querySelector("input[name='duration']:checked").value); // 라디오에서 값 읽기


        //예약 전송
        fetch("/api/guest/reservations/reserve-bandRoom", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "X-CSRF-TOKEN": document.querySelector("meta[name='_csrf']").getAttribute("content")
            },
            body: JSON.stringify({
                roomId: roomId,
                startTime: startTime,
                reservedDate: reservedDate,
                guestName: guestName,
                reservationPassword: guestPassword,
                durationMinutes: durationMinutes
            })
        })
            .then(res => {
                if (!res.ok) {
                    // 유효성 오류일 경우 400, 그 외는 예외 처리
                    if (res.status === 400) return res.json().then(err => Promise.reject(err));
                    throw new Error("예약 실패");
                }
                return res.text();
            })
            .then(() => {
                alert("예약 완료!");
                loadReservations(document.getElementById("floorSelect").value);
                bootstrap.Modal.getInstance(document.getElementById("reservationModal")).hide();
            })
            .catch((err) => {
                if (Array.isArray(err)) {
                    // 유효성 검사 오류 처리
                    err.forEach(error => {
                        const field = error.field || ""; // field 명이 들어오지 않는 경우도 대비
                        const message = error.defaultMessage;

                        if (field === "guestName") {
                            document.getElementById("guestNameError").innerText = message;
                        }
                        if (field === "reservationPassword") {
                            document.getElementById("guestPasswordError").innerText = message;
                        }
                    });
                } else {
                    alert("예약 실패");
                }
            });
    });
});


function loadReservations(floor) {
    const rooms = roomMap[floor];
    if (!rooms || rooms.length === 0) return;
    const roomId = rooms[0];

    fetch(`/api/guest/reservations/week?roomId=${roomId}`)
        .then(res => res.json())
        .then(data => {
            renderByDevice(data, roomId);
        });
}

function renderByDevice(reservations, roomId) {
    const isMobile = window.innerWidth <= 768;

    if (isMobile) {
        document.getElementById("reservationTable").classList.add("d-none");
        document.getElementById("reservationCards").classList.remove("d-none");
        renderWeeklyCardView(reservations, roomId);
    } else {
        document.getElementById("reservationCards").classList.add("d-none");
        document.getElementById("reservationTable").classList.remove("d-none");
        renderWeeklyTable(reservations, roomId);
    }
}

function renderWeeklyTable(reservations, roomId) {

    const table = document.getElementById("reservationTable");
    const thead = table.querySelector("thead");
    const tbody = table.querySelector("tbody");

    thead.innerHTML = `
      <tr>
        <th style="width: 12%">시간</th>
        ${dates.map(d => `<th>${d.label}<br><small>${d.date.slice(5)}</small></th>`).join('')}
      </tr>
    `;

    tbody.innerHTML = '';

    for (let hour of HOURS) {
        const row = document.createElement("tr");
        row.innerHTML = `<td>${hour}</td>`;

        for (let d of dates) {
            const cell = document.createElement("td");

            if (d.label === "토" && hour > "19:30") {
                cell.innerHTML = `<span class="text-muted">-</span>`;
                row.appendChild(cell);
                continue;
            }

            const match = reservations.find(r =>
                r.roomId === roomId &&
                r.reservedDate === d.date &&
                r.startTime.startsWith(hour)
            );

            if (match) {
                cell.innerHTML = `
                    ${match.reserverName}
                    <i class="bi bi-x-circle-fill text-danger clickable"
                       data-reservation-id="${match.reservationId}"
                       title="삭제하기"></i>
                    `;
            } else {
                cell.classList.add("clickable");
                cell.dataset.date = d.date;
                cell.dataset.startTime = hour;
                cell.addEventListener("click", () => {
                    document.getElementById("modalRoomId").value = roomId;
                    document.getElementById("modalStartTime").value = hour;
                    document.getElementById("modalReservedDate").value = d.date;
                    new bootstrap.Modal(document.getElementById("reservationModal")).show();
                });
            }

            row.appendChild(cell);
        }

        tbody.appendChild(row);
    }
}


// 삭제 모달 열기 함수
document.addEventListener("click", function (e) {

    const target = e.target;

    // 삭제 버튼 클릭 감지
    if (target.classList.contains("bi-x-circle-fill") && target.classList.contains("clickable")) {
        const reservationId = target.dataset.reservationId;

        if (loggedRole === 'HEADOFFICE' || loggedRole === 'MANAGER') {
            // 관리자: 모달 없이 바로 삭제
            if (!confirm("정말 삭제하시겠습니까?")) return;

            fetch("/api/guest/reservations/delete", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "X-CSRF-TOKEN": document.querySelector("meta[name='_csrf']").getAttribute("content")
                },
                body: JSON.stringify({ reservationId })
            })
                .then(res => res.json())
                .then(data => {
                    alert(data.message || "삭제 완료되었습니다.");
                    loadReservations(); // ✅ 테이블 리로드 함수
                })
                .catch(err => {
                    alert(err.message || "삭제 중 오류 발생");
                    console.error(err);
                });

        } else {
            // 일반 사용자: 비밀번호 입력 모달
            document.getElementById("deleteReservationId").value = reservationId;
            document.getElementById("deletePassword").value = "";
            document.getElementById("deleteErrorMessage").style.display = "none";

            const modalEl = document.getElementById("deleteConfirmModal");
            new bootstrap.Modal(modalEl).show();
        }
    }
});


// 삭제 폼 제출 처리 (모달 내부)
document.getElementById("deleteConfirmForm").addEventListener("submit", function (e) {
    e.preventDefault();

    const reservationId = document.getElementById("deleteReservationId").value;
    const password = document.getElementById("deletePassword").value;

    fetch("/api/guest/reservations/delete", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "X-CSRF-TOKEN": document.querySelector("meta[name='_csrf']").getAttribute("content")
        },
        body: JSON.stringify({ reservationId, password })
    })
        .then(res => {
            if (!res.ok) return res.json().then(err => Promise.reject(err));
            return res.json();
        })
        .then(data => {
            alert(data.message || "삭제 완료되었습니다.");
            bootstrap.Modal.getInstance(document.getElementById("deleteConfirmModal")).hide();
            loadReservations(document.getElementById("floorSelect").value); // 테이블 갱신
        })
        .catch(err => {
            const errorEl = document.getElementById("deleteErrorMessage");
            errorEl.textContent = err.message || "비밀번호가 틀렸습니다.";
            errorEl.style.display = "block";
        });
});

//모바일 최적화
function renderWeeklyCardView(reservations, roomId) {
    const container = document.getElementById("reservationCards");
    container.innerHTML = ""; // 기존 카드 제거

    for (let d of dates) {
        const card = document.createElement("div");
        card.className = "reservation-card";

        const header = document.createElement("div");
        header.className = "card-header";
        header.innerText = `${d.label}요일 (${d.date.slice(5)})`;
        card.appendChild(header);

        for (let hour of HOURS) {
            if (d.label === "토" && hour > "19:30") continue;

            const timeSlot = document.createElement("div");
            timeSlot.className = "time-slot";

            const match = reservations.find(r =>
                r.roomId === roomId &&
                r.reservedDate === d.date &&
                r.startTime.startsWith(hour)
            );

            const span = document.createElement("span");
            span.innerText = hour;

            const statusSpan = document.createElement("span");
            statusSpan.className = match
                ? 'badge rounded-pill bg-dark clickable'
                : 'badge rounded-pill bg-primary clickable';
            statusSpan.innerText = match ? match.reserverName : '예약 가능';

            if (match) {
                statusSpan.dataset.reservationId = match.reservationId;

                statusSpan.addEventListener("click", () => {
                    if (loggedRole === 'HEADOFFICE' || loggedRole === 'MANAGER') {
                        if (!confirm("정말 삭제하시겠습니까?")) return;
                        fetch("/api/guest/reservations/delete", {
                            method: "POST",
                            headers: {
                                "Content-Type": "application/json",
                                "X-CSRF-TOKEN": document.querySelector("meta[name='_csrf']").getAttribute("content")
                            },
                            body: JSON.stringify({ reservationId: match.reservationId })
                        })
                            .then(res => res.json())
                            .then(data => {
                                alert(data.message || "삭제 완료되었습니다.");
                                loadReservations(document.getElementById("floorSelect").value);
                            })
                            .catch(err => {
                                alert(err.message || "삭제 중 오류 발생");
                            });
                    } else {
                        // 일반 사용자: 비밀번호 입력 모달
                        document.getElementById("deleteReservationId").value = match.reservationId;
                        document.getElementById("deletePassword").value = "";
                        document.getElementById("deleteErrorMessage").style.display = "none";
                        new bootstrap.Modal(document.getElementById("deleteConfirmModal")).show();
                    }
                });

            } else {
                // 예약 가능 → 예약 모달 열기
                statusSpan.addEventListener("click", () => {
                    document.getElementById("modalRoomId").value = roomId;
                    document.getElementById("modalStartTime").value = hour;
                    document.getElementById("modalReservedDate").value = d.date;
                    new bootstrap.Modal(document.getElementById("reservationModal")).show();
                });
            }

            timeSlot.appendChild(span);
            timeSlot.appendChild(statusSpan);
            card.appendChild(timeSlot);
        }

        container.appendChild(card);
    }
}

