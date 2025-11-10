document.addEventListener("DOMContentLoaded", function () {
    document.getElementById("session-refund-form").addEventListener("submit", function (event) {
        event.preventDefault(); // 기본 제출 동작 방지



        const sessionBalance = parseInt(document.getElementById("sessionBalance").innerText.trim(), 10);
        const selectedSessionCount = document.querySelector('input[name="sessionCount"]:checked');

        if (!selectedSessionCount) {
            alert("환불할 회차를 선택하세요.");
            return;
        }

        const sessionCount = parseInt(selectedSessionCount.value, 10);

        if (sessionBalance < 1) {
            alert("🚨 환불할 수강권이 없습니다.");
            return;
        }

        if (sessionCount > sessionBalance) {
            alert("🚨 환불 회차는 잔여 회차보다 작아야 합니다.");
            return;
        }

        if (sessionBalance === sessionCount) {
            if (!confirm(`${sessionCount}회차 환불하시겠습니까?`)) {
                return;
            }
        }

        this.submit(); // 모든 조건 충족 시 폼 제출
    });
});
