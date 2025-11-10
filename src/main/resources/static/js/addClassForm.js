
    document.addEventListener("DOMContentLoaded", function () {

        //const courseSelect    = document.getElementById("courseSelect");
        const courseSelect = document.getElementById("courseSelect");
        // HTML data 속성은 .dataset 로 읽습니다.
        const oneDayCourseName     = courseSelect.dataset.oneDayCourseName;
        const payRow          = document.getElementById("payMethodRow");
        const durationRow     = document.getElementById("durationRow");
        const hiddenDuration  = document.getElementById("hiddenDuration");
        //const oneDayId        = /*[[${oneDayCourseId}]]*/ 0; // Thymeleaf 처리


        function toggleForCourse(courseName) {
            const isOneDay = courseName === oneDayCourseName;

            // ▶ payMethod 토글 (기존)
            payRow.style.display = isOneDay ? "block" : "none";

            // ▶ duration 토글 & hidden 입력
            if (isOneDay) {
                // 1) 라디오 숨기기 + disable
                durationRow.style.display = "none";
                Array.from(durationRow.querySelectorAll("input")).forEach(i => {
                    i.checked = false;
                    i.disabled = true;
                });
                // 2) hidden input 활성화 및 값 설정
                hiddenDuration.disabled = false;
                hiddenDuration.value    = "ONE_HOUR";
            } else {
                // 1) 라디오 보이기 + enable
                durationRow.style.display = "flex"; // 원래 row 레이아웃에 맞춰
                Array.from(durationRow.querySelectorAll("input")).forEach(i => {
                    i.disabled = false;
                });
                // 2) hidden input 비활성화
                hiddenDuration.disabled = true;
                hiddenDuration.value    = "";
            }
        }

        // 초기 토글
        toggleForCourse(courseSelect.value);

        // 과목 변경 시
        courseSelect.addEventListener("change", e => {
            toggleForCourse(e.target.value);
        });




        document.getElementById("classRegisterForm").addEventListener("submit", function (event) {
        event.preventDefault(); // 기본 폼 제출 동작 방지

        // ✅ 폼 데이터를 객체로 변환
        const formData = new FormData(this);
        const jsonObject = Object.fromEntries(formData);

        // ✅ JSON 데이터로 변환
        const requestData = JSON.stringify(jsonObject);



        // ✅ CSRF 토큰 가져오기
        const csrfToken = document.querySelector("meta[name='_csrf']").getAttribute("content");
        const csrfHeader = document.querySelector("meta[name='_csrf_header']").getAttribute("content");



        fetch("/api/classes/addClass", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                [csrfHeader]: csrfToken // CSRF 토큰 추가
            },
            body: requestData
        })
            .then(response => response.json())
            .then(data => {
                if (data.message) {
                    alert(data.message); // ✅ 성공 메시지
                    location.href = "/manager/users/userList"; // ✅ 클래스 등록 후 userList로 이동
                } else {
                    alert(data.error); // ✅ 에러 메시지
                }
            })
            .catch(error => console.error("❌ 등록 요청 실패:", error));
    });
});
