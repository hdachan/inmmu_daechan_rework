

document.addEventListener("DOMContentLoaded", function () {
    // 사이드바 토글 관련 코드
    const toggleButton = document.getElementById("toggleSidebar");
    const sidebar = document.getElementById("sidebar");
    const contentDiv = document.getElementById("mainContent");

    if (toggleButton && sidebar) {
        toggleButton.addEventListener("click", () => {
            sidebar.classList.toggle("show");

            if(window.innerWidth <= 768 && contentDiv){
                contentDiv.classList.toggle("d-none");
            }

        });
    }

    // branchNameBtn 텍스트 변경 코드
    const branchNameBtn = document.querySelector('.branchNameBtn');
    if (branchNameBtn) {
        const originalText = branchNameBtn.textContent;

        branchNameBtn.addEventListener('mouseover', () => {
            branchNameBtn.textContent = '로그아웃';
        });

        branchNameBtn.addEventListener('mouseout', () => {
            branchNameBtn.textContent = originalText;
        });
    }
});
