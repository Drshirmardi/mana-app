function saveSettings() {
    $('.alpha').css('display', 'block');

    let price = $('#edtPrice').val();
    let durationDays = $('#edtDuration').val();
    let enabled = $('#chkPlanEnabled').is(':checked') ? 1 : 0;

    let postData = {"price": price, "durationDays": durationDays, "enabled": enabled};
    $.ajax(
        {
            url: '../data/changeSetting',
            data: {
                data: postData
            },
            type: 'post',
            success: function (data) {
                $('.alpha').css('display', 'none');

                if (data === '1')
                    alert('تنظیمات با موفقیت اعمال شدند')
                else
                    alert("خطایی رخ داده")
            },
            fail: function (err) {
                $('.alpha').css('display', 'none');
                alert("خطایی رخ داده: \n" + err);
            }
        }
    )
}
