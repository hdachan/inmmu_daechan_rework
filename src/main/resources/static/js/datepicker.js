$(document).ready(function(){
    //오늘 날짜 가져오기
    const today = new Date();
    const yyyy = today.getFullYear();
    const mm = String(today.getMonth()+1).padStart(2, '0'); //월은 0부터 시작하니까 +1
    const dd = String(today.getDate()).padStart(2, '0');

    const formattedToday = `${yyyy}-${mm}-${dd}`;




    $('.datepicker').datepicker({
        format: "yyyy-mm-dd",  // 날짜 형식 (YYYY-MM-DD)
        language : "ko",
        autoclose: true,       // 날짜 선택 후 자동 닫힘
        todayHighlight: true,  // 오늘 날짜 하이라이트
        endDate: "0d"          // 오늘까지만 선택 가능 (미래 선택 방지)
    });

    $('#form_birth').val(formattedToday);
});
